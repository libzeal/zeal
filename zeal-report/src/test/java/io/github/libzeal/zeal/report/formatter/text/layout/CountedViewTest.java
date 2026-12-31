package io.github.libzeal.zeal.report.formatter.text.layout;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.Sequence;
import io.github.libzeal.zeal.report.formatter.text.block.Paragraph;
import io.github.libzeal.zeal.report.formatter.text.block.Space;
import io.github.libzeal.zeal.report.notation.Notation.Enclosure;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CountedViewTest {

    private static final CountedView TEXT = TextView.of("Frodo Baggins", 0, Enclosure.negated());

    private static String shortened(final CountedView view, final int length) {

        final Paragraph.Builder paragraph = Paragraph.builder();

        view.addTo(paragraph, length);

        return paragraph.build().render(Space.of(200)).toString();
    }

    // -------------------------------------------------------------------------
    // addTo
    // -------------------------------------------------------------------------

    @Test
    void givenLengthOfWholeText_whenAddTo_thenEnclosedWithoutCount() {
        assertEquals("not[Frodo Baggins]", shortened(TEXT, 13));
    }

    @Test
    void givenShorterLength_whenAddTo_thenRestCountedAfterEnclosure() {
        assertEquals("not[Frodo...] (+8)", shortened(TEXT, 5));
    }

    @Test
    void givenUnit_whenAddTo_thenCountHasUnit() {

        final CountedView items = ItemsView.of((Sequence) Description.of(List.of("Frodo", "Sam")), Enclosure.none());

        assertEquals("[Frodo, ...] (+1 more)", shortened(items, 5));
    }

    // -------------------------------------------------------------------------
    // block
    // -------------------------------------------------------------------------

    @Test
    void givenTextThatFits_whenBlock_thenEnclosed() {
        assertEquals("not[Frodo Baggins]", TEXT.block(1).render(Space.of(30)).toString());
    }

    @Test
    void givenTextTooLong_whenBlock_thenRestCounted() {
        assertEquals(
                "Frodo...\n(+8 characters)",
                TextView.of("Frodo Baggins", 0, Enclosure.none()).block(1).render(Space.of(8)).toString()
        );
    }

    @Test
    void givenOmittedText_whenBlock_thenOmittedCounted() {
        assertEquals(
                "Frodo...\n(+8 characters)",
                TextView.of("Frodo", 8, Enclosure.none()).block(1).render(Space.of(30)).toString()
        );
    }

    // -------------------------------------------------------------------------
    // kept
    // -------------------------------------------------------------------------

    @Test
    void givenShorterText_whenKept_thenWholeText() {
        assertEquals("Frodo", CountedView.kept("Frodo", 5));
    }

    @Test
    void givenLongerText_whenKept_thenCut() {
        assertEquals("Fro", CountedView.kept("Frodo", 3));
    }
}
