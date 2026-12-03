# Topic 10: Interface

> **Level:** Intermediate | **Prerequisites:** [Topic 9: Abstraction](09-abstraction.md)

## Table of Contents
1. [Overview](#1-overview)
2. [Syntax and Basic Rules](#2-syntax-and-basic-rules)
3. [Implementing an Interface](#3-implementing-an-interface)
4. [Multiple Interfaces](#4-multiple-interfaces)
5. [Interface Inheritance](#5-interface-inheritance)
6. [Default, Static, and Private Methods](#6-default-static-and-private-methods)
7. [The Diamond Problem with Default Methods](#7-the-diamond-problem-with-default-methods)
8. [Functional Interfaces and Lambdas](#8-functional-interfaces-and-lambdas)
9. [Marker Interfaces](#9-marker-interfaces)
10. [Interface as a Type (Polymorphism)](#10-interface-as-a-type-polymorphism)
11. [Abstract Class vs Interface](#11-abstract-class-vs-interface)
12. [Complete Example](#12-complete-example)
13. [Tips and Tricks](#13-tips-and-tricks)
14. [Common Mistakes](#14-common-mistakes)
15. [Interview Questions and Answers](#15-interview-questions-and-answers)
16. [Practice Exercises](#16-practice-exercises)
17. [Summary](#17-summary)

---

## 1. Overview

An **interface** is a **contract**. It lists *what* a class must be able to do, without saying *how*. Any class that signs the contract (using `implements`) must provide all the promised methods.

> **Real-life examples**
> - **Power socket:** the socket promises a shape and voltage. Any device with a matching plug works, whether it is a phone charger, a lamp, or a laptop.
> - **Driving license rules:** anyone who "implements" the rules (car, bike, truck driver) can drive on the road.
> - **Payment gateway:** a shop only needs a `pay()` button. Card, bKash, or cash can all plug in behind it.
> - **USB port:** the port is the interface. Keyboard, mouse, and pen drive are different implementations.

**Why interfaces?**
- A class can implement **many** interfaces (Java allows only one parent class).
- They give **loose coupling**: code depends on the contract, not on a specific class.
- They describe **capabilities** ("can fly", "can be compared", "can be printed").

---

## 2. Syntax and Basic Rules

```java
interface Drawable {
    double PI = 3.14159;        // constant: automatically public static final
    void draw();                // automatically public abstract
}
```

| Member | What Java adds automatically |
|---|---|
| Method without body | `public abstract` |
| Field | `public static final` (a constant, must be initialized) |
| Nested type | `public static` |
| Method with `default` | `public` (has a body) |
| Method with `static` | `public` unless marked `private` |

**Rules**
1. You **cannot create an object** of an interface (`new Drawable()` is an error), but you can create a **reference** of its type.
2. An interface has **no constructors** and **no instance fields** (only constants).
3. Interface methods are `public`. An implementing class must also declare them `public`.
4. An interface can **extend** one or more interfaces (not classes).
5. Since Java 8: `default` and `static` methods. Since Java 9: `private` methods.

---

## 3. Implementing an Interface

```java
interface Drawable {
    void draw();
}

class Circle implements Drawable {
    @Override
    public void draw() {                 // must be public
        System.out.println("Drawing a circle");
    }
}
```

If a class does not implement every abstract method, it must be declared `abstract`.

```java
class Square implements Drawable { }      // ERROR: does not implement draw()
```

---

## 4. Multiple Interfaces

A class can implement **many** interfaces, separated by commas. This is how Java supports "multiple inheritance of type".

```java
interface Flyable   { void fly(); }
interface Swimmable { void swim(); }

class Duck implements Flyable, Swimmable {
    @Override public void fly()  { System.out.println("Duck flies"); }
    @Override public void swim() { System.out.println("Duck swims"); }
}
```

A class can extend one class **and** implement interfaces:

```java
class Duck extends Animal implements Flyable, Swimmable { ... }
```

(Always write `extends` first, then `implements`.)

> **Real-life:** A person can be a *Student*, a *Cricketer*, and a *Musician* at once. Each role is an interface. The person (class) fulfils all the contracts.

---

## 5. Interface Inheritance

An interface extends other interfaces with `extends`, including several at once.

```java
interface A { void a(); }
interface B { void b(); }
interface C extends A, B { void c(); }   // C has a(), b(), c()

class Impl implements C {
    public void a() { }
    public void b() { }
    public void c() { }
}
```

---

## 6. Default, Static, and Private Methods

### Default methods (Java 8)
A method **with a body** inside an interface. It lets you **add new methods to an old interface without breaking existing classes**.

```java
interface Vehicle {
    void start();

    default void honk() {                   // classes inherit this automatically
        System.out.println("Beep beep!");
    }
}
```

A class may use `honk()` as is, or override it.

### Static methods (Java 8)
Belong to the interface itself (utility methods). They are **not inherited** by implementing classes and are called with the interface name.

```java
interface MathUtil {
    static int square(int x) { return x * x; }
}
int r = MathUtil.square(5);     // 25
```

### Private methods (Java 9)
Helpers shared by default/static methods, hidden from outside.

```java
interface Logger {
    default void info(String m)  { print("INFO", m); }
    default void error(String m) { print("ERROR", m); }
    private void print(String level, String m) {
        System.out.println("[" + level + "] " + m);
    }
}
```

---

## 7. The Diamond Problem with Default Methods

If a class implements two interfaces that both have a default method with the **same signature**, the compiler forces the class to resolve the conflict by overriding it.

```java
interface A { default void hello() { System.out.println("Hello from A"); } }
interface B { default void hello() { System.out.println("Hello from B"); } }

class C implements A, B {
    @Override
    public void hello() {
        A.super.hello();        // choose A's version explicitly (or B.super.hello())
        System.out.println("and C says hello too");
    }
}
```

**Resolution rules (in order)**
1. A **class** method always wins over an interface default method.
2. A **more specific** interface (a sub-interface) wins over its parent.
3. Otherwise, the class **must override** the method and may call `X.super.method()`.

---

## 8. Functional Interfaces and Lambdas

A **functional interface** has **exactly one abstract method**. It can be implemented with a short **lambda expression**. Mark it with `@FunctionalInterface` so the compiler checks it.

```java
@FunctionalInterface
interface Operation {
    int apply(int a, int b);
}

Operation add = (a, b) -> a + b;
Operation multiply = (a, b) -> a * b;
System.out.println(add.apply(3, 4));        // 7
System.out.println(multiply.apply(3, 4));   // 12
```

Built-in examples: `Runnable`, `Comparator<T>`, `Predicate<T>`, `Function<T,R>`, `Consumer<T>`, `Supplier<T>`.

(Default and static methods do not count against "exactly one abstract method".)

---

## 9. Marker Interfaces

An interface with **no methods**. It just "marks" a class so that other code (such as the JVM) can treat it specially.

| Marker | Meaning |
|---|---|
| `Serializable` | Object can be converted to bytes (saving, sending over a network) |
| `Cloneable` | Object may be copied with `clone()` |
| `RandomAccess` | List supports fast index access |

> **Real-life:** A "Fragile" sticker on a parcel. The sticker has no action, but handlers behave differently because of it. (In modern Java, annotations often replace marker interfaces.)

---

## 10. Interface as a Type (Polymorphism)

An interface type can hold any object whose class implements it.

```java
Drawable d = new Circle();   // reference type = interface, object = Circle
d.draw();
```

```java
static void render(List<Drawable> items) {
    for (Drawable d : items) d.draw();      // works for every Drawable ever written
}
```

> **Design rule:** "Program to an interface, not to an implementation." Declare `List<String> list = new ArrayList<>();`, not `ArrayList<String> list = ...`. You can later switch to `LinkedList` without touching the rest of your code.

---

## 11. Abstract Class vs Interface

| Feature | Abstract class | Interface |
|---|---|---|
| Keyword | `abstract class` / `extends` | `interface` / `implements` |
| Inheritance | A class extends **only one** | A class implements **many** |
| Instance fields | Yes (any access) | No (only `public static final` constants) |
| Constructors | Yes | No |
| Method bodies | Yes | Only `default`, `static`, `private` |
| Method access | Any | Abstract methods are `public` |
| State | Can hold state | Cannot hold instance state |
| Best for | **is-a** with shared code and state | **can-do** capability, unrelated classes |
| Example | `Employee`, `Shape` | `Comparable`, `Runnable`, `Payable` |

**How to choose**
- Need shared fields, constructors, or protected helpers? **Abstract class.**
- Unrelated classes need the same ability (a `Bird` and a `Plane` both "fly")? **Interface.**
- Need a class to have several such abilities? **Interfaces.**
- Often you use **both**: an interface for the contract plus an abstract class that gives a default skeleton (like `List` and `AbstractList`).

---

## 12. Complete Example

```java
// FILE: Main.java
import java.util.ArrayList;
import java.util.List;

interface Payable {
    double calculatePay();
}

interface Reportable {
    String report();

    default void printReport() {
        System.out.println("REPORT: " + report());
    }
}

interface Logger {
    default void info(String m)  { print("INFO", m); }
    default void error(String m) { print("ERROR", m); }
    private void print(String level, String m) {
        System.out.println("[" + level + "] " + m);
    }
}

class Employee implements Payable, Reportable {
    private final String name;
    private final double salary;

    Employee(String name, double salary) {
        this.name = name;
        this.salary = salary;
    }

    @Override public double calculatePay() { return salary; }
    @Override public String report()       { return name + " earns " + salary; }
}

class Invoice implements Payable {           // unrelated to Employee, same ability
    private final double amount;
    Invoice(double amount) { this.amount = amount; }
    @Override public double calculatePay() { return amount; }
}

interface Flyable   { void fly(); }
interface Swimmable { void swim(); }

class Duck implements Flyable, Swimmable {
    @Override public void fly()  { System.out.println("Duck flies"); }
    @Override public void swim() { System.out.println("Duck swims"); }
}

interface A { default void hello() { System.out.println("Hello from A"); } }
interface B { default void hello() { System.out.println("Hello from B"); } }

class C implements A, B {
    @Override public void hello() {
        A.super.hello();
        System.out.println("and C says hello too");
    }
}

@FunctionalInterface
interface Operation {
    int apply(int a, int b);
}

class AppLogger implements Logger { }

public class Main {
    public static void main(String[] args) {
        // 1. Same interface, unrelated classes
        List<Payable> payables = new ArrayList<>();
        payables.add(new Employee("Rahim", 50000));
        payables.add(new Invoice(1200));
        double total = 0;
        for (Payable p : payables) {
            total += p.calculatePay();
        }
        System.out.println("Total to pay = " + total);

        // 2. Default method
        Employee e = new Employee("Karim", 40000);
        e.printReport();

        // 3. Multiple interfaces
        Duck duck = new Duck();
        duck.fly();
        duck.swim();
        Swimmable s = duck;       // same object, seen through one capability
        s.swim();

        // 4. Diamond problem resolved
        new C().hello();

        // 5. Lambda with a functional interface
        Operation add = (a, b) -> a + b;
        Operation multiply = (a, b) -> a * b;
        System.out.println(add.apply(3, 4) + " " + multiply.apply(3, 4));

        // 6. Private helper inside an interface
        Logger log = new AppLogger();
        log.info("Server started");
        log.error("Disk almost full");

        // 7. Interface constants and instanceof
        Object o = duck;
        System.out.println(o instanceof Flyable);
        System.out.println(o instanceof Payable);
    }
}
```

**Output**
```
Total to pay = 51200.0
REPORT: Karim earns 40000.0
Duck flies
Duck swims
Duck swims
Hello from A
and C says hello too
7 12
[INFO] Server started
[ERROR] Disk almost full
true
false
```

---

## 13. Tips and Tricks

- **Name interfaces by capability or role:** `Comparable`, `Runnable`, `Payable`, `Printable`. Avoid the old `IShape` style in modern Java.
- **Keep interfaces small and focused** (Interface Segregation Principle). Ten tiny interfaces beat one giant one, because no class is forced to implement methods it does not need.
- **Declare variables with the interface type:** `Payable p = ...;`, `List<String> list = ...;`.
- **Use `default` methods to evolve an interface** without breaking old code. Do not abuse them to turn an interface into an abstract class.
- **Use `@Override`** on every implemented method. It also reminds you that you must write `public`.
- **If you see `public` in front of every interface method, remove it.** It is redundant (but legal).
- **Constants in interfaces are an anti-pattern** ("constant interface"). Put constants in a class or an `enum` instead.
- **Lambda shortcut:** any interface with a single abstract method can be written as a lambda or method reference (`String::length`).
- **Test with a fake:** because code depends on interfaces, you can pass a fake implementation in tests (very useful in real projects).
- **Sealed interfaces (Java 17+):** `sealed interface Shape permits Circle, Square` restricts who can implement it. Good to mention in interviews.

---

## 14. Common Mistakes

| Mistake | Problem | Fix |
|---|---|---|
| Implementing without `public` (`void draw() {}`) | Compile error: weaker access privileges | Write `public void draw()` |
| Not implementing all abstract methods | Compile error | Implement all, or make the class abstract |
| `new Drawable()` | Cannot instantiate an interface | Create an implementing class (or a lambda / anonymous class) |
| Writing `class A implements B` where `B` is a class | Compile error | Use `extends` for classes |
| `interface X extends SomeClass` | Not allowed | An interface extends only interfaces |
| Two defaults with the same name, no override | Compile error | Override and use `A.super.m()` |
| Trying to call a static interface method via an object | Compile error | `InterfaceName.method()` |
| Changing an interface constant | Compile error (it is `final`) | Constants cannot change |
| Giving an instance field in an interface | It silently becomes a constant | Use an abstract class if you need state |

---

## 15. Interview Questions and Answers

**Q1. What is an interface?**
A reference type that defines a contract: abstract methods that implementing classes must provide. It can also contain constants and `default`, `static`, and `private` methods.

**Q2. Can we create an object of an interface?**
No. We can create a reference of an interface type that points to an object of an implementing class, or use an anonymous class or lambda.

**Q3. Why does Java use interfaces to get multiple inheritance?**
Multiple inheritance of classes causes the diamond problem and state conflicts. Interfaces mostly hold no state, so a class can safely implement many of them.

**Q4. What are the default modifiers of interface members?**
Methods: `public abstract`. Fields: `public static final`. Nested types: `public static`.

**Q5. What is the difference between an abstract class and an interface?**
See the table in section 11. In short: an abstract class can have state, constructors, and any access level, but a class can extend only one. An interface defines a capability, a class can implement many, and it cannot hold instance state.

**Q6. What are default methods and why were they introduced?**
Methods with a body inside an interface, added in Java 8, so interfaces such as `List` and `Collection` could get new methods (like `forEach`, `stream`) without breaking every existing implementation.

**Q7. What if two interfaces have the same default method?**
The implementing class must override the method. It can pick one with `InterfaceName.super.method()`.

**Q8. Can an interface have a constructor? Instance variables?**
No constructor. Variables are always `public static final` constants.

**Q9. Can an interface extend another interface? Multiple?**
Yes, using `extends`, and it can extend several interfaces.

**Q10. What is a functional interface?**
An interface with exactly one abstract method. It can be the target type of a lambda. `@FunctionalInterface` makes the compiler check this.

**Q11. What is a marker interface?**
An interface with no methods used to tag a class, such as `Serializable` or `Cloneable`.

**Q12. Can an interface have a `main` method?**
Yes. A `public static void main(String[] args)` can be written inside an interface and run, because static methods are allowed.

**Q13. Are interface static methods inherited by implementing classes?**
No. Call them as `InterfaceName.method()`.

**Q14. Can a class implement an interface and not define all methods?**
Only if the class is `abstract`.

**Q15. When should you choose an interface and when an abstract class?**
Interface: unrelated classes share a capability, or you need multiple inheritance of type. Abstract class: related classes share state and code and you need constructors or non-public members.

**Q16. Why must an implemented interface method be `public`?**
Interface methods are implicitly `public`, and an overriding method cannot reduce visibility, so the implementation must be `public` too.

**Q17. What is "programming to an interface"?**
Writing code that depends on the interface type (`List`) rather than a concrete class (`ArrayList`), which makes it flexible, testable, and easy to change.

**Q18. Can an interface be `final`?**
No. An interface exists to be implemented, and `final` forbids that.

**Q19. Output question:**
```java
interface I { default void show() { System.out.println("I"); } }
class P { public void show() { System.out.println("P"); } }
class Q extends P implements I { }
new Q().show();
```
**Answer:** `P`. A class method wins over an interface default method.

**Q20. Does this compile?**
```java
interface X { int V = 10; }
class Y implements X { void change() { V = 20; } }
```
**Answer:** No. `V` is `public static final`, so it cannot be reassigned.

---

## 16. Practice Exercises

1. Create interfaces `Flyable` and `Swimmable`. Make `Duck` implement both, `Fish` implement only `Swimmable`, and `Airplane` implement only `Flyable`. Put them in a `List<Flyable>` and call `fly()`.
2. Create `Payable` with `calculatePay()`. Implement it in `Employee` and `Invoice`, then write `static double totalPay(List<Payable> list)`.
3. Create `PaymentMethod` with `pay(double amount)` and implementations `CardPayment`, `MobilePayment`, and `CashPayment`. Write `checkout(PaymentMethod m, double amount)`.
4. Add a `default` method `printReceipt()` to your payment interface and override it in one class.
5. Write a `@FunctionalInterface` called `Validator` with `boolean isValid(String s)`, then create two validators using lambdas (non-empty, and length at least 6).
6. Make two interfaces with the same default method and write a class that resolves the conflict.

---

## 17. Summary

- An **interface** is a contract of capabilities: `interface` + `implements`.
- Methods are `public abstract` by default; fields are `public static final`.
- A class can implement **many** interfaces; an interface can extend **many** interfaces.
- `default`, `static`, and `private` methods give interfaces some behavior without state.
- A **functional interface** has one abstract method and works with lambdas.
- Prefer abstract classes for shared state and code, interfaces for capabilities.
- Program to an interface, not to an implementation.

**Previous:** [Topic 9](09-abstraction.md) | **Next:** [Topic 11: static and final](11-static-and-final.md)