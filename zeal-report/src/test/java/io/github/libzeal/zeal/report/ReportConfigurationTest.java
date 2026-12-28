package io.github.libzeal.zeal.report;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReportConfigurationTest {

    private static final TextReportConfiguration TEXT = TextReportConfiguration.defaults();

    @Test
    void whenDefaults_thenDefaultValues() {
        assertFalse(TEXT.isColorOn());
        assertEquals(120, TEXT.maximumLineWidth());
        assertEquals(TEXT, ReportConfiguration.defaults().text());
    }

    @Test
    void whenWithText_thenOnlyCopyIsChanged() {

        final ReportConfiguration defaults = ReportConfiguration.defaults();

        assertTrue(defaults.withText(text -> text.withColorOn()).text().isColorOn());
        assertFalse(defaults.text().isColorOn());
    }

    @Test
    void givenSeveralChanges_whenWithText_thenAppliedToCurrentSettings() {

        final TextReportConfiguration changed = ReportConfiguration.defaults()
                .withText(text -> text.withColorOn())
                .withText(text -> text.withMaximumLineWidth(80))
                .text();

        assertTrue(changed.isColorOn());
        assertEquals(80, changed.maximumLineWidth());
    }

    @Test
    void givenChangeThatReturnsNull_whenWithText_thenExceptionThrown() {

        final ReportConfiguration defaults = ReportConfiguration.defaults();

        assertThrows(NullPointerException.class, () -> defaults.withText(text -> null));
    }

    @Test
    void whenWithColor_thenLineWidthKept() {

        final TextReportConfiguration narrow = TEXT.withMaximumLineWidth(80);

        assertEquals(80, narrow.withColorOn().maximumLineWidth());
        assertEquals(narrow, narrow.withColorOn().withColorOff());
    }

    @ParameterizedTest
    @ValueSource(ints = { 0, -1, Integer.MIN_VALUE })
    void givenWidthLessThanOne_whenWithMaximumLineWidth_thenExceptionThrown(final int width) {
        assertThrows(IllegalArgumentException.class, () -> TEXT.withMaximumLineWidth(width));
    }
}
