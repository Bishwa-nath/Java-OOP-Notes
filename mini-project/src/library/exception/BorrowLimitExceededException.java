package library.exception;

/** Thrown when a member already holds the maximum number of items. */
public class BorrowLimitExceededException extends LibraryException {
    public BorrowLimitExceededException(String memberName, int limit) {
        super(memberName + " has reached the limit of " + limit + " items");
    }
}
