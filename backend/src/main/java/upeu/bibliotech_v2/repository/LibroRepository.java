package upeu.bibliotech_v2.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import upeu.bibliotech_v2.model.Libro;

public interface LibroRepository extends JpaRepository<Libro, Long> {
    boolean existsByIsbn(String isbn);

    /** SELECT ... FOR UPDATE: evita la actualización perdida de ejemplares con préstamos simultáneos (hallazgo JMeter). */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from Libro l where l.id = :id")
    Libro bloquearPorId(@Param("id") Long id);
}
