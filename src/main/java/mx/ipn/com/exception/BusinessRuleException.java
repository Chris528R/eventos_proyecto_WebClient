package mx.ipn.com.exception;

/**
 * Se lanza cuando se viola una regla de negocio, p. ej. cupo lleno o registro duplicado (HTTP 409).
 */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
