package io.github.libzeal.zeal.logic.format;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.evaluation.*;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;
import java.util.stream.IntStream;

import static io.github.libzeal.zeal.logic.format.FormatFixtures.failingParentWithRootCauses;
import static io.github.libzeal.zeal.logic.format.FormatFixtures.parent;
import static io.github.libzeal.zeal.logic.test.NamedExpressions.*;
import static org.junit.jupiter.api.Assertions.*;

class RootCausesTest {

    // ------------------------------------------------------------------------
    // RootCauses#lines
    // ------------------------------------------------------------------------

    @Test
    void givenOneRootCause_whenLines_thenIndentedUnderSingularHeading() {

        final RootCause rootCause = new RootCause("child", "OPEN", "CLOSED", "someHint", List.of("parent", "child"));

        assertEquals(
                List.of(
                        "Root Cause:",
                        "  Expression  : child",
                        "  Expected    : OPEN",
                        "  Actual      : CLOSED",
                        "  Hint        : someHint",
                        "  Cause trace : parent -> child"
                ),
                new RootCauses(List.of(rootCause), 1).lines()
        );
    }

    @Test
    void givenRootCauseWithoutHint_whenLines_thenHintOmitted() {

        final RootCause rootCause = new RootCause("child", "OPEN", "CLOSED", null, List.of("child"));

        assertFalse(String.join("\n", new RootCauses(List.of(rootCause), 1).lines()).contains("Hint"));
    }

    @Test
    void givenMoreRootCausesThanListed_whenLines_thenRemainderSummarized() {

        final RootCause rootCause = new RootCause("e1", "expected", "actual", null, List.of("parent", "e1"));
        final List<String> lines = new RootCauses(List.of(rootCause), 5).lines();

        assertEquals("Root Causes (5):", lines.getFirst());
        assertEquals("1. Expression  : e1", lines.get(1));
        assertEquals("(+4 more root causes)", lines.getLast());
    }

    @Test
    void givenLongValue_whenLines_thenWrappedUnderValueColumn() {

        final String expected = ("abcd " .repeat(30)).trim();
        final RootCause rootCause = new RootCause("e", expected, "actual", null, List.of("e"));

        final List<String> lines = rootCause.lines("  ", "  ");

        assertEquals("  Expected    : " + "abcd ".repeat(19) + "abcd", lines.get(1));
        assertEquals("                " + "abcd ".repeat(9) + "abcd", lines.get(2));
        assertEquals("  Actual      : actual", lines.get(3));
    }

    @Test
    void givenVeryLongValue_whenLines_thenFiveLinesAndHiddenCharactersCaptioned() {

        final RootCause rootCause = new RootCause("e", "x".repeat(600), "actual", null, List.of("e"));

        final List<String> lines = rootCause.lines("  ", "  ");

        assertEquals("  Expected    : " + "x".repeat(100), lines.get(1));
        assertEquals("                " + "x".repeat(97) + "...", lines.get(5));
        assertEquals("                (+103 characters)", lines.get(6));
        assertEquals("  Actual      : actual", lines.get(7));
    }

    @Test
    void givenNumberedRootCause_whenLines_thenContinuationAlignedUnderValueColumn() {

        final RootCause rootCause = new RootCause("e", "x".repeat(150), "actual", null, List.of("e"));

        final List<String> lines = rootCause.lines("1. ", "   ");

        assertEquals("   Expected    : " + "x".repeat(100), lines.get(1));
        assertEquals("                 " + "x".repeat(50), lines.get(2));
    }

    @Test
    void givenValuesWithNewlines_whenLines_thenEscaped() {

        final RootCause rootCause = new RootCause("e", "a\nb", "c\r\nd", "e\tf", List.of("e"));

        final List<String> lines = rootCause.lines("  ", "  ");

        assertEquals("  Expected    : a\\nb", lines.get(1));
        assertEquals("  Actual      : c\\r\\nd", lines.get(2));
        assertEquals("  Hint        : e\\tf", lines.get(3));
    }

    @Test
    void givenLongExpression_whenLines_thenExpressionShortenedToOneLine() {

        final RootCause rootCause = new RootCause("y".repeat(150), "a", "b", null, List.of("e"));

        assertEquals("  Expression  : " + "y".repeat(97) + "...", rootCause.lines("  ", "  ").getFirst());
    }

    @Test
    void givenLongCauseTrace_whenLines_thenMiddleOfTraceLeftOut() {

        final List<String> trace = IntStream.range(0, 30).mapToObj(i -> "step-" + i).toList();
        final RootCause rootCause = new RootCause("step-29", "a", "b", null, trace);

        assertEquals(
                "  Cause trace : step-0 -> step-1 -> ... (+26) -> step-28 -> step-29",
                rootCause.lines("  ", "  ").getLast()
        );
    }

    @Test
    void givenShortTraceWithLongNames_whenLines_thenRootCauseStillShown() {

        final String root = "Object value: Order[id=1, status=CLOSED, customer=Customer[name=Carol White, email=carol@...]]";
        final String rootCause = "isEqualTo[Order[id=2, status=OPEN, ...]]";
        final RootCause cause = new RootCause(rootCause, "a", "b", null, List.of(root, rootCause));

        final String line = cause.lines("  ", "  ").getLast();

        assertTrue(line.endsWith(" -> " + rootCause), line);
        assertTrue(line.length() <= "  Cause trace : ".length() + 100, line);
    }

    // ------------------------------------------------------------------------
    // RootCauses#of
    // ------------------------------------------------------------------------

    @Test
    void givenMoreRootCausesThanMax_whenOf_thenOnlyMaxListed() {

        final RootCauses rootCauses = rootCausesOf(failingParentWithRootCauses(12));

        assertEquals(FormatLimits.MAX_LISTED_ROOT_CAUSES, rootCauses.listed().size());
        assertEquals(12, rootCauses.total());
    }

    @Test
    void givenNegatedRootCause_whenOf_thenNegatedExpectedAndHintUsed() {

        final Rationale rationale = new SimpleRationale("someExpected", "someActual", "someHint");
        final Evaluation child = new TerminalEvaluation(true, "child", rationale, Duration.ZERO);
        final Evaluation parent = parent(Duration.ZERO, DirectCause.of(child), child);

        final RootCause rootCause = rootCausesOf(parent).listed().getFirst();

        assertEquals(rationale.negatedExpected(), rootCause.expected());
        assertEquals(rationale.negatedHint().orElseThrow(), rootCause.hint());
    }

    // ------------------------------------------------------------------------
    // Root causes of evaluated expressions
    // ------------------------------------------------------------------------

    @Test
    void givenFailingEvaluationWithMultipleRootCauses_whenFormatted_thenEachRootCauseNumbered() {

        final Evaluation first = new TerminalEvaluation(false, "first", new SimpleRationale("firstExpected", "firstActual"), Duration.ZERO);
        final Evaluation second = new TerminalEvaluation(false, "second", new SimpleRationale("secondExpected", "secondActual", "secondHint"), Duration.ZERO);
        final Evaluation parent = parent(Duration.ZERO, DirectCause.of(List.of(first, second)), first, second);

        final String expected =
                "Root Causes (2):\n" +
                        "1. Expression  : first\n" +
                        "   Expected    : firstExpected\n" +
                        "   Actual      : firstActual\n" +
                        "   Cause trace : parent -> first\n" +
                        "2. Expression  : second\n" +
                        "   Expected    : secondExpected\n" +
                        "   Actual      : secondActual\n" +
                        "   Hint        : secondHint\n" +
                        "   Cause trace : parent -> second";

        assertEquals(expected, formatted(parent));
    }

    @Test
    void givenNineRootCauses_whenFormatted_thenAllListed() {

        final String result = formatted(failingParentWithRootCauses(9));

        assertTrue(result.startsWith("Root Causes (9):\n"));
        assertTrue(result.endsWith(
                "9. Expression  : e9\n" +
                        "   Expected    : expected\n" +
                        "   Actual      : actual\n" +
                        "   Cause trace : parent -> e9"
        ));
        assertFalse(result.contains("more root cause"));
    }

    @Test
    void givenTenRootCauses_whenFormatted_thenTenthSummarized() {

        final String result = formatted(failingParentWithRootCauses(10));

        assertTrue(result.startsWith("Root Causes (10):\n"));
        assertFalse(result.contains("10."));
        assertTrue(result.endsWith("   Cause trace : parent -> e9\n(+1 more root cause)"));
    }

    @Test
    void givenManyRootCauses_whenFormatted_thenRemainderSummarized() {

        final String result = formatted(failingParentWithRootCauses(102));

        assertTrue(result.startsWith("Root Causes (102):\n"));
        assertFalse(result.contains("e10"));
        assertTrue(result.endsWith("   Cause trace : parent -> e9\n(+93 more root causes)"));
    }

    @Test
    void givenDoubleNegation_whenFormatted_thenRootCauseNotNegated() {

        final Evaluation evaluation = not("NOT1", not("NOT2", f("f1"))).evaluate();

        final String expected = "Root Cause:\n" +
                "  Expression  : f1\n" +
                "  Expected    : true\n" +
                "  Actual      : false\n" +
                "  Cause trace : NOT1 -> NOT2 -> f1";

        assertEquals(expected, formatted(evaluation));
    }

    @Test
    void givenTripleNegation_whenFormatted_thenRootCauseNegated() {

        final Evaluation evaluation = not("NOT1", not("NOT2", not("NOT3", t("t1")))).evaluate();

        final String expected = "Root Cause:\n" +
                "  Expression  : t1\n" +
                "  Expected    : not[true]\n" +
                "  Actual      : true\n" +
                "  Cause trace : NOT1 -> NOT2 -> NOT3 -> t1";

        assertEquals(expected, formatted(evaluation));
    }

    @Test
    void givenNegatedPassingNor_whenFormatted_thenNorIsNegatedRootCause() {

        final Evaluation evaluation = not("NOT", nor("NOR", f("f1"), f("f2"))).evaluate();

        final String expected = "Root Cause:\n" +
                "  Expression  : NOR\n" +
                "  Expected    : at least one passes\n" +
                "  Actual      : 0 passed, 2 failed\n" +
                "  Cause trace : NOT -> NOR";

        assertEquals(expected, formatted(evaluation));
    }

    @Test
    void givenNegatedConditionWithNegatedFields_whenFormatted_thenNegatedFieldsUsed() {

        final Condition<String> condition = ConditionBuilder.<String>of(s -> s.contains("eve"))
                .name("includes[eve]")
                .expected("includes[eve]")
                .actual("includes[eve]")
                .hint("'eve' found")
                .negatedExpected("excludes[eve]")
                .negatedHint("'eve' should not be included")
                .build();

        final Evaluation evaluation = not("NOT", condition.bind("alice, eve")).evaluate();

        final String expected = "Root Cause:\n" +
                "  Expression  : includes[eve]\n" +
                "  Expected    : excludes[eve]\n" +
                "  Actual      : includes[eve]\n" +
                "  Hint        : 'eve' should not be included\n" +
                "  Cause trace : NOT -> includes[eve]";

        assertEquals(expected, formatted(evaluation));
    }

    @Test
    void givenDuplicateRootCause_whenFormatted_thenExpressionAndTraceNumbered() {

        final Evaluation evaluation = nor("NOR", f("a"), t("a")).evaluate();

        final String expected = "Root Cause:\n" +
                "  Expression  : a #2\n" +
                "  Expected    : not[true]\n" +
                "  Actual      : true\n" +
                "  Cause trace : NOR -> a #2";

        assertEquals(expected, formatted(evaluation));
    }

    @Test
    void givenSameExpressionInstanceTwiceAsRootCause_whenFormatted_thenFirstInstanceNumbered() {

        final Expression a = f("a");
        final Evaluation evaluation = and("AND", a, a).evaluate();

        final String expected = "Root Cause:\n" +
                "  Expression  : a #1\n" +
                "  Expected    : true\n" +
                "  Actual      : false\n" +
                "  Cause trace : AND -> a #1";

        assertEquals(expected, formatted(evaluation));
    }

    private static RootCauses rootCausesOf(final Evaluation evaluation) {
        return RootCauses.of(evaluation.cause().traces(), DisplayNames.of(evaluation));
    }

    private static String formatted(final Evaluation evaluation) {
        return String.join("\n", rootCausesOf(evaluation).lines());
    }
}
