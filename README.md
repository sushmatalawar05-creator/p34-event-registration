# Problem 34 : Event Registration

**OOP concepts tested:** Packages · Interface · Abstract class · Inheritance · Method overriding · Method overloading · Runtime polymorphism · Checked custom exception · Unchecked exception · Static counter · Encapsulation · Javadoc

---

## Problem Description

**TECHNOVA SUMMIT**, a three-day technology conference, wants to automate its registration fees. For each
registration the system records the number of **days** attended and the number of paid **workshops** chosen.

There are two types of participants: **Student** and **Professional**. Each type has its own pass fee and workshop fee
(Table 1). A professional registration can cover several delegates from the same company.

### Table 1 – Fees by participant type

| Participant Type | Pass Fee | Workshop Fee (₹ each) |
|---|---|---|
| Student | ₹ 400.00 per day | 250.00 |
| Professional | (₹ 1500.00 for the first day + ₹ 1000.00 for each further day) × companyDelegates | 600.00 |

> Example: 3 days for 4 delegates = (1500.00 + 2 × 1000.00) × 4 = ₹ 14000.00

### Table 2 – Common components

| Component | Value |
|---|---|
| GST | 18% |
| KIT_FEE | ₹ 200.00 |
| EVENT_DAYS | 3 days |
| MAX_WORKSHOPS | 4 workshops |
| EARLY_DISCOUNT | 15% |

---

## Packages

Organise your code into these four packages. Each folder under `src/main/java` must match its package name.

```
src/main/java/
└── com/technova/
    ├── contract/     EventCharges.java   (interface)
    ├── model/        Participant.java   (abstract class)
    │                 StudentParticipant.java
    │                 ProfessionalParticipant.java
    ├── exception/    InvalidParticipantException.java
    └── app/          Tester.java   (main method)
```

| Package | Purpose |
|---|---|
| `com.technova.contract` | Interfaces |
| `com.technova.model` | The participant class hierarchy |
| `com.technova.exception` | Custom exceptions |
| `com.technova.app` | The `Tester` program |

- The first line of every file is its `package` statement, e.g. `package com.technova.model;`
- Use `import` to use a class from another package, e.g. `import com.technova.contract.EventCharges;`
- Each package folder also contains a `package-info.java` file (see **Documentation**).

---

## Class Diagram

```
                 <<interface>>
   com.technova.contract.EventCharges
 --------------------------------------------------
 GST            : double = 0.18
 KIT_FEE        : double = 200.0
 EVENT_DAYS     : int    = 3
 MAX_WORKSHOPS  : int    = 4
 EARLY_DISCOUNT : double = 0.15
 --------------------------------------------------
 calculateFee() : double  throws InvalidParticipantException
                       ▲
                       ┆ implements
                       ┆
       <<abstract>> com.technova.model.Participant
 --------------------------------------------------
 - registrationId  : int
 - participantName : String
 - days            : int
 - workshops       : int
 - counter         : int   → static
 --------------------------------------------------
 + Participant(String, int, int)
 + getRegistrationId()           : int
 + getParticipantName()          : String
 + getDays()                     : int
 + getWorkshops()                : int
 + validateRegistration()        : void    throws InvalidParticipantException
 + calculateFee()                : double  throws InvalidParticipantException
 + calculateFee(boolean)         : double  throws InvalidParticipantException
 + displayRegistration()         : void    throws InvalidParticipantException
 + calculatePassFee(int)         : double   → abstract
 + getWorkshopFee()              : double   → abstract
 + getParticipantType()          : String   → abstract
                       ▲
                       │ extends   (all sub-classes are in com.technova.model)

 StudentParticipant
 --------------------------------------------------
 + StudentParticipant(String, int, int)
 + calculatePassFee(int) : double
 + getWorkshopFee() : double
 + getParticipantType() : String

 ProfessionalParticipant
 --------------------------------------------------
 - companyDelegates : int
 --------------------------------------------------
 + ProfessionalParticipant(String, int, int, int)
 + getCompanyDelegates() : int
 + calculatePassFee(int) : double
 + getWorkshopFee() : double
 + getParticipantType() : String


   com.technova.exception.InvalidParticipantException  extends  Exception
 --------------------------------------------------
 + InvalidParticipantException(String message)


   com.technova.app.Tester
 --------------------------------------------------
 + main(String[]) : void   → static
```

Constructor parameter order:
- `StudentParticipant(participantName, days, workshops)`
- `ProfessionalParticipant(participantName, days, workshops, companyDelegates)`

> Use the package, class, field and method names **exactly** as shown above. The automatic grader checks them.

---

## Implementation

**1. `EventCharges` interface** – declare the constants of the common-components table and the method `calculateFee()`.

**2. `InvalidParticipantException` class** – a **checked** exception (extends `Exception`) with a constructor that accepts the error message and passes it to the parent class.

**3. `Participant` abstract class** (implements `EventCharges`)

- a) **Auto-generate `registrationId` starting from 34001.** Use the static variable `counter`. The counter is shared by all sub-classes, so the first object created (of any type) gets 34001, the next gets 34002, and so on.
- b) `validateRegistration()` checks the values **in this order** and throws `InvalidParticipantException` with the **exact** message shown:

  | Condition | Exception message |
  |---|---|
  | `days` is less than 1 or more than `EVENT_DAYS` | `Days must be between 1 and 3` |
  | `workshops` is negative | `Workshops cannot be negative` |
  | `workshops` > `MAX_WORKSHOPS` | `Workshops cannot exceed 4` |

  If none of these conditions is true, the method returns normally.

- c) `calculateFee()`
  - Invoke `validateRegistration()`
  - `subTotal = calculatePassFee(days) + workshops × getWorkshopFee() + KIT_FEE`
  - `totalFee = subTotal + (subTotal × GST)`
  - Return `totalFee`

- d) `calculateFee(boolean earlyRegistration)` – **overloaded** method
  - If `earlyRegistration` is `true`, return `calculateFee()` reduced by `EARLY_DISCOUNT` (15%).
  - If `false`, return the same value as `calculateFee()`.

- e) `displayRegistration()`
  - Calculate the amount first. If the values are invalid, the `InvalidParticipantException` must propagate to the caller and **nothing** should be printed.
  - Otherwise print the details in exactly this format (amount with 2 decimal places):

  ```
  Registration Id: 34001
  Participant Name: Harsha Vardhan
  Participant Type: Student
  Days: 2
  Workshops: 1
  Total Fee: 1475.00
  ```

**4. Sub-classes** – each must **override** the abstract methods.

| Class | `calculatePassFee(count)` | `getWorkshopFee()` | `getParticipantType()` |
|---|---|---|---|
| `StudentParticipant` | count × 400.00 | 250.0 | `"Student"` |
| `ProfessionalParticipant` | (1500.00 + (count − 1) × 1000.00) × companyDelegates | 600.0 | `"Professional"` |

- `ProfessionalParticipant` constructor: `companyDelegates` (number of delegates covered) must be between **1 and 10** (both inclusive). Otherwise throw an **`IllegalArgumentException`** (unchecked) with the message `Company delegates must be between 1 and 10`.
- Each constructor must call the parent constructor using `super(...)`.
- Do **not** write `calculateFee()` in the sub-classes. They inherit it from `Participant`, which calls the overridden methods at runtime.

**5. `Tester` class** (in `com.technova.app`, with the `main` method)

- a) Create an array of type **`Participant`** holding these objects, in this order:

  | # | Type | Participant Name | Days | Workshops | Delegates |
  |---|---|---|---|---|---|
  | 1 | Student | Harsha Vardhan | 2 | 1 | – |
  | 2 | Professional | Nalini Rao | 3 | 2 | 4 |
  | 3 | Student | Kevin Dsouza | 4 | 0 | – |
  | 4 | Student | Fathima Begum | 1 | 3 | – |

- b) Loop over the array. For each object, call `displayRegistration()` inside a `try` block.
  - `catch` the `InvalidParticipantException` and print `Error: ` followed by the exception message.
  - In the `finally` block print a line of ten hyphens: `----------`
- c) After the loop, print the result of `calculateFee(true)` for the **first** object, in this format:
  `Early Registration Fee (Registration 34001): 1253.75`

### Expected console output

```
Registration Id: 34001
Participant Name: Harsha Vardhan
Participant Type: Student
Days: 2
Workshops: 1
Total Fee: 1475.00
----------
Registration Id: 34002
Participant Name: Nalini Rao
Participant Type: Professional
Days: 3
Workshops: 2
Total Fee: 18172.00
----------
Error: Days must be between 1 and 3
----------
Registration Id: 34004
Participant Name: Fathima Begum
Participant Type: Student
Days: 1
Workshops: 3
Total Fee: 1593.00
----------
Early Registration Fee (Registration 34001): 1253.75
```

---

## Documentation (your project report)

Your Javadoc comments **are** your project report. The command `make-report` turns them into a website (`report/html/index.html`) and a PDF (`report/Project-Report.pdf`). Write them as you code, not at the end.

**1. Report front page: `overview.html`.** Fill in all eight sections in your own words, at least 25 words each. Keep the `<h2>` headings exactly as given.

**2. Every package:** a `package-info.java` with a comment explaining what the package contains:

```java
/**
 * The participant class hierarchy. Participant is the abstract base class and the
 * sub-classes supply the charges that differ for each type.
 */
package com.technova.model;
```

**3. Every class and interface:** a description, `@author` (the member who wrote it) and `@version`.

**4. Every public constructor, method and constant:** a description, plus
- `@param` for every parameter
- `@return` for every non-void method
- `@throws` for every exception the method declares, saying **when** it is thrown

**5. `@concept` tags.** Mark where you applied each OOP concept. The text before the colon must be one of the names below, written exactly as shown. **Each of these seven must appear at least once:**

`Interface` · `Abstract class` · `Inheritance` · `Method overriding` · `Method overloading` · `Runtime polymorphism` · `Custom checked exception`

You may add others (for example `Encapsulation` or `Unchecked exception`).

> **Tip:** Javadoc comments are HTML. Inside a comment write `&amp;` for &, `&lt;` for < and `&gt;` for >, otherwise the report will not build.

**6. Optional `@contributor` tag.** Use `@contributor Name (USN)` on any method to show who wrote it. It appears under **Written by** in the report.

Example:

```java
/**
 * count × 400.00.
 *
 * @param count number of days
 * @return the pass fee in rupees
 * @concept Method overriding: replaces the abstract method with the student rule.
 * @contributor Ravi Patil (2AB24AI041)
 */
@Override
public double calculatePassFee(int count) { ... }
```

---

## Commands

You need **Java 17 or newer** and **Maven**. Run these from the project folder.

| Task | Windows | Linux / macOS |
|---|---|---|
| Run all checks and see your score | `run-tests.bat` | `./run-tests.sh` |
| Run the program | `run-tests.bat run` | `./run-tests.sh run` |
| Build your report (HTML + PDF) | `make-report.bat` | `./make-report.sh` |

The PDF is created with Google Chrome or Microsoft Edge, so one of them must be installed.

---

## How you will be graded

Every time you push, the autograder grades your latest commit within a few minutes. You will see:
- a **✓ or ✗ next to your commit** on GitHub, showing your score (e.g. `Autograder: 96/120`)
- the **Autograder Report** issue in your repository, listing every check that failed and why

Marks within each check are proportional: passing 8 of 10 cases in a 22-mark check gives 17.6 marks.

| Check | What it tests | Marks |
|---|---|---|
| Structure | Packages, interface, abstract class, inheritance, field access, overriding, exception type | 22 |
| Constants | Values in `EventCharges` | 6 |
| Constructors & Getters | Constructors set fields; getters return them | 10 |
| ID Generation | IDs start at 34001 and are shared across all sub-classes | 6 |
| Validation & Exceptions | Every validation rule and boundary, exact messages, checked vs unchecked | 22 |
| Calculation | Every charge rule and boundary, the total, the overloaded method | 22 |
| Polymorphism | Correct overridden method runs through a `Participant` reference | 10 |
| Output | `displayRegistration()` format and the complete `Tester` output | 10 |
| Documentation | Javadoc builds; every class, member, parameter, return and exception documented; `package-info.java`; `@concept` tags; report sections | 12 |
| **Total** | | **120** |

> The autograder always uses the **official** tests. Changing the files in `src/test` on your side will not change your marks.
