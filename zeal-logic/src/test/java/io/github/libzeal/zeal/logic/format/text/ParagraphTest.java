package io.github.libzeal.zeal.logic.format.text;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ParagraphTest {

    private static final String TEXT = "All we have to decide is what to do with the time that is given to us";

    @Test
    void givenNoMaximum_whenRender_thenAllTextShown() {
        assertEquals(
                Lines.of("All we have to decide is what to", "do with the time that is given", "to us"),
                Paragraph.of(TEXT).render(32)
        );
    }

    @Test
    void givenMaximumLines_whenRender_thenRestCounted() {
        assertEquals(
                Lines.of("All we have to decide is what to", "do with the time that is give...", "(+6 characters)"),
                Paragraph.of(TEXT).maximumLines(2).render(32)
        );
    }

    @Test
    void givenEmptyText_whenRender_thenOneBlankLine() {
        assertEquals(Lines.of(""), Paragraph.of("").render(10));
    }

    @Test
    void givenAnyWidth_whenRender_thenNeverFails() {
        for (int width = -5; width < 5; width++) {
            assertEquals(Lines.of("a...", "(+5 characters)"), Paragraph.of("abcdef").maximumLines(1).render(width));
        }
    }

    @Test
    void givenNoLines_whenMaximumLines_thenExceptionThrown() {

        final Paragraph paragraph = Paragraph.of(TEXT);

        assertThrows(IllegalArgumentException.class, () -> paragraph.maximumLines(0));
    }
}
