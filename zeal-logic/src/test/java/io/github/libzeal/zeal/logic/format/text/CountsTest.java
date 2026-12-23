package io.github.libzeal.zeal.logic.format.text;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CountsTest {

    @Test
    void givenSmallCounts_whenSum_thenAdded() {
        assertEquals(5, Counts.sum(2, 3));
    }

    @Test
    void givenCountsAddingPastMaximum_whenSum_thenMaximum() {
        assertEquals(Integer.MAX_VALUE, Counts.sum(Integer.MAX_VALUE, 1));
        assertEquals(Integer.MAX_VALUE, Counts.sum(Integer.MAX_VALUE, Integer.MAX_VALUE));
    }
}
