package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.describe.Description;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DescribedValueTest {

    private static final Description HOBBITS = Description.of(List.of("Frodo", "Sam", "Merry", "Pippin"));

    @Test
    void givenText_whenRender_thenWrappedBetweenWords() {
        assertEquals(
                Lines.of("Not all those", "who wander"),
                DescribedValue.of(Description.Text.of("Not all those who wander")).render(14)
        );
    }

    @Test
    void givenTextWithOmittedCharacters_whenRender_thenOmittedCharactersCounted() {
        assertEquals(
                Lines.of("Not all...", "(+7 characters)"),
                DescribedValue.of(new Description.Text("Not all", 7)).render(20)
        );
    }

    @Test
    void givenSequence_whenRender_thenWrappedBetweenElements() {
        assertEquals(Lines.of("[Frodo, Sam,", "Merry, Pippin]"), DescribedValue.of(HOBBITS).render(15));
    }

    @Test
    void givenMaximumLines_whenRender_thenRestCounted() {
        assertEquals(
                Lines.of("[Frodo, Sam, ...]", "(+2 more)"),
                DescribedValue.of(HOBBITS).maximumLines(1).render(20)
        );
    }

    @Test
    void givenMap_whenRender_thenShownInBraces() {
        assertEquals(Lines.of("{Frodo=1}"), DescribedValue.of(Description.of(Map.of("Frodo", 1))).render(20));
    }

    @Test
    void givenDiff_whenRender_thenShownAsText() {
        assertEquals(
                Lines.of("wander"),
                DescribedValue.of(Description.Diff.between("wander", "wonder").expected()).render(20)
        );
    }

    @Test
    void givenAnyWidth_whenRender_thenNeverFails() {
        for (int width = -5; width < 5; width++) {

            final int narrow = width;

            assertDoesNotThrow(() -> DescribedValue.of(HOBBITS).render(narrow));
            assertDoesNotThrow(() -> DescribedValue.of(HOBBITS).maximumLines(1).render(narrow));
        }
    }

    @Test
    void givenNoLines_whenMaximumLines_thenExceptionThrown() {

        final DescribedValue value = DescribedValue.of(HOBBITS);

        assertThrows(IllegalArgumentException.class, () -> value.maximumLines(0));
    }

    @Test
    void givenLongCapturedText_whenRender_thenOnlyCharactersOfValueCountedAsHidden() {

        final Lines lines = DescribedValue.of(Description.of("a".repeat(20_000))).maximumLines(1).render(20);

        assertEquals(Lines.of("a".repeat(17) + "...", "(+19983 characters)"), lines);
    }

    @Test
    void givenLongCapturedTextShownWhole_whenRender_thenEndsWithEllipsis() {

        final Lines lines = DescribedValue.of(Description.of("a".repeat(20_000))).render(Integer.MAX_VALUE);

        assertEquals(Lines.of("a".repeat(9_997) + "...", "(+10003 characters)"), lines);
    }

    @Test
    void givenMaximumOmittedCharacters_whenRender_thenCountNeverNegative() {

        final Lines lines = DescribedValue.of(new Description.Text("Frodo Baggins", Integer.MAX_VALUE))
                .maximumLines(1)
                .render(8);

        assertEquals(Lines.of("Frodo...", "(+" + Integer.MAX_VALUE + " characters)"), lines);
    }

    @Test
    void givenMaximumOmittedElements_whenRender_thenCountNeverNegative() {

        final Lines lines = DescribedValue.of(new Description.Sequence(List.of(Description.of("Frodo"), Description.of("Sam")), Integer.MAX_VALUE))
                .maximumLines(1)
                .render(12);

        assertEquals(Lines.of("[Frodo, ...]", "(+" + Integer.MAX_VALUE + " more)"), lines);
    }
}
