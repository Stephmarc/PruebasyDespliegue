package mockito;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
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
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** PrestamoService con repositorios simulados (@Mock + @InjectMocks), al estilo de MatriculaServiceTest. */
@ExtendWith(MockitoExtension.class)
class PrestamoServiceMockitoTest {

    @Mock EstudianteRepository estudianteRepository;
    @Mock LibroRepository libroRepository;
    @Mock PrestamoRepository prestamoRepository;
    @InjectMocks PrestamoService prestamoService;

    private Libro libro;
    private Estudiante estudiante;

    @BeforeEach
    void datos() {
        libro = new Libro("978-0134685991", "Java Efectivo", "Joshua Bloch", 3);
        libro.setId(1L);
        estudiante = new Estudiante("70000001", "Juan Perez", Estudiante.ACTIVO);
        estudiante.setId(1L);
    }

    @Test
    @DisplayName("Éxito: guarda el libro con un ejemplar menos y guarda el préstamo ACTIVO")
    void registrarPrestamo_exito_verificaSave() {
        // Arrange
        when(libroRepository.bloquearPorId(1L)).thenReturn(libro);
        when(estudianteRepository.findByIdAndEstado(1L, Estudiante.ACTIVO)).thenReturn(Optional.of(estudiante));
        when(prestamoRepository.countByEstudianteIdAndEstado(1L, Prestamo.ACTIVO)).thenReturn(0L);
        when(prestamoRepository.save(any(Prestamo.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Prestamo resultado = prestamoService.registrarPrestamo(1L, 1L);

        // Assert
        ArgumentCaptor<Prestamo> captor = ArgumentCaptor.forClass(Prestamo.class);
        verify(prestamoRepository, times(1)).save(captor.capture());
        verify(libroRepository, times(1)).save(libro);
        assertEquals(Prestamo.ACTIVO, captor.getValue().getEstado());
        assertEquals(estudiante, captor.getValue().getEstudiante());
        assertEquals(2, libro.getEjemplaresDisponibles());
        assertSame(captor.getValue(), resultado);
    }

    @Test
    @DisplayName("Rechazo: libro inexistente → no se guarda nada")
    void rechazo_libroInexistente_never() {
        when(libroRepository.bloquearPorId(99L)).thenReturn(null);

        assertThrows(RecursoNoEncontradoException.class, () -> prestamoService.registrarPrestamo(1L, 99L));

        verify(libroRepository, never()).save(any());
        verify(prestamoRepository, never()).save(any());
        verifyNoInteractions(estudianteRepository);
    }

    @Test
    @DisplayName("Rechazo: libro sin ejemplares → no se guarda nada")
    void rechazo_sinEjemplares_never() {
        libro.setEjemplaresDisponibles(0);
        when(libroRepository.bloquearPorId(1L)).thenReturn(libro);

        assertThrows(ReglaNegocioException.class, () -> prestamoService.registrarPrestamo(1L, 1L));

        verify(libroRepository, never()).save(any());
        verify(prestamoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Rechazo: estudiante INACTIVO → no se guarda nada")
    void rechazo_estudianteInactivo_never() {
        when(libroRepository.bloquearPorId(1L)).thenReturn(libro);
        when(estudianteRepository.findByIdAndEstado(1L, Estudiante.ACTIVO)).thenReturn(Optional.empty());

        assertThrows(ReglaNegocioException.class, () -> prestamoService.registrarPrestamo(1L, 1L));

        verify(prestamoRepository, never()).countByEstudianteIdAndEstado(any(), any());
        verify(prestamoRepository, never()).save(any());
        assertEquals(3, libro.getEjemplaresDisponibles());
    }

    @Test
    @DisplayName("Rechazo: 3 préstamos activos → no se guarda nada")
    void rechazo_tresPrestamos_never() {
        when(libroRepository.bloquearPorId(1L)).thenReturn(libro);
        when(estudianteRepository.findByIdAndEstado(1L, Estudiante.ACTIVO)).thenReturn(Optional.of(estudiante));
        when(prestamoRepository.countByEstudianteIdAndEstado(1L, Prestamo.ACTIVO)).thenReturn(3L);

        assertThrows(ReglaNegocioException.class, () -> prestamoService.registrarPrestamo(1L, 1L));

        verify(libroRepository, never()).save(any());
        verify(prestamoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Devolver: préstamo ACTIVO pasa a DEVUELTO y se guarda el libro con +1")
    void devolver_exito_verificaSave() {
        Prestamo prestamo = new Prestamo(estudiante, libro, LocalDate.now(), Prestamo.ACTIVO);
        when(prestamoRepository.findById(7L)).thenReturn(Optional.of(prestamo));
        when(libroRepository.bloquearPorId(1L)).thenReturn(libro);
        when(prestamoRepository.save(prestamo)).thenReturn(prestamo);

        Prestamo resultado = prestamoService.devolverLibro(7L);

        verify(libroRepository).save(libro);
        verify(prestamoRepository).save(prestamo);
        assertEquals(Prestamo.DEVUELTO, resultado.getEstado());
        assertEquals(4, libro.getEjemplaresDisponibles());
    }

    @Test
    @DisplayName("Devolver: préstamo inexistente → no se guarda nada")
    void devolver_inexistente_never() {
        when(prestamoRepository.findById(7L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> prestamoService.devolverLibro(7L));

        verify(libroRepository, never()).save(any());
        verify(prestamoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Listar delega en el repositorio")
    void listar() {
        when(prestamoRepository.findAll()).thenReturn(List.of(new Prestamo()));

        assertEquals(1, prestamoService.listar().size());
        verify(prestamoRepository).findAll();
    }
}
