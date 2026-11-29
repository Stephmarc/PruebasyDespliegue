package integracion;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import upeu.bibliotech_v2.BibliotechV2Application;
import org.springframework.test.web.servlet.MockMvc;
import upeu.bibliotech_v2.controller.EstudianteController;
import upeu.bibliotech_v2.controller.PrestamoController;
import upeu.bibliotech_v2.exception.RecursoNoEncontradoException;
import upeu.bibliotech_v2.exception.ReglaNegocioException;
import upeu.bibliotech_v2.model.Estudiante;
import upeu.bibliotech_v2.model.Libro;
import upeu.bibliotech_v2.model.Prestamo;
import upeu.bibliotech_v2.service.EstudianteService;
import upeu.bibliotech_v2.service.PrestamoService;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** @WebMvcTest de los controladores de préstamos y estudiantes. */
@WebMvcTest({PrestamoController.class, EstudianteController.class})
@ContextConfiguration(classes = BibliotechV2Application.class)
class PrestamoYEstudianteControllerIT {

    @Autowired MockMvc mockMvc;
    @MockitoBean PrestamoService prestamoService;
    @MockitoBean EstudianteService estudianteService;

    private Prestamo prestamo(String estado) {
        Prestamo p = new Prestamo(new Estudiante("70000001", "Juan Perez", "ACTIVO"),
                new Libro("978-1", "Clean Code", "Robert Martin", 1), LocalDate.of(2026, 11, 28), estado);
        p.setId(3L);
        return p;
    }

    @Test
    @DisplayName("POST /api/prestamos válido → 201")
    void registrarPrestamo_201() throws Exception {
        when(prestamoService.registrarPrestamo(1L, 1L)).thenReturn(prestamo("ACTIVO"));

        mockMvc.perform(post("/api/prestamos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estudianteId\":1,\"libroId\":1}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("ACTIVO"))
                .andExpect(jsonPath("$.libro.isbn").value("978-1"));
    }

    @Test
    @DisplayName("POST /api/prestamos rechazado por RN-03 → 400 con mensaje")
    void registrarPrestamo_400() throws Exception {
        when(prestamoService.registrarPrestamo(1L, 3L))
                .thenThrow(new ReglaNegocioException("El libro no tiene ejemplares disponibles"));

        mockMvc.perform(post("/api/prestamos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estudianteId\":1,\"libroId\":3}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("El libro no tiene ejemplares disponibles"));
    }

    @Test
    @DisplayName("PUT /api/prestamos/{id}/devolucion → 200 DEVUELTO")
    void devolver_200() throws Exception {
        when(prestamoService.devolverLibro(3L)).thenReturn(prestamo("DEVUELTO"));

        mockMvc.perform(put("/api/prestamos/3/devolucion"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("DEVUELTO"));
    }

    @Test
    @DisplayName("PUT /api/prestamos/{id}/devolucion inexistente → 404")
    void devolver_404() throws Exception {
        when(prestamoService.devolverLibro(999L)).thenThrow(new RecursoNoEncontradoException("El préstamo no existe"));

        mockMvc.perform(put("/api/prestamos/999/devolucion"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("El préstamo no existe"));
    }

    @Test
    @DisplayName("GET /api/prestamos → 200")
    void listarPrestamos_200() throws Exception {
        when(prestamoService.listar()).thenReturn(List.of(prestamo("ACTIVO")));

        mockMvc.perform(get("/api/prestamos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(3));
    }

    @Test
    @DisplayName("POST /api/estudiantes → 201 con estado ACTIVO")
    void registrarEstudiante_201() throws Exception {
        Estudiante guardado = new Estudiante("70123456", "Ana Torres", "ACTIVO");
        guardado.setId(9L);
        when(estudianteService.registrar(any(Estudiante.class))).thenReturn(guardado);

        mockMvc.perform(post("/api/estudiantes").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dni\":\"70123456\",\"nombre\":\"Ana Torres\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("ACTIVO"));
    }

    @Test
    @DisplayName("GET /api/estudiantes → 200")
    void listarEstudiantes_200() throws Exception {
        when(estudianteService.listar()).thenReturn(List.of(new Estudiante("70123456", "Ana Torres", "ACTIVO")));

        mockMvc.perform(get("/api/estudiantes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].dni").value("70123456"));
    }
}
