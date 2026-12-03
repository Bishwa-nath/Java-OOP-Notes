# Topic 12: Access Modifiers

> **Level:** Intermediate | **Prerequisites:** [Topic 11: static and final](11-static-and-final.md), [Topic 6: Encapsulation](06-encapsulation.md)

## Table of Contents
1. [Overview](#1-overview)
2. [Packages in 60 Seconds](#2-packages-in-60-seconds)
3. [The Four Access Levels](#3-the-four-access-levels)
4. [Access Table](#4-access-table)
5. [Each Modifier in Detail](#5-each-modifier-in-detail)
6. [The `protected` Trap](#6-the-protected-trap)
7. [Modifiers on Classes, Constructors, and Interfaces](#7-modifiers-on-classes-constructors-and-interfaces)
8. [Access Rules and Overriding](#8-access-rules-and-overriding)
9. [Complete Example (Multi-Package)](#9-complete-example-multi-package)
10. [Tips and Tricks](#10-tips-and-tricks)
11. [Common Mistakes](#11-common-mistakes)
12. [Interview Questions and Answers](#12-interview-questions-and-answers)
13. [Practice Exercises](#13-practice-exercises)
14. [Summary](#14-summary)

---

## 1. Overview

**Access modifiers** control **who is allowed to see and use** a class, field, method, or constructor. They are the main tool for **encapsulation** (Topic 6): hide what must be protected, expose only what is needed.

> **Real-life analogy: a house**
> - **`private`**: your bedroom. Only you.
> - **default (package-private)**: the family rooms. Everyone who lives in your house (package).
> - **`protected`**: family rooms, plus your children who live in other houses (subclasses).
> - **`public`**: the front gate and doorbell. Everyone.

---

## 2. Packages in 60 Seconds

A **package** is a folder-like group of related classes. It gives classes a namespace and defines the "same package" boundary that access control uses.

```java
package com.shop.model;     // first line of the file; file lives in com/shop/model/

import com.shop.model.Product;   // use a class from another package
```

Convention: lowercase reverse-domain names (`com.company.project`). The folder structure must match the package name.

---

## 3. The Four Access Levels

| Modifier | Keyword written? | Visible to |
|---|:---:|---|
| `private` | Yes | Only inside the **same class** |
| default (package-private) | **No keyword** | Same class + same **package** |
| `protected` | Yes | Same package + **subclasses** (even in other packages) |
| `public` | Yes | **Everywhere** |

**Memory trick (most closed to most open):** `private` < default < `protected` < `public`.

---

## 4. Access Table

| Accessed from | `private` | default | `protected` | `public` |
|---|:---:|:---:|:---:|:---:|
| Same class | Yes | Yes | Yes | Yes |
| Same package, other class | No | Yes | Yes | Yes |
| Subclass in **different** package | No | No | Yes (see trap below) | Yes |
| Non-subclass in **different** package | No | No | No | Yes |

---

## 5. Each Modifier in Detail

### `private`
Hidden from everything outside the class. Use it for **fields** and internal helper methods.

```java
class Account {
    private double balance;                    // nobody outside can touch it
    private void log(String m) { }             // internal helper
}
```

Also used for `private` constructors (Singleton, utility classes, factory methods).

### default (package-private)
Write **nothing**. Visible to all classes in the same package. Good for helper classes and methods that are internal to a package or module.

```java
class Helper { }               // package-private class
void audit() { }               // package-private method
```

### `protected`
Visible in the same package **and** in subclasses anywhere. Use it for members that child classes need but outsiders should not see.

### `public`
Visible everywhere. Use it only for the real **API** of your class: the methods other code is supposed to call.

---

## 6. The `protected` Trap

In a **different package**, a subclass can use a `protected` member **only through its own type** (itself or another object of the subclass type), **not through a parent-type reference**.

```java
// In package com.shop.app
class Phone extends Product {
    void test(Product other, Phone samePhone) {
        System.out.println(price);             // OK: this object's inherited member
        System.out.println(samePhone.price);   // OK: reference of type Phone
        // System.out.println(other.price);    // ERROR: other is a plain Product
    }
}
```

> **Why?** Otherwise any subclass could reach into the protected parts of *every* `Product` object (including objects of unrelated subclasses like `Laptop`), which would defeat the purpose.

In the **same package**, `protected` also behaves like default, so the restriction does not apply.

---

## 7. Modifiers on Classes, Constructors, and Interfaces

### Top-level classes
Only **`public`** or **default** are allowed. `private` and `protected` are not allowed for top-level classes.

- A file can have **at most one `public` class**, and the file name must match it.
- A default class is visible only inside its package.

### Nested (inner) classes
Can use all four modifiers, because they are members of another class.

### Constructors
All four are allowed, and each controls who can create objects:

| Constructor | Who can call `new` |
|---|---|
| `public` | Everyone |
| `protected` | Same package and subclasses (via `super(...)`) |
| default | Same package only |
| `private` | Only inside the class (Singleton, factory methods, utility classes) |

### Interface members
Methods and constants in an interface are **always `public`** (implicitly).

---

## 8. Access Rules and Overriding

When overriding a method, the child **cannot reduce** visibility; it may keep it or **widen** it.

| Parent method | Allowed in child |
|---|---|
| `public` | `public` only |
| `protected` | `protected` or `public` |
| default | default, `protected`, or `public` |
| `private` | Not inherited, so it is not overriding at all |

```java
class Parent { protected void show() { } }
class Child extends Parent {
    @Override public void show() { }       // OK: widened
    // @Override void show() { }           // ERROR: weaker access
}
```

---

## 9. Complete Example (Multi-Package)

This example needs **three packages worth of files**. Create the folders shown, compile from the project root, and run `Main`.

```
project/
└── com/shop/
    ├── model/
    │   ├── Product.java
    │   └── Inspector.java
    └── app/
        ├── Phone.java
        └── Main.java
```

**Compile and run (from `project/`):**
```bash
javac com/shop/model/*.java com/shop/app/*.java
java com.shop.app.Main
```

```java
// FILE: com/shop/model/Product.java
package com.shop.model;

public class Product {
    private final String name;            // private
    double cost = 80;                     // default (package-private)
    protected double price = 100;         // protected
    public String sku = "SKU-1";          // public

    public Product(String name) {
        this.name = name;
    }

    public String getName() { return name; }

    protected void applyDiscount(double percent) {
        price = price - price * percent / 100;
    }

    void audit() {                        // default
        System.out.println("Audit: cost=" + cost + ", price=" + price);
    }

    private void secret() {               // private
        System.out.println("secret method");
    }

    public void showAll() {               // inside the class, everything is visible
        System.out.println(name + " " + cost + " " + price + " " + sku);
        secret();
    }
}
```

```java
// FILE: com/shop/model/Inspector.java
package com.shop.model;

public class Inspector {                  // same package as Product
    public static void inspect(Product p) {
        p.audit();                        // default: OK (same package)
        System.out.println(p.cost);       // default: OK
        System.out.println(p.price);      // protected: OK (same package)
        p.applyDiscount(10);              // protected: OK (same package)
        // System.out.println(p.name);    // ERROR: name has private access
        // p.secret();                    // ERROR: secret() has private access
    }
}
```

```java
// FILE: com/shop/app/Phone.java
package com.shop.app;

import com.shop.model.Product;

public class Phone extends Product {      // subclass in a DIFFERENT package
    public Phone() {
        super("Phone");
    }

    public void sale() {
        applyDiscount(20);                // protected: OK through inheritance
        System.out.println("Sale price = " + price);   // protected: OK
        System.out.println(getName());    // public getter works
        // System.out.println(cost);      // ERROR: default access, other package
        // System.out.println(name);      // ERROR: private
    }

    public void compare(Product other) {
        // System.out.println(other.price);   // ERROR: protected via a Product reference
    }

    public void compareSame(Phone other) {
        System.out.println(other.price);  // OK: reference of type Phone
    }
}
```

```java
// FILE: com/shop/app/Main.java
package com.shop.app;

import com.shop.model.Inspector;
import com.shop.model.Product;

public class Main {                       // different package, NOT a subclass
    public static void main(String[] args) {
        Product p = new Product("Laptop");
        p.showAll();
        System.out.println(p.sku);        // public: OK
        System.out.println(p.getName());  // public: OK
        // System.out.println(p.price);   // ERROR: protected, and Main is not a subclass
        // System.out.println(p.cost);    // ERROR: default, other package

        Inspector.inspect(p);             // same-package code can use default/protected

        Phone ph = new Phone();
        ph.sale();
        ph.compareSame(new Phone());
    }
}
```

**Output**
```
Laptop 80.0 100.0 SKU-1
secret method
SKU-1
Laptop
Audit: cost=80.0, price=100.0
80.0
100.0
Sale price = 80.0
Phone
100.0
```

---

## 10. Tips and Tricks

- **Start with `private` and open up only when needed.** Fields: `private`. Methods: expose only the real API as `public`.
- **Memory order:** `private` < default < `protected` < `public`.
- **Do not make fields `public`** (except constants like `public static final`). Use getters/setters or behavior methods.
- **Default access is a feature:** use it to keep helper classes private to a package without any extra code.
- **`protected` is for inheritance, not for sharing:** if you only need to share something inside a package, default access is tighter.
- **Prefer `protected` methods over `protected` fields.** Exposed fields let subclasses break the parent's rules.
- **Packages are your friend:** group by feature (`com.shop.model`, `com.shop.service`) so that default access means something.
- **IDE check:** IntelliJ/Eclipse underline access violations immediately and offer "make public" quick-fixes. Think before accepting; it often weakens your design.
- **Java Modules (Java 9+):** a `module-info.java` file adds another layer. Even `public` classes can be hidden from other modules unless the package is `exports`ed. Good to mention in interviews.
- **Testing trick:** tests in the same package (different source folder) can use package-private members without making them `public`.
- **Reflection can bypass `private`** (with `setAccessible(true)`), so `private` is a design tool, not a security vault.

---

## 11. Common Mistakes

| Mistake | Problem | Fix |
|---|---|---|
| Everything `public` | No encapsulation, hard to change later | Start `private` |
| Forgetting that "no keyword" means package-private | Surprise compile errors from other packages | Add `public`/`protected` when needed |
| Using `protected` through a parent-type reference in another package | Compile error | Use `this` or a subclass-type reference |
| `private class Test {}` at top level | Not allowed | Top-level: `public` or default only |
| Weaker access when overriding | Compile error | Keep same or widen |
| Believing `protected` means "subclasses only" | It also allows the whole package | Use `private` if truly internal |
| Two `public` classes in one file | Compile error | One public class per file, name matches the file |
| Package declaration does not match the folder | "class not found" or compile errors | Match folders to packages |
| Making the constructor `private` and expecting `new` to work from outside | Compile error | Use a static factory method |

---

## 12. Interview Questions and Answers

**Q1. What are access modifiers? Name them.**
Keywords that control visibility of classes and their members: `private`, default (no keyword), `protected`, and `public`.

**Q2. What is the default access modifier?**
When you write no modifier, the member is **package-private**: visible only inside its own package.

**Q3. Explain each modifier briefly.**
`private`: same class only. Default: same package. `protected`: same package plus subclasses in any package. `public`: everywhere.

**Q4. What is the difference between default and `protected`?**
Both allow same-package access. `protected` additionally allows access from subclasses in **other** packages.

**Q5. Which modifiers can a top-level class have?**
Only `public` or default (package-private). `private` and `protected` are not permitted for top-level classes.

**Q6. Can a class have a `private` constructor? Why use one?**
Yes. It prevents creation of objects from outside. It is used for Singleton, utility classes (like `Math`), and static factory methods.

**Q7. Can a subclass access a `private` member of its parent?**
Not directly. It must use public/protected methods of the parent. The member still exists inside the child object.

**Q8. Can you reduce visibility when overriding?**
No. The overriding method must have the same or wider access. For example, `protected` can become `public`, but `public` cannot become `protected`.

**Q9. Can `protected` members be accessed from a different package?**
Only from a subclass, and only through `this` or a reference of the subclass type (not a parent-type reference).

**Q10. How do access modifiers support encapsulation?**
By making fields `private` and exposing only controlled `public` methods, the class protects its internal state and can validate or change its implementation freely.

**Q11. How many public classes can a Java file contain?**
At most one, and the file name must match that class name.

**Q12. What is the access level of interface methods and fields?**
Methods are implicitly `public` (abstract, default, and static methods too, except `private` helpers from Java 9). Fields are `public static final`.

**Q13. Can a `private` method be overridden?**
No. It is not visible to the child. A same-named method in the child is a new, unrelated method.

**Q14. Can you declare a local variable `private` or `public`?**
No. Access modifiers apply only to class members and classes, not to local variables.

**Q15. Is `private` truly secure?**
It is enforced by the compiler, but reflection can bypass it. It is a design rule, not a security feature.

**Q16. What is the order of access modifiers from most restrictive to least?**
`private` -> default -> `protected` -> `public`.

**Q17. Output / compile question:**
```java
package a;
public class P { protected int x = 5; }

package b;
import a.P;
public class Q extends P {
    void f(P p) { System.out.println(p.x); }
}
```
**Answer:** Compile error. `p` is a `P` reference in a different package, so `p.x` is not accessible. `this.x` or `((Q) p).x` would be fine.

**Q18. Can a nested class be `private`?**
Yes. Member (nested) classes can be `private`, `protected`, default, or `public`.

---

## 13. Practice Exercises

1. Create a class `BankAccount` with a `private` balance, a `protected` method `audit()`, a default method `bankInternal()`, and a `public` method `deposit()`. From another class in the same package, call each and note which compile.
2. Put a subclass `SavingsAccount` in a different package. Try each member and record which ones compile.
3. Demonstrate the `protected` trap: in the child, write a method that takes a parent-type parameter and tries `other.price`, then fix it with a subclass-type parameter.
4. Make a utility class `StringUtil` with a `private` constructor and static methods. Try `new StringUtil()` from `main` and read the error.
5. Override a `public` method with `protected` access and read the error message.
6. Build the project from section 9 on your own computer and uncomment each error line to see the exact compiler message.

---

## 14. Summary

- Four levels: `private` < default < `protected` < `public`.
- **Default has no keyword** and means "same package only".
- **`protected`** = same package + subclasses; in other packages, only via the subclass's own type.
- Top-level classes: `public` or default only.
- Overriding can keep or widen access, never reduce it.
- Start `private`; expose only the API you intend others to use.

**Previous:** [Topic 11](11-static-and-final.md) | **Next:** [Topic 13: The Object Class](13-object-class.md)