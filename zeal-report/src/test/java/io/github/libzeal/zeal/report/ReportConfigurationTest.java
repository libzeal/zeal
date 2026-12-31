package io.github.libzeal.zeal.report;

import io.github.libzeal.zeal.report.formatter.FormatConfiguration;
import io.github.libzeal.zeal.report.formatter.Formatter;
import io.github.libzeal.zeal.report.formatter.text.TextFormatter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReportConfigurationTest {

    private static final ReportConfiguration DEFAULTS = ReportConfiguration.defaults();
    private static final Formatter FORMATTER = new TextFormatter().withMaximumLineWidth(80);

    // -------------------------------------------------------------------------
    // defaults
    // -------------------------------------------------------------------------

    @Test
    void whenDefaults_thenTextWithoutColor() {
        assertEquals(new TextFormatter(), DEFAULTS.formatter());
        assertEquals(FormatConfiguration.defaults(), DEFAULTS.formatConfiguration());
        assertFalse(FormatConfiguration.defaults().isColorOn());
    }

    // -------------------------------------------------------------------------
    // withColorOn
    // -------------------------------------------------------------------------

    @Test
    void whenWithColorOn_thenOnlyCopyIsChanged() {
        assertTrue(DEFAULTS.withColorOn().formatConfiguration().isColorOn());
        assertFalse(DEFAULTS.formatConfiguration().isColorOn());
    }

    // -------------------------------------------------------------------------
    // withColorOff
    // -------------------------------------------------------------------------

    @Test
    void givenColorOn_whenWithColorOff_thenColorIsOff() {
        assertEquals(DEFAULTS, DEFAULTS.withColorOn().withColorOff());
        assertEquals(FormatConfiguration.defaults(), FormatConfiguration.defaults().withColorOn().withColorOff());
    }

    // -------------------------------------------------------------------------
    // Settings
    // -------------------------------------------------------------------------

    @Test
    void givenFormatterAndColor_whenChanged_thenOtherSettingKept() {

        final ReportConfiguration colorFirst = DEFAULTS.withColorOn().withFormatter(FORMATTER);
        final ReportConfiguration formatterFirst = DEFAULTS.withFormatter(FORMATTER).withColorOn();

        assertEquals(colorFirst, formatterFirst);
        assertSame(FORMATTER, colorFirst.formatter());
        assertTrue(colorFirst.formatConfiguration().isColorOn());
        assertSame(FORMATTER, colorFirst.withColorOff().formatter());
    }

    // -------------------------------------------------------------------------
    // withFormatter
    // -------------------------------------------------------------------------

    @Test
    void givenNull_whenWithFormatter_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> DEFAULTS.withFormatter(null));
    }
}
