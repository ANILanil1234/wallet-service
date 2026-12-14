package com.wallet;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class TransferDAO {

    public long transferMoney(
        Connection connection,
        long senderWalletId,
        long receiverWalletId,
        BigDecimal amount) throws SQLException {

        // Validate input
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Amount must be greater than zero");
        }

        if (senderWalletId == receiverWalletId) {
            throw new IllegalArgumentException(
                    "Sender and receiver cannot be the same");
        }

        // SQL queries
        String stmt1 = """
                UPDATE wallets
                SET balance = balance - ?
                WHERE id = ?
                AND balance >= ?
                AND status = 'ACTIVE'
                """;

        String stmt2 = """
                UPDATE wallets
                SET balance = balance + ?
                WHERE id = ?
                AND status = 'ACTIVE'
                """;

        String stmt3 = """
                INSERT INTO transactions
                (from_wallet_id, to_wallet_id, amount, status)
                VALUES (?, ?, ?, 'SUCCESS')
                """;

        String stmt4 = """
                INSERT INTO ledger_entries
                (transaction_id, wallet_id, entry_type, amount)
                VALUES (?, ?, 'CREDIT', ?),
                    (?, ?, 'DEBIT', ?)
                """;

        try (
            PreparedStatement ps1 =
                    connection.prepareStatement(stmt1);

            PreparedStatement ps2 =
                    connection.prepareStatement(stmt2);

            PreparedStatement ps3 =
                    connection.prepareStatement(
                            stmt3, Statement.RETURN_GENERATED_KEYS);

            PreparedStatement ps4 =
                    connection.prepareStatement(stmt4)
        ) {

            // Acquire locks in consistent order
            if (senderWalletId < receiverWalletId) {
                validateWallet(connection, senderWalletId, amount);
                validateWallet(connection, receiverWalletId, null);
            } else {
                validateWallet(connection, receiverWalletId, null);
                validateWallet(connection, senderWalletId, amount);
            }

            // Debit sender
            ps1.setBigDecimal(1, amount);
            ps1.setLong(2, senderWalletId);
            ps1.setBigDecimal(3, amount);

            int rowsAffected1 = ps1.executeUpdate();

            if (rowsAffected1 != 1) {
                throw new TransferFailedException(
                        "Sender debit failed", null);
            }

            // Credit receiver
            ps2.setBigDecimal(1, amount);
            ps2.setLong(2, receiverWalletId);

            int rowsAffected2 = ps2.executeUpdate();

            if (rowsAffected2 != 1) {
                throw new TransferFailedException(
                        "Receiver credit failed", null);
            }

            // Insert transaction record
            ps3.setLong(1, senderWalletId);
            ps3.setLong(2, receiverWalletId);
            ps3.setBigDecimal(3, amount);

            int rowsAffected3 = ps3.executeUpdate();

            if (rowsAffected3 != 1) {
                throw new TransferFailedException(
                        "Transaction insertion failed", null);
            }

            // Retrieve generated transaction ID
            long transactionId;

            try (ResultSet rs = ps3.getGeneratedKeys()) {

                if (rs.next()) {
                    transactionId = rs.getLong(1);
                } else {
                    throw new TransferFailedException(
                            "Failed to retrieve transaction ID", null);
                }
            }

            // Receiver CREDIT ledger entry
            ps4.setLong(1, transactionId);
            ps4.setLong(2, receiverWalletId);
            ps4.setBigDecimal(3, amount);

            // Sender DEBIT ledger entry
            ps4.setLong(4, transactionId);
            ps4.setLong(5, senderWalletId);
            ps4.setBigDecimal(6, amount);

            int rowsAffected4 = ps4.executeUpdate();

            if (rowsAffected4 != 2) {
                throw new TransferFailedException(
                        "Unable to add ledger entries", null);
            }

            return transactionId;
        }
    }

    private void validateWallet(Connection connection,
                                long walletId,
                                BigDecimal amount)
                                throws SQLException {

        String sql = """
            SELECT balance, status
            FROM wallets
            WHERE id = ?
            FOR UPDATE
            """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, walletId);

            try (ResultSet rs = ps.executeQuery()) {

                // Check wallet existence
                if (!rs.next()) {
                    throw new WalletNotFoundException(
                        "Wallet " + walletId + " does not exist"
                    );
                }

                // Check wallet status
                if (!"ACTIVE".equals(rs.getString("status"))) {
                    throw new WalletInactiveException(
                        "Wallet " + walletId + " is inactive"
                    );
                }

                // Check balance for sender only
                if (amount != null &&
                    rs.getBigDecimal("balance").compareTo(amount) < 0) {

                    throw new InsufficientFundsException(
                        "Insufficient balance in wallet " + walletId
                    );
                }
            }
        }
    }
}