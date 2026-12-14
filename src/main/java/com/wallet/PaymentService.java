package com.wallet;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PaymentService {

    private static final long SYSTEM_WALLET_ID = 6L;

    private final TransferDAO transferDAO = new TransferDAO();

    private final ExternalAccountDAO externalAccountDAO =
            new ExternalAccountDAO();


    // 1. Wallet-to-wallet transfer
    public long transferMoney(
            long senderWalletId,
            long receiverWalletId,
            BigDecimal amount) {

        validateAmount(amount);

        if (senderWalletId == SYSTEM_WALLET_ID ||
            receiverWalletId == SYSTEM_WALLET_ID) {

            throw new IllegalArgumentException(
                    "Direct transfers involving system wallet are not allowed");
        }

        if (senderWalletId == receiverWalletId) {
            throw new IllegalArgumentException(
                    "Sender and receiver cannot be the same");
        }

        return executeTransaction(connection -> {

            // Lock wallets in ascending order
            lockWallets(connection, senderWalletId, receiverWalletId);

            return transferDAO.transferMoney(
                    connection,
                    senderWalletId,
                    receiverWalletId,
                    amount
            );

        }, "Transfer operation failed");
    }


    // 2. Deposit money
    public long depositMoney(
            long externalAccountId,
            long receiverWalletId,
            BigDecimal amount) {

        validateAmount(amount);

        if (receiverWalletId == SYSTEM_WALLET_ID) {
            throw new IllegalArgumentException(
                    "Cannot deposit directly into system wallet");
        }

        return executeTransaction(connection -> {

            // Validate and lock external account
            externalAccountDAO.validateExternalAccount(
                    connection,
                    externalAccountId,
                    amount
            );

            // Lock both wallets in ascending order
            lockWallets(
                    connection,
                    SYSTEM_WALLET_ID,
                    receiverWalletId
            );

            // Validate ownership and currency
            validateAccountCompatibility(
                    connection,
                    externalAccountId,
                    receiverWalletId
            );

            // Debit external account
            externalAccountDAO.debitExternalAccount(
                    connection,
                    externalAccountId,
                    amount
            );

            // Credit system wallet
            externalAccountDAO.creditSystemWallet(
                    connection,
                    SYSTEM_WALLET_ID,
                    amount
            );

            // Transfer from system wallet to receiver
            long internalTransactionId =
                    transferDAO.transferMoney(
                            connection,
                            SYSTEM_WALLET_ID,
                            receiverWalletId,
                            amount
                    );

            // Insert external transaction
            long externalTransactionId =
                    externalAccountDAO.createExternalTransaction(
                            connection,
                            externalAccountId,
                            SYSTEM_WALLET_ID,
                            internalTransactionId,
                            "DEPOSIT",
                            amount
                    );

            // Insert external ledger entries
            externalAccountDAO.createExternalLedgerEntries(
                    connection,
                    externalTransactionId,
                    externalAccountId,
                    SYSTEM_WALLET_ID,
                    "DEPOSIT",
                    amount
            );

            return externalTransactionId;

        }, "Deposit operation failed");
    }


    // 3. Withdraw money
    public long withdrawMoney(
            long senderWalletId,
            long externalAccountId,
            BigDecimal amount) {

        validateAmount(amount);

        if (senderWalletId == SYSTEM_WALLET_ID) {
            throw new IllegalArgumentException(
                    "Cannot withdraw directly from system wallet");
        }

        return executeTransaction(connection -> {

            // Validate and lock external account
            externalAccountDAO.validateExternalAccount(
                    connection,
                    externalAccountId,
                    null
            );

            // Lock both wallets in ascending order
            lockWallets(
                    connection,
                    senderWalletId,
                    SYSTEM_WALLET_ID
            );

            // Validate ownership and currency
            validateAccountCompatibility(
                    connection,
                    externalAccountId,
                    senderWalletId
            );

            // Transfer from sender to system wallet
            long internalTransactionId =
                    transferDAO.transferMoney(
                            connection,
                            senderWalletId,
                            SYSTEM_WALLET_ID,
                            amount
                    );

            // Debit system wallet
            externalAccountDAO.debitSystemWallet(
                    connection,
                    SYSTEM_WALLET_ID,
                    amount
            );

            // Credit external account
            externalAccountDAO.creditExternalAccount(
                    connection,
                    externalAccountId,
                    amount
            );

            // Insert external transaction
            long externalTransactionId =
                    externalAccountDAO.createExternalTransaction(
                            connection,
                            externalAccountId,
                            SYSTEM_WALLET_ID,
                            internalTransactionId,
                            "WITHDRAWAL",
                            amount
                    );

            // Insert external ledger entries
            externalAccountDAO.createExternalLedgerEntries(
                    connection,
                    externalTransactionId,
                    externalAccountId,
                    SYSTEM_WALLET_ID,
                    "WITHDRAWAL",
                    amount
            );

            return externalTransactionId;

        }, "Withdrawal operation failed");
    }


    // 4. Common transaction management
    private long executeTransaction(
            TransactionOperation operation,
            String errorMessage) {

        try (Connection connection = DBConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                long transactionId = operation.execute(connection);

                connection.commit();

                return transactionId;

            } catch (SQLException | RuntimeException e) {

                try {
                    connection.rollback();

                } catch (SQLException rollbackException) {

                    e.addSuppressed(rollbackException);
                }

                throw e;
            }

        } catch (SQLException e) {

            throw new TransferFailedException(errorMessage, e);
        }
    }


    // 5. Functional interface for transaction operations
    @FunctionalInterface
    private interface TransactionOperation {

        long execute(Connection connection) throws SQLException;
    }


    // 6. Lock wallets in ascending ID order
    private void lockWallets(
            Connection connection,
            long walletId1,
            long walletId2) throws SQLException {

        lockWallet(
                connection,
                Math.min(walletId1, walletId2)
        );

        lockWallet(
                connection,
                Math.max(walletId1, walletId2)
        );
    }


    // 7. Validate and lock individual wallet
    private void lockWallet(
            Connection connection,
            long walletId) throws SQLException {

        String sql = """
                SELECT status, currency
                FROM wallets
                WHERE id = ?
                FOR UPDATE
                """;

        try (PreparedStatement ps =
                connection.prepareStatement(sql)) {

            ps.setLong(1, walletId);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    throw new WalletNotFoundException(
                            "Wallet " + walletId + " does not exist");
                }

                if (!"ACTIVE".equals(rs.getString("status"))) {
                    throw new WalletInactiveException(
                            "Wallet " + walletId + " is inactive");
                }

                if (!"INR".equals(rs.getString("currency"))) {
                    throw new IllegalArgumentException(
                            "Unsupported wallet currency");
                }
            }
        }
    }


    // 8. Validate account ownership and currency
    private void validateAccountCompatibility(
            Connection connection,
            long externalAccountId,
            long walletId) throws SQLException {

        String sql = """
                SELECT e.user_id AS external_user_id,
                       w.user_id AS wallet_user_id,
                       e.currency AS external_currency,
                       w.currency AS wallet_currency
                FROM external_accounts e
                CROSS JOIN wallets w
                WHERE e.id = ? AND w.id = ?
                """;

        try (PreparedStatement ps =
                connection.prepareStatement(sql)) {

            ps.setLong(1, externalAccountId);
            ps.setLong(2, walletId);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    throw new IllegalArgumentException(
                            "Invalid external account or wallet");
                }

                if (rs.getLong("external_user_id") !=
                    rs.getLong("wallet_user_id")) {

                    throw new IllegalArgumentException(
                            "External account and wallet owners differ");
                }

                if (!"INR".equals(rs.getString("external_currency")) ||
                    !"INR".equals(rs.getString("wallet_currency"))) {

                    throw new IllegalArgumentException(
                            "Unsupported account currency");
                }
            }
        }
    }


    // 9. Validate monetary amount
    private void validateAmount(BigDecimal amount) {

        if (amount == null ||
            amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Amount must be greater than zero");
        }

        if (amount.stripTrailingZeros().scale() > 4) {

            throw new IllegalArgumentException(
                    "Amount cannot exceed four decimal places");
        }

        if (amount.compareTo(
                new BigDecimal("999999999999999.9999")) > 0) {

            throw new IllegalArgumentException(
                    "Amount exceeds supported limit");
        }
    }
}