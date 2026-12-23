package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.describe.Description.Diff;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.format.text.layout.Run;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DiffContextTest {

    private static final String START = "The quick brown fox jumps over the lazy dog ";

    private static final String UNCHANGED = "a".repeat(50) + "b".repeat(50);

    @Test
    void givenNoChanges_whenText_thenWholeTextShown() {
        assertEquals(UNCHANGED, DiffContext.text(Diff.between(UNCHANGED, UNCHANGED).expected()));
    }

    @Test
    void givenUnchangedTextFollowingChange_whenText_thenStartKept() {
        assertEquals(
                "X" + "a".repeat(20) + "...",
                DiffContext.text(Diff.between("X" + UNCHANGED, "Y" + UNCHANGED).expected())
        );
    }

    @Test
    void givenUnchangedTextPrecedingChange_whenText_thenEndKept() {
        assertEquals(
                "..." + "b".repeat(20) + "X",
                DiffContext.text(Diff.between(UNCHANGED + "X", UNCHANGED + "Y").expected())
        );
    }

    @Test
    void givenUnchangedTextBetweenChanges_whenText_thenStartAndEndKept() {
        assertEquals(
                "X" + "a".repeat(20) + "..." + "b".repeat(20) + "X",
                DiffContext.text(Diff.between("X" + UNCHANGED + "X", "Y" + UNCHANGED + "Y").expected())
        );
    }

    @Test
    void givenTooFewCharactersLeftOut_whenText_thenNotCut() {

        final String shorter = "a".repeat(29);
        final String longer = "a".repeat(30);

        assertEquals(shorter + "X", DiffContext.text(Diff.between(shorter + "X", shorter + "Y").expected()));
        assertEquals("..." + "a".repeat(20) + "X", DiffContext.text(Diff.between(longer + "X", longer + "Y").expected()));
    }

    @Test
    void givenCutNotAllowedAtContext_whenText_thenFewerCharactersKept() {

        // The accents join the e before them, so the text cannot be cut
        // between them
        final String unchanged = "a".repeat(18) + "e\u0301\u0301" + "b".repeat(80);

        assertEquals(
                "X" + "a".repeat(18) + "...",
                DiffContext.text(Diff.between("X" + unchanged, "Y" + unchanged).expected())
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

    @Test
    void givenPair_whenMarked_thenChangesEnclosedInMarkersOfEachString() {

        final Diff.Pair pair = Diff.between("Frodo of the Shire", "Frodo Baggins of the Shire!");

        final DiffContext.MarkedRuns runs = DiffContext.marked(
                pair.expected(),
                pair.actual(),
                20,
                new DiffContext.Markers("<", ">"),
                new DiffContext.Markers("(", ")"),
                "'",
                1_000
        );

        assertEquals(
                List.of(
                        Run.decoration("'"),
                        Run.exact("Frodo "),
                        Run.decoration("<"),
                        Run.whole("of"),
                        Run.decoration(">"),
                        Run.exact(" the Shire"),
                        Run.decoration("<"),
                        Run.decoration(">"),
                        Run.decoration("'")
                ),
                runs.expected()
        );
        assertEquals("'Frodo (Baggins of) the Shire(!)'", textOf(runs.actual()));
    }

    @Test
    void givenUnchangedTextLeftOutWhenCaptured_whenMarked_thenSingleEllipsisOutsideMarkers() {

        final String start = "a".repeat(100) + "-".repeat(20_000);
        final Diff.Pair pair = Diff.between(start + "X", start + "Y");
        final DiffContext.Markers markers = new DiffContext.Markers("<", ">");

        final DiffContext.MarkedRuns runs = DiffContext.marked(pair.expected(), pair.actual(), 20, markers, markers, "", 1_000);

        assertEquals("...--------------------<X>", textOf(runs.expected()));
        assertEquals("...--------------------<Y>", textOf(runs.actual()));
        assertEquals(1, runs.expected().stream().filter(run -> run.text().equals("...")).count());
    }

    @Test
    void givenTextPastReach_whenMarked_thenCountedByEllipsisInsteadOfRuns() {

        final Diff.Pair pair = Diff.between("Frodo of the Shire", "Frodo Baggins of the Shire!");
        final DiffContext.Markers markers = new DiffContext.Markers("<", ">");

        final DiffContext.MarkedRuns runs = DiffContext.marked(pair.expected(), pair.actual(), 20, markers, markers, "'", 9);

        assertEquals(
                List.of(
                        Run.decoration("'"),
                        Run.exact("Frodo "),
                        Run.decoration("<"),
                        Run.whole("B"),
                        Run.elided(20)
                ),
                runs.actual()
        );
    }

    @Test
    void givenTextMissingBetweenUnchangedText_whenText_thenContextShownOnBothSidesOfMissingText() {

        final String start = "a".repeat(40);
        final String end = "b".repeat(40);
        final Diff.Pair pair = Diff.between(start + end, start + "X" + end);

        assertEquals("..." + "a".repeat(20) + "b".repeat(20) + "...", DiffContext.text(pair.expected()));
    }

    private static String textOf(final List<Run> runs) {
        return runs.stream().map(Run::text).collect(Collectors.joining());
    }
}
