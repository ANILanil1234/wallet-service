package com.wallet;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class TransferDAO {

    public void transferMoney(long senderWalletId,
                              long receiverWalletId,
                              BigDecimal amount) {

        // 1. Input validation
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                "Amount must be greater than zero"
            );
        }

        if (senderWalletId == receiverWalletId) {
            throw new IllegalArgumentException(
                "Sender and receiver cannot be the same"
            );
        }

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
            VALUES
            (?, ?, 'CREDIT', ?),
            (?, ?, 'DEBIT', ?)
            """;

        try (
            Connection connection = DBConnection.getConnection();
            PreparedStatement ps1 = connection.prepareStatement(stmt1);
            PreparedStatement ps2 = connection.prepareStatement(stmt2);
            PreparedStatement ps3 = connection.prepareStatement(stmt3,Statement.RETURN_GENERATED_KEYS);
            PreparedStatement ps4 = connection.prepareStatement(stmt4);
        ) {

            connection.setAutoCommit(false);

            try {

                // 2. Validate and lock wallets in consistent order
                if (senderWalletId < receiverWalletId) {
                    validateWallet(connection, senderWalletId, amount);
                    validateWallet(connection, receiverWalletId, null);
                } else {
                    validateWallet(connection, receiverWalletId, null);
                    validateWallet(connection, senderWalletId, amount);
                }

                // 3. Debit sender
                ps1.setBigDecimal(1, amount);
                ps1.setLong(2, senderWalletId);
                ps1.setBigDecimal(3, amount);

                int rowsAffected1 = ps1.executeUpdate();

                if (rowsAffected1 != 1) {
                    throw new TransferFailedException(
                        "Sender debit failed", null
                    );
                }

                // 4. Credit receiver
                ps2.setBigDecimal(1, amount);
                ps2.setLong(2, receiverWalletId);

                int rowsAffected2 = ps2.executeUpdate();

                if (rowsAffected2 != 1) {
                    throw new TransferFailedException(
                        "Receiver credit failed", null
                    );
                }

                // 5. Record transaction history
                ps3.setLong(1,senderWalletId);
                ps3.setLong(2, receiverWalletId);
                ps3.setBigDecimal(3, amount);

                int rowsAffected3=ps3.executeUpdate();

                if(rowsAffected3 != 1)
                {
                    throw new TransferFailedException(
                        "failed while adding to transaction table", null
                    );
                }
                //6. get transaction ID
                Long transactionId;
                try(ResultSet rs=ps3.getGeneratedKeys())
                {
                    if(rs.next())
                    {
                        transactionId=rs.getLong(1);
                    }
                    else{
                        throw new TransferFailedException(
                            "failed to retrive transaction ID",null);
                    }
                }
                //7.enter into ledger entries
                ps4.setLong(1,transactionId);
                ps4.setLong(2,receiverWalletId);
                ps4.setBigDecimal(3,amount);
                ps4.setLong(4,transactionId);
                ps4.setLong(5,senderWalletId);
                ps4.setBigDecimal(6,amount);

                int rowsAffected4 = ps4.executeUpdate();

                if (rowsAffected4 != 2) {
                    throw new TransferFailedException(
                        "Unable to add to ledger entries", null
                    );
                }
                // 6. Commit transaction
                connection.commit();

                System.out.println("Transfer successful");

            } catch (SQLException | RuntimeException e) {

                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    e.addSuppressed(rollbackException);
                }

                throw e;
            }

        } catch (SQLException e) {

            throw new TransferFailedException(
                "Database operation failed", e
            );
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