package com.wallet;

public class UserTest {

    public static void main(String[] args) {

        users user = new users(0, "anil", "anil@example.com");

        UserDAO dao = new UserDAO();

        dao.createUser(user);
    }
}