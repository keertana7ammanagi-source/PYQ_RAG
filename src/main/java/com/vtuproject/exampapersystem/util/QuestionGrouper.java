package com.vtuproject.exampapersystem.util;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public final class QuestionGrouper {

    private QuestionGrouper() { }

    /**
     * Groups questions with similar wording and sorts the groups, most frequent first.
     * Questions should be passed in a stable order (oldest paper first).
     */
    public static List<QuestionGroup> group(List<AnalysisQuestion> questions, double threshold) {
        List<List<String>> documents = new ArrayList<>();
        for (AnalysisQuestion question : questions) {
            documents.add(TextPreprocessor.tokenize(question.getText()));
        }
        List<Map<String, Double>> vectors = TfIdfVectorizer.vectorize(documents);

        List<QuestionGroup> groups = new ArrayList<>();
        List<Map<String, Double>> representativeVectors = new ArrayList<>();

        for (int i = 0; i < questions.size(); i++) {
            int bestGroup = -1;
            double bestScore = 0;
            for (int g = 0; g < groups.size(); g++) {
                double score = CosineSimilarity.between(vectors.get(i), representativeVectors.get(g));
                if (score >= threshold && score > bestScore) {
                    bestScore = score;
                    bestGroup = g;
                }
            }

            if (bestGroup >= 0) {
                groups.get(bestGroup).add(questions.get(i));
            } else {
                QuestionGroup group = new QuestionGroup();
                group.add(questions.get(i));
                groups.add(group);
                representativeVectors.add(vectors.get(i));
            }
        }

        // Sort: most papers first, then alphabetical so the order is always the same
        groups.sort(Comparator.comparingInt(QuestionGroup::getPaperCount).reversed()
                .thenComparing(group -> group.getRepresentative().getText()));
        return groups;
    }
}