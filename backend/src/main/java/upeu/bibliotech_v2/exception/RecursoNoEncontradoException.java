package upeu.bibliotech_v2.exception;

/** Se lanza cuando el libro, estudiante o préstamo buscado no existe. Responde 404. */
public class RecursoNoEncontradoException extends RuntimeException {
    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
