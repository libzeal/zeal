package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.evaluation.*;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Evaluated;
import io.github.libzeal.zeal.logic.format.text.Tree.Collapsed;
import io.github.libzeal.zeal.logic.format.text.Tree.Completed;
import io.github.libzeal.zeal.logic.format.text.Tree.Elided;
import io.github.libzeal.zeal.logic.format.text.Tree.Skipped;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import static io.github.libzeal.zeal.logic.format.text.FormatFixtures.*;
import static io.github.libzeal.zeal.logic.test.NamedExpressions.*;
import static org.junit.jupiter.api.Assertions.*;

class TreeTest {

    private static final TextConfiguration CONFIGURATION = TextConfiguration.defaults();
    private static final Rationale RATIONALE = new SimpleRationale("expected", "actual");

    // ------------------------------------------------------------------------
    // Tree#lines
    // ------------------------------------------------------------------------

    @Test
    void givenEntries_whenLines_thenIndentedByDepthUnderHeading() {

        final Evaluation child = new TerminalEvaluation(false, "child", RATIONALE, Duration.ofMillis(10));
        final Evaluation parent = parentOf(
                Duration.ofMillis(20), DirectCause.of(child),
                new Evaluated(child),
                new SkippableEvaluation.Skipped(or("next", t("nested")), DirectCause.of(child))
        );
        final Tree tree = treeOf(parent);

        assertEquals(
                List.of(
                        "Evaluation:",
                        "[F] parent (20ms)",
                        "    [F] child (10ms)  <-- Root cause",
                        "    [-] next (skipped)",
                        "        [-] nested (skipped)"
                ),
                tree.lines()
        );
    }

    @Test
    void givenPassingNode_whenLines_thenMarkedTrue() {

        final Tree tree = treeOf(new TerminalEvaluation(true, "a", RATIONALE, Duration.ofMillis(1)));

        assertEquals(List.of("Evaluation:", "[T] a (1ms)"), tree.lines());
    }

    // ------------------------------------------------------------------------
    // Tree#of
    // ------------------------------------------------------------------------

    @Test
    void givenFailingRootWithoutChildren_whenOf_thenRootNotMarked() {

        final Tree tree = treeOf(f("a").evaluate());

        assertNull(((Completed) tree.entries().getFirst()).marker());
    }

    @Test
    void givenShortCircuitedAnd_whenOf_thenRootCauseMarkedAndRestSkipped() {

        final List<Tree.Entry> entries = treeOf(and("AND", f("a"), t("b")).evaluate()).entries();

        assertEquals(3, entries.size());
        assertEquals(Tree.ROOT_CAUSE, ((Completed) entries.get(1)).marker());
        assertEquals(new Skipped(1, "b"), entries.get(2));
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
                formatted(or("OR", f("a"), f("a")).evaluate())
        );
    }

    @Test
    void givenDuplicateSkippedSibling_whenFormatted_thenSkippedSiblingNumbered() {
        assertEquals(
                "[F] AND\n" +
                        "    [F] a #1  <-- Root cause\n" +
                        "    [-] a #2 (skipped)",
                formatted(and("AND", f("a"), t("a")).evaluate())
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
                formatted(and("AND", f("f1"), or("OR", t("b"), t("b"))).evaluate())
        );
    }

    @Test
    void givenUniqueSiblings_whenFormatted_thenNamesUnchanged() {
        assertEquals(
                "[F] OR\n" +
                        "    [F] a\n" +
                        "    [F] b",
                formatted(or("OR", f("a"), f("b")).evaluate())
        );
    }

    @Test
    void givenPassingCompoundDecidedByChild_whenFormatted_thenChildMarked() {
        assertEquals(
                "[T] OR\n" +
                        "    [F] a\n" +
                        "    [T] b  <-- Decided by",
                formatted(or("OR", f("a"), t("b")).evaluate())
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
                formatted(or("OR", and("AND", f("a")), f("a")).evaluate())
        );
    }

    @Test
    void givenSameExpressionInstanceTwice_whenFormatted_thenBothNumbered() {

        final Expression a = f("a");

        assertEquals(
                "[F] OR\n" +
                        "    [F] a #1\n" +
                        "    [F] a #2",
                formatted(or("OR", a, a).evaluate())
        );
    }

    // ------------------------------------------------------------------------
    // Rendering of limits
    // ------------------------------------------------------------------------

    @Test
    void givenCollapsedEntry_whenLines_thenCountAndNonZeroResultsShown() {

        assertEquals("        (+6 more: 1 passed, 3 failed, 2 skipped)", new Collapsed(1, 1, 3, 2).line(CONFIGURATION));
        assertEquals("        (+5 more: 5 failed)", new Collapsed(1, 0, 5, 0).line(CONFIGURATION));
    }

    @Test
    void givenEntryDeeperThanIndentLimit_whenLines_thenIndentCappedAndDepthTagged() {

        final Completed entry = new Completed(12, false, "a", Duration.ofMillis(1), null);

        assertEquals(" ".repeat(40) + "+2 [F] a (1ms)", entry.line(CONFIGURATION));
    }

    @Test
    void givenLongName_whenLines_thenNameShortenedAndTimingAndMarkerKept() {

        final String line = new Completed(1, false, "n".repeat(300), Duration.ofMillis(1), Tree.ROOT_CAUSE).line(CONFIGURATION);

        assertEquals(120, line.length());
        assertTrue(line.endsWith("n... (1ms)  <-- Root cause"), line);
    }

    @Test
    void givenLongSkippedName_whenLines_thenNameShortenedAndSkippedKept() {

        final String line = new Skipped(1, "n".repeat(300)).line(CONFIGURATION);

        assertEquals(120, line.length());
        assertTrue(line.endsWith("n... (skipped)"), line);
    }

    // ------------------------------------------------------------------------
    // Limits of evaluated expressions
    // ------------------------------------------------------------------------

    @Test
    void givenConfiguredMaxChildren_whenOf_thenRemainderCollapsedAtConfiguredLimit() {

        final TextConfiguration configuration = new TextConfiguration(
                CONFIGURATION.maximumLineWidth(),
                CONFIGURATION.rootCauses(),
                new TextConfiguration.TreeConfiguration(2, 200, 50, 10, 10),
                CONFIGURATION.diffFormatter()
        );
        final Evaluation evaluation = or("OR", f("a1"), f("a2"), f("a3"), f("a4")).evaluate();

        final List<Tree.Entry> entries = Tree.of(evaluation, evaluation.cause().traces(), configuration).entries();

        assertEquals(new Collapsed(1, 0, 2, 0), entries.getLast());
    }

    @Test
    void givenMoreChildrenThanLimit_whenFormatted_thenRemainderCounted() {

        final Expression[] children = IntStream.rangeClosed(1, 15).mapToObj(i -> f("a" + i)).toArray(Expression[]::new);

        final String tree = formatted(or("OR", children).evaluate());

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

        final String tree = formatted(and("AND", children.toArray(Expression[]::new)).evaluate());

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
        ).evaluate();

        final List<Tree.Entry> entries = treeOf(evaluation).entries();

        assertTrue(entries.stream().filter(Completed.class::isInstance).count() <= CONFIGURATION.tree().maximumLines());
        assertTrue(entries.stream().anyMatch(Collapsed.class::isInstance));
    }

    @Test
    void givenUnmarkedCompoundBelowIndentLimit_whenOf_thenChildrenCounted() {

        final List<Tree.Entry> entries = treeOf(orChain(12).evaluate()).entries();

        assertEquals(new Collapsed(11, 0, 2, 0), entries.getLast());
    }

    @Test
    void givenRootCauseBelowIndentLimit_whenFormatted_thenRootCauseShownWithDepthTag() {

        final String tree = formatted(andChain(12).evaluate());

        assertTrue(tree.endsWith(" ".repeat(40) + "+2 [F] leaf  <-- Root cause"), tree);
    }

    @Test
    void givenRootCauseBelowMaximumDepth_whenFormatted_thenMiddleElidedAndRootCauseShown() {

        final String tree = formatted(andChain(60).evaluate());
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

        final TextConfiguration configuration = new TextConfiguration(
                CONFIGURATION.maximumLineWidth(),
                CONFIGURATION.rootCauses(),
                new TextConfiguration.TreeConfiguration(10, 200, 10, 10, 10),
                CONFIGURATION.diffFormatter()
        );
        final Evaluation evaluation = andChain(Evaluation.MAXIMUM_DEPTH).evaluate();

        final List<Tree.Entry> entries = Tree.of(evaluation, evaluation.cause().traces(), configuration).entries();

        assertEquals(new Elided(11, 89), entries.get(entries.size() - 2));
        assertEquals(100, entries.getLast().depth());
        assertTrue(entries.size() < 30, String.valueOf(entries.size()));
    }

    @Test
    void givenRootCauseOneLevelBelowMaximumDepth_whenOf_thenNoLevelsElided() {

        final List<Tree.Entry> entries = treeOf(andChain(51).evaluate()).entries();

        assertFalse(entries.stream().anyMatch(Elided.class::isInstance));
        assertEquals(51, entries.getLast().depth());
    }

    @Test
    void givenUnmarkedCompoundAtMaximumDepth_whenOf_thenChildrenCounted() {

        final TextConfiguration configuration = new TextConfiguration(
                CONFIGURATION.maximumLineWidth(),
                CONFIGURATION.rootCauses(),
                new TextConfiguration.TreeConfiguration(10, 200, 1, 10, 10),
                CONFIGURATION.diffFormatter()
        );
        final Evaluation evaluation = or("OR", and("B", t("x"), f("y")), t("a")).evaluate();

        final List<Tree.Entry> entries = Tree.of(evaluation, evaluation.cause().traces(), configuration).entries();

        assertEquals(new Collapsed(2, 1, 1, 0), entries.get(2));
    }

    @Test
    void givenElided_whenLine_thenLevelsCountedAndAlignedWithNames() {
        assertEquals("        (+3 levels)", new Elided(1, 3).line(CONFIGURATION));
        assertEquals("        (+1 level)", new Elided(1, 1).line(CONFIGURATION));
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

    private static Tree treeOf(final Evaluation evaluation) {
        return Tree.of(evaluation, evaluation.cause().traces(), CONFIGURATION);
    }

    // The tree without its heading or elapsed times
    private static String formatted(final Evaluation evaluation) {

        final List<String> lines = treeOf(evaluation).lines();

        return withoutDurations(String.join("\n", lines.subList(1, lines.size())));
    }
}
