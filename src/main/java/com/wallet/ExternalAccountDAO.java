package com.wallet;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class ExternalAccountDAO {

    // 1. Validate and lock external account
    public void validateExternalAccount(
            Connection connection,
            long externalAccountId,
            BigDecimal amount) throws SQLException {

        String sql = """
                SELECT balance, status
                FROM external_accounts
                WHERE id = ?
                FOR UPDATE
                """;

        try (PreparedStatement ps =
                connection.prepareStatement(sql)) {

            ps.setLong(1, externalAccountId);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    throw new ExternalAccountNotFoundException(
                            "External account does not exist");
                }

                if (!"ACTIVE".equals(rs.getString("status"))) {
                    throw new ExternalAccountInactiveException(
                            "External account is inactive");
                }

                if (amount != null &&
                    rs.getBigDecimal("balance").compareTo(amount) < 0) {

                    throw new InsufficientFundsException(
                            "Insufficient external account balance");
                }
            }
        }
    }


    // 2. Debit external account
    public void debitExternalAccount(
            Connection connection,
            long externalAccountId,
            BigDecimal amount) throws SQLException {

        validateAmount(amount);

        String sql = """
                UPDATE external_accounts
                SET balance = balance - ?
                WHERE id = ?
                AND balance >= ?
                AND status = 'ACTIVE'
                """;

        try (PreparedStatement ps =
                connection.prepareStatement(sql)) {

            ps.setBigDecimal(1, amount);
            ps.setLong(2, externalAccountId);
            ps.setBigDecimal(3, amount);

            if (ps.executeUpdate() != 1) {
                throw new TransferFailedException(
                        "External account debit failed", null);
            }
        }
    }


    // 3. Credit external account
    public void creditExternalAccount(
            Connection connection,
            long externalAccountId,
            BigDecimal amount) throws SQLException {

        validateAmount(amount);

        String sql = """
                UPDATE external_accounts
                SET balance = balance + ?
                WHERE id = ?
                AND status = 'ACTIVE'
                """;

        try (PreparedStatement ps =
                connection.prepareStatement(sql)) {

            ps.setBigDecimal(1, amount);
            ps.setLong(2, externalAccountId);

            if (ps.executeUpdate() != 1) {
                throw new TransferFailedException(
                        "External account credit failed", null);
            }
        }
    }


    // 4. Credit system wallet
    public void creditSystemWallet(
            Connection connection,
            long systemWalletId,
            BigDecimal amount) throws SQLException {

        validateAmount(amount);

        String sql = """
                UPDATE wallets
                SET balance = balance + ?
                WHERE id = ?
                AND status = 'ACTIVE'
                """;

        try (PreparedStatement ps =
                connection.prepareStatement(sql)) {

            ps.setBigDecimal(1, amount);
            ps.setLong(2, systemWalletId);

            if (ps.executeUpdate() != 1) {
                throw new TransferFailedException(
                        "System wallet credit failed", null);
            }
        }
    }


    // 5. Debit system wallet
    public void debitSystemWallet(
            Connection connection,
            long systemWalletId,
            BigDecimal amount) throws SQLException {

        validateAmount(amount);

        String sql = """
                UPDATE wallets
                SET balance = balance - ?
                WHERE id = ?
                AND balance >= ?
                AND status = 'ACTIVE'
                """;

        try (PreparedStatement ps =
                connection.prepareStatement(sql)) {

            ps.setBigDecimal(1, amount);
            ps.setLong(2, systemWalletId);
            ps.setBigDecimal(3, amount);

            if (ps.executeUpdate() != 1) {
                throw new TransferFailedException(
                        "System wallet debit failed", null);
            }
        }
    }


    // 6. Create external transaction
    public long createExternalTransaction(
            Connection connection,
            long externalAccountId,
            long systemWalletId,
            long internalTransactionId,
            String transactionType,
            BigDecimal amount) throws SQLException {

        validateAmount(amount);
        validateTransactionType(transactionType);

        String sql = """
                INSERT INTO external_transactions
                (external_account_id,
                 system_wallet_id,
                 internal_transaction_id,
                 transaction_type,
                 amount,
                 status)
                VALUES (?, ?, ?, ?, ?, 'SUCCESS')
                """;

        try (PreparedStatement ps =
                connection.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, externalAccountId);
            ps.setLong(2, systemWalletId);
            ps.setLong(3, internalTransactionId);
            ps.setString(4, transactionType);
            ps.setBigDecimal(5, amount);

            if (ps.executeUpdate() != 1) {
                throw new TransferFailedException(
                        "External transaction insertion failed",
                        null);
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (rs.next()) {
                    return rs.getLong(1);
                }

                throw new TransferFailedException(
                        "Unable to retrieve external transaction ID",
                        null);
            }
        }
    }


    // 7. Create external ledger entries
    public void createExternalLedgerEntries(
            Connection connection,
            long externalTransactionId,
            long externalAccountId,
            long systemWalletId,
            String transactionType,
            BigDecimal amount) throws SQLException {

        validateAmount(amount);
        validateTransactionType(transactionType);

        String sql = """
                INSERT INTO external_ledger_entries
                (external_transaction_id,
                 external_account_id,
                 wallet_id,
                 entry_type,
                 amount)
                VALUES (?, ?, NULL, ?, ?),
                       (?, NULL, ?, ?, ?)
                """;

        String externalEntryType;
        String systemEntryType;

        if ("DEPOSIT".equals(transactionType)) {

            externalEntryType = "DEBIT";
            systemEntryType = "CREDIT";

        } else {

            externalEntryType = "CREDIT";
            systemEntryType = "DEBIT";
        }

        try (PreparedStatement ps =
                connection.prepareStatement(sql)) {

            // External account ledger entry
            ps.setLong(1, externalTransactionId);
            ps.setLong(2, externalAccountId);
            ps.setString(3, externalEntryType);
            ps.setBigDecimal(4, amount);

            // System wallet ledger entry
            ps.setLong(5, externalTransactionId);
            ps.setLong(6, systemWalletId);
            ps.setString(7, systemEntryType);
            ps.setBigDecimal(8, amount);

            if (ps.executeUpdate() != 2) {
                throw new TransferFailedException(
                        "External ledger insertion failed", null);
            }
        }
    }


    // 8. Validate monetary amount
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


    // 9. Validate transaction type
    private void validateTransactionType(String transactionType) {

        if (!"DEPOSIT".equals(transactionType) &&
            !"WITHDRAWAL".equals(transactionType)) {

            throw new IllegalArgumentException(
                    "Invalid external transaction type");
        }
    }
}