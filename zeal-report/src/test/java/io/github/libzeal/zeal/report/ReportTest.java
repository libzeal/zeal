package io.github.libzeal.zeal.report;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ReportTest {

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    @Test
    void givenText_whenCreate_thenTextObtained() {
        assertEquals("Mellon", new Report("Mellon").text());
        assertEquals("Mellon", new Report("Mellon").toString());
    }

    @Test
    void givenNullText_whenCreate_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> new Report(null));
    }

    // -------------------------------------------------------------------------
    // equals
    // -------------------------------------------------------------------------

    @Test
    void givenSameText_whenEquals_thenEqual() {
        assertEquals(new Report("Mellon"), new Report("Mellon"));
        assertNotEquals(new Report("Mellon"), new Report("Balrog"));
    }
}
