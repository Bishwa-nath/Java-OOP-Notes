package library.model;

public class Magazine extends LibraryItem {

    private final int issueNumber;

    public Magazine(String title, int issueNumber) {
        super(title);
        this.issueNumber = issueNumber;
    }

    public int getIssueNumber() { return issueNumber; }

    @Override public String getType()      { return "Magazine"; }
    @Override public int getLoanDays()     { return 7; }
    @Override public double getFeePerDay() { return 2.0; }

    @Override
    public String toString() {
        return super.toString() + " issue " + issueNumber;
    }
}
