package com.vtuproject.exampapersystem.util;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class TextPreprocessor {

    // A HashSet makes "is this a stop word?" a fast lookup
    private static final Set<String> STOP_WORDS = new HashSet<>(List.of(
            // common English words
            "a", "an", "the", "of", "in", "on", "at", "to", "for", "from", "by", "with", "without",
            "and", "or", "is", "are", "was", "were", "be", "been", "being", "this", "that", "these",
            "those", "it", "its", "as", "into", "using", "use", "used", "give", "given", "any", "all",
            "each", "their", "there", "then", "than", "also", "can", "could", "should", "would", "may",
            "might", "will", "shall", "do", "does", "did", "has", "have", "had", "if", "else", "not",
            "no", "such", "which", "who", "whom", "whose", "what", "why", "how", "when", "where",
            "while", "about", "between", "among", "over", "under", "per", "via", "etc", "eg", "ie",
            "one", "two", "three", "four", "five", "various", "different", "following", "both",
            "other", "some", "more", "most", "only", "same", "so", "but", "we", "you", "your", "our", "us",
            // words that tell the student what to do (they say nothing about the topic)
            "explain", "describe", "discuss", "define", "write", "briefly", "detail", "details",
            "example", "examples", "neat", "diagram", "diagrams", "sketch", "sketches", "suitable",
            "appropriate", "short", "note", "notes", "compare", "contrast", "differentiate",
            "distinguish", "illustrate", "elucidate", "mention", "enumerate", "show", "justify"
    ));

    private TextPreprocessor() { }

    public static List<String> tokenize(String text) {
        List<String> tokens = new ArrayList<>();
        if (text == null) {
            return tokens;
        }
        for (String word : text.toLowerCase().split("[^a-z0-9]+")) {
            if (word.length() < 2 || isNumber(word) || STOP_WORDS.contains(word)) {
                continue;
            }
            String stem = stem(word);
            if (stem.length() >= 2 && !STOP_WORDS.contains(stem)) {
                tokens.add(stem);
            }
        }
        return tokens;
    }

    // Very light plural trimming so "protocols" and "protocol" match.
    // It is not a full stemmer, so a few word pairs (e.g. "switches"/"switch") will still not match.
    static String stem(String word) {
        if (word.length() > 4 && word.endsWith("ies")) {
            return word.substring(0, word.length() - 3) + "y";      // queries -> query
        }
        if (word.length() > 5 && word.endsWith("sses")) {
            return word.substring(0, word.length() - 2);            // addresses -> address
        }
        if (word.length() > 3 && word.endsWith("s")
                && !word.endsWith("ss") && !word.endsWith("us") && !word.endsWith("is")) {
            return word.substring(0, word.length() - 1);            // protocols -> protocol
        }
        return word;
    }

    private static boolean isNumber(String word) {
        for (int i = 0; i < word.length(); i++) {
            if (!Character.isDigit(word.charAt(i))) {
                return false;
            }
        }
        return true;
    }
}