package library.model;

public class Book extends LibraryItem {

    private final String author;

    public Book(String title, String author) {
        super(title);
        this.author = author;
    }

    public String getAuthor() { return author; }

    @Override public String getType()      { return "Book"; }
    @Override public int getLoanDays()     { return 14; }
    @Override public double getFeePerDay() { return 5.0; }

    @Override
    public String toString() {
        return super.toString() + " by " + author;
    }
}
