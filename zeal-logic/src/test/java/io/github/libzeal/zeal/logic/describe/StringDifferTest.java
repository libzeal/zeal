package io.github.libzeal.zeal.logic.describe;

import io.github.libzeal.zeal.logic.describe.Description.Diff;
import io.github.libzeal.zeal.logic.describe.Description.Diff.Added;
import io.github.libzeal.zeal.logic.describe.Description.Diff.Omitted;
import io.github.libzeal.zeal.logic.describe.Description.Diff.Removed;
import io.github.libzeal.zeal.logic.describe.Description.Diff.Same;
import io.github.libzeal.zeal.logic.describe.Description.Diff.Segment;
import io.github.libzeal.zeal.logic.describe.Description.Diff.Updated;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StringDifferTest {

    private static final CharacterMatcher EXACT = (expected, actual) -> false;
    private static final CharacterMatcher IGNORING_CASE =
            (expected, actual) -> Character.toLowerCase(expected) == Character.toLowerCase(actual);

    private record Case(String expected, String actual, List<Segment> expectedSegments, List<Segment> actualSegments) {
    }

    private static Stream<Case> differences() {
        return Stream.of(
                new Case("", "", List.of(), List.of()),
                new Case("Frodo", "Frodo", List.of(new Same("Frodo")), List.of(new Same("Frodo"))),
                new Case("Frodo", "", List.of(new Removed("Frodo")), List.of()),
                new Case("", "Frodo", List.of(), List.of(new Added("Frodo"))),
                // Most of the text changed, so all of it is marked
                new Case("Frodo", "Bilbo", List.of(new Updated("Frodo")), List.of(new Updated("Bilbo"))),
                new Case(
                        "the cat sat on the mat",
                        "the cat sat on the hat",
                        List.of(new Same("the cat sat on the "), new Updated("m"), new Same("at")),
                        List.of(new Same("the cat sat on the "), new Updated("h"), new Same("at"))
                ),
                // Most of a word changed, so the whole word is marked
                new Case(
                        "the quick editor was here today",
                        "the quick viewer was here today",
                        List.of(new Same("the quick "), new Updated("editor"), new Same(" was here today")),
                        List.of(new Same("the quick "), new Updated("viewer"), new Same(" was here today"))
                ),
                // Fewer than 4 unchanged characters between two changes are marked as well
                new Case(
                        "---------- a.b ----------",
                        "---------- c.d ----------",
                        List.of(new Same("---------- "), new Updated("a.b"), new Same(" ----------")),
                        List.of(new Same("---------- "), new Updated("c.d"), new Same(" ----------"))
                ),
                // A letter and its accent are never split
                new Case(
                        "go cafe now",
                        "go cafe\u0301 now",
                        List.of(new Same("go caf"), new Updated("e"), new Same(" now")),
                        List.of(new Same("go caf"), new Updated("e\u0301"), new Same(" now"))
                )
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("differences")
    void givenStrings_whenDiff_thenDifferencesMarked(final Case testCase) {

        final Diff.Pair pair = StringDiffer.diff(testCase.expected(), testCase.actual(), EXACT);

        assertEquals(testCase.expectedSegments(), pair.expected().segments());
        assertEquals(testCase.actualSegments(), pair.actual().segments());
    }

    @Test
    void givenMatchingCharacters_whenDiff_thenEachSideKeepsItsText() {

        final Diff.Pair pair = StringDiffer.diff("Frodo", "FRODO", IGNORING_CASE);

        assertEquals(List.of(new Same("Frodo")), pair.expected().segments());
        assertEquals(List.of(new Same("FRODO")), pair.actual().segments());
    }

    @Test
    void givenLongUnchangedStart_whenDiff_thenOnlyMaximumLengthKept() {

        final String kept = "-".repeat(CaptureLimits.MAX_LENGTH);
        final Diff.Pair pair = StringDiffer.diff("a".repeat(100) + kept + "X", "a".repeat(100) + kept + "Y", EXACT);

        assertEquals(List.of(new Omitted(100), new Same(kept), new Updated("X")), pair.expected().segments());
    }

    @Test
    void givenLongChange_whenDiff_thenOnlyMaximumLengthKept() {

        final String text = "a".repeat(CaptureLimits.MAX_LENGTH + 100);
        final Diff.Pair pair = StringDiffer.diff(text, "", EXACT);

        assertEquals(
                List.of(new Removed("a".repeat(CaptureLimits.MAX_LENGTH)), new Omitted(100)),
                pair.expected().segments()
        );
    }
}
