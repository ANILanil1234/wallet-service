
package com.wallet;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import io.github.cdimascio.dotenv.Dotenv;

public class DBConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/wallet_db";

    private static final String USER = "root";

    private static final Dotenv dotenv = Dotenv.load();

    public static Connection getConnection() throws SQLException {

        String password = dotenv.get("WALLET_DB_PASSWORD");

        if (password == null || password.isBlank()) {
            throw new IllegalStateException(
                    "Database password is missing from .env"
            );
        }

        return DriverManager.getConnection(URL, USER, password);
    }
}
