package io.github.libzeal.zeal.report.formatter.text.layout;

import io.github.libzeal.zeal.report.formatter.text.block.Paragraph;
import io.github.libzeal.zeal.report.formatter.text.block.Space;
import io.github.libzeal.zeal.report.notation.Notation.Enclosure;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TextViewTest {

    private static String shortened(final TextView view, final int length) {

        final Paragraph.Builder paragraph = Paragraph.builder();

        view.addTo(paragraph, length);

        return paragraph.build().render(Space.of(200)).toString();
    }

    // -------------------------------------------------------------------------
    // of
    // -------------------------------------------------------------------------

    @Test
    void givenShorterLength_whenOf_thenTextCutAndRestCounted() {
        assertEquals("Fro... (+2)", shortened(TextView.of("Frodo", 0, Enclosure.none()), 3));
    }

    @Test
    void givenOmittedCharacters_whenOf_thenAddedToCount() {
        assertEquals("Fro... (+12)", shortened(TextView.of("Frodo", 10, Enclosure.none()), 3));
    }

    // -------------------------------------------------------------------------
    // fixed
    // -------------------------------------------------------------------------

    @Test
    void givenShorterLength_whenFixed_thenNeverCut() {
        assertEquals("(null)", shortened(TextView.fixed("(null)", Enclosure.none()), 3));
    }
}
