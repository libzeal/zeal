package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.describe.Names;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.format.text.layout.Lines;
import io.github.libzeal.zeal.logic.format.text.layout.Space;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.github.libzeal.zeal.logic.config.ZealConfiguration.defaults;
import static io.github.libzeal.zeal.logic.format.text.FormatFixtures.traceOf;
import static io.github.libzeal.zeal.logic.test.NamedExpressions.*;
import static org.junit.jupiter.api.Assertions.*;

class SummaryTest {

    private static final int WIDTH = TextConfiguration.defaults().maximumLineWidth();

    // ------------------------------------------------------------------------
    // Summary#of
    // ------------------------------------------------------------------------

    @Test
    void givenPassingEvaluation_whenOf_thenPassedWithoutRootCause() {

        final Evaluation evaluation = or("OR", f("a"), t("b")).evaluate(defaults());

        assertEquals("OR passed", lineOf(evaluation));
    }

    @Test
    void givenFailingNestedEvaluation_whenOf_thenFirstRootCauseIsNestedEvaluation() {

        final String line = lineOf(and("AND", t("a"), f("b")).evaluate(defaults()));

        assertTrue(line.startsWith("b failed"), line);
    }

    @Test
    void givenMultipleRootCauses_whenOf_thenCountIncludesEveryRootCause() {

        final String line = lineOf(FormatFixtures.failingParentWithRootCauses(3));

        assertTrue(line.startsWith("3 root causes; first: e1 failed"), line);
    }

    // ------------------------------------------------------------------------
    // Summary#lines
    // ------------------------------------------------------------------------

    @Test
    void givenPassed_whenLines_thenPassed() {
        assertEquals("foo passed", lineOf(new Summary(Names.of("foo"), true, null, 0)));
    }

    @Test
    void givenFailedWithoutRootCause_whenLines_thenFailed() {
        assertEquals("foo failed", lineOf(new Summary(Names.of("foo"), false, null, 0)));
    }

    @Test
    void givenOneRootCause_whenLines_thenRootCauseSummarized() {

        final RootCauses.RootCause rootCause = RootCauses.RootCause.of(traceOf("OPEN", "CLOSED", null, "foo", "bar"));

        assertEquals(
                "bar failed: expected OPEN, actual CLOSED", lineOf(new Summary(Names.of("foo"), false, rootCause, 1))
        );
    }

    @Test
    void givenValuesTooLongOnlyOnceEscaped_whenLines_thenValuesLeftOut() {

        final RootCauses.RootCause rootCause = RootCauses.RootCause.of(traceOf("Frodo\nSam", "Merry", null, "bar"));
        final Summary summary = new Summary(Names.of("bar"), false, rootCause, 1);
        final String whole = "bar failed: expected Frodo\\nSam, actual Merry";

        assertEquals(Lines.of("bar failed: expected Frodo\nSam, actual Merry"), summary.render(Space.of(whole.length())));
        assertEquals(Lines.of("bar failed"), summary.render(Space.of(whole.length() - 1)));
    }

    @Test
    void givenMultipleRootCauses_whenLines_thenCountPrecedesFirstRootCause() {

        final RootCauses.RootCause rootCause = RootCauses.RootCause.of(traceOf("OPEN", "CLOSED", null, "foo", "bar"));

        assertEquals(
                List.of("3 root causes; first: bar failed: expected OPEN, actual CLOSED"),
                List.of(lineOf(new Summary(Names.of("foo"), false, rootCause, 3)))
        );
    }

    @Test
    void givenValuesWithNewlines_whenLines_thenEscaped() {

        final RootCauses.RootCause rootCause = RootCauses.RootCause.of(traceOf("a\nb", "c\nd", null, "bar"));

        assertEquals(
                "bar failed: expected a\\nb, actual c\\nd", lineOf(new Summary(Names.of("foo"), false, rootCause, 1))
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

        assertEquals("isEqualTo[Order[id=2]] failed", lineOf(new Summary(Names.of("foo"), false, rootCause, 1)));
    }

    @Test
    void givenValuesThatExactlyFit_whenLines_thenValuesIncluded() {

        final String start = "e failed: expected ";
        final String end = ", actual a";
        final String expected = "x".repeat(WIDTH - start.length() - end.length());
        final RootCauses.RootCause rootCause = RootCauses.RootCause.of(traceOf(expected, "a", null, "e"));

        assertEquals(start + expected + end, lineOf(new Summary(Names.of("foo"), false, rootCause, 1)));
    }

    @Test
    void givenVeryLongName_whenLines_thenWithinMaxWidth() {

        final RootCauses.RootCause rootCause = RootCauses.RootCause.of(traceOf("v".repeat(300), "w".repeat(300), null, "n".repeat(300)));

        final String line = lineOf(new Summary(Names.of("foo"), false, rootCause, 12));

        assertTrue(line.length() <= 120, line);
        assertTrue(line.startsWith("12 root causes; first: nnn"), line);
    }

    @Test
    void givenVeryLongPassingName_whenLines_thenWithinMaxWidth() {

        final String line = lineOf(new Summary(Names.of("n".repeat(300)), true, null, 0));

        assertEquals("n".repeat(117) + "...", line);
    }

    // ------------------------------------------------------------------------
    // Summary of evaluated expressions
    // ------------------------------------------------------------------------

    @Test
    void givenPassingCompound_whenSummarized_thenSummaryIsPassed() {
        assertEquals("OR passed", lineOf(or("OR", f("a"), t("b")).evaluate(defaults())));
    }

    @Test
    void givenFailingNestedEvaluation_whenSummarized_thenSummaryNamesRootCause() {
        assertEquals("b failed: expected true, actual false", lineOf(and("AND", t("a"), f("b")).evaluate(defaults())));
    }

    @Test
    void givenFailingCompoundRootCause_whenSummarized_thenSummaryUsesCompoundRationale() {
        assertEquals(
                "OR failed: expected at least one passes, actual 0 passed, 2 failed",
                lineOf(or("OR", f("a"), f("b")).evaluate(defaults()))
        );
    }

    @Test
    void givenNegatedRootCause_whenSummarized_thenSummaryUsesNegatedExpected() {
        assertEquals("a failed: expected not[true], actual true", lineOf(not("NOT", t("a")).evaluate(defaults())));
    }

    @Test
    void givenDuplicateRootCause_whenSummarized_thenSummaryUsesDisplayName() {
        assertEquals("a #2 failed: expected true, actual false", lineOf(and("AND", t("a"), f("a")).evaluate(defaults())));
    }

    private static String lineOf(final Evaluation evaluation) {
        return lineOf(Summary.of(evaluation));
    }

    private static String lineOf(final Summary summary) {

        final Lines lines = summary.render(Space.of(WIDTH));

        assertEquals(1, lines.height());

        return lines.toString();
    }
}
