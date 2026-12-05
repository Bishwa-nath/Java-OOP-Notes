package library.service;

import library.exception.BorrowLimitExceededException;
import library.exception.ItemNotAvailableException;
import library.exception.LibraryException;
import library.exception.NotFoundException;
import library.model.Loan;
import library.model.LibraryItem;
import library.model.Member;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The heart of the project. A Library HAS items, members, and loans (composition). */
public class Library {

    private final String name;
    private final Map<Integer, LibraryItem> items = new LinkedHashMap<>();
    private final Map<Integer, Member> members = new LinkedHashMap<>();
    private final List<Loan> activeLoans = new ArrayList<>();
    private final NotificationService notifier;     // injected through the constructor
    private double totalFeesCollected = 0;

    public Library(String name, NotificationService notifier) {
        this.name = name;
        this.notifier = notifier;
    }

    // ---------- setup ----------

    public void addItem(LibraryItem item) {
        items.put(item.getId(), item);
    }

    public Member registerMember(String memberName) {
        Member member = new Member(memberName);
        members.put(member.getId(), member);
        return member;
    }

    // ---------- main operations ----------

    public Loan borrowItem(int memberId, int itemId, int today)
            throws LibraryException {
        Member member = findMember(memberId);
        LibraryItem item = findItem(itemId);

        if (countActiveLoans(member) >= Member.MAX_ITEMS) {
            throw new BorrowLimitExceededException(member.getName(), Member.MAX_ITEMS);
        }
        item.checkOut();                              // may throw ItemNotAvailableException

        Loan loan = new Loan(item, member, today);
        activeLoans.add(loan);
        notifier.send(member, "You borrowed '" + item.getTitle()
                + "'. Due on day " + loan.getDueDay());
        return loan;
    }

    public double returnItem(int memberId, int itemId, int today) {
        Loan loan = findActiveLoan(memberId, itemId);
        activeLoans.remove(loan);
        loan.getItem().checkIn();

        int late = loan.daysLate(today);
        double fee = loan.getItem().calculateLateFee(late);
        totalFeesCollected += fee;

        if (fee > 0) {
            notifier.send(loan.getMember(), "'" + loan.getItem().getTitle()
                    + "' is " + late + " day(s) late. Fee: " + fee);
        } else {
            notifier.send(loan.getMember(), "'" + loan.getItem().getTitle()
                    + "' returned on time. Thank you!");
        }
        return fee;
    }

    // ---------- queries ----------

    public List<LibraryItem> search(String keyword) {
        List<LibraryItem> result = new ArrayList<>();
        for (LibraryItem item : items.values()) {
            if (item.getTitle().toLowerCase().contains(keyword.toLowerCase())) {
                result.add(item);
            }
        }
        return result;
    }

    public List<LibraryItem> getAllItems() {
        return Collections.unmodifiableList(new ArrayList<>(items.values()));   // defensive copy
    }

    public double getTotalFeesCollected() {
        return totalFeesCollected;
    }

    public void printCatalog() {
        System.out.println(name + " catalog:");
        for (LibraryItem item : items.values()) {
            System.out.println("  " + item);
        }
    }

    public void printStatus() {
        System.out.println(name + ": " + items.size() + " items, " + members.size()
                + " members, " + activeLoans.size() + " active loans, fees collected = "
                + totalFeesCollected);
    }

    // ---------- private helpers ----------

    private Member findMember(int memberId) {
        Member member = members.get(memberId);
        if (member == null) {
            throw new NotFoundException("Member not found: " + memberId);
        }
        return member;
    }

    private LibraryItem findItem(int itemId) {
        LibraryItem item = items.get(itemId);
        if (item == null) {
            throw new NotFoundException("Item not found: " + itemId);
        }
        return item;
    }

    private Loan findActiveLoan(int memberId, int itemId) {
        for (Loan loan : activeLoans) {
            if (loan.getMember().getId() == memberId && loan.getItem().getId() == itemId) {
                return loan;
            }
        }
        throw new NotFoundException("No active loan for member " + memberId + " and item " + itemId);
    }

    private int countActiveLoans(Member member) {
        int count = 0;
        for (Loan loan : activeLoans) {
            if (loan.getMember().equals(member)) {
                count++;
            }
        }
        return count;
    }
}
