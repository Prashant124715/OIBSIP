package com.oibsip.reservation.util;

import at.favre.lib.crypto.bcrypt.BCrypt;

public final class PasswordHasher {

    private static final int COST = 12;

    private PasswordHasher() {
    }

    public static String hash(String plainTextPassword) {
        if (plainTextPassword == null) {
            throw new IllegalArgumentException("Password must not be null");
        }
        char[] password = plainTextPassword.toCharArray();
        try {
            return hash(password);
        } finally {
            java.util.Arrays.fill(password, '\0');
        }
    }

    public static boolean matches(String plainTextPassword, String passwordHash) {
        if (plainTextPassword == null) {
            return false;
        }
        char[] password = plainTextPassword.toCharArray();
        try {
            return matches(password, passwordHash);
        } finally {
            java.util.Arrays.fill(password, '\0');
        }
    }

    public static String hash(char[] password) {
        if (password == null || password.length == 0) {
            throw new IllegalArgumentException("Password must not be blank");
        }
        return BCrypt.withDefaults().hashToString(COST, password);
    }

    public static boolean matches(char[] password, String passwordHash) {
        if (password == null || password.length == 0 || passwordHash == null || passwordHash.isBlank()) {
            return false;
        }
        try {
            return BCrypt.verifyer().verify(password, passwordHash).verified;
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }
}
