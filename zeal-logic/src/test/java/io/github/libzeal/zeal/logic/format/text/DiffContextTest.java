package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.Diff;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DiffContextTest {

    private static final String START = "The quick brown fox jumps over the lazy dog ";

    @Test
    void givenUnchangedTextNotNextToChange_whenCut_thenNotCut() {
        assertEquals(Optional.empty(), DiffContext.cut(100, position -> true, false, false, 20));
    }

    @Test
    void givenUnchangedTextFollowingChange_whenCut_thenStartKept() {
        assertEquals(Optional.of(new DiffContext.Cut(20, 100)), DiffContext.cut(100, position -> true, true, false, 20));
    }

    @Test
    void givenUnchangedTextPrecedingChange_whenCut_thenEndKept() {
        assertEquals(Optional.of(new DiffContext.Cut(0, 80)), DiffContext.cut(100, position -> true, false, true, 20));
    }

    @Test
    void givenUnchangedTextBetweenChanges_whenCut_thenStartAndEndKept() {
        assertEquals(Optional.of(new DiffContext.Cut(20, 80)), DiffContext.cut(100, position -> true, true, true, 20));
    }

    @Test
    void givenTooFewCharactersLeftOut_whenCut_thenNotCut() {
        assertEquals(Optional.empty(), DiffContext.cut(29, position -> true, false, true, 20));
        assertEquals(Optional.of(new DiffContext.Cut(0, 10)), DiffContext.cut(30, position -> true, false, true, 20));
    }

    @Test
    void givenCutNotAllowedAtContext_whenCut_thenFewerCharactersKept() {
        assertEquals(
                Optional.of(new DiffContext.Cut(18, 100)),
                DiffContext.cut(100, position -> position != 19 && position != 20, true, false, 20)
        );
    }

    @Test
    void givenDiff_whenText_thenUnchangedTextCutToContext() {

        final Diff.Pair pair = Diff.between(START + "far", START + "low");

        assertEquals("...s over the lazy dog far", DiffContext.text(pair.expected()));
    }

    @Test
    void givenNegatedDiff_whenText_thenCutInsideMarkers() {

        final Diff.Pair pair = Diff.between(START + "far", START + "low");

        assertEquals("not[...s over the lazy dog far]", DiffContext.text(new Description.Negated(pair.expected())));
    }

    @Test
    void givenOtherDescription_whenText_thenItsText() {
        assertEquals("Frodo", DiffContext.text(Description.of("Frodo")));
    }

    @Test
    void givenTextAddedToEndOfActual_whenTextOfExpectedAlone_thenNotCut() {

        final Diff.Pair pair = Diff.between(START, START + "far");

        assertEquals(START, DiffContext.text(pair.expected()));
    }

    @Test
    void givenTextAddedToEndOfActual_whenTexts_thenBothCut() {

        final Diff.Pair pair = Diff.between(START, START + "far");

        assertEquals(
                new DiffContext.Texts("...s over the lazy dog ", "...s over the lazy dog far"),
                DiffContext.texts(pair.expected(), pair.actual())
        );
    }

    @Test
    void givenNegatedPair_whenTexts_thenBothCutFromPair() {

        final Diff.Pair pair = Diff.between(START, START + "far");

        assertEquals(
                new DiffContext.Texts("not[...s over the lazy dog ]", "...s over the lazy dog far"),
                DiffContext.texts(new Description.Negated(pair.expected()), pair.actual())
        );
    }

    @Test
    void givenUnpairedDescriptions_whenTexts_thenEachTextAlone() {
        assertEquals(
                new DiffContext.Texts("Frodo", "Sam"),
                DiffContext.texts(Description.of("Frodo"), Description.of("Sam"))
        );
    }

    @Test
    void givenTextLeftOutNextToCut_whenText_thenSingleEllipsis() {

        final String start = "a".repeat(10_100) + START;
        final Diff.Pair pair = Diff.between(start + "far", start + "low");

        assertEquals("...s over the lazy dog far", DiffContext.text(pair.expected()));
    }

    @Test
    void givenDiffsOfDifferentPairs_whenTexts_thenEachTextAlone() {

        final Diff expected = Diff.between(START + "far", START).expected();
        final Diff actual = Diff.between(START, START + "near").actual();

        assertEquals(
                new DiffContext.Texts(DiffContext.text(expected), DiffContext.text(actual)),
                DiffContext.texts(expected, actual)
        );
    }

    @Test
    void givenNegatedActualOfPair_whenTexts_thenBothCutFromPair() {

        final Diff.Pair pair = Diff.between(START, START + "far");

        assertEquals(
                new DiffContext.Texts("...s over the lazy dog ", "not[...s over the lazy dog far]"),
                DiffContext.texts(pair.expected(), new Description.Negated(pair.actual()))
        );
    }

    @Test
    void givenDiffAndOtherDescription_whenTexts_thenEachTextAlone() {

        final Diff expected = Diff.between(START, START + "far").expected();

        assertEquals(
                new DiffContext.Texts(DiffContext.text(expected), "Sam"),
                DiffContext.texts(expected, Description.of("Sam"))
        );
    }
}
