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
