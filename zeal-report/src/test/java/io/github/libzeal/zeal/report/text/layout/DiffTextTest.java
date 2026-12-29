package io.github.libzeal.zeal.report.text.layout;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.Diff;
import org.junit.jupiter.api.Test;


import static org.junit.jupiter.api.Assertions.assertEquals;

class DiffTextTest {

    private static final String START = "The quick brown fox jumps over the lazy dog ";

    private static final String UNCHANGED = "a".repeat(50) + "b".repeat(50);

    @Test
    void givenNoChanges_whenText_thenWholeTextShown() {
        assertEquals(UNCHANGED, DiffText.of(Diff.between(UNCHANGED, UNCHANGED).expected()));
    }

    @Test
    void givenUnchangedTextFollowingChange_whenText_thenStartKept() {
        assertEquals(
                "X" + "a".repeat(20) + "...",
                DiffText.of(Diff.between("X" + UNCHANGED, "Y" + UNCHANGED).expected())
        );
    }

    @Test
    void givenUnchangedTextPrecedingChange_whenText_thenEndKept() {
        assertEquals(
                "..." + "b".repeat(20) + "X",
                DiffText.of(Diff.between(UNCHANGED + "X", UNCHANGED + "Y").expected())
        );
    }

    @Test
    void givenUnchangedTextBetweenChanges_whenText_thenStartAndEndKept() {
        assertEquals(
                "X" + "a".repeat(20) + "..." + "b".repeat(20) + "X",
                DiffText.of(Diff.between("X" + UNCHANGED + "X", "Y" + UNCHANGED + "Y").expected())
        );
    }

    @Test
    void givenTooFewCharactersLeftOut_whenText_thenNotCut() {

        final String shorter = "a".repeat(29);
        final String longer = "a".repeat(30);

        assertEquals(shorter + "X", DiffText.of(Diff.between(shorter + "X", shorter + "Y").expected()));
        assertEquals("..." + "a".repeat(20) + "X", DiffText.of(Diff.between(longer + "X", longer + "Y").expected()));
    }

    @Test
    void givenCutNotAllowedAtContext_whenText_thenFewerCharactersKept() {

        // The accents join the e before them, so the text cannot be cut
        // between them
        final String unchanged = "a".repeat(18) + "e\u0301\u0301" + "b".repeat(80);

        assertEquals(
                "X" + "a".repeat(18) + "...",
                DiffText.of(Diff.between("X" + unchanged, "Y" + unchanged).expected())
        );
    }

    @Test
    void givenDiff_whenText_thenUnchangedTextCutToContext() {

        final Diff.Pair pair = Diff.between(START + "far", START + "low");

        assertEquals("...s over the lazy dog far", DiffText.of(pair.expected()));
    }

    @Test
    void givenNegatedDiff_whenText_thenCutInsideMarkers() {

        final Diff.Pair pair = Diff.between(START + "far", START + "low");

        assertEquals("not[...s over the lazy dog far]", DiffText.of(new Description.Negated(pair.expected())));
    }

    @Test
    void givenOtherDescription_whenText_thenItsText() {
        assertEquals("Frodo", DiffText.of(Description.of("Frodo")));
    }

    @Test
    void givenTextAddedToEndOfActual_whenTextOfExpectedAlone_thenNotCut() {

        final Diff.Pair pair = Diff.between(START, START + "far");

        assertEquals(START, DiffText.of(pair.expected()));
    }

    @Test
    void givenTextAddedToEndOfActual_whenTexts_thenBothCut() {

        final Diff.Pair pair = Diff.between(START, START + "far");

        assertEquals(
                new DiffText.Texts("...s over the lazy dog ", "...s over the lazy dog far"),
                DiffText.between(pair.expected(), pair.actual())
        );
    }

    @Test
    void givenNegatedPair_whenTexts_thenBothCutFromPair() {

        final Diff.Pair pair = Diff.between(START, START + "far");

        assertEquals(
                new DiffText.Texts("not[...s over the lazy dog ]", "...s over the lazy dog far"),
                DiffText.between(new Description.Negated(pair.expected()), pair.actual())
        );
    }

    @Test
    void givenUnpairedDescriptions_whenTexts_thenEachTextAlone() {
        assertEquals(
                new DiffText.Texts("Frodo", "Sam"),
                DiffText.between(Description.of("Frodo"), Description.of("Sam"))
        );
    }

    @Test
    void givenTextLeftOutNextToCut_whenText_thenSingleEllipsis() {

        final String start = "a".repeat(10_100) + START;
        final Diff.Pair pair = Diff.between(start + "far", start + "low");

        assertEquals("...s over the lazy dog far", DiffText.of(pair.expected()));
    }

    @Test
    void givenDiffsOfDifferentPairs_whenTexts_thenEachTextAlone() {

        final Diff expected = Diff.between(START + "far", START).expected();
        final Diff actual = Diff.between(START, START + "near").actual();

        assertEquals(
                new DiffText.Texts(DiffText.of(expected), DiffText.of(actual)),
                DiffText.between(expected, actual)
        );
    }

    @Test
    void givenNegatedActualOfPair_whenTexts_thenBothCutFromPair() {

        final Diff.Pair pair = Diff.between(START, START + "far");

        assertEquals(
                new DiffText.Texts("...s over the lazy dog ", "not[...s over the lazy dog far]"),
                DiffText.between(pair.expected(), new Description.Negated(pair.actual()))
        );
    }

    @Test
    void givenDiffAndOtherDescription_whenTexts_thenEachTextAlone() {

        final Diff expected = Diff.between(START, START + "far").expected();

        assertEquals(
                new DiffText.Texts(DiffText.of(expected), "Sam"),
                DiffText.between(expected, Description.of("Sam"))
        );
    }

    @Test
    void givenTextMissingBetweenUnchangedText_whenText_thenContextShownOnBothSidesOfMissingText() {

        final String start = "a".repeat(40);
        final String end = "b".repeat(40);
        final Diff.Pair pair = Diff.between(start + end, start + "X" + end);

        assertEquals("..." + "a".repeat(20) + "b".repeat(20) + "...", DiffText.of(pair.expected()));
    }
}
