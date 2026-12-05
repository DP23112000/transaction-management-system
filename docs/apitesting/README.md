# Postman API Testing – Transaction Management System

## 1. Overview

This directory contains the Postman collection, environment configuration, test data, and screenshots used for manual API testing of the Transaction Management System.

The collection covers the four primary API operations:

- Create a transaction.
- Retrieve a transaction by its ID.
- Retrieve a user's transaction history with pagination and optional transaction-type filtering.
- Retrieve a user's transaction summary.

It also includes negative test scenarios to verify request validation, invalid inputs, and appropriate error responses.

**Note:** Postman is used for manual API verification. Automated unit and integration testing is implemented separately using JUnit 5, Mockito, Spring Boot Test, and MockMvc.

## 2. Directory Structure

```text
docs/
└── apitesting/
    ├── screenshots/
    │   ├── 01-create-transaction.png
    │   ├── 01-database-before-create.png
    │   ├── 01-database-after-create.png
    │   ├── 02-get-transaction.png
    │   ├── 03-user-transaction-history.png
    │   ├── 04-filter-credit-transactions.png
    │   ├── 04-filter-debit-transactions.png
    │   ├── 05-user-transaction-summary.png
    │   ├── 06-reject-zero-transaction-amount.png
    │   ├── 07-reject-negative-transaction-amount.png
    │   ├── 08-reject-invalid-transaction-type.png
    │   ├── 09-reject-missing-user-id.png
    │   ├── 10-transaction-not-found.png
    │   ├── 11-reject-non-numeric-transaction-id.png
    │   └── 12-reject-invalid-pagination.png
    │
    ├── TransactionManagementAPIsPostmanCollection.json
    ├── TransactionManagementEnvironmentPostmanEnvironment.json
    ├── TransactionManagementTestData.json
    └── README.md
```

## 3. Prerequisites

Before executing the Postman requests, ensure that the following are available:

- Java 21
- Maven
- MySQL
- Postman
- A running instance of the Transaction Management System API

The application uses the local MySQL database `transaction_management` and runs on port `8080` by default.

Start the application from the project root:

```bash
./mvnw spring-boot:run
```

The API base URL is:

```text
http://localhost:8080
```

## 4. Postman Setup

### 4.1 Import the Collection

1. Open Postman.
2. Click **Import**.
3. Select `TransactionManagementAPIsPostmanCollection.json`.
4. Import the collection named **Transaction Management System API Tests**.

### 4.2 Import the Environment

1. Click **Import** in Postman.
2. Select `TransactionManagementEnvironmentPostmanEnvironment.json`.
3. Import the environment named **Transaction Management Environment**.
4. Select this environment from the environment selector.

### 4.3 Environment Variables

The collection uses the following environment variables:

| Variable | Value | Description |
|---|---|---|
| `baseUrl` | `http://localhost:8080` | Base URL of the running API |
| `userId` | `USER_POSTMAN_001` | User ID used in the API test scenarios |

The `transactionId` variable is maintained at the collection level and populated automatically after a successful Create Transaction request.

## 5. Test Data Setup

The file `TransactionManagementTestData.json` contains eight sample transactions belonging to three different users.

The dataset includes:

- Credit and debit transactions.
- Successful and failed transactions.
- Multiple users to verify user-specific transaction history and summaries.

### 5.1 Seed the Database

The collection contains a `TestDataSetup` folder with a request named **Seed Additional Transaction**.

To seed the test data:

1. Open Postman's Collection Runner.
2. Select the `TestDataSetup` folder.
3. Select `TransactionManagementTestData.json` as the iteration data file.
4. Configure the runner to execute eight iterations.
5. Run the request.

Each iteration creates one transaction using the corresponding row from the JSON dataset.

**Important:** The seed operation inserts records into the existing `transaction_management` database. It does not automatically clear existing records. If a clean test dataset is required, clear the existing transaction records before running the seed operation. Preserve the database schema and Flyway migration history.

### 5.2 Sample Test Data

| User ID | Amount | Type | Status |
|---|---:|---|---|
| USER_POSTMAN_001 | 2500.50 | CREDIT | SUCCESS |
| USER_POSTMAN_001 | 750.25 | DEBIT | SUCCESS |
| USER_POSTMAN_001 | 500.00 | CREDIT | FAILED |
| USER_POSTMAN_001 | 1200.00 | DEBIT | FAILED |
| USER_POSTMAN_002 | 3000.00 | CREDIT | SUCCESS |
| USER_POSTMAN_002 | 450.00 | DEBIT | SUCCESS |
| USER_POSTMAN_003 | 850.00 | CREDIT | FAILED |
| USER_POSTMAN_003 | 200.00 | DEBIT | SUCCESS |

## 6. API Test Scenarios

All endpoints use the `/api/v1` base path.

| No. | Request | Method | Endpoint | Expected Status |
|---|---|---|---|---|
| 01 | Create Transaction | POST | `/transactions` | 201 Created |
| 02 | Get Transaction By ID | GET | `/transactions/{id}` | 200 OK |
| 03 | Get User Transaction History | GET | `/users/{userId}/transactions` | 200 OK |
| 04 | Filter Transactions By Type | GET | `/users/{userId}/transactions?type=DEBIT` | 200 OK |
| 05 | Get User Transaction Summary | GET | `/users/{userId}/transactions/summary` | 200 OK |
| 06 | Reject Zero Transaction Amount | POST | `/transactions` | 400 Bad Request |
| 07 | Reject Negative Transaction Amount | POST | `/transactions` | 400 Bad Request |
| 08 | Reject Invalid Transaction Type | POST | `/transactions` | 400 Bad Request |
| 09 | Reject Missing User ID | POST | `/transactions` | 400 Bad Request |
| 10 | Get Non-Existent Transaction | GET | `/transactions/999999` | 404 Not Found |
| 11 | Reject Non-Numeric Transaction ID | GET | `/transactions/abc` | 400 Bad Request |
| 12 | Reject Invalid Pagination | GET | `/users/{userId}/transactions?page=-1&size=10` | 400 Bad Request |

### 6.1 Create Transaction

Creates a new transaction and verifies that the API returns the generated transaction ID and transaction details.

The Post-response script stores the generated transaction ID in a collection variable:

```javascript
const response = pm.response.json();

if (pm.response.code === 201 && response.transactionId) {
    pm.collectionVariables.set("transactionId", response.transactionId);
}
```

This allows the **Get Transaction By ID** request to retrieve the newly created transaction without manually copying its ID.

### 6.2 Get Transaction By ID

Retrieves a transaction using the ID generated by the Create Transaction request.

### 6.3 Get User Transaction History

Retrieves the transaction history for `USER_POSTMAN_001`.

The request uses pagination parameters:

```text
?page=0&size=10
```

The response includes transaction records and pagination metadata.

### 6.4 Filter Transactions By Type

Verifies that transaction history can be filtered by transaction type.

The collection request is configured for `DEBIT`. The `CREDIT` filter was also manually tested separately.

### 6.5 Get User Transaction Summary

Retrieves the summary for `USER_POSTMAN_001`, including:

- Total number of transactions.
- Total credit amount.
- Total debit amount.
- Number of successful transactions.
- Number of failed transactions.

### 6.6 Negative Test Scenarios

The collection verifies that invalid requests are handled appropriately:

| Scenario | Expected Behaviour |
|---|---|
| Zero transaction amount | Reject with HTTP 400 |
| Negative transaction amount | Reject with HTTP 400 |
| Invalid transaction type (`TRANSFER`) | Reject with HTTP 400 |
| Missing user ID | Reject with HTTP 400 |
| Non-existent transaction ID | Return HTTP 404 |
| Non-numeric transaction ID | Reject with HTTP 400 |
| Negative page number | Reject with HTTP 400 |

Error responses include meaningful messages to help identify the cause of the failure.

## 7. Test Execution Approach

The API requests are executed individually through Postman to verify their responses and behaviour.

The seed request can be executed using Collection Runner with the supplied JSON test data.

The collection intentionally retains empty script sections for future extensions. The Create Transaction request contains the active script that captures the generated transaction ID.

Automated assertions and regression coverage are provided separately by the project's JUnit and integration test suites.

## 8. Screenshots and Evidence

The `screenshots/` directory contains visual evidence of the API testing process.

| Screenshot | Description |
|---|---|
| [01-create-transaction.png](screenshots/01-create-transaction.png) | Successful transaction creation |
| [01-database-before-create.png](screenshots/01-database-before-create.png) | Database state before transaction creation |
| [01-database-after-create.png](screenshots/01-database-after-create.png) | Database state after transaction creation |
| [02-get-transaction.png](screenshots/02-get-transaction.png) | Retrieve transaction by ID |
| [03-user-transaction-history.png](screenshots/03-user-transaction-history.png) | User transaction history |
| [04-filter-credit-transactions.png](screenshots/04-filter-credit-transactions.png) | Credit transaction filtering |
| [04-filter-debit-transactions.png](screenshots/04-filter-debit-transactions.png) | Debit transaction filtering |
| [05-user-transaction-summary.png](screenshots/05-user-transaction-summary.png) | User transaction summary |
| [06-reject-zero-transaction-amount.png](screenshots/06-reject-zero-transaction-amount.png) | Zero amount validation |
| [07-reject-negative-transaction-amount.png](screenshots/07-reject-negative-transaction-amount.png) | Negative amount validation |
| [08-reject-invalid-transaction-type.png](screenshots/08-reject-invalid-transaction-type.png) | Invalid transaction type validation |
| [09-reject-missing-user-id.png](screenshots/09-reject-missing-user-id.png) | Missing user ID validation |
| [10-transaction-not-found.png](screenshots/10-transaction-not-found.png) | Non-existent transaction handling |
| [11-reject-non-numeric-transaction-id.png](screenshots/11-reject-non-numeric-transaction-id.png) | Non-numeric transaction ID validation |
| [12-reject-invalid-pagination.png](screenshots/12-reject-invalid-pagination.png) | Invalid pagination validation |

## 9. Related Automated Tests

In addition to manual Postman testing, the project includes automated tests:

| Test Class | Coverage |
|---|---|
| `TransactionServiceImplTest` | Service-layer unit tests using JUnit 5 and Mockito |
| `TransactionRepositoryIntegrationTest` | Repository and MySQL persistence integration tests |
| `TransactionControllerIntegrationTest` | REST API integration tests using Spring Boot Test and MockMvc |

Run the automated test suite from the project root:

```bash
./mvnw clean test
```

The test suite contains 30 tests covering service logic, database operations, API behaviour, and validation scenarios.

---

**End of Postman API Testing Documentation**