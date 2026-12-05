# Topic 15: Exception Handling Basics

> **Level:** Intermediate | **Prerequisites:** [Topic 14: Composition vs Inheritance](14-composition-vs-inheritance.md), [Topic 7: Inheritance](07-inheritance.md)

## Table of Contents
1. [Overview](#1-overview)
2. [The Exception Hierarchy](#2-the-exception-hierarchy)
3. [Checked vs Unchecked Exceptions](#3-checked-vs-unchecked-exceptions)
4. [try, catch, finally](#4-try-catch-finally)
5. [Multiple catch and Multi-catch](#5-multiple-catch-and-multi-catch)
6. [`throw` vs `throws`](#6-throw-vs-throws)
7. [Custom Exceptions](#7-custom-exceptions)
8. [try-with-resources](#8-try-with-resources)
9. [Exception Chaining](#9-exception-chaining)
10. [Exceptions and Method Overriding](#10-exceptions-and-method-overriding)
11. [Complete Example](#11-complete-example)
12. [Tips and Tricks](#12-tips-and-tricks)
13. [Common Mistakes](#13-common-mistakes)
14. [Interview Questions and Answers](#14-interview-questions-and-answers)
15. [Practice Exercises](#15-practice-exercises)
16. [Summary](#16-summary)

---

## 1. Overview

An **exception** is an event that happens **while the program is running** and disrupts the normal flow, such as dividing by zero, opening a missing file, or using a `null` reference. **Exception handling** lets your program react to such problems gracefully instead of crashing.

> **Real-life examples**
> - **ATM:** if your balance is too low, the ATM shows "Insufficient balance" and returns your card. It does not explode.
> - **Car:** a flat tyre is an exception. You stop, switch to the spare, and continue the trip.
> - **Online shopping:** if the payment fails, the site shows an error and keeps your cart.

Without handling, an exception **terminates** the program and prints a stack trace:

```java
int x = 10 / 0;                       // ArithmeticException: / by zero
System.out.println("never reached");  // the program stops before this line
```

---

## 2. The Exception Hierarchy

```
                 Object
                   |
               Throwable
              /         \
          Error          Exception
   (serious, don't       /        \
    catch: e.g.     IOException   RuntimeException
    OutOfMemoryError,  (checked)    (unchecked)
    StackOverflowError)            /      |       \
                    ArithmeticException  NullPointerException
                    ArrayIndexOutOfBounds  IllegalArgumentException ...
```

| Class | Meaning |
|---|---|
| `Throwable` | Root of everything that can be thrown |
| `Error` | Serious JVM-level problems. Do **not** try to handle them (`OutOfMemoryError`, `StackOverflowError`) |
| `Exception` | Problems your program can anticipate and handle |
| `RuntimeException` | Programming mistakes (bugs) found at runtime |

Useful methods on every `Throwable`: `getMessage()`, `getCause()`, `printStackTrace()`, `getClass().getSimpleName()`.

---

## 3. Checked vs Unchecked Exceptions

| | **Checked** | **Unchecked** |
|---|---|---|
| Class | `Exception` and subclasses, **except** `RuntimeException` | `RuntimeException` and subclasses (and `Error`) |
| Checked by compiler? | **Yes**: must be handled or declared | **No** |
| Meaning | Expected problems outside your control | Usually programmer bugs |
| Examples | `IOException`, `SQLException`, `FileNotFoundException` | `NullPointerException`, `ArithmeticException`, `ArrayIndexOutOfBoundsException`, `NumberFormatException`, `IllegalArgumentException`, `ClassCastException` |
| Handling | `try/catch` **or** `throws` | Optional |

> **Real-life:** A **checked** exception is a known risk you must prepare for, like carrying a spare tyre on a long trip. An **unchecked** exception is a mistake you should have prevented, like driving with the handbrake on.

```java
FileReader fr = new FileReader("data.txt");   // Compile error: unreported exception FileNotFoundException
```

---

## 4. try, catch, finally

```java
try {
    // code that might throw an exception
} catch (SomeException e) {
    // what to do if it happens
} finally {
    // ALWAYS runs (cleanup)
}
```

| Block | Rule |
|---|---|
| `try` | Required. Contains risky code |
| `catch` | Handles one exception type. Needs at least one `catch` **or** a `finally` |
| `finally` | Optional. Runs whether or not an exception occurred, even if `try` has a `return` |

```java
try {
    int result = 10 / 0;
} catch (ArithmeticException e) {
    System.out.println("Caught: " + e.getMessage());   // Caught: / by zero
} finally {
    System.out.println("Cleanup runs always");
}
```

**Flow**
1. No exception: `try` runs fully, `catch` is skipped, `finally` runs.
2. Exception thrown: the rest of `try` is skipped, the matching `catch` runs, then `finally` runs.
3. No matching `catch`: `finally` still runs, then the exception travels up to the caller.

**`finally` does not run only if** the JVM exits (`System.exit(0)`) or crashes, or the thread is killed.

### `finally` with `return`
```java
static int tricky() {
    try {
        return 1;
    } finally {
        System.out.println("finally runs before the method really returns");
    }
}
```
A `return` inside `finally` would **override** the value from `try` and swallow exceptions. Never do that.

---

## 5. Multiple catch and Multi-catch

Several `catch` blocks are checked **in order**. The **most specific** exception must come **first**; a parent type placed before its child is a compile error ("already been caught").

```java
try {
    Object o = "text";
    Integer i = (Integer) o;
} catch (ClassCastException e) {         // specific first
    System.out.println("Wrong type");
} catch (RuntimeException e) {           // more general next
    System.out.println("Some runtime problem");
} catch (Exception e) {                  // most general last
    System.out.println("Something else");
}
```

**Multi-catch (Java 7+)** handles several unrelated types the same way:

```java
try {
    // ...
} catch (NullPointerException | ArrayIndexOutOfBoundsException e) {
    System.out.println("Multi-catch: " + e.getClass().getSimpleName());
}
```

The types in a multi-catch cannot be related by inheritance (parent and child together is an error).

---

## 6. `throw` vs `throws`

| | `throw` | `throws` |
|---|---|---|
| Purpose | **Actually throws** an exception object | **Declares** that a method might throw |
| Where | Inside a method body | In the method signature |
| Followed by | An exception **object** (`new X(...)`) | One or more exception **class names** |
| Count | One at a time | Many, comma-separated |

```java
void withdraw(double amount) throws InsufficientBalanceException {   // declaration
    if (amount > balance) {
        throw new InsufficientBalanceException("Not enough money");   // actual throw
    }
}
```

The caller of a method that `throws` a checked exception must either **catch** it or **declare** it again.

**Exception propagation:** if a method does not catch an exception, it moves **up the call stack** to the caller, then the caller's caller, until someone catches it or the program ends.

---

## 7. Custom Exceptions

Create your own exception by extending `Exception` (checked) or `RuntimeException` (unchecked). Use names that end with `Exception`.

```java
class InsufficientBalanceException extends Exception {        // checked
    private final double shortBy;

    InsufficientBalanceException(String message, double shortBy) {
        super(message);
        this.shortBy = shortBy;
    }
    double getShortBy() { return shortBy; }
}

class InvalidAmountException extends RuntimeException {       // unchecked
    InvalidAmountException(String message) { super(message); }
}
```

**Which one to choose?**
- **Checked:** the caller can realistically recover (e.g., ask for another amount).
- **Unchecked:** the caller made a mistake (bad argument, illegal state). Most modern code prefers unchecked for these.

---

## 8. try-with-resources

Resources such as files, database connections, and sockets must be **closed**. Instead of a messy `finally`, use **try-with-resources** (Java 7+). Any class that implements `AutoCloseable` can be used. Its `close()` is called **automatically**, in **reverse order** of opening, even if an exception occurs.

```java
try (Resource a = new Resource("A"); Resource b = new Resource("B")) {
    System.out.println("Using resources");
}   // b.close() runs first, then a.close()
```

```java
class Resource implements AutoCloseable {
    private final String name;
    Resource(String name) { this.name = name; System.out.println("Opened " + name); }
    @Override public void close() { System.out.println("Closed " + name); }
}
```

If both the body and `close()` throw, the body's exception is the main one and the `close()` exception is attached as **suppressed** (`e.getSuppressed()`).

---

## 9. Exception Chaining

When you catch a low-level exception and throw a higher-level one, **keep the original** as the **cause**. Otherwise the root of the problem is lost.

```java
static void loadConfig() throws ConfigException {
    try {
        Integer.parseInt("abc");
    } catch (NumberFormatException e) {
        throw new ConfigException("Bad config", e);   // e is kept as the cause
    }
}
```

```java
class ConfigException extends Exception {
    ConfigException(String message, Throwable cause) { super(message, cause); }
}
```

Later: `e.getMessage()` is `"Bad config"` and `e.getCause()` is the original `NumberFormatException`.

---

## 10. Exceptions and Method Overriding

When overriding a method:
- The child **may throw fewer or narrower** checked exceptions, or none.
- The child **cannot throw broader or new checked** exceptions than the parent method declares.
- The child may throw **any unchecked** exceptions.

```java
class Parent { void read() throws IOException { } }
class Child extends Parent {
    @Override void read() throws FileNotFoundException { }   // OK: narrower (subclass of IOException)
    // @Override void read() throws Exception { }            // ERROR: broader
}
```

---

## 11. Complete Example

```java
// FILE: Main.java
class InsufficientBalanceException extends Exception {      // checked
    private final double shortBy;

    InsufficientBalanceException(String message, double shortBy) {
        super(message);
        this.shortBy = shortBy;
    }

    double getShortBy() { return shortBy; }
}

class InvalidAmountException extends RuntimeException {     // unchecked
    InvalidAmountException(String message) { super(message); }
}

class ConfigException extends Exception {
    ConfigException(String message, Throwable cause) { super(message, cause); }
}

class BankAccount {
    private double balance;

    BankAccount(double balance) { this.balance = balance; }

    void deposit(double amount) {
        if (amount <= 0) {
            throw new InvalidAmountException("Amount must be positive: " + amount);
        }
        balance += amount;
    }

    void withdraw(double amount) throws InsufficientBalanceException {
        if (amount > balance) {
            throw new InsufficientBalanceException("Insufficient balance", amount - balance);
        }
        balance -= amount;
    }

    double getBalance() { return balance; }
}

class Resource implements AutoCloseable {
    private final String name;

    Resource(String name) {
        this.name = name;
        System.out.println("Opened " + name);
    }

    @Override
    public void close() {
        System.out.println("Closed " + name);
    }
}

public class Main {
    static int tricky() {
        try {
            return 1;
        } finally {
            System.out.println("finally runs before return");
        }
    }

    static void loadConfig() throws ConfigException {
        try {
            Integer.parseInt("abc");
        } catch (NumberFormatException e) {
            throw new ConfigException("Bad config", e);
        }
    }

    public static void main(String[] args) {
        // 1. try / catch / finally
        try {
            int x = 10 / 0;
            System.out.println(x);
        } catch (ArithmeticException e) {
            System.out.println("Caught: " + e.getMessage());
        } finally {
            System.out.println("finally block");
        }

        // 2. Array index message
        try {
            int[] arr = new int[3];
            arr[5] = 1;
        } catch (ArrayIndexOutOfBoundsException e) {
            System.out.println("Caught: " + e.getMessage());
        }

        // 3. Multi-catch
        try {
            String s = null;
            s.length();
        } catch (NullPointerException | ArrayIndexOutOfBoundsException e) {
            System.out.println("Multi-catch: " + e.getClass().getSimpleName());
        }

        // 4. Catch order: specific first
        try {
            Object o = "text";
            Integer i = (Integer) o;
        } catch (ClassCastException e) {
            System.out.println("ClassCastException caught");
        } catch (RuntimeException e) {
            System.out.println("general runtime catch");
        }

        // 5. Number parsing
        try {
            Integer.parseInt("12a");
        } catch (NumberFormatException e) {
            System.out.println("Invalid number: " + e.getMessage());
        }

        // 6. Custom checked exception
        BankAccount account = new BankAccount(100);
        try {
            account.withdraw(150);
        } catch (InsufficientBalanceException e) {
            System.out.println("Error: " + e.getMessage() + ", short by " + e.getShortBy());
        }

        // 7. Custom unchecked exception
        try {
            account.deposit(-5);
        } catch (InvalidAmountException e) {
            System.out.println("Error: " + e.getMessage());
        }

        // 8. try-with-resources
        try (Resource a = new Resource("A"); Resource b = new Resource("B")) {
            System.out.println("Using resources");
            throw new IllegalStateException("boom");
        } catch (IllegalStateException e) {
            System.out.println("Caught: " + e.getMessage());
        } finally {
            System.out.println("finally after resources");
        }

        // 9. Exception chaining
        try {
            loadConfig();
        } catch (ConfigException e) {
            System.out.println("Wrapped: " + e.getMessage()
                    + " | cause: " + e.getCause().getClass().getSimpleName());
        }

        // 10. finally with return
        System.out.println("Returned: " + tricky());

        System.out.println("Program continues normally");
    }
}
```

**Output**
```
Caught: / by zero
finally block
Caught: Index 5 out of bounds for length 3
Multi-catch: NullPointerException
ClassCastException caught
Invalid number: For input string: "12a"
Error: Insufficient balance, short by 50.0
Error: Amount must be positive: -5.0
Opened A
Opened B
Using resources
Closed B
Closed A
Caught: boom
finally after resources
Wrapped: Bad config | cause: NumberFormatException
finally runs before return
Returned: 1
Program continues normally
```

---

## 12. Tips and Tricks

- **Catch the most specific exception you can.** `catch (Exception e)` everywhere hides bugs.
- **Never leave a `catch` block empty.** At minimum log the error. Silent failure is the hardest bug to find.
- **Fail early:** validate arguments at the start of a method and throw `IllegalArgumentException` (or a custom unchecked exception) with a clear message.
- **Write helpful messages:** include the bad value (`"Amount must be positive: -5.0"`).
- **Do not use exceptions for normal flow.** Use an `if` to check first (for example, `if (index < list.size())`) rather than catching `IndexOutOfBoundsException` as logic.
- **Use try-with-resources** for anything `AutoCloseable` (files, `Scanner`, connections, streams).
- **Always keep the cause** when you wrap an exception: `new MyException("msg", e)`.
- **Catch where you can actually do something** (retry, show a message, use a default). Otherwise let it propagate with `throws`.
- **Log once.** Logging at every level of propagation fills the logs with duplicates.
- **Never `return` from `finally`** and never throw from `finally`; both hide the original exception.
- **Prefer standard exceptions** when they fit: `IllegalArgumentException`, `IllegalStateException`, `UnsupportedOperationException`, `NullPointerException` (via `Objects.requireNonNull`).
- **Do not catch `Error` or `Throwable`** in ordinary code.
- **Use `e.printStackTrace()` only while learning;** use a logger in real applications.
- **Read the stack trace from the top:** the first line names the exception, and the first `at ...` line is where it happened. Look for your own package names.

---

## 13. Common Mistakes

| Mistake | Problem | Fix |
|---|---|---|
| Empty `catch { }` | Errors disappear silently | Log or handle, or let it propagate |
| `catch (Exception e)` as the only handler | Hides bugs, catches too much | Catch specific types |
| Parent exception caught before child | Compile error: already been caught | Order specific -> general |
| Forgetting to close resources | Resource leaks | try-with-resources |
| `return` inside `finally` | Swallows exceptions, overrides return | Remove it |
| Throwing a new exception without the cause | Original problem lost | Pass the original as the cause |
| Using `throw` where `throws` is needed (or the reverse) | Compile error | `throw` + object in the body; `throws` + class in the signature |
| Catching a checked exception that nothing can throw | Compile error ("never thrown") | Remove the catch |
| Using exceptions for normal control flow | Slow, confusing code | Use conditions |
| Catching `NullPointerException` instead of fixing the null | Treats the symptom | Check for `null` or avoid it |
| Printing the stack trace and continuing as if nothing happened | Program in a bad state | Recover properly or rethrow |

---

## 14. Interview Questions and Answers

**Q1. What is an exception?**
An unexpected event during execution that disrupts normal program flow. In Java, it is an object of a class derived from `Throwable`.

**Q2. What is the difference between `Error` and `Exception`?**
`Error` represents serious JVM-level problems (`OutOfMemoryError`, `StackOverflowError`) that programs should not try to handle. `Exception` represents conditions a program can anticipate and handle.

**Q3. What is the difference between checked and unchecked exceptions?**
Checked exceptions are checked by the compiler and must be caught or declared (`IOException`). Unchecked exceptions extend `RuntimeException`, are not checked at compile time, and usually indicate bugs (`NullPointerException`).

**Q4. Name some common checked and unchecked exceptions.**
Checked: `IOException`, `FileNotFoundException`, `SQLException`, `InterruptedException`. Unchecked: `NullPointerException`, `ArithmeticException`, `ArrayIndexOutOfBoundsException`, `NumberFormatException`, `ClassCastException`, `IllegalArgumentException`.

**Q5. Explain `try`, `catch`, and `finally`.**
`try` holds risky code, `catch` handles a specific exception, and `finally` runs cleanup code whether or not an exception occurred.

**Q6. Will `finally` always execute?**
Almost always, even after a `return` in `try` or `catch`. It does not run if the JVM exits (`System.exit()`), crashes, or the thread dies.

**Q7. What is the difference between `throw` and `throws`?**
`throw` actually throws an exception object inside a method body. `throws` is in the method signature and declares which exceptions the method might pass to the caller.

**Q8. What is the difference between `final`, `finally`, and `finalize`?**
`final` is a modifier (constant, no override, no inheritance). `finally` is a block that runs after `try/catch`. `finalize()` is a deprecated `Object` method formerly called by the garbage collector.

**Q9. Can there be a `try` without `catch`?**
Yes, if it has a `finally` block, or if it is a try-with-resources.

**Q10. Can we have multiple `catch` blocks? What is the rule?**
Yes. They are tried in order, so the more specific type must come before the more general one.

**Q11. What is multi-catch?**
Java 7 syntax `catch (A | B e)` to handle several unrelated exception types with the same code. The types cannot be in a parent-child relationship.

**Q12. What is try-with-resources?**
A `try` statement that declares resources implementing `AutoCloseable`. They are closed automatically, in reverse order, even if an exception occurs.

**Q13. What are suppressed exceptions?**
If the try body throws and `close()` also throws, the `close()` exception is added as suppressed to the main exception (`getSuppressed()`), so neither is lost.

**Q14. How do you create a custom exception?**
Extend `Exception` for a checked one or `RuntimeException` for an unchecked one, and provide constructors that pass the message (and optionally the cause) to `super`.

**Q15. When would you choose a checked over an unchecked custom exception?**
Checked: callers can reasonably recover and should be forced to handle it. Unchecked: programming errors or situations where recovery is unlikely.

**Q16. What is exception propagation?**
An uncaught exception moves up the call stack from the method where it occurred to its caller, and so on, until it is caught or terminates the thread.

**Q17. What is exception chaining?**
Wrapping a caught exception inside a new one as its cause (`new MyException("msg", e)`) so the original error information is kept (`getCause()`).

**Q18. What are the rules for exceptions in method overriding?**
The overriding method may throw fewer or narrower checked exceptions, or none. It cannot throw new or broader checked exceptions. Unchecked exceptions are unrestricted.

**Q19. What happens if an exception is thrown in a `catch` or `finally` block?**
It propagates as a new exception. An exception thrown in `finally` hides any exception from `try` or `catch`, which is why `finally` should be kept simple.

**Q20. What is a stack trace?**
A report of the chain of method calls active when an exception was created, printed with `printStackTrace()`. The top line names the exception; the lines below show where it happened and who called whom.

**Q21. Can you catch `StackOverflowError`? Should you?**
Technically yes (it is a `Throwable`), but you should not. Fix the infinite recursion instead.

**Q22. Output question:**
```java
static int f() {
    try { return 1; }
    finally { return 2; }
}
System.out.println(f());
```
**Answer:** `2`. The `return` in `finally` overrides the `return` in `try`. (Never write code like this.)

**Q23. Output question:**
```java
try {
    System.out.println("A");
    throw new RuntimeException();
} catch (RuntimeException e) {
    System.out.println("B");
} finally {
    System.out.println("C");
}
System.out.println("D");
```
**Answer:** `A B C D`.

**Q24. Does this compile?**
```java
try { int x = 1; }
catch (Exception e) { }
catch (RuntimeException e) { }
```
**Answer:** No. `RuntimeException` is already caught by the earlier `catch (Exception e)`.

---

## 15. Practice Exercises

1. Write a program that reads two numbers from a `String[]` and divides them. Handle `NumberFormatException` and `ArithmeticException` with separate `catch` blocks.
2. Create `InsufficientFundsException` (checked) and make `BankAccount.withdraw` throw it. Handle it in `main`.
3. Write `Age validate(int age)` that throws `IllegalArgumentException` for ages below 0 or above 150.
4. Create a class that implements `AutoCloseable`, print messages in the constructor and `close()`, and use it in try-with-resources with two resources. Check the closing order.
5. Write a method that catches `NumberFormatException` and throws a custom `ConfigException`, keeping the cause. Print `getCause()` in `main`.
6. Predict the output of a method with `return` in `try` and a `print` in `finally`, then run it.
7. Write a `try` with a `catch (Exception e)` followed by `catch (IOException e)` and read the compiler error.

---

## 16. Summary

- An **exception** is a runtime event that disrupts the program; handle it so the program can continue or fail cleanly.
- Hierarchy: `Throwable` -> `Error` (do not handle) and `Exception` -> `RuntimeException` (unchecked).
- **Checked** exceptions must be caught or declared; **unchecked** are optional.
- `try`/`catch`/`finally`: specific `catch` blocks first; `finally` for cleanup.
- `throw` throws an object; `throws` declares possible exceptions.
- Create **custom exceptions** by extending `Exception` or `RuntimeException`.
- Use **try-with-resources** for automatic cleanup and **exception chaining** to keep the original cause.
- Never swallow exceptions silently.

**Previous:** [Topic 14](14-composition-vs-inheritance.md) | **Next:** [Mini project: **Library Management**](16-mini-project.md)

---

### Syllabus Complete

You have now covered all of the core OOP topics: class and object, constructor, `this`, encapsulation, inheritance, polymorphism, abstraction, interface, `static` and `final`, access modifiers, the `Object` class, composition vs inheritance, and exception handling.