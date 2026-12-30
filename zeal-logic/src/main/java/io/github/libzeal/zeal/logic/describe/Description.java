package io.github.libzeal.zeal.logic.describe;

import io.github.libzeal.zeal.logic.evaluation.Rationale;
import org.jspecify.annotations.Nullable;

import java.lang.reflect.Array;
import java.util.*;
import java.util.function.IntFunction;
import java.util.stream.IntStream;

import static java.util.Objects.requireNonNull;

/**
 * A description of a value in a rationale, such as the expected or actual value
 * of an evaluation. A description records what was captured about the value,
 * independently of how it is formatted, so that each evaluation formatter can
 * decide how much of it to show (and how to show what was left out).
 * <p>
 * Every description has a simple string representation, which is only meant for
 * debugging and for the messages of exceptions. Reports are created from what
 * the description records instead.
 * <p>
 * A description records the type of a value, but never the value itself. This
 * also keeps the class loader of the type in memory for as long as the
 * description is kept. This only matters for applications that are reloaded
 * while running, such as in an application server, which should not keep
 * descriptions after a reload.
 *
 * @author Justin Albano
 */
public sealed interface Description
        permits Description.Null, Description.Secret, Description.Text,
        Description.Sequence, Description.Map, Description.Diff,
        Description.Phrase, Description.ConditionName, Description.Negated {

    /**
     * Creates a copy of this description that hides the values in it, which is
     * used to describe secrets, such as passwords. Every value is replaced with
     * {@link Secret}, however it was described, except for {@code null} (see
     * {@link Null}), since there is no secret to hide with a {@code null}
     * secret.
     * <p>
     * The literal text of a {@link Phrase} is wording, rather than a value, so
     * it is kept, as is the condition of a {@link ConditionName}. For example:
     * <pre>{@code
     * Phrase.of("password is ").value("mellon").masked();
     * }</pre>
     * This creates:
     * <pre>{@code
     * password is (secret)
     * }</pre>
     * A secret that is written into the literal text of a phrase is therefore
     * not hidden. For example, {@code Phrase.of("password is " + password)} is
     * unchanged. Secret information written directly into a literal should be
     * avoided.
     *
     * @return A description without any values.
     */
    default Description masked() {
        return switch (this) {
            case Null ignored -> this;
            case Secret ignored -> this;
            case Phrase phrase -> phrase.withMaskedValues();
            case ConditionName name -> name.withMaskedArguments();
            case Negated(final Description negated) ->
                    new Negated(negated.masked());
            case Text ignored -> new Secret();
            case Sequence ignored -> new Secret();
            case Map ignored -> new Secret();
            case Diff ignored -> new Secret();
        };
    }

    /**
     * Describes a value, such as the expected or actual value of an
     * evaluation:
     * <ul>
     *     <li>{@code null} is described as {@link Null}</li>
     *     <li>Collections and arrays are described element by element, as a
     *     {@link Sequence}</li>
     *     <li>Maps are described entry by entry, as a {@link Map}</li>
     *     <li>Any other value is described using its own string
     *     representation, as a {@link Text} (see {@link Text#of(Object)})</li>
     * </ul>
     * Abnormally large values are cut short (see {@link CaptureLimits}), and
     * the description records how much was left out, which allows formatters
     * to report it.
     * <p>
     * Describing a value never throws an exception. If the value cannot be
     * read, such as when its {@link Object#toString()} or the iterator of a
     * collection throws an exception, the description states what failed
     * instead, such as {@code (toString() failed: IllegalStateException)}.
     *
     * @param value
     *         The value to describe.
     *
     * @return The description of the value.
     */
    static Description of(final @Nullable Object value) {
        return of(value, 0, CaptureLimits.MAX_SEQUENCE_ELEMENTS);
    }

    /**
     * Describes the supplied value (see {@link #of(Object)}), describing only
     * the first few elements of each collection, map, or array and counting the
     * rest. This takes the same small amount of time and memory however many
     * elements there are, which suits values that are described even if a
     * condition passes, such as the values in a name.
     *
     * @param value
     *         The value to describe.
     *
     * @return The summarized description of the value.
     */
    static Description summaryOf(final @Nullable Object value) {
        return of(value, 0, CaptureLimits.MAX_SUMMARY_ELEMENTS);
    }

    /**
     * Describes a value at the supplied depth within a described value (see
     * {@link #of(Object)}). Collections, maps, and arrays nested at or below
     * the maximum depth are described only by their number of elements (see
     * {@link #counted(Object)}), so that deeply nested (or recursive)
     * structures stay bounded. If reading the elements of the value fails, the
     * failure is described instead.
     *
     * @param value
     *         The value to describe.
     * @param depth
     *         The depth of the value within the described value.
     * @param maxElements
     *         The most elements to describe of each collection, map, or array.
     *
     * @return The description of the value.
     */
    private static Description of(
            final @Nullable Object value,
            final int depth,
            final int maxElements
    ) {
        try {
            return read(value, depth, maxElements);
        }
        catch (final RuntimeException | StackOverflowError e) {
            return Text.failed("reading elements", e, requireNonNull(value).getClass());
        }
    }

    private static Description read(
            final @Nullable Object value,
            final int depth,
            final int maxElements
    ) {
        if (depth >= CaptureLimits.MAX_DEPTH) {
            return counted(value);
        }

        return switch (value) {
            case null -> new Null();
            case Collection<?> c ->
                    Sequence.of(c.iterator(), c.size(), c.getClass(), depth, maxElements);
            case java.util.Map<?, ?> m -> Map.of(m, depth, maxElements);
            case Object[] a ->
                    Sequence.of(Arrays.asList(a).iterator(), a.length, a.getClass(), depth, maxElements);
            case int[] a ->
                    array(a.length, i -> a[i], a.getClass(), depth, maxElements);
            case long[] a ->
                    array(a.length, i -> a[i], a.getClass(), depth, maxElements);
            case double[] a ->
                    array(a.length, i -> a[i], a.getClass(), depth, maxElements);
            case float[] a ->
                    array(a.length, i -> a[i], a.getClass(), depth, maxElements);
            case short[] a ->
                    array(a.length, i -> a[i], a.getClass(), depth, maxElements);
            case byte[] a ->
                    array(a.length, i -> a[i], a.getClass(), depth, maxElements);
            case char[] a ->
                    array(a.length, i -> a[i], a.getClass(), depth, maxElements);
            case boolean[] a ->
                    array(a.length, i -> a[i], a.getClass(), depth, maxElements);
            default -> Text.of(value);
        };
    }

    /**
     * Describes a value nested at the maximum depth. A collection, map, or
     * array is described without any of its elements, only counting them, since
     * its string representation may hold every element, however many there are.
     * Any other value is described using its own string representation.
     *
     * @param value
     *         The value to describe.
     *
     * @return The description of the value.
     */
    private static Description counted(final @Nullable Object value) {
        return switch (value) {
            case null -> new Null();
            case Collection<?> c ->
                    new Sequence(List.of(), c.size(), c.getClass());
            case java.util.Map<?, ?> m ->
                    new Map(List.of(), m.size(), m.getClass());
            case Object a when a.getClass().isArray() ->
                    new Sequence(List.of(), Array.getLength(a), a.getClass());
            default -> Text.of(value);
        };
    }

    private static Sequence array(
            final int length,
            final IntFunction<?> elementAt,
            final Class<?> type,
            final int depth,
            final int maxElements
    ) {

        final Iterator<?> elements = IntStream.range(0, length)
                .mapToObj(elementAt)
                .iterator();

        return Sequence.of(elements, length, type, depth, maxElements);
    }

    private static boolean isWithinCaptureLimits(final int count, final int length, final int maxElements) {
        return count < maxElements && length < CaptureLimits.MAX_LENGTH;
    }

    /**
     * Obtains the number of characters that a description recorded, which
     * decides when enough elements of a sequence or map have been described.
     * Anything that a report adds, such as brackets and separators, is not
     * counted.
     *
     * @param description
     *         The description of an element, key, or value.
     *
     * @return The number of recorded characters.
     */
    private static int recordedLength(final Description description) {
        return switch (description) {
            case Text text -> text.captured().length();
            case Sequence sequence -> sequence.elements()
                    .stream()
                    .mapToInt(Description::recordedLength)
                    .sum();
            case Map map -> map.entries()
                    .stream()
                    .mapToInt(entry -> recordedLength(entry.key()) + recordedLength(entry.value()))
                    .sum();
            default -> 0;
        };
    }

    /**
     * Joins the elements of a sequence, or the entries of a map, into the
     * string representation of its description.
     *
     * @param items
     *         The elements or entries.
     * @param open
     *         The opening bracket.
     * @param close
     *         The closing bracket.
     * @param omitted
     *         The number of elements or entries that were left out. If there
     *         are any, the string representation ends with an ellipsis.
     *
     * @return The string representation.
     */
    private static String join(final List<?> items, final String open, final String close, final int omitted) {

        final StringJoiner joiner = new StringJoiner(", ", open, close);

        for (final Object item : items) {
            joiner.add(item.toString());
        }

        if (omitted > 0) {
            joiner.add("...");
        }

        return joiner.toString();
    }

    /**
     * A description of a {@code null} value.
     */
    record Null() implements Description {

        @Override
        public String toString() {
            return "(null)";
        }
    }

    /**
     * A description of a value that must not be shown, such as a password. It
     * holds nothing about the value (including its length) so that formatters
     * cannot reveal it.
     */
    record Secret() implements Description {

        @Override
        public String toString() {
            return "(secret)";
        }
    }

    /**
     * A textual description of a value, such as the string representation of an
     * object. If the value was abnormally large when it was captured, only the
     * start of its text is captured, and the number of characters left out is
     * recorded, so that formatters can report it.
     *
     * @param captured
     *         The captured text, which is the start of the text if characters
     *         were left out.
     * @param omitted
     *         The number of characters left out of the text when it was
     *         captured ({@code 0} if the text is complete).
     * @param type
     *         The type of the value.
     */
    record Text(
            String captured, int omitted, Class<?> type
    ) implements Description {

        /**
         * Creates a textual description.
         *
         * @param captured
         *         The captured text, which is the start of the text if
         *         characters were left out.
         * @param omitted
         *         The number of characters left out of the text when it was
         *         captured ({@code 0} if the text is complete).
         * @param type
         *         The type of the value.
         *
         * @throws NullPointerException
         *         The supplied text or type is {@code null}.
         * @throws IllegalArgumentException
         *         The supplied number of omitted characters is negative.
         */
        public Text {

            requireNonNull(captured);
            requireNonNull(type);

            if (omitted < 0) {
                throw new IllegalArgumentException(
                        "Omitted characters must not be negative. Was: " + omitted);
            }
        }

        /**
         * Creates a textual description of the supplied value, using its own
         * string representation: the elements of an array (including nested
         * arrays), or {@link Object#toString()} for any other value. A
         * {@code null} value is described by {@link Null} instead.
         * {@link Collection}s and {@link Map}s are described using their own
         * string representations, rather than element by element (see
         * {@link of(Object)}).
         * <p>
         * If the string representation is longer than the limits defined in
         * {@link CaptureLimits}, only its start is captured, and the number of
         * characters left out is recorded in {@link Text#omitted()}. If the
         * string representation cannot be obtained, the text states why, such
         * as {@code (toString() failed: IllegalStateException)}.
         *
         * @param value
         *         The value to describe.
         *
         * @return A textual description of the supplied value.
         *
         * @throws NullPointerException
         *         The supplied value is {@code null}.
         */
        public static Text of(final Object value) {

            requireNonNull(value);

            final String text;

            try {
                text = stringOf(value);
            }
            catch (final RuntimeException | StackOverflowError e) {
                return failed("toString()", e, value.getClass());
            }

            if (text == null) {
                return new Text("(toString() returned null)", 0, value.getClass());
            }

            if (text.length() <= CaptureLimits.MAX_LENGTH) {
                return new Text(text, 0, value.getClass());
            }

            final String kept = Cuts.cut(text, CaptureLimits.MAX_LENGTH);

            return new Text(kept, text.length() - kept.length(), value.getClass());
        }

        @Override
        public String toString() {
            return omitted == 0 ? captured : captured + "...";
        }

        private static Text failed(final String action, final Throwable cause, final Class<?> type) {
            return new Text("(" + action + " failed: " + cause.getClass().getSimpleName() + ")", 0, type);
        }

        private static @Nullable String stringOf(final Object value) {
            // A string representation can be null, despite the contract of
            // toString
            return switch (value) {
                case Object[] a -> Arrays.deepToString(a);
                case int[] a -> Arrays.toString(a);
                case long[] a -> Arrays.toString(a);
                case double[] a -> Arrays.toString(a);
                case float[] a -> Arrays.toString(a);
                case short[] a -> Arrays.toString(a);
                case byte[] a -> Arrays.toString(a);
                case char[] a -> Arrays.toString(a);
                case boolean[] a -> Arrays.toString(a);
                default -> value.toString();
            };
        }

        /**
         * Checks if any characters were left out of the text when it was
         * captured.
         *
         * @return True if characters were left out; false otherwise.
         */
        public boolean isTruncated() {
            return omitted > 0;
        }
    }

    /**
     * A description of a sequence of elements, such as a collection or an
     * array, that keeps each element separate, so that formatters can lay out
     * the elements individually (such as wrapping between elements rather than
     * inside them). Each element is described when it is captured, so the
     * description never holds the elements themselves.
     * <p>
     * If the sequence was abnormally large when it was captured, only its first
     * elements are described, and the number of elements left out is recorded,
     * so that formatters can report it.
     *
     * @param elements
     *         The descriptions of the captured elements, in order.
     * @param omitted
     *         The number of elements left out when the sequence was captured
     *         ({@code 0} if every element was captured).
     * @param type
     *         The type of the collection or array.
     */
    record Sequence(
            List<Description> elements, int omitted, Class<?> type
    ) implements Description {

        /**
         * Creates a description of a sequence.
         *
         * @param elements
         *         The descriptions of the captured elements, in order.
         * @param omitted
         *         The number of elements left out when the sequence was
         *         captured ({@code 0} if every element was captured).
         * @param type
         *         The type of the collection or array.
         *
         * @throws NullPointerException
         *         The supplied elements, any of the elements, or the supplied
         *         type is {@code null}.
         * @throws IllegalArgumentException
         *         The supplied number of omitted elements is negative.
         */
        public Sequence {

            elements = List.copyOf(elements);
            requireNonNull(type);

            if (omitted < 0) {
                throw new IllegalArgumentException(
                        "Omitted elements must not be negative. Was: " + omitted);
            }
        }

        /**
         * Creates a description of the supplied collection, describing each of
         * its elements (see {@link Description#of(Object)}). If the collection
         * is abnormally large (see {@link CaptureLimits}), only its first
         * elements are described, and the number of elements left out is
         * recorded in {@link Sequence#omitted()}.
         *
         * @param elements
         *         The collection to describe.
         *
         * @return A description of the supplied collection.
         *
         * @throws NullPointerException
         *         The supplied collection is {@code null}.
         */
        public static Sequence of(final Collection<?> elements) {
            return of(
                    elements.iterator(),
                    elements.size(),
                    elements.getClass(),
                    0,
                    CaptureLimits.MAX_SEQUENCE_ELEMENTS
            );
        }

        /**
         * Creates a description of the supplied elements at the supplied depth
         * within a described value. Elements are described until their text
         * reaches the maximum length (see {@link CaptureLimits}), or the
         * supplied maximum number of elements is reached, and the remaining
         * elements are counted without being iterated. At least one element is
         * always described, if there is one.
         *
         * @param elements
         *         The elements to describe.
         * @param size
         *         The total number of elements.
         * @param type
         *         The type of the collection or array.
         * @param depth
         *         The depth of the sequence within the described value.
         * @param maxElements
         *         The most elements to describe.
         *
         * @return A description of the supplied elements.
         */
        static Sequence of(
                final Iterator<?> elements,
                final int size,
                final Class<?> type,
                final int depth,
                final int maxElements
        ) {

            final List<Description> described = new ArrayList<>();
            int length = 0;

            while (elements.hasNext() && isWithinCaptureLimits(described.size(), length, maxElements)) {

                final Description element = Description.of(elements.next(), depth + 1, maxElements);

                described.add(element);
                length += recordedLength(element);
            }

            return new Sequence(described, Math.max(0, size - described.size()), type);
        }

        @Override
        public String toString() {
            return join(elements, "[", "]", omitted);
        }

        /**
         * Checks if any elements were left out when the sequence was captured.
         *
         * @return True if elements were left out; false otherwise.
         */
        public boolean isTruncated() {
            return omitted > 0;
        }
    }

    /**
     * A description of a map that keeps each entry separate, so that formatters
     * can lay out the entries individually. Each key and value is described
     * when it is captured, so the description never holds the keys or values
     * themselves.
     * <p>
     * If the map was abnormally large when it was captured, only its first
     * entries are described, and the number of entries left out is recorded.
     *
     * @param entries
     *         The descriptions of the captured entries, in iteration order.
     * @param omitted
     *         The number of entries left out when the map was captured
     *         ({@code 0} if every entry was captured).
     * @param type
     *         The type of the map.
     */
    record Map(
            List<Entry> entries, int omitted, Class<?> type
    ) implements Description {

        /**
         * Creates a description of a map.
         *
         * @param entries
         *         The descriptions of the captured entries, in iteration
         *         order.
         * @param omitted
         *         The number of entries left out when the map was captured
         *         ({@code 0} if every entry was captured).
         * @param type
         *         The type of the map.
         *
         * @throws NullPointerException
         *         The supplied entries, any of the entries, or the supplied
         *         type is {@code null}.
         * @throws IllegalArgumentException
         *         The supplied number of omitted entries is negative.
         */
        public Map {

            entries = List.copyOf(entries);
            requireNonNull(type);

            if (omitted < 0) {
                throw new IllegalArgumentException(
                        "Omitted entries must not be negative. Was: " + omitted);
            }
        }

        /**
         * Creates a description of the supplied map, describing each of its
         * keys and values (see {@link Description#of(Object)}). If the map is
         * abnormally large (see {@link CaptureLimits}), only its first entries
         * are described, and the number of entries left out is recorded in
         * {@link Map#omitted()}.
         *
         * @param map
         *         The map to describe.
         *
         * @return A description of the supplied map.
         *
         * @throws NullPointerException
         *         The supplied map is {@code null}.
         */
        public static Map of(final java.util.Map<?, ?> map) {
            return of(map, 0, CaptureLimits.MAX_SEQUENCE_ELEMENTS);
        }

        /**
         * Creates a description of the supplied map at the supplied depth
         * within a described value, following the same limits as
         * {@link Sequence#of(Iterator, int, Class, int, int)}.
         *
         * @param map
         *         The map to describe.
         * @param depth
         *         The depth of the map within the described value.
         * @param maxElements
         *         The most entries to describe.
         *
         * @return A description of the supplied map.
         */
        static Map of(final java.util.Map<?, ?> map, final int depth, final int maxElements) {

            final List<Entry> described = new ArrayList<>();
            final Iterator<? extends java.util.Map.Entry<?, ?>> entries = map.entrySet().iterator();
            int length = 0;

            while (entries.hasNext() && isWithinCaptureLimits(described.size(), length, maxElements)) {

                final java.util.Map.Entry<?, ?> entry = entries.next();
                final Entry element = new Entry(
                        Description.of(entry.getKey(), depth + 1, maxElements),
                        Description.of(entry.getValue(), depth + 1, maxElements)
                );

                described.add(element);
                length += recordedLength(element.key()) + recordedLength(element.value());
            }

            return new Map(described, Math.max(0, map.size() - described.size()), map.getClass());
        }

        @Override
        public String toString() {
            return join(entries, "{", "}", omitted);
        }

        /**
         * Checks if any entries were left out when the map was captured.
         *
         * @return True if entries were left out; false otherwise.
         */
        public boolean isTruncated() {
            return omitted > 0;
        }

        /**
         * A description of a single entry in a map.
         *
         * @param key
         *         The description of the key.
         * @param value
         *         The description of the value.
         */
        public record Entry(Description key, Description value) {

            /**
             * Creates a description of a map entry.
             *
             * @param key
             *         The description of the key.
             * @param value
             *         The description of the value.
             *
             * @throws NullPointerException
             *         The supplied key or value is {@code null}.
             */
            public Entry {
                requireNonNull(key);
                requireNonNull(value);
            }

            @Override
            public String toString() {
                return key + "=" + value;
            }
        }
    }

    /**
     * A description of a string that marks where it differs from another
     * string, which allows formatters to show where an expected and an actual
     * value differ. Descriptions are created in pairs, one for the expected
     * string and one for the actual string, using
     * {@link #between(String, String)}.
     * <p>
     * Each description holds the segments of its own string. Both descriptions
     * of a pair hold the same number of {@link Same} segments, in the same
     * order, so that formatters can align the two strings. The text of
     * corresponding unchanged segments is identical, unless a
     * {@link CharacterMatcher} treats different characters as the same (such as
     * when ignoring case). Between two unchanged segments, each description
     * holds its own segments: {@link Removed} (expected string only),
     * {@link Added} (actual string only), {@link Updated} (both strings), or
     * {@link Omitted}. As a result, one description may hold two adjacent
     * unchanged segments where the other has a change between them.
     * <p>
     * Use {@link #isPair(Diff, Diff)} to check if two descriptions belong to
     * the same pair before aligning them.
     */
    final class Diff implements Description {

        private final List<Segment> segments;
        private final int firstDiffIndex;
        private final Object pairingKey;
        private final boolean isExpected;

        private Diff(
                final List<Segment> segments,
                final int firstDiffIndex,
                final Object pairingKey,
                final boolean isExpected
        ) {
            this.segments = List.copyOf(segments);
            this.firstDiffIndex = firstDiffIndex;
            this.pairingKey = pairingKey;
            this.isExpected = isExpected;
        }

        static Pair pair(final List<Segment> expected, final List<Segment> actual, final int firstDiffIndex) {

            final Object pairing = new Object();

            final Diff e = new Diff(expected, firstDiffIndex, pairing, true);
            final Diff a = new Diff(actual, firstDiffIndex, pairing, false);

            return new Pair(e, a);
        }

        /**
         * Computes the difference between the supplied strings.
         * <p>
         * The text of each segment is the text of the strings as it is, so a
         * newline is a newline; how it is shown is left to the formatter. Only
         * the {@value CaptureLimits#MAX_LENGTH} unchanged characters on each
         * side of a change are kept, and the rest of a longer unchanged stretch
         * is replaced by an {@link Omitted} segment. How much of the unchanged
         * text to show around each change is also left to the formatter.
         *
         * @param expected
         *         The expected string.
         * @param actual
         *         The actual string.
         *
         * @return The descriptions of the expected and actual strings.
         *
         * @throws NullPointerException
         *         Either of the supplied strings is {@code null}.
         */
        public static Pair between(final String expected, final String actual) {
            return between(expected, actual, CharacterMatcher.EXACT);
        }

        /**
         * Computes the difference between the supplied strings, treating the
         * characters accepted by the supplied matcher as unchanged (matching).
         * Each description shows the unchanged text as it appears in its own
         * string.
         * <p>
         * For example, when ignoring case, only the missing {@code d} is marked
         * when comparing {@code Hello World} with {@code hello Worl}:
         * <pre>{@code
         * Diff.between("Hello World", "hello Worl", CharacterMatcher.IGNORING_CASE);
         * }</pre>
         *
         * @param expected
         *         The expected string.
         * @param actual
         *         The actual string.
         * @param matcher
         *         The matcher that decides which characters that are not
         *         identical are treated as the same.
         *
         * @return The descriptions of the expected and actual strings.
         *
         * @throws NullPointerException
         *         Any of the supplied arguments are {@code null}.
         * @see #between(String, String)
         */
        public static Pair between(final String expected, final String actual, final CharacterMatcher matcher) {
            return StringDiffer.diff(requireNonNull(expected), requireNonNull(actual), requireNonNull(matcher));
        }

        /**
         * Checks if the supplied descriptions are the expected and actual
         * descriptions of the same difference, in that order.
         *
         * @param expected
         *         The description of the expected string.
         * @param actual
         *         The description of the actual string.
         *
         * @return True if the supplied descriptions were created together, by
         * the same call to {@code between}; false otherwise.
         *
         * @throws NullPointerException
         *         Either of the supplied descriptions is {@code null}.
         */
        public static boolean isPair(final Diff expected, final Diff actual) {

            requireNonNull(expected);
            requireNonNull(actual);

            return expected.pairingKey == actual.pairingKey
                    && expected.isExpected
                    && !actual.isExpected;
        }

        /**
         * Counts the characters that changed between the strings of the
         * supplied pair. Each change is counted the way an edit distance counts
         * it: as many characters as both strings hold in the change are
         * changed, and the rest of the longer string's characters are added (if
         * the actual string is longer) or removed (if the expected string is
         * longer).
         * <p>
         * For example, {@code door} changed to {@code hills} is 4 changed
         * characters and 1 added character. Characters of a change that were
         * left out when the strings were compared are counted as well.
         *
         * @param expected
         *         The description of the expected string.
         * @param actual
         *         The description of the actual string.
         *
         * @return The counts of the changed characters.
         *
         * @throws NullPointerException
         *         Either of the supplied descriptions is {@code null}.
         * @throws IllegalArgumentException
         *         The supplied descriptions are not a pair (see
         *         {@link #isPair(Diff, Diff)}).
         */
        public static Changes changes(final Diff expected, final Diff actual) {

            if (!isPair(expected, actual)) {
                throw new IllegalArgumentException("The supplied descriptions are not a pair");
            }

            final List<Segment> expectedSegments = expected.segments;
            final List<Segment> actualSegments = actual.segments;
            int added = 0;
            int removed = 0;
            int changed = 0;
            int i = 0;
            int j = 0;

            while (true) {

                final Stretch expectedStretch = Stretch.at(expectedSegments, i);
                final Stretch actualStretch = Stretch.at(actualSegments, j);

                // Text left out between unchanged segments without a change
                // is unchanged text, rather than part of a change
                if (expectedStretch.isChanged() || actualStretch.isChanged()) {

                    final int common = Math.min(expectedStretch.length(), actualStretch.length());

                    changed += common;
                    removed += expectedStretch.length() - common;
                    added += actualStretch.length() - common;
                }

                // Both descriptions of a pair hold the same number of
                // unchanged segments, so both reach their ends together
                if (expectedStretch.end() >= expectedSegments.size()
                        || actualStretch.end() >= actualSegments.size()) {
                    break;
                }

                i = expectedStretch.end() + 1;
                j = actualStretch.end() + 1;
            }

            return new Changes(added, removed, changed);
        }

        /**
         * Obtains the segments of this description.
         *
         * @return The segments of this description, in order.
         */
        public List<Segment> segments() {
            return segments;
        }

        @Override
        public String toString() {

            final StringBuilder text = new StringBuilder();

            for (final Segment segment : segments) {
                switch (segment) {
                    case Captured captured -> text.append(captured.text());
                    case Omitted ignored -> text.append("...");
                }
            }

            return text.toString();
        }

        /**
         * Checks if the diff includes any changes.
         *
         * @return True if this diff holds any removed, added, or updated
         * segments; false otherwise.
         */
        public boolean hasChanges() {
            return segments.stream()
                    .anyMatch(segment -> !(segment instanceof Same || segment instanceof Omitted));
        }

        /**
         * Obtains the index of the first character at which the expected and
         * actual strings differ. The index refers to the strings as they were
         * supplied, and is the same for both descriptions of a pair.
         *
         * @return An {@link OptionalInt} populated with the index of the first
         * difference if the strings differ; an empty {@link OptionalInt}
         * otherwise.
         */
        public OptionalInt firstDiffIndex() {
            return firstDiffIndex < 0 ? OptionalInt.empty() : OptionalInt.of(firstDiffIndex);
        }

        @Override
        public boolean equals(final Object other) {
            return this == other || (other instanceof Diff diff
                    && segments.equals(diff.segments)
                    && firstDiffIndex == diff.firstDiffIndex);
        }

        @Override
        public int hashCode() {
            return Objects.hash(segments, firstDiffIndex);
        }

        private static void requireText(final String text) {

            requireNonNull(text);

            if (text.isEmpty()) {
                throw new IllegalArgumentException("Segment text must not be empty");
            }

        }

        /**
         * The descriptions of an expected and an actual string, as created
         * together by {@code between}.
         *
         * @param expected
         *         The description of the expected string.
         * @param actual
         *         The description of the actual string.
         */
        public record Pair(Diff expected, Diff actual) {

            /**
             * Creates a pair of descriptions.
             *
             * @param expected
             *         The description of the expected string.
             * @param actual
             *         The description of the actual string.
             *
             * @throws NullPointerException
             *         Either of the supplied descriptions is {@code null}.
             */
            public Pair {
                requireNonNull(expected);
                requireNonNull(actual);
            }

            /**
             * Counts the characters that changed between the strings of this
             * pair (see {@link Diff#changes(Diff, Diff)}).
             *
             * @return The counts of the changed characters.
             *
             * @throws IllegalArgumentException
             *         The descriptions of this pair were not created together.
             */
            public Changes changes() {
                return Diff.changes(expected, actual);
            }
        }

        /**
         * The number of characters that changed between the strings of a pair
         * (see {@link #changes(Diff, Diff)}).
         *
         * @param added
         *         The number of characters added to the actual string.
         * @param removed
         *         The number of characters removed from the expected string.
         * @param changed
         *         The number of characters changed from the expected string to
         *         the actual string.
         */
        public record Changes(int added, int removed, int changed) {

            /**
             * Creates the counts of the changed characters.
             *
             * @param added
             *         The number of characters added to the actual string.
             * @param removed
             *         The number of characters removed from the expected
             *         string.
             * @param changed
             *         The number of characters changed from the expected string
             *         to the actual string.
             *
             * @throws IllegalArgumentException
             *         Any of the supplied counts is negative.
             */
            public Changes {
                if (added < 0 || removed < 0 || changed < 0) {
                    throw new IllegalArgumentException(
                            "Counts must not be negative, but were " + added + ", " + removed + ", and " + changed);
                }
            }
        }

        /**
         * The segments of one description between two of its unchanged segments
         * (or before the first or after the last).
         *
         * @param end
         *         The index of the unchanged segment that ends the stretch, or
         *         the number of segments if it ends with the description.
         * @param length
         *         The number of characters in the stretch, including those left
         *         out.
         * @param isChanged
         *         True if the stretch holds a removed, added, or updated
         *         segment; false otherwise.
         */
        private record Stretch(int end, int length, boolean isChanged) {

            private static Stretch at(final List<Segment> segments, final int start) {

                int end = start;
                int length = 0;
                boolean isChanged = false;

                while (end < segments.size() && !(segments.get(end) instanceof Same)) {

                    final Segment segment = segments.get(end);

                    switch (segment) {
                        case Omitted(final int count) -> length += count;
                        case Captured captured -> {
                            length += captured.text().length();
                            isChanged = true;
                        }
                    }

                    end++;
                }

                return new Stretch(end, length, isChanged);
            }
        }

        /**
         * A segment of a difference.
         */
        public sealed interface Segment permits Captured, Omitted {
        }

        /**
         * A segment whose text was captured, which is every segment except
         * those that were left out (see {@link Omitted}).
         */
        public sealed interface Captured extends Segment permits Same, Removed, Added, Updated {

            /**
             * Obtains the text of this segment, as it is in the string.
             *
             * @return The text of this segment.
             */
            String text();
        }

        /**
         * A segment that is unchanged between both strings. The other string
         * may hold matching text that is not identical (such as in a different
         * case), depending on the {@link CharacterMatcher} that was used.
         *
         * @param text
         *         The unchanged text.
         */
        public record Same(String text) implements Captured {

            /**
             * Creates an unchanged segment.
             *
             * @param text
             *         The unchanged text.
             *
             * @throws NullPointerException
             *         The supplied text is {@code null}.
             * @throws IllegalArgumentException
             *         The supplied text is empty.
             */
            public Same {
                requireText(text);
            }
        }

        /**
         * A segment of the expected string that is missing from the actual
         * string.
         *
         * @param text
         *         The missing text.
         */
        public record Removed(String text) implements Captured {

            /**
             * Creates a removed segment.
             *
             * @param text
             *         The missing text.
             *
             * @throws NullPointerException
             *         The supplied text is {@code null}.
             * @throws IllegalArgumentException
             *         The supplied text is empty.
             */
            public Removed {
                requireText(text);
            }
        }

        /**
         * A segment of the actual string that is missing from the expected
         * string.
         *
         * @param text
         *         The extra text.
         */
        public record Added(String text) implements Captured {

            /**
             * Creates an added segment.
             *
             * @param text
             *         The extra text.
             *
             * @throws NullPointerException
             *         The supplied text is {@code null}.
             * @throws IllegalArgumentException
             *         The supplied text is empty.
             */
            public Added {
                requireText(text);
            }
        }

        /**
         * A segment that differs between the strings, holding the text of this
         * description's string. The other description holds an updated segment
         * with the text of the other string in the same place.
         *
         * @param text
         *         The text of this description's string.
         */
        public record Updated(String text) implements Captured {

            /**
             * Creates an updated segment.
             *
             * @param text
             *         The text of this description's string.
             *
             * @throws NullPointerException
             *         The supplied text is {@code null}.
             * @throws IllegalArgumentException
             *         The supplied text is empty.
             */
            public Updated {
                requireText(text);
            }
        }

        /**
         * A stretch of text that was left out, such as a long unchanged stretch
         * far from any change.
         *
         * @param count
         *         The number of characters left out.
         */
        public record Omitted(int count) implements Segment {

            /**
             * Creates a segment that was left out.
             *
             * @param count
             *         The number of characters left out.
             *
             * @throws IllegalArgumentException
             *         The supplied count is not positive.
             */
            public Omitted {
                if (count <= 0) {
                    throw new IllegalArgumentException(
                            "Omitted count must be positive. Was: " + count);
                }
            }
        }
    }

    /**
     * A description made up of literal text and values, such as a hint that
     * names the missing elements of a collection. The values are kept as
     * descriptions, rather than being converted to text, so that formatters can
     * lay out and shorten each value. For example:
     * <pre>{@code
     * Phrase.of("Key '")
     *         .value("Frodo")
     *         .literal("' maps to ")
     *         .value(List.of("Sam", "Merry"));
     * }</pre>
     * The text of this phrase is:
     * <pre>{@code
     * Key 'Frodo' maps to [Sam, Merry]
     * }</pre>
     * A phrase is immutable: each method that adds to a phrase returns a new
     * phrase. Nothing is added between the fragments, so any spaces must be
     * included in the literal text.
     *
     * @param fragments
     *         The fragments of the phrase, in order.
     */
    record Phrase(List<Fragment> fragments) implements Description {

        /**
         * Creates a phrase from the supplied fragments.
         *
         * @param fragments
         *         The fragments of the phrase, in order.
         *
         * @throws NullPointerException
         *         The supplied list, or any fragment in it, is {@code null}.
         */
        public Phrase {
            fragments = List.copyOf(fragments);
        }

        /**
         * Creates a phrase that starts with the supplied literal text.
         *
         * @param literal
         *         The literal text.
         *
         * @return The phrase.
         *
         * @throws NullPointerException
         *         The supplied text is {@code null}.
         */
        public static Phrase of(final String literal) {
            return new Phrase(List.of(new Literal(literal)));
        }

        /**
         * Creates a phrase that starts with the supplied value, which is
         * summarized (see {@link #value(Object)}). For example:
         * <pre>{@code
         * Phrase.ofValue("Gollum")
         *         .literal(" is not one of ")
         *         .value(List.of("Frodo", "Sam"));
         * }</pre>
         * The text of this phrase is:
         * <pre>{@code
         * Gollum is not one of [Frodo, Sam]
         * }</pre>
         *
         * @param value
         *         The value.
         *
         * @return The phrase.
         */
        public static Phrase ofValue(final @Nullable Object value) {
            return new Phrase(List.of(new Value(Description.summaryOf(value))));
        }

        /**
         * Creates a phrase that is a label followed by a value, such as
         * {@code String value: Frodo}. The value is summarized (see
         * {@link #value(Object)}).
         *
         * @param label
         *         The label of the value, which commonly describes its type.
         * @param value
         *         The value.
         *
         * @return The phrase.
         *
         * @throws NullPointerException
         *         The supplied label is {@code null}.
         */
        public static Phrase labeled(final String label, final @Nullable Object value) {

            requireNonNull(label);

            return new Phrase(List.of(new Literal(label + ": "), new Value(Description.summaryOf(value))));
        }

        /**
         * Adds literal text to the end of this phrase.
         *
         * @param text
         *         The literal text.
         *
         * @return A new phrase that ends with the supplied text.
         *
         * @throws NullPointerException
         *         The supplied text is {@code null}.
         */
        public Phrase literal(final String text) {
            return with(List.of(new Literal(text)));
        }

        /**
         * Adds a value to the end of this phrase. Only the first few elements
         * of a collection, map, or array are described (see
         * {@link Description#summaryOf(Object)}), since a phrase is commonly
         * used as a name, which is created even if a condition passes.
         * <p>
         * A value that is already described is added using
         * {@link #append(Description)} instead, which can also be used to
         * describe a value in full:
         * <pre>{@code
         * Phrase.of("Members: ").append(Description.of(fellowship));
         * }</pre>
         *
         * @param value
         *         The value.
         *
         * @return A new phrase that ends with the supplied value.
         */
        public Phrase value(final @Nullable Object value) {
            return with(List.of(new Value(Description.summaryOf(value))));
        }

        /**
         * Adds a description to the end of this phrase. The fragments of
         * another phrase are added individually, as if they had been added to
         * this phrase directly, while any other description is added as a
         * single {@link Value}. For example, both of the following have the
         * same fragments:
         * <pre>{@code
         * Phrase.of("Found ").append(Phrase.ofValue("Frodo").literal(" in the Shire"));
         * Phrase.of("Found ").value("Frodo").literal(" in the Shire");
         * }</pre>
         *
         * @param description
         *         The description.
         *
         * @return A new phrase that ends with the supplied description.
         *
         * @throws NullPointerException
         *         The supplied description is {@code null}.
         */
        public Phrase append(final Description description) {
            return switch (description) {
                case Phrase(final List<Fragment> nested) -> with(nested);
                case final ConditionName name -> with(name.phrase().fragments());
                default -> with(List.of(new Value(description)));
            };
        }

        /**
         * Adds the supplied fragments to the end of this phrase.
         *
         * @param added
         *         The fragments to add.
         *
         * @return A new phrase that ends with the supplied fragments.
         */
        private Phrase with(final List<? extends Fragment> added) {

            final Fragment[] joined = fragments.toArray(new Fragment[fragments.size() + added.size()]);

            for (int i = 0; i < added.size(); i++) {
                joined[fragments.size() + i] = added.get(i);
            }

            return new Phrase(List.of(joined));
        }

        /**
         * Creates a copy of this phrase that keeps its literal text, but masks
         * each of its values (see {@link Description#masked()}).
         *
         * @return The phrase with its values masked.
         */
        private Phrase withMaskedValues() {

            // Secrets next to each other are combined, so that the number of
            // values is not revealed
            final Fragment secret = new Value(new Secret());
            final List<Fragment> masked = new ArrayList<>(fragments.size());

            for (final Fragment fragment : fragments) {

                final Fragment next = switch (fragment) {
                    case Literal literal -> literal;
                    case Value(final Description description) ->
                            new Value(description.masked());
                };

                if (!next.equals(secret) || masked.isEmpty() || !masked.getLast().equals(secret)) {
                    masked.add(next);
                }
            }

            return new Phrase(masked);
        }

        @Override
        public String toString() {

            final StringBuilder text = new StringBuilder();

            for (final Fragment fragment : fragments) {
                switch (fragment) {
                    case Literal(final String literal) -> text.append(literal);
                    case Value(final Description value) -> text.append(value);
                }
            }

            return text.toString();
        }

        /**
         * A fragment of a phrase, which is either literal text or a value.
         */
        public sealed interface Fragment permits Literal, Value {
        }

        /**
         * Text written by the author of a phrase, such as the words between two
         * values.
         *
         * @param text
         *         The text.
         */
        public record Literal(String text) implements Fragment {

            /**
             * Creates a literal fragment.
             *
             * @param text
             *         The text.
             *
             * @throws NullPointerException
             *         The supplied text is {@code null}.
             */
            public Literal {
                requireNonNull(text);
            }
        }

        /**
         * A value within a phrase, which formatters can lay out and shorten
         * separately from the rest of the phrase.
         *
         * @param description
         *         The description of the value.
         */
        public record Value(Description description) implements Fragment {

            /**
             * Creates a value fragment.
             *
             * @param description
             *         The description of the value.
             *
             * @throws NullPointerException
             *         The supplied description is {@code null}.
             */
            public Value {
                requireNonNull(description);
            }
        }
    }

    /**
     * The name of a condition, which mirrors the method that created it: the
     * name of the method, followed by its arguments in brackets. For example:
     * <pre>{@code
     * ConditionName.of("isNotNull");
     * ConditionName.of("isEqualTo", 5);
     * ConditionName.of("hasAtIndex", "Frodo", 2);
     * }</pre>
     * The text of these names is:
     * <pre>{@code
     * isNotNull
     * isEqualTo[5]
     * hasAtIndex[Frodo, 2]
     * }</pre>
     * The condition is kept separately from its arguments, so that a program
     * can group evaluations by condition, whatever they were compared to. A
     * formatter that does not need them separately can use {@link #phrase()}
     * instead.
     * <p>
     * Since a name is created even if the evaluation passes, only the first few
     * elements of each array, collection, and map are described, and the rest
     * are counted, so that the memory and computation needed to create a name
     * are limited, regardless of the size of each argument.
     *
     * @param condition
     *         The name of the condition, without its arguments.
     * @param arguments
     *         The arguments of the condition, in order.
     */
    record ConditionName(
            String condition, List<Description> arguments
    ) implements Description {

        /**
         * Creates the name of a condition from arguments that are already
         * described, such as for a condition with more than two arguments.
         * <p>
         * The number of arguments is still visible if the name is masked (see
         * {@link Description#masked()}). If the number of values varies, supply
         * them as one argument that is a collection, so that a secret does not
         * reveal how many there are.
         *
         * @param condition
         *         The name of the condition, without its arguments.
         * @param arguments
         *         The arguments of the condition, in order.
         *
         * @throws NullPointerException
         *         The supplied condition, list, or any argument in the list is
         *         {@code null}.
         */
        public ConditionName {
            requireNonNull(condition);
            arguments = List.copyOf(arguments);
        }

        /**
         * Creates the name of a condition without arguments.
         *
         * @param condition
         *         The name of the condition.
         *
         * @return The name.
         *
         * @throws NullPointerException
         *         The supplied condition is {@code null}.
         */
        public static ConditionName of(final String condition) {
            return new ConditionName(condition, List.of());
        }

        /**
         * Creates the name of a condition with one argument, such as
         * {@code isEqualTo[5]}.
         *
         * @param condition
         *         The name of the condition, without its argument.
         * @param argument
         *         The argument, which can be {@code null}.
         *
         * @return The name.
         *
         * @throws NullPointerException
         *         The supplied condition is {@code null}.
         */
        public static ConditionName of(final String condition, final @Nullable Object argument) {
            return new ConditionName(condition, List.of(Description.summaryOf(argument)));
        }

        /**
         * Creates the name of a condition with two arguments, such as
         * {@code hasAtIndex[Frodo, 2]}.
         *
         * @param condition
         *         The name of the condition, without its arguments.
         * @param first
         *         The first argument, which can be {@code null}.
         * @param second
         *         The second argument, which can be {@code null}.
         *
         * @return The name.
         *
         * @throws NullPointerException
         *         The supplied condition is {@code null}.
         */
        public static ConditionName of(
                final String condition,
                final @Nullable Object first,
                final @Nullable Object second
        ) {
            return new ConditionName(
                    condition,
                    List.of(Description.summaryOf(first), Description.summaryOf(second))
            );
        }

        /**
         * Creates a phrase that shows this name as text, such as
         * {@code isEqualTo[5]}. The arguments are kept as values, so that
         * formatters can lay out and shorten each one.
         *
         * @return The phrase.
         */
        public Phrase phrase() {

            if (arguments.isEmpty()) {
                return Phrase.of(condition);
            }

            final List<Phrase.Fragment> fragments = new ArrayList<>(1 + 2 * arguments.size());
            String separator = condition + "[";

            for (final Description argument : arguments) {
                fragments.add(new Phrase.Literal(separator));
                fragments.add(new Phrase.Value(argument));
                separator = ", ";
            }

            fragments.add(new Phrase.Literal("]"));

            return new Phrase(fragments);
        }

        /**
         * Creates a copy of this name that keeps the condition, but masks each
         * of its arguments (see {@link Description#masked()}).
         *
         * @return The name with its arguments masked.
         */
        private ConditionName withMaskedArguments() {
            return new ConditionName(
                    condition,
                    arguments.stream()
                            .map(Description::masked)
                            .toList()
            );
        }

        @Override
        public String toString() {
            return phrase().toString();
        }
    }

    /**
     * A description of the opposite of a value, such as the expected value of
     * an evaluation that is negated (see {@link Rationale#negatedExpected()}).
     * The negated description is kept as it is, so that formatters can lay it
     * out like any other description and mark it as negated.
     *
     * @param negated
     *         The description of the value that is negated.
     */
    record Negated(Description negated) implements Description {

        /**
         * Creates a description of the opposite of a value.
         *
         * @param negated
         *         The description of the value that is negated.
         *
         * @throws NullPointerException
         *         The supplied description is {@code null}.
         */
        public Negated {
            requireNonNull(negated);
        }

        @Override
        public String toString() {
            return "not[" + negated + "]";
        }
    }
}
