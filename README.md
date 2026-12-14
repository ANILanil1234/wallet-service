# wallet-service
A project which includes Payment service and wallet and other details.
Learned the MAVEN impotance and understood JDBC Practically
Below are the steps create class connection to give url, userID, password
then call object using class name and static DBGetconnection method inside this and create connection
Create SQL statement and prepare them and pass arguments if required and do update or query

## Git Learning

This project uses Git branches to manage development.

- main: Primary project branch.
- learning: Branch used to practice Git workflows.

## Wallet-to-Wallet Transfer

Implemented atomic money transfers using Java, JDBC and MySQL.

### Transfer Flow

```mermaid
flowchart TD
    A[Transfer Request] --> B{Valid Input?}
    B -- No --> C[Throw IllegalArgumentException]
    B -- Yes --> D[Begin JDBC Transaction]
    D --> E[Debit Sender Wallet]
    E --> F[Credit Receiver Wallet]
    F --> G{Both Updates Successful?}
    G -- Yes --> H[Commit Transaction]
    G -- No --> I[Rollback Transaction]
    H --> J[Transfer Successful]
    I --> K[Transfer Failed]
```

### Example Transfer

Transfer ₹1,000 from Wallet 1 to Wallet 2.

| Wallet | Before | After |
|--------|--------|-------|
| Sender | ₹10,000 | ₹9,000 |
| Receiver | ₹5,000 | ₹6,000 |
| Total | ₹15,000 | ₹15,000 |

### Correctness Guarantees

- Atomic debit and credit using JDBC transactions.
- Rollback when either wallet update fails.
- Prevention of insufficient balance transfers.
- Validation of wallet existence and active status.
- Prevention of negative, zero, null and self-transfers.
- PreparedStatement for parameterized SQL queries.
- BigDecimal for monetary calculations.

### Testing Results

| Test Case | Result |
|-----------|--------|
| Successful transfer | Passed |
| Insufficient funds | Passed |
| Invalid sender | Passed |
| Invalid receiver | Passed |
| Inactive sender | Passed |
| Inactive receiver | Passed |
| Negative amount | Passed |
| Zero amount | Passed |
| Self-transfer | Passed |
| Null amount | Passed |

**Manual tests passed:** 10/10

**Total database balance before testing:** ₹20,000

**Total database balance after testing:** ₹20,000

### Upcoming Improvements

- Custom exception handling
- Transaction history
- Double-entry ledger
- Concurrency testing
- Deadlock prevention
- Monetary precision validation

## Database ER Diagram

```mermaid
erDiagram
    users ||--o| wallets : owns
    wallets ||--o{ transactions : sends
    wallets ||--o{ transactions : receives
    transactions ||--o{ ledger_entries : contains
    wallets ||--o{ ledger_entries : records

    users {
        bigint id PK
        varchar(100) name
        varchar(150) email UK
    }

    wallets {
        bigint id PK
        bigint user_id FK,UK
        decimal(19,4) balance
        bigint version
        char(3) currency
        varchar(20) status
        timestamp created_at
        timestamp updated_at
    }

    transactions {
        bigint id PK
        bigint from_wallet_id FK
        bigint to_wallet_id FK
        decimal(19,4) amount
        varchar(20) status
        timestamp created_at
    }

    ledger_entries {
        bigint id PK
        bigint transaction_id FK
        bigint wallet_id FK
        varchar(6) entry_type
        decimal(19,4) amount
        timestamp created_at
    }
```
