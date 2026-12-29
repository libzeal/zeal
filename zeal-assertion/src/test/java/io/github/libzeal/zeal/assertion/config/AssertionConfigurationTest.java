package io.github.libzeal.zeal.assertion.config;

import io.github.libzeal.zeal.report.Formatter;
import io.github.libzeal.zeal.report.text.TextFormatter;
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

    @Test
    void givenUpdate_whenCurrent_thenChanged() {

        AssertionConfiguration.update(configuration -> configuration.withFormatter(FORMATTER));

        assertSame(FORMATTER, AssertionConfiguration.current().formatter());
    }

    @Test
    void whenDefaults_thenTextFormatterUsed() {
        assertInstanceOf(TextFormatter.class, AssertionConfiguration.defaults().formatter());
    }

    @Test
    void givenFormatter_whenWithFormatter_thenOnlyCopyIsChanged() {

        final AssertionConfiguration defaults = AssertionConfiguration.defaults();
        final AssertionConfiguration changed = defaults.withFormatter(FORMATTER);

        assertSame(FORMATTER, changed.formatter());
        assertNotSame(FORMATTER, defaults.formatter());
        assertSame(defaults, AssertionConfiguration.defaults());
    }

    @Test
    void givenNullFormatter_whenWithFormatter_thenExceptionThrown() {

        final AssertionConfiguration defaults = AssertionConfiguration.defaults();

        assertThrows(NullPointerException.class, () -> defaults.withFormatter(null));
    }

    @Test
    void givenChange_whenWithEvaluation_thenOnlyEvaluationIsChanged() {

        final AssertionConfiguration defaults = AssertionConfiguration.defaults();
        final AssertionConfiguration changed = defaults.withEvaluation(evaluation -> evaluation.withTimingOn());

        assertTrue(changed.evaluation().isTimingOn());
        assertSame(defaults.formatter(), changed.formatter());
        assertFalse(defaults.evaluation().isTimingOn());
    }

    @Test
    void givenChange_whenWithReport_thenOnlyReportIsChanged() {

        final AssertionConfiguration defaults = AssertionConfiguration.defaults().withFormatter(FORMATTER);
        final AssertionConfiguration changed = defaults.withReport(report -> report.withText(text -> text.withColorOn()));

        assertTrue(changed.report().text().isColorOn());
        assertSame(FORMATTER, changed.formatter());
        assertEquals(defaults.evaluation(), changed.evaluation());
        assertFalse(defaults.report().text().isColorOn());
    }

    @Test
    void givenReport_whenOtherSettingsChanged_thenReportKept() {

        final AssertionConfiguration colored = AssertionConfiguration.defaults().withReport(report -> report.withText(text -> text.withColorOn()));

        assertTrue(colored.withEvaluation(evaluation -> evaluation.withTimingOn()).report().text().isColorOn());
        assertTrue(colored.withFormatter(FORMATTER).report().text().isColorOn());
    }

    @Test
    void givenChangeThatReturnsNull_whenWithReport_thenExceptionThrown() {

        final AssertionConfiguration defaults = AssertionConfiguration.defaults();

        assertThrows(NullPointerException.class, () -> defaults.withReport(report -> null));
    }

    @Test
    void givenChangeThatReturnsNull_whenWithEvaluation_thenExceptionThrown() {

        final AssertionConfiguration defaults = AssertionConfiguration.defaults();

        assertThrows(NullPointerException.class, () -> defaults.withEvaluation(evaluation -> null));
    }
}
