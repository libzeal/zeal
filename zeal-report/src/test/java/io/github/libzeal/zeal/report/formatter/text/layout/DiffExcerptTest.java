package io.github.libzeal.zeal.report.formatter.text.layout;

import io.github.libzeal.zeal.logic.describe.Description.Diff;
import io.github.libzeal.zeal.report.formatter.text.layout.DiffExcerpt.Change;
import io.github.libzeal.zeal.report.formatter.text.layout.DiffExcerpt.LeftOut;
import io.github.libzeal.zeal.report.formatter.text.layout.DiffExcerpt.Text;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DiffExcerptTest {

    // -------------------------------------------------------------------------
    // between
    // -------------------------------------------------------------------------

    @Test
    void givenPair_whenBetween_thenChangesOfEachString() {

        final Diff.Pair pair = Diff.between("Frodo of the Shire", "Frodo Baggins of the Shire!");
        final DiffExcerpt.Pair excerpts = DiffExcerpt.between(pair.expected(), pair.actual(), 20);

        assertEquals(
                List.of(
                        new Text("Frodo "),
                        new Change(List.of(new Text("of"))),
                        new Text(" the Shire"),
                        new Change(List.of())
                ),
                excerpts.expected().pieces()
        );
        assertEquals(
                List.of(
                        new Text("Frodo "),
                        new Change(List.of(new Text("Baggins of"))),
                        new Text(" the Shire"),
                        new Change(List.of(new Text("!")))
                ),
                excerpts.actual().pieces()
        );
    }

    @Test
    void givenLongUnchangedText_whenBetween_thenContextKeptNextToChange() {

        final Diff.Pair pair = Diff.between("a".repeat(50) + "X", "a".repeat(50) + "Y");

        assertEquals(
                List.of(new LeftOut(45), new Text("aaaaa"), new Change(List.of(new Text("X")))),
                DiffExcerpt.between(pair.expected(), pair.actual(), 5).expected().pieces()
        );
    }

    @Test
    void givenUnchangedTextLeftOutWhenCaptured_whenBetween_thenLeftOutAsOne() {

        final String start = "a".repeat(100) + "-".repeat(20_000);
        final Diff.Pair pair = Diff.between(start + "X", start + "Y");

        assertEquals(
                List.of(new LeftOut(20_080), new Text("-".repeat(20)), new Change(List.of(new Text("X")))),
                DiffExcerpt.between(pair.expected(), pair.actual(), 20).expected().pieces()
        );
    }

    // -------------------------------------------------------------------------
    // of
    // -------------------------------------------------------------------------

    @Test
    void givenDiffByItself_whenOf_thenChangeOfOtherStringIncluded() {

        final Diff.Pair pair = Diff.between("Frodo Baggins", "Frodo T. Baggins");

        assertEquals(
                List.of(new Text("Frodo "), new Change(List.of()), new Text("Baggins")),
                DiffExcerpt.of(pair.expected(), 20).pieces()
        );
    }

    // -------------------------------------------------------------------------
    // text
    // -------------------------------------------------------------------------

    @Test
    void givenChange_whenText_thenChangeNotMarked() {

        final Diff.Pair pair = Diff.between("Frodo of the Shire", "Frodo in the Shire");

        assertEquals("Frodo of the Shire", DiffExcerpt.of(pair.expected(), 20).text());
    }

    @Test
    void givenTextLeftOutAtEndOfChangeAndAfterIt_whenText_thenSingleEllipsis() {

        final String end = "-".repeat(40_000);
        final Diff.Pair pair = Diff.between("x".repeat(15_000) + end, "y".repeat(15_000) + end);
        final String text = DiffExcerpt.of(pair.expected(), 0).text();

        assertEquals("...", text.replace("x", ""));
    }
}
