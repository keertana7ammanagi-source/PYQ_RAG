package com.vtuproject.exampapersystem.util;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class TopicCounter {

    private TopicCounter() { }

    /**
     * Counts in how many papers each word and each two-word phrase appears.
     * @param questionTextsByPaper paper id -> the question texts of that paper
     */
    public static List<TopicCount> count(Map<Long, List<String>> questionTextsByPaper,
                                         int minPapers, int limit) {
        Map<String, Integer> paperCounts = new HashMap<>();

        for (List<String> texts : questionTextsByPaper.values()) {
            // HashSet: each topic is counted once per paper
            Set<String> termsInPaper = new HashSet<>();
            for (String text : texts) {
                List<String> tokens = TextPreprocessor.tokenize(text);
                termsInPaper.addAll(tokens);
                for (int i = 0; i + 1 < tokens.size(); i++) {
                    termsInPaper.add(tokens.get(i) + " " + tokens.get(i + 1));
                }
            }
            for (String term : termsInPaper) {
                paperCounts.merge(term, 1, Integer::sum);
            }
        }

        List<TopicCount> topics = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : paperCounts.entrySet()) {
            if (entry.getValue() >= minPapers) {
                topics.add(new TopicCount(entry.getKey(), entry.getValue()));
            }
        }

        topics.sort(Comparator.comparingInt(TopicCount::getPaperCount).reversed()
                .thenComparing(TopicCount::getTerm));

        return topics.size() > limit ? new ArrayList<>(topics.subList(0, limit)) : topics;
    }
}