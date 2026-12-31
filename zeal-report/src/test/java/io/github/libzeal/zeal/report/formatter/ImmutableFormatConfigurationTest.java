package io.github.libzeal.zeal.report.formatter;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ImmutableFormatConfigurationTest {

    // -------------------------------------------------------------------------
    // withColorOn
    // -------------------------------------------------------------------------

    @Test
    void givenColorOff_whenWithColorOn_thenColorOn() {
        assertTrue(new ImmutableFormatConfiguration(false).withColorOn().isColorOn());
    }

    // -------------------------------------------------------------------------
    // withColorOff
    // -------------------------------------------------------------------------

    @Test
    void givenColorOn_whenWithColorOff_thenColorOff() {
        assertFalse(new ImmutableFormatConfiguration(true).withColorOff().isColorOn());
    }
}
