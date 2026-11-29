package integracion;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import upeu.bibliotech_v2.BibliotechV2Application;
import upeu.bibliotech_v2.exception.ReglaNegocioException;
import upeu.bibliotech_v2.model.Estudiante;
import upeu.bibliotech_v2.model.Libro;
import upeu.bibliotech_v2.model.Prestamo;
import upeu.bibliotech_v2.repository.EstudianteRepository;
import upeu.bibliotech_v2.repository.LibroRepository;
import upeu.bibliotech_v2.repository.PrestamoRepository;
import upeu.bibliotech_v2.service.PrestamoService;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * @SpringBootTest del flujo completo con base H2 en memoria.
 * Cada prueba limpia las tablas y crea sus propios datos (datos controlados).
 */
@SpringBootTest(classes = BibliotechV2Application.class)
@AutoConfigureMockMvc
class PrestamoFlujoIT {

    @Autowired PrestamoService prestamoService;
    @Autowired LibroRepository libroRepository;
    @Autowired EstudianteRepository estudianteRepository;
    @Autowired PrestamoRepository prestamoRepository;
    @Autowired MockMvc mockMvc;

    private Estudiante juan;
    private Libro java;
    private Libro agotado;

    @BeforeEach
    void datosControlados() {
        prestamoRepository.deleteAll();
        libroRepository.deleteAll();
        estudianteRepository.deleteAll();
        juan = estudianteRepository.save(new Estudiante("70000001", "Juan Perez", Estudiante.ACTIVO));
        java = libroRepository.save(new Libro("978-0134685991", "Java Efectivo", "Joshua Bloch", 2));
        agotado = libroRepository.save(new Libro("978-0073523323", "Bases de Datos", "Silberschatz", 0));
    }

    private int ejemplaresDe(Libro libro) {
        return libroRepository.findById(libro.getId()).orElseThrow().getEjemplaresDisponibles();
    }

    @Test
    @DisplayName("Registrar préstamo baja un ejemplar en la base de datos")
    void registrarPrestamo_bajaUnEjemplar() {
        Prestamo prestamo = prestamoService.registrarPrestamo(juan.getId(), java.getId());

        assertNotNull(prestamo.getId());
        assertEquals(Prestamo.ACTIVO, prestamo.getEstado());
        assertEquals(1, ejemplaresDe(java));
        assertEquals(1, prestamoRepository.count());
    }

    @Test
    @DisplayName("Sin ejemplares el préstamo se rechaza y nada cambia")
    void sinEjemplares_seRechaza() {
        assertThrows(ReglaNegocioException.class,
                () -> prestamoService.registrarPrestamo(juan.getId(), agotado.getId()));

        assertEquals(0, ejemplaresDe(agotado));
        assertEquals(0, prestamoRepository.count());
    }

    @Test
    @DisplayName("Devolver restituye el ejemplar y marca DEVUELTO")
    void devolver_restituyeEjemplar() {
        Prestamo prestamo = prestamoService.registrarPrestamo(juan.getId(), java.getId());

        Prestamo devuelto = prestamoService.devolverLibro(prestamo.getId());

        assertEquals(Prestamo.DEVUELTO, devuelto.getEstado());
        assertEquals(2, ejemplaresDe(java));
        assertThrows(ReglaNegocioException.class, () -> prestamoService.devolverLibro(prestamo.getId()));
    }

    @Test
    @DisplayName("El cuarto préstamo activo del mismo estudiante se rechaza")
    void cuartoPrestamo_seRechaza() {
        Libro muchos = libroRepository.save(new Libro("978-9", "Patrones", "GoF", 10));
        for (int i = 0; i < 3; i++) {
            prestamoService.registrarPrestamo(juan.getId(), muchos.getId());
        }

        assertThrows(ReglaNegocioException.class,
                () -> prestamoService.registrarPrestamo(juan.getId(), muchos.getId()));
        assertEquals(7, ejemplaresDe(muchos));
    }

    @Test
    @DisplayName("Concurrencia (hallazgo JMeter): 20 préstamos simultáneos descuentan exactamente 20 ejemplares")
    void prestamosSimultaneos_noPierdenActualizaciones() throws Exception {
        Libro carga = libroRepository.save(new Libro("978-CONC", "Carga", "QA", 100));
        List<Long> ids = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            ids.add(estudianteRepository.save(new Estudiante("80" + i, "Lector " + i, Estudiante.ACTIVO)).getId());
        }
        ExecutorService pool = Executors.newFixedThreadPool(10);
        CountDownLatch salida = new CountDownLatch(1);
        List<Future<Prestamo>> futuros = new ArrayList<>();
        for (Long id : ids) {
            futuros.add(pool.submit(() -> { salida.await(); return prestamoService.registrarPrestamo(id, carga.getId()); }));
        }
        salida.countDown();
        for (Future<Prestamo> f : futuros) {
            f.get(30, TimeUnit.SECONDS);
        }
        pool.shutdown();

        assertEquals(80, ejemplaresDe(carga));
        assertEquals(20, prestamoRepository.count());
    }

    @Test
    @DisplayName("HTTP de punta a punta: POST libro 201, ISBN repetido 400 y aparece en GET")
    void flujoHttpLibros() throws Exception {
        String json = "{\"isbn\":\"978-5555\",\"titulo\":\"Docker\",\"autor\":\"Kane\",\"ejemplaresDisponibles\":1}";

        mockMvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("Ya existe un libro con el ISBN 978-5555"));
        mockMvc.perform(get("/api/libros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));
    }

    @Test
    @DisplayName("HTTP de punta a punta: estudiante INACTIVO no puede prestar (400)")
    void flujoHttpEstudianteInactivo() throws Exception {
        Estudiante inactivo = estudianteRepository.save(new Estudiante("70000003", "Carlos", Estudiante.INACTIVO));

        mockMvc.perform(post("/api/prestamos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estudianteId\":" + inactivo.getId() + ",\"libroId\":" + java.getId() + "}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("El estudiante no existe o no está ACTIVO"));
        assertEquals(2, ejemplaresDe(java));
    }
}
