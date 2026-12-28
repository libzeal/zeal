package io.github.libzeal.zeal.report;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ReportTest {

    @Test
    void givenText_whenOf_thenTextObtained() {
        assertEquals("Mellon", Report.of("Mellon").text());
        assertEquals("Mellon", Report.of("Mellon").toString());
    }

    @Test
    void givenNullText_whenOf_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Report.of(null));
    }
}
