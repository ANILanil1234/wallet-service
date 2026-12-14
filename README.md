## Payment & Wallet Service

A Java-based payment and wallet management system designed to demonstrate transactional consistency, concurrent payment processing, double-entry ledger management and financial integrity.

## Technology Stack

- Java 21
- MySQL
- JDBC
- Maven
- Git and GitHub
- ExecutorService for concurrent execution

## Implemented Features

- User creation and management
- Wallet creation with one wallet per user
- Wallet-to-wallet money transfers
- Simulated external bank accounts
- Deposits from external accounts to wallets
- Withdrawals from wallets to external accounts
- Internal and external double-entry ledgers
- Transaction history management
- Custom exception handling
- Atomic transaction rollback
- Concurrent payment processing
- Prevention of concurrent overspending

## Application Architecture

The application follows a layered architecture:

- **Model Layer:** Represents application entities.
- **DAO Layer:** Handles database operations using JDBC.
- **Service Layer:** Manages business logic, validations and transaction boundaries.
- **Database Layer:** Stores users, wallets, transactions and ledger entries.

## Transaction Management

All payment operations execute within a single JDBC transaction.

- Auto-commit is disabled.
- Database rows are locked using SELECT FOR UPDATE.
- Wallets are locked in a consistent order to reduce deadlock risk.
- Conditional balance updates prevent overspending.
- Transaction and ledger records are inserted within the same transaction.
- Changes are committed only after successful execution.
- Exceptions trigger transaction rollback.

## Financial Integrity

The system maintains financial consistency through:

- BigDecimal for monetary calculations.
- DECIMAL(19,4) for database monetary values.
- Non-negative balance constraints.
- Double-entry ledger recording.
- Account ownership and currency validation.
- System wallet restrictions.
- Atomic balance and ledger updates.

## Deposit and Withdrawal Architecture

A dedicated system wallet acts as an intermediary between simulated external bank accounts and user wallets.

**Deposit flow:**

External Account → System Wallet → User Wallet

**Withdrawal flow:**

User Wallet → System Wallet → External Account

Both internal and external transactions are linked and executed within the same database transaction.

## Concurrency Testing

Concurrent operations were tested using ExecutorService with 10 worker threads.

| Test Scenario | Requests | Successful | Expected Rejections |
|---|---:|---:|---:|
| Concurrent transfers | 100 | 100 | 0 |
| Concurrent deposits | 100 | 100 | 0 |
| Concurrent withdrawals | 100 | 100 | 0 |
| Mixed payment operations | 100 | 100 | 0 |
| Concurrent insufficient balance | 100 | 23 | 77 |
| Total | 500 | 423 | 77 |

## Financial Consistency Results

- Initial combined balance: INR 58,000
- Final combined balance: INR 58,000
- Financial discrepancy: INR 0
- Unexpected failures: 0 reported
- System wallet final balance: INR 0

Manual SQL verification was performed to validate account balances, transaction counts, ledger consistency and transaction mappings.

## Current Limitations and Future Enhancements

- External bank accounts are simulated locally.
- Automated JUnit integration tests.
- Spring Boot REST APIs.
- Authentication and authorization.
- Idempotency and duplicate request prevention.
- Transaction state management.
- Database connection pooling.
- Deadlock retry mechanisms.
- Monitoring and observability.
- Real external payment integration.

```mermaid
erDiagram
    users ||--o| wallets : owns
    users ||--o{ external_accounts : owns

    wallets ||--o{ transactions : sends
    wallets ||--o{ transactions : receives

    transactions ||--o{ ledger_entries : contains
    wallets ||--o{ ledger_entries : records

    external_accounts ||--o{ external_transactions : participates
    wallets ||--o{ external_transactions : system_wallet

    transactions ||--o| external_transactions : linked_to

    external_transactions ||--o{ external_ledger_entries : contains

    external_accounts o|--o{ external_ledger_entries : records
    wallets o|--o{ external_ledger_entries : records
```

