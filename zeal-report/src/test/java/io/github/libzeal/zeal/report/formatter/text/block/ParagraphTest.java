package io.github.libzeal.zeal.report.formatter.text.block;

import io.github.libzeal.zeal.report.formatter.text.theme.Role;
import io.github.libzeal.zeal.report.formatter.text.theme.Symbols;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class ParagraphTest {

    private static final String TEXT = "All we have to decide is what to do with the time that is given to us";

    // -------------------------------------------------------------------------
    // render
    // -------------------------------------------------------------------------

    @Test
    void givenNoMaximum_whenRender_thenAllTextShown() {
        assertEquals(
                Lines.of("All we have to decide is what to", "do with the time that is given", "to us"),
                Paragraph.of(TEXT).render(Space.of(32))
        );
    }

    @Test
    void givenMaximumLines_whenRender_thenRestCounted() {
        assertEquals(
                Lines.of("All we have to decide is what to", "do with the time that is give...", "(+7 characters)"),
                Paragraph.of(TEXT).maximumLines(2).render(Space.of(32))
        );
    }

    @Test
    void givenEmptyText_whenRender_thenOneBlankLine() {
        assertEquals(Lines.of(""), Paragraph.of("").render(Space.of(10)));
    }

    @Test
    void givenAnyWidth_whenRender_thenNeverFails() {
        for (int width = -5; width < 5; width++) {
            assertEquals(Lines.of("a...", "(+5 characters)"), Paragraph.of("abcdef").maximumLines(1).render(Space.of(width)));
        }
    }

    @Test
    void givenWholeRunThatFits_whenRender_thenLineBreaksBeforeIt() {
        assertEquals(
                Lines.of("Frodo of", "{+the Shire+}"),
                Paragraph.of(Run.text("Frodo of "), Run.opening("{+"), Run.whole("the Shire"), Run.closing("+}"))
                        .render(Space.of(14))
        );
    }

    @Test
    void givenWholeRunWiderThanLine_whenRender_thenBrokenAtItsSpacesWhichAreKept() {
        assertEquals(
                Lines.of("{+Frodo", " Baggins+}"),
                Paragraph.of(Run.opening("{+"), Run.whole("Frodo Baggins"), Run.closing("+}")).render(Space.of(10))
        );
    }

    @Test
    void givenItemWiderThanLine_whenRender_thenBrokenAtItsSpacesWhichAreDropped() {
        assertEquals(Lines.of("Frodo", "Baggins"), Paragraph.of(Run.item("Frodo Baggins")).render(Space.of(10)));
    }

    @Test
    void givenTextWithoutSpacesBeforeDecoration_whenSplit_thenDecorationKeptWithText() {
        assertEquals(
                Lines.of("\"aaaaaaa", "aaa\""),
                Paragraph.of(Run.opening("\""), Run.exact("a".repeat(10)), Run.closing("\"")).render(Space.of(8))
        );
    }

    @Test
    void givenDecorationWiderThanLine_whenRender_thenDecorationKeptWhole() {
        assertEquals(
                Lines.of("<<<<<<", "Sam"),
                Paragraph.of(Run.opening("<<<<<<"), Run.text(" Sam")).render(Space.of(4))
        );
    }

    @Test
    void givenListWithoutRoomForEllipsisAfterSeparator_whenRender_thenEarlierSeparatorUsed() {
        assertEquals(
                Lines.of("[Frodo, ...]", "(+3 more)"),
                fellowship().maximumLines(1).render(Space.of(12))
        );
    }

    @Test
    void givenListThatFits_whenRender_thenClosingShownOnce() {
        assertEquals(Lines.of("[Frodo, Sam, Merry,", "Pippin]"), fellowship().render(Space.of(20)));
    }

    @Test
    void givenItems_whenRender_thenOnlyReachedItemsMade() {

        final List<String> made = new ArrayList<>();
        final List<Integer> items = IntStream.range(0, 1_000).boxed().toList();
        final Paragraph paragraph = Paragraph.builder()
                .addAll(items, item -> {
                    made.add(String.valueOf(item));
                    return Run.item(String.valueOf(item));
                }, Run.separator(", "))
                .counting("more")
                .build()
                .maximumLines(1);

        assertEquals(Lines.of("0, 1, ...", "(+998 more)"), paragraph.render(Space.of(10)));
        assertTrue(made.size() < 20, "Made " + made.size());
    }

    @Test
    void givenSingularAndPluralUnits_whenRender_thenUnitMatchesCount() {
        assertEquals(Lines.of("Frodo, ...", "(+1 hobbit)"), hobbits("Frodo", "Peregrin").render(Space.of(10)));
        assertEquals(Lines.of("Frodo, ...", "(+2 hobbits)"), hobbits("Frodo", "Peregrin", "Sam").render(Space.of(10)));
    }

    @Test
    void givenNoItems_whenRender_thenOnlyOtherRuns() {
        assertEquals(
                Lines.of("[]"),
                Paragraph.builder()
                        .add(Run.opening("["))
                        .addAll(List.of(), Run::item, Run.separator(", "))
                        .closing(Run.closing("]"))
                        .build()
                        .render(Space.of(10))
        );
    }

    @Test
    void givenTextLongerThanEscapedAtOnce_whenRender_thenAllLinesShown() {

        final Lines lines = Paragraph.of("Frodo\n".repeat(1_000)).render(Space.of(14));

        assertEquals(500, lines.height());
        assertEquals("Frodo\\nFrodo\\n", lines.asList().getFirst());
    }

    @Test
    void givenSpacesOnBothSidesOfRunBoundary_whenRender_thenAllDroppedAtBreak() {
        assertEquals(Lines.of("Frodo", "Sam"), Paragraph.of(Run.text("Frodo "), Run.text(" Sam")).render(Space.of(6)));
        assertEquals(Lines.of("Frodo", "Sam"), Paragraph.of(Run.text("Frodo "), Run.text("  "), Run.text(" Sam")).render(Space.of(6)));
    }

    @Test
    void givenItemStartingWithSpace_whenRender_thenSpaceDroppedAtBreak() {
        assertEquals(
                Lines.of("Frodo,", "Sam"),
                Paragraph.builder().addAll(List.of("Frodo", " Sam"), Run::item, Run.separator(", ")).build().render(Space.of(7))
        );
    }

    @Test
    void givenSpacesKeptAfterRunBoundary_whenRender_thenOnlySpacesBeforeItDropped() {
        assertEquals(Lines.of("Frodo", " Sam"), Paragraph.of(Run.text("Frodo "), Run.exact(" Sam")).render(Space.of(6)));
    }

    @Test
    void givenSpacesKeptBeforeRunBoundary_whenRender_thenOnlySpacesAfterItDropped() {
        assertEquals(Lines.of("Frodo ", "Sam"), Paragraph.of(Run.exact("Frodo "), Run.text(" Sam")).render(Space.of(6)));
    }

    @Test
    void givenSpacesOnBothSidesOfRunBoundaryAfterLastLine_whenRender_thenSpacesCounted() {
        assertEquals(
                Lines.of("Frodo...", "(+5 characters)"),
                Paragraph.of(Run.text("Frodo "), Run.text(" Sam")).maximumLines(1).render(Space.of(8))
        );
    }

    @Test
    void givenTextSplitIntoRuns_whenRender_thenSameAsWholeText() {

        final String text = "Not all  those who   wander are lost";

        for (int split = 1; split < text.length(); split++) {

            final Paragraph runs = Paragraph.of(Run.text(text.substring(0, split)), Run.text(text.substring(split)));

            for (int width = 4; width < text.length(); width++) {
                assertEquals(Paragraph.of(text).render(Space.of(width)), runs.render(Space.of(width)), "Split " + split + ", width " + width);
            }
        }
    }

    @Test
    void givenLongRunOfSpaces_whenRender_thenSpacesDroppedAtBreak() {
        assertEquals(Lines.of("a", "b"), Paragraph.of("a" + " ".repeat(3_000) + "b").render(Space.of(10)));
    }

    @Test
    void givenCharacterLongerThanEscapedAtOnce_whenRender_thenCharacterKeptWhole() {

        final String accented = "e" + "\u0301".repeat(2_000);

        assertEquals(List.of(accented, "x"), Paragraph.of(accented + "x").render(Space.of(10)).asList());
    }

    @Test
    void givenDecorationWiderThanLineFollowedByText_whenRender_thenTextStartsNextLine() {
        assertEquals(Lines.of("<<<<<<", "Sam"), Paragraph.of(Run.opening("<<<<<<"), Run.text("Sam")).render(Space.of(4)));
    }

    @Test
    void givenCharacterAsWideAsLineBeforeDecoration_whenRender_thenDecorationStartsNextLine() {

        final String accented = "e\u0301\u0301\u0301";

        assertEquals(
                List.of(accented, "\""),
                Paragraph.of(Run.exact(accented), Run.closing("\"")).render(Space.of(4)).asList()
        );
    }

    @Test
    void givenSemicolonAtEndOfWholeRun_whenTooWideForLine_thenBrokenAfterSemicolon() {
        assertEquals(
                Lines.of("Frodo;", "Sam", "Gamgee"),
                Paragraph.of(Run.whole("Frodo;"), Run.text("Sam Gamgee")).render(Space.of(8))
        );
    }

    @Test
    void givenSemicolonAtEndOfRun_whenRender_thenBrokenAfterItUnlessClosingFollows() {
        assertEquals(Lines.of("a=1;b=2;", "c=3"), Paragraph.of(Run.text("a=1;b=2;"), Run.text("c=3")).render(Space.of(8)));
        assertEquals(
                Lines.of("a=1;b=2;", "{+c=3+}"),
                Paragraph.of(Run.exact("a=1;b=2;"), Run.opening("{+"), Run.whole("c=3"), Run.closing("+}")).render(Space.of(10))
        );
        assertEquals(Lines.of("a=1;", "b=2;\""), Paragraph.of(Run.text("a=1;b=2;"), Run.closing("\"")).render(Space.of(8)));
        assertEquals(Lines.of("a=1;", "b=2;..."), Paragraph.of(Run.text("a=1;b=2;"), Run.elided(5)).render(Space.of(8)));
    }

    @Test
    void givenAccentAfterSemicolonAtEndOfRun_whenRender_thenNotBrokenBetweenThem() {
        assertEquals(
                Lines.of("a=1;", "b=2;\u0301c"),
                Paragraph.of(Run.text("a=1;b=2;"), Run.text("\u0301c")).render(Space.of(8))
        );
    }

    @Test
    void givenOpeningBeforeTextStartingWithSpace_whenRender_thenNotBrokenBetweenThem() {
        assertEquals(
                Lines.of("Frodo", "{+ of+}"),
                Paragraph.of(Run.whole("Frodo"), Run.opening("{+"), Run.whole(" of"), Run.closing("+}")).render(Space.of(7))
        );
    }

    @Test
    void givenOnlySpaceBeforeOpening_whenSplit_thenLineOfOnlySpacesNotLeft() {
        assertEquals(
                Lines.of(" {+Bag", "gins+}"),
                Paragraph.of(Run.exact(" "), Run.opening("{+"), Run.whole("Baggins"), Run.closing("+}")).render(Space.of(6))
        );
    }

    @Test
    void givenClosingAfterClosingThatEndsLine_whenSplit_thenEndOfTextMovedWithThem() {
        assertEquals(
                Lines.of("{+Bagg", "ins+}\""),
                Paragraph.of(Run.opening("{+"), Run.whole("Baggins"), Run.closing("+}"), Run.closing("\"")).render(Space.of(11))
        );
    }

    @Test
    void givenShortTextBeforeClosing_whenSplit_thenTextMovedWhole() {
        assertEquals(
                Lines.of("Frodo", "{+of+}\""),
                Paragraph.of(Run.whole("Frodo"), Run.opening("{+"), Run.whole("of"), Run.closing("+}"), Run.closing("\""))
                        .render(Space.of(11))
        );
    }

    @Test
    void givenOnlyDecorationsOnLine_whenSplit_thenBrokenBetweenThem() {
        assertEquals(
                Lines.of("{++}", "\""),
                Paragraph.of(Run.opening("{+"), Run.closing("+}"), Run.closing("\"")).render(Space.of(4))
        );
    }

    @Test
    void givenOpeningAtEndOfLine_whenSplit_thenOpeningStartsNextLineWithText() {
        assertEquals(
                Lines.of("Frodo", "\"{+Baggi", "ns+}"),
                Paragraph.of(Run.whole("Frodo"), Run.opening("\""), Run.opening("{+"), Run.whole("Baggins"), Run.closing("+}"))
                        .render(Space.of(8))
        );
    }

    @Test
    void givenShortTextBeforeWideWholeRun_whenRender_thenWholeRunSplit() {
        assertEquals(Lines.of("abbbb", "bbbbb"), Paragraph.of(Run.text("a"), Run.whole("b".repeat(9))).render(Space.of(5)));
    }

    @Test
    void givenSemicolonAtEndOfLineBeforeTextRun_whenRender_thenNoBreakBetweenRuns() {
        assertEquals(Lines.of("Frodo;", "Sam"), Paragraph.of(Run.whole("Frodo;"), Run.text("Sam")).render(Space.of(6)));
    }

    @Test
    void givenShortText_whenWrap_thenOneLine() {
        assertEquals(new Wrapped(List.of("abc"), 0), wrap("abc", 10, 5));
    }

    @Test
    void givenEmptyText_whenWrap_thenOneEmptyLine() {
        assertEquals(new Wrapped(List.of(""), 0), wrap("", 10, 5));
    }

    @Test
    void givenSpaces_whenWrap_thenBrokenAtLastSpaceThatFits() {
        assertEquals(new Wrapped(List.of("aaa bbb", "ccc"), 0), wrap("aaa bbb ccc", 7, 5));
    }

    @Test
    void givenSemicolons_whenWrap_thenBrokenAfterLastSemicolonThatFits() {
        assertEquals(new Wrapped(List.of("a=1;b=2;", "c=3"), 0), wrap("a=1;b=2;c=3", 8, 5));
    }

    @Test
    void givenNoBreakingCharacters_whenWrap_thenBrokenAtWidth() {
        assertEquals(new Wrapped(List.of("abcd", "efgh", "ij"), 0), wrap("abcdefghij", 4, 5));
    }

    @Test
    void givenNewline_whenWrap_thenEscapedRatherThanBroken() {
        assertEquals(new Wrapped(List.of("a\\nb"), 0), wrap("a\nb", 10, 5));
    }

    @Test
    void givenMoreLinesThanMax_whenWrap_thenLastLineEndsWithEllipsisAndHiddenCounted() {

        final Wrapped wrapped = wrap("x".repeat(30), 10, 2);

        assertEquals(List.of("x".repeat(10), "x".repeat(7) + "..."), wrapped.lines());
        assertEquals(13, wrapped.hiddenCharacters());
        assertTrue(wrapped.isTruncated());
    }

    @Test
    void givenEscapeSequenceAtBreak_whenWrap_thenSequenceNotSplit() {

        final Wrapped wrapped = wrap("abc\nde", 4, 5);

        assertEquals(List.of("abc", "\\nde"), wrapped.lines());
    }

    @Test
    void givenEllipsisAfterBreakingSpace_whenWrap_thenEllipsisKeptWithPrecedingText() {

        final Wrapped wrapped = wrap("aaa bbb ...", 8, 5);

        assertEquals(List.of("aaa", "bbb ..."), wrapped.lines());
    }

    private static WrappedItems wrapItems(
            final List<String> items,
            final String open,
            final String close,
            final int omitted,
            final int width,
            final int maxLines
    ) {

        final Paragraph paragraph = items(items, open, close, omitted).maximumLines(maxLines);
        final List<String> lines = new ArrayList<>(paragraph.render(Space.of(width)).asList());
        final int hidden = removeCaption(lines);

        return new WrappedItems(lines, hidden);
    }

    @Test
    void givenItemsThatFit_whenWrapItems_thenSingleLine() {
        assertEquals(
                new WrappedItems(List.of("[a, b, c]"), 0),
                wrapItems(List.of("a", "b", "c"), "[", "]", 0, 20, 5)
        );
    }

    @Test
    void givenNoItems_whenWrapItems_thenEmptyBrackets() {
        assertEquals(new WrappedItems(List.of("{}"), 0), wrapItems(List.of(), "{", "}", 0, 20, 5));
    }

    @Test
    void givenItemsWiderThanLine_whenWrapItems_thenBrokenBetweenItems() {
        assertEquals(
                new WrappedItems(List.of("[aaa, bbb,", "ccc, ddd]"), 0),
                wrapItems(List.of("aaa", "bbb", "ccc", "ddd"), "[", "]", 0, 10, 5)
        );
    }

    @Test
    void givenOmittedItems_whenWrapItems_thenEllipsisShownAndOmittedCounted() {
        assertEquals(
                new WrappedItems(List.of("[a, b, ...]"), 7),
                wrapItems(List.of("a", "b"), "[", "]", 7, 20, 5)
        );
    }

    @Test
    void givenMoreItemsThanLines_whenWrapItems_thenLastLineEndsWithEllipsisAndRestCounted() {
        assertEquals(
                new WrappedItems(List.of("[aaa, bbb,", "ccc, ...]"), 2),
                wrapItems(List.of("aaa", "bbb", "ccc", "ddd", "eee"), "[", "]", 0, 10, 2)
        );
    }

    @Test
    void givenEllipsisDoesNotFitOnLastLine_whenWrapItems_thenLastItemOnLineHidden() {
        assertEquals(
                new WrappedItems(List.of("[aaa, ...]"), 4),
                wrapItems(List.of("aaa", "bbbb", "cc", "dd", "ee"), "[", "]", 0, 10, 1)
        );
    }

    @Test
    void givenItemWiderThanLine_whenWrapItems_thenItemWrappedAndFollowingItemsContinue() {
        assertEquals(
                new WrappedItems(List.of("[a,", "bbbbbbbbbb", "bb, c]"), 0),
                wrapItems(List.of("a", "b".repeat(12), "c"), "[", "]", 0, 10, 5)
        );
    }

    @Test
    void givenItemWithNewline_whenWrapItems_thenEscaped() {
        assertEquals(
                new WrappedItems(List.of("[a\\nb]"), 0),
                wrapItems(List.of("a\nb"), "[", "]", 0, 20, 5)
        );
    }

    @Test
    void givenCharacterAtLineEnd_whenWrap_thenCharacterMovedToNextLine() {
        assertEquals(new Wrapped(List.of("Sam", "\uD83D\uDE00Ga", "mgee"), 0), wrap("Sam\uD83D\uDE00Gamgee", 4, 5));
        assertEquals(new Wrapped(List.of("Eowyn", "e\u0301Roha", "n"), 0), wrap("Eowyne\u0301Rohan", 6, 5));
    }

    @Test
    void givenCharacterAtEllipsis_whenWrap_thenCharacterHidden() {
        assertEquals(new Wrapped(List.of("S..."), 8), wrap("S\uD83D\uDE00amwise", 5, 1));
    }

    @Test
    void givenHiddenEscapedCharacters_whenWrap_thenHiddenCountedAsOriginalCharacters() {
        assertEquals(new Wrapped(List.of("\\n..."), 9), wrap("\n".repeat(10), 5, 1));
    }

    @Test
    void givenSpaceBeforeAccent_whenWrap_thenSpaceKeptWithAccent() {
        assertEquals(new Wrapped(List.of("abc", " \u0301def"), 0), wrap("abc  \u0301def", 5, 3));
    }

    @Test
    void givenCharacterWiderThanLineFollowedBySpace_whenWrap_thenCharacterTakesWholeLine() {
        assertEquals(
                new Wrapped(List.of("e\u0301\u0301\u0301\u0301", " "), 0),
                wrap("e\u0301\u0301\u0301\u0301 ", 4, 3)
        );
    }

    @Test
    void givenItemWithSpaceBeforeAccent_whenWrapItems_thenSpaceKeptWithAccent() {
        assertEquals(
                List.of("[Frodo", " \u0301Baggins,", "Sam]"),
                wrapItems(List.of("Frodo  \u0301Baggins", "Sam"), "[", "]", 0, 10, 5).lines()
        );
    }

    @Test
    void givenTextNeedingManyLines_whenWrap_thenEveryLineKept() {

        final Wrapped wrapped = wrap("Frodo ".repeat(50).strip(), 6, 100);

        assertEquals(50, wrapped.lines().size());
        assertEquals(0, wrapped.hiddenCharacters());
    }

    @Test
    void givenLastLineCharacterWiderThanEllipsisRoom_whenWrap_thenWholeLineHidden() {

        final String accented = "e" + "\u0301".repeat(5);
        final Wrapped wrapped = wrap("abc " + accented + " x", 4, 2);

        assertEquals(List.of("abc", "..."), wrapped.lines());
        assertEquals(1 + accented.length() + 2, wrapped.hiddenCharacters());
    }

    @Test
    void givenOnlyLineCharacterWiderThanEllipsisRoom_whenWrap_thenEverythingHidden() {

        final String text = "e" + "\u0301".repeat(5) + " x";
        final Wrapped wrapped = wrap(text, 4, 1);

        assertEquals(List.of("..."), wrapped.lines());
        assertEquals(text.length(), wrapped.hiddenCharacters());
    }

    @Test
    void givenCharacterLongerThanLinesReach_whenWrap_thenCharacterKeptWhole() {

        final String accented = "e" + "\u0301".repeat(20);
        final Wrapped wrapped = wrap(accented + " Frodo", 1, 3);

        assertEquals(List.of(accented, "Frod", "o"), wrapped.lines());
        assertEquals(0, wrapped.hiddenCharacters());
    }

    @Test
    void givenRunOfSpacesLongerThanLinesReach_whenWrap_thenWholeRunDroppedAtBreak() {

        final Wrapped wrapped = wrap("a" + " ".repeat(100) + "b", 5, 2);

        assertEquals(List.of("a", "b"), wrapped.lines());
        assertEquals(0, wrapped.hiddenCharacters());
    }

    @Test
    void givenRunOfSpacesLongerThanLinesReachOnLastLine_whenWrap_thenSpacesHidden() {

        final Wrapped wrapped = wrap("a" + " ".repeat(100) + "b", 5, 1);

        assertEquals(List.of("a..."), wrapped.lines());
        assertEquals(101, wrapped.hiddenCharacters());
    }

    @Test
    void givenOnlyItemOnLastLineWithoutRoomForEnding_whenWrapItems_thenItemShortenedBeforeEnding() {

        final WrappedItems wrapped = wrapItems(List.of("abcdefgh", "x"), "[", "]", 0, 10, 1);

        assertEquals(List.of("[abcde...]"), wrapped.lines());
        assertEquals(1, wrapped.hiddenItems());
    }

    @Test
    void givenLastItemOnLastLineWithoutRoomForEnding_whenWrapItems_thenItemHidden() {

        final WrappedItems wrapped = wrapItems(List.of("Frodo", "Sam", "Merry", "Pippin"), "[", "]", 0, 12, 1);

        assertEquals(List.of("[Frodo, ...]"), wrapped.lines());
        assertEquals(3, wrapped.hiddenItems());
    }

    @Test
    void givenItemWiderThanLines_whenWrapItems_thenItemSplitAndCutWithEllipsisAndClosingBracket() {

        final WrappedItems wrapped = wrapItems(List.of("a".repeat(40), "x"), "[", "]", 0, 5, 3);

        assertEquals(List.of("[aaaa", "aaaaa", "a...]"), wrapped.lines());
        assertEquals(1, wrapped.hiddenItems());
    }

    @Test
    void givenItemCharacterLongerThanLinesReach_whenWrapItems_thenCharacterKeptWhole() {

        final String accented = "e" + "\u0301".repeat(40);
        final WrappedItems wrapped = wrapItems(List.of(accented, "x"), "[", "]", 0, 4, 3);

        assertEquals(List.of("[", accented, ", x]"), wrapped.lines());
        assertEquals(0, wrapped.hiddenItems());
    }

    @Test
    void givenItemCharacterLongerThanLinesReachOnLastLine_whenWrapItems_thenItemHiddenAndCounted() {

        final String accented = "e" + "\u0301".repeat(40);
        final WrappedItems wrapped = wrapItems(List.of(accented, "x"), "[", "]", 0, 4, 2);

        assertEquals(List.of("[", "...]"), wrapped.lines());
        assertEquals(2, wrapped.hiddenItems());
    }

    @Test
    void givenItemWithRunOfSpaces_whenWrapItems_thenRunDroppedAtBreak() {

        final WrappedItems wrapped = wrapItems(List.of("Frodo   Baggins", "x"), "[", "]", 0, 8, 3);

        assertEquals(List.of("[Frodo", "Baggins,", "x]"), wrapped.lines());
        assertEquals(0, wrapped.hiddenItems());
    }

    @Test
    void givenManyShortItems_whenWrapItems_thenEveryItemOnItsOwnLine() {

        final List<String> items = List.of("a", "b", "c", "d", "e", "f", "g", "h", "i", "j", "k");
        final WrappedItems wrapped = wrapItems(items, "[", "]", 0, 4, 20);

        assertEquals(List.of("[a,", "b,", "c,", "d,", "e,", "f,", "g,", "h,", "i,", "j,", "k]"), wrapped.lines());
        assertEquals(0, wrapped.hiddenItems());
    }

    // -------------------------------------------------------------------------
    // maximumLines
    // -------------------------------------------------------------------------

    @Test
    void givenNoLines_whenMaximumLines_thenExceptionThrown() {

        final Paragraph paragraph = Paragraph.of(TEXT);

        assertThrows(IllegalArgumentException.class, () -> paragraph.maximumLines(0));
    }

    @Test
    void givenDecorationThatDoesNotFit_whenCutShort_thenDecorationLeftOut() {
        assertEquals(
                Lines.of("ab...", "(+1 character)"),
                Paragraph.of(Run.text("ab"), Run.opening("{+"), Run.whole("c"), Run.closing("+}"))
                        .maximumLines(1)
                        .render(Space.of(5))
        );
    }

    @Test
    void givenDecorationsWhenCutShort_whenRender_thenDecorationsShownBeforeCut() {
        assertEquals(
                Lines.of("<<Frodo...", "(+8 characters)"),
                Paragraph.of(Run.opening("<<"), Run.text("Frodo Baggins"), Run.closing(">>"))
                        .maximumLines(1)
                        .render(Space.of(10))
        );
    }

    @Test
    void givenElidedRunNotShown_whenCutShort_thenElidedCounted() {
        assertEquals(
                Lines.of("Frodo...", "(+248 characters)"),
                Paragraph.of(Run.text("Frodo Baggins"), Run.elided(240)).maximumLines(1).render(Space.of(8))
        );
    }

    @Test
    void givenItemShownInPart_whenCutShort_thenItemNotCounted() {
        assertEquals(
                Lines.of("Frodo...", "(+1 more)"),
                Paragraph.builder()
                        .addAll(List.of("Frodo Baggins", "Sam"), Run::item, Run.separator(", "))
                        .counting("more")
                        .build()
                        .maximumLines(1)
                        .render(Space.of(10))
        );
    }

    @Test
    void givenListCutShortAtSeparator_whenRender_thenSeparatorShownBeforeEllipsis() {
        assertEquals(
                Lines.of("[Frodo, Sam, ...]", "(+2 more)"),
                fellowship().maximumLines(1).render(Space.of(18))
        );
    }

    @Test
    void givenNoUnit_whenCutShort_thenCharactersCounted() {
        assertEquals(
                Lines.of("Frodo...", "(+8 characters)"),
                Paragraph.builder().add(Run.text("Frodo Baggins")).build().maximumLines(1).render(Space.of(8))
        );
    }

    @Test
    void givenCutAfterSpace_whenCutShort_thenSpaceDroppedBeforeEllipsis() {
        assertEquals(Lines.of("abc...", "(+8 characters)"), Paragraph.of("abc def ghi").maximumLines(1).render(Space.of(7)));
    }

    @Test
    void givenDecorationEndingWithSpaceBeforeCut_whenCutShort_thenSpaceKeptAndTextCounted() {
        assertEquals(
                Lines.of("> ...", "(+13 characters)"),
                Paragraph.of(Run.opening("> "), Run.text("Frodo Baggins")).maximumLines(1).render(Space.of(5))
        );
    }

    @Test
    void givenClosingText_whenCutShort_thenClosingEscapedAndNotCounted() {
        assertEquals(
                "Frodo...\\n\n(+8 characters)",
                Paragraph.builder()
                        .add(Run.text("Frodo Baggins"))
                        .closing(Run.text("\n"))
                        .build()
                        .maximumLines(1)
                        .render(Space.of(10))
                        .toString()
        );
    }

    @Test
    void givenAlwaysCountedClosingRun_whenCutShort_thenStillCounted() {
        assertEquals(
                Lines.of("Fro......", "(+12 characters)"),
                Paragraph.builder()
                        .add(Run.text("Frodo Baggins"))
                        .closing(Run.omitted(2))
                        .build()
                        .maximumLines(1)
                        .render(Space.of(9))
        );
    }

    @Test
    void givenNotTruncated_whenLines_thenOnlyLines() {
        assertEquals(Lines.of("abc", "def"), Paragraph.of("abc def").render(Space.of(3)));
    }

    @Test
    void givenTruncated_whenLines_thenHiddenCharactersCounted() {
        assertEquals(Lines.of("abcdefg...", "(+13 characters)"), Paragraph.of("abcdefghijklmnopqrst").maximumLines(1).render(Space.of(10)));
        assertEquals(Lines.of("abc...", "(+1 character)"), Paragraph.of(Run.text("abc"), Run.omitted(1)).render(Space.of(10)));
    }

    @Test
    void givenHiddenItems_whenLines_thenHiddenItemsCounted() {
        assertEquals(Lines.of("[a, ...]", "(+3 more)"), items(List.of("a", "b", "c", "d"), 0).maximumLines(1).render(Space.of(10)));
    }

    @Test
    void givenNoHiddenItems_whenLines_thenOnlyLines() {
        assertEquals(Lines.of("[a]"), items(List.of("a"), 0).render(Space.of(10)));
    }

    @Test
    void givenLastLineCutShort_whenWrap_thenLineShortenedBeforeEllipsis() {

        final Wrapped wrapped = wrap("abc def ghi", 4, 2);

        assertEquals(List.of("abc", "d..."), wrapped.lines());
        assertEquals(6, wrapped.hiddenCharacters());
    }

    // -------------------------------------------------------------------------
    // ofExactly
    // -------------------------------------------------------------------------

    @Test
    void givenText_whenOfExactly_thenSpacesKeptAtBreak() {
        assertEquals(Lines.of("Frodo", "  Baggins"), Paragraph.ofExactly("Frodo  Baggins").render(Space.of(10)));
    }

    // -------------------------------------------------------------------------
    // of
    // -------------------------------------------------------------------------

    @Test
    void givenRunList_whenOf_thenRunsShownInOrder() {
        assertEquals(
                Lines.of("\"Frodo\""),
                Paragraph.of(List.of(Run.opening("\""), Run.text("Frodo"), Run.closing("\""))).render(Space.of(10))
        );
    }

    // -------------------------------------------------------------------------
    // counting
    // -------------------------------------------------------------------------

    @Test
    void givenNullUnit_whenCounting_thenExceptionThrown() {

        final Paragraph.Builder builder = Paragraph.builder();

        assertThrows(NullPointerException.class, () -> builder.counting(null));
        assertThrows(NullPointerException.class, () -> builder.counting(null, "hobbits"));
        assertThrows(NullPointerException.class, () -> builder.counting("hobbit", null));
    }

    // -------------------------------------------------------------------------
    // add
    // -------------------------------------------------------------------------

    @Test
    void givenRunAfterClosingRun_whenAdd_thenExceptionThrown() {

        final Paragraph.Builder builder = Paragraph.builder().closing(Run.closing("]"));

        assertThrows(IllegalStateException.class, () -> builder.add(Run.text("Frodo")));
        assertThrows(IllegalStateException.class, () -> builder.addAll(List.of(), Run::item, Run.separator(", ")));
    }

    // -------------------------------------------------------------------------
    // as
    // -------------------------------------------------------------------------

    private static final Symbols ADDED_IN_BRACES =
            role -> role == Role.ADDED ? new Symbols.Pair("{+", "+}") : Symbols.Pair.NONE;

    @Test
    void givenRoleWithSymbols_whenAs_thenSymbolsAroundWholeParagraph() {
        assertEquals(
                Lines.of("{+Frodo Baggins+}"),
                Paragraph.of("Frodo Baggins").as(Role.ADDED).render(new Space(30, ADDED_IN_BRACES))
        );
    }

    @Test
    void givenRoleWithSymbolsAndMaximumLines_whenAs_thenClosingSymbolKeptAfterEllipsis() {

        final String text = Paragraph.of("Frodo Baggins")
                .as(Role.ADDED)
                .maximumLines(1)
                .render(new Space(12, ADDED_IN_BRACES))
                .toString();

        assertTrue(text.startsWith("{+Frodo...+}"), text);
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private static Paragraph hobbits(final String... names) {
        return Paragraph.builder()
                .addAll(List.of(names), Run::item, Run.separator(", "))
                .counting("hobbit", "hobbits")
                .build()
                .maximumLines(1);
    }

    private static Paragraph fellowship() {
        return Paragraph.builder()
                .add(Run.opening("["))
                .addAll(List.of("Frodo", "Sam", "Merry", "Pippin"), Run::item, Run.separator(", "))
                .closing(Run.closing("]"))
                .counting("more")
                .build();
    }

    private record Wrapped(List<String> lines, int hiddenCharacters) {

        private boolean isTruncated() {
            return hiddenCharacters > 0;
        }
    }

    private record WrappedItems(List<String> lines, int hiddenItems) {
    }

    private static Wrapped wrap(final String text, final int width, final int maxLines) {

        final List<String> lines = new ArrayList<>(Paragraph.of(text).maximumLines(maxLines).render(Space.of(width)).asList());
        final int hidden = removeCaption(lines);

        return new Wrapped(lines, hidden);
    }

    private static Paragraph items(final List<String> items, final int omitted) {
        return items(items, "[", "]", omitted);
    }

    private static Paragraph items(final List<String> items, final String open, final String close, final int omitted) {

        final Run separator = Run.separator(", ");
        final Paragraph.Builder paragraph = Paragraph.builder()
                .add(Run.opening(open))
                .addAll(items, Run::item, separator)
                .counting("more");

        if (omitted > 0) {

            if (!items.isEmpty()) {
                paragraph.add(separator);
            }

            paragraph.add(Run.omitted(omitted));
        }

        return paragraph.closing(Run.closing(close)).build();
    }

    // Removes the caption from the end of the supplied lines, if there is one,
    // and obtains the count in it
    private static int removeCaption(final List<String> lines) {

        final Matcher caption = Pattern
                .compile("\\(\\+(\\d+) (characters?|more)\\)")
                .matcher(lines.getLast());

        if (lines.size() > 1 && caption.matches()) {
            lines.removeLast();
            return Integer.parseInt(caption.group(1));
        }

        return 0;
    }
}
