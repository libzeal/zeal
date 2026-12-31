package io.github.libzeal.zeal.report.formatter.text.block;

import io.github.libzeal.zeal.logic.evaluation.Cause;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.report.formatter.FormatConfiguration;
import io.github.libzeal.zeal.report.formatter.text.TextFormatter;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static io.github.libzeal.zeal.report.test.NamedExpressions.*;
import static org.junit.jupiter.api.Assertions.*;

class BlocksTest {

    // -------------------------------------------------------------------------
    // render
    // -------------------------------------------------------------------------

    @Test
    void givenBlocks_whenRender_thenStackedInOrderWithFullWidth() {

        final Block width = space -> Lines.of(String.valueOf(space.width()));

        assertEquals(
                Lines.of("a", "40", "b", "c"),
                Blocks.stacked()
                        .add(Line.of("a"))
                        .add(width)
                        .addAll(List.of(Line.of("b"), Line.of("c")))
                        .render(Space.of(40))
        );
    }

    @Test
    void givenNoBlocks_whenRender_thenEmpty() {
        assertEquals(Lines.empty(), Blocks.stacked().render(Space.of(40)));
    }

    // -------------------------------------------------------------------------
    // addIf
    // -------------------------------------------------------------------------

    @Test
    void givenCondition_whenAddIf_thenBlockOnlyCreatedIfTrue() {
        assertEquals(
                Lines.of("a"),
                Blocks.stacked()
                        .addIf(true, () -> Line.of("a"))
                        .addIf(false, () -> fail("The block should not be created"))
                        .render(Space.of(40))
        );
    }

    // -------------------------------------------------------------------------
    // indented
    // -------------------------------------------------------------------------

    @Test
    void givenFailedEvaluation_whenRebuiltFromBlocks_thenSameAsDetailedFormatter() {

        final Evaluation evaluation = and("AND", t("first"), f("second")).evaluate(defaults());
        final Cause.Trace trace = evaluation.cause().traces().getFirst();
        final String detailed = new TextFormatter().format(evaluation, FormatConfiguration.defaults()).text();

        final Table rootCause = Table.dividedBy(Divider.onlyFirstLine(" : "))
                .row("Expression", Paragraph.of(trace.rootCause().name().toString()))
                .row("Expected", Paragraph.of(trace.expected().toString()))
                .row("Actual", Paragraph.of(trace.actual().toString()))
                .rowIf(trace.hint().isPresent(), () -> Table.Row.of("Hint", Paragraph.of(trace.hint().orElseThrow().toString())))
                .row("Cause trace", Paragraph.of(trace.toString()));

        final String rebuilt = Section.of(Blocks.indented(2, rootCause))
                .heading("Root Cause:")
                .spaceAbove(1)
                .spaceBelow(1)
                .render(Space.of(120))
                .toString();

        assertTrue(detailed.contains("\n" + rebuilt + "\n"), detailed);
    }

    // -------------------------------------------------------------------------
    // longestFit
    // -------------------------------------------------------------------------

    private static Paragraph hobbits(final int length) {

        final String hobbits = "Frodo Sam Merry Pippin";

        return Paragraph.of(Run.exact("<" + hobbits.substring(0, Math.min(length, hobbits.length())) + ">"));
    }

    @Test
    void givenWholeFits_whenLongestFit_thenWhole() {

        final Block block = Blocks.longestFit(1, BlocksTest::hobbits, Line.of("otherwise"));

        assertEquals(Lines.of("<Frodo Sam Merry Pippin>"), block.render(Space.of(24)));
    }

    @Test
    void givenWholeDoesNotFit_whenLongestFit_thenLongestThatFits() {

        final Block block = Blocks.longestFit(1, BlocksTest::hobbits, Line.of("otherwise"));

        assertEquals(Lines.of("<Frodo Sam Mer>"), block.render(Space.of(15)));
    }

    @Test
    void givenShortestDoesNotFit_whenLongestFit_thenOtherwise() {

        final Block block = Blocks.longestFit(1, length -> Paragraph.of("Not all those who wander"), Line.of("otherwise"));

        assertEquals(Lines.of("otherwise"), block.render(Space.of(15)));
    }

    @Test
    void givenNoLines_whenLongestFit_thenExceptionThrown() {
        assertThrows(IllegalArgumentException.class, () -> Blocks.longestFit(0, BlocksTest::hobbits, Line.of("otherwise")));
    }

    // -------------------------------------------------------------------------
    // bounded
    // -------------------------------------------------------------------------

    @Test
    void givenSpaceWithinBounds_whenBounded_thenWidthOfSpaceUsed() {
        assertEquals(Lines.of("Frodo", "Sam"), Blocks.bounded(3, 20, Paragraph.of("Frodo Sam")).render(Space.of(8)));
    }

    @Test
    void givenSpaceOutsideBounds_whenBounded_thenNearestBoundUsed() {
        assertEquals(Lines.of("Frodo Sam"), Blocks.bounded(9, 20, Paragraph.of("Frodo Sam")).render(Space.of(5)));
        assertEquals(Lines.of("Frodo", "Sam"), Blocks.bounded(3, 8, Paragraph.of("Frodo Sam")).render(Space.of(50)));
    }

    @Test
    void givenMinimumGreaterThanMaximum_whenBounded_thenExceptionThrown() {

        final Block content = Paragraph.of("Frodo");

        assertThrows(IllegalArgumentException.class, () -> Blocks.bounded(5, 4, content));
    }
}
