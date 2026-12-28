package io.github.libzeal.zeal.report.text;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Names;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.unary.Conditions;
import io.github.libzeal.zeal.logic.unary.StringEqualityBuilder;
import io.github.libzeal.zeal.report.TextReportConfiguration;
import io.github.libzeal.zeal.report.ReportConfiguration;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.*;
import java.util.function.Supplier;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static io.github.libzeal.zeal.logic.operator.Operators.and;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks that evaluating and formatting failures stays fast and bounded for
 * very large inputs, so that the work done grows with the configured limits
 * rather than with the size of the values. Each check has a generous time
 * limit, which only fails if the work grows out of proportion (such as
 * quadratically with the length of a string), and checks that the output keeps
 * within the configured line width and stays small.
 */
class ScalingTest {

    private static final Duration TIME_LIMIT = Duration.ofSeconds(10);
    private static final int MAXIMUM_OUTPUT_LENGTH = 100_000;
    private static final DetailedTextEvaluationFormatter FORMATTER = new DetailedTextEvaluationFormatter();
    private static final int WIDTH = TextReportConfiguration.defaults().maximumLineWidth();

    private static Expression equal(final String actual, final String expected) {
        return StringEqualityBuilder.equalTo(expected).build().bind(actual);
    }

    private static Expression equal(final int actual, final int expected) {
        return Conditions.<Integer>equalTo(expected).bind(actual);
    }

    private static <T> Expression failing(final Description name, final T subject) {
        return Conditions.<T>of(name, ignored -> false).bind(subject);
    }

    private static String formatted(final Supplier<Evaluation> evaluation) {
        return assertTimeoutPreemptively(TIME_LIMIT, () -> {

            final String text = FORMATTER.format(evaluation.get(), ReportConfiguration.defaults());

            assertBounded(text);

            return text;
        });
    }

    private static void assertBounded(final String text) {

        assertTrue(text.length() <= MAXIMUM_OUTPUT_LENGTH, () -> "Output length: " + text.length());

        for (final String line : text.split("\n", -1)) {
            assertTrue(
                    line.codePointCount(0, line.length()) <= WIDTH,
                    () -> "Line wider than " + WIDTH + ": " + line
            );
        }
    }

    private static String randomLetters(final long seed, final int length) {

        final Random random = new Random(seed);
        final StringBuilder text = new StringBuilder(length);

        for (int i = 0; i < length; i++) {
            text.append((char) ('a' + random.nextInt(26)));
        }

        return text.toString();
    }

    private static String withEdits(final String text, final long seed, final int edits) {

        final Random random = new Random(seed);
        final StringBuilder edited = new StringBuilder(text);

        for (int i = 0; i < edits; i++) {
            edited.setCharAt(random.nextInt(edited.length()), '#');
        }

        return edited.toString();
    }

    // ------------------------------------------------------------------------
    // Strings
    // ------------------------------------------------------------------------

    @Test
    void givenMillionCharacterStringsWithOneChangeInMiddle_whenFormat_thenFastAndBounded() {

        final String expected = randomLetters(1, 1_000_000);
        final String actual = expected.substring(0, 500_000) + "#" + expected.substring(500_001);

        final String text = formatted(() -> equal(actual, expected).evaluate(defaults()));

        assertTrue(text.contains("#"), text);
    }

    @Test
    void givenMillionCharacterStringsWithChangesAtBothEnds_whenFormat_thenFastAndBounded() {

        final String middle = randomLetters(2, 1_000_000);

        formatted(() -> equal("#" + middle + "#", "a" + middle + "a").evaluate(defaults()));
    }

    @Test
    void givenCompletelyDifferentLongStrings_whenFormat_thenFastAndBounded() {
        formatted(() -> equal(randomLetters(3, 200_000), randomLetters(4, 200_000)).evaluate(defaults()));
    }

    @Test
    void givenLongStringsWithManyScatteredChanges_whenFormat_thenFastAndBounded() {

        final String expected = randomLetters(5, 200_000);

        formatted(() -> equal(withEdits(expected, 6, 5_000), expected).evaluate(defaults()));
    }

    @Test
    void givenLongRepetitiveStringsWithShiftedAlignment_whenFormat_thenFastAndBounded() {

        // Repeating text matches at many alignments, which is the worst case
        // for finding the differences
        final String expected = "abc".repeat(100_000);
        final String actual = "x" + expected.substring(0, 150_000) + "y" + expected.substring(150_000);

        formatted(() -> equal(actual, expected).evaluate(defaults()));
    }

    @Test
    void givenMillionCharacterStringsWithoutSpaces_whenFormat_thenFastAndBounded() {

        final String expected = "x".repeat(1_000_000);

        formatted(() -> equal(expected + "y", expected).evaluate(defaults()));
    }

    @Test
    void givenMillionCharacterStringsOfEscapedCharacters_whenFormat_thenFastAndBounded() {

        final String expected = "\n\t\u200B\\".repeat(250_000);

        formatted(() -> equal(expected + "\r", expected).evaluate(defaults()));
    }

    @Test
    void givenMillionCharacterStringsOfJoiningCharacters_whenFormat_thenFastAndBounded() {

        // Accents, flags, emoji joined into families, and lone surrogates,
        // which take the most work to cut without splitting a character
        final String unit = "e\u0301\uD83C\uDDEB\uD83C\uDDF7\uD83D\uDC68\u200D\uD83D\uDC69\u200D\uD83D\uDC67 \uD800";
        final String expected = unit.repeat(1_000_000 / unit.length());
        final String actual = expected.substring(0, 400_000) + "\u0301" + expected.substring(400_000);

        formatted(() -> equal(actual, expected).evaluate(defaults()));
    }

    @Test
    void givenMillionCharacterStringsOfShortLines_whenFormat_thenFastAndBounded() {

        final String expected = "Frodo\n".repeat(200_000);

        formatted(() -> equal(expected + "Sam", expected).evaluate(defaults()));
    }

    @Test
    void givenMillionCharacterExpectedValueInName_whenFormat_thenFastAndBounded() {

        final String prefix = randomLetters(7, 1_000_000);

        formatted(() -> failing(Names.of("startsWith", prefix), "Frodo").evaluate(defaults()));
    }

    // ------------------------------------------------------------------------
    // Collections, maps, and arrays
    // ------------------------------------------------------------------------

    @Test
    void givenCollectionOfMaximumSize_whenFormat_thenOnlyStartOfCollectionReadAndSizeCounted() {

        final HugeCollection collection = new HugeCollection();

        final String text = formatted(() -> failing(Names.of("hasSizeOf", 3), collection).evaluate(defaults()));

        assertTrue(collection.read <= 10_000, () -> "Elements read: " + collection.read);
        assertTrue(text.contains("more"), text);
    }

    @Test
    void givenMapOfMaximumSize_whenFormat_thenOnlyStartOfMapReadAndSizeCounted() {

        final HugeMap map = new HugeMap();

        final String text = formatted(() -> failing(Names.of("hasSizeOf", 3), map).evaluate(defaults()));

        assertTrue(text.contains("more"), text);
        assertTrue(map.read <= 10_000, () -> "Entries read: " + map.read);
    }

    @Test
    void givenListOfMillionLongStrings_whenFormat_thenFastAndBounded() {

        final String element = "x".repeat(1_000);
        final List<String> list = Collections.nCopies(1_000_000, element);

        formatted(() -> failing(Names.of("hasSizeOf", 3), list).evaluate(defaults()));
    }

    @Test
    void givenTenMillionElementArray_whenFormat_thenFastAndBounded() {

        final int[] array = new int[10_000_000];

        Arrays.setAll(array, i -> i);

        formatted(() -> failing(Names.of("isDescending"), array).evaluate(defaults()));
    }

    // ------------------------------------------------------------------------
    // Expressions
    // ------------------------------------------------------------------------

    @Test
    void givenCompoundOfManyFailingChildren_whenFormat_thenFastAndBounded() {

        final List<Expression> children = new ArrayList<>();

        for (int i = 0; i < 50_000; i++) {
            children.add(equal(i, i + 1));
        }

        formatted(() -> and(children).evaluate(defaults()));
    }

    @Test
    void givenCompoundNestedToMaximumDepth_whenFormat_thenFastAndBounded() {

        Expression expression = equal(randomLetters(8, 100_000), randomLetters(9, 100_000));

        for (int depth = 1; depth < Expression.MAXIMUM_DEPTH; depth++) {
            expression = and(equal(depth, depth), expression);
        }

        final Expression deepest = expression;

        formatted(() -> deepest.evaluate(defaults()));
    }

    @Test
    void givenWideCompoundsNestedDeeply_whenFormat_thenFastAndBounded() {

        Expression expression = equal("Frodo", "Sam");

        for (int depth = 1; depth < 20; depth++) {

            final List<Expression> children = new ArrayList<>();

            for (int i = 0; i < 10; i++) {
                children.add(equal(randomLetters(depth * 100L + i, 2_000), randomLetters(i, 2_000)));
            }

            children.add(expression);
            expression = and(children);
        }

        final Expression widest = expression;

        formatted(() -> widest.evaluate(defaults()));
    }

    /**
     * A collection that reports holding as many elements as possible, creating
     * them only as they are read, counting how many are read, and failing if
     * its string representation is used.
     */
    private static final class HugeCollection extends AbstractCollection<Integer> {

        private int read;

        @Override
        public Iterator<Integer> iterator() {
            return new Iterator<>() {

                @Override
                public boolean hasNext() {
                    return true;
                }

                @Override
                public Integer next() {
                    return read++;
                }
            };
        }

        @Override
        public int size() {
            return Integer.MAX_VALUE;
        }

        @Override
        public String toString() {
            throw new AssertionError("The string representation was used");
        }
    }

    /**
     * A map that reports holding as many entries as possible, creating them
     * only as they are read, counting how many are read, and failing if its
     * string representation is used.
     */
    private static final class HugeMap extends AbstractMap<Integer, String> {

        private int read;

        @Override
        public Set<Entry<Integer, String>> entrySet() {
            return new AbstractSet<>() {

                @Override
                public Iterator<Entry<Integer, String>> iterator() {
                    return new Iterator<>() {

                        @Override
                        public boolean hasNext() {
                            return true;
                        }

                        @Override
                        public Entry<Integer, String> next() {
                            final int key = read++;
                            return new SimpleImmutableEntry<>(key, "Frodo " + key);
                        }
                    };
                }

                @Override
                public int size() {
                    return Integer.MAX_VALUE;
                }
            };
        }

        @Override
        public int size() {
            return Integer.MAX_VALUE;
        }

        @Override
        public String toString() {
            throw new AssertionError("The string representation was used");
        }
    }
}
