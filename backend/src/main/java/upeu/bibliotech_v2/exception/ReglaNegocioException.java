package upeu.bibliotech_v2.exception;

/** Se lanza cuando una regla de negocio (RN-01..RN-04) rechaza la operación. Responde 400. */
public class ReglaNegocioException extends RuntimeException {
    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
