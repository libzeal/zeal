package io.github.libzeal.zeal.logic.describe;

import io.github.libzeal.zeal.logic.describe.Description.Diff;
import io.github.libzeal.zeal.logic.describe.Description.Diff.Omitted;
import io.github.libzeal.zeal.logic.describe.Description.Diff.Removed;
import io.github.libzeal.zeal.logic.describe.Description.Diff.Same;
import io.github.libzeal.zeal.logic.describe.Description.Diff.Updated;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Locale;
import java.util.OptionalInt;
import java.util.Random;
import java.util.stream.IntStream;

import static io.github.libzeal.zeal.logic.describe.CharacterMatcher.EXACT;
import static io.github.libzeal.zeal.logic.describe.CharacterMatcher.IGNORING_CASE;
import static org.junit.jupiter.api.Assertions.*;

class CharacterMatcherTest {

    // Letters of the Deseret alphabet, which are stored as surrogate pairs
    private static final String CAPITAL_LONG_I = "\uD801\uDC00";
    private static final String SMALL_LONG_I = "\uD801\uDC28";
    private static final String SMALL_LONG_E = "\uD801\uDC29";

    @Test
    void givenNullMatcher_whenBetween_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Diff.between("a", "b", null));
    }

    @Test
    void givenNoMatcher_whenBetween_thenSameAsExact() {
        assertEquals(Diff.between("Hello", "hello").expected(), Diff.between("Hello", "hello", EXACT).expected());
        assertTrue(Diff.between("Hello", "hello", EXACT).expected().hasChanges());
    }

    @Test
    void givenDifferentCase_whenIgnoringCase_thenUnchangedAndEachSideKeepsItsText() {

        final Diff.Pair pair = Diff.between("Hello", "hELLO", IGNORING_CASE);

        assertEquals(List.of(new Same("Hello")), pair.expected().segments());
        assertEquals(List.of(new Same("hELLO")), pair.actual().segments());
        assertEquals(OptionalInt.empty(), pair.expected().firstDiffIndex());
    }

    @Test
    void givenChangeExpandedToWord_whenIgnoringCase_thenActualKeepsItsCase() {

        final Diff.Pair pair = Diff.between("say ABcdef to the world", "say abXXXX to the world", IGNORING_CASE);

        assertEquals(
                List.of(new Same("say "), new Updated("ABcdef"), new Same(" to the world")),
                pair.expected().segments()
        );
        assertEquals(
                List.of(new Same("say "), new Updated("abXXXX"), new Same(" to the world")),
                pair.actual().segments()
        );
        assertEquals(OptionalInt.of(6), pair.actual().firstDiffIndex());
    }

    @Test
    void givenLongStrings_whenIgnoringCase_thenContextOfEachSideKeepsItsText() {

        final String text = "abcdefghij".repeat(10);
        final Diff.Pair pair = Diff.between(
                text + "-" + text,
                text.toUpperCase(Locale.ROOT) + "++" + text,
                IGNORING_CASE
        );

        assertEquals(
                List.of(
                        new Omitted(80),
                        new Same("ABCDEFGHIJABCDEFGHIJ"),
                        new Updated("++"),
                        new Same("abcdefghijabcdefghij"),
                        new Omitted(80)
                ),
                pair.actual().segments()
        );
    }

    @Test
    void givenCustomMatcher_whenBetween_thenMatchedCharactersUnchanged() {

        final CharacterMatcher slashes = (e, a) -> (e == '/' && a == '\\') || (e == '\\' && a == '/');
        final Diff.Pair pair = Diff.between("home/ada/notes.txt", "home\\ada\\notes.tx", slashes);

        assertEquals(List.of(new Same("home/ada/notes.tx"), new Removed("t")), pair.expected().segments());
        assertEquals(List.of(new Same("home\\ada\\notes.tx")), pair.actual().segments());
    }

    @Test
    void givenIdenticalCharacters_whenBetween_thenMatcherNotConsulted() {

        final CharacterMatcher matcher = (e, a) -> {
            throw new AssertionError("Identical characters must not be passed to the matcher");
        };

        assertFalse(Diff.between("a" + SMALL_LONG_I, "a" + SMALL_LONG_I, matcher).expected().hasChanges());
    }

    @Test
    void givenMatchingCharactersEscapedUnevenly_whenBetween_thenGivenTheirOwnSegments() {

        final CharacterMatcher whitespace = (e, a) -> Character.isWhitespace(e) && Character.isWhitespace(a);
        final Diff.Pair pair = Diff.between("one two", "one\ttwo", whitespace);

        assertEquals(List.of(new Same("one"), new Same(" "), new Same("two")), pair.expected().segments());
        assertEquals(List.of(new Same("one"), new Same("\\t"), new Same("two")), pair.actual().segments());
    }

    @Test
    void givenSurrogatePairs_whenBetween_thenComparedAsWholeCharacters() {
        assertFalse(Diff.between(CAPITAL_LONG_I, SMALL_LONG_I, IGNORING_CASE).expected().hasChanges());
        assertTrue(Diff.between(CAPITAL_LONG_I, SMALL_LONG_E, IGNORING_CASE).expected().hasChanges());
        assertTrue(Diff.between(CAPITAL_LONG_I, SMALL_LONG_I).expected().hasChanges());
    }

    @Test
    void givenCasedCharacters_whenIgnoringCase_thenAgreesWithEqualsIgnoreCase() {

        IntStream.rangeClosed(0, Character.MAX_CODE_POINT)
                .filter(c -> Character.toUpperCase(c) != c || Character.toLowerCase(c) != c)
                .forEach(c -> {

                    final String text = Character.toString(c);

                    assertAgrees(text, Character.toString(Character.toUpperCase(c)));
                    assertAgrees(text, Character.toString(Character.toLowerCase(c)));
                    assertAgrees(text, Character.toString(c + 1));
                });

        assertAgrees("\u0130", "i");
        assertAgrees("\u0131", "I");
        assertAgrees("\u00DF", "\u1E9E");
        assertAgrees("\u00DF", "ss");
    }

    @Test
    void givenRandomStrings_whenIgnoringCase_thenAgreesWithEqualsIgnoreCase() {

        // Includes surrogates that may not be part of a pair
        final char[] alphabet = {
                'a', 'A', 'b', 'B', ' ', '\u0130', 'i', '\u00DF', '\u1E9E', '\uD801', '\uD801', '\uDC00', '\uDC28'
        };
        final Random random = new Random(42);

        for (int i = 0; i < 200_000; i++) {

            final String expected = random(random, alphabet);
            final String actual = random.nextBoolean() ? random(random, alphabet) : withCaseChanged(random, expected);

            assertAgrees(expected, actual);
        }
    }

    /**
     * Asserts that a difference is shown only if the strings are not equal
     * ignoring case, and that each side shows its own string.
     */
    private static void assertAgrees(final String expected, final String actual) {

        final Diff.Pair pair = Diff.between(expected, actual, IGNORING_CASE);
        final boolean isDifferent = !expected.equalsIgnoreCase(actual);

        assertEquals(
                isDifferent,
                pair.expected().hasChanges() || pair.actual().hasChanges(),
                () -> hex(expected) + " and " + hex(actual)
        );
        assertEquals(isDifferent, pair.expected().firstDiffIndex().isPresent(), () -> hex(expected) + " and " + hex(actual));
        assertEquals(expected, pair.expected().text());
        assertEquals(actual, pair.actual().text());
    }

    private static String hex(final String text) {
        return text.chars().mapToObj(Integer::toHexString).toList().toString();
    }

    private static String random(final Random random, final char[] alphabet) {

        final StringBuilder text = new StringBuilder();
        final int length = random.nextInt(12);

        for (int i = 0; i < length; i++) {
            text.append(alphabet[random.nextInt(alphabet.length)]);
        }

        return text.toString();
    }

    private static String withCaseChanged(final Random random, final String text) {

        final StringBuilder changed = new StringBuilder();

        text.codePoints().forEach(c -> changed.appendCodePoint(
                random.nextBoolean() ? Character.toUpperCase(c) : Character.toLowerCase(c)
        ));

        return changed.toString();
    }
}
