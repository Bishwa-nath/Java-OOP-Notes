package library.app;

import library.exception.LibraryException;
import library.exception.NotFoundException;
import library.model.Book;
import library.model.Dvd;
import library.model.LibraryItem;
import library.model.Magazine;
import library.model.Member;
import library.service.ConsoleNotifier;
import library.service.Library;

import java.util.List;

public class Main {

    public static void main(String[] args) {
        // Composition + dependency injection: the library receives its notifier.
        Library library = new Library("City Library", new ConsoleNotifier());

        Book cleanCode = new Book("Clean Code", "Robert C. Martin");
        Book effectiveJava = new Book("Effective Java", "Joshua Bloch");
        Magazine techMonthly = new Magazine("Tech Monthly", 42);
        Dvd insideJava = new Dvd("Inside Java", 95);

        library.addItem(cleanCode);
        library.addItem(effectiveJava);
        library.addItem(techMonthly);
        library.addItem(insideJava);

        Member ayesha = library.registerMember("Ayesha");
        Member rahim = library.registerMember("Rahim");

        section("1. Catalog");
        library.printCatalog();

        section("2. Borrowing (day 1-3)");
        borrow(library, ayesha, cleanCode, 1);       // OK
        borrow(library, rahim, cleanCode, 1);        // already borrowed
        borrow(library, ayesha, insideJava, 2);      // OK (her second item)
        borrow(library, ayesha, techMonthly, 3);     // limit reached

        section("3. Returning");
        giveBack(library, ayesha, insideJava, 9);    // due day 5 -> 4 days late
        giveBack(library, ayesha, cleanCode, 10);    // due day 15 -> on time
        giveBack(library, ayesha, cleanCode, 11);    // already returned

        section("4. Search (case-insensitive)");
        List<LibraryItem> found = library.search("JAVA");
        for (LibraryItem item : found) {
            System.out.println("  " + item);
        }

        section("5. Bad ids");
        try {
            library.borrowItem(9999, cleanCode.getId(), 5);
        } catch (NotFoundException | LibraryException e) {
            System.out.println("  Error: " + e.getMessage());
        }

        section("6. Polymorphism: fee for 3 days late");
        for (LibraryItem item : library.getAllItems()) {
            System.out.println("  " + item.getType() + " '" + item.getTitle() + "' -> "
                    + item.calculateLateFee(3));
        }

        section("7. Status");
        library.printStatus();
    }

    private static void borrow(Library library, Member member, LibraryItem item, int day) {
        System.out.println("Day " + day + ": " + member.getName() + " borrows " + item.getTitle());
        try {
            library.borrowItem(member.getId(), item.getId(), day);
        } catch (LibraryException e) {
            System.out.println("  Error: " + e.getMessage());
        }
    }

    private static void giveBack(Library library, Member member, LibraryItem item, int day) {
        System.out.println("Day " + day + ": " + member.getName() + " returns " + item.getTitle());
        try {
            library.returnItem(member.getId(), item.getId(), day);
        } catch (NotFoundException e) {
            System.out.println("  Error: " + e.getMessage());
        }
    }

    private static void section(String title) {
        System.out.println();
        System.out.println("=== " + title + " ===");
    }
}
