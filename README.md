# Transaction Management System

A RESTful backend application built with Java 21 and Spring Boot for
managing financial transactions. It supports transaction creation,
retrieval by ID, user transaction history, transaction-type filtering,
pagination, and transaction summaries.

## 1. Technology Stack

-   Java 21
-   Spring Boot 4.2.0
-   Maven
-   Spring Data JPA
-   Hibernate
-   MySQL
-   Flyway database migrations
-   Jakarta Bean Validation
-   JUnit 5
-   Mockito
-   Spring Boot Test
-   MockMvc

## 2. Features

-   Create financial transactions with database-generated IDs.
-   Retrieve a transaction by its ID.
-   Retrieve transactions belonging to a specific user.
-   Filter transaction history by `CREDIT` or `DEBIT`.
-   Paginate and sort transaction history.
-   Generate transaction summaries for a user.
-   Validate incoming transaction requests.
-   Handle errors through centralized exception handling.
-   Manage the database schema with Flyway migrations.
-   Verify application behavior with unit and integration tests.

## 3. Project Architecture

The application follows a layered architecture:

  -----------------------------------------------------------------------
  Layer                               Responsibility
  ----------------------------------- -----------------------------------
  Controller                          Handles HTTP requests and builds
                                      HTTP responses.

  Service                             Implements application and business
                                      logic.

  Repository                          Performs database operations using
                                      Spring Data JPA.

  Entity                              Represents the database persistence
                                      model.

  DTO                                 Defines API request and response
                                      structures.

  Mapper                              Converts between entities and DTOs.

  Exception                           Contains custom exceptions and
                                      centralized exception handling.

  Enums                               Defines transaction types and
                                      statuses.
  -----------------------------------------------------------------------

The base package is `com.divyanshu.transactionmanagementsystem`.

## 4. Database Configuration

The application uses MySQL. Make sure the MySQL server is installed and
running.

### 4.1 Create the application database

Create the database before starting the application:

``` sql
CREATE DATABASE transaction_management;
```

Flyway manages the schema and creates the required tables by applying
migration scripts during application startup. The database itself must
exist before Flyway can run.

The application database connection is configured in:

`src/main/resources/application.properties`

Example configuration:

``` properties
spring.datasource.url=jdbc:mysql://localhost:3306/transaction_management
spring.datasource.username=YOUR_MYSQL_USERNAME
spring.datasource.password=YOUR_MYSQL_PASSWORD

spring.jpa.hibernate.ddl-auto=validate

spring.flyway.enabled=true
spring.flyway.locations=classpath:db/migration
```

Replace the example credentials with the credentials for your local
MySQL installation. The repository's local configuration may differ.

Flyway migration scripts are stored in:

`src/main/resources/db/migration`

Hibernate uses `ddl-auto=validate` to check that the entity mappings
match the database schema. It does not automatically create or update
the schema.

### 4.2 Test database configuration

The integration tests use a separate database so that test data is
isolated from application data.

Create the test database:

``` sql
CREATE DATABASE transaction_management_test;
```

The test database connection is configured in:

`src/test/resources/application-test.properties`

The integration tests activate the `test` Spring profile and apply the
same Flyway migrations to the test database.

**Important:** The configured MySQL user must have permission to access
both databases and perform the operations required by the tests. The
test database must exist before running the full test suite.

## 5. Running the Application

### Prerequisites

-   Java 21
-   MySQL
-   A MySQL user with access to the application database
-   Maven, or use the Maven Wrapper included in this repository

After creating the application database and configuring
`application.properties`, build the application:

``` bash
./mvnw clean package
```

This runs the Maven build lifecycle, including the tests, and packages
the application. Since the tests use the separate test database, ensure
that database is also created and configured before running this
command.

Start the application:

``` bash
./mvnw spring-boot:run
```

The application runs at:

`http://localhost:8080`

## 6. REST API Endpoints

All endpoints use the `/api/v1` base path.

### 6.1 Create a transaction

**POST** `/api/v1/transactions`

Example request:

``` json
{
  "userId": "USER1001",
  "amount": 2500.50,
  "type": "CREDIT",
  "status": "SUCCESS",
  "transactionDate": "2026-12-06T10:30:00"
}
```

Successful response: **201 Created**

The response contains the generated transaction ID, user ID, amount,
type, status, transaction date, and creation timestamp.

### 6.2 Get a transaction by ID

**GET** `/api/v1/transactions/{id}`

Example:

``` http
GET /api/v1/transactions/1
```

Successful response: **200 OK**

If the transaction does not exist, the API returns **404 Not Found**.

### 6.3 Get user transaction history

**GET** `/api/v1/users/{userId}/transactions`

Supported query parameters:

  -----------------------------------------------------------------------
  Parameter               Description             Default / Constraint
  ----------------------- ----------------------- -----------------------
  `type`                  Optional transaction    No filter
                          type filter: `CREDIT`
                          or `DEBIT`

  `page`                  Zero-based page number  `0`; must not be
                                                  negative

  `size`                  Number of records per   `10`; allowed range is
                          page                    1--100
  -----------------------------------------------------------------------

Example:

``` http
GET /api/v1/users/USER1001/transactions?type=CREDIT&page=0&size=10
```

The response contains the matching transactions and pagination metadata.
Results are sorted by transaction date in descending order, with
transaction ID in descending order as the secondary sort key.

If the user has no matching transactions, the API returns a successful
response with an empty page.

### 6.4 Get user transaction summary

**GET** `/api/v1/users/{userId}/transactions/summary`

Example:

``` http
GET /api/v1/users/USER1001/transactions/summary
```

The response contains:

-   Total transaction count.
-   Total credit amount.
-   Total debit amount.
-   Successful transaction count.
-   Failed transaction count.

A user with no transactions receives zero counts and zero credit/debit
totals.

## 7. Validation and Error Handling

The application validates incoming requests and handles common error
scenarios, including:

-   Missing or blank user IDs.
-   Zero or negative transaction amounts.
-   Invalid transaction types or statuses.
-   Malformed JSON requests.
-   Invalid transaction IDs.
-   Transactions that do not exist.
-   Invalid pagination parameters.
-   Database integrity violations.

The API uses the following HTTP status codes:

  Status                        Meaning
  ----------------------------- -----------------------------------------
  `200 OK`                      Request completed successfully.
  `201 Created`                 Transaction created successfully.
  `400 Bad Request`             Request data or parameters are invalid.
  `404 Not Found`               Requested transaction does not exist.
  `409 Conflict`                Database integrity conflict.
  `500 Internal Server Error`   Unexpected server-side error.

Error responses use a consistent structure containing a timestamp,
status, error, message, and optional validation errors.

## 8. Automated Testing

The project contains **30 automated tests** across service unit tests,
repository integration tests, and controller integration tests.

Run the complete test suite:

``` bash
./mvnw clean test
```

The tests use the separate `transaction_management_test` database and
the `test` Spring profile where database integration is required.

### 8.1 Service unit tests

**Test class:** `TransactionServiceImplTest`

Contains 14 tests covering:

-   Successful transaction creation.
-   Retrieval of an existing transaction.
-   Validation of an invalid transaction amount.
-   Handling of transactions that do not exist.
-   Transaction history retrieval and type filtering.
-   Empty transaction history.
-   Invalid user IDs.
-   Invalid pagination parameters.
-   User transaction summary calculations.
-   Summary for users without transactions.

JUnit 5 and Mockito are used to isolate the service layer from the
database.

### 8.2 Repository integration tests

**Test class:** `TransactionRepositoryIntegrationTest`

Contains 6 tests covering:

-   Saving and retrieving transactions from MySQL.
-   Retrieving transactions for a specific user.
-   Filtering transactions by type.
-   Pagination of transaction history.
-   Calculation of transaction summary aggregates.
-   Zero-valued summaries for users without transactions.

These tests verify database persistence and repository query behavior
against MySQL.

### 8.3 Controller integration tests

**Test class:** `TransactionControllerIntegrationTest`

Contains 10 tests covering:

-   Successful transaction creation through the REST endpoint.
-   Retrieving an existing transaction.
-   Handling a transaction that does not exist.
-   Retrieving paginated user transaction history.
-   Filtering history by transaction type.
-   Rejecting invalid page numbers.
-   Rejecting invalid transaction types.
-   Retrieving user transaction summaries.
-   Rejecting zero transaction amounts.
-   Rejecting requests with missing user IDs.

These tests use Spring Boot Test and MockMvc to exercise the HTTP layer,
request validation, service integration, response serialization, and
exception handling.

### 8.4 Test isolation

Integration tests use the separate `transaction_management_test`
database and the `test` Spring profile.

Test methods are transactional, allowing test data to be rolled back
after execution.

## 9. Database Migration

Flyway migration scripts are maintained under:

`src/main/resources/db/migration`

The initial migration creates the `transactions` table, primary key,
database constraints, and indexes.

Hibernate is configured with `ddl-auto=validate` so that entity mappings
are validated against the schema managed by Flyway rather than allowing Hibernate to modify the schema automatically.

## 10. Design Assumptions

-   Transaction IDs are generated automatically by the database.
-   User IDs are supplied by the API caller and stored as strings.
-   Transaction status and transaction date are supplied in the creation
    request.
-   Transaction summaries include both `SUCCESS` and `FAILED`
    transactions.
-   Credit and debit totals include all transactions of their respective
    types, irrespective of status.
-   Transaction history is sorted by transaction date descending, with
    transaction ID descending as a secondary sort key.
-   Application and test databases are maintained separately.
-   The application does not implement authentication or authorization;
    these are potential future enhancements.

## 11. Manual API Testing

The APIs were manually tested using Postman.

The testing documentation includes:

-   Exported Postman collection.
-   Postman environment configuration.
-   Test data for multiple users and transaction scenarios.
-   Screenshots of successful API requests and error scenarios.
-   Database verification screenshots.

The collection covers transaction creation, retrieval, history,
filtering, pagination, summaries, and invalid request scenarios.

Refer to the [Postman API Testing
Documentation](docs/apitesting/README.md) for setup instructions, test
scenarios, and execution details.

## 12. Future Enhancements

-   Authentication and authorization.
-   API documentation using OpenAPI/Swagger.
-   Dedicated database credentials and environment-based configuration.
-   Deployment and monitoring.
-   Additional performance and concurrency testing.
