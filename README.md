# Idempotent Transaction Processing Service

## 1. Project Overview

This project implements a Spring Boot-based transaction processing service designed to handle asynchronous financial transactions reliably.

The service addresses common challenges in distributed transaction processing, including:

- Duplicate transaction submissions.
- Out-of-order transaction arrival.
- Transient processing failures and retries.
- Maintaining account balance and ledger consistency.
- Tracking transaction processing status.
- Reporting transaction processing metrics.

The application supports transaction ingestion through REST APIs and JSON file input. It uses sequence-based ordering to ensure transactions are processed in the expected order for each account.

Each successful transaction updates the account balance and creates a corresponding ledger entry within a database transaction, ensuring atomicity.

**Primary objective:** Ensure that each business transaction produces its intended financial effect only once, even when duplicate requests or processing failures occur.

## 2. Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot 4.x | Application framework |
| Spring Web | REST API development |
| Spring Data JPA | Database persistence |
| Hibernate | ORM implementation |
| H2 Database | Relational database |
| Maven | Dependency and build management |
| Jackson 3 | JSON deserialization |
| Jakarta Bean Validation | Input validation |
| JUnit 5 | Unit and integration testing |
| Mockito | Mocking dependencies in tests |


## 3. Architecture

The application follows a layered architecture with clear separation between input ingestion, transaction processing, business execution, and persistence.

### High-Level Processing Flow

              REST API
                 |
                 v
         Transaction Controller
                 |
                 v
         Transaction Service
                 |
                 v
          Transaction Database
                 |
                 v
         Transaction Processor
                 |
                 v
       Transaction Execution Service
                 |
          +------+------+
          |             |
          v             v
    Account Update   Ledger Entry
          |             |
          +------+------+
                 |
                 v
          Database Committ
          

### Input Sources

The application supports two transaction input mechanisms:

1. **REST API:** Accepts transaction requests through HTTP endpoints.
2. **JSON File Adapter:** Reads transaction requests from a JSON file.

Both input mechanisms use the `TransactionInputSource` abstraction where applicable, allowing input sources to be extended without changing the core transaction execution logic.

### Transaction Processing Flow

1. Validate incoming transaction data.
2. Persist valid transactions with `RECEIVED` status.
3. Identify transactions eligible for processing.
4. Sort eligible transactions by sequence number.
5. Verify the expected sequence for the account.
6. Apply the transaction to the account balance.
7. Create a corresponding ledger entry.
8. Increment the account's expected sequence number.
9. Mark the transaction as `PROCESSED`.

Account updates, ledger creation, and transaction status updates are performed within a database transaction to maintain consistency.

### Failure Handling

Transient processing failures are tracked using retry counts. Transactions are moved to `RETRY_PENDING` until the configured maximum number of attempts is reached. Transactions exceeding the retry limit are marked `FAILED`.

## 4. Features

### 4.1 Transaction Ingestion
- Accept transactions through REST APIs.
- Import multiple transactions from a JSON file.
- Validate mandatory fields, transaction types, amounts, currencies, and sequence numbers.
- Reject invalid records without stopping the entire file import.

### 4.2 Idempotency and Duplicate Detection
- Detect duplicate business transaction IDs.
- Prevent duplicate transaction submissions from being persisted.
- Enforce database-level uniqueness as an additional safeguard.
- Enforce unique ledger entries per business transaction.

### 4.3 Sequence-Based Ordering
- Maintain an expected sequence number for each account.
- Process transactions in sequence order.
- Keep future-sequence transactions in `PENDING` status until missing transactions arrive.
- Reject stale sequence numbers.

### 4.4 Retry and Failure Handling
- Track transient processing failures.
- Maintain retry counts.
- Retry eligible transactions.
- Mark transactions as `FAILED` after the maximum of three attempts.

### 4.5 Transaction Consistency
- Use database transactions for atomic account balance updates and ledger creation.
- Roll back changes when ledger persistence fails.
- Use optimistic locking on account records.

### 4.6 Processing Summary
- Track transaction counts by processing status.
- Expose a summary API for monitoring processing results.

### 4.7 Automated Testing
- Unit tests for transaction ingestion, processing, ordering, and retry handling.
- Integration tests for transaction rollback and duplicate ledger prevention.


## 5. Prerequisites

Ensure the following tools are installed:
- Java Development Kit (JDK) 21
- Apache Maven
- Git

The application uses an H2 file-based database, so no separate database installation is required.

Verify installations:
java -version
mvn -version
git --version


## 6. How to Run

### 6.1 Clone the Repository


git clone https://github.com/CodeWithMe-Talari/idempotent-transaction-processor.git

cd idempotent-transaction-processor


### 6.2 Build the Application

mvn clean install

### 6.3 Run Automated Tests

mvn test

### 6.4 Start the Application
mvn spring-boot:run


The application starts on:-
http://localhost:8080

### 6.5 H2 Database Console

The H2 console is available at:

http://localhost:8080/h2-console

Connection details:

| Property | Value |
|---|---|
| JDBC URL | jdbc:h2:file:./data/transactiondb |
| Username | sa |
| Password | Leave blank |
| Driver | org.h2.Driver |

The application uses a file-based H2 database to retain data across application restarts.



## 7. API Endpoints




| Method | Endpoint | Description |
|---|---|---|
| POST | /api/transactions | Submit a transaction |
| POST | /api/transactions/import | Import transactions from JSON file |
| GET | /api/transactions | Retrieve all transactions |
| POST | /api/transactions/process | Trigger transaction processing |
| GET | /api/processing/summary | Retrieve processing summary |


### Database Initialization

Before submitting transactions for processing, ensure the
corresponding account exists in the database.

A sample account initialization script is available at:

scripts/initial_accounts.sql

Execute this script using the H2 database console before
running the transaction processing workflow.

The script creates ACC01 with an initial balance of INR 1000
and an expected sequence number of 1, if the account does not
already exist.

### Example: Submit a Transaction


**Request**

http
POST /api/transactions
Content-Type: application/json


json
{
  "transactionId": "TXN-1001",
  "accountId": "ACC01",
  "transactionType": "CREDIT",
  "amount": 500.00,
  "currency": "INR",
  "sequenceNumber": 1,
  "requestId": "REQ-1001"
}


**Expected response:** HTTP 202 Accepted.

### Example: Import Transactions

http
POST /api/transactions/import


The application reads transaction records from:

input/transactions.json

The response includes imported count, rejected count, and validation or processing errors.

### Example: Trigger Processing

http
POST /api/transactions/process

Triggers the transaction processor to process eligible transactions.

### Example: Processing Summary

http
GET /api/processing/summary

Returns transaction counts grouped by processing status.


## 8. Sample Input

The application supports JSON-based transaction imports.

Sample file location:

`input/transactions.json`

Example:

```json
[
  {
    "transactionId": "FILE-TXN-001",
    "accountId": "ACC01",
    "transactionType": "CREDIT",
    "amount": 150.00,
    "currency": "INR",
    "sequenceNumber": 1,
    "requestId": "FILE-REQ-001"
  },
  {
    "transactionId": "FILE-TXN-002",
    "accountId": "ACC01",
    "transactionType": "DEBIT",
    "amount": 50.00,
    "currency": "INR",
    "sequenceNumber": 2,
    "requestId": "FILE-REQ-002"
  }
]
```

The sample account must be initialized before processing these transactions.

Expected result after successful processing:

- Initial balance: INR 1000.00
- Credit: INR 150.00
- Debit: INR 50.00
- Final balance: INR 1100.00
- Next expected sequence: 3

The actual result depends on the existing account state and transaction history.

## 9. Testing

The project includes unit and integration tests covering the major transaction processing scenarios.

Run all tests:

```bash
mvn test
```

### Test Coverage

- Successful transaction submission.
- Duplicate transaction detection.
- Input validation.
- Successful credit processing.
- Debit rejection due to insufficient balance.
- Future sequence handling.
- Missing account handling.
- Transient failure and retry handling.
- Maximum retry attempts.
- JSON file parsing.
- Invalid JSON and missing input file handling.
- Database rollback when ledger insertion fails.
- Prevention of duplicate ledger entries.

**Latest test execution:** 15 tests passed, 0 failures.

## 10. Design Decisions

### 10.1 Database-Level Duplicate Protection

Java-level duplicate detection provides an early check, while database unique constraints provide an additional safeguard against duplicate transaction IDs.

### 10.2 Sequence-Based Ordering

Each account maintains a `nextExpectedSequence` value.

- Matching sequence: process the transaction.
- Future sequence: mark it as `PENDING`.
- Earlier sequence: reject it as stale.

This ensures transactions are applied in the expected order for each account.

### 10.3 Atomic Transaction Processing

Account balance updates, ledger insertion, and transaction status updates are performed within a single database transaction.

If any operation fails, the database transaction is rolled back.

### 10.4 Retry Strategy

Transient processing failures are tracked using a retry counter.

The application allows a maximum of three processing attempts before marking a transaction as `FAILED`.

### 10.5 Input Source Abstraction

The `TransactionInputSource` interface separates input acquisition from transaction processing.

This allows additional input adapters to be introduced without coupling the core business logic to a specific input mechanism.

### 10.6 Optimistic Locking

The account entity uses JPA optimistic locking through the `@Version` annotation to help detect concurrent updates.


## 11. Production Considerations

The current implementation demonstrates the core transaction processing concepts using a local H2 database and manually triggered processing.

For production deployment, the following enhancements should be considered:

- **Messaging infrastructure:** Integrate Kafka or RabbitMQ for durable asynchronous transaction ingestion.
- **Concurrency control:** Implement robust concurrent processing with optimistic locking conflict handling or appropriate database locking.
- **Retry scheduling:** Introduce exponential backoff and configurable retry intervals.
- **Dead Letter Queue:** Route transactions exceeding retry limits to a dedicated failure queue.
- **Persistent recovery:** Recover pending and retryable transactions after application restarts.
- **Observability:** Integrate structured logging, metrics, distributed tracing, and monitoring dashboards.
- **Security:** Add authentication, authorization, secure configuration, and sensitive-data protection.
- **Database scalability:** Use a production-grade relational database such as PostgreSQL or MySQL.
- **Idempotency improvements:** Separate incoming request deduplication from canonical business transaction records and handle concurrent duplicate submissions safely.

These enhancements would improve reliability, scalability, and operational readiness in a distributed production environment.
