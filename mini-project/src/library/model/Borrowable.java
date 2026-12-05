package library.model;

/** Contract: anything that can be lent out has a loan period and a late fee. */
public interface Borrowable {

    int getLoanDays();

    double getFeePerDay();

    default double calculateLateFee(int daysLate) {
        return daysLate <= 0 ? 0 : daysLate * getFeePerDay();
    }
}
