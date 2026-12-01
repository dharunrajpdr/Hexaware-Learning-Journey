
# Payment File Ingestion System

## Business Scenario

A payment operations team receives a daily settlement CSV file
containing payment transactions.

Some rows may contain invalid amounts, duplicate payment IDs,
or validation errors.

The application processes valid records, reports rejected rows,
and continues processing without terminating the entire job.

## Technologies Used

- Java 8
- Exception Handling
- Custom Checked Exceptions
- Exception Chaining
- Try-with-resources
- AutoCloseable
- BufferedReader
- Stream API
- Collectors.groupingBy()
- Collectors.counting()
- Collectors.summingDouble()

## Project Structure

```text
PaymentFileIngestion/
│
├── src/
│   └── com/
│       └── payment/
│           ├── Main.java
│           ├── model/
│           │   └── Payment.java
│           ├── exception/
│           │   ├── PaymentException.java
│           │   ├── ValidationException.java
│           │   ├── InvalidAmountException.java
│           │   └── ReconciliationException.java
│           ├── service/
│           │   └── PaymentFileProcessor.java
│           └── utility/
│               ├── InputFileGenerator.java
│               └── AuditWriter.java
│
├── input/
│   └── payments.csv
│
├── output/
│   ├── processed-payments.csv
│   ├── rejected-payments.csv
│   ├── error-summary.txt
│   └── audit.log
│
├── out/
├── run.bat
└── README.md
```

## Tasks Implemented

### 1. CSV Reading and Exception Handling

- Reads 200 payment records using BufferedReader.
- Uses Double.parseDouble() to parse payment amounts.
- Handles NumberFormatException.
- Throws custom checked InvalidAmountException.
- Preserves the original exception using exception chaining.
- Rejects invalid rows without stopping the entire job.

### 2. Try-with-resources

Uses BufferedReader and AuditWriter in a try-with-resources
statement.

Resources are closed in reverse declaration order:

1. AuditWriter closes first.
2. BufferedReader closes second.

### 3. Exception Hierarchy

PaymentException
- ValidationException
  - InvalidAmountException
- ReconciliationException

Catch blocks follow the correct order:
- InvalidAmountException
- ValidationException
- ReconciliationException
- PaymentException

Subclasses must be caught before their parent classes.

### 4. Exception Anti-patterns

Avoid swallowed exceptions:

```java
try {
    // processing
} catch (Exception e) {
}
```

This hides errors and makes debugging difficult.

Avoid catching Exception broadly:

```java
try {
    // processing
} catch (Exception e) {
    System.out.println("Error");
}
```

Instead, catch specific exceptions and handle them appropriately.

### 5. Stream API Reports

Error count:

```java
errors.stream()
    .collect(Collectors.groupingBy(
        ErrorRecord::getErrorType,
        TreeMap::new,
        Collectors.counting()
    ));
```

Amount per payment mode:

```java
validPayments.stream()
    .collect(Collectors.groupingBy(
        Payment::getPaymentMode,
        TreeMap::new,
        Collectors.summingDouble(Payment::getAmount)
    ));
```

## Test Data

The input generator creates 200 records.

| Condition | Count |
|---|---:|
| Total records | 200 |
| Non-numeric amounts | 10 |
| Negative amounts | 10 |
| Duplicate payment IDs | 3 |
| Valid payments | 177 |
| Rejected payments | 23 |

## Expected Error Summary

| Error Type | Count |
|---|---:|
| InvalidAmountException | 20 |
| ReconciliationException | 3 |

Original cause:

| Cause Type | Count |
|---|---:|
| NumberFormatException | 10 |

## Expected Payment Mode Totals

| Payment Mode | Amount |
|---|---:|
| UPI | Rs. 80,400 |
| CARD | Rs. 94,300 |
| NETBANKING | Rs. 1,00,500 |
| CASH | Rs. 80,000 |

## Output Files

- processed-payments.csv: All valid payment records.
- rejected-payments.csv: Invalid and duplicate payment records.
- error-summary.txt: Error counts and original cause counts.
- audit.log: Processing activity and rejection details.

## How to Run

### Using run.bat

Double-click run.bat.

### Using VS Code Terminal

Compile:

```bash
javac -d out src/com/payment/model/*.java src/com/payment/exception/*.java src/com/payment/utility/*.java src/com/payment/service/*.java src/com/payment/Main.java
```

Run:

```bash
java -cp out com.payment.Main
```

## Conclusion

The Payment File Ingestion System demonstrates how Java exception
handling and Stream API can be used to process settlement files
reliably, isolate invalid records, and generate useful reports.
