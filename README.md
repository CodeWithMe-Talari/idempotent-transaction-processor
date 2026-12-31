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

```text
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
          Database Commit
```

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

## 5. Prerequisites

## 6. How to Run

## 7. API Endpoints

## 8. Sample Input

## 9. Testing

## 10. Design Decisions

## 11. Production Considerations
