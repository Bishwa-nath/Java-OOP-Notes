# Topic 11: `static` and `final` Keywords

> **Level:** Intermediate | **Prerequisites:** [Topic 10: Interface](10-interface.md)

## Table of Contents
1. [Overview](#1-overview)
2. [The `static` Keyword](#2-the-static-keyword)
3. [Static Variables](#3-static-variables)
4. [Static Methods](#4-static-methods)
5. [Static Blocks and Initialization Order](#5-static-blocks-and-initialization-order)
6. [Static Nested Classes](#6-static-nested-classes)
7. [The `final` Keyword](#7-the-final-keyword)
8. [final Variables, Methods, and Classes](#8-final-variables-methods-and-classes)
9. [`final` Does Not Mean Immutable](#9-final-does-not-mean-immutable)
10. [`static final` Constants](#10-static-final-constants)
11. [Complete Example](#11-complete-example)
12. [Tips and Tricks](#12-tips-and-tricks)
13. [Common Mistakes](#13-common-mistakes)
14. [Interview Questions and Answers](#14-interview-questions-and-answers)
15. [Practice Exercises](#15-practice-exercises)
16. [Summary](#16-summary)

---

## 1. Overview

| Keyword | Core meaning | One-line memory |
|---|---|---|
| `static` | Belongs to the **class**, not to any one object | One copy, shared by all |
| `final` | **Cannot be changed** after it is set | Locked |

They solve different problems and are often used **together** (`static final` for constants).

---

## 2. The `static` Keyword

Normally every object has its **own copy** of each instance field. A `static` member has **one copy for the whole class**, shared by all objects. It is created when the class is loaded, even if no object exists.

> **Real-life examples**
> - **School name:** every student has their own name and roll (instance), but the school name is the same for all (static).
> - **Bank interest rate:** one rate applies to every account.
> - **Visitor counter:** one counter for the whole website, not one per visitor.

`static` can be applied to: variables, methods, blocks, and nested classes.

---

## 3. Static Variables

```java
class Student {
    String name;                           // each student has own name
    static String school = "ABC School";   // shared by all
    static int count = 0;                  // shared counter

    Student(String name) {
        this.name = name;
        count++;                           // every new object increases the same counter
    }
}
```

```java
new Student("Ayesha");
new Student("Rahim");
System.out.println(Student.count);   // 2
```

```
Method area (one copy)            Heap (one per object)
+----------------------+          +-----------------+
| Student.school       |          | s1: name=Ayesha |
| Student.count = 2    |          | s2: name=Rahim  |
+----------------------+          +-----------------+
```

**Access it with the class name** (`Student.count`), not through an object. Accessing through an object works but is misleading.

---

## 4. Static Methods

A static method belongs to the class and can be called **without creating an object**.

```java
class MathUtil {
    static int square(int x) { return x * x; }
}
int r = MathUtil.square(5);
```

You already use them: `Math.max()`, `Integer.parseInt()`, and `main`.

### Why is `main` static?
The JVM must start your program **before any object exists**, so it needs a method it can call without an object.

### Rules of static methods

| Rule | Reason |
|---|---|
| Can access only **static** members directly | Instance members need an object |
| Cannot use `this` or `super` | There is no current object |
| Cannot be **overridden** (only hidden) | Resolved at compile time by the reference type |
| Can be called by class name | No object needed |
| Instance methods **can** access static members | Static members always exist |

```java
class Demo {
    int x = 10;
    static int y = 20;

    static void test() {
        System.out.println(y);      // OK
        // System.out.println(x);   // ERROR: non-static variable x cannot be referenced from a static context
    }
}
```

To use an instance member from a static method, create an object first: `new Demo().x`.

---

## 5. Static Blocks and Initialization Order

A **static block** runs **once**, when the class is first loaded. It is used for complex static initialization.

```java
class Config {
    static final int MAX;
    static {
        MAX = 100;
        System.out.println("static block runs once");
    }
    { System.out.println("instance block runs per object"); }
    Config() { System.out.println("constructor runs per object"); }
}
```

**Order when you create the first object:**
1. Static variables and static blocks (in the order written), **once**.
2. Instance variables and instance blocks (in the order written), **every object**.
3. The constructor body, **every object**.

---

## 6. Static Nested Classes

A `static` class declared inside another class does **not** need an outer object. It can access only the outer class's static members directly.

```java
class Outer {
    static class Helper {
        void hi() { System.out.println("Hi from Helper"); }
    }
}
Outer.Helper h = new Outer.Helper();   // no Outer object needed
```

A common use is the **Builder** pattern (`Pizza.Builder`). Only nested classes can be `static`; top-level classes cannot.

---

## 7. The `final` Keyword

`final` means "**this cannot be changed**". It applies to variables, methods, and classes, with a different effect for each.

| Applied to | Effect | Example |
|---|---|---|
| Variable | Value can be assigned only once | `final int MAX = 10;` |
| Method | Cannot be **overridden** | `final void show()` |
| Class | Cannot be **extended** | `final class String` |
| Parameter | Cannot be reassigned inside the method | `void f(final int x)` |

---

## 8. final Variables, Methods, and Classes

### final variable
```java
final int x = 10;
x = 20;                // ERROR: cannot assign a value to final variable x
```

**Blank final:** declared without a value and assigned exactly once, normally in the constructor.

```java
class Account {
    private final int id;            // blank final
    Account(int id) { this.id = id; }   // must be assigned in every constructor
}
```

### final method
```java
class Parent {
    final void rule() { System.out.println("Cannot change me"); }
}
class Child extends Parent {
    // void rule() { }    // ERROR: cannot override final method
}
```

### final class
```java
final class Money { }
// class Euro extends Money { }   // ERROR: cannot inherit from final class
```

Famous final classes: `String`, `Integer`, `Math`. Final classes are good for **immutable** designs and security.

---

## 9. `final` Does Not Mean Immutable

For a **reference** variable, `final` means **the reference cannot point to a different object**. The object's contents **can** still change.

```java
final StringBuilder sb = new StringBuilder("Hi");
sb.append(" there");         // OK: modifying the object
// sb = new StringBuilder(); // ERROR: re-pointing the reference

final int[] arr = {1, 2, 3};
arr[0] = 99;                 // OK
// arr = new int[5];         // ERROR
```

> **Analogy:** A `final` reference is a house address written in permanent ink. You cannot change *which* house it points to, but you can still rearrange the furniture inside.

To make an object truly unchangeable, use `final` fields **plus** no setters (see Topic 6 on immutable classes).

---

## 10. `static final` Constants

A `static final` field is a **constant**: one shared, unchangeable value. Name it in `UPPER_SNAKE_CASE`.

```java
class Circle {
    static final double PI = 3.14159;
    static final int MAX_RADIUS = 1000;
}
double area = Circle.PI * 5 * 5;
```

For primitives and `String`, a `static final` initialized with a constant expression becomes a **compile-time constant**: the compiler may inline it everywhere.

---

## 11. Complete Example

```java
// FILE: Main.java
class Student {
    private static int count = 0;                 // shared counter
    static final String SCHOOL = "ABC School";    // constant
    private final int id;                         // blank final, set once per object
    private final String name;

    static {
        System.out.println("Student class loaded");
    }

    Student(String name) {
        this.name = name;
        this.id = ++count;                        // unique id from the shared counter
    }

    static int getCount() { return count; }

    void show() {
        System.out.println(id + " | " + name + " | " + SCHOOL);
    }
}

class MathUtil {
    private MathUtil() { }                        // utility class: no objects needed
    static int square(int x) { return x * x; }
    static int max(int a, int b) { return a > b ? a : b; }
}

class Parent {
    final void rule() { System.out.println("Parent rule: cannot be overridden"); }
    static void hello() { System.out.println("Parent static"); }
}

class Child extends Parent {
    static void hello() { System.out.println("Child static (hides, not overrides)"); }
}

class Order {
    static { System.out.println("1. static block"); }
    { System.out.println("2. instance block"); }
    Order() { System.out.println("3. constructor"); }
}

class Outer {
    private static int secret = 42;
    static class Helper {
        void reveal() { System.out.println("Outer secret = " + secret); }
    }
}

public class Main {
    public static void main(String[] args) {
        System.out.println("Count before: " + Student.getCount());
        new Student("Ayesha").show();
        new Student("Rahim").show();
        System.out.println("Count after: " + Student.getCount());

        System.out.println(MathUtil.square(7) + " " + MathUtil.max(3, 9));

        new Child().rule();
        Parent p = new Child();
        p.hello();                                // static: decided by reference type
        Child.hello();

        System.out.println("--- init order ---");
        new Order();
        new Order();

        new Outer.Helper().reveal();

        final StringBuilder sb = new StringBuilder("Hi");
        sb.append(" there");                      // allowed: object changes
        System.out.println(sb);

        final int[] arr = {1, 2, 3};
        arr[0] = 99;
        System.out.println(arr[0]);
    }
}
```

**Output**
```
Count before: 0
Student class loaded
1 | Ayesha | ABC School
2 | Rahim | ABC School
Count after: 2
49 9
Parent rule: cannot be overridden
Parent static
Child static (hides, not overrides)
--- init order ---
1. static block
2. instance block
3. constructor
2. instance block
3. constructor
Outer secret = 42
Hi there
99
```

> Note: `"Count before: 0"` is printed **before** `"Student class loaded"`? Calling `Student.getCount()` loads the class, so the static block runs at that call. The first line shows what happens: the string is built after `getCount()` returns, so the static block message appears first. Run the code and watch the order.

---

## 12. Tips and Tricks

- **Use `static` for things that do not depend on an object's state:** utility methods (`MathUtil.square`), constants, counters, factory methods.
- **Avoid mutable static variables** (a changeable shared counter or list). They behave like hidden global state and are not thread-safe. Prefer `final` and immutable data.
- **Always access statics by class name:** `Student.count`, not `s1.count`.
- **Constants:** `static final` + `UPPER_SNAKE_CASE`. Do not scatter "magic numbers" in code.
- **Make utility classes non-instantiable** with a `private` constructor (like `Math`).
- **Default to `final`:** make fields, parameters, and local variables `final` whenever they should not change. It prevents accidental bugs and documents intent.
- **Make a class `final`** when it should never be subclassed (immutable value classes, security-sensitive classes).
- **`final` in lambdas:** local variables used inside a lambda must be `final` or *effectively final* (never reassigned).
- **Do not call a non-static method from `main` directly.** Create an object first, or make the helper `static`.
- **Static order trap:** static fields are initialized top to bottom. Using a static field before its declaration line can give the default value.
- **Prefer `enum`** to groups of `static final int` constants (type safe).

---

## 13. Common Mistakes

| Mistake | Problem | Fix |
|---|---|---|
| Using an instance variable in a static method | Compile error | Create an object, or make the field static |
| Using `this` in a static method | Compile error | Pass an object as a parameter |
| Expecting static methods to be overridden | They are hidden, resolved by reference type | Use instance methods for polymorphism |
| Forgetting to assign a blank `final` in a constructor | Compile error | Assign it in every constructor |
| Thinking `final` makes an object immutable | Only the reference is fixed | Use immutable design (no setters, `final` fields) |
| Using a static variable for per-object data | All objects share one value | Make it an instance field |
| Marking a method both `abstract` and `final` | Compile error (contradiction) | Choose one |
| Reassigning a `final` parameter | Compile error | Use a new local variable |
| Mutable static `List` used everywhere | Unexpected changes and thread problems | Keep state in instances |

---

## 14. Interview Questions and Answers

**Q1. What does the `static` keyword mean?**
A static member belongs to the class rather than to any object. There is one shared copy, created when the class is loaded.

**Q2. Where can `static` be used?**
On variables, methods, blocks, and nested classes. It cannot be used on top-level classes or constructors.

**Q3. Why is the `main` method static?**
The JVM calls it before any object exists, so it must be callable without creating an object.

**Q4. Can a static method access non-static members?**
Not directly, because there is no current object. It can do so through an object reference.

**Q5. Can a static method use `this` or `super`?**
No.

**Q6. Can we override a static method?**
No. A static method with the same signature in a subclass **hides** the parent's. Which one runs is decided by the reference type at compile time.

**Q7. What is a static block? When does it run?**
A block of code in a class marked `static { }`. It runs once, when the class is loaded, and is used for static initialization.

**Q8. What is the execution order of static block, instance block, and constructor?**
Static block (once) -> instance block -> constructor (the last two for each object).

**Q9. What is a static nested class? How is it different from an inner class?**
A static nested class does not hold a reference to an outer object and can be created as `new Outer.Nested()`. A non-static inner class needs an outer instance (`outer.new Inner()`) and can access the outer instance members.

**Q10. What does `final` mean for a variable, method, and class?**
Variable: assigned once, cannot change. Method: cannot be overridden. Class: cannot be extended.

**Q11. What is a blank final variable?**
A `final` variable declared without a value. It must be assigned exactly once, in the constructor or an initializer block.

**Q12. Does `final` make an object immutable?**
No. A `final` reference cannot point elsewhere, but the object's state may still change unless the class is designed to be immutable.

**Q13. What is a `static final` variable?**
A constant: one shared, unchangeable value for the class, named in UPPER_SNAKE_CASE.

**Q14. Can a constructor be `static` or `final`?**
No. Constructors belong to object creation and are not inherited, so neither modifier makes sense.

**Q15. Can we declare a `final` method in an abstract class?**
Yes. This is the basis of the Template Method pattern.

**Q16. What are some `final` classes in Java?**
`String`, `Integer` (and the other wrapper classes), `Math`, `System`.

**Q17. What is an "effectively final" variable?**
A local variable that is never reassigned after its first assignment. It can be used inside lambdas and anonymous classes even without the `final` keyword.

**Q18. What is the difference between `final`, `finally`, and `finalize`?**
`final` is a modifier. `finally` is a block that runs after `try`/`catch` (Topic 15). `finalize()` was a method called by the garbage collector; it is deprecated and should not be used.

**Q19. Is a static variable stored in the heap or the stack?**
It belongs to the class, so its value lives with the class data (not per object). Conceptually it is "shared class-level storage", and an object it points to lives on the heap.

**Q20. Output question:**
```java
class A {
    static int x = 5;
    int y = 5;
}
A a1 = new A(), a2 = new A();
a1.x = 10; a1.y = 10;
System.out.println(a2.x + " " + a2.y);
```
**Answer:** `10 5`. `x` is shared, `y` belongs to each object.

---

## 15. Practice Exercises

1. Create a `Counter` class with a static `count` that tells how many objects have been created. Create 5 and print the count.
2. Write a `MathUtil` utility class with a private constructor and static methods `cube`, `isEven`, `factorial`.
3. Create a `Circle` with `static final double PI` and a `final` field `radius` set in the constructor. Try to change the radius and read the error.
4. Make a `final` class and try to extend it. Make a `final` method and try to override it.
5. Write a class with a static block, an instance block, and a constructor. Predict the output for three objects, then run it.
6. Create `final int[] data = {1,2,3};`. Prove you can change an element but not reassign `data`.

---

## 16. Summary

- **`static`**: one copy shared by the class; use the class name to access it; no `this`; static methods are hidden, not overridden.
- **Static block**: runs once at class loading.
- **`final`**: variable cannot be reassigned, method cannot be overridden, class cannot be extended.
- **`final` does not mean immutable**; it fixes only the reference.
- **`static final`**: constants, named in UPPER_SNAKE_CASE.
- Default to `final`; avoid mutable static state.

**Previous:** [Topic 10](10-interface.md) | **Next:** [Topic 12: Access Modifier](12-access-modifier.md)