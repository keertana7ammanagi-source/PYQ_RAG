package com.vtuproject.exampapersystem.util;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public final class TextChunker {

    // "pro-" at the end of a line followed by "tocols": join the word back together
    private static final Pattern HYPHEN_BREAK = Pattern.compile("(?<=\\w)-[ \\t]*\\R[ \\t]*(?=[a-z])");

    // A line that holds only a page number: "12", "Page 3", "Page 01 of 02"
    private static final Pattern PAGE_NUMBER_LINE = Pattern.compile(
            "^(page\\s*)?\\d{1,3}(\\s*of\\s*\\d{1,3})?$", Pattern.CASE_INSENSITIVE);

    private record Word(String text, int page) { }

    private TextChunker() { }

    /**
     * Splits the pages into overlapping chunks of about chunkWords words.
     * Consecutive chunks share overlapWords words, so a sentence cut at a boundary
     * still appears whole in one of the two chunks.
     */
    public static List<TextChunk> chunk(List<PageText> pages, int chunkWords, int overlapWords) {
        if (chunkWords < 1) {
            throw new IllegalArgumentException("chunkWords must be at least 1");
        }
        if (overlapWords < 0 || overlapWords >= chunkWords) {
            throw new IllegalArgumentException("overlapWords must be 0 or more, and smaller than chunkWords");
        }

        List<Word> words = new ArrayList<>();
        for (PageText page : pages) {
            String cleaned = cleanPage(page.text());
            if (cleaned.isEmpty()) {
                continue;
            }
            for (String word : cleaned.split("\\s+")) {
                words.add(new Word(word, page.pageNumber()));
            }
        }

        List<TextChunk> chunks = new ArrayList<>();
        int step = chunkWords - overlapWords;
        int index = 0;

        for (int start = 0; start < words.size(); start += step) {
            int end = Math.min(start + chunkWords, words.size());
            // A tiny tail would only repeat the overlap, so let this chunk run to the end instead
            if (words.size() - end < overlapWords) {
                end = words.size();
            }

            StringBuilder text = new StringBuilder();
            for (int i = start; i < end; i++) {
                if (i > start) {
                    text.append(' ');
                }
                text.append(words.get(i).text());
            }
            chunks.add(new TextChunk(index++, words.get(start).page(), words.get(end - 1).page(),
                    text.toString(), end - start));

            if (end == words.size()) {
                break;
            }
        }
        return chunks;
    }

    private static String cleanPage(String raw) {
        if (raw == null) {
            return "";
        }
        String joined = HYPHEN_BREAK.matcher(raw).replaceAll("");
        StringBuilder cleaned = new StringBuilder();
        for (String line : joined.split("\\R")) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || PAGE_NUMBER_LINE.matcher(trimmed).matches()) {
                continue;
            }
            cleaned.append(trimmed).append(' ');
        }
        return cleaned.toString().trim();
    }
}