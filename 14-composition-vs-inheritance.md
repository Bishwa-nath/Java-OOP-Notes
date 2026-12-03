# Topic 14: Composition vs Inheritance

> **Level:** Intermediate | **Prerequisites:** [Topic 13: The Object Class](13-object-class.md), [Topic 7: Inheritance](07-inheritance.md), [Topic 10: Interface](10-interface.md)

## Table of Contents
1. [Overview](#1-overview)
2. [Is-A vs Has-A](#2-is-a-vs-has-a)
3. [Inheritance: Strengths and Weaknesses](#3-inheritance-strengths-and-weaknesses)
4. [Problem 1: Tight Coupling and the Fragile Base Class](#4-problem-1-tight-coupling-and-the-fragile-base-class)
5. [Problem 2: Wrong Is-A (the Penguin Problem)](#5-problem-2-wrong-is-a-the-penguin-problem)
6. [Composition and Delegation](#6-composition-and-delegation)
7. [Composition + Interface = Flexibility (Strategy)](#7-composition--interface--flexibility-strategy)
8. [Association, Aggregation, and Composition](#8-association-aggregation-and-composition)
9. [When to Use Which](#9-when-to-use-which)
10. [Complete Example](#10-complete-example)
11. [Tips and Tricks](#11-tips-and-tricks)
12. [Common Mistakes](#12-common-mistakes)
13. [Interview Questions and Answers](#13-interview-questions-and-answers)
14. [Practice Exercises](#14-practice-exercises)
15. [Summary](#15-summary)

---

## 1. Overview

Both inheritance and composition let you **reuse code**, but they model different relationships.

| | Inheritance | Composition |
|---|---|---|
| Relationship | **is-a** | **has-a** |
| Syntax | `class Dog extends Animal` | `class Car { private Engine engine; }` |
| Coupling | **Tight** (child depends on parent internals) | **Loose** (depends on a public interface) |
| Decided | At compile time (fixed) | Can change at **runtime** |
| Java limit | One parent class | Any number of parts |

> **Famous design advice (Gang of Four, *Effective Java*):** *"Favor composition over inheritance."*

This does **not** mean "never use inheritance". It means: do not reach for `extends` just to reuse code. Use it only for a true is-a relationship.

---

## 2. Is-A vs Has-A

Use the sentence test:

| Sentence | Correct design |
|---|---|
| A **Dog is an** Animal | Inheritance |
| A **Manager is an** Employee | Inheritance |
| A **Car has an** Engine | Composition |
| A **Library has** Books | Composition |
| A **Student has an** Address | Composition |
| A **Car is an** Engine | Wrong (nonsense), so do not inherit |
| A **Stack is a** Vector | Wrong in practice (see below) |

> **Real-life:** A **person has a** phone, a car, and a bank account. You would never say "Person extends Phone".

Even when "is-a" sounds right in English, ask a stricter question: **can the child be used everywhere the parent is used, without surprises?** (This is the Liskov Substitution Principle.)

---

## 3. Inheritance: Strengths and Weaknesses

**Good for**
- A true, stable is-a hierarchy (`Shape` -> `Circle`, `Rectangle`).
- Polymorphism through a common parent type.
- Sharing real common state and behavior in a small, shallow hierarchy.

**Weak because**
1. **Tight coupling:** the child depends on how the parent works internally.
2. **Fragile base class:** a change in the parent can silently break children.
3. **Exposes the parent's whole API,** including methods that do not make sense for the child.
4. **Single inheritance only:** a class can have just one parent.
5. **Fixed at compile time:** an object cannot change its parent at runtime.

---

## 4. Problem 1: Tight Coupling and the Fragile Base Class

Goal: a store that counts how many items were ever added.

**Inheritance version (broken)**

```java
class SimpleStore implements StringStore {
    protected final List<String> data = new ArrayList<>();
    public void add(String s) { data.add(s); }
    public void addAll(List<String> items) {
        for (String s : items) add(s);          // internal detail: addAll calls add
    }
    public int size() { return data.size(); }
}

class CountingStoreInherit extends SimpleStore {
    private int addCount = 0;
    @Override public void add(String s)            { addCount++; super.add(s); }
    @Override public void addAll(List<String> items) { addCount += items.size(); super.addAll(items); }
    int getAddCount() { return addCount; }
}
```

Adding 3 items with `addAll` gives `addCount = 6`, not 3:
1. `addAll` adds `3` to the counter.
2. `super.addAll` calls `add(...)` for each item, and `add` is **overridden**, so it adds `3` more.

The child's correctness depends on a **private implementation detail** of the parent (that `addAll` calls `add`). If the parent later changes that detail, the child breaks again in the opposite way. The same trap exists with `java.util.HashSet` (a well-known example in *Effective Java*), because its inherited `addAll` also calls `add`.

**Composition version (works)** is shown in the next section.

---

## 5. Problem 2: Wrong Is-A (the Penguin Problem)

```java
class Bird {
    void fly() { System.out.println("Flying"); }
}
class Penguin extends Bird {
    @Override void fly() {
        throw new UnsupportedOperationException("Penguins cannot fly!");
    }
}

void release(Bird b) { b.fly(); }   // crashes for a Penguin!
```

A `Penguin` **is a** bird biologically, but it **cannot be used wherever a `Bird` is expected**. This breaks the Liskov Substitution Principle.

Other classic examples: `Square extends Rectangle`, `Stack extends Vector` (a stack exposes `insertElementAt`, which breaks the stack idea).

**Fix with composition and interfaces:** model abilities separately (`Flyable`), and give them only to the classes that really have them.

---

## 6. Composition and Delegation

**Composition:** a class holds a **reference** to another object and uses it.
**Delegation:** the outer class **forwards** the work to the inner object.

```java
class CountingStore implements StringStore {
    private final StringStore delegate;          // HAS-A store
    private int addCount = 0;

    CountingStore(StringStore delegate) { this.delegate = delegate; }

    public void add(String s) { addCount++; delegate.add(s); }
    public void addAll(List<String> items) {
        addCount += items.size();
        delegate.addAll(items);                  // delegate's internal add() is NOT our add()
    }
    public int size() { return delegate.size(); }
    int getAddCount() { return addCount; }
}
```

Now the count is correct (3), and it does not matter how `delegate` is implemented. You can wrap **any** `StringStore`.

Real-life Java examples of composition/wrapping: `new BufferedReader(new FileReader(...))`, `Collections.unmodifiableList(list)`.

---

## 7. Composition + Interface = Flexibility (Strategy)

Instead of inheriting behavior, **plug in** behavior objects. This is the **Strategy pattern**.

```java
interface FlyBehavior { void fly(); }

class FlyWithWings implements FlyBehavior {
    public void fly() { System.out.println("flies with wings"); }
}
class NoFly implements FlyBehavior {
    public void fly() { System.out.println("cannot fly"); }
}

class Duck {
    private final String name;
    private FlyBehavior flyBehavior;                 // HAS-A behavior

    Duck(String name, FlyBehavior fb) { this.name = name; this.flyBehavior = fb; }

    void performFly() { System.out.print(name + " "); flyBehavior.fly(); }

    void setFlyBehavior(FlyBehavior fb) { this.flyBehavior = fb; }   // change at RUNTIME
}
```

A duck with an injured wing can switch from `FlyWithWings` to `NoFly` while the program runs. With inheritance, the type of an object is fixed forever.

> **Real-life:** A phone has a SIM card. You can replace the SIM without buying a new phone. If the SIM were built in by inheritance, you would need a new phone each time.

---

## 8. Association, Aggregation, and Composition

All three are **has-a** relationships; they differ in **lifetime and ownership**.

| Relationship | Meaning | Lifetime | Example |
|---|---|---|---|
| **Association** | Two classes simply know/use each other | Independent | A `Teacher` and a `Student` |
| **Aggregation** | "Has-a", the part **can exist without** the whole | Independent | A `Team` has `Player`s; players exist even if the team disbands |
| **Composition** | "Has-a", the part **cannot exist without** the whole (strong ownership) | Tied together | A `House` has `Room`s; destroy the house and the rooms are gone |

```java
class Car {
    private final Engine engine = new Engine();   // COMPOSITION: car creates and owns the engine
    private Driver driver;                        // AGGREGATION: driver is created elsewhere

    void assignDriver(Driver d) { this.driver = d; }
}
```

Hint to recognize them in code:
- Part is created **inside** the owner and never shared: **composition**.
- Part is **passed in** from outside and may be shared: **aggregation**.

(The word "composition" is used loosely to mean any has-a relationship; the strict version is the strong-ownership one.)

---

## 9. When to Use Which

| Situation | Choose |
|---|---|
| True is-a, stable hierarchy, children fully substitutable | Inheritance |
| You only want to reuse some methods of another class | **Composition** |
| Behavior must change at runtime | **Composition** (Strategy) |
| You need several capabilities in one class | Interfaces + composition |
| The parent class is not designed for extension (no docs, many internal calls) | **Composition** |
| You do not control the parent class (library class) | **Composition** (wrap it) |
| Framework requires you to extend a class (e.g., `HttpServlet`) | Inheritance, as designed |
| Common skeleton with fixed steps (Template Method) | Inheritance (abstract class) |

**Quick decision guide**
1. Is it really "A is a B" **and** can A replace B everywhere? If no, use composition.
2. Will the behavior need to change at runtime? Use composition.
3. Are you extending just to save typing? Use composition.
4. Still unsure? **Start with composition** (it is easier to change later).

---

## 10. Complete Example

```java
// FILE: Main.java
import java.util.ArrayList;
import java.util.List;

interface StringStore {
    void add(String s);
    void addAll(List<String> items);
    int size();
}

class SimpleStore implements StringStore {
    protected final List<String> data = new ArrayList<>();

    @Override public void add(String s) { data.add(s); }

    @Override public void addAll(List<String> items) {
        for (String s : items) add(s);            // addAll relies on add
    }

    @Override public int size() { return data.size(); }
}

// ----- Inheritance version: BROKEN counting -----
class CountingStoreInherit extends SimpleStore {
    private int addCount = 0;

    @Override public void add(String s) {
        addCount++;
        super.add(s);
    }

    @Override public void addAll(List<String> items) {
        addCount += items.size();
        super.addAll(items);                      // calls add() again -> double counting
    }

    int getAddCount() { return addCount; }
}

// ----- Composition version: CORRECT counting -----
class CountingStore implements StringStore {
    private final StringStore delegate;
    private int addCount = 0;

    CountingStore(StringStore delegate) { this.delegate = delegate; }

    @Override public void add(String s) {
        addCount++;
        delegate.add(s);
    }

    @Override public void addAll(List<String> items) {
        addCount += items.size();
        delegate.addAll(items);
    }

    @Override public int size() { return delegate.size(); }

    int getAddCount() { return addCount; }
}

// ----- Strategy: behavior by composition -----
interface FlyBehavior { void fly(); }

class FlyWithWings implements FlyBehavior {
    @Override public void fly() { System.out.println("flies with wings"); }
}

class NoFly implements FlyBehavior {
    @Override public void fly() { System.out.println("cannot fly"); }
}

class Duck {
    private final String name;
    private FlyBehavior flyBehavior;

    Duck(String name, FlyBehavior flyBehavior) {
        this.name = name;
        this.flyBehavior = flyBehavior;
    }

    void performFly() {
        System.out.print(name + " ");
        flyBehavior.fly();
    }

    void setFlyBehavior(FlyBehavior flyBehavior) {
        this.flyBehavior = flyBehavior;
    }
}

// ----- Composition vs aggregation -----
class Engine {
    void start() { System.out.println("Engine started"); }
}

class Driver {
    private final String name;
    Driver(String name) { this.name = name; }
    String getName() { return name; }
}

class Car {
    private final Engine engine = new Engine();   // composition: car owns the engine
    private Driver driver;                        // aggregation: driver exists on its own

    void assignDriver(Driver driver) { this.driver = driver; }

    void drive() {
        engine.start();                           // delegation
        System.out.println("Car is moving, driver: " + driver.getName());
    }
}

// ----- Penguin problem avoided with interfaces -----
interface Flyable { void fly(); }

class Bird {
    void eat() { System.out.println("Bird eats"); }
}

class Sparrow extends Bird implements Flyable {
    @Override public void fly() { System.out.println("Sparrow flies"); }
}

class Penguin extends Bird {                      // no fly(): nothing to break
    void swim() { System.out.println("Penguin swims"); }
}

public class Main {
    public static void main(String[] args) {
        List<String> items = List.of("a", "b", "c");

        CountingStoreInherit inherited = new CountingStoreInherit();
        inherited.addAll(items);
        System.out.println("Inheritance count (expected 3): " + inherited.getAddCount());

        CountingStore composed = new CountingStore(new SimpleStore());
        composed.addAll(items);
        System.out.println("Composition count (expected 3): " + composed.getAddCount());
        System.out.println("Stored items: " + composed.size());

        Duck duck = new Duck("Mallard", new FlyWithWings());
        duck.performFly();
        duck.setFlyBehavior(new NoFly());            // behavior changed at runtime
        duck.performFly();

        Car car = new Car();
        car.assignDriver(new Driver("Rahim"));
        car.drive();

        List<Flyable> flyers = List.of(new Sparrow());
        for (Flyable f : flyers) {
            f.fly();                                  // only real flyers can be in this list
        }
        new Penguin().swim();
    }
}
```

**Output**
```
Inheritance count (expected 3): 6
Composition count (expected 3): 3
Stored items: 3
Mallard flies with wings
Mallard cannot fly
Engine started
Car is moving, driver: Rahim
Sparrow flies
Penguin swims
```

---

## 11. Tips and Tricks

- **Sentence test first:** say "A is a B" and "A has a B" out loud. The one that sounds right is the relationship.
- **Substitution test:** "Can I pass a `Child` anywhere a `Parent` is expected, without surprises?" If not, do not inherit.
- **Default to composition,** and use inheritance when you have a clear, stable, shallow is-a hierarchy.
- **Depend on interfaces** (`StringStore`), not concrete classes, in the fields of a composed class. That is what makes parts swappable.
- **Design for inheritance or forbid it.** If a class is not meant to be extended, mark it `final`. If it is, document which methods call which.
- **Keep hierarchies shallow** (two or three levels). Deep trees are hard to understand.
- **Delegate with care:** each delegating method is just a one-liner forwarding the call. IDEs can generate them (IntelliJ: *Code -> Delegate Methods*).
- **Use dependency injection:** pass the part into the constructor (`new CountingStore(new SimpleStore())`). This makes testing easy because you can pass a fake part.
- **Interfaces + composition replace most multiple-inheritance needs.**
- **Do not extend a class only to get one method.** Create an object and call the method.
- **Final check before writing `extends`:** "Am I okay with the child exposing *every* public method of the parent?"

---

## 12. Common Mistakes

| Mistake | Problem | Fix |
|---|---|---|
| `Car extends Engine` | Wrong relationship | `Car` has an `Engine` |
| Inheriting only to reuse code | Tight coupling, fragile base class | Composition + delegation |
| Overriding methods that the parent calls internally | Double counting, surprising behavior | Wrap the object instead |
| Subclass throws `UnsupportedOperationException` for an inherited method | Breaks substitution (Penguin problem) | Redesign with interfaces |
| Deep inheritance trees | Hard to read and change | Flatten with composition |
| Exposing the composed object publicly | Callers bypass your class | Keep it `private` and delegate |
| Using concrete types for the composed field | Hard to swap or test | Use an interface type |
| Thinking "composition over inheritance" means never inherit | Over-correction | Inherit for true, stable is-a relations |
| Mixing up aggregation and composition | Wrong lifecycle assumptions | Ask: can the part live without the whole? |

---

## 13. Interview Questions and Answers

**Q1. What is the difference between inheritance and composition?**
Inheritance models an **is-a** relationship using `extends` and reuses the parent's code. Composition models a **has-a** relationship: a class holds a reference to another object and delegates work to it.

**Q2. Why is "favor composition over inheritance" a common recommendation?**
Composition has looser coupling, allows behavior to change at runtime, avoids the fragile base class problem, and is not limited by Java's single inheritance.

**Q3. What is the fragile base class problem?**
A change in a parent class (even an internal one) unexpectedly breaks subclasses that depend on its implementation details. Example: a child overriding `add` and `addAll` and double counting because the parent's `addAll` calls `add`.

**Q4. Give an example where inheritance is the right choice.**
A stable is-a hierarchy with full substitutability, such as `Shape` -> `Circle`/`Rectangle`, or when a framework requires extending a base class.

**Q5. What is the Liskov Substitution Principle?**
Objects of a subclass must be usable wherever the parent is expected without breaking correctness. `Penguin extends Bird` with a `fly()` that throws violates it.

**Q6. What is delegation?**
An object handing a request to a helper object it holds, instead of doing the work itself. It is the mechanism that makes composition work.

**Q7. What is the difference between aggregation and composition?**
Both are has-a. In aggregation the part can exist independently of the whole (`Team` and `Player`). In composition the part's life is tied to the whole (`House` and `Room`).

**Q8. What is the difference between association and aggregation?**
Association is a general "uses/knows" relationship between classes. Aggregation is a specific, whole-part form of association.

**Q9. Can composition change behavior at runtime? Can inheritance?**
Composition can, by swapping the held object (Strategy pattern). Inheritance is fixed when the class is compiled.

**Q10. What is the Strategy pattern?**
A design pattern that puts interchangeable algorithms behind an interface and lets a class hold one by composition, so the algorithm can be replaced at runtime.

**Q11. Can Java do multiple inheritance?**
Not with classes. Use interfaces (multiple `implements`) combined with composition.

**Q12. Why is `Stack extends Vector` considered a poor design?**
A `Stack` inherits all `Vector` methods (like `insertElementAt`), letting callers break stack behavior. Composition (a stack holding a list privately) would expose only `push`, `pop`, and `peek`.

**Q13. How do you decide between inheritance and composition?**
Check that it is truly is-a and substitutable, whether behavior must change at runtime, and whether you are only trying to reuse code. When in doubt, choose composition.

**Q14. Does composition have downsides?**
More small classes, and you must write delegating methods. The trade-off is flexibility and safer code.

**Q15. How does `BufferedReader` illustrate composition?**
A `BufferedReader` **wraps** another `Reader` (`new BufferedReader(new FileReader(...))`) and adds buffering by delegating to it. It does not extend each specific reader.

**Q16. How does composition help testing?**
You can inject a fake or mock part through the constructor (dependency injection) and test the outer class in isolation.

**Q17. When should a class be `final`?**
When it is not designed for inheritance (value classes, security-sensitive classes, classes whose internals would be fragile if overridden).

**Q18. Output question:** what does `CountingStoreInherit` print for three `addAll` items?
**Answer:** `6`, because `addAll` adds 3, then `super.addAll` calls the overridden `add` three times, adding 3 more.

---

## 14. Practice Exercises

1. Rewrite `Car extends Engine` correctly using composition. Add `Engine` start/stop and call them from `Car`.
2. Build a `Stack` class that **has a** `List` internally (composition) and exposes only `push`, `pop`, `peek`, `isEmpty`.
3. Create a `PaymentProcessor` that **has a** `PaymentMethod` (interface) and lets you switch between `CardPayment` and `MobilePayment` at runtime.
4. Show the Penguin problem with inheritance, then fix it with a `Flyable` interface.
5. Draw (or list) which of these are aggregation and which are composition: `University-Department`, `Department-Professor`, `Order-OrderLine`, `Playlist-Song`.
6. Wrap `java.util.ArrayList<String>` in your own class that counts how many times `add` was called (composition + delegation).

---

## 15. Summary

- **Inheritance = is-a** (compile-time, tight coupling); **composition = has-a** (runtime flexible, loose coupling).
- Inheritance can cause the **fragile base class** and **substitution** problems.
- Composition + interfaces gives swappable parts and the **Strategy** pattern.
- **Aggregation:** part lives independently. **Composition (strict):** part dies with the whole.
- **Favor composition over inheritance**, but use inheritance for true, stable is-a relationships.

**Previous:** [Topic 13](13-object-class.md) | **Next:** [Topic 15: Exception Handling](15-exception-handling.md)