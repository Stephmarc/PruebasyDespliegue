package unitarias;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import upeu.bibliotech_v2.exception.RecursoNoEncontradoException;
import upeu.bibliotech_v2.exception.ReglaNegocioException;
import upeu.bibliotech_v2.model.Estudiante;
import upeu.bibliotech_v2.model.Libro;
import upeu.bibliotech_v2.model.Prestamo;
import upeu.bibliotech_v2.repository.EstudianteRepository;
import upeu.bibliotech_v2.repository.LibroRepository;
import upeu.bibliotech_v2.repository.PrestamoRepository;
import upeu.bibliotech_v2.service.PrestamoService;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Camino básico de devolverLibro() (RN-04).
 * Decisiones: D1 ¿el préstamo existe?  D2 ¿está ACTIVO?
 * Nodos: 1(D1) 2 3(D2) 4 5 6 · Aristas: 7 · V(G) = 7 - 6 + 2 = 3 = P + 1 (P = 2).
 */
@ExtendWith(MockitoExtension.class)
class DevolverLibroCaminoBasicoTest {

    @Mock EstudianteRepository estudianteRepository;
    @Mock LibroRepository libroRepository;
    @Mock PrestamoRepository prestamoRepository;
    @InjectMocks PrestamoService prestamoService;

    private Prestamo prestamoEn(String estado, Libro libro) {
        Prestamo p = new Prestamo(new Estudiante("70000001", "Juan Perez", Estudiante.ACTIVO),
                libro, LocalDate.now(), estado);
        p.setId(5L);
        return p;
    }

    @Test
    @DisplayName("Camino 1: 1-2-6 · el préstamo no existe")
    void camino1_prestamoNoExiste() {
        when(prestamoRepository.findById(5L)).thenReturn(Optional.empty());

        RecursoNoEncontradoException ex = assertThrows(RecursoNoEncontradoException.class,
                () -> prestamoService.devolverLibro(5L));

        assertEquals("El préstamo no existe", ex.getMessage());
    }

    @Test
    @DisplayName("Camino 2: 1-3-4-6 · el préstamo ya fue DEVUELTO")
    void camino2_yaDevuelto() {
        Libro libro = new Libro("978-1", "Clean Code", "Robert Martin", 1);
        when(prestamoRepository.findById(5L)).thenReturn(Optional.of(prestamoEn(Prestamo.DEVUELTO, libro)));

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> prestamoService.devolverLibro(5L));

        assertEquals("El préstamo ya fue devuelto", ex.getMessage());
        assertEquals(1, libro.getEjemplaresDisponibles());
    }

    @Test
    @DisplayName("Camino 3: 1-3-5-6 · devolución correcta, sube un ejemplar")
    void camino3_devolucionExitosa() {
        Libro libro = new Libro("978-1", "Clean Code", "Robert Martin", 0);
        when(prestamoRepository.findById(5L)).thenReturn(Optional.of(prestamoEn(Prestamo.ACTIVO, libro)));
        when(libroRepository.bloquearPorId(any())).thenReturn(libro);
        when(prestamoRepository.save(any(Prestamo.class))).thenAnswer(inv -> inv.getArgument(0));

        Prestamo resultado = prestamoService.devolverLibro(5L);

        assertEquals(Prestamo.DEVUELTO, resultado.getEstado());
        assertEquals(1, libro.getEjemplaresDisponibles());
    }
}
