package io.github.libzeal.zeal.report.formatter.text.block;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LineTest {

    @Test
    void givenFits_whenRender_thenWholeLine() {
        assertEquals(Lines.of("[F] name (2ms)"), Line.of("name").prefix("[F] ").suffix(" (2ms)").render(Space.of(14)));
    }

    @Test
    void givenTooWide_whenRender_thenOnlyTextCut() {

        final Line line = Line.of("isEqualTo[Order[id=2, status=OPEN]]").prefix("[F] ").suffix(" (2ms)");

        assertEquals(Lines.of("[F] isEqualTo[Order[i... (2ms)"), line.render(Space.of(30)));
    }

    @Test
    void givenMinimumWidth_whenRenderTooNarrow_thenTextKeepsMinimum() {

        final Line line = Line.of("abcdefghijklmnop").prefix("> ").minimumWidth(10);

        assertEquals(Lines.of("> abcdefg..."), line.render(Space.of(5)));
    }

    @Test
    void givenLineBreaks_whenRender_thenEscaped() {
        assertEquals(Lines.of("\na\nb\n"), Line.of("a\nb").prefix("\n").suffix("\n").render(Space.of(20)));
    }

    @Test
    void givenAnyWidth_whenRender_thenNeverFails() {
        for (int width = -5; width < 5; width++) {
            assertEquals(Lines.of("a..."), Line.of("abcdef").render(Space.of(width)));
        }
    }

    @Test
    void givenVeryLargeWidth_whenRender_thenTextShownWhole() {
        assertEquals(Lines.of("abcdef"), Line.of("abcdef").render(Space.of(Integer.MAX_VALUE)));
    }

    @Test
    void givenVeryLargeMinimumWidth_whenRender_thenTextCutToMaximumWidth() {

        final String text = "a".repeat(Block.MAXIMUM_WIDTH + 10);

        assertEquals(Block.MAXIMUM_WIDTH, Line.of(text).minimumWidth(Integer.MAX_VALUE).render(Space.of(10)).width());
    }

    @Test
    void givenOnlySymbolsAndTooWide_whenRender_thenSymbolsShownAfterEllipsis() {
        assertEquals(Lines.of("...{+++}"), Line.of(Run.opening("{++"), Run.closing("+}")).render(Space.of(4)));
    }
}
