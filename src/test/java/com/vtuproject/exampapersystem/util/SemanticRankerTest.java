package com.vtuproject.exampapersystem.util;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SemanticRankerTest {

    private record Doc(String name, float[] vector) { }

    private static List<Doc> docs() {
        return List.of(
                new Doc("A", new float[]{1, 0}),        // same direction as the question: 1.0
                new Doc("B", new float[]{1, 1}),        // 0.707
                new Doc("C", new float[]{0, 1}),        // unrelated: 0.0
                new Doc("D", new float[]{-1, 0}),       // opposite: -1.0
                new Doc("E", new float[]{1, 0, 0}),     // different model (3 numbers): skipped
                new Doc("F", new float[]{2, 0}));       // also 1.0, comes after A
    }

    private static List<String> names(List<SemanticRanker.Scored<Doc>> list) {
        return list.stream().map(s -> s.item().name()).toList();
    }

    @Test
    void sortsBestFirstSkipsWrongSizeAndKeepsOrderOfTies() {
        List<SemanticRanker.Scored<Doc>> scored =
                SemanticRanker.scoreAll(new float[]{1, 0}, docs(), Doc::vector);

        assertEquals(List.of("A", "F", "B", "C", "D"), names(scored));
        assertEquals(1.0, scored.get(0).score(), 1e-9);
        assertEquals(0.7071067811865475, scored.get(2).score(), 1e-9);
    }

    @Test
    void topAppliesMinimumScoreAndLimit() {
        List<SemanticRanker.Scored<Doc>> scored =
                SemanticRanker.scoreAll(new float[]{1, 0}, docs(), Doc::vector);

        assertEquals(List.of("A", "F", "B"), names(SemanticRanker.top(scored, 0.5, 10)));
        assertEquals(List.of("A", "F"), names(SemanticRanker.top(scored, 0.5, 2)));
        assertEquals(List.of("A", "F"), names(SemanticRanker.top(scored, 0.99999, 10)));
        assertTrue(SemanticRanker.top(scored, 2.0, 10).isEmpty());
    }

    @Test
    void noItemsGivesNoResults() {
        List<SemanticRanker.Scored<Doc>> scored =
                SemanticRanker.scoreAll(new float[]{1, 0}, List.<Doc>of(), Doc::vector);

        assertTrue(scored.isEmpty());
        assertTrue(SemanticRanker.top(scored, 0.3, 5).isEmpty());
    }

    @Test
    void bestScoreIsKnownEvenWhenNothingPassesTheMinimum() {
        List<SemanticRanker.Scored<Doc>> scored = SemanticRanker.scoreAll(
                new float[]{0, 1}, List.of(new Doc("X", new float[]{1, 0.1f})), Doc::vector);

        assertEquals(1, scored.size());
        assertTrue(scored.get(0).score() < 0.3);
        assertTrue(SemanticRanker.top(scored, 0.3, 5).isEmpty());
    }
}