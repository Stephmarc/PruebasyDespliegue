package upeu.bibliotech_v2.unitarias;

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

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Camino básico de registrarPrestamo() (RN-03).
 * Nodos: 1(D1) 2 3(D2) 4 5(D3) 6 7(D4) 8 9 10 · Aristas: 13 · V(G) = 13 - 10 + 2 = 5 = P + 1 (P = 4).
 * Un caso por camino independiente.
 */
@ExtendWith(MockitoExtension.class)
class RegistrarPrestamoCaminoBasicoTest {

    @Mock EstudianteRepository estudianteRepository;
    @Mock LibroRepository libroRepository;
    @Mock PrestamoRepository prestamoRepository;
    @InjectMocks PrestamoService prestamoService;

    private Libro libroCon(int ejemplares) {
        Libro libro = new Libro("978-1", "Clean Code", "Robert Martin", ejemplares);
        libro.setId(10L);
        return libro;
    }

    private Estudiante estudianteActivo() {
        Estudiante e = new Estudiante("70000001", "Juan Perez", Estudiante.ACTIVO);
        e.setId(1L);
        return e;
    }

    @Test
    @DisplayName("Camino 1: 1-2-10 · el libro no existe")
    void camino1_libroNoExiste() {
        when(libroRepository.findById(10L)).thenReturn(Optional.empty());

        RecursoNoEncontradoException ex = assertThrows(RecursoNoEncontradoException.class,
                () -> prestamoService.registrarPrestamo(1L, 10L));

        assertEquals("El libro no existe", ex.getMessage());
    }

    @Test
    @DisplayName("Camino 2: 1-3-4-10 · el libro no tiene ejemplares")
    void camino2_sinEjemplares() {
        when(libroRepository.findById(10L)).thenReturn(Optional.of(libroCon(0)));

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> prestamoService.registrarPrestamo(1L, 10L));

        assertEquals("El libro no tiene ejemplares disponibles", ex.getMessage());
    }

    @Test
    @DisplayName("Camino 3: 1-3-5-6-10 · el estudiante no está ACTIVO")
    void camino3_estudianteInactivo() {
        when(libroRepository.findById(10L)).thenReturn(Optional.of(libroCon(2)));
        when(estudianteRepository.findByIdAndEstado(1L, Estudiante.ACTIVO)).thenReturn(Optional.empty());

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> prestamoService.registrarPrestamo(1L, 10L));

        assertEquals("El estudiante no existe o no está ACTIVO", ex.getMessage());
    }

    @Test
    @DisplayName("Camino 4: 1-3-5-7-8-10 · el estudiante ya tiene 3 préstamos activos")
    void camino4_limiteDePrestamos() {
        when(libroRepository.findById(10L)).thenReturn(Optional.of(libroCon(2)));
        when(estudianteRepository.findByIdAndEstado(1L, Estudiante.ACTIVO)).thenReturn(Optional.of(estudianteActivo()));
        when(prestamoRepository.countByEstudianteIdAndEstado(1L, Prestamo.ACTIVO)).thenReturn(3L);

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> prestamoService.registrarPrestamo(1L, 10L));

        assertEquals("El estudiante ya tiene 3 préstamos activos", ex.getMessage());
    }

    @Test
    @DisplayName("Camino 5: 1-3-5-7-9-10 · préstamo registrado, baja un ejemplar")
    void camino5_prestamoExitoso() {
        Libro libro = libroCon(2);
        when(libroRepository.findById(10L)).thenReturn(Optional.of(libro));
        when(estudianteRepository.findByIdAndEstado(1L, Estudiante.ACTIVO)).thenReturn(Optional.of(estudianteActivo()));
        when(prestamoRepository.countByEstudianteIdAndEstado(1L, Prestamo.ACTIVO)).thenReturn(2L);
        when(prestamoRepository.save(any(Prestamo.class))).thenAnswer(inv -> inv.getArgument(0));

        Prestamo prestamo = prestamoService.registrarPrestamo(1L, 10L);

        assertEquals(Prestamo.ACTIVO, prestamo.getEstado());
        assertEquals(1, libro.getEjemplaresDisponibles());
    }
}
