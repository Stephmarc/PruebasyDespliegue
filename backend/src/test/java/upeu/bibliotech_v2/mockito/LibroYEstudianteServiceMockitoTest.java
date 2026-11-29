package upeu.bibliotech_v2.mockito;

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
import upeu.bibliotech_v2.repository.EstudianteRepository;
import upeu.bibliotech_v2.repository.LibroRepository;
import upeu.bibliotech_v2.service.EstudianteService;
import upeu.bibliotech_v2.service.LibroService;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Unicidad de ISBN (RN-01) y DNI (RN-02): necesita el repositorio, por eso se simula. */
@ExtendWith(MockitoExtension.class)
class LibroYEstudianteServiceMockitoTest {

    @Mock LibroRepository libroRepository;
    @Mock EstudianteRepository estudianteRepository;
    @InjectMocks LibroService libroService;
    @InjectMocks EstudianteService estudianteService;

    @Test
    @DisplayName("RN-01: libro válido se guarda con datos sin espacios extra")
    void registrarLibro_exito() {
        Libro libro = new Libro(" 978-1 ", " Clean Code ", " Robert Martin ", 2);
        when(libroRepository.existsByIsbn("978-1")).thenReturn(false);
        when(libroRepository.save(libro)).thenReturn(libro);

        Libro guardado = libroService.registrar(libro);

        verify(libroRepository).save(libro);
        assertEquals("978-1", guardado.getIsbn());
        assertEquals("Clean Code", guardado.getTitulo());
    }

    @Test
    @DisplayName("RN-01: ISBN duplicado se rechaza sin guardar")
    void registrarLibro_isbnDuplicado_never() {
        when(libroRepository.existsByIsbn("978-1")).thenReturn(true);

        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> libroService.registrar(new Libro("978-1", "Otro", "Autor", 1)));

        assertEquals("Ya existe un libro con el ISBN 978-1", ex.getMessage());
        verify(libroRepository, never()).save(any());
    }

    @Test
    @DisplayName("RN-01: dato inválido no consulta ni guarda en el repositorio")
    void registrarLibro_invalido_never() {
        assertThrows(ReglaNegocioException.class,
                () -> libroService.registrar(new Libro("978-1", "Titulo", "Autor", -3)));

        verifyNoInteractions(libroRepository);
    }

    @Test
    @DisplayName("Buscar libro inexistente lanza 404")
    void buscarLibro_noExiste() {
        when(libroRepository.findById(50L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> libroService.buscar(50L));
    }

    @Test
    @DisplayName("Listar libros delega en el repositorio")
    void listarLibros() {
        when(libroRepository.findAll()).thenReturn(List.of(new Libro("1", "A", "B", 1)));

        assertEquals(1, libroService.listar().size());
    }

    @Test
    @DisplayName("RN-02: el estado inicial es ACTIVO aunque se envíe otro")
    void registrarEstudiante_estadoInicialActivo() {
        Estudiante estudiante = new Estudiante("70123456", "Ana Torres", Estudiante.INACTIVO);
        when(estudianteRepository.existsByDni("70123456")).thenReturn(false);
        when(estudianteRepository.save(estudiante)).thenReturn(estudiante);

        Estudiante guardado = estudianteService.registrar(estudiante);

        verify(estudianteRepository).save(estudiante);
        assertEquals(Estudiante.ACTIVO, guardado.getEstado());
    }

    @Test
    @DisplayName("RN-02: DNI duplicado se rechaza sin guardar")
    void registrarEstudiante_dniDuplicado_never() {
        when(estudianteRepository.existsByDni("70123456")).thenReturn(true);

        assertThrows(ReglaNegocioException.class,
                () -> estudianteService.registrar(new Estudiante("70123456", "Otro", null)));

        verify(estudianteRepository, never()).save(any());
    }

    @Test
    @DisplayName("Listar estudiantes delega en el repositorio")
    void listarEstudiantes() {
        when(estudianteRepository.findAll()).thenReturn(List.of());

        assertTrue(estudianteService.listar().isEmpty());
    }
}
