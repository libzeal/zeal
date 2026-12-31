package io.github.libzeal.zeal.report.formatter.text;

import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;
import io.github.libzeal.zeal.report.FailedAssertion;
import io.github.libzeal.zeal.report.formatter.FormatConfiguration;
import io.github.libzeal.zeal.report.formatter.Formatter;
import org.junit.jupiter.api.Test;

import static io.github.libzeal.zeal.report.test.NamedExpressions.f;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MessageFormatterTest {

    private static final FormatConfiguration CONFIGURATION = FormatConfiguration.defaults().withColorOn();
    private static final Formatter FORMATTER = new MessageFormatter();
    private static final Evaluation EVALUATION = f("Gollum").evaluate(EvaluationConfiguration.defaults());

    // -------------------------------------------------------------------------
    // formatFailure
    // -------------------------------------------------------------------------

    @Test
    void whenFormatFailure_thenOnlyMessage() {
        assertEquals("Mellon\n", FORMATTER.formatFailure(FailedAssertion.of(EVALUATION, "Mellon\n"), CONFIGURATION).text());
        assertEquals("", FORMATTER.formatFailure(FailedAssertion.of(EVALUATION, null), CONFIGURATION).text());
    }

    // -------------------------------------------------------------------------
    // format
    // -------------------------------------------------------------------------

    @Test
    void whenFormat_thenEmpty() {
        assertEquals("", FORMATTER.format(EVALUATION, CONFIGURATION).text());
    }

    @Test
    void givenNull_whenFormat_thenExceptionThrown() {

        final FailedAssertion failure = FailedAssertion.of(EVALUATION, null);

        assertThrows(NullPointerException.class, () -> FORMATTER.format(null, CONFIGURATION));
        assertThrows(NullPointerException.class, () -> FORMATTER.format(EVALUATION, null));
        assertThrows(NullPointerException.class, () -> FORMATTER.formatFailure(null, CONFIGURATION));
        assertThrows(NullPointerException.class, () -> FORMATTER.formatFailure(failure, null));
    }
}
