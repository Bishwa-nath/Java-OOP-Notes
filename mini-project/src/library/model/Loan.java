package library.model;

/** One active borrowing: a Member has borrowed a LibraryItem on a given day. */
public class Loan {

    private final LibraryItem item;
    private final Member member;
    private final int borrowedOnDay;

    public Loan(LibraryItem item, Member member, int borrowedOnDay) {
        this.item = item;
        this.member = member;
        this.borrowedOnDay = borrowedOnDay;
    }

    public LibraryItem getItem() { return item; }

    public Member getMember() { return member; }

    public int getDueDay() {
        return borrowedOnDay + item.getLoanDays();     // polymorphism: each item type has its own period
    }

    public int daysLate(int returnDay) {
        return Math.max(0, returnDay - getDueDay());
    }

    @Override
    public String toString() {
        return member.getName() + " -> " + item.getTitle() + " (due day " + getDueDay() + ")";
    }
}
