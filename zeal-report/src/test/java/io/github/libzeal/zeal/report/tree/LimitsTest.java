package io.github.libzeal.zeal.report.tree;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LimitsTest {

    @Test
    void givenValueAtMinimum_whenRequireAtLeast_thenValueReturned() {
        assertEquals(1, Limits.requireAtLeast(1, 1, "number of rings"));
    }

    @Test
    void givenValueBelowMinimum_whenRequireAtLeast_thenExceptionThrown() {

        final IllegalArgumentException thrown = assertThrows(
                IllegalArgumentException.class,
                () -> Limits.requireAtLeast(1, 0, "number of rings")
        );

        assertEquals("The number of rings must be at least 1, but was 0", thrown.getMessage());
    }
}
