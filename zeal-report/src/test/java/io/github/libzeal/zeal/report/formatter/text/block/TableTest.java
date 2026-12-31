package io.github.libzeal.zeal.report.formatter.text.block;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TableTest {

    private static final Divider COLON = Divider.onlyFirstLine(" : ");

    // -------------------------------------------------------------------------
    // render
    // -------------------------------------------------------------------------

    @Test
    void givenLabelsOfDifferentWidths_whenRender_thenValuesLineUpAndUseRemainingWidth() {
        assertEquals(
                Lines.of(
                        "Expected : Not all those who",
                        "           wander are lost",
                        "Hint     : Compare the first",
                        "           word"
                ),
                Table.dividedBy(COLON)
                        .row("Expected", Paragraph.of("Not all those who wander are lost"))
                        .row("Hint", Paragraph.of("Compare the first word"))
                        .render(Space.of(30))
        );
    }

    @Test
    void givenEveryLineDivider_whenRender_thenDividerOnEveryLine() {
        assertEquals(
                Lines.of("a | 1", "  | 2"),
                Table.dividedBy(Divider.everyLine(" | ")).row("a", Blocks.fixed(Lines.of("1", "2"))).render(Space.of(30))
        );
    }

    @Test
    void givenRowWithNarrowerDivider_whenRender_thenColumnsStillLineUp() {
        assertEquals(
                Lines.of("Actual : abc", "           ^"),
                Table.dividedBy(COLON)
                        .row("Actual", Line.of("abc"))
                        .row(Table.Row.of("", Line.of("  ^")).dividedBy(Divider.onlyFirstLine("")))
                        .render(Space.of(30))
        );
    }

    @Test
    void givenDifferentNumbersOfCells_whenRender_thenLastCellOfEachRowUsesTheRest() {
        assertEquals(
                Lines.of("a  : bb : c", "dd : a longer value", "a whole row"),
                Table.dividedBy(COLON)
                        .rows(List.of(
                                Table.Row.of(Line.of("a"), Line.of("bb"), Line.of("c")),
                                Table.Row.of(Line.of("dd"), Line.of("a longer value")),
                                Table.Row.of(Line.of("a whole row"))
                        ))
                        .render(Space.of(30))
        );
    }

    @Test
    void givenCellWithNoLines_whenRender_thenColumnsStillLineUp() {
        assertEquals(
                Lines.of("a : 1", "  : 2"),
                Table.dividedBy(COLON)
                        .row("a", Line.of("1"))
                        .row(Table.Row.of(Blocks.fixed(Lines.empty()), Line.of("2")))
                        .render(Space.of(30))
        );
    }

    @Test
    void givenNoRoomForValues_whenRender_thenNeverFails() {

        final Table table = Table.dividedBy(COLON).row("Expected", Line.of("abcdef"));

        assertEquals(Lines.of("Expected : a..."), table.render(Space.of(8)));
        assertEquals(Lines.of("E... : a..."), table.render(Space.of(1)));
        assertEquals(Lines.of("E... : a..."), table.render(Space.of(-5)));
    }

    @Test
    void givenNoRows_whenRender_thenEmpty() {
        assertEquals(Lines.empty(), Table.dividedBy(COLON).render(Space.of(30)));
    }

    @Test
    void givenVeryLargeWidth_whenRender_thenRendered() {

        final Table table = Table.dividedBy(Divider.everyLine(" | ")).row(Table.Row.of(Line.of("Frodo"), Line.of("Baggins")));

        assertEquals(Lines.of("Frodo | Baggins"), table.render(Space.of(Integer.MAX_VALUE)));
    }

    // -------------------------------------------------------------------------
    // rowIf
    // -------------------------------------------------------------------------

    @Test
    void givenCondition_whenRowIf_thenRowOnlyCreatedIfTrue() {
        assertEquals(
                Lines.of("a : 1"),
                Table.dividedBy(COLON)
                        .rowIf(true, () -> Table.Row.of("a", Line.of("1")))
                        .rowIf(false, () -> fail("The row should not be created"))
                        .render(Space.of(30))
        );
    }

    // -------------------------------------------------------------------------
    // row
    // -------------------------------------------------------------------------

    @Test
    void givenNoCells_whenRowOf_thenExceptionThrown() {
        assertThrows(IllegalArgumentException.class, Table.Row::of);
    }
}
