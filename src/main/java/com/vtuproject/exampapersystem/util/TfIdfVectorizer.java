package com.vtuproject.exampapersystem.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

public final class TfIdfVectorizer {

    private TfIdfVectorizer() { }

    public static List<Map<String, Double>> vectorize(List<List<String>> documents) {
        int n = documents.size();

        // Document frequency: in how many questions does each word appear?
        // The HashSet makes sure a word is counted once per question.
        Map<String, Integer> documentFrequency = new HashMap<>();
        for (List<String> document : documents) {
            for (String term : new HashSet<>(document)) {
                documentFrequency.merge(term, 1, Integer::sum);
            }
        }

        List<Map<String, Double>> vectors = new ArrayList<>();
        for (List<String> document : documents) {
            Map<String, Integer> counts = new HashMap<>();
            for (String term : document) {
                counts.merge(term, 1, Integer::sum);
            }

            Map<String, Double> vector = new HashMap<>();
            double normSquared = 0;
            for (Map.Entry<String, Integer> entry : counts.entrySet()) {
                double tf = 1 + Math.log(entry.getValue());
                double idf = Math.log((1.0 + n) / (1.0 + documentFrequency.get(entry.getKey()))) + 1.0;
                double weight = tf * idf;
                vector.put(entry.getKey(), weight);
                normSquared += weight * weight;
            }

            // Scale the vector to length 1
            double norm = Math.sqrt(normSquared);
            if (norm > 0) {
                vector.replaceAll((term, weight) -> weight / norm);
            }
            vectors.add(vector);
        }
        return vectors;
    }
}