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

## 4. Features

## 5. Prerequisites

## 6. How to Run

## 7. API Endpoints

## 8. Sample Input

## 9. Testing

## 10. Design Decisions

## 11. Production Considerations
