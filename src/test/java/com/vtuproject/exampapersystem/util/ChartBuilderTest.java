package com.vtuproject.exampapersystem.util;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChartBuilderTest {

    private static AnalysisQuestion q(long id, long paperId, String text) {
        return new AnalysisQuestion(id, paperId, "2022 Jun/Jul", "1a", text, 10, 1);
    }

    @Test
    void chartDataJoinsLabelsAndValues() {
        ChartData data = new ChartData(List.of("a", "b"), List.of(3, 2));

        assertEquals("a||b", data.getLabelsText());
        assertEquals("3,2", data.getValuesText());
        assertFalse(data.isEmpty());
    }

    @Test
    void emptyChartDataReportsEmpty() {
        ChartData data = new ChartData(List.of(), List.of());

        assertTrue(data.isEmpty());
        assertEquals("", data.getLabelsText());
    }

    @Test
    void topicChartRespectsLimit() {
        List<TopicCount> topics = List.of(
                new TopicCount("tcp", 3), new TopicCount("ip", 3), new TopicCount("model", 2));

        ChartData data = ChartBuilder.topicChart(topics, 2);

        assertEquals("tcp||ip", data.getLabelsText());
        assertEquals("3,3", data.getValuesText());
    }

    @Test
    void repeatedChartUsesRankAndPaperCount() {
        List<AnalysisQuestion> questions = List.of(
                q(1, 1, "Explain the TCP/IP reference model with a neat diagram."),
                q(2, 2, "Describe TCP/IP reference model with diagram?"),
                q(3, 3, "With a neat sketch explain the TCP/IP reference model."),
                q(4, 1, "Explain Dijkstra algorithm to find the least cost tree with an example."),
                q(5, 3, "Show how to form the least cost tree using Dijkstra algorithm."),
                q(6, 1, "Explain TCP/IP reference model."));
        List<QuestionGroup> groups = QuestionGrouper.group(questions, 0.6);

        ChartData data = ChartBuilder.repeatedChart(groups, 8);

        assertEquals(List.of(
                "#1 Explain the TCP/IP reference model with a...",
                "#2 Explain Dijkstra algorithm to find the least..."), data.getLabels());
        assertEquals("3,2", data.getValuesText());
    }

    @Test
    void shortenCutsAtWordBoundary() {
        assertEquals("Short text", ChartBuilder.shorten("Short text"));
        assertEquals("Explain the TCP/IP reference model with a...",
                ChartBuilder.shorten("Explain the TCP/IP reference model with a neat diagram."));
        assertEquals("x".repeat(45) + "...", ChartBuilder.shorten("x".repeat(60)));
        assertEquals("", ChartBuilder.shorten(null));
    }
}