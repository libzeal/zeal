package io.github.libzeal.zeal.report.formatter.text.layout;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.report.formatter.text.block.Lines;
import io.github.libzeal.zeal.report.formatter.text.block.Space;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DescribedValueTest {

    private static final Description HOBBITS = Description.of(List.of("Frodo", "Sam", "Merry", "Pippin"));

    // -------------------------------------------------------------------------
    // render
    // -------------------------------------------------------------------------

    @Test
    void givenText_whenRender_thenWrappedBetweenWords() {
        assertEquals(
                Lines.of("Not all those", "who wander"),
                DescribedValue.of(Description.Text.of("Not all those who wander")).render(Space.of(14))
        );
    }

    @Test
    void givenTextWithOmittedCharacters_whenRender_thenOmittedCharactersCounted() {
        assertEquals(
                Lines.of("Not all...", "(+7 characters)"),
                DescribedValue.of(new Description.Text("Not all", 7, String.class)).render(Space.of(20))
        );
    }

    @Test
    void givenSequence_whenRender_thenWrappedBetweenElements() {
        assertEquals(Lines.of("[Frodo, Sam,", "Merry, Pippin]"), DescribedValue.of(HOBBITS).render(Space.of(15)));
    }

    @Test
    void givenMaximumLines_whenRender_thenRestCounted() {
        assertEquals(
                Lines.of("[Frodo, Sam, ...]", "(+2 more)"),
                DescribedValue.of(HOBBITS).maximumLines(1).render(Space.of(20))
        );
    }

    @Test
    void givenMap_whenRender_thenShownInBraces() {
        assertEquals(Lines.of("{Frodo=1}"), DescribedValue.of(Description.of(Map.of("Frodo", 1))).render(Space.of(20)));
    }

    @Test
    void givenDiff_whenRender_thenShownAsText() {
        assertEquals(
                Lines.of("wander"),
                DescribedValue.of(Description.Diff.between("wander", "wonder").expected()).render(Space.of(20))
        );
    }

    @Test
    void givenSecret_whenRender_thenSecretPlaceholderShown() {
        assertEquals(Lines.of("(secret)"), DescribedValue.of(new Description.Secret()).render(Space.of(20)));
    }

    @Test
    void givenNull_whenRender_thenNullPlaceholderShown() {
        assertEquals(Lines.of("(null)"), DescribedValue.of(new Description.Null()).render(Space.of(20)));
    }

    @Test
    void givenNegatedText_whenRender_thenWrappedInNot() {
        assertEquals(
                Lines.of("not[Mordor]"),
                DescribedValue.of(new Description.Negated(Description.Text.of("Mordor"))).render(Space.of(20))
        );
    }

    @Test
    void givenNegatedSequence_whenRender_thenWrappedBetweenElementsInNot() {
        assertEquals(
                Lines.of("not[[Frodo, Sam,", "Merry, Pippin]]"),
                DescribedValue.of(new Description.Negated(HOBBITS)).render(Space.of(17))
        );
    }

    @Test
    void givenNegatedSequenceWithMaximumLines_whenRender_thenRestCounted() {
        assertEquals(
                Lines.of("not[[Frodo, Sam, ...]]", "(+2 more)"),
                DescribedValue.of(new Description.Negated(HOBBITS)).maximumLines(1).render(Space.of(25))
        );
    }

    @Test
    void givenNegatedMap_whenRender_thenShownInBracesInNot() {
        assertEquals(
                Lines.of("not[{Frodo=1}]"),
                DescribedValue.of(new Description.Negated(Description.of(Map.of("Frodo", 1)))).render(Space.of(20))
        );
    }

    @Test
    void givenNegatedTextWithOmittedCharacters_whenRender_thenEllipsisInsideNot() {
        assertEquals(
                Lines.of("not[Not all...]", "(+7 characters)"),
                DescribedValue.of(new Description.Negated(new Description.Text("Not all", 7, String.class))).render(Space.of(20))
        );
    }

    @Test
    void givenNegatedTextTooLong_whenRender_thenOnlyHiddenTextCounted() {

        // "Not all" is shown, so " those who wander" (17 characters) is
        // counted as hidden, but the closing bracket is shown
        assertEquals(
                Lines.of("not[Not all...]", "(+17 characters)"),
                DescribedValue.of(new Description.Negated(Description.Text.of("Not all those who wander")))
                        .maximumLines(1)
                        .render(Space.of(15))
        );
    }

    @Test
    void givenDoublyNegatedText_whenRender_thenWrappedInNotTwice() {
        assertEquals(
                Lines.of("not[not[Mordor]]"),
                DescribedValue.of(new Description.Negated(new Description.Negated(Description.Text.of("Mordor"))))
                        .render(Space.of(20))
        );
    }

    @Test
    void givenAnyWidth_whenRender_thenNeverFails() {
        for (int width = -5; width < 5; width++) {

            final int narrow = width;

            assertDoesNotThrow(() -> DescribedValue.of(HOBBITS).render(Space.of(narrow)));
            assertDoesNotThrow(() -> DescribedValue.of(HOBBITS).maximumLines(1).render(Space.of(narrow)));
        }
    }

    @Test
    void givenLongCapturedText_whenRender_thenOnlyCharactersOfValueCountedAsHidden() {

        final Lines lines = DescribedValue.of(Description.of("a".repeat(20_000))).maximumLines(1).render(Space.of(20));

        assertEquals(Lines.of("a".repeat(17) + "...", "(+19983 characters)"), lines);
    }

    @Test
    void givenLongCapturedTextShownWhole_whenRender_thenEllipsisKeptWithText() {

        final Lines lines = DescribedValue.of(Description.of("a".repeat(20_000))).render(Space.of(Integer.MAX_VALUE));

        assertEquals(Lines.of("a".repeat(9_997), "aaa...", "(+10000 characters)"), lines);
    }

    @Test
    void givenMaximumOmittedCharacters_whenRender_thenHiddenCharactersAdded() {

        final Lines lines = DescribedValue.of(new Description.Text("Frodo Baggins", Integer.MAX_VALUE, String.class))
                .maximumLines(1)
                .render(Space.of(8));

        assertEquals(Lines.of("Frodo...", "(+" + (Integer.MAX_VALUE + 8L) + " characters)"), lines);
    }

    @Test
    void givenMaximumOmittedElements_whenRender_thenHiddenElementsAdded() {

        final Lines lines = DescribedValue.of(new Description.Sequence(List.of(Description.of("Frodo"), Description.of("Sam")), Integer.MAX_VALUE, List.class))
                .maximumLines(1)
                .render(Space.of(12));

        assertEquals(Lines.of("[Frodo, ...]", "(+" + (Integer.MAX_VALUE + 1L) + " more)"), lines);
    }

    @Test
    void givenOnlyOmittedElements_whenRender_thenEllipsisInBrackets() {
        assertEquals(Lines.of("[...]", "(+5 more)"), DescribedValue.of(new Description.Sequence(List.of(), 5, List.class)).render(Space.of(20)));
    }

    // -------------------------------------------------------------------------
    // maximumLines
    // -------------------------------------------------------------------------

    @Test
    void givenNoLines_whenMaximumLines_thenExceptionThrown() {

        final DescribedValue value = DescribedValue.of(HOBBITS);

        assertThrows(IllegalArgumentException.class, () -> value.maximumLines(0));
    }
}
