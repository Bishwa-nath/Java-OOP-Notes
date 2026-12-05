package library.exception;

/** Thrown for an unknown member or item id. Unchecked: it means the caller passed a bad id. */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
