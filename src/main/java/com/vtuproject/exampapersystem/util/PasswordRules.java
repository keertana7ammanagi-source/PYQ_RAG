package com.vtuproject.exampapersystem.util;

import java.nio.charset.StandardCharsets;

public final class PasswordRules {

    public static final int MIN_LENGTH = 8;

    // BCrypt only uses the first 72 bytes of a password, so longer ones are refused
    public static final int MAX_BYTES = 72;

    private PasswordRules() { }

    /** Returns a message telling what is wrong with the password, or null when it is acceptable. */
    public static String check(String password) {
        if (password == null || password.isEmpty()) {
            return "Please enter a password.";
        }
        if (password.length() < MIN_LENGTH) {
            return "The password must be at least " + MIN_LENGTH + " characters long.";
        }
        if (password.getBytes(StandardCharsets.UTF_8).length > MAX_BYTES) {
            return "The password is too long (maximum " + MAX_BYTES + " bytes, about " + MAX_BYTES + " letters).";
        }
        boolean hasLetter = false;
        boolean hasDigit = false;
        for (char c : password.toCharArray()) {
            if (Character.isLetter(c)) {
                hasLetter = true;
            }
            if (Character.isDigit(c)) {
                hasDigit = true;
            }
        }
        if (!hasLetter || !hasDigit) {
            return "The password must contain at least one letter and one number.";
        }
        return null;
    }
}