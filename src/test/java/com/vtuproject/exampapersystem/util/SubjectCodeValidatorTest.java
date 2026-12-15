package com.vtuproject.exampapersystem.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SubjectCodeValidatorTest {

    @Test
    void acceptsValidCodes() {
        assertTrue(SubjectCodeValidator.isValidFormat("18CS51"));
        assertTrue(SubjectCodeValidator.isValidFormat("21CSL55"));
        assertTrue(SubjectCodeValidator.isValidFormat("BCS401"));
        assertTrue(SubjectCodeValidator.isValidFormat("bcs405a"));
    }

    @Test
    void rejectsInvalidCodes() {
        assertFalse(SubjectCodeValidator.isValidFormat("HELLO"));
        assertFalse(SubjectCodeValidator.isValidFormat("123456"));
        assertFalse(SubjectCodeValidator.isValidFormat("BCS40"));
        assertFalse(SubjectCodeValidator.isValidFormat(""));
        assertFalse(SubjectCodeValidator.isValidFormat(null));
    }
}