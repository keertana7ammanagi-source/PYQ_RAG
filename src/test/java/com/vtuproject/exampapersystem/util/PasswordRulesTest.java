package com.vtuproject.exampapersystem.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PasswordRulesTest {

    @Test
    void acceptsLettersAndNumbersOfEnoughLength() {
        assertNull(PasswordRules.check("abcd1234"));
        assertNull(PasswordRules.check("Winter2026!"));
    }

    @Test
    void rejectsEmptyAndMissingPasswords() {
        assertEquals("Please enter a password.", PasswordRules.check(null));
        assertEquals("Please enter a password.", PasswordRules.check(""));
    }

    @Test
    void rejectsShortPasswords() {
        assertEquals("The password must be at least 8 characters long.", PasswordRules.check("short1"));
    }

    @Test
    void needsBothALetterAndANumber() {
        String expected = "The password must contain at least one letter and one number.";

        assertEquals(expected, PasswordRules.check("abcdefgh"));
        assertEquals(expected, PasswordRules.check("12345678"));
        assertEquals(expected, PasswordRules.check("        "));
    }

    @Test
    void acceptsExactly72BytesButNotMore() {
        String ok = "a1" + "b".repeat(70);       // 72 bytes
        String tooLong = "a1" + "b".repeat(71);   // 73 bytes

        assertNull(PasswordRules.check(ok));
        assertEquals("The password is too long (maximum 72 bytes, about 72 letters).", PasswordRules.check(tooLong));
    }

    @Test
    void countsBytesNotCharacters() {
        // 38 characters, but each "é" takes 2 bytes, so 2 + 72 = 74 bytes
        String accented = "a1" + "\u00e9".repeat(36);

        assertEquals("The password is too long (maximum 72 bytes, about 72 letters).", PasswordRules.check(accented));
    }
}