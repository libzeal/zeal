package io.github.libzeal.zeal.logic.format.text.layout;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LinesTest {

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

    @Test
    void givenCount_whenBlank_thenBlankLines() {
        assertEquals(Lines.of("", ""), Lines.blank(2));
        assertEquals(Lines.empty(), Lines.blank(0));
        assertThrows(IllegalArgumentException.class, () -> Lines.blank(-1));
    }

    @Test
    void givenLines_whenAboveAndStack_thenInOrder() {

        final Lines first = Lines.of("a");
        final Lines second = Lines.of("b", "c");

        assertEquals(Lines.of("a", "b", "c"), first.above(second));
        assertEquals(Lines.of("a", "b", "c", "a"), Lines.stack(List.of(first, second, first)));
        assertEquals(Lines.of("a"), first);
    }

    @Test
    void givenRightIsHigher_whenBeside_thenRightLinedUp() {
        assertEquals(Lines.of("Name: one", "      two"), Lines.of("Name: ").beside(Lines.of("one", "two")));
    }

    @Test
    void givenLeftIsHigher_whenBeside_thenRemainingLinesNotPadded() {
        assertEquals(Lines.of("abc1", "a"), Lines.of("abc", "a").beside(Lines.of("1")));
    }

    @Test
    void givenBlankLine_whenIndent_thenBlankLineNotIndented() {
        assertEquals(Lines.of("  a", "", "  b"), Lines.of("a", "", "b").indent(2));
    }

    @Test
    void givenMixedWidths_whenPadTo_thenOnlyNarrowerLinesPadded() {
        assertEquals(Lines.of("a  ", "abcd"), Lines.of("a", "abcd").padTo(3));
    }

    @Test
    void givenSameText_whenEquals_thenEqual() {
        assertEquals(Lines.of("a").hashCode(), Lines.of("a").hashCode());
        assertNotEquals(Lines.of("a"), Lines.of("b"));
    }

    @Test
    void givenVeryLargeCount_whenBlank_thenAtMostMaximumBlankLines() {
        assertEquals(Lines.MAXIMUM_BLANK_LINES, Lines.blank(Integer.MAX_VALUE).height());
    }

    @Test
    void givenVeryLargeIndent_whenIndent_thenIndentedByAtMostMaximumWidth() {
        assertEquals(Block.MAXIMUM_WIDTH + 1, Lines.of("a").indent(Integer.MAX_VALUE).width());
    }

    @Test
    void givenVeryLargeWidth_whenPadTo_thenPaddedToAtMostMaximumWidth() {
        assertEquals(Block.MAXIMUM_WIDTH, Lines.of("a").padTo(Integer.MAX_VALUE).width());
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
}
