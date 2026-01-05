package com.ginotamaca.projects.expensetracker;

import java.security.SecureRandom;
import java.util.Base64;

public class TestClass {

    public static void main(String[] args) {
        byte[] key = new byte[32]; // 256-bit
        new SecureRandom().nextBytes(key);
        String secret = Base64.getEncoder().encodeToString(key);
        System.out.println(secret);
    }

}
