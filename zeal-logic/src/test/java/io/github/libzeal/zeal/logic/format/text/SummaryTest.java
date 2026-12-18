package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.github.libzeal.zeal.logic.format.text.FormatFixtures.traceOf;
import static io.github.libzeal.zeal.logic.test.NamedExpressions.*;
import static org.junit.jupiter.api.Assertions.*;

class SummaryTest {

    private static final TextConfiguration CONFIGURATION = TextConfiguration.defaults();
    private static final int WIDTH = CONFIGURATION.maximumLineWidth();

    // ------------------------------------------------------------------------
    // Summary#of
    // ------------------------------------------------------------------------

    @Test
    void givenPassingEvaluation_whenOf_thenPassedWithoutRootCause() {

        final Evaluation evaluation = or("OR", f("a"), t("b")).evaluate();

        assertEquals(new Summary("OR", true, null, 0, WIDTH), summaryOf(evaluation));
    }

    @Test
    void givenFailingNestedEvaluation_whenOf_thenFirstRootCauseIsNestedEvaluation() {

        final Summary summary = summaryOf(and("AND", t("a"), f("b")).evaluate());

        assertFalse(summary.passed());
        assertEquals(1, summary.rootCauseCount());
        assertNotNull(summary.firstRootCause());
        assertEquals("b", summary.firstRootCause().expression());
    }

    @Test
    void givenMultipleRootCauses_whenOf_thenCountIncludesEveryRootCause() {

        final Summary summary = summaryOf(FormatFixtures.failingParentWithRootCauses(3));

        assertEquals(3, summary.rootCauseCount());
        assertNotNull(summary.firstRootCause());
        assertEquals("e1", summary.firstRootCause().expression());
    }

    // ------------------------------------------------------------------------
    // Summary#lines
    // ------------------------------------------------------------------------

    @Test
    void givenPassed_whenLines_thenPassed() {
        assertEquals(List.of("foo passed"), new Summary("foo", true, null, 0, WIDTH).lines());
    }

    @Test
    void givenFailedWithoutRootCause_whenLines_thenFailed() {
        assertEquals(List.of("foo failed"), new Summary("foo", false, null, 0, WIDTH).lines());
    }

    @Test
    void givenOneRootCause_whenLines_thenRootCauseSummarized() {

        final RootCauses.RootCause rootCause = RootCauses.RootCause.of(traceOf("OPEN", "CLOSED", null, "foo", "bar"));

        assertEquals(
                List.of("bar failed: expected OPEN, actual CLOSED"),
                new Summary("foo", false, rootCause, 1, WIDTH).lines()
        );
    }

    @Test
    void givenMultipleRootCauses_whenLines_thenCountPrecedesFirstRootCause() {

        final RootCauses.RootCause rootCause = RootCauses.RootCause.of(traceOf("OPEN", "CLOSED", null, "foo", "bar"));

        assertEquals(
                List.of("3 root causes; first: bar failed: expected OPEN, actual CLOSED"),
                new Summary("foo", false, rootCause, 3, WIDTH).lines()
        );
    }

    @Test
    void givenValuesWithNewlines_whenLines_thenEscaped() {

        final RootCauses.RootCause rootCause = RootCauses.RootCause.of(traceOf("a\nb", "c\nd", null, "bar"));

        assertEquals(
                List.of("bar failed: expected a\\nb, actual c\\nd"),
                new Summary("foo", false, rootCause, 1, WIDTH).lines()
        );
    }

    @Test
    void givenValuesThatDoNotFit_whenLines_thenValuesOmittedRatherThanCut() {

        final RootCauses.RootCause rootCause = RootCauses.RootCause.of(traceOf(
                "Order[id=2, status=OPEN, customer=Customer[name=Alice Smith, email=alice@example.com]]",
                "Order[id=1, status=CLOSED, customer=Customer[name=Carol White, email=carol@example.com]]",
                null,
                "isEqualTo[Order[id=2]]"
        ));

        assertEquals(List.of("isEqualTo[Order[id=2]] failed"), new Summary("foo", false, rootCause, 1, WIDTH).lines());
    }

    @Test
    void givenValuesThatExactlyFit_whenLines_thenValuesIncluded() {

        final String start = "e failed: expected ";
        final String end = ", actual a";
        final String expected = "x".repeat(WIDTH - start.length() - end.length());
        final RootCauses.RootCause rootCause = RootCauses.RootCause.of(traceOf(expected, "a", null, "e"));

        assertEquals(List.of(start + expected + end), new Summary("foo", false, rootCause, 1, WIDTH).lines());
    }

    @Test
    void givenVeryLongName_whenLines_thenWithinMaxWidth() {

        final RootCauses.RootCause rootCause = RootCauses.RootCause.of(traceOf("v".repeat(300), "w".repeat(300), null, "n".repeat(300)));

        final String line = new Summary("foo", false, rootCause, 12, WIDTH).lines().getFirst();

        assertTrue(line.length() <= 120, line);
        assertTrue(line.startsWith("12 root causes; first: nnn"), line);
    }

    @Test
    void givenVeryLongPassingName_whenLines_thenWithinMaxWidth() {

        final String line = new Summary("n".repeat(300), true, null, 0, WIDTH).lines().getFirst();

        assertEquals("n".repeat(117) + "...", line);
    }

    // ------------------------------------------------------------------------
    // Summary of evaluated expressions
    // ------------------------------------------------------------------------

    @Test
    void givenPassingCompound_whenSummarized_thenSummaryIsPassed() {
        assertEquals("OR passed", lineOf(or("OR", f("a"), t("b")).evaluate()));
    }

    @Test
    void givenFailingNestedEvaluation_whenSummarized_thenSummaryNamesRootCause() {
        assertEquals("b failed: expected true, actual false", lineOf(and("AND", t("a"), f("b")).evaluate()));
    }

    @Test
    void givenFailingCompoundRootCause_whenSummarized_thenSummaryUsesCompoundRationale() {
        assertEquals(
                "OR failed: expected at least one passes, actual 0 passed, 2 failed",
                lineOf(or("OR", f("a"), f("b")).evaluate())
        );
    }

    @Test
    void givenNegatedRootCause_whenSummarized_thenSummaryUsesNegatedExpected() {
        assertEquals("a failed: expected not[true], actual true", lineOf(not("NOT", t("a")).evaluate()));
    }

    @Test
    void givenDuplicateRootCause_whenSummarized_thenSummaryUsesDisplayName() {
        assertEquals("a #2 failed: expected true, actual false", lineOf(and("AND", t("a"), f("a")).evaluate()));
    }

    private static Summary summaryOf(final Evaluation evaluation) {
        return evaluation.isTrue() ?
                Summary.passed(evaluation, CONFIGURATION) :
                Summary.failed(evaluation, RootCauses.of(evaluation.cause().traces(), CONFIGURATION.rootCauses(), CONFIGURATION.diffFormatter()), CONFIGURATION);
    }

    private static String lineOf(final Evaluation evaluation) {
        return summaryOf(evaluation).lines().getFirst();
    }
}
