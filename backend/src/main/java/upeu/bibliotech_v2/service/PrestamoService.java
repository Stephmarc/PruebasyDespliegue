package upeu.bibliotech_v2.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import upeu.bibliotech_v2.exception.RecursoNoEncontradoException;
import upeu.bibliotech_v2.exception.ReglaNegocioException;
import upeu.bibliotech_v2.model.Estudiante;
import upeu.bibliotech_v2.model.Libro;
import upeu.bibliotech_v2.model.Prestamo;
import upeu.bibliotech_v2.repository.EstudianteRepository;
import upeu.bibliotech_v2.repository.LibroRepository;
import upeu.bibliotech_v2.repository.PrestamoRepository;

import java.time.LocalDate;
import java.util.List;

@Service
public class PrestamoService {

    static final int MAXIMO_PRESTAMOS_ACTIVOS = 3;

    private final EstudianteRepository estudianteRepository;
    private final LibroRepository libroRepository;
    private final PrestamoRepository prestamoRepository;

    public PrestamoService(EstudianteRepository estudianteRepository,
                           LibroRepository libroRepository,
                           PrestamoRepository prestamoRepository) {
        this.estudianteRepository = estudianteRepository;
        this.libroRepository = libroRepository;
        this.prestamoRepository = prestamoRepository;
    }

    public List<Prestamo> listar() {
        return prestamoRepository.findAll();
    }

    /** RN-03: registrar préstamo. Evalúa D1..D4 en el orden de la consigna. Los números son los nodos del grafo. */
    @Transactional
    public Prestamo registrarPrestamo(Long estudianteId, Long libroId) {
        Libro libro = libroRepository.bloquearPorId(libroId);                                   // 1
        if (libro == null) {                                                                    // 1 (D1)
            throw new RecursoNoEncontradoException("El libro no existe");                       // 2
        }
        if (libro.getEjemplaresDisponibles() <= 0) {                                            // 3 (D2)
            throw new ReglaNegocioException("El libro no tiene ejemplares disponibles");        // 4
        }
        Estudiante estudiante = estudianteRepository
                .findByIdAndEstado(estudianteId, Estudiante.ACTIVO).orElse(null);               // 5
        if (estudiante == null) {                                                               // 5 (D3)
            throw new ReglaNegocioException("El estudiante no existe o no está ACTIVO");       // 6
        }
        long activos = prestamoRepository.countByEstudianteIdAndEstado(estudianteId, Prestamo.ACTIVO); // 7
        if (activos >= MAXIMO_PRESTAMOS_ACTIVOS) {                                              // 7 (D4)
            throw new ReglaNegocioException("El estudiante ya tiene 3 préstamos activos");     // 8
        }
        libro.setEjemplaresDisponibles(libro.getEjemplaresDisponibles() - 1);                   // 9
        libroRepository.save(libro);
        return prestamoRepository.save(
                new Prestamo(estudiante, libro, LocalDate.now(), Prestamo.ACTIVO));
    }                                                                                           // 10

    /** RN-04: devolver libro. Los números son los nodos del grafo. */
    @Transactional
    public Prestamo devolverLibro(Long prestamoId) {
        Prestamo prestamo = prestamoRepository.findById(prestamoId).orElse(null);               // 1
        if (prestamo == null) {                                                                 // 1 (D1)
            throw new RecursoNoEncontradoException("El préstamo no existe");                    // 2
        }
        if (!Prestamo.ACTIVO.equals(prestamo.getEstado())) {                                    // 3 (D2)
            throw new ReglaNegocioException("El préstamo ya fue devuelto");                     // 4
        }
        Libro libro = libroRepository.bloquearPorId(prestamo.getLibro().getId());               // 5
        libro.setEjemplaresDisponibles(libro.getEjemplaresDisponibles() + 1);
        libroRepository.save(libro);
        prestamo.setEstado(Prestamo.DEVUELTO);
        return prestamoRepository.save(prestamo);
    }                                                                                           // 6
}
