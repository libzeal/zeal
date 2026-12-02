package io.github.libzeal.zeal.logic.format;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.evaluation.*;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;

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
        assertEquals("...4 more...", lines.getLast());
    }

    // ------------------------------------------------------------------------
    // RootCauses#of
    // ------------------------------------------------------------------------

    @Test
    void givenMoreRootCausesThanMax_whenOf_thenOnlyMaxListed() {

        final RootCauses rootCauses = rootCausesOf(failingParentWithRootCauses(12));

        assertEquals(RootCauses.MAX_LISTED, rootCauses.listed().size());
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
        assertFalse(result.contains("more..."));
    }

    @Test
    void givenTenRootCauses_whenFormatted_thenTenthSummarized() {

        final String result = formatted(failingParentWithRootCauses(10));

        assertTrue(result.startsWith("Root Causes (10):\n"));
        assertFalse(result.contains("10."));
        assertTrue(result.endsWith("   Cause trace : parent -> e9\n...1 more..."));
    }

    @Test
    void givenManyRootCauses_whenFormatted_thenRemainderSummarized() {

        final String result = formatted(failingParentWithRootCauses(102));

        assertTrue(result.startsWith("Root Causes (102):\n"));
        assertFalse(result.contains("e10"));
        assertTrue(result.endsWith("   Cause trace : parent -> e9\n...93 more..."));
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
