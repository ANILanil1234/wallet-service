
package com.wallet;

import java.sql.Connection;

public class DBConnectionTest {

    public static void main(String[] args) {

        try (Connection connection =
                 DBConnection.getConnection()) {

            System.out.println(
                "MySQL connection successful!"
            );


        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
