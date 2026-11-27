package com.compass.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TextBarTest {

    @Test
    void rendersHalf() {
        assertEquals("#####-----", TextBar.of(0.5, 10));
    }

    @Test
    void clampsBelowZero() {
        assertEquals("----------", TextBar.of(-1.0, 10));
    }

    @Test
    void clampsAboveOne() {
        assertEquals("##########", TextBar.of(2.0, 10));
    }

    @Test
    void formatsPercentages() {
        assertEquals("0%", TextBar.percent(0.0));
        assertEquals("42%", TextBar.percent(0.42));
        assertEquals("100%", TextBar.percent(1.0));
    }

    @Test
    void rejectsANonPositiveWidth() {
        assertThrows(IllegalArgumentException.class, () -> TextBar.of(0.5, 0));
    }
}
