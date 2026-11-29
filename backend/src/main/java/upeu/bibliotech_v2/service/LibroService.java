package upeu.bibliotech_v2.service;

import org.springframework.stereotype.Service;
import upeu.bibliotech_v2.exception.RecursoNoEncontradoException;
import upeu.bibliotech_v2.exception.ReglaNegocioException;
import upeu.bibliotech_v2.model.Libro;
import upeu.bibliotech_v2.repository.LibroRepository;

import java.util.List;

@Service
public class LibroService {

    private final LibroRepository libroRepository;

    public LibroService(LibroRepository libroRepository) {
        this.libroRepository = libroRepository;
    }

    public List<Libro> listar() {
        return libroRepository.findAll();
    }

    public Libro buscar(Long id) {
        return libroRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("El libro no existe"));
    }

    /** RN-01: registrar libro. */
    public Libro registrar(Libro libro) {
        ValidadorReglas.validarLibro(libro);
        String isbn = libro.getIsbn().trim();
        if (libroRepository.existsByIsbn(isbn)) {
            throw new ReglaNegocioException("Ya existe un libro con el ISBN " + isbn);
        }
        libro.setId(null);
        libro.setIsbn(isbn);
        libro.setTitulo(libro.getTitulo().trim());
        libro.setAutor(libro.getAutor().trim());
        return libroRepository.save(libro);
    }
}
