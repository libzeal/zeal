package io.github.libzeal.zeal.report.formatter.text.layout;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.evaluation.*;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder;
import io.github.libzeal.zeal.report.formatter.text.TextFormatter;
import io.github.libzeal.zeal.report.formatter.text.block.Block;
import io.github.libzeal.zeal.report.formatter.text.block.Line;
import io.github.libzeal.zeal.report.formatter.text.block.Space;
import io.github.libzeal.zeal.report.formatter.text.layout.DetailedLayout.RootCausesConfiguration;
import io.github.libzeal.zeal.report.formatter.text.theme.Theme;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;
import java.util.stream.IntStream;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static io.github.libzeal.zeal.report.test.FormatFixtures.*;
import static io.github.libzeal.zeal.report.test.NamedExpressions.*;
import static io.github.libzeal.zeal.report.test.Rationales.rationale;
import static org.junit.jupiter.api.Assertions.*;

class RootCausesTest {

    private static final RootCausesConfiguration CONFIGURATION = DetailedLayout.defaults().rootCauses();
    private static final int MAXIMUM_WIDTH = new TextFormatter().maximumLineWidth();

    // ------------------------------------------------------------------------
    // RootCauses#lines
    // ------------------------------------------------------------------------

    @Test
    void givenOneRootCause_whenLines_thenIndentedUnderSingularHeading() {

        final Cause.Trace trace = traceOf("OPEN", "CLOSED", "someHint", "parent", "child");

        assertEquals(
                List.of(
                        "Root Cause:",
                        "  Expression  : child",
                        "  Expected    : OPEN",
                        "  Actual      : CLOSED",
                        "  Hint        : someHint",
                        "  Cause trace : parent -> child"
                ),
                lines(RootCauses.of(List.of(trace), CONFIGURATION))
        );
    }

    @Test
    void givenRootCauseWithoutHint_whenLines_thenHintOmitted() {

        final Cause.Trace trace = traceOf("OPEN", "CLOSED", null, "child");

        assertFalse(String.join("\n", lines(RootCauses.of(List.of(trace), CONFIGURATION))).contains("Hint"));
    }

    @Test
    void givenSequenceValue_whenLines_thenWrappedBetweenElementsAndRestCounted() {

        final List<String> elements = IntStream.range(0, 300).mapToObj(i -> "element" + i).toList();
        final Rationale rationale = new SimpleRationale(
                Description.of(elements), null, Description.Text.of("actual"), null, null
        );
        final Evaluation evaluation = new TerminalEvaluation(false, ConditionName.of("e"), rationale, Duration.ZERO);

        final List<String> lines = lines(RootCause.of(evaluation.cause().traces().getFirst()));
        final int valueLines = CONFIGURATION.maximumValueLines();
        final List<String> expected = lines.subList(1, 1 + valueLines);
        final String caption = lines.get(1 + valueLines);

        assertTrue(expected.getFirst().startsWith("  Expected    : [element0, element1,"), expected.getFirst());

        // Each line breaks between elements, never inside one
        assertTrue(expected.subList(0, valueLines - 1).stream().allMatch(line -> line.matches(".*element\\d+,")), expected.toString());
        assertTrue(expected.getLast().matches(".*element\\d+, \\.\\.\\.]"), expected.getLast());
        assertTrue(caption.matches(" {16}\\(\\+\\d+ more\\)"), caption);
    }

    @Test
    void givenMapValue_whenLines_thenEntriesShownInBraces() {

        final Rationale rationale = new SimpleRationale(
                Description.of(java.util.Map.of("a", 1)), null, Description.Text.of("actual"), null, null
        );
        final Evaluation evaluation = new TerminalEvaluation(false, ConditionName.of("e"), rationale, Duration.ZERO);

        final List<String> lines = lines(RootCause.of(evaluation.cause().traces().getFirst()));

        assertEquals("  Expected    : {a=1}", lines.get(1));
    }

    @Test
    void givenPairedDiffValues_whenLines_thenFormattedTogether() {

        final Description.Diff.Pair diff = Description.Diff.between("the cat sat", "the cat sit");
        final Rationale rationale = new SimpleRationale(diff.expected(), null, diff.actual(), null, null);
        final Evaluation evaluation = new TerminalEvaluation(false, ConditionName.of("e"), rationale, Duration.ZERO);

        final List<String> lines = lines(RootCause.of(evaluation.cause().traces().getFirst()));

        assertEquals(
                List.of(
                        "  Expected    : \"the cat s[-a-]t\"",
                        "  Actual      : \"the cat s{+i+}t\"",
                        "  Changes     : ~1"
                ),
                lines.subList(1, 4)
        );
    }

    @Test
    void givenDiffFormatterThatCombinesStrings_whenLines_thenShownAsDifference() {

        final Description.Diff.Pair diff = Description.Diff.between("wander", "wonder");
        final Rationale rationale = new SimpleRationale(diff.expected(), null, diff.actual(), null, null);
        final Evaluation evaluation = new TerminalEvaluation(false, ConditionName.of("e"), rationale, Duration.ZERO);
        final DiffFormatter combining = (expected, actual, width, lines) ->
                List.of(new DiffPart.Combined(Line.of("w[a->o]nder")));

        assertEquals(
                List.of(
                        "Root Cause:",
                        "  Expression  : e",
                        "  Difference  : w[a->o]nder",
                        "  Cause trace : e"
                ),
                lines(RootCauses.of(evaluation, CONFIGURATION.withDiffFormatter(combining)))
        );
    }

    @Test
    void givenDiffFormatterThatRepeatsPartTypes_whenLines_thenOnlyFirstPartOfEachTypeLabeled() {

        final Description.Diff.Pair diff = Description.Diff.between("wander", "wonder");
        final Rationale rationale = new SimpleRationale(diff.expected(), null, diff.actual(), null, null);
        final Evaluation evaluation = new TerminalEvaluation(false, ConditionName.of("e"), rationale, Duration.ZERO);
        final DiffFormatter rows = (expected, actual, width, lines) -> List.of(
                new DiffPart.Expected(Line.of("wan")),
                new DiffPart.Actual(Line.of("won")),
                new DiffPart.Expected(Line.of("der")),
                new DiffPart.Actual(Line.of("der"))
        );

        assertEquals(
                List.of(
                        "Root Cause:",
                        "  Expression  : e",
                        "  Expected    : wan",
                        "  Actual      : won",
                        "                der",
                        "                der",
                        "  Cause trace : e"
                ),
                lines(RootCauses.of(evaluation, CONFIGURATION.withDiffFormatter(rows)))
        );
    }

    @Test
    void givenDiffValuesOfDifferentPairs_whenLines_thenShownAsPlainText() {

        final Rationale rationale = new SimpleRationale(
                Description.Diff.between("the cat sat", "the cat sit").expected(),
                null,
                Description.Diff.between("the cat sat", "the cat sit").actual(),
                null,
                null
        );
        final Evaluation evaluation = new TerminalEvaluation(false, ConditionName.of("e"), rationale, Duration.ZERO);

        final List<String> lines = lines(RootCause.of(evaluation.cause().traces().getFirst()));

        assertEquals("  Expected    : the cat sat", lines.get(1));
        assertEquals("  Actual      : the cat sit", lines.get(2));
    }

    @Test
    void givenLongValue_whenLines_thenWrappedUnderValueColumn() {

        final String expected = ("abcd ".repeat(30)).trim();
        final RootCause rootCause = RootCause.of(traceOf(expected, "actual", null, "e"));

        final List<String> lines = lines(rootCause);

        assertEquals("  Expected    : " + "abcd ".repeat(19) + "abcd", lines.get(1));
        assertEquals("                " + "abcd ".repeat(9) + "abcd", lines.get(2));
        assertEquals("  Actual      : actual", lines.get(3));
    }

    @Test
    void givenVeryLongValue_whenLines_thenFiveLinesAndHiddenCharactersCaptioned() {

        final RootCause rootCause = RootCause.of(traceOf("x".repeat(600), "actual", null, "e"));

        final List<String> lines = lines(rootCause);

        assertEquals("  Expected    : " + "x".repeat(100), lines.get(1));
        assertEquals("                " + "x".repeat(97) + "...", lines.get(5));
        assertEquals("                (+103 characters)", lines.get(6));
        assertEquals("  Actual      : actual", lines.get(7));
    }

    @Test
    void givenNumberedRootCause_whenLines_thenContinuationAlignedUnderValueColumn() {

        final Rationale rationale = new SimpleRationale("x".repeat(150), "actual");
        final Evaluation first = new TerminalEvaluation(false, ConditionName.of("first"), rationale, Duration.ZERO);
        final Evaluation second = new TerminalEvaluation(false, ConditionName.of("second"), rationale, Duration.ZERO);
        final Evaluation parent = parent(Duration.ZERO, DirectCause.of(List.of(first, second)), first, second);

        final List<String> lines = lines(rootCausesOf(parent));

        assertEquals("1. Expression  : first", lines.get(1));
        assertEquals("   Expected    : " + "x".repeat(100), lines.get(2));
        assertEquals("                 " + "x".repeat(50), lines.get(3));
    }

    @Test
    void givenValuesWithNewlines_whenLines_thenEscaped() {

        final RootCause rootCause = RootCause.of(traceOf("a\nb", "c\r\nd", "e\tf", "e"));

        final List<String> lines = lines(rootCause);

        assertEquals("  Expected    : a\\nb", lines.get(1));
        assertEquals("  Actual      : c\\r\\nd", lines.get(2));
        assertEquals("  Hint        : e\\tf", lines.get(3));
    }

    @Test
    void givenLongExpression_whenLines_thenExpressionWrappedUnderValueColumn() {

        final List<String> lines = lines(RootCause.of(traceOf("a", "b", null, "y".repeat(150))));

        assertEquals("  Expression  : " + "y".repeat(100), lines.get(0));
        assertEquals("                " + "y".repeat(50), lines.get(1));
        assertEquals("  Expected    : a", lines.get(2));
    }

    @Test
    void givenLongCauseTrace_whenLines_thenMiddleOfTraceLeftOut() {

        final String[] names = IntStream.range(0, 30).mapToObj(i -> "step-" + i).toArray(String[]::new);
        final RootCause rootCause = RootCause.of(traceOf("a", "b", null, names));

        assertEquals(
                "  Cause trace : step-0 -> step-1 -> ... (+26) -> step-28 -> step-29",
                lines(rootCause).getLast()
        );
    }

    @Test
    void givenCauseTraceWithMaximumNames_whenLines_thenAllNamesShown() {

        final int maximum = CONFIGURATION.maximumTraceNames();
        final String[] names = IntStream.range(0, maximum).mapToObj(i -> "s" + i).toArray(String[]::new);
        final RootCause rootCause = RootCause.of(traceOf("a", "b", null, names));

        assertEquals("  Cause trace : " + String.join(" -> ", names), lines(rootCause).getLast());
    }

    @Test
    void givenTraceWithLongNames_whenLines_thenTraceWrappedWithNamesWhole() {

        final String root = "Object value: Order[id=1, status=CLOSED, customer=Customer[name=Carol White, email=carol@example]]";
        final String rootCause = "isEqualTo[Order[id=2, status=OPEN]]";
        final List<String> lines = lines(RootCause.of(traceOf("a", "b", null, root, rootCause)));

        assertEquals(
                List.of(
                        "  Cause trace : " + root,
                        "                -> " + rootCause
                ),
                lines.subList(lines.size() - 2, lines.size())
        );
    }

    @Test
    void givenTraceWithAbnormallyLongName_whenLines_thenOnlyThatNameFitted() {

        final List<String> lines = lines(RootCause.of(traceOf("a", "b", null, "n".repeat(300), "rootCause")));

        assertEquals(
                List.of(
                        "  Cause trace : " + "n".repeat(97) + "...",
                        "                -> rootCause"
                ),
                lines.subList(lines.size() - 2, lines.size())
        );
    }

    // ------------------------------------------------------------------------
    // RootCauses#of
    // ------------------------------------------------------------------------

    @Test
    void givenMoreRootCausesThanMax_whenOf_thenOnlyMaxListed() {

        final List<String> lines = lines(rootCausesOf(failingParentWithRootCauses(12)));

        assertEquals("Root Causes (12):", lines.getFirst());
        assertEquals(CONFIGURATION.maximumListed(), listedIn(lines));
    }

    @Test
    void givenConfiguredMaxListed_whenOf_thenOnlyConfiguredMaxListed() {

        final Evaluation evaluation = failingParentWithRootCauses(5);
        final RootCausesConfiguration configuration = CONFIGURATION.withMaximumListed(2);

        final List<String> lines = lines(RootCauses.of(evaluation, configuration));

        assertEquals(2, listedIn(lines));
        assertTrue(lines.getLast().contains("3 more root causes"), lines.getLast());
    }

    @Test
    void givenNegatedRootCause_whenOf_thenNegatedExpectedAndHintUsed() {

        final Rationale rationale = rationale("someExpected", null, "someActual", "someHint", "someNegatedHint");
        final Evaluation child = new TerminalEvaluation(true, ConditionName.of("child"), rationale, Duration.ZERO);
        final Evaluation parent = parent(Duration.ZERO, DirectCause.of(child), child);

        final RootCause rootCause = RootCause.of(parent.cause().traces().getFirst());

        assertEquals(rationale.negatedExpected(), rootCause.expected());
        assertEquals(rationale.negatedHint().orElseThrow().toString(), rootCause.hint().orElseThrow().toString());
    }

    // ------------------------------------------------------------------------
    // Root causes of evaluated expressions
    // ------------------------------------------------------------------------

    @Test
    void givenFailingEvaluationWithMultipleRootCauses_whenFormatted_thenEachRootCauseNumbered() {

        final Evaluation first = new TerminalEvaluation(false, ConditionName.of("first"), new SimpleRationale("firstExpected", "firstActual"), Duration.ZERO);
        final Evaluation second = new TerminalEvaluation(false, ConditionName.of("second"), rationale("secondExpected", "secondActual", "secondHint"), Duration.ZERO);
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

        final Evaluation evaluation = not("NOT1", not("NOT2", f("f1"))).evaluate(defaults());

        final String expected = "Root Cause:\n" +
                "  Expression  : f1\n" +
                "  Expected    : true\n" +
                "  Actual      : false\n" +
                "  Cause trace : NOT1 -> NOT2 -> f1";

        assertEquals(expected, formatted(evaluation));
    }

    @Test
    void givenTripleNegation_whenFormatted_thenRootCauseNegated() {

        final Evaluation evaluation = not("NOT1", not("NOT2", not("NOT3", t("t1")))).evaluate(defaults());

        final String expected = "Root Cause:\n" +
                "  Expression  : t1\n" +
                "  Expected    : not[true]\n" +
                "  Actual      : true\n" +
                "  Cause trace : NOT1 -> NOT2 -> NOT3 -> t1";

        assertEquals(expected, formatted(evaluation));
    }

    @Test
    void givenNegatedPassingNor_whenFormatted_thenNorIsNegatedRootCause() {

        final Evaluation evaluation = not("NOT", nor("NOR", f("f1"), f("f2"))).evaluate(defaults());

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

        final Evaluation evaluation = not("NOT", condition.bind("alice, eve")).evaluate(defaults());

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

        final Evaluation evaluation = nor("NOR", f("a"), t("a")).evaluate(defaults());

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
        final Evaluation evaluation = and("AND", a, a).evaluate(defaults());

        final String expected = "Root Cause:\n" +
                "  Expression  : a #1\n" +
                "  Expected    : true\n" +
                "  Actual      : false\n" +
                "  Cause trace : AND -> a #1";

        assertEquals(expected, formatted(evaluation));
    }

    private static long listedIn(final List<String> lines) {
        return lines.stream().filter(line -> line.contains("Expression  : ")).count();
    }

    private static Block rootCausesOf(final Evaluation evaluation) {
        return RootCauses.of(evaluation.cause().traces(), CONFIGURATION);
    }

    private static String formatted(final Evaluation evaluation) {
        return String.join("\n", lines(rootCausesOf(evaluation)));
    }

    // The lines of the section, without the blank line above it
    private static List<String> lines(final Block rootCauses) {

        final List<String> lines = rootCauses.render(new Space(MAXIMUM_WIDTH, Theme.defaults().plainSymbols())).toString().lines().toList();

        assertEquals("", lines.getFirst());

        return lines.subList(1, lines.size());
    }

    // The lines of a single root cause, as indented when it is the only one
    private static List<String> lines(final RootCause rootCause) {
        return rootCause.block(CONFIGURATION).render(new Space(MAXIMUM_WIDTH, Theme.defaults().plainSymbols())).indent(2).toString().lines().toList();
    }

    @Test
    void givenFailedWithUnchangedDiff_whenRender_thenValuesShownWithoutDifference() {

        final Description.Diff.Pair pair = Description.Diff.between("Frodo", "Frodo");
        final Evaluation evaluation = new TerminalEvaluation(
                false,
                ConditionName.of("isRingBearer"),
                new SimpleRationale(pair.expected(), null, pair.actual(), null, null),
                Duration.ZERO
        );

        assertEquals(
                "Root Cause:\n" +
                        "  Expression  : isRingBearer\n" +
                        "  Expected    : Frodo\n" +
                        "  Actual      : Frodo\n" +
                        "  Cause trace : isRingBearer",
                formatted(evaluation)
        );
    }

    @Test
    void givenFailedWithDiffsOfDifferentPairs_whenRender_thenValuesShownWithoutDifference() {

        final Evaluation evaluation = new TerminalEvaluation(
                false,
                ConditionName.of("isRingBearer"),
                new SimpleRationale(
                        Description.Diff.between("Frodo", "Sam").expected(),
                        null,
                        Description.Diff.between("Bilbo", "Gollum").actual(),
                        null,
                        null
                ),
                Duration.ZERO
        );

        assertEquals(
                "Root Cause:\n" +
                        "  Expression  : isRingBearer\n" +
                        "  Expected    : Frodo\n" +
                        "  Actual      : Gollum\n" +
                        "  Cause trace : isRingBearer",
                formatted(evaluation)
        );
    }
}
