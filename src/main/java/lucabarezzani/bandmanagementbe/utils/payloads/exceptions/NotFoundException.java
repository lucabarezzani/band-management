package lucabarezzani.bandmanagementbe.utils.payloads.exceptions;

/**
 * NotFoundException
 */
public class NotFoundException extends RuntimeException {

    public NotFoundException() {
        super();
    }

    public NotFoundException(String message) {
        super(message);
    }
}
