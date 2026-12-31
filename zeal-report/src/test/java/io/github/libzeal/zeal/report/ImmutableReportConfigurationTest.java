package io.github.libzeal.zeal.report;

import io.github.libzeal.zeal.report.formatter.FormatConfiguration;
import io.github.libzeal.zeal.report.formatter.Formatter;
import io.github.libzeal.zeal.report.formatter.text.CompactFormatter;
import io.github.libzeal.zeal.report.formatter.text.TextFormatter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ImmutableReportConfigurationTest {

    private static final ReportConfiguration DEFAULTS = ImmutableReportConfiguration.DEFAULTS;
    private static final Formatter FORMATTER = new CompactFormatter();

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    @Test
    void givenNullFormatConfiguration_whenConstruct_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> new ImmutableReportConfiguration(FORMATTER, null));
    }

    // -------------------------------------------------------------------------
    // formatter
    // -------------------------------------------------------------------------

    @Test
    void givenNoCustomFormatter_whenFormatter_thenTextFormatter() {
        assertInstanceOf(TextFormatter.class, DEFAULTS.formatter());
    }

    @Test
    void givenCustomFormatter_whenFormatter_thenCustomFormatter() {
        assertSame(FORMATTER, new ImmutableReportConfiguration(FORMATTER, FormatConfiguration.defaults()).formatter());
    }

    // -------------------------------------------------------------------------
    // withFormatter
    // -------------------------------------------------------------------------

    @Test
    void givenNullFormatter_whenWithFormatter_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> DEFAULTS.withFormatter(null));
    }

    @Test
    void givenFormatter_whenWithFormatter_thenOnlyFormatterChanged() {
        assertEquals(
                new ImmutableReportConfiguration(FORMATTER, FormatConfiguration.defaults()),
                DEFAULTS.withFormatter(FORMATTER)
        );
    }

    // -------------------------------------------------------------------------
    // withColorOn
    // -------------------------------------------------------------------------

    @Test
    void givenFormatter_whenWithColorOn_thenOnlyColorChanged() {
        assertEquals(
                new ImmutableReportConfiguration(FORMATTER, FormatConfiguration.defaults().withColorOn()),
                DEFAULTS.withFormatter(FORMATTER).withColorOn()
        );
    }

    // -------------------------------------------------------------------------
    // withColorOff
    // -------------------------------------------------------------------------

    @Test
    void givenColorOn_whenWithColorOff_thenColorOff() {
        assertEquals(DEFAULTS, DEFAULTS.withColorOn().withColorOff());
    }
}
