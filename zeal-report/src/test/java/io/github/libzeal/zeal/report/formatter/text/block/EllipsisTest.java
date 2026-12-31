package io.github.libzeal.zeal.report.formatter.text.block;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EllipsisTest {

    @Test
    void givenText_whenKeptBefore_thenRoomLeftForEllipsis() {
        assertEquals("Frodo B", Ellipsis.keptBefore("Frodo Baggins", 10));
    }

    @Test
    void givenCutAfterSpace_whenKeptBefore_thenSpaceRemoved() {
        assertEquals("Frodo", Ellipsis.keptBefore("Frodo Baggins", 9));
    }
}
