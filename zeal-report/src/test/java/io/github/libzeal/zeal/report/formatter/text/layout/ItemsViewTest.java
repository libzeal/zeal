package io.github.libzeal.zeal.report.formatter.text.layout;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.Sequence;
import io.github.libzeal.zeal.report.formatter.text.block.Paragraph;
import io.github.libzeal.zeal.report.formatter.text.block.Space;
import io.github.libzeal.zeal.report.notation.Notation.Enclosure;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class ItemsViewTest {

    private static final Sequence HOBBITS = (Sequence) Description.of(List.of("Frodo", "Sam", "Merry"));

    private static String shortened(final ItemsView<?> view, final int length) {

        final Paragraph.Builder paragraph = Paragraph.builder();

        view.addTo(paragraph, length);

        return paragraph.build().render(Space.of(200)).toString();
    }

    private static Stream<Arguments> sequences() {
        return Stream.of(
                arguments(Integer.MAX_VALUE, "[Frodo, Sam, Merry]"),
                arguments(10, "[Frodo, Sam, ...] (+1 more)"),
                arguments(5, "[Frodo, ...] (+2 more)"),
                // The first element is cut if not even that fits
                arguments(3, "[Fro..., ...] (+2 more)"),
                arguments(0, "[...] (+3 more)")
        );
    }

    @ParameterizedTest(name = "{0}: {1}")
    @MethodSource("sequences")
    void givenSequenceAndLength_whenOf_thenElementsThatFitShown(final int length, final String expected) {
        assertEquals(expected, shortened(ItemsView.of(HOBBITS, Enclosure.none()), length));
    }

    @Test
    void givenOmittedElements_whenOf_thenAddedToCount() {

        final Sequence sequence = new Sequence(List.of(Description.of("Frodo")), 8, List.class);

        assertEquals("[Frodo, ...] (+8 more)", shortened(ItemsView.of(sequence, Enclosure.none()), 100));
    }

    private static Stream<Arguments> maps() {
        return Stream.of(
                arguments(Integer.MAX_VALUE, "{ring=Frodo}"),
                arguments(6, "{ring=Fr...}"),
                arguments(4, "{ring=...}"),
                arguments(2, "{ri...=...}")
        );
    }

    @ParameterizedTest(name = "{0}: {1}")
    @MethodSource("maps")
    void givenMapAndLength_whenOf_thenKeyKeptBeforeValue(final int length, final String expected) {

        final Description.Map map = (Description.Map) Description.of(Map.of("ring", "Frodo"));

        assertEquals(expected, shortened(ItemsView.of(map, Enclosure.none()), length));
    }

    @Test
    void givenEnclosure_whenOf_thenAroundBrackets() {
        assertEquals("not[[Frodo, Sam, Merry]]", shortened(ItemsView.of(HOBBITS, Enclosure.negated()), 100));
    }
}
