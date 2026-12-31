package io.github.libzeal.zeal.report.formatter.text.block;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HeadingTest {

    private static final String TITLE = "The Red Book of Westmarch";

    // -------------------------------------------------------------------------
    // Rule
    // -------------------------------------------------------------------------

    @Test
    void givenNoRules_whenRender_thenOnlyTitle() {
        assertEquals(Lines.of(TITLE), Heading.of(TITLE).render(Space.of(30)));
    }

    @Test
    void givenRules_whenRender_thenAboveAndBelowTitle() {
        assertEquals(
                Lines.of("=".repeat(30), TITLE, "-".repeat(25)),
                Heading.of(TITLE).ruleAbove(Rule.full("=")).ruleBelow(Rule.matching("-")).render(Space.of(30))
        );
    }

    @Test
    void givenExactRule_whenRender_thenShownAsIs() {
        assertEquals(Lines.of(TITLE, "~~*~~"), Heading.of(TITLE).ruleBelow(Rule.of("~~*~~")).render(Space.of(30)));
    }

    @Test
    void givenRepeatedRule_whenRender_thenPatternRepeatedExactly() {
        assertEquals(Lines.of(TITLE, "=-=-=-"), Heading.of(TITLE).ruleBelow(Rule.repeat("=-", 3)).render(Space.of(30)));
    }

    @Test
    void givenInvalidRepeat_whenCreateRule_thenExceptionThrown() {
        assertThrows(IllegalArgumentException.class, () -> Rule.repeat("-", 0));
        assertThrows(IllegalArgumentException.class, () -> Rule.repeat("-", -1));
        assertThrows(IllegalArgumentException.class, () -> Rule.repeat("", 3));
    }

    @Test
    void givenExactRuleTooWide_whenRender_thenCut() {
        assertEquals(Lines.of("Title", "------"), Heading.of("Title").ruleBelow(Rule.of("-".repeat(9))).render(Space.of(6)));
    }

    @Test
    void givenCustomRule_whenRender_thenUsesTitleWidthAndIsCutIfTooWide() {

        final Rule half = (titleWidth, width) -> "-".repeat(titleWidth / 2);
        final Rule tooWide = (titleWidth, width) -> "=".repeat(width + 5);

        assertEquals(
                Lines.of("----", "Westmarch", "=".repeat(12)),
                Heading.of("Westmarch").ruleAbove(half).ruleBelow(tooWide).render(Space.of(12))
        );
    }

    @Test
    void givenTitleShortened_whenRender_thenMatchingRuleShortened() {
        assertEquals(Lines.of("The Red...", "----------"), Heading.of(TITLE).ruleBelow(Rule.matching("-")).render(Space.of(11)));
    }

    @Test
    void givenNoText_whenCreateRule_thenExceptionThrown() {
        assertThrows(IllegalArgumentException.class, () -> Rule.of(""));
        assertThrows(IllegalArgumentException.class, () -> Rule.matching(""));
        assertThrows(IllegalArgumentException.class, () -> Rule.full(""));
    }

    @Test
    void givenVeryLargeWidth_whenRenderFullRule_thenRuleAtMostMaximumWidth() {

        final Lines lines = Heading.of("Title").ruleBelow(Rule.full("=-")).render(Space.of(Integer.MAX_VALUE));

        assertEquals(Block.MAXIMUM_WIDTH, lines.width());
    }

    @Test
    void givenVeryLargeWidth_whenFullRuleRendered_thenAtMostMaximumWidth() {
        assertEquals(Block.MAXIMUM_WIDTH, Rule.full("=").render(5, Integer.MAX_VALUE).length());
        assertEquals("", Rule.full("=").render(5, -1));
    }

    // -------------------------------------------------------------------------
    // render
    // -------------------------------------------------------------------------

    @Test
    void givenPattern_whenRender_thenRepeatedAndCutToWidth() {
        assertEquals(
                Lines.of("=-=-=-=", "Title", "=-=-="),
                Heading.of("Title").ruleAbove(Rule.full("=-")).ruleBelow(Rule.matching("=-")).render(Space.of(7))
        );
    }

    @Test
    void givenAnyWidth_whenRender_thenNeverFails() {

        final Heading heading = Heading.of("").ruleAbove(Rule.full("=-")).ruleBelow(Rule.matching("-"));

        for (int width = -5; width < 2; width++) {
            assertEquals(Lines.of("=-=-", "", ""), heading.render(Space.of(width)));
        }
    }

    // -------------------------------------------------------------------------
    // ruleBelow
    // -------------------------------------------------------------------------

    @Test
    void givenVeryLargeCount_whenRepeatRule_thenNoWiderThanMaximumWidthAfterCut() {

        final Lines lines = Heading.of("Title").ruleBelow(Rule.repeat("=-", Integer.MAX_VALUE)).render(Space.of(Integer.MAX_VALUE));

        assertEquals(Block.MAXIMUM_WIDTH, lines.width());
    }
}
