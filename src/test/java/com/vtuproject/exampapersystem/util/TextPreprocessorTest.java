package com.vtuproject.exampapersystem.util;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TextPreprocessorTest {

    @Test
    void removesCommandWordsAndKeepsTopicWords() {
        assertEquals(List.of("cyclic", "redundancy", "check", "crc"),
                TextPreprocessor.tokenize("Explain the Cyclic Redundancy Check (CRC) with an example."));
    }

    @Test
    void splitsOnSlashAndReducesPlurals() {
        assertEquals(List.of("tcp", "ip", "protocol", "layer"),
                TextPreprocessor.tokenize("Explain TCP/IP protocols and layers"));
    }

    @Test
    void stemsCommonPlurals() {
        assertEquals(List.of("address", "query", "device", "analysis", "process", "class"),
                TextPreprocessor.tokenize("addresses queries devices analysis process classes"));
    }

    @Test
    void dropsNumbersAndSingleLetters() {
        assertEquals(List.of("dataword", "divisor"),
                TextPreprocessor.tokenize("Dataword 1001 divisor 1011 and x"));
    }

    @Test
    void handlesNullAndEmptyText() {
        assertTrue(TextPreprocessor.tokenize(null).isEmpty());
        assertTrue(TextPreprocessor.tokenize("   ").isEmpty());
    }
}