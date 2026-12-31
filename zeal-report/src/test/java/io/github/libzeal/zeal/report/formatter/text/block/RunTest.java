package io.github.libzeal.zeal.report.formatter.text.block;

import io.github.libzeal.zeal.report.formatter.text.block.SingleRun.FixedRun;
import io.github.libzeal.zeal.report.formatter.text.block.SingleRun.FlowingRun;
import io.github.libzeal.zeal.report.formatter.text.block.SingleRun.WholeRun;
import io.github.libzeal.zeal.report.formatter.text.theme.Role;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class RunTest {

    // -------------------------------------------------------------------------
    // text
    // -------------------------------------------------------------------------

    @Test
    void givenText_whenText_thenFlowingRunDroppingSpacesCountingCharacters() {
        assertEquals(new FlowingRun("Frodo", false, 5, false, Roles.of()), Run.text("Frodo"));
    }

    @Test
    void givenTextExample_whenRender_thenSpacesDroppedAtBreak() {
        assertEquals(
                Lines.of("Not all those who", "wander are lost"),
                Paragraph.of(Run.text("Not all those who wander are lost")).render(Space.of(20))
        );
    }

    // -------------------------------------------------------------------------
    // exact
    // -------------------------------------------------------------------------

    @Test
    void givenText_whenExact_thenFlowingRunKeepingSpacesCountingCharacters() {
        assertEquals(new FlowingRun("Frodo", true, 5, false, Roles.of()), Run.exact("Frodo"));
    }

    @Test
    void givenExactExample_whenRender_thenSpacesStartNextLine() {
        assertEquals(
                Lines.of("Not all those who", "  wander"),
                Paragraph.of(Run.exact("Not all those who  wander")).render(Space.of(20))
        );
    }

    // -------------------------------------------------------------------------
    // whole
    // -------------------------------------------------------------------------

    @Test
    void givenText_whenWhole_thenWholeRunKeepingSpacesCountingCharacters() {
        assertEquals(new WholeRun("Frodo", true, 5, Roles.of()), Run.whole("Frodo"));
    }

    @Test
    void givenWholeExample_whenRender_thenMovedToNextLineWhole() {
        assertEquals(
                Lines.of("Bilbo met", "Gollum under the"),
                Paragraph.of(Run.text("Bilbo met "), Run.whole("Gollum under the")).render(Space.of(20))
        );
    }

    // -------------------------------------------------------------------------
    // item
    // -------------------------------------------------------------------------

    @Test
    void givenText_whenItem_thenWholeRunDroppingSpacesCountingOne() {
        assertEquals(new WholeRun("Frodo", false, 1, Roles.of()), Run.item("Frodo"));
    }

    @Test
    void givenItemExample_whenRender_thenHiddenItemsCounted() {
        assertEquals(
                Lines.of("[Frodo, ...]", "(+3 more)"),
                Paragraph.builder()
                        .add(Run.opening("["))
                        .addAll(List.of("Frodo", "Sam", "Merry", "Pippin"), Run::item, Run.separator(", "))
                        .closing(Run.closing("]"))
                        .counting("more")
                        .build()
                        .maximumLines(1)
                        .render(Space.of(12))
        );
    }

    // -------------------------------------------------------------------------
    // separator
    // -------------------------------------------------------------------------

    @Test
    void givenText_whenSeparator_thenFlowingRunCountingNothing() {
        assertEquals(new FlowingRun(", ", false, 0, false, Roles.of()), Run.separator(", "));
    }

    @Test
    void givenSeparatorExample_whenRender_thenItemsSeparated() {
        assertEquals(
                Lines.of("Frodo, Sam"),
                Paragraph.of(Run.item("Frodo"), Run.separator(", "), Run.item("Sam")).render(Space.of(20))
        );
    }

    // -------------------------------------------------------------------------
    // opening
    // -------------------------------------------------------------------------

    @Test
    void givenText_whenOpeningOrClosing_thenFixedRunCountingNothing() {
        assertEquals(new FixedRun("{+", 0, false, true, Roles.of()), Run.opening("{+"));
        assertEquals(new FixedRun("+}", 0, false, false, Roles.of()), Run.closing("+}"));
    }

    @Test
    void givenCharacterThatIsEscaped_whenOpeningOrClosing_thenExceptionThrown() {
        assertThrows(IllegalArgumentException.class, () -> Run.opening("a\nb"));
        assertThrows(IllegalArgumentException.class, () -> Run.closing("\u001B[31m"));
        assertThrows(IllegalArgumentException.class, () -> Run.closing("\\"));
    }

    @Test
    void givenEscapeSequence_whenOpeningOrClosing_thenShownAsGiven() {
        assertEquals("\\n", Paragraph.of(Run.closing("\\n")).render(Space.of(10)).toString());
    }

    // -------------------------------------------------------------------------
    // omitted
    // -------------------------------------------------------------------------

    @Test
    void givenCount_whenOmitted_thenEllipsisAlwaysCounted() {
        assertEquals(new FixedRun("...", 240, true, false, Roles.of()), Run.omitted(240));
    }

    @Test
    void givenOmittedExample_whenRender_thenOmittedCounted() {
        assertEquals(
                Lines.of("Not all those who...", "(+240 characters)"),
                Paragraph.of(Run.text("Not all those who"), Run.omitted(240)).render(Space.of(40))
        );
    }

    // -------------------------------------------------------------------------
    // elided
    // -------------------------------------------------------------------------

    @Test
    void givenCount_whenElided_thenEllipsisCountedOnlyIfHidden() {
        assertEquals(new FixedRun("...", 240, false, false, Roles.of()), Run.elided(240));
    }

    @Test
    void givenElidedExample_whenRender_thenElidedNotCounted() {
        assertEquals(
                Lines.of("...the old that is strong"),
                Paragraph.of(Run.elided(240), Run.exact("the old that is strong")).render(Space.of(40))
        );
    }

    // -------------------------------------------------------------------------
    // shortenedTo
    // -------------------------------------------------------------------------

    @Test
    void givenTextThatFits_whenTruncated_thenSameAsText() {
        assertEquals(Run.text("Frodo"), ((FlowingRun) Run.shortened("Frodo")).shortenedTo(5));
        assertEquals(Run.text("a\nb"), ((FlowingRun) Run.shortened("a\nb")).shortenedTo(4));
    }

    @Test
    void givenTextTooWide_whenTruncated_thenCutBeforeEllipsis() {
        assertEquals(Run.text("a".repeat(47) + "..."), ((FlowingRun) Run.shortened("a".repeat(60))).shortenedTo(50));
        assertEquals(Run.text("Samwise..."), ((FlowingRun) Run.shortened("Samwise Gamgee")).shortenedTo(11));
    }

    @Test
    void givenEscapedCharacters_whenTruncated_thenCutByEscapedWidthWithoutEscaping() {
        assertEquals(Run.text("a\n" + "b".repeat(44) + "..."), ((FlowingRun) Run.shortened("a\n" + "b".repeat(60))).shortenedTo(50));
    }

    @Test
    void givenTextCutAfterSpace_whenShortenedTo_thenSpaceRemovedBeforeEllipsis() {
        assertEquals("abc...", shortened("abc def ghi", 7));
    }

    @Test
    void givenEscapedText_whenShortenedTo_thenEscapedWidthUsedButTextNotEscaped() {
        assertEquals("a\nb", shortened("a\nb", 4));
        assertEquals("a\n...", shortened("a\nbcdef", 6));
        assertEquals("a...", shortened("a\nbcdef", 5));
    }

    // -------------------------------------------------------------------------
    // shortened
    // -------------------------------------------------------------------------

    @Test
    void givenTruncatedExample_whenRender_thenOnlyLongNameCut() {
        assertEquals(
                Lines.of("Samwise... and Frodo"),
                Paragraph.of(((FlowingRun) Run.shortened("Samwise Gamgee")).shortenedTo(10), Run.text(" and "), ((FlowingRun) Run.shortened("Frodo")).shortenedTo(10)).render(Space.of(40))
        );
    }

    // -------------------------------------------------------------------------
    // omitted and elided
    // -------------------------------------------------------------------------

    @Test
    void givenNegativeCount_whenCreated_thenExceptionThrown() {
        assertThrows(IllegalArgumentException.class, () -> Run.omitted(-1));
        assertThrows(IllegalArgumentException.class, () -> Run.elided(-1));
    }

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    @Test
    void givenNullText_whenCreated_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> new FlowingRun(null, false, 0, false, Roles.of()));
        assertThrows(NullPointerException.class, () -> new WholeRun(null, false, 0, Roles.of()));
        assertThrows(NullPointerException.class, () -> new FixedRun(null, 0, false, false, Roles.of()));
    }

    // -------------------------------------------------------------------------
    // opening and closing
    // -------------------------------------------------------------------------

    @Test
    void givenDecorationExamples_whenRender_thenShownAsGiven() {
        assertEquals(
                Lines.of("{+Samwise+}"),
                Paragraph.of(Run.opening("{+"), Run.whole("Samwise"), Run.closing("+}")).render(Space.of(20))
        );
    }

    // -------------------------------------------------------------------------
    // caption
    // -------------------------------------------------------------------------

    @Test
    void whenCaption_thenCountInParenthesesWithCaptionRole() {
        assertEquals("(+6)", Run.caption(6).text());
        assertEquals("(+40 more)", Run.caption(40, "more").text());
        assertEquals("(+1 character)", Run.caption(1, "character", "characters").text());
        assertEquals("(+240 characters)", Run.caption(240, "character", "characters").text());
        assertEquals(Set.of(Role.CAPTION), Run.caption(6).roles());
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private static String shortened(final String text, final int width) {
        return ((FlowingRun) Run.shortened(text)).shortenedTo(width).text();
    }
}
