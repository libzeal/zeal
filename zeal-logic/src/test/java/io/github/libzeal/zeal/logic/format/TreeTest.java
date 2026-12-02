package io.github.libzeal.zeal.logic.format;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.format.Tree.Node;
import io.github.libzeal.zeal.logic.format.Tree.SkippedNode;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;

import static io.github.libzeal.zeal.logic.format.FormatFixtures.failingParentWithRootCauses;
import static io.github.libzeal.zeal.logic.format.FormatFixtures.withoutDurations;
import static io.github.libzeal.zeal.logic.test.NamedExpressions.*;
import static org.junit.jupiter.api.Assertions.*;

class TreeTest {

    // ------------------------------------------------------------------------
    // Tree#lines
    // ------------------------------------------------------------------------

    @Test
    void givenEntries_whenLines_thenIndentedByDepthUnderHeading() {

        final Tree tree = new Tree(List.of(
                new Node(0, false, "parent", Duration.ofMillis(20), null),
                new Node(1, false, "child", Duration.ofMillis(10), Tree.ROOT_CAUSE),
                new SkippedNode(1, "next"),
                new SkippedNode(2, "nested")
        ));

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

        final Tree tree = new Tree(List.of(new Node(0, true, "a", Duration.ofMillis(1), null)));

        assertEquals("[T] a (1ms)", tree.lines().getLast());
    }

    // ------------------------------------------------------------------------
    // Tree#of
    // ------------------------------------------------------------------------

    @Test
    void givenFailingRootWithoutChildren_whenOf_thenRootNotMarked() {

        final Tree tree = treeOf(f("a").evaluate());

        assertNull(((Node) tree.entries().getFirst()).marker());
    }

    @Test
    void givenShortCircuitedAnd_whenOf_thenRootCauseMarkedAndRestSkipped() {

        final List<Tree.Entry> entries = treeOf(and("AND", f("a"), t("b")).evaluate()).entries();

        assertEquals(3, entries.size());
        assertEquals(Tree.ROOT_CAUSE, ((Node) entries.get(1)).marker());
        assertEquals(new SkippedNode(1, "b"), entries.get(2));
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

    private static Tree treeOf(final Evaluation evaluation) {
        return Tree.of(evaluation, evaluation.cause().traces(), DisplayNames.of(evaluation));
    }

    // The tree without its heading or elapsed times
    private static String formatted(final Evaluation evaluation) {

        final List<String> lines = treeOf(evaluation).lines();

        return withoutDurations(String.join("\n", lines.subList(1, lines.size())));
    }
}
