package io.github.libzeal.zeal.report.formatter.text.block;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LinesTest {

    // -------------------------------------------------------------------------
    // width and height
    // -------------------------------------------------------------------------

    @Test
    void givenEmpty_whenMeasure_thenNoWidthOrHeight() {
        assertEquals(0, Lines.empty().width());
        assertEquals(0, Lines.empty().height());
        assertEquals("", Lines.empty().toString());
    }

    @Test
    void givenLines_whenMeasure_thenWidestAndCount() {

        final Lines lines = Lines.of("a", "abc", "ab");

        assertEquals(3, lines.width());
        assertEquals(3, lines.height());
        assertEquals("a\nabc\nab", lines.toString());
    }

    // -------------------------------------------------------------------------
    // of
    // -------------------------------------------------------------------------

    @Test
    void givenLineBreaksAndTabs_whenOf_thenEscaped() {
        assertEquals("a\\r\\n\\tb", Lines.of("a\r\n\tb").toString());
    }

    @Test
    void givenMutableList_whenOf_thenCopied() {

        final List<String> text = new ArrayList<>(List.of("a"));
        final Lines lines = Lines.of(text);

        text.add("b");

        assertEquals(Lines.of("a"), lines);
    }

    // -------------------------------------------------------------------------
    // verbatim
    // -------------------------------------------------------------------------

    @ParameterizedTest
    @ValueSource(strings = { "", "\n", "Frodo", "Frodo\nSam", "Frodo\r\nSam\n", "C:\\Shire\\new", "\tSam", "Sam  ", "a\n\n\nb", "\u200B\u00A0" })
    void givenText_whenVerbatim_thenShownExactlyAsWritten(final String text) {
        assertEquals(text, Lines.verbatim(text).toString());
    }

    // -------------------------------------------------------------------------
    // arranged
    // -------------------------------------------------------------------------

    @Test
    void givenVerbatimLines_whenArranged_thenNotEscaped() {
        assertEquals("  a\tb\n  c", Lines.verbatim("a\tb\nc").indent(2).toString());
        assertEquals("Name: a\tb", Lines.of("Name: ").beside(Lines.verbatim("a\tb")).toString());
    }

    @Test
    void givenUnescapedText_whenArranged_thenAssertionFails() {
        assertThrows(AssertionError.class, () -> new ArrangedLine("Not all\nthose who wander"));
    }

    // -------------------------------------------------------------------------
    // blank
    // -------------------------------------------------------------------------

    @Test
    void givenCount_whenBlank_thenBlankLines() {
        assertEquals(Lines.of("", ""), Lines.blank(2));
        assertEquals(Lines.empty(), Lines.blank(0));
        assertThrows(IllegalArgumentException.class, () -> Lines.blank(-1));
    }

    @Test
    void givenVeryLargeCount_whenBlank_thenAtMostMaximumBlankLines() {
        assertEquals(Lines.MAXIMUM_BLANK_LINES, Lines.blank(Integer.MAX_VALUE).height());
    }

    // -------------------------------------------------------------------------
    // above
    // -------------------------------------------------------------------------

    @Test
    void givenLines_whenAbove_thenInOrder() {
        assertEquals(Lines.of("a", "b", "c"), Lines.of("a").above(Lines.of("b", "c")));
    }

    @Test
    void givenLines_whenAbove_thenOriginalUnchanged() {

        final Lines first = Lines.of("a");

        first.above(Lines.of("b", "c"));

        assertEquals(Lines.of("a"), first);
    }

    // -------------------------------------------------------------------------
    // beside
    // -------------------------------------------------------------------------

    @Test
    void givenRightIsHigher_whenBeside_thenRightLinedUp() {
        assertEquals(Lines.of("Name: one", "      two"), Lines.of("Name: ").beside(Lines.of("one", "two")));
    }

    @Test
    void givenLeftIsHigher_whenBeside_thenRemainingLinesNotPadded() {
        assertEquals(Lines.of("abc1", "a"), Lines.of("abc", "a").beside(Lines.of("1")));
    }

    // -------------------------------------------------------------------------
    // indent
    // -------------------------------------------------------------------------

    @Test
    void givenBlankLine_whenIndent_thenBlankLineNotIndented() {
        assertEquals(Lines.of("  a", "", "  b"), Lines.of("a", "", "b").indent(2));
    }

    @Test
    void givenVeryLargeIndent_whenIndent_thenIndentedByAtMostMaximumWidth() {
        assertEquals(Block.MAXIMUM_WIDTH + 1, Lines.of("a").indent(Integer.MAX_VALUE).width());
    }

    // -------------------------------------------------------------------------
    // equals
    // -------------------------------------------------------------------------

    @Test
    void givenSameText_whenEquals_thenEqual() {
        assertEquals(Lines.of("a").hashCode(), Lines.of("a").hashCode());
        assertNotEquals(Lines.of("a"), Lines.of("b"));
    }

    @Test
    void givenSameInstance_whenEquals_thenEqual() {

        final Lines lines = Lines.of("Frodo");

        assertEquals(lines, lines);
    }

    @Test
    void givenOtherType_whenEquals_thenNotEqual() {
        assertNotEquals(Lines.of("Frodo"), (Object) "Frodo");
    }

    @Test
    void givenDifferentLines_whenEquals_thenNotEqual() {
        assertNotEquals(Lines.of("Frodo"), Lines.of("Sam"));
    }

    // -------------------------------------------------------------------------
    // stack
    // -------------------------------------------------------------------------

    @Test
    void givenLines_whenStack_thenInOrder() {

        final Lines first = Lines.of("a");
        final Lines second = Lines.of("b", "c");

        assertEquals(Lines.of("a", "b", "c", "a"), Lines.stack(List.of(first, second, first)));
    }
}
