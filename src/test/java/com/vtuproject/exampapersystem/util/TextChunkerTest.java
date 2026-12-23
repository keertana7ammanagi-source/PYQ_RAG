package com.vtuproject.exampapersystem.util;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TextChunkerTest {

    // "w1 w2 ... w10" on page 1 and "w11 ... w20" on page 2
    private static List<PageText> twentyWords() {
        StringBuilder first = new StringBuilder();
        StringBuilder second = new StringBuilder();
        for (int i = 1; i <= 10; i++) {
            first.append("w").append(i).append(' ');
        }
        for (int i = 11; i <= 20; i++) {
            second.append("w").append(i).append(' ');
        }
        return List.of(new PageText(1, first.toString()), new PageText(2, second.toString()));
    }

    @Test
    void slidesWindowWithOverlapAndTracksPages() {
        List<TextChunk> chunks = TextChunker.chunk(twentyWords(), 8, 2);

        assertEquals(3, chunks.size());

        assertEquals(0, chunks.get(0).chunkIndex());
        assertEquals("w1 w2 w3 w4 w5 w6 w7 w8", chunks.get(0).text());
        assertEquals(1, chunks.get(0).pageStart());
        assertEquals(1, chunks.get(0).pageEnd());
        assertEquals(8, chunks.get(0).wordCount());

        // starts 2 words before the end of the previous chunk, and crosses from page 1 to page 2
        assertEquals("w7 w8 w9 w10 w11 w12 w13 w14", chunks.get(1).text());
        assertEquals(1, chunks.get(1).pageStart());
        assertEquals(2, chunks.get(1).pageEnd());

        assertEquals("w13 w14 w15 w16 w17 w18 w19 w20", chunks.get(2).text());
        assertEquals(2, chunks.get(2).pageStart());
        assertEquals(2, chunks.get(2).pageEnd());
        assertEquals(2, chunks.get(2).chunkIndex());
    }

    @Test
    void shortTextGivesOneChunk() {
        List<TextChunk> chunks = TextChunker.chunk(List.of(new PageText(4, "just a few words")), 150, 30);

        assertEquals(1, chunks.size());
        assertEquals("just a few words", chunks.get(0).text());
        assertEquals(4, chunks.get(0).wordCount());
        assertEquals(4, chunks.get(0).pageStart());
    }

    @Test
    void blankTextGivesNoChunks() {
        assertTrue(TextChunker.chunk(List.of(new PageText(1, "  \n  "), new PageText(2, "")), 150, 30).isEmpty());
        assertTrue(TextChunker.chunk(new ArrayList<>(), 150, 30).isEmpty());
    }

    @Test
    void doesNotCreateATinyLastChunk() {
        List<TextChunk> chunks = TextChunker.chunk(List.of(new PageText(1, "a b c d e f g h i")), 8, 2);

        assertEquals(1, chunks.size());          // the 9th word joins the first chunk
        assertEquals(9, chunks.get(0).wordCount());
    }

    @Test
    void joinsHyphenatedWordsAndDropsPageNumbers() {
        List<TextChunk> chunks = TextChunker.chunk(
                List.of(new PageText(1, "Network pro-\ntocols are\n12\nPage 3 of 10\nuseful")), 150, 30);

        assertEquals(1, chunks.size());
        assertEquals("Network protocols are useful", chunks.get(0).text());
    }

    @Test
    void rejectsBadSizes() {
        assertThrows(IllegalArgumentException.class, () -> TextChunker.chunk(twentyWords(), 0, 0));
        assertThrows(IllegalArgumentException.class, () -> TextChunker.chunk(twentyWords(), 10, 10));
        assertThrows(IllegalArgumentException.class, () -> TextChunker.chunk(twentyWords(), 10, -1));
    }
}