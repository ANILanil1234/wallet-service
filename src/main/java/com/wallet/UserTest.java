package com.wallet;

public class UserTest {

    public static void main(String[] args) {

        //users user = new users(0, "sunil", "sunil@example.com");

        UserDAO dao = new UserDAO();

        //dao.createUser(user);
        dao.getUsers();
    }
}