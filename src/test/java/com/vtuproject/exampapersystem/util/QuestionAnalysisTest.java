package com.vtuproject.exampapersystem.util;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QuestionAnalysisTest {

    private static AnalysisQuestion q(long id, long paperId, String text) {
        return new AnalysisQuestion(id, paperId, "2022 Jun/Jul", "1a", text, 10, 1);
    }

    private static List<AnalysisQuestion> sampleQuestions() {
        return List.of(
                q(1, 1, "Explain the TCP/IP reference model with a neat diagram."),
                q(2, 2, "Describe TCP/IP reference model with diagram?"),
                q(3, 3, "With a neat sketch explain the TCP/IP reference model."),
                q(4, 1, "Explain Dijkstra algorithm to find the least cost tree with an example."),
                q(5, 3, "Show how to form the least cost tree using Dijkstra algorithm."),
                q(6, 1, "Explain TCP/IP reference model."));
    }

    @Test
    void tfIdfAndCosineSimilarity() {
        List<List<String>> documents = List.of(
                List.of("tcp", "ip", "protocol", "layer"),
                List.of("tcp", "ip", "layer", "model"),
                List.of("cyclic", "redundancy", "check"));
        List<Map<String, Double>> vectors = TfIdfVectorizer.vectorize(documents);

        double similar = CosineSimilarity.between(vectors.get(0), vectors.get(1));
        assertTrue(similar > 0.55 && similar < 0.75, "similarity was " + similar);

        assertEquals(0.0, CosineSimilarity.between(vectors.get(0), vectors.get(2)), 1e-9);
        assertEquals(1.0, CosineSimilarity.between(vectors.get(0), vectors.get(0)), 1e-9);
        assertEquals(0.0, CosineSimilarity.between(new HashMap<>(), vectors.get(0)), 1e-9);
    }

    @Test
    void rareWordsWeighMoreThanCommonWords() {
        List<List<String>> documents = List.of(
                List.of("tcp", "ip", "protocol", "layer"),
                List.of("tcp", "ip", "layer", "model"),
                List.of("cyclic", "redundancy", "check"));
        List<Map<String, Double>> vectors = TfIdfVectorizer.vectorize(documents);

        // "protocol" is in 1 question, "tcp" is in 2
        assertTrue(vectors.get(0).get("protocol") > vectors.get(0).get("tcp"));
    }

    @Test
    void groupsSimilarQuestionsAndCountsDistinctPapers() {
        List<QuestionGroup> groups = QuestionGrouper.group(sampleQuestions(), 0.6);

        assertEquals(2, groups.size());

        QuestionGroup tcp = groups.get(0);
        assertEquals(4, tcp.getMembers().size());      // questions 1, 2, 3 and 6
        assertEquals(3, tcp.getPaperCount());          // but only 3 papers: question 6 is in paper 1 again
        assertEquals(1L, tcp.getRepresentative().getQuestionId());

        QuestionGroup dijkstra = groups.get(1);
        assertEquals(2, dijkstra.getMembers().size());
        assertEquals(2, dijkstra.getPaperCount());
    }

    @Test
    void higherThresholdSplitsLooselySimilarQuestions() {
        List<QuestionGroup> groups = QuestionGrouper.group(sampleQuestions(), 0.9);

        assertEquals(3, groups.size());                // TCP/IP group, and the two Dijkstra questions apart
        assertEquals(3, groups.get(0).getPaperCount());
    }

    @Test
    void emptyInputGivesNoGroups() {
        assertTrue(QuestionGrouper.group(List.of(), 0.6).isEmpty());
    }

    @Test
    void topicsAreCountedOncePerPaper() {
        Map<Long, List<String>> textsByPaper = Map.of(
                1L, List.of("Explain the TCP/IP reference model.", "What is DHCP?"),
                2L, List.of("Describe TCP/IP reference model with diagram.", "Explain ALOHA"),
                3L, List.of("TCP/IP layers"));

        List<TopicCount> topics = TopicCounter.count(textsByPaper, 2, 20);

        assertEquals(7, topics.size());
        assertEquals("ip", topics.get(0).getTerm());
        assertEquals(3, topics.get(0).getPaperCount());
        assertEquals("tcp", topics.get(1).getTerm());
        assertEquals("tcp ip", topics.get(2).getTerm());
        assertEquals("reference model", topics.get(6).getTerm());
        assertEquals(2, topics.get(6).getPaperCount());
    }
}