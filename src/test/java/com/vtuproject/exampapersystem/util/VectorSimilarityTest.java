package com.vtuproject.exampapersystem.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class VectorSimilarityTest {

    @Test
    void identicalVectorsScoreOne() {
        assertEquals(1.0, VectorSimilarity.cosine(new float[]{1, 2, 3}, new float[]{1, 2, 3}), 1e-9);
    }

    @Test
    void sameDirectionScoresOneEvenWhenLengthsDiffer() {
        assertEquals(1.0, VectorSimilarity.cosine(new float[]{1, 2, 3}, new float[]{2, 4, 6}), 1e-9);
    }

    @Test
    void unrelatedVectorsScoreZero() {
        assertEquals(0.0, VectorSimilarity.cosine(new float[]{1, 0}, new float[]{0, 1}), 1e-9);
    }

    @Test
    void fortyFiveDegreesScoresOneOverRootTwo() {
        assertEquals(0.7071067811865475, VectorSimilarity.cosine(new float[]{1, 0}, new float[]{1, 1}), 1e-9);
    }

    @Test
    void oppositeVectorsScoreMinusOne() {
        assertEquals(-1.0, VectorSimilarity.cosine(new float[]{1, 0}, new float[]{-1, 0}), 1e-9);
    }

    @Test
    void zeroVectorScoresZeroInsteadOfDividingByZero() {
        assertEquals(0.0, VectorSimilarity.cosine(new float[]{0, 0}, new float[]{1, 1}), 1e-9);
    }

    @Test
    void differentLengthsAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> VectorSimilarity.cosine(new float[]{1, 0}, new float[]{1, 0, 0}));
    }
}