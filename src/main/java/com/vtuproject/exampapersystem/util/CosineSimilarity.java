package com.vtuproject.exampapersystem.util;

import java.util.Map;

public final class CosineSimilarity {

    private CosineSimilarity() { }

    /** 1.0 = same words and weights, 0.0 = no words in common. */
    public static double between(Map<String, Double> a, Map<String, Double> b) {
        if (a.isEmpty() || b.isEmpty()) {
            return 0;
        }
        Map<String, Double> smaller = (a.size() <= b.size()) ? a : b;
        Map<String, Double> larger = (smaller == a) ? b : a;

        double dot = 0;
        for (Map.Entry<String, Double> entry : smaller.entrySet()) {
            Double other = larger.get(entry.getKey());
            if (other != null) {
                dot += entry.getValue() * other;
            }
        }

        double normA = length(a);
        double normB = length(b);
        if (normA == 0 || normB == 0) {
            return 0;
        }
        return dot / (normA * normB);
    }

    private static double length(Map<String, Double> vector) {
        double sum = 0;
        for (double value : vector.values()) {
            sum += value * value;
        }
        return Math.sqrt(sum);
    }
}