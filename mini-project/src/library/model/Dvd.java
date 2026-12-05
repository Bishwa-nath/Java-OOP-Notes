package library.model;

public class Dvd extends LibraryItem {

    private final int minutes;

    public Dvd(String title, int minutes) {
        super(title);
        this.minutes = minutes;
    }

    public int getMinutes() { return minutes; }

    @Override public String getType()      { return "DVD"; }
    @Override public int getLoanDays()     { return 3; }
    @Override public double getFeePerDay() { return 10.0; }

    @Override
    public String toString() {
        return super.toString() + " " + minutes + " min";
    }
}
