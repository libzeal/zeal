package io.github.libzeal.zeal.report.formatter.text.block;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class ParagraphTest {

    private static final String TEXT = "All we have to decide is what to do with the time that is given to us";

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
    void givenNoLines_whenMaximumLines_thenExceptionThrown() {

        final Paragraph paragraph = Paragraph.of(TEXT);

        assertThrows(IllegalArgumentException.class, () -> paragraph.maximumLines(0));
    }

    @Test
    void givenText_whenOfExactly_thenSpacesKeptAtBreak() {
        assertEquals(Lines.of("Frodo", "  Baggins"), Paragraph.ofExactly("Frodo  Baggins").render(Space.of(10)));
    }

    @Test
    void givenRunList_whenOf_thenRunsShownInOrder() {
        assertEquals(
                Lines.of("\"Frodo\""),
                Paragraph.of(List.of(Run.opening("\""), Run.text("Frodo"), Run.closing("\""))).render(Space.of(10))
        );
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

    private static Paragraph hobbits(final String... names) {
        return Paragraph.builder()
                .addAll(List.of(names), Run::item, Run.separator(", "))
                .counting("hobbit", "hobbits")
                .build()
                .maximumLines(1);
    }

    @Test
    void givenNullUnit_whenCounting_thenExceptionThrown() {

        final Paragraph.Builder builder = Paragraph.builder();

        assertThrows(NullPointerException.class, () -> builder.counting(null));
        assertThrows(NullPointerException.class, () -> builder.counting(null, "hobbits"));
        assertThrows(NullPointerException.class, () -> builder.counting("hobbit", null));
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
    void givenRunAfterClosingRun_whenAdd_thenExceptionThrown() {

        final Paragraph.Builder builder = Paragraph.builder().closing(Run.closing("]"));

        assertThrows(IllegalStateException.class, () -> builder.add(Run.text("Frodo")));
        assertThrows(IllegalStateException.class, () -> builder.addAll(List.of(), Run::item, Run.separator(", ")));
    }

    @Test
    void givenNoUnit_whenCutShort_thenCharactersCounted() {
        assertEquals(
                Lines.of("Frodo...", "(+8 characters)"),
                Paragraph.builder().add(Run.text("Frodo Baggins")).build().maximumLines(1).render(Space.of(8))
        );
    }

    private static Paragraph fellowship() {
        return Paragraph.builder()
                .add(Run.opening("["))
                .addAll(List.of("Frodo", "Sam", "Merry", "Pippin"), Run::item, Run.separator(", "))
                .closing(Run.closing("]"))
                .counting("more")
                .build();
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
    void givenSemicolonAtEndOfLineBeforeTextRun_whenRender_thenNoBreakBetweenRuns() {
        assertEquals(Lines.of("Frodo;", "Sam"), Paragraph.of(Run.whole("Frodo;"), Run.text("Sam")).render(Space.of(6)));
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
}
