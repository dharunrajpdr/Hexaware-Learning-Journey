
# Fee and Discount Engine

## Business Scenario

A school management system calculates student fees by applying
early-bird, sibling, and scholarship discounts.

The application demonstrates Java 8 features such as lambda
expressions, functional interfaces, method references, Optional,
Function chaining, and the Date-Time API.

## Technologies

- Java 8
- Functional Interfaces
- Lambda Expressions
- Method References
- Optional
- Function
- Stream API
- LocalDate
- Collections Framework

## Project Structure

```text
FeeDiscountEngine/
│
├── src/
│   └── com/
│       └── school/
│           ├── Main.java
│           ├── model/
│           │   ├── Student.java
│           │   └── FeeDetails.java
│           ├── functional/
│           │   └── DiscountRule.java
│           ├── service/
│           │   ├── FeeService.java
│           │   ├── ProceduralFeeService.java
│           │   └── RefactoredFeeService.java
│           └── utility/
│               ├── MethodReferenceDemo.java
│               └── OptionalUsageDemo.java
│
├── out/
├── run.bat
└── README.md
```

## Tasks Implemented

### 1. Custom Functional Interface

Created DiscountRule using @FunctionalInterface.

It contains:
- One abstract method: applyDiscount()
- One default method: displayRule()

Three discount rules:
- Early bird: 10%
- Sibling: 5%
- Scholarship: 15%

### 2. Function Chaining

Demonstrated:
- Function.andThen()
- Function.compose()

andThen() executes the first function and then the second.

compose() executes the supplied function first and then
the function on which compose() is called.

### 3. Procedural Refactoring

Compared the traditional procedural implementation with
the refactored implementation.

The refactored version uses:
- Lambda expressions
- Predicate
- Stream API
- Method references
- Optional

Both implementations retain the same discount calculation
for sibling and scholarship eligibility.

### 4. Four Types of Method References

| Type | Syntax | Example |
|---|---|---|
| Static | ClassName::method | Integer::parseInt |
| Bound instance | object::method | System.out::println |
| Unbound instance | ClassName::method | String::toUpperCase |
| Constructor | ClassName::new | StringBuilder::new |

### 5. Optional

Demonstrates common Optional mistakes:

1. Using Optional as a class field.
2. Passing Optional as a method parameter.
3. Calling get() after isPresent().

Preferred alternatives:
- Use Optional as a return type for values that may be absent.
- Use ifPresent() for conditional actions.
- Use map() for transformations.
- Use orElse() for default values.

### Date-Time API

Uses LocalDate to represent admission dates and check
the early-bird deadline.

## Discount Calculation

Original fee = Rs. 50,000

| Discount | Rate |
|---|---:|
| Early bird | 10% |
| Sibling | 5% |
| Scholarship | 15% |

Discounts are applied sequentially to the remaining fee.

### Expected Final Fees

| Student | Discounts | Final Fee |
|---|---|---:|
| Arun | 10% + 5% + 15% | Rs. 36,337.50 |
| Bala | 10% + 15% | Rs. 38,250.00 |
| Charan | 10% + 5% | Rs. 42,750.00 |

## Procedural vs Refactored Comparison

| Procedural | Refactored |
|---|---|
| Traditional conditional logic | Lambda expressions |
| Manual student lookup | Stream API |
| Traditional method calls | Method references |
| Manual null handling | Optional |
| More repetitive code | More concise code |

## How to Run

### Using run.bat

Double-click run.bat.

### Using VS Code Terminal

Compile:

```bash
javac -d out src/com/school/model/*.java src/com/school/functional/*.java src/com/school/service/*.java src/com/school/utility/*.java src/com/school/Main.java
```

Run:

```bash
java -cp out com.school.Main
```

## Conclusion

The Fee and Discount Engine demonstrates how Java 8
features simplify business logic, improve code readability,
and make fee calculation easier to maintain.
