package io.github.libzeal.zeal.report.formatter.text.block;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LongestFitTest {

    private static final Block OTHERWISE = Line.of("otherwise");
    private static final Space SPACE = Space.of(10);

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    @Test
    void givenNoLines_whenConstruct_thenExceptionThrown() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new LongestFit(0, length -> Paragraph.of("Frodo"), OTHERWISE)
        );
    }

    // -------------------------------------------------------------------------
    // render
    // -------------------------------------------------------------------------

    @Test
    void givenWholeTextFits_whenRender_thenShownWhole() {
        assertEquals(Lines.of("Frodo"), new LongestFit(1, length -> Paragraph.of("Frodo"), OTHERWISE).render(SPACE));
    }

    @Test
    void givenWholeTextDoesNotFit_whenRender_thenLongestThatFitsShown() {

        final Block block = new LongestFit(1, length -> Paragraph.of("a".repeat(Math.min(length, 50))), OTHERWISE);

        assertEquals(Lines.of("a".repeat(10)), block.render(SPACE));
    }

    @Test
    void givenNothingFits_whenRender_thenOtherwiseShown() {

        final Block block = new LongestFit(1, length -> Paragraph.of("a".repeat(50)), OTHERWISE);

        assertEquals(Lines.of("otherwise"), block.render(SPACE));
    }

    @Test
    void givenUnlimitedLines_whenRender_thenShownWhole() {

        final Block block = new LongestFit(Integer.MAX_VALUE, length -> Paragraph.of("a".repeat(15)), OTHERWISE);

        assertEquals(Lines.of("a".repeat(10), "a".repeat(5)), block.render(SPACE));
    }
}
