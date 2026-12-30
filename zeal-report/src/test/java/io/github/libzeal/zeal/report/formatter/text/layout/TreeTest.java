package io.github.libzeal.zeal.report.formatter.text.layout;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.evaluation.*;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Evaluated;
import io.github.libzeal.zeal.logic.operator.ExactlyExpression;
import io.github.libzeal.zeal.report.formatter.text.TextFormatter;
import io.github.libzeal.zeal.report.formatter.text.block.Block;
import io.github.libzeal.zeal.report.formatter.text.block.Blocks;
import io.github.libzeal.zeal.report.formatter.text.block.Line;
import io.github.libzeal.zeal.report.formatter.text.block.Lines;
import io.github.libzeal.zeal.report.formatter.text.block.Space;
import io.github.libzeal.zeal.report.formatter.text.layout.DetailedLayout.TreeConfiguration;
import io.github.libzeal.zeal.report.tree.TreeEntry;
import io.github.libzeal.zeal.report.tree.TreeEntry.Collapsed;
import io.github.libzeal.zeal.report.tree.TreeEntry.Completed;
import io.github.libzeal.zeal.report.tree.TreeEntry.Elided;
import io.github.libzeal.zeal.report.tree.TreeEntry.RootCause;
import io.github.libzeal.zeal.report.tree.TreeEntry.Skipped;
import io.github.libzeal.zeal.report.tree.TreePlanner;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.IntStream;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static io.github.libzeal.zeal.report.test.FormatFixtures.*;
import static io.github.libzeal.zeal.report.test.NamedExpressions.*;
import static org.junit.jupiter.api.Assertions.*;

class TreeTest {

    private static final TreeConfiguration CONFIGURATION = DetailedLayout.defaults().tree();
    private static final int WIDTH = new TextFormatter().maximumLineWidth();
    private static final Rationale RATIONALE = new SimpleRationale("expected", "actual");
    private static final Evaluation FAILED = new TerminalEvaluation(false, ConditionName.of("a"), RATIONALE, Duration.ofMillis(1));

    // ------------------------------------------------------------------------
    // Tree#lines
    // ------------------------------------------------------------------------

    @Test
    void givenEntries_whenLines_thenIndentedByDepthUnderHeading() {

        final Evaluation child = new TerminalEvaluation(false, ConditionName.of("child"), RATIONALE, Duration.ofMillis(10));
        final Evaluation parent = parentOf(
                Duration.ofMillis(20), DirectCause.of(child),
                new Evaluated(child),
                SkippableEvaluation.Skipped.of(or("next", t("nested")), SkipCause.of(child))
        );
        final Block tree = treeOf(parent);

        assertEquals(
                List.of(
                        "[F] parent (20ms)",
                        "    [F] child (10ms)  <-- Root cause",
                        "    [-] next (skipped)",
                        "        [-] nested (skipped)"
                ),
                lines(tree)
        );
    }

    @Test
    void givenPassingNode_whenLines_thenMarkedTrue() {

        final Block tree = treeOf(new TerminalEvaluation(true, ConditionName.of("a"), RATIONALE, Duration.ofMillis(1)));

        assertEquals(List.of("[T] a (1ms)"), lines(tree));
    }

    @Test
    void givenNoDuration_whenLines_thenDurationLeftOut() {

        final Evaluation child = new TerminalEvaluation(false, ConditionName.of("child"), RATIONALE, null);
        final Evaluation parent = parentOf(Duration.ofMillis(20), DirectCause.of(child), new Evaluated(child));

        assertEquals(List.of("[F] parent", "    [F] child  <-- Root cause"), lines(treeOf(parent)));
    }

    // ------------------------------------------------------------------------
    // Tree#of
    // ------------------------------------------------------------------------

    @Test
    void givenFailingRootWithoutChildren_whenOf_thenRootNotMarked() {

        final List<TreeEntry> entries = entriesOf(f("a").evaluate(defaults()), CONFIGURATION);

        assertInstanceOf(Completed.class, entries.getFirst());
    }

    @Test
    void givenShortCircuitedAnd_whenOf_thenRootCauseMarkedAndRestSkipped() {

        final List<TreeEntry> entries = entriesOf(and("AND", f("a"), t("b")).evaluate(defaults()), CONFIGURATION);

        assertEquals(3, entries.size());
        assertInstanceOf(RootCause.class, entries.get(1));

        final Skipped skipped = assertInstanceOf(Skipped.class, entries.get(2));

        assertEquals(1, skipped.depth());
        assertEquals("b", skipped.name().toString());
    }

    // ------------------------------------------------------------------------
    // Trees of evaluated expressions
    // ------------------------------------------------------------------------

    @Test
    void givenDuplicateSiblings_whenFormatted_thenSiblingsNumbered() {
        assertEquals(
                "[F] OR\n" +
                        "    [F] a #1\n" +
                        "    [F] a #2",
                formatted(or("OR", f("a"), f("a")).evaluate(defaults()))
        );
    }

    @Test
    void givenDuplicateSkippedSibling_whenFormatted_thenSkippedSiblingNumbered() {
        assertEquals(
                "[F] AND\n" +
                        "    [F] a #1  <-- Root cause\n" +
                        "    [-] a #2 (skipped)",
                formatted(and("AND", f("a"), t("a")).evaluate(defaults()))
        );
    }

    @Test
    void givenDuplicatesInSkippedCompound_whenFormatted_thenChildrenNumbered() {
        assertEquals(
                "[F] AND\n" +
                        "    [F] f1  <-- Root cause\n" +
                        "    [-] OR (skipped)\n" +
                        "        [-] b #1 (skipped)\n" +
                        "        [-] b #2 (skipped)",
                formatted(and("AND", f("f1"), or("OR", t("b"), t("b"))).evaluate(defaults()))
        );
    }

    @Test
    void givenUniqueSiblings_whenFormatted_thenNamesUnchanged() {
        assertEquals(
                "[F] OR\n" +
                        "    [F] a\n" +
                        "    [F] b",
                formatted(or("OR", f("a"), f("b")).evaluate(defaults()))
        );
    }

    @Test
    void givenPassingCompoundDecidedByChild_whenFormatted_thenChildMarked() {
        assertEquals(
                "[T] OR\n" +
                        "    [F] a\n" +
                        "    [T] b  <-- Decided by",
                formatted(or("OR", f("a"), t("b")).evaluate(defaults()))
        );
    }

    @Test
    void givenMoreRootCausesThanListed_whenFormatted_thenUnlistedRootCausesNumberedInTree() {

        final String tree = formatted(failingParentWithRootCauses(10));

        assertTrue(tree.startsWith("[F] parent\n    [F] e1  <-- Root cause 1\n"));
        assertTrue(tree.endsWith("    [F] e10  <-- Root cause 10"));
    }

    @Test
    void givenSameNameAtDifferentLevels_whenFormatted_thenNotNumbered() {
        assertEquals(
                "[F] OR\n" +
                        "    [F] AND\n" +
                        "        [F] a\n" +
                        "    [F] a",
                formatted(or("OR", and("AND", f("a")), f("a")).evaluate(defaults()))
        );
    }

    @Test
    void givenSameExpressionInstanceTwice_whenFormatted_thenBothNumbered() {

        final Expression a = f("a");

        assertEquals(
                "[F] OR\n" +
                        "    [F] a #1\n" +
                        "    [F] a #2",
                formatted(or("OR", a, a).evaluate(defaults()))
        );
    }

    // ------------------------------------------------------------------------
    // Rendering of limits
    // ------------------------------------------------------------------------

    @Test
    void givenCollapsedEntry_whenLines_thenCountAndNonZeroResultsShown() {

        assertEquals("        (+6 more: 1 passed, 3 failed, 2 skipped)", lineOf(new Collapsed(1, results(1, 3, 2))));
        assertEquals("        (+5 more: 5 failed)", lineOf(new Collapsed(1, results(0, 5, 0))));
    }

    @Test
    void givenEntryDeeperThanIndentLimit_whenLines_thenIndentCappedAndDepthTagged() {

        final Completed entry = new Completed(12, ConditionName.of("a"), FAILED, true);

        assertEquals(" ".repeat(40) + "+2 [F] a (1ms)", lineOf(entry));
    }

    @Test
    void givenLongName_whenLines_thenNameShortenedAndTimingAndMarkerKept() {

        final String line = lineOf(new RootCause(1, ConditionName.of("n".repeat(300)), FAILED, 1, 1));

        assertEquals(120, line.length());
        assertTrue(line.endsWith("n... (1ms)  <-- Root cause"), line);
    }

    @Test
    void givenLongSkippedName_whenLines_thenNameShortenedAndSkippedKept() {

        final String line = lineOf(new Skipped(1, ConditionName.of("n".repeat(300)), skipped()));

        assertEquals(120, line.length());
        assertTrue(line.endsWith("n... (skipped)"), line);
    }

    // ------------------------------------------------------------------------
    // Limits of evaluated expressions
    // ------------------------------------------------------------------------

    @Test
    void givenConfiguredMaxChildren_whenOf_thenRemainderCollapsedAtConfiguredLimit() {

        final TreeConfiguration configuration = CONFIGURATION.withMaximumChildren(2);
        final Evaluation evaluation = or("OR", f("a1"), f("a2"), f("a3"), f("a4")).evaluate(defaults());

        final List<TreeEntry> entries = entriesOf(evaluation, configuration);

        assertCollapsed(1, 0, 2, 0, entries.getLast());
    }

    @Test
    void givenMoreChildrenThanLimit_whenFormatted_thenRemainderCounted() {

        final Expression[] children = IntStream.rangeClosed(1, 15).mapToObj(i -> f("a" + i)).toArray(Expression[]::new);

        final String tree = formatted(or("OR", children).evaluate(defaults()));

        assertTrue(tree.contains("    [F] a10\n        (+5 more: 5 failed)"), tree);
        assertFalse(tree.contains("a11"), tree);
    }

    @Test
    void givenRootCauseBeyondChildLimit_whenFormatted_thenRootCauseStillShown() {

        final List<Expression> children = new ArrayList<>(
                IntStream.rangeClosed(1, 12).mapToObj(i -> t("t" + i)).toList()
        );
        children.add(f("x"));
        children.add(t("y1"));
        children.add(t("y2"));

        final String tree = formatted(and("AND", children.toArray(Expression[]::new)).evaluate(defaults()));

        assertTrue(
                tree.endsWith(
                        "    [T] t10\n" +
                                "        (+2 more: 2 passed)\n" +
                                "    [F] x  <-- Root cause\n" +
                                "        (+2 more: 2 skipped)"
                ), tree
        );
    }

    @Test
    void givenMoreEvaluationsThanLineLimit_whenOf_thenNodesLimitedAndRemainderCounted() {

        final Evaluation evaluation = or(
                "OR", repeat(
                        10, () ->
                                or(
                                        "OR", repeat(
                                                10, () ->
                                                        or("OR", repeat(10, () -> f("f")))
                                        )
                                )
                )
        ).evaluate(defaults());

        final List<TreeEntry> entries = entriesOf(evaluation, CONFIGURATION);

        assertTrue(entries.stream().filter(Completed.class::isInstance).count() <= CONFIGURATION.maximumLines());
        assertTrue(entries.stream().anyMatch(Collapsed.class::isInstance));
    }

    @Test
    void givenUnmarkedCompoundBelowIndentLimit_whenOf_thenChildrenCounted() {

        final List<TreeEntry> entries = entriesOf(orChain(12).evaluate(defaults()), CONFIGURATION);

        assertCollapsed(11, 0, 2, 0, entries.getLast());
    }

    @Test
    void givenRootCauseBelowIndentLimit_whenFormatted_thenRootCauseShownWithDepthTag() {

        final String tree = formatted(andChain(12).evaluate(defaults()));

        assertTrue(tree.endsWith(" ".repeat(40) + "+2 [F] leaf  <-- Root cause"), tree);
    }

    @Test
    void givenRootCauseBelowMaximumDepth_whenFormatted_thenMiddleElidedAndRootCauseShown() {

        final String tree = formatted(andChain(60).evaluate(defaults()));
        final String indent = " ".repeat(40);

        assertTrue(
                tree.endsWith(
                        indent + "+41     (+9 levels)\n" +
                                indent + "+50 [F] leaf  <-- Root cause"
                ),
                tree
        );
        assertFalse(tree.contains("AND9"), tree);
    }

    @Test
    void givenRootCauseFarBelowMaximumDepth_whenOf_thenEntriesBounded() {

        final TreeConfiguration configuration = CONFIGURATION.withMaximumDepth(10);
        final Evaluation evaluation = andChain(Evaluation.MAXIMUM_DEPTH).evaluate(defaults());

        final List<TreeEntry> entries = entriesOf(evaluation, configuration);

        final Elided elided = assertInstanceOf(Elided.class, entries.get(entries.size() - 2));

        assertEquals(11, elided.depth());
        assertEquals(89, elided.evaluations().size());
        assertEquals(100, entries.getLast().depth());
        assertTrue(entries.size() < 30, String.valueOf(entries.size()));
    }

    @Test
    void givenRootCauseOneLevelBelowMaximumDepth_whenOf_thenNoLevelsElided() {

        final List<TreeEntry> entries = entriesOf(andChain(51).evaluate(defaults()), CONFIGURATION);

        assertFalse(entries.stream().anyMatch(Elided.class::isInstance));
        assertEquals(51, entries.getLast().depth());
    }

    @Test
    void givenUnmarkedCompoundAtMaximumDepth_whenOf_thenChildrenCounted() {

        final TreeConfiguration configuration = CONFIGURATION.withMaximumDepth(1);
        final Evaluation evaluation = or("OR", and("B", t("x"), f("y")), t("a")).evaluate(defaults());

        final List<TreeEntry> entries = entriesOf(evaluation, configuration);

        assertCollapsed(2, 1, 1, 0, entries.get(2));
    }

    @Test
    void givenElided_whenLine_thenLevelsCountedAndAlignedWithNames() {
        assertEquals("        (+3 levels)", lineOf(new Elided(1, Collections.nCopies(3, FAILED))));
        assertEquals("        (+1 level)", lineOf(new Elided(1, List.of(FAILED))));
    }

    // ------------------------------------------------------------------------
    // Styles
    // ------------------------------------------------------------------------

    @Test
    void givenCustomStyle_whenRender_thenStyleDecidesHowLinesLook() {

        final TreeStyle style = new DefaultTreeStyle() {

            @Override
            public Block rootCause(final Description name, final Evaluation evaluation, final int number, final int total) {
                return Line.of(name.toString()).prefix("[F] ").suffix("  <-- You shall not pass!");
            }

            @Override
            public String indent(final int depth) {
                return "  ".repeat(depth);
            }
        };

        final Block tree = Tree.of(and("AND", f("balrog"), t("gandalf")).evaluate(defaults()), CONFIGURATION.withStyle(style));

        assertEquals(
                "[F] AND\n" +
                        "  [F] balrog  <-- You shall not pass!\n" +
                        "  [-] gandalf (skipped)",
                withoutDurations(tree.render(Space.of(WIDTH)).toString())
        );
    }

    @Test
    void givenContentWithSeveralLines_whenRender_thenEveryLineBesideIndentation() {

        final TreeStyle style = new DefaultTreeStyle() {

            @Override
            public Block skipped(final Description name, final SkippableEvaluation.Skipped skipped) {
                return Blocks.fixed(Lines.of(name.toString(), "(skipped)"));
            }
        };

        assertEquals(
                Lines.of("    b", "    (skipped)"),
                Tree.of(List.of(new Skipped(1, ConditionName.of("b"), skipped())), style).render(Space.of(WIDTH))
        );
    }

    @Test
    void givenNegativeIndentWidth_whenDefaultTreeStyle_thenExceptionThrown() {
        assertThrows(IllegalArgumentException.class, () -> new DefaultTreeStyle(-1, 10, 10));
    }

    // Passed, failed and skipped evaluations, in that order
    private static List<SkippableEvaluation> results(final int passed, final int failed, final int skipped) {

        final List<SkippableEvaluation> results = new ArrayList<>();

        results.addAll(Collections.nCopies(passed, new Evaluated(t("t").evaluate(defaults()))));
        results.addAll(Collections.nCopies(failed, new Evaluated(FAILED)));
        results.addAll(Collections.nCopies(skipped, skipped()));

        return results;
    }

    private static SkippableEvaluation.Skipped skipped() {
        return SkippableEvaluation.Skipped.of(t("b"), SkipCause.of(FAILED));
    }

    private static void assertCollapsed(
            final int depth,
            final int passed,
            final int failed,
            final int skipped,
            final TreeEntry entry
    ) {

        final Collapsed collapsed = assertInstanceOf(Collapsed.class, entry);

        assertEquals(depth, collapsed.depth());
        assertEquals(
                results(passed, failed, skipped).stream().map(TreeTest::result).toList(),
                collapsed.evaluations().stream().map(TreeTest::result).toList()
        );
    }

    private static String result(final SkippableEvaluation evaluation) {
        return switch (evaluation) {
            case Evaluated(Evaluation evaluated) ->
                    evaluated.isTrue() ? "passed" : "failed";
            case SkippableEvaluation.Skipped ignored -> "skipped";
        };
    }

    private static String lineOf(final TreeEntry entry) {
        return Tree.of(List.of(entry), CONFIGURATION.style()).render(Space.of(WIDTH)).toString();
    }

    private static List<String> lines(final Block tree) {
        return tree.render(Space.of(WIDTH)).toString().lines().toList();
    }

    private static Expression[] repeat(final int count, final java.util.function.Supplier<Expression> expression) {
        return IntStream.range(0, count).mapToObj(i -> expression.get()).toArray(Expression[]::new);
    }

    // OR(f, OR(f, ... OR(f, leaf))), which fails without a single root cause
    private static Expression orChain(final int depth) {
        return depth == 0 ? f("leaf") : or("OR" + depth, f("f" + depth), orChain(depth - 1));
    }

    // AND(t, AND(t, ... AND(t, leaf))), whose root cause is the deepest leaf
    private static Expression andChain(final int depth) {
        return depth == 0 ? f("leaf") : and("AND" + depth, t("t" + depth), andChain(depth - 1));
    }

    private static List<TreeEntry> entriesOf(final Evaluation evaluation, final TreeConfiguration configuration) {
        return new TreePlanner().plan(evaluation, evaluation.cause().traces(), configuration.limits());
    }

    private static Block treeOf(final Evaluation evaluation) {
        return Tree.of(evaluation, CONFIGURATION);
    }

    // The tree without its elapsed times
    private static String formatted(final Evaluation evaluation) {

        return withoutDurations(String.join("\n", lines(treeOf(evaluation))));
    }

    @Test
    void givenVeryWideAndDeepIndentation_whenIndent_thenAtMostMaximumWidth() {

        final DefaultTreeStyle style = new DefaultTreeStyle(Integer.MAX_VALUE, Integer.MAX_VALUE, 10);

        assertEquals(Block.MAXIMUM_WIDTH, style.indent(1).length());
        assertEquals(Block.MAXIMUM_WIDTH + "+1 ".length(), style.indent(2).length());
    }

    @Test
    void givenDeepIndentation_whenIndentBeyondMaximumWidth_thenDepthTagged() {

        final DefaultTreeStyle style = new DefaultTreeStyle(4, Integer.MAX_VALUE, 10);

        assertEquals(Block.MAXIMUM_WIDTH, style.indent(Block.MAXIMUM_WIDTH / 4).length());
        assertTrue(style.indent(Block.MAXIMUM_WIDTH / 4 + 3).endsWith("+3 "));
    }

    @Test
    void givenContentWithoutLines_whenRender_thenOnlyIndentationShown() {

        final TreeStyle style = new DefaultTreeStyle() {

            @Override
            public Block skipped(final Description name, final SkippableEvaluation.Skipped skipped) {
                return Blocks.fixed(Lines.empty());
            }
        };

        assertEquals(Lines.of("    "), Tree.of(List.of(new Skipped(1, ConditionName.of("b"), skipped())), style).render(Space.of(WIDTH)));
    }

    @Test
    void givenNegativeMaximumIndentDepth_whenDefaultTreeStyle_thenExceptionThrown() {
        assertThrows(IllegalArgumentException.class, () -> new DefaultTreeStyle(4, -1, 10));
    }

    @Test
    void givenRootCausesInSeparateBranchesBelowMaximumDepth_whenRender_thenEachUnderItsOwnBranch() {

        final TreeConfiguration configuration = CONFIGURATION.withMaximumDepth(1);
        final Evaluation evaluation = majority(
                "MAJORITY",
                and("A1", and("A2", f("x"))),
                and("B1", and("B2", f("y"))),
                t("z")
        ).evaluate(defaults());

        assertEquals(
                "[F] MAJORITY\n" +
                        "    [F] A1\n" +
                        "            (+1 level)\n" +
                        "            [F] x  <-- Root cause 1\n" +
                        "    [F] B1\n" +
                        "            (+1 level)\n" +
                        "            [F] y  <-- Root cause 2\n" +
                        "    [-] z (skipped)",
                withoutDurations(Tree.of(evaluation, configuration).render(Space.of(WIDTH)).toString())
        );
    }

    @Test
    void givenCompoundAtMaximumDepthThatIsItsOwnRootCause_whenRender_thenShownAsRootCause() {

        final TreeConfiguration configuration = CONFIGURATION.withMaximumDepth(1);
        final Evaluation evaluation = and("AND", or("OR")).evaluate(defaults());

        assertEquals(
                "[F] AND\n" +
                        "    [F] OR  <-- Root cause",
                withoutDurations(Tree.of(evaluation, configuration).render(Space.of(WIDTH)).toString())
        );
    }

    @Test
    void givenSkippedCompoundAtMaximumDepth_whenRender_thenChildrenCollapsed() {

        final TreeConfiguration configuration = CONFIGURATION.withMaximumDepth(1);
        final Evaluation evaluation = and("AND", f("x"), and("B", or("C", t("y")), t("z"))).evaluate(defaults());

        assertEquals(
                "[F] AND\n" +
                        "    [F] x  <-- Root cause\n" +
                        "    [-] B (skipped)\n" +
                        "            (+2 more: 2 skipped)",
                withoutDurations(Tree.of(evaluation, configuration).render(Space.of(WIDTH)).toString())
        );
    }

    @Test
    void givenNegativeMinimumNameWidth_whenDefaultTreeStyle_thenExceptionThrown() {
        assertThrows(IllegalArgumentException.class, () -> new DefaultTreeStyle(4, 10, -1));
    }

    // ------------------------------------------------------------------------
    // Maximum number of root causes
    // ------------------------------------------------------------------------

    private static List<String> linesWithTwoRootCauses(final Expression expression) {
        return withoutDurations(String.join("\n", lines(Tree.of(
                expression.evaluate(defaults()),
                CONFIGURATION.withMaximumRootCauses(2).withMaximumDepth(1)
        )))).lines().toList();
    }

    // Fails because one more expression than expected passed, so each one of
    // them is a root cause
    private static Expression tooManyPassed(final String name, final Expression... passing) {
        return ExactlyExpression.named(name, passing.length - 1, List.of(passing));
    }

    @Test
    void givenMoreRootCausesThanMaximum_whenOf_thenRestAreCounted() {
        assertEquals(
                List.of(
                        "[F] Fellowship",
                        "    [T] a  <-- Root cause 1",
                        "    [T] b  <-- Root cause 2",
                        "        (+3 more: 3 passed)"
                ),
                linesWithTwoRootCauses(tooManyPassed("Fellowship", t("a"), t("b"), t("c"), t("d"), t("e")))
        );
    }

    @Test
    void givenHiddenRootCauseInShownParent_whenOf_thenCountedUnderParent() {
        assertEquals(
                List.of(
                        "[F] Fellowship",
                        "    [T] a  <-- Root cause 1",
                        "    [T] b  <-- Root cause 2",
                        "    [T] OR",
                        "            (+2 more: 1 passed, 1 skipped)"
                ),
                linesWithTwoRootCauses(tooManyPassed("Fellowship", t("a"), t("b"), or("OR", t("c"), f("d"))))
        );
    }

    @Test
    void givenHiddenRootCausesBelowMaximumDepth_whenOf_thenCountedAfterShownRootCauses() {
        assertEquals(
                List.of(
                        "[F] OR",
                        "    [F] Fellowship",
                        "        [T] a  <-- Root cause 1",
                        "        [T] b  <-- Root cause 2",
                        "            (+2 more: 2 passed)"
                ),
                linesWithTwoRootCauses(or("OR", tooManyPassed("Fellowship", t("a"), t("b"), t("c"), t("d"))))
        );
    }

    @Test
    void givenThousandsOfRootCauses_whenOf_thenTreeStaysShort() {

        final Evaluation evaluation = tooManyPassed("Fellowship", repeat(3001, () -> t("t"))).evaluate(defaults());

        assertEquals(3001, evaluation.cause().traces().size());

        // The parent, 100 root causes, and the count of the rest
        assertEquals(102, lines(treeOf(evaluation)).size());
    }

    @Test
    void givenSameNamesBelowMaximumDepth_whenOf_thenRootCauseIsNumbered() {

        final Evaluation evaluation = and("AND1", and("AND2", t("a"), f("a"))).evaluate(defaults());
        final Block tree = Tree.of(evaluation, CONFIGURATION.withMaximumDepth(1));

        assertEquals(
                List.of("[F] AND1", "    [F] AND2", "        [F] a #2  <-- Root cause"),
                withoutDurations(tree.render(Space.of(WIDTH)).toString()).lines().toList()
        );
    }
}
