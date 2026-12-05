package library.exception;

/** Base class for business-rule problems. Checked: callers must handle it. */
public class LibraryException extends Exception {
    public LibraryException(String message) {
        super(message);
    }
}
