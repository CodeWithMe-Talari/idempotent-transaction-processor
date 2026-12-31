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

## 7. API Endpoints

## 8. Sample Input

## 9. Testing

## 10. Design Decisions

## 11. Production Considerations
