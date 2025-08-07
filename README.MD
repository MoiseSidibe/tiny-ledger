# TinyLedger – In-Memory Transaction Ledger

**TinyLedger** is a minimalistic Spring Boot application that exposes a REST API for recording customer transactions (
deposits and withdrawals), computing balances, and retrieving transaction histories.

## Getting Started

### Requirements

- Java 21+
- Gradle 8+

### Run the application

```bash
./gradlew bootRun
```

By default, the application runs at:

http://localhost:8080

### API Testing via Swagger UI

TinyLedger uses Springdoc OpenAPI to expose Swagger documentation.

Once the app is running, open your browser and go to:

http://localhost:8080/swagger-ui.html
From there, you can explore and test the API endpoints interactively.  
**Example request payloads and parameter values are pre-filled** to help you get started quickly 

#### Available Endpoints

- POST /api/ledger/transactions Record a new transaction
- GET /api/ledger/{customerId}/transactions Retrieve transaction history
- GET /api/ledger/{customerId}/balance Get the current balance

## Functional Assumptions

- The system operates with a single currency.
- All transactions occur in the same timezone.
- Each customer is identified by a unique UUID.
- A customer’s initial balance is zero.
- Negative balances are not allowed; withdrawals that exceed available funds are rejected.
- If no transactions exist, an empty transaction history is returned.
- Transaction history is returned in reverse-chronological order (most recent first).

## Technical Assumptions

- The ledger has unlimited storage capacity.
- Each customer can record an unlimited number of transactions.
- An account is automatically created when the first transaction (a deposit) is recorded.
- The ledger is implemented in-memory (InMemoryLedger), and data is not persisted across restarts.
- Input validation is enforced using Jakarta Bean Validation (JSR-380)

## Time Complexity

TinyLedger is optimized for simplicity and efficiency. All core operations are performed in **constant time (`O(1)`)**,
due to its in-memory data structure design:

| Operation               | Time Complexity | Explanation                                                     |
|-------------------------|-----------------|-----------------------------------------------------------------|
| Add transaction         | `O(1)`          | Each transaction is added to the front of a deque               |
| Get current balance     | `O(1)`          | Balance is stored per customer and updated on every transaction |
| Get transaction history | `O(1)`          | Direct access to in-memory deque; no sorting or transformation  |

> ⚠️ If persistent storage or pagination is added later, complexity may change.

## AI Assistance Disclosure
I used GitHub Copilot and ChatGPT, as I do in my day-to-day work, to assist with:
- Writing and refining documentation (e.g., README.md)
- Scaffolding and rewriting portions of the code
- Generating boilerplate for unit tests