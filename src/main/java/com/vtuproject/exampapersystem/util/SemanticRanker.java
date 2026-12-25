package com.vtuproject.exampapersystem.util;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public final class SemanticRanker {

    /** An item together with how similar it is to the question. */
    public record Scored<T>(T item, double score) { }

    private SemanticRanker() { }

    /**
     * Scores every item against the query and sorts the result, best first.
     * Items whose embedding has a different length than the query are skipped,
     * because they were made by a different model and cannot be compared.
     */
    public static <T> List<Scored<T>> scoreAll(float[] query, List<T> items, Function<T, float[]> vectorOf) {
        List<Scored<T>> scored = new ArrayList<>();
        for (T item : items) {
            float[] vector = vectorOf.apply(item);
            if (vector.length != query.length) {
                continue;
            }
            scored.add(new Scored<>(item, VectorSimilarity.cosine(query, vector)));
        }
        // Best first. The sort is stable, so equal scores keep their original order.
        scored.sort((a, b) -> Double.compare(b.score(), a.score()));
        return scored;
    }

    /** The best items from a list that is already sorted: at least minScore, and at most limit of them. */
    public static <T> List<Scored<T>> top(List<Scored<T>> sorted, double minScore, int limit) {
        List<Scored<T>> result = new ArrayList<>();
        for (Scored<T> entry : sorted) {
            if (entry.score() < minScore || result.size() >= limit) {
                break;
            }
            result.add(entry);
        }
        return result;
    }
}