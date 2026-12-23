package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.format.text.TextLayout.Wrapped;
import io.github.libzeal.zeal.logic.format.text.TextLayout.WrappedItems;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class TextLayoutTest {

    // ------------------------------------------------------------------------
    // TextLayout#fit
    // ------------------------------------------------------------------------

    @Test
    void givenShortText_whenFit_thenUnchanged() {
        assertEquals("abc", TextLayout.fit("abc", 10).toString());
    }

    @Test
    void givenNewline_whenFit_thenEscaped() {
        assertEquals("a\\nb", TextLayout.fit("a\nb", 10).toString());
    }

    @Test
    void givenLongText_whenFit_thenShortenedToWidth() {
        assertEquals("a".repeat(7) + "...", TextLayout.fit("a".repeat(20), 10).toString());
    }

    @Test
    void givenLongName_whenFit_thenCutAtEndWithoutClosingBrackets() {
        assertEquals(
                "Object value: Order[id=1, st...",
                TextLayout.fit("Object value: Order[id=1, status=CLOSED, ...]", 31).toString()
        );
    }

    @Test
    void givenCutAfterSpace_whenFit_thenSpaceRemovedBeforeEllipsis() {
        assertEquals("abc...", TextLayout.fit("abc def ghi", 7).toString());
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

    @Test
    void givenEllipsisAfterBreakingSpace_whenWrap_thenEllipsisKeptWithPrecedingText() {

        final Wrapped wrapped = TextLayout.wrap("aaa bbb ...", 8, 5);

        assertEquals(List.of("aaa", "bbb ..."), wrapped.lines());
    }

    // ------------------------------------------------------------------------
    // TextLayout.Wrapped#linesWithCaption
    // ------------------------------------------------------------------------

    @Test
    void givenNotTruncated_whenLinesWithCaption_thenOnlyLines() {
        assertEquals(Lines.of("abc", "def"), new Wrapped(List.of("abc", "def"), 0).linesWithCaption());
    }

    @Test
    void givenTruncated_whenLinesWithCaption_thenHiddenCharactersCounted() {
        assertEquals(Lines.of("abc...", "(+12 characters)"), new Wrapped(List.of("abc..."), 12).linesWithCaption());
        assertEquals(Lines.of("abc...", "(+1 character)"), new Wrapped(List.of("abc..."), 1).linesWithCaption());
    }

    // ------------------------------------------------------------------------
    // TextLayout#wrapItems
    // ------------------------------------------------------------------------

    @Test
    void givenItemsThatFit_whenWrapItems_thenSingleLine() {
        assertEquals(
                new WrappedItems(List.of("[a, b, c]"), 0),
                TextLayout.wrapItems(List.of("a", "b", "c"), "[", "]", 0, 20, 5)
        );
    }

    @Test
    void givenNoItems_whenWrapItems_thenEmptyBrackets() {
        assertEquals(new WrappedItems(List.of("{}"), 0), TextLayout.wrapItems(List.of(), "{", "}", 0, 20, 5));
    }

    @Test
    void givenItemsWiderThanLine_whenWrapItems_thenBrokenBetweenItems() {
        assertEquals(
                new WrappedItems(List.of("[aaa, bbb,", "ccc, ddd]"), 0),
                TextLayout.wrapItems(List.of("aaa", "bbb", "ccc", "ddd"), "[", "]", 0, 10, 5)
        );
    }

    @Test
    void givenOmittedItems_whenWrapItems_thenEllipsisShownAndOmittedCounted() {
        assertEquals(
                new WrappedItems(List.of("[a, b, ...]"), 7),
                TextLayout.wrapItems(List.of("a", "b"), "[", "]", 7, 20, 5)
        );
    }

    @Test
    void givenMoreItemsThanLines_whenWrapItems_thenLastLineEndsWithEllipsisAndRestCounted() {
        assertEquals(
                new WrappedItems(List.of("[aaa, bbb,", "ccc, ...]"), 2),
                TextLayout.wrapItems(List.of("aaa", "bbb", "ccc", "ddd", "eee"), "[", "]", 0, 10, 2)
        );
    }

    @Test
    void givenEllipsisDoesNotFitOnLastLine_whenWrapItems_thenLastItemOnLineHidden() {
        assertEquals(
                new WrappedItems(List.of("[aaa, ...]"), 4),
                TextLayout.wrapItems(List.of("aaa", "bbbb", "cc", "dd", "ee"), "[", "]", 0, 10, 1)
        );
    }

    @Test
    void givenItemWiderThanLine_whenWrapItems_thenItemWrappedAndFollowingItemsContinue() {
        assertEquals(
                new WrappedItems(List.of("[a,", "bbbbbbbbbb", "bb, c]"), 0),
                TextLayout.wrapItems(List.of("a", "b".repeat(12), "c"), "[", "]", 0, 10, 5)
        );
    }

    @Test
    void givenItemWithNewline_whenWrapItems_thenEscaped() {
        assertEquals(
                new WrappedItems(List.of("[a\\nb]"), 0),
                TextLayout.wrapItems(List.of("a\nb"), "[", "]", 0, 20, 5)
        );
    }

    // ------------------------------------------------------------------------
    // TextLayout.WrappedItems#linesWithCaption
    // ------------------------------------------------------------------------

    @Test
    void givenHiddenItems_whenLinesWithCaption_thenHiddenItemsCounted() {
        assertEquals(Lines.of("[a, ...]", "(+3 more)"), new WrappedItems(List.of("[a, ...]"), 3).linesWithCaption());
    }

    @Test
    void givenNoHiddenItems_whenLinesWithCaption_thenOnlyLines() {
        assertEquals(Lines.of("[a]"), new WrappedItems(List.of("[a]"), 0).linesWithCaption());
    }

    // ------------------------------------------------------------------------
    // TextLayout#joinTrace
    // ------------------------------------------------------------------------

    @Test
    void givenShortTrace_whenJoinTrace_thenAllNamesJoined() {
        assertEquals("a -> b -> c", TextLayout.joinTrace(List.of("a", "b", "c"), " -> ", 100, 10, 2));
    }

    @Test
    void givenTraceWithMaxNames_whenJoinTrace_thenAllNamesJoined() {

        final List<String> names = IntStream.range(0, 10).mapToObj(i -> "name-" + i).toList();

        assertEquals(String.join(" -> ", names), TextLayout.joinTrace(names, " -> ", 100, 10, 2));
    }

    @Test
    void givenTraceLongerThanMaxNames_whenJoinTrace_thenMiddleLeftOut() {

        final List<String> names = IntStream.range(0, 11).mapToObj(i -> "name-" + i).toList();

        assertEquals(
                "name-0 -> name-1 -> ... (+7) -> name-9 -> name-10",
                TextLayout.joinTrace(names, " -> ", 100, 10, 2)
        );
    }

    @Test
    void givenLongName_whenJoinTrace_thenOnlyLongNameFitted() {
        assertEquals(
                "a".repeat(47) + "... -> rootCause",
                TextLayout.joinTrace(List.of("a".repeat(60), "rootCause"), " -> ", 50, 10, 2)
        );
    }

    @Test
    void givenNameWithNewline_whenJoinTrace_thenNotEscaped() {

        // The trace is escaped when it is wrapped, so its names are not
        // escaped beforehand
        assertEquals("a\nb -> c", TextLayout.joinTrace(List.of("a\nb", "c"), " -> ", 50, 10, 2));
    }

    @Test
    void givenLongNameWithNewline_whenJoinTrace_thenCutByEscapedWidth() {
        assertEquals("a\n" + "b".repeat(44) + "... -> c", TextLayout.joinTrace(List.of("a\n" + "b".repeat(60), "c"), " -> ", 50, 10, 2));
    }

    // ------------------------------------------------------------------------
    // TextLayout#caption
    // ------------------------------------------------------------------------

    @Test
    void givenCount_whenCaption_thenCountInParentheses() {
        assertEquals("(+6)", TextLayout.caption(6));
    }

    @Test
    void givenOne_whenCaptionWithPlural_thenSingular() {
        assertEquals("(+1 character)", TextLayout.caption(1, "character", "characters"));
    }

    @Test
    void givenMany_whenCaptionWithPlural_thenPlural() {
        assertEquals("(+240 characters)", TextLayout.caption(240, "character", "characters"));
    }

    @Test
    void givenSeveralCounts_whenCaption_thenCountsCombined() {
        assertEquals(
                Optional.of("(+240 characters, +1 diff)"),
                TextLayout.caption(
                        new TextLayout.Count(240, "character", "characters"),
                        new TextLayout.Count(1, "diff", "diffs")
                )
        );
    }

    @Test
    void givenZeroCount_whenCaption_thenCountLeftOut() {
        assertEquals(
                Optional.of("(+3 diffs)"),
                TextLayout.caption(
                        new TextLayout.Count(0, "character", "characters"),
                        new TextLayout.Count(3, "diff", "diffs")
                )
        );
    }

    @Test
    void givenOnlyZeroCounts_whenCaption_thenEmpty() {
        assertEquals(Optional.empty(), TextLayout.caption(new TextLayout.Count(0, "diff", "diffs")));
    }

    @Test
    void givenCharacterAtLineEnd_whenWrap_thenCharacterMovedToNextLine() {
        assertEquals(new Wrapped(List.of("Sam", "\uD83D\uDE00Ga", "mgee"), 0), TextLayout.wrap("Sam\uD83D\uDE00Gamgee", 4, 5));
        assertEquals(new Wrapped(List.of("Eowyn", "e\u0301Roha", "n"), 0), TextLayout.wrap("Eowyne\u0301Rohan", 6, 5));
    }

    @Test
    void givenCharacterAtEllipsis_whenWrap_thenCharacterHidden() {
        assertEquals(new Wrapped(List.of("S..."), 8), TextLayout.wrap("S\uD83D\uDE00amwise", 5, 1));
    }

    @Test
    void givenHiddenEscapedCharacters_whenWrap_thenHiddenCountedAsOriginalCharacters() {
        assertEquals(new Wrapped(List.of("\\n..."), 9), TextLayout.wrap("\n".repeat(10), 5, 1));
    }

    @Test
    void givenSpaceBeforeAccent_whenWrap_thenSpaceKeptWithAccent() {
        assertEquals(new Wrapped(List.of("abc", " \u0301def"), 0), TextLayout.wrap("abc  \u0301def", 5, 3));
    }

    @Test
    void givenCharacterWiderThanLineFollowedBySpace_whenWrap_thenCharacterTakesWholeLine() {
        assertEquals(
                new Wrapped(List.of("e\u0301\u0301\u0301\u0301", " "), 0),
                TextLayout.wrap("e\u0301\u0301\u0301\u0301 ", 4, 3)
        );
    }

    @Test
    void givenItemWithSpaceBeforeAccent_whenWrapItems_thenSpaceKeptWithAccent() {
        assertEquals(
                List.of("[Frodo", " \u0301Baggins,", "Sam]"),
                TextLayout.wrapItems(List.of("Frodo  \u0301Baggins", "Sam"), "[", "]", 0, 10, 5).lines()
        );
    }
}
