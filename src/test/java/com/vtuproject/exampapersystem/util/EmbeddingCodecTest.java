package com.vtuproject.exampapersystem.util;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EmbeddingCodecTest {

    @Test
    void roundTripKeepsEveryNumber() {
        float[] original = {0.5f, -1.25f, 3.0f, 0.0f};

        byte[] bytes = EmbeddingCodec.toBytes(original);

        assertEquals(16, bytes.length);
        assertArrayEquals(original, EmbeddingCodec.fromBytes(bytes), 0f);
    }

    @Test
    void usesLittleEndianLayout() {
        // 1.0f is 0x3F800000, stored least significant byte first
        assertArrayEquals(new byte[]{0x00, 0x00, (byte) 0x80, 0x3F}, EmbeddingCodec.toBytes(new float[]{1.0f}));
    }

    @Test
    void rejectsBytesThatAreNotWholeNumbers() {
        assertThrows(IllegalArgumentException.class, () -> EmbeddingCodec.fromBytes(new byte[5]));
    }

    @Test
    void convertsDoubleListToFloats() {
        assertArrayEquals(new float[]{0.25f, -0.5f}, EmbeddingCodec.toFloats(List.of(0.25, -0.5)), 0f);
    }
}