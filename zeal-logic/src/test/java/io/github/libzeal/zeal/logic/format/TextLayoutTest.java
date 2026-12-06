package io.github.libzeal.zeal.logic.format;

import io.github.libzeal.zeal.logic.format.TextLayout.Wrapped;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class TextLayoutTest {

    // ------------------------------------------------------------------------
    // TextLayout#fit
    // ------------------------------------------------------------------------

    @Test
    void givenShortText_whenFit_thenUnchanged() {
        assertEquals("abc", TextLayout.fit("abc", 10));
    }

    @Test
    void givenNewline_whenFit_thenEscaped() {
        assertEquals("a\\nb", TextLayout.fit("a\nb", 10));
    }

    @Test
    void givenLongText_whenFit_thenShortenedToWidth() {
        assertEquals("a".repeat(7) + "...", TextLayout.fit("a".repeat(20), 10));
    }

    @Test
    void givenLongName_whenFit_thenCutAtEndWithoutClosingBrackets() {
        assertEquals(
                "Object value: Order[id=1, st...",
                TextLayout.fit("Object value: Order[id=1, status=CLOSED, ...]", 31)
        );
    }

    @Test
    void givenLongValue_whenFitValue_thenCutAfterLastWholeFieldAndClosed() {
        assertEquals(
                "Order[id=2, status=OPEN, ...]",
                TextLayout.fitValue("Order[id=2, status=OPEN, customer=Customer[name=Alice Smith]]", 40)
        );
    }

    // ------------------------------------------------------------------------
    // TextLayout#wrap
    // ------------------------------------------------------------------------

    @Test
    void givenShortText_whenWrap_thenOneLine() {
        assertEquals(new Wrapped(List.of("abc"), 0), TextLayout.wrap("abc", 10, 5));
    }

    @Test
    void givenEmptyText_whenWrap_thenOneEmptyLine() {
        assertEquals(new Wrapped(List.of(""), 0), TextLayout.wrap("", 10, 5));
    }

    @Test
    void givenSpaces_whenWrap_thenBrokenAtLastSpaceThatFits() {
        assertEquals(new Wrapped(List.of("aaa bbb", "ccc"), 0), TextLayout.wrap("aaa bbb ccc", 7, 5));
    }

    @Test
    void givenSemicolons_whenWrap_thenBrokenAfterLastSemicolonThatFits() {
        assertEquals(new Wrapped(List.of("a=1;b=2;", "c=3"), 0), TextLayout.wrap("a=1;b=2;c=3", 8, 5));
    }

    @Test
    void givenNoBreakingCharacters_whenWrap_thenBrokenAtWidth() {
        assertEquals(new Wrapped(List.of("abcd", "efgh", "ij"), 0), TextLayout.wrap("abcdefghij", 4, 5));
    }

    @Test
    void givenNewline_whenWrap_thenEscapedRatherThanBroken() {
        assertEquals(new Wrapped(List.of("a\\nb"), 0), TextLayout.wrap("a\nb", 10, 5));
    }

    @Test
    void givenMoreLinesThanMax_whenWrap_thenLastLineEndsWithEllipsisAndHiddenCounted() {

        final Wrapped wrapped = TextLayout.wrap("x".repeat(30), 10, 2);

        assertEquals(List.of("x".repeat(10), "x".repeat(7) + "..."), wrapped.lines());
        assertEquals(13, wrapped.hiddenCharacters());
        assertTrue(wrapped.isTruncated());
    }

    @Test
    void givenEscapeSequenceAtBreak_whenWrap_thenSequenceNotSplit() {

        final Wrapped wrapped = TextLayout.wrap("abc\nde", 4, 5);

        assertEquals(List.of("abc", "\\nde"), wrapped.lines());
    }

    // ------------------------------------------------------------------------
    // TextLayout.Wrapped#linesWithLead
    // ------------------------------------------------------------------------

    @Test
    void givenSingleLine_whenLinesWithLead_thenLeadPrepended() {
        assertEquals(List.of("Key : abc"), new Wrapped(List.of("abc"), 0).linesWithLead("Key : "));
    }

    @Test
    void givenMultipleLines_whenLinesWithLead_thenLaterLinesAlignedAfterLead() {
        assertEquals(
                List.of("Key : abc", "      def", "      gh"),
                new Wrapped(List.of("abc", "def", "gh"), 0).linesWithLead("Key : ")
        );
    }

    @Test
    void givenTruncatedText_whenLinesWithLead_thenCaptionAlignedAfterLead() {
        assertEquals(
                List.of("Key : abc...", "      (+12 characters)"),
                new Wrapped(List.of("abc..."), 12).linesWithLead("Key : ")
        );
    }

    @Test
    void givenOneHiddenCharacter_whenLinesWithLead_thenCaptionSingular() {
        assertEquals(
                List.of("Key : abc...", "      (+1 character)"),
                new Wrapped(List.of("abc..."), 1).linesWithLead("Key : ")
        );
    }

    @Test
    void givenEmptyLead_whenLinesWithLead_thenLinesUnchanged() {
        assertEquals(List.of("abc", "def"), new Wrapped(List.of("abc", "def"), 0).linesWithLead(""));
    }

    // ------------------------------------------------------------------------
    // TextLayout#fitTrace
    // ------------------------------------------------------------------------

    @Test
    void givenTraceThatFits_whenFitTrace_thenAllNamesShown() {
        assertEquals("a -> b -> c", TextLayout.fitTrace(List.of("a", "b", "c"), " -> ", 100, 2));
    }

    @Test
    void givenLongTrace_whenFitTrace_thenMiddleLeftOut() {

        final List<String> names = IntStream.range(0, 10).mapToObj(i -> "name-" + i).toList();

        assertEquals(
                "name-0 -> name-1 -> ... (+6) -> name-8 -> name-9",
                TextLayout.fitTrace(names, " -> ", 50, 2)
        );
    }

    @Test
    void givenOneLongName_whenFitTrace_thenShortenedToWidth() {
        assertEquals("a".repeat(47) + "...", TextLayout.fitTrace(List.of("a".repeat(60)), " -> ", 50, 2));
    }

    @Test
    void givenFewLongNames_whenFitTrace_thenEachNameShortenedAndRootCauseKept() {

        final String trace = TextLayout.fitTrace(List.of("a".repeat(60), "rootCause"), " -> ", 50, 2);

        assertEquals("a".repeat(34) + "... -> rootCause", trace);
    }

    @Test
    void givenManyLongNames_whenFitTrace_thenMiddleLeftOutAndEachNameShortened() {

        final List<String> names = IntStream.range(0, 10).mapToObj(i -> i + "x".repeat(40)).toList();
        final String trace = TextLayout.fitTrace(names, " -> ", 100, 2);

        assertTrue(trace.length() <= 100, trace);
        assertTrue(trace.startsWith("0xxx"), trace);
        assertTrue(trace.contains(" -> ... (+6) -> "), trace);
        assertTrue(trace.contains(" -> 9xxx"), trace);
    }

    // ------------------------------------------------------------------------
    // TextLayout#caption
    // ------------------------------------------------------------------------

    @Test
    void givenCount_whenCaption_thenCountInParentheses() {
        assertEquals("(+6)", TextLayout.caption(6));
    }

    @Test
    void givenCountAndLabel_whenCaption_thenCountAndLabelInParentheses() {
        assertEquals("(+40 more)", TextLayout.caption(40, "more"));
    }

    @Test
    void givenOne_whenCaptionWithPlural_thenSingular() {
        assertEquals("(+1 character)", TextLayout.caption(1, "character", "characters"));
    }

    @Test
    void givenMany_whenCaptionWithPlural_thenPlural() {
        assertEquals("(+240 characters)", TextLayout.caption(240, "character", "characters"));
    }

    // ------------------------------------------------------------------------
    // TextLayout#shorten and TextLayout#escape
    // ------------------------------------------------------------------------

    @Test
    void givenNestedOpenBrackets_whenShorten_thenAllClosedInnermostFirst() {
        assertEquals("a[b{c(d...)}]", TextLayout.shorten("a[b{c(defghijklmnop)}]", 13));
    }

    @Test
    void givenClosedBracketsBeforeCut_whenShorten_thenOnlyOpenBracketsClosed() {
        assertEquals("[a] [b, ...]", TextLayout.shorten("[a] [b, c, d, e, f, g]", 12));
    }

    @Test
    void givenControlCharacters_whenEscape_thenEscaped() {
        assertEquals("a\\nb\\r\\nc\\td", TextLayout.escape("a\nb\r\nc\td"));
    }

    @Test
    void givenEscapedText_whenEscape_thenUnchanged() {
        assertEquals("a\\nb", TextLayout.escape("a\\nb"));
    }
}
