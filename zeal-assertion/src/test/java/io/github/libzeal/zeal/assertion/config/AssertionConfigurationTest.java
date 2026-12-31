package io.github.libzeal.zeal.assertion.config;

import io.github.libzeal.zeal.report.formatter.Formatter;
import io.github.libzeal.zeal.report.formatter.text.TextFormatter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AssertionConfigurationTest {

    private static final Formatter FORMATTER = new FixedFormatter("Mellon");

    @AfterEach
    void tearDown() {
        AssertionConfiguration.update(configuration -> AssertionConfiguration.defaults());
    }

    // -------------------------------------------------------------------------
    // current
    // -------------------------------------------------------------------------

    @Test
    void givenUpdate_whenCurrent_thenChanged() {

        AssertionConfiguration.update(configuration -> configuration.withExceptionReport(report -> report.withFormatter(FORMATTER)));

        assertSame(FORMATTER, AssertionConfiguration.current().exceptionReport().formatter());
    }

    // -------------------------------------------------------------------------
    // defaults
    // -------------------------------------------------------------------------

    @Test
    void whenDefaults_thenTextFormatterUsed() {
        assertInstanceOf(TextFormatter.class, AssertionConfiguration.defaults().exceptionReport().formatter());
    }

    // -------------------------------------------------------------------------
    // withFormatter
    // -------------------------------------------------------------------------

    @Test
    void givenFormatter_whenWithFormatter_thenOnlyCopyIsChanged() {

        final AssertionConfiguration defaults = AssertionConfiguration.defaults();
        final AssertionConfiguration changed = defaults.withExceptionReport(report -> report.withFormatter(FORMATTER));

        assertSame(FORMATTER, changed.exceptionReport().formatter());
        assertNotSame(FORMATTER, defaults.exceptionReport().formatter());
        assertSame(defaults, AssertionConfiguration.defaults());
    }

    @Test
    void givenNullFormatter_whenWithFormatter_thenExceptionThrown() {

        final AssertionConfiguration defaults = AssertionConfiguration.defaults();

        assertThrows(NullPointerException.class, () -> defaults.withExceptionReport(report -> report.withFormatter(null)));
    }

    // -------------------------------------------------------------------------
    // withEvaluation
    // -------------------------------------------------------------------------

    @Test
    void givenChange_whenWithEvaluation_thenOnlyEvaluationIsChanged() {

        final AssertionConfiguration defaults = AssertionConfiguration.defaults();
        final AssertionConfiguration changed = defaults.withEvaluation(evaluation -> evaluation.withTimingOn());

        assertTrue(changed.evaluation().isTimingOn());
        assertSame(defaults.exceptionReport().formatter(), changed.exceptionReport().formatter());
        assertFalse(defaults.evaluation().isTimingOn());
    }

    @Test
    void givenChangeThatReturnsNull_whenWithEvaluation_thenExceptionThrown() {

        final AssertionConfiguration defaults = AssertionConfiguration.defaults();

        assertThrows(NullPointerException.class, () -> defaults.withEvaluation(evaluation -> null));
    }

    // -------------------------------------------------------------------------
    // withExceptionReport
    // -------------------------------------------------------------------------

    @Test
    void givenChange_whenWithExceptionReport_thenOnlyExceptionReportIsChanged() {

        final AssertionConfiguration defaults = AssertionConfiguration.defaults()
                .withExceptionReport(report -> report.withFormatter(FORMATTER));
        final AssertionConfiguration changed = defaults.withExceptionReport(report -> report.withColorOn());

        assertTrue(changed.exceptionReport().formatConfiguration().isColorOn());
        assertSame(FORMATTER, changed.exceptionReport().formatter());
        assertEquals(defaults.evaluation(), changed.evaluation());
        assertFalse(defaults.exceptionReport().formatConfiguration().isColorOn());
    }

    @Test
    void givenChangeThatReturnsNull_whenWithExceptionReport_thenExceptionThrown() {

        final AssertionConfiguration defaults = AssertionConfiguration.defaults();

        assertThrows(NullPointerException.class, () -> defaults.withExceptionReport(report -> null));
    }

    // -------------------------------------------------------------------------
    // Settings
    // -------------------------------------------------------------------------

    @Test
    void givenExceptionReport_whenOtherSettingsChanged_thenExceptionReportKept() {

        final AssertionConfiguration colored = AssertionConfiguration.defaults().withExceptionReport(report -> report.withColorOn());

        assertTrue(colored.withEvaluation(evaluation -> evaluation.withTimingOn()).exceptionReport().formatConfiguration().isColorOn());
        assertTrue(colored
                .withExceptionReport(report -> report.withFormatter(FORMATTER))
                .exceptionReport().formatConfiguration().isColorOn());
    }
}
