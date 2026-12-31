package io.github.libzeal.zeal.report.formatter.text.block;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SectionTest {

    private static final Block CONTENT = Line.of("content");

    // -------------------------------------------------------------------------
    // render
    // -------------------------------------------------------------------------

    @Test
    void givenNothingSet_whenRender_thenOnlyContent() {
        assertEquals(Lines.of("content"), Section.of(CONTENT).render(Space.of(20)));
    }

    @Test
    void givenHeadingAndSpace_whenRender_thenAroundContent() {
        assertEquals(
                Lines.of("", "Heading:", "content", "", ""),
                Section.of(CONTENT).heading("Heading:").spaceAbove(1).spaceBelow(2).render(Space.of(20))
        );
    }

    @Test
    void givenHeadingWithRules_whenRender_thenRulesAroundTitle() {
        assertEquals(
                Lines.of("", "==========", "Title", "-----", "content"),
                Section.of(CONTENT)
                        .heading(Heading.of("Title").ruleAbove(Rule.full("=")).ruleBelow(Rule.matching("-")))
                        .spaceAbove(1)
                        .render(Space.of(10))
        );
    }

    @Test
    void givenVeryLargeSpace_whenRender_thenAtMostMaximumBlankLines() {

        final Lines lines = Section.of(Line.of("a"))
                .spaceAbove(Integer.MAX_VALUE)
                .spaceBelow(Integer.MAX_VALUE)
                .render(Space.of(80));

        assertEquals(2 * Lines.MAXIMUM_BLANK_LINES + 1, lines.height());
    }

    // -------------------------------------------------------------------------
    // spaceAbove and spaceBelow
    // -------------------------------------------------------------------------

    @Test
    void givenNegativeSpace_whenSet_thenExceptionThrown() {

        final Section section = Section.of(CONTENT);

        assertThrows(IllegalArgumentException.class, () -> section.spaceAbove(-1));
        assertThrows(IllegalArgumentException.class, () -> section.spaceBelow(-1));
    }
}
