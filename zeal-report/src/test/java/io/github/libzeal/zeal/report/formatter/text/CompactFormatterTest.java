package io.github.libzeal.zeal.report.formatter.text;

import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;
import io.github.libzeal.zeal.report.FailedAssertion;
import io.github.libzeal.zeal.report.formatter.FormatConfiguration;
import io.github.libzeal.zeal.report.formatter.Formatter;
import org.junit.jupiter.api.Test;

import static io.github.libzeal.zeal.report.test.NamedExpressions.*;
import static org.junit.jupiter.api.Assertions.*;

class CompactFormatterTest {

    private static final FormatConfiguration CONFIGURATION = FormatConfiguration.defaults();
    private static final Formatter FORMATTER = new CompactFormatter();
    private static final Evaluation FAILING = and("AND", t("Frodo"), f("Gollum"))
            .evaluate(EvaluationConfiguration.defaults());
    private static final String SUMMARY = "Gollum failed: expected true, actual false";

    // -------------------------------------------------------------------------
    // format
    // -------------------------------------------------------------------------

    @Test
    void givenEvaluation_whenFormat_thenOnlySummary() {

        final Evaluation passing = t("Frodo").evaluate(EvaluationConfiguration.defaults());

        assertEquals(SUMMARY, FORMATTER.format(FAILING, CONFIGURATION).text());
        assertEquals("Frodo passed", FORMATTER.format(passing, CONFIGURATION).text());
    }

    @Test
    void givenColorOn_whenFormat_thenColored() {

        final String text = FORMATTER.format(FAILING, CONFIGURATION.withColorOn()).text();

        assertTrue(text.contains("\u001B["), text);
    }

    @Test
    void givenLongName_whenFormat_thenOneLineWithinDefaultWidth() {

        final Evaluation evaluation = f("Precious ".repeat(50)).evaluate(EvaluationConfiguration.defaults());
        final String text = FORMATTER.format(evaluation, CONFIGURATION).text();

        assertEquals(1, text.lines().count());
        assertTrue(text.length() <= 120, text);
        assertTrue(text.endsWith("..."), text);
    }

    // -------------------------------------------------------------------------
    // formatFailure
    // -------------------------------------------------------------------------

    @Test
    void givenMessage_whenFormatFailure_thenShownAsWrittenAboveSummary() {
        assertEquals(
                "Speak friend\n  and enter\n" + SUMMARY,
                FORMATTER.formatFailure(FailedAssertion.of(FAILING, "Speak friend\n  and enter"), CONFIGURATION).text()
        );
    }

    @Test
    void givenNoMessage_whenFormatFailure_thenOnlySummary() {
        assertEquals(SUMMARY, FORMATTER.formatFailure(FailedAssertion.of(FAILING, null), CONFIGURATION).text());
    }
}
