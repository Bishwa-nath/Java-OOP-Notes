package library.model;

import library.exception.ItemNotAvailableException;

/** Abstract parent of everything the library lends. Shares state and code; children fill in the rules. */
public abstract class LibraryItem implements Borrowable {

    private static int nextId = 1;            // static: one counter shared by all items

    private final int id;                     // final: never changes after creation
    private final String title;
    private boolean available = true;         // private: changed only through checkOut/checkIn

    protected LibraryItem(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be empty");
        }
        this.id = nextId++;
        this.title = title;
    }

    public abstract String getType();         // each child names itself

    public int getId() { return id; }

    public String getTitle() { return title; }

    public boolean isAvailable() { return available; }

    public void checkOut() throws ItemNotAvailableException {
        if (!available) {
            throw new ItemNotAvailableException(title);
        }
        available = false;
    }

    public void checkIn() {
        available = true;
    }

    @Override
    public String toString() {
        return "[" + getType() + " #" + id + "] " + title
                + " (" + (available ? "available" : "borrowed") + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return id == ((LibraryItem) o).id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
