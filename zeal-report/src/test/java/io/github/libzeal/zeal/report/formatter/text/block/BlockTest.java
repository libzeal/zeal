package io.github.libzeal.zeal.report.formatter.text.block;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BlockTest {

    @Test
    void givenWidthWithinLimits_whenWidth_thenUnchanged() {
        assertEquals(80, Block.width(80));
    }

    @Test
    void givenNarrowOrNegativeWidth_whenWidth_thenMinimum() {
        assertEquals(Block.MINIMUM_WIDTH, Block.width(1));
        assertEquals(Block.MINIMUM_WIDTH, Block.width(Integer.MIN_VALUE));
    }

    @Test
    void givenVeryLargeWidth_whenWidth_thenMaximum() {
        assertEquals(Block.MAXIMUM_WIDTH, Block.width(Integer.MAX_VALUE));
    }
}
