package com.wallet;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {
    public void createUser(users user) {

        String sql = "INSERT INTO users (name, email) VALUES (?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());

            int rowsAffected = ps.executeUpdate();

            System.out.println("Rows inserted: " + rowsAffected);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
     public void getUsers() {

        String sql = "select * from users";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {


            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
            int id = rs.getInt("id");
            String name = rs.getString("name");
            String email = rs.getString("email");

            System.out.println(id + " | " + name + " | " + email);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    //
    public long getUserIdByName(String name)
    {
        String sql = "select id from users where name = ?";
        long userid=-1;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1,name);
                try (ResultSet rs = ps.executeQuery()) {
                // 3. Move the cursor to the first row of results
                if (rs.next()) {
                    userid = rs.getLong("id");
                }
               }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return userid;
    }
}
