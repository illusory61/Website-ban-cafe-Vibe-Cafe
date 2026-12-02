package com.vibecafe.util;

public class PasswordHashGenerator {

    public static void main(String[] args) {

        String password = "VibeCafe@2026";

        String hashedPassword
                = PasswordUtil.hashPassword(password);

        System.out.println("Password: " + password);
        System.out.println("BCrypt Hash: " + hashedPassword);

        System.out.println(
                "Verify: "
                + PasswordUtil.checkPassword(password, hashedPassword)
        );
    }
}
