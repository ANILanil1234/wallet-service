package com.wallet;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

public class WalletDAO {
    public void createWallet(long userId)
    {
        String sql = "INSERT INTO wallets (user_id) VALUES (?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, userId);

            int rowsAffected = ps.executeUpdate();

            System.out.println("Rows inserted: " + rowsAffected);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void getWallets() {

        String sql = "select * from wallets";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {


            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                System.out.println("Wallet ID: " + rs.getLong("id"));
                System.out.println("User ID: " + rs.getLong("user_id"));
                System.out.println("Balance: " + rs.getBigDecimal("balance"));
                System.out.println("Currency: " + rs.getString("currency"));
                System.out.println("Status: " + rs.getString("status"));
                System.out.println("Version: " + rs.getLong("version"));
                System.out.println("----------------------");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public Wallets getWalletByUserId(long userId) {

            String sql = "SELECT * FROM wallets WHERE user_id = ?";
            Wallets wallet = null;

            try (Connection connection = DBConnection.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {

                ps.setLong(1, userId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        long id = rs.getLong("id");
                        long userid = rs.getLong("user_id");
                        BigDecimal balance = rs.getBigDecimal("balance");
                        String currency = rs.getString("currency");
                        String status = rs.getString("status");
                        long version = rs.getLong("version");

                        LocalDateTime createdAt =
                                rs.getObject("created_at", LocalDateTime.class);

                        LocalDateTime updatedAt =
                                rs.getObject("updated_at", LocalDateTime.class);

                        wallet = new Wallets(
                                id,
                                userid,
                                balance,
                                currency,
                                status,
                                version,
                                createdAt,
                                updatedAt
                        );
                    }
                }

            } catch (SQLException e) {
                e.printStackTrace();
            }

            return wallet;
        }

        //add balance
        public void addBalance(long userId, BigDecimal amount) {

            String sql = "UPDATE wallets SET balance = balance + ? WHERE user_id = ?";

            if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Amount must be greater than zero");
            }

            try (Connection connection = DBConnection.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {

                ps.setBigDecimal(1, amount);
                ps.setLong(2, userId);

                int rowsAffected = ps.executeUpdate();

                if (rowsAffected == 0) {
                    System.out.println("Wallet not found for user ID: " + userId);
                } else {
                    System.out.println("Balance updated successfully!");
                }

            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        //deduct balance
        public void deductBalance(long userId, BigDecimal amount) {

            if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Amount must be greater than zero");
            }

            String sql = """
                    UPDATE wallets
                    SET balance = balance - ?
                    WHERE user_id = ?
                    AND balance >= ?
                    AND status = 'ACTIVE'
                    """;

            try (Connection connection = DBConnection.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql)) {

                ps.setBigDecimal(1, amount);
                ps.setLong(2, userId);
                ps.setBigDecimal(3, amount);

                int rowsAffected = ps.executeUpdate();

                if (rowsAffected == 0) {
                    System.out.println("Insufficient balance, inactive wallet, or wallet not found.");
                } else {
                    System.out.println("Amount deducted successfully!");
                }

            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
}
