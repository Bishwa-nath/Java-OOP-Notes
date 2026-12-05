package library.exception;

/** Thrown when someone tries to borrow an item that is already borrowed. */
public class ItemNotAvailableException extends LibraryException {
    public ItemNotAvailableException(String title) {
        super("Item is already borrowed: " + title);
    }
}
