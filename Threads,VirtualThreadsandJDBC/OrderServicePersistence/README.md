
# Order Service Persistence Layer

## Business Scenario

An order service stores customer orders in a MySQL database.
It supports CRUD operations, stored procedure execution,
SQL injection prevention, database views, and concurrent order processing.

## Technologies Used

- Java 21
- JDBC
- MySQL
- MySQL Connector/J
- PreparedStatement
- CallableStatement
- ResultSet
- Stored Procedures
- SQL Views
- ExecutorService
- Platform Threads
- Virtual Threads
- Java Records
- Maven

## Project Structure

```text
OrderServicePersistence/
│
├── src/
│   └── main/
│       ├── java/
│       │   └── com/
│       │       └── orderservice/
│       │           ├── Main.java
│       │           ├── config/
│       │           │   └── DBConnection.java
│       │           ├── model/
│       │           │   ├── Order.java
│       │           │   └── OrderSummary.java
│       │           ├── dao/
│       │           │   └── OrderDao.java
│       │           └── service/
│       │               ├── OrderService.java
│       │               ├── SqlInjectionDemo.java
│       │               └── ConcurrentOrderService.java
│       └── resources/
│           └── db.properties
│
├── sql/
│   └── order_service.sql
├── pom.xml
└── README.md
```

## Tasks Implemented

### 1. JDBC CRUD Operations

OrderDao provides:

- create()
- findById()
- updateStatus()
- delete()
- list()

PreparedStatement is used for parameterized SQL queries.
Try-with-resources closes connections, statements, and result sets.

### 2. Stored Procedure

Calls sp_place_order using CallableStatement.

IN parameters:
- Customer ID
- Product ID
- Quantity

OUT parameters:
- Status
- Generated order ID

The stored procedure checks stock, updates inventory,
inserts an order, and commits the transaction.

If stock is insufficient, it rolls back and returns a failure status.

### 3. SQL Injection Prevention

Unsafe approach:

```java
String sql = "SELECT * FROM orders WHERE customer_name = '"
        + input + "'";
```

Safe approach:

```java
String sql =
        "SELECT * FROM orders WHERE customer_name = ?";

PreparedStatement statement =
        connection.prepareStatement(sql);

statement.setString(1, input);
```

PreparedStatement treats the supplied input as data,
not executable SQL.

### 4. Database View

Reads vw_order_summary using ResultSet.

Maps each row into an OrderSummary Java record.

### 5. Concurrent Processing

Platform threads:

```java
Executors.newFixedThreadPool(5);
```

Virtual threads:

```java
Executors.newVirtualThreadPerTaskExecutor();
```

Each task obtains its own database connection.

## Why Each Task Needs Its Own Connection

JDBC Connection objects are not intended to be shared
between concurrently executing tasks.

A connection holds transaction state, auto-commit settings,
and other session information.

Sharing one connection can cause transaction interference
and unpredictable behavior.

Each task therefore obtains and closes its own connection.

For production applications, a connection pool is normally
used to manage connections efficiently.

## SQL Scripts

The order_service.sql script creates:

- customers
- products
- orders
- sp_place_order
- vw_order_summary

## Sample Test Cases

| Test | Expected result |
|---|---|
| Create order | Order inserted |
| Find order | Order details returned |
| Update status | Status changed |
| Delete order | Order removed |
| Sufficient stock | Order placed |
| Insufficient stock | Transaction rolled back |
| SQL injection | Unsafe query returns all rows |
| PreparedStatement | Injection treated as plain input |
| Platform threads | 20 orders submitted |
| Virtual threads | 20 orders submitted |
| Database view | Order summary returned |

## How to Run

### Step 1: Prepare MySQL

Run:

```text
sql/order_service.sql
```

### Step 2: Configure Database

Update:

```text
src/main/resources/db.properties
```

Enter your MySQL username and password.

### Step 3: Check Java and Maven

```bash
java -version
mvn -version
```

Java 21 or later is required.

### Step 4: Compile

```bash
mvn clean compile
```

### Step 5: Run

```bash
mvn exec:java -Dexec.mainClass=com.orderservice.Main
```

## Expected Results

- CRUD operations execute successfully.
- Stored procedure places orders when stock is available.
- Insufficient stock results in rollback.
- PreparedStatement prevents SQL injection.
- Database view returns mapped order summaries.
- 20 platform-thread tasks and 20 virtual-thread tasks execute.

## Conclusion

This project demonstrates JDBC persistence, transaction
management, secure SQL execution, database views, and
concurrent order processing using Java platform and virtual threads.
