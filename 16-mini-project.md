# Mini Project - Library Management System

> **Level:** Intermediate | **Prerequisites:** Topics 1-15 (this project uses all of them)

## Table of Contents
1. [Project Overview](#1-project-overview)
2. [Requirements](#2-requirements)
3. [Which Topic Is Used Where](#3-which-topic-is-used-where)
4. [Project Structure](#4-project-structure)
5. [Class Design](#5-class-design)
6. [Build Order (Step by Step)](#6-build-order-step-by-step)
7. [Full Source Code](#7-full-source-code)
8. [How to Compile and Run](#8-how-to-compile-and-run)
9. [Expected Output and Walkthrough](#9-expected-output-and-walkthrough)
10. [Design Decisions Explained](#10-design-decisions-explained)
11. [Tips and Tricks](#11-tips-and-tricks)
12. [Common Mistakes](#12-common-mistakes)
13. [Interview Questions and Answers (About Your Project)](#13-interview-questions-and-answers-about-your-project)
14. [Extension Challenges](#14-extension-challenges)
15. [Summary](#15-summary)

---

## 1. Project Overview

You will build a small **console-based Library Management System**. Members borrow and return books, magazines, and DVDs. The library enforces rules (borrowing limit, one borrower per item) and charges late fees that depend on the type of item.

> **Real-life picture:** Think of your local library. The librarian keeps a catalog, registers members, lends items, and collects fines. The librarian does not care *how* a book is printed, only that it can be borrowed and returned. Each rule in the real library becomes a class or method in your code.

**Why this project?** It is small enough to finish in a few hours, but it naturally needs **every OOP idea you learned**. Building it proves you can combine the topics, not just use them one by one. It is also an excellent project to show in interviews and on GitHub.

---

## 2. Requirements

**Functional**
1. The library holds three kinds of items: **Book**, **Magazine**, **DVD**.
2. Each item has a unique id, a title, and an availability status.
3. A **member** can borrow at most **2 items** at a time.
4. An item that is already borrowed cannot be borrowed again.
5. Each item type has its own **loan period** and **late fee per day**:

| Item | Loan period | Late fee per day |
|---|:---:|:---:|
| Book | 14 days | 5.0 |
| Magazine | 7 days | 2.0 |
| DVD | 3 days | 10.0 |

6. Returning an item late calculates a fee. Returning on time costs nothing.
7. The member gets a **notification** for each borrow and return.
8. You can **search** items by title (case-insensitive).

**Technical**
- Pure Java, no libraries, console output only.
- Time is modeled with simple **day numbers** (day 1, day 2, ...) so the output is the same on every run.

---

## 3. Which Topic Is Used Where

| # | Topic | Where it appears in the project |
|---|---|---|
| 1 | What is OOP | The whole design: real-world things become objects with state and behavior |
| 2 | Class and Object | `Library`, `Member`, `Loan`, `Book`, ... and the objects created in `Main` |
| 3 | Field and Method | Fields like `title`, `available`; methods like `borrowItem()`, `checkOut()` |
| 4 | Constructor | `Book(title, author)`, `Library(name, notifier)`, validation in constructors |
| 5 | `this` keyword | `this.id = nextId++;`, `this.author = author;` |
| 6 | Encapsulation | All fields `private`; `available` changes only through `checkOut()` / `checkIn()`; defensive copy in `getAllItems()` |
| 7 | Inheritance | `Book`, `Magazine`, `Dvd` extend `LibraryItem`; `super(title)`; `super.toString()` |
| 8 | Polymorphism | `LibraryItem` references hold any item; `getLoanDays()` and `getFeePerDay()` behave per type; overridden `toString()` |
| 9 | Abstraction | `LibraryItem` is `abstract` with `abstract String getType()` |
| 10 | Interface | `Borrowable` (with a `default` method) and `NotificationService` |
| 11 | `static` and `final` | `static int nextId` counter, `static final int MAX_ITEMS`, `final` fields |
| 12 | Access modifiers | `private` fields, `protected` constructor, `public` API, `private` helpers in `Library`, separate packages |
| 13 | `Object` class | `toString()`, `equals()`, `hashCode()` in `LibraryItem` and `Member` |
| 14 | Composition vs Inheritance | `Library` **has** items/members/loans; `Loan` **has** an item and a member; `Library` **has** a `NotificationService` injected |
| 15 | Exception handling | `LibraryException` (checked) with two subclasses, `NotFoundException` (unchecked), `throws`, multi-catch |

---

## 4. Project Structure

```
mini-project/
└── src/
    └── library/
        ├── app/
        │   └── Main.java                       // runs the demo
        ├── exception/
        │   ├── LibraryException.java           // checked base exception
        │   ├── ItemNotAvailableException.java
        │   ├── BorrowLimitExceededException.java
        │   └── NotFoundException.java          // unchecked
        ├── model/
        │   ├── Borrowable.java                 // interface
        │   ├── LibraryItem.java                // abstract class
        │   ├── Book.java
        │   ├── Magazine.java
        │   ├── Dvd.java
        │   ├── Member.java
        │   └── Loan.java
        └── service/
            ├── NotificationService.java        // interface
            ├── ConsoleNotifier.java
            └── Library.java                    // the main logic
```

**Why four packages?** Each package has one job: `model` holds the data classes, `exception` the errors, `service` the logic, and `app` the entry point. This is a small version of how real projects are organized, and it makes access modifiers meaningful (Topic 12).

---

## 5. Class Design

```
             <<interface>>
              Borrowable
      getLoanDays(), getFeePerDay(),
      default calculateLateFee(days)
                  ^
                  | implements
          <<abstract>> LibraryItem
   - id (final), title, available
   + checkOut(), checkIn(), getType() (abstract)
        ^            ^            ^
        |            |            |
      Book        Magazine        Dvd
    (author)    (issueNumber)  (minutes)


   Member               Loan
   - id, name           - item (LibraryItem)
   MAX_ITEMS = 2        - member (Member)
                        - borrowedOnDay

   <<interface>> NotificationService
            ^
            | implements
      ConsoleNotifier

   Library  HAS-A  Map<Integer, LibraryItem>
            HAS-A  Map<Integer, Member>
            HAS-A  List<Loan>
            HAS-A  NotificationService   (injected)

   Exceptions:
   Exception -> LibraryException -> ItemNotAvailableException
                                 -> BorrowLimitExceededException
   RuntimeException -> NotFoundException
```

**Reading the diagram:** an arrow with "implements" means the class promises the interface's methods. A triangle arrow up means "extends". "HAS-A" means composition: the `Library` holds those objects as fields.

---

## 6. Build Order (Step by Step)

Build from the **bottom up** (things with no dependencies first). Compile after every step.

| Step | What to build | Why this order |
|---|---|---|
| 1 | Exceptions: `LibraryException`, `ItemNotAvailableException`, `BorrowLimitExceededException`, `NotFoundException` | Everything else may throw them; they depend on nothing |
| 2 | Interface `Borrowable` | A tiny contract used by the item hierarchy |
| 3 | Abstract class `LibraryItem` | The shared parent: id counter, title, availability, `checkOut`/`checkIn`, `equals`/`hashCode`/`toString` |
| 4 | `Book`, `Magazine`, `Dvd` | Each fills in `getType()`, `getLoanDays()`, `getFeePerDay()` |
| 5 | `Member` and `Loan` | Simple data classes that use the items |
| 6 | `NotificationService` and `ConsoleNotifier` | The notification contract and one implementation |
| 7 | `Library` | Combines everything: borrow, return, search |
| 8 | `Main` | A demo that exercises every rule, including the errors |

**Tip:** After step 4, write a tiny `main` that creates one item of each type and prints it. If that prints correctly, your hierarchy is right before you add more.

---

## 7. Full Source Code

Every file below is complete and compiles. The comments point out which OOP idea each part shows.

### 7.1 Exceptions

**`library/exception/LibraryException.java`**
```java
package library.exception;

/** Base class for business-rule problems. Checked: callers must handle it. */
public class LibraryException extends Exception {
    public LibraryException(String message) {
        super(message);
    }
}
```

**`library/exception/ItemNotAvailableException.java`**
```java
package library.exception;

/** Thrown when someone tries to borrow an item that is already borrowed. */
public class ItemNotAvailableException extends LibraryException {
    public ItemNotAvailableException(String title) {
        super("Item is already borrowed: " + title);
    }
}
```

**`library/exception/BorrowLimitExceededException.java`**
```java
package library.exception;

/** Thrown when a member already holds the maximum number of items. */
public class BorrowLimitExceededException extends LibraryException {
    public BorrowLimitExceededException(String memberName, int limit) {
        super(memberName + " has reached the limit of " + limit + " items");
    }
}
```

**`library/exception/NotFoundException.java`**
```java
package library.exception;

/** Thrown for an unknown member or item id. Unchecked: it means the caller passed a bad id. */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
```

### 7.2 Model

**`library/model/Borrowable.java`**
```java
package library.model;

/** Contract: anything that can be lent out has a loan period and a late fee. */
public interface Borrowable {

    int getLoanDays();

    double getFeePerDay();

    default double calculateLateFee(int daysLate) {
        return daysLate <= 0 ? 0 : daysLate * getFeePerDay();
    }
}
```

**`library/model/LibraryItem.java`**
```java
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
```

**`library/model/Book.java`**
```java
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
```

**`library/model/Magazine.java`**
```java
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
```

**`library/model/Dvd.java`**
```java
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
```

**`library/model/Member.java`**
```java
package library.model;

public class Member {

    public static final int MAX_ITEMS = 2;    // static final: a constant rule of the library

    private static int nextId = 1000;

    private final int id;
    private final String name;

    public Member(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        this.id = nextId++;
        this.name = name;
    }

    public int getId() { return id; }

    public String getName() { return name; }

    @Override
    public String toString() {
        return "Member{id=" + id + ", name='" + name + "'}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return id == ((Member) o).id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
```

**`library/model/Loan.java`**
```java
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
```

### 7.3 Service

**`library/service/NotificationService.java`**
```java
package library.service;

import library.model.Member;

/** Contract for sending messages. Library depends on this interface, not on a concrete class. */
public interface NotificationService {
    void send(Member member, String message);
}
```

**`library/service/ConsoleNotifier.java`**
```java
package library.service;

import library.model.Member;

public class ConsoleNotifier implements NotificationService {

    @Override
    public void send(Member member, String message) {
        System.out.println("  >> To " + member.getName() + ": " + message);
    }
}
```

**`library/service/Library.java`**
```java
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
```

### 7.4 App

**`library/app/Main.java`**
```java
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
```

---

## 8. How to Compile and Run

From the `mini-project` folder:

**Linux / macOS**
```bash
javac -d out $(find src -name "*.java")
java -cp out library.app.Main
```

**Windows (PowerShell)**
```powershell
javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out library.app.Main
```

**In an IDE (IntelliJ / Eclipse / VS Code):** open the `mini-project` folder, mark `src` as the source root, and run `library.app.Main`.

**Requirement:** JDK 16 or newer.

---

## 9. Expected Output and Walkthrough

```

=== 1. Catalog ===
City Library catalog:
  [Book #1] Clean Code (available) by Robert C. Martin
  [Book #2] Effective Java (available) by Joshua Bloch
  [Magazine #3] Tech Monthly (available) issue 42
  [DVD #4] Inside Java (available) 95 min

=== 2. Borrowing (day 1-3) ===
Day 1: Ayesha borrows Clean Code
  >> To Ayesha: You borrowed 'Clean Code'. Due on day 15
Day 1: Rahim borrows Clean Code
  Error: Item is already borrowed: Clean Code
Day 2: Ayesha borrows Inside Java
  >> To Ayesha: You borrowed 'Inside Java'. Due on day 5
Day 3: Ayesha borrows Tech Monthly
  Error: Ayesha has reached the limit of 2 items

=== 3. Returning ===
Day 9: Ayesha returns Inside Java
  >> To Ayesha: 'Inside Java' is 4 day(s) late. Fee: 40.0
Day 10: Ayesha returns Clean Code
  >> To Ayesha: 'Clean Code' returned on time. Thank you!
Day 11: Ayesha returns Clean Code
  Error: No active loan for member 1000 and item 1

=== 4. Search (case-insensitive) ===
  [Book #2] Effective Java (available) by Joshua Bloch
  [DVD #4] Inside Java (available) 95 min

=== 5. Bad ids ===
  Error: Member not found: 9999

=== 6. Polymorphism: fee for 3 days late ===
  Book 'Clean Code' -> 15.0
  Book 'Effective Java' -> 15.0
  Magazine 'Tech Monthly' -> 6.0
  DVD 'Inside Java' -> 30.0

=== 7. Status ===
City Library: 4 items, 2 members, 0 active loans, fees collected = 40.0
```

**What each section proves**

| Section | What happens | Concept demonstrated |
|---|---|---|
| 1. Catalog | Four items print, each with its own extra detail (author, issue, minutes) | Polymorphic `toString()` via `super.toString()` |
| 2. Day 1, Ayesha | Borrows *Clean Code*; due day **15** (1 + 14) | `getLoanDays()` for a Book; notification through an interface |
| 2. Day 1, Rahim | Same book again: **"already borrowed"** | Checked `ItemNotAvailableException` thrown by `checkOut()` and caught in `Main` |
| 2. Day 2, Ayesha | Borrows *Inside Java*; due day **5** (2 + 3) | A DVD has a shorter loan period than a Book |
| 2. Day 3, Ayesha | Third item refused: **limit of 2** | `Member.MAX_ITEMS` (`static final`) and `BorrowLimitExceededException` |
| 3. Day 9 return | Due day 5, returned day 9: 4 days late x 10.0 = **40.0** | DVD fee per day through the interface's `default` method |
| 3. Day 10 return | Due day 15: on time, no fee | Late-day math: `Math.max(0, returnDay - dueDay)` |
| 3. Day 11 return | Returning again: **no active loan** | Unchecked `NotFoundException` |
| 4. Search "JAVA" | Finds two items | Case-insensitive search, items of different types in one `List<LibraryItem>` |
| 5. Bad ids | Member 9999: **not found** | Multi-catch `NotFoundException \| LibraryException` |
| 6. Fees for 3 days late | Book 15.0, Magazine 6.0, DVD 30.0 | **Polymorphism**: same call `calculateLateFee(3)`, different result per type |
| 7. Status | 0 active loans, fees collected 40.0 | State is updated correctly across all operations |

---

## 10. Design Decisions Explained

**Why is `LibraryItem` abstract?**
A generic "library item" does not exist in real life. You can hold a book or a DVD, never just an "item". Abstract also forces every new item type to declare its own type, loan period, and fee (Topic 9).

**Why does `LibraryItem` implement `Borrowable` instead of repeating the methods?**
`Borrowable` is the *capability* ("can be lent"). The abstract class gets the capability once, and the `default` method `calculateLateFee` is written once for all items. Concrete classes only supply the numbers.

**Why can't outsiders set `available` directly?**
If `available` were public, any code could mark a borrowed item as free and break the rule "one borrower at a time". Only `checkOut()` and `checkIn()` can change it, and `checkOut()` refuses when the item is not available (Topic 6).

**Why is the id counter `static` and the id `final`?**
The counter must be shared by all items so ids never repeat (`static`). Once an item has an id it must never change (`final`).

**Why does `Library` receive a `NotificationService` in its constructor?**
This is composition with an interface (dependency injection). Today it prints to the console. Tomorrow you can pass an `EmailNotifier` or a `SmsNotifier` without changing one line of `Library` (Topics 10 and 14). It also lets you pass a fake notifier when testing.

**Why is `LibraryException` checked but `NotFoundException` unchecked?**
Borrow-rule failures (item taken, limit reached) are expected situations and the caller can react (show a message, suggest another item), so the compiler forces handling. An unknown id means the caller made a mistake, like a bug, so it is unchecked (Topic 15).

**Why does `Loan` exist at all? Why not store the borrowed items inside `Member`?**
A loan has its own data: **who**, **what**, and **when** (the day borrowed). The due day and the late days are properties of the loan, not of the member or the item. Giving that concept its own class keeps `Member` and `LibraryItem` simple.

**Why `getClass()` in `equals()`?**
Two items are the same only if they have the same id *and* the same class. It keeps `equals()` symmetric (Topic 13).

**Why does `getAllItems()` return a copy?**
A defensive copy stops callers from adding or removing items behind the library's back (Topic 6).

---

## 11. Tips and Tricks

- **Build bottom-up and compile often.** Fix errors while the code is small.
- **Start with one item type** (`Book`), get borrow and return working, then add `Magazine` and `Dvd`. If the hierarchy is right, adding them takes five minutes each.
- **Run the demo after every change.** Compare the output with the expected output above.
- **Print the object to debug.** Because `toString()` is overridden, `System.out.println(item)` tells you the whole state at a glance.
- **Keep `Main` thin.** It only creates objects and calls methods; all rules live in `Library` and the model classes.
- **Put each rule in exactly one place.** The borrow limit is checked in `Library.borrowItem` only; the "already borrowed" rule lives in `LibraryItem.checkOut` only.
- **Use `@Override` everywhere.** It catches typos such as `getLoandays()`.
- **Git habit:** commit after each build step (`git commit -m "Add LibraryItem hierarchy"`). Your commit history then shows how you build software.
- **Show it off:** put the screenshot of the output and the class diagram in your GitHub README. Interviewers love seeing that.
- **Before extending, read your own code once** and ask: "Which topic is this line using?" If you can name it, you understand it.

---

## 12. Common Mistakes

| Mistake | Problem | Fix |
|---|---|---|
| Making `available` public | Anyone can break the borrowing rules | Keep it private; use `checkOut()`/`checkIn()` |
| Putting `if (item instanceof Book) ... else if (item instanceof Dvd)` in `Library` | Defeats polymorphism; every new type needs edits | Ask the item: `item.getLoanDays()` |
| Creating `new ConsoleNotifier()` inside `Library` | Tight coupling; cannot swap or test | Inject it through the constructor |
| Forgetting `super(title)` in a subclass constructor | Compile error (no default parent constructor) | Call `super(...)` first |
| Not updating state on return (`checkIn()` forgotten) | Item stays "borrowed" forever | Always pair `checkOut()` with `checkIn()` |
| Swallowing exceptions with an empty `catch` | Bugs become invisible | Print or handle the message |
| Overriding `equals()` without `hashCode()` | `HashMap`/`HashSet` misbehave | Override both, same fields |
| Returning the internal list directly | Callers can modify library data | Return a copy or an unmodifiable view |
| One huge `Library` class that does everything | Hard to read and test | Keep model, service, and app separate |
| Package name does not match the folder | "class not found" errors | `library.model` lives in `library/model/` |

---

## 13. Interview Questions and Answers (About Your Project)

Interviewers often ask: *"Tell me about a project you built."* Practice these answers out loud.

**Q1. Describe your project in 30 seconds.**
"I built a console Library Management System in Java. Members can borrow and return books, magazines, and DVDs. It enforces a two-item limit, prevents double borrowing, and calculates late fees that depend on the item type. I used inheritance and polymorphism for the items, interfaces for the notification system, custom exceptions for business rules, and I kept the code in separate packages: model, service, exception, and app."

**Q2. Where did you use inheritance, and why?**
`Book`, `Magazine`, and `Dvd` extend the abstract class `LibraryItem`, which holds the shared state (id, title, availability) and behavior (`checkOut`, `checkIn`, `equals`). They are genuine "is-a" cases, and each child overrides only what differs.

**Q3. Where did you use polymorphism?**
`Library` works with `LibraryItem` references. When it calls `getLoanDays()` or `calculateLateFee()`, the right version runs for each concrete type at runtime. Adding a new item type needs no change in `Library`.

**Q4. Why an abstract class and an interface together?**
The abstract class shares state and code. The interface (`Borrowable`) names a capability and provides a `default` method for the fee calculation. A different, unrelated class (say, `EquipmentRental`) could implement `Borrowable` without being a `LibraryItem`.

**Q5. How did you apply encapsulation?**
All fields are private. State changes only through methods that enforce rules, for example `checkOut()` refuses when the item is unavailable. Constructors validate input, and `getAllItems()` returns a defensive copy.

**Q6. How did you apply composition?**
`Library` has maps of items and members, a list of loans, and a `NotificationService`. `Loan` has an item and a member. I used composition for these because they are "has-a" relationships, and the notifier is injected so it is replaceable.

**Q7. How do you handle errors?**
Business-rule violations are a checked `LibraryException` hierarchy that callers must handle. Invalid ids use an unchecked `NotFoundException`. In `Main` I catch them and print the message; I never leave a `catch` block empty.

**Q8. What would you change to add a new item type, for example an audiobook?**
Create `AudioBook extends LibraryItem`, implement `getType()`, `getLoanDays()`, and `getFeePerDay()`. Nothing else changes. This is the Open/Closed Principle: open for extension, closed for modification.

**Q9. What would you change to send emails instead of console messages?**
Write `EmailNotifier implements NotificationService` and pass it to the `Library` constructor in `Main`. `Library` does not change.

**Q10. How would you test this project?**
Unit-test `LibraryItem.checkOut`, `Loan.daysLate`, and `Library.borrowItem`. For `Library`, inject a fake `NotificationService` that records messages, and assert on those messages and on the exceptions thrown.

**Q11. What are the limitations of this design?**
Data lives only in memory (no database), time is a plain day number, it is single-threaded, and the borrowing limit is a constant. Each could be improved: add persistence, use `LocalDate`, make `Library` thread-safe, and make limits configurable per membership type.

**Q12. Which design principles does the project follow?**
Single Responsibility (each class has one job), Open/Closed (new items without editing old code), Liskov Substitution (any `LibraryItem` works wherever a `LibraryItem` is expected), Interface Segregation (small interfaces), and Dependency Inversion (`Library` depends on `NotificationService`, not on `ConsoleNotifier`).

---

## 14. Extension Challenges

Pick them in order. Each one practices a specific topic.

| # | Challenge | Practices |
|---|---|---|
| 1 | Add an `AudioBook` class (loan 10 days, fee 3.0) and borrow one in `Main` | Inheritance, polymorphism |
| 2 | Add a method `getBorrowedItems(int memberId)` that returns a read-only list | Encapsulation, defensive copy |
| 3 | Add `EmailNotifier` (print "EMAIL to ...") and switch `Main` to use it | Interface, composition |
| 4 | Add `ReservationException` and let a member reserve a borrowed item | Custom exceptions |
| 5 | Add a `VIP` member who can borrow 5 items (`Member` becomes abstract or gets subclasses) | Abstraction, polymorphism, static/final |
| 6 | Replace day numbers with `java.time.LocalDate` | Standard library |
| 7 | Add a `Map<Member, List<Loan>>` history and print each member's history | Collections, `equals`/`hashCode` |
| 8 | Save and load items from a text file using try-with-resources | Exception handling, I/O |
| 9 | Add a simple menu with `Scanner` so a user can type commands | Input, control flow |
| 10 | Write unit tests with JUnit for `checkOut` and `daysLate` | Testing |

---

## 15. Summary

- The mini project combines **all 15 topics** in one working program.
- **Abstract class + interface** model the items; **inheritance + polymorphism** give each item its own rules.
- **Encapsulation** protects state; **composition + dependency injection** keep the parts replaceable.
- **Custom exceptions** (checked and unchecked) express business rules clearly.
- Build **bottom-up**, run often, and keep each rule in one place.
- Finish by pushing it to GitHub with a README and the sample output. You now have a real portfolio project.

**Previous:** [Topic 15](15-exception-handling.md)

---

### Congratulations

You have finished the full Java OOP syllabus: from "what is a class" to a complete multi-package project. The best next steps are the extension challenges above, then the Java Collections Framework, generics, streams, and JUnit.
