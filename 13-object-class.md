# Topic 13: The `Object` Class (`toString`, `equals`, `hashCode`)

> **Level:** Intermediate | **Prerequisites:** [Topic 12: Access Modifiers](12-access-modifier.md), [Topic 7: Inheritance](07-inheritance.md)

## Table of Contents
1. [Overview](#1-overview)
2. [Methods of `Object`](#2-methods-of-object)
3. [`toString()`](#3-tostring)
4. [`==` vs `equals()`](#4--vs-equals)
5. [Overriding `equals()` Correctly](#5-overriding-equals-correctly)
6. [`hashCode()` and Why It Matters](#6-hashcode-and-why-it-matters)
7. [The equals/hashCode Contract](#7-the-equalshashcode-contract)
8. [`getClass()` vs `instanceof` in `equals`](#8-getclass-vs-instanceof-in-equals)
9. [Records: Free `toString`, `equals`, `hashCode`](#9-records-free-tostring-equals-hashcode)
10. [Other `Object` Methods](#10-other-object-methods)
11. [Complete Example](#11-complete-example)
12. [Tips and Tricks](#12-tips-and-tricks)
13. [Common Mistakes](#13-common-mistakes)
14. [Interview Questions and Answers](#14-interview-questions-and-answers)
15. [Practice Exercises](#15-practice-exercises)
16. [Summary](#16-summary)

---

## 1. Overview

`java.lang.Object` is the **root of every class** in Java. If you write `class Student { }`, the compiler treats it as `class Student extends Object { }`. So every object you ever create automatically has the methods of `Object`.

> **Real-life analogy:** Every person is born with a basic ID (a name tag, a way to be compared, a way to be sorted into a group). `Object` provides that basic "ID kit" to every class, but the default kit is generic. You often **customize** it for your own class.

The three most important methods to customize:

| Method | Question it answers | Default behavior |
|---|---|---|
| `toString()` | "How do I print you?" | `ClassName@hexHashCode` (not useful) |
| `equals(Object)` | "Are you the same as that one?" | Same reference only (like `==`) |
| `hashCode()` | "Which bucket should you go in?" | Based on the object's identity |

---

## 2. Methods of `Object`

| Method | Purpose |
|---|---|
| `String toString()` | Text representation |
| `boolean equals(Object o)` | Logical equality |
| `int hashCode()` | Hash value for hash-based collections |
| `Class<?> getClass()` | Runtime class of the object (`final`) |
| `protected Object clone()` | Copy of the object (needs `Cloneable`) |
| `void wait()`, `notify()`, `notifyAll()` | Thread coordination (all `final`) |
| `protected void finalize()` | Old cleanup hook, **deprecated for removal**; do not use |

---

## 3. `toString()`

When you print an object or concatenate it with a string, Java calls `toString()`.

```java
class Student {
    int id; String name;
    Student(int id, String name) { this.id = id; this.name = name; }
}
System.out.println(new Student(1, "Ayesha"));   // Student@1b6d3586   (useless)
```

Override it to get readable output:

```java
@Override
public String toString() {
    return "Student{id=" + id + ", name='" + name + "'}";
}
// prints: Student{id=1, name='Ayesha'}
```

> **Where it helps:** debugging, logging, printing lists (`[Student{...}, Student{...}]`), and error messages.

---

## 4. `==` vs `equals()`

| | `==` | `equals()` |
|---|---|---|
| For primitives | Compares **values** | Not available |
| For objects | Compares **references** (same object in memory?) | Compares **content**, if overridden |
| Can you change it? | No | Yes (override it) |

```java
String a = "hi";
String b = new String("hi");
System.out.println(a == b);        // false  (different objects)
System.out.println(a.equals(b));   // true   (same characters)
```

`String`, `Integer`, `List`, and many other classes already override `equals()`. **Your own classes do not**, until you write it. The default `Object.equals()` is exactly `this == obj`.

> **Real-life:** Two printed copies of the same ID card are **equal** in content (`equals`) but they are not the **same piece of paper** (`==`).

---

## 5. Overriding `equals()` Correctly

Standard recipe:

```java
@Override
public boolean equals(Object o) {
    if (this == o) return true;                        // 1. same reference: fast exit
    if (o == null || getClass() != o.getClass())       // 2. null or different class: false
        return false;
    Student s = (Student) o;                           // 3. safe cast
    return id == s.id && Objects.equals(name, s.name); // 4. compare the important fields
}
```

**Rules for a correct `equals()` (the contract):**
1. **Reflexive:** `x.equals(x)` is `true`.
2. **Symmetric:** if `x.equals(y)` then `y.equals(x)`.
3. **Transitive:** if `x.equals(y)` and `y.equals(z)` then `x.equals(z)`.
4. **Consistent:** repeated calls give the same result if nothing changed.
5. **Null:** `x.equals(null)` is `false` (never throws).

Compare `double` fields with `Double.compare(a, b) == 0`, and use `Objects.equals(a, b)` for object fields (it is null-safe).

---

## 6. `hashCode()` and Why It Matters

`HashMap`, `HashSet`, and `Hashtable` use `hashCode()` to decide **which bucket** an object goes into. To find an object, they:
1. compute `hashCode()` and jump to a bucket, then
2. call `equals()` on the objects in that bucket.

> **Analogy:** A library. `hashCode()` tells you the **shelf**. `equals()` tells you whether this is **the book you want** once you are at the shelf. If two equal books sit on different shelves, you will never find the second one.

```java
@Override
public int hashCode() {
    return Objects.hash(id, name);       // same fields as equals()
}
```

If you override `equals()` **without** `hashCode()`, two "equal" objects can have different hash codes. Then a `HashSet` may keep both, and `HashMap.get()` may fail to find a key you just inserted.

---

## 7. The equals/hashCode Contract

1. If `a.equals(b)` is `true`, then `a.hashCode() == b.hashCode()` **must** be true.
2. If `a.hashCode() == b.hashCode()`, the objects **may or may not** be equal (hash collisions are allowed).
3. If `a.hashCode() != b.hashCode()`, then `a.equals(b)` must be `false`.
4. `hashCode()` must give the same value while the fields used in `equals()` do not change.

**Golden rule: always override `equals()` and `hashCode()` together, using the same fields.**

A legal but terrible `hashCode()` is `return 1;` (it works, but every object lands in one bucket and the collection becomes slow).

---

## 8. `getClass()` vs `instanceof` in `equals`

| Approach | Behavior | When to use |
|---|---|---|
| `getClass() != o.getClass()` | Objects must be of the **exact same class** | Safe default; keeps symmetry with subclasses |
| `o instanceof Student` | Subclass objects can equal parent objects | Only when the class is `final`, or you really want it (e.g., `List` equality) |

With `instanceof` and a subclass that adds fields, symmetry can break: `parent.equals(child)` may be true while `child.equals(parent)` is false. This is a classic interview trap.

---

## 9. Records: Free `toString`, `equals`, `hashCode`

Since Java 16, a `record` generates all three for you, based on all components.

```java
record Point(int x, int y) { }

Point p1 = new Point(1, 2);
Point p2 = new Point(1, 2);
System.out.println(p1);             // Point[x=1, y=2]
System.out.println(p1.equals(p2));  // true
```

Use records for simple immutable data holders and save the boilerplate.

---

## 10. Other `Object` Methods

- **`getClass()`**: `obj.getClass().getSimpleName()` returns e.g. `"Student"`. It is `final` and returns the **runtime** class.
- **`clone()`**: creates a copy. Needs `implements Cloneable`, and the default is a **shallow** copy. Modern code prefers copy constructors or factory methods.
- **`wait()` / `notify()` / `notifyAll()`**: used in multithreading to coordinate threads (you will meet them in a concurrency topic).
- **`finalize()`**: deprecated for removal. Use `try-with-resources` or `Cleaner` instead.

---

## 11. Complete Example

```java
// FILE: Main.java
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

class BadStudent {                       // overrides nothing
    private final int id;
    private final String name;
    BadStudent(int id, String name) { this.id = id; this.name = name; }
}

class OnlyEquals {                       // overrides equals but forgets hashCode
    private final int id;
    OnlyEquals(int id) { this.id = id; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return id == ((OnlyEquals) o).id;
    }
}

class Student {
    private final int id;
    private final String name;

    Student(int id, String name) {
        this.id = id;
        this.name = name;
    }

    @Override
    public String toString() {
        return "Student{id=" + id + ", name='" + name + "'}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Student s = (Student) o;
        return id == s.id && Objects.equals(name, s.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name);
    }
}

record Point(int x, int y) { }

public class Main {
    public static void main(String[] args) {
        // 1. Default Object behavior
        BadStudent b1 = new BadStudent(1, "Ayesha");
        BadStudent b2 = new BadStudent(1, "Ayesha");
        System.out.println(b1 == b2);
        System.out.println(b1.equals(b2));
        System.out.println(b1.toString().startsWith("BadStudent@"));

        // 2. Properly overridden methods
        Student s1 = new Student(1, "Ayesha");
        Student s2 = new Student(1, "Ayesha");
        System.out.println(s1);
        System.out.println(s1 == s2);
        System.out.println(s1.equals(s2));
        System.out.println(s1.equals(null));
        System.out.println(s1.hashCode() == s2.hashCode());

        // 3. Effect on HashSet
        Set<Student> good = new HashSet<>();
        good.add(s1);
        good.add(s2);
        System.out.println("Good set size = " + good.size());

        Set<BadStudent> bad = new HashSet<>();
        bad.add(b1);
        bad.add(b2);
        System.out.println("Bad set size = " + bad.size());

        // 4. equals without hashCode (almost always keeps both)
        Set<OnlyEquals> half = new HashSet<>();
        half.add(new OnlyEquals(7));
        half.add(new OnlyEquals(7));
        System.out.println("Equals-only set size = " + half.size());

        // 5. String: == vs equals
        String a = "hi";
        String b = new String("hi");
        System.out.println(a == b);
        System.out.println(a.equals(b));

        // 6. Record gives all three for free
        Point p1 = new Point(1, 2);
        Point p2 = new Point(1, 2);
        System.out.println(p1);
        System.out.println(p1.equals(p2));

        // 7. getClass()
        System.out.println(s1.getClass().getSimpleName());
    }
}
```

**Output**
```
false
false
true
Student{id=1, name='Ayesha'}
false
true
false
true
Good set size = 1
Bad set size = 2
Equals-only set size = 2
false
true
Point[x=1, y=2]
true
Student
```

---

## 12. Tips and Tricks

- **Always override `toString()`** in your own classes. It makes debugging and logging far easier.
- **Override `equals()` and `hashCode()` together, from the same fields.** Let the IDE generate them: IntelliJ `Alt+Insert` -> *equals() and hashCode()*; Eclipse `Alt+Shift+S` -> *Generate hashCode() and equals()*.
- **Use `Objects.equals(a, b)` and `Objects.hash(...)`** so you do not need manual `null` checks.
- **Only include fields that define identity.** A student's `id` and `name` may define equality; a cached value or a "last login" timestamp should not.
- **Never use mutable fields in `hashCode()` for objects stored in a `HashSet`/`HashMap` key.** If the field changes after insertion, the object is in the wrong bucket and can no longer be found.
- **Use `equals()` for content, `==` for identity.** Never compare Strings with `==`.
- **`@Override` is critical here.** A common bug is writing `equals(Student s)` (overload, not override), which the collections will ignore. Using `@Override` makes the compiler catch it.
- **Prefer `record` for simple data classes** (Java 16+).
- **Lombok** (`@EqualsAndHashCode`, `@ToString`, `@Data`) is common in real projects, but know how to write them by hand for interviews.
- **Do not log sensitive data in `toString()`** (passwords, tokens).

---

## 13. Common Mistakes

| Mistake | Problem | Fix |
|---|---|---|
| Overriding `equals` but not `hashCode` | Breaks `HashSet` and `HashMap` | Override both together |
| `equals(Student s)` instead of `equals(Object o)` | Overload, not override; collections ignore it | Use `Object o` and `@Override` |
| Comparing strings with `==` | Compares references; often `false` | Use `.equals()` |
| `equals` that throws `NullPointerException` on `null` | Violates the contract | Check `o == null` first |
| Using mutable fields in `hashCode` for map keys | Object becomes "lost" in the map | Use immutable fields for keys |
| Using different fields in `equals` and `hashCode` | Equal objects get different hashes | Use the same fields |
| Forgetting `toString()` | `Student@1b6d3586` in logs | Override it |
| Using `instanceof` in `equals` with subclasses carelessly | Breaks symmetry | Use `getClass()` or make the class `final` |
| Calling `hashCode()` and expecting a unique value | Different objects may share a hash | Never treat it as an ID |

---

## 14. Interview Questions and Answers

**Q1. What is the `Object` class?**
The root superclass of all Java classes. Every class directly or indirectly extends it, so every object has `toString()`, `equals()`, `hashCode()`, `getClass()`, and other methods.

**Q2. What is the difference between `==` and `equals()`?**
`==` compares primitive values or object references (identity). `equals()` compares logical content when overridden. The default `Object.equals()` behaves like `==`.

**Q3. Why override `toString()`?**
The default output (`ClassName@hash`) is not meaningful. Overriding gives a readable description for debugging, logging, and printing.

**Q4. Why should you override `hashCode()` whenever you override `equals()`?**
Hash-based collections use `hashCode()` first to locate a bucket. If equal objects have different hash codes, they land in different buckets and the collection treats them as different, breaking `HashSet`, `HashMap`, and `Hashtable`.

**Q5. State the equals/hashCode contract.**
If two objects are equal by `equals()`, their `hashCode()` values must be equal. Unequal objects may share a hash code. `hashCode()` must stay consistent while the fields used in `equals()` are unchanged.

**Q6. What are the properties of a correct `equals()`?**
Reflexive, symmetric, transitive, consistent, and `x.equals(null)` is `false`.

**Q7. What happens if two objects have the same hash code?**
That is a **collision**. They go to the same bucket and `equals()` is used to tell them apart.

**Q8. Is it legal for `hashCode()` to always return the same number?**
Yes, it meets the contract, but performance drops to that of a list because every entry is in one bucket.

**Q9. What is the difference between `getClass()` and `instanceof` in `equals()`?**
`getClass()` requires the exact same class. `instanceof` also accepts subclasses, which can break symmetry. Use `getClass()` unless the class is `final`.

**Q10. How does `HashSet` detect duplicates?**
It computes `hashCode()` to find the bucket, then uses `equals()` against the entries there. An element is a duplicate only if both agree.

**Q11. What is the default `hashCode()` of an object?**
A value derived from the object's identity (often related to its memory address, but not guaranteed to be the address).

**Q12. What is the default `toString()` format?**
`getClass().getName() + "@" + Integer.toHexString(hashCode())`.

**Q13. Can we override `getClass()`?**
No. It is `final`.

**Q14. Why is `String` safe as a `HashMap` key?**
It is immutable, so its hash code never changes, and it overrides `equals()` and `hashCode()` by content.

**Q15. What does `Objects.hash(a, b)` do?**
It builds a hash code from several fields using `Arrays.hashCode`, so you do not need to write the math yourself.

**Q16. What is a shallow copy vs a deep copy (`clone()`)?**
A shallow copy copies field values (references are shared). A deep copy also copies the referenced objects. The default `clone()` is shallow.

**Q17. What do records generate?**
`toString()`, `equals()`, `hashCode()`, accessors, and a canonical constructor, all based on the record components.

**Q18. Output question:**
```java
class P { int x; P(int x) { this.x = x; }
          public boolean equals(Object o) { return o instanceof P p && p.x == x; } }
Set<P> set = new HashSet<>();
set.add(new P(1));
System.out.println(set.contains(new P(1)));
```
**Answer:** Almost always `false`. `equals()` says they match, but `hashCode()` is not overridden, so the two objects have different hash codes and the lookup goes to a different bucket.

**Q19. What is wrong with `public boolean equals(Student s)`?**
It overloads `equals` instead of overriding `Object.equals(Object)`. Collections call the `Object` version, so your logic is never used. `@Override` would show the error.

---

## 15. Practice Exercises

1. Create a `Book` class with `isbn`, `title`, and `author`. Override `toString()`, `equals()`, `hashCode()`. Add two equal books to a `HashSet` and verify the size is 1.
2. Remove `hashCode()` from your `Book` and observe what changes in the `HashSet` and in `HashMap.get(...)`.
3. Write a `Point` class by hand and then as a `record`. Compare the amount of code.
4. Create a subclass `ColorPoint extends Point` (with an extra `color`) and show how `instanceof`-based `equals` can break symmetry.
5. Use a mutable field in `hashCode()`, put the object in a `HashSet`, change the field, and show that `contains()` now fails.
6. Print an object of a class with no `toString()` and read the default output. Then override `toString()`.

---

## 16. Summary

- Every class extends `Object`, so every object has `toString()`, `equals()`, `hashCode()`, `getClass()`.
- `==` checks identity; `equals()` checks logical equality (when overridden).
- **Always override `equals()` and `hashCode()` together**, using the same fields.
- Override `toString()` for readable output.
- Hash collections use `hashCode()` to find the bucket, then `equals()` to compare.
- Records generate all three for free.

**Previous:** [Topic 12](12-access-modifier.md) | **Next:** [Topic 14: Composition vs Inheritance](14-composition-vs-inheritance.md)