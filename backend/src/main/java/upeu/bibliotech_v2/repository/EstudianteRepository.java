package upeu.bibliotech_v2.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import upeu.bibliotech_v2.model.Estudiante;

import java.util.Optional;

public interface EstudianteRepository extends JpaRepository<Estudiante, Long> {
    boolean existsByDni(String dni);

    /** Devuelve el estudiante solo si existe y tiene el estado indicado. */
    Optional<Estudiante> findByIdAndEstado(Long id, String estado);
}
