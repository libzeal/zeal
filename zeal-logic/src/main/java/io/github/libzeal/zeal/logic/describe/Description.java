package io.github.libzeal.zeal.logic.describe;

import io.github.libzeal.zeal.logic.util.Truncation;
import org.jspecify.annotations.Nullable;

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
 * Every description has a plain-text form, which formatters can use when they
 * do not handle a specific kind of description.
 *
 * @author Justin Albano
 */
public sealed interface Description
        permits Description.Text, Description.Sequence, Description.Map {

    /**
     * Obtains the plain-text form of the description.
     *
     * @return The plain-text form of the description.
     */
    String text();

    /**
     * Describes a value, such as the expected or actual value of an
     * evaluation:
     * <ul>
     *     <li>Collections and arrays are described element by element, as a
     *     {@link Sequence}</li>
     *     <li>Maps are described entry by entry, as a {@link Map}</li>
     *     <li>Any other value is described using its own string
     *     representation, as a {@link Text} (see {@link Text#of(Object)})</li>
     * </ul>
     * Abnormally large values are cut short (see {@link CaptureLimits}), and
     * the description records how much was left out, which allows formatters
     * to report it.
     *
     * @param value
     *         The value to describe.
     *
     * @return The description of the value.
     */
    static Description of(final @Nullable Object value) {
        return of(value, 0);
    }

    /**
     * Describes a value at the supplied depth within a described value (see
     * {@link #of(Object)}). Values nested at or below the maximum depth are
     * described using their own string representations, so that deeply nested
     * (or recursive) structures stay bounded.
     *
     * @param value
     *         The value to describe.
     * @param depth
     *         The depth of the value within the described value.
     *
     * @return The description of the value.
     */
    private static Description of(final @Nullable Object value, final int depth) {

        if (depth >= CaptureLimits.MAX_DEPTH) {
            return Text.of(value);
        }

        return switch (value) {
            case Collection<?> c -> Sequence.of(c.iterator(), c.size(), depth);
            case java.util.Map<?, ?> m -> Map.of(m, depth);
            case Object[] a ->
                    Sequence.of(Arrays.asList(a).iterator(), a.length, depth);
            case int[] a -> array(a.length, i -> a[i], depth);
            case long[] a -> array(a.length, i -> a[i], depth);
            case double[] a -> array(a.length, i -> a[i], depth);
            case float[] a -> array(a.length, i -> a[i], depth);
            case short[] a -> array(a.length, i -> a[i], depth);
            case byte[] a -> array(a.length, i -> a[i], depth);
            case char[] a -> array(a.length, i -> a[i], depth);
            case boolean[] a -> array(a.length, i -> a[i], depth);
            case null, default -> Text.of(value);
        };
    }

    private static Sequence array(final int length, final IntFunction<?> elementAt, final int depth) {

        final Iterator<?> elements = IntStream.range(0, length)
                .mapToObj(elementAt)
                .iterator();

        return Sequence.of(elements, length, depth);
    }

    private static boolean isWithinCaptureLimits(final int count, final int length) {
        return count < CaptureLimits.MAX_SEQUENCE_ELEMENTS && length < CaptureLimits.MAX_LENGTH;
    }

    /**
     * Joins the supplied items into the plain-text form of a sequence or map,
     * such as {@code [1, 2, 3, ...] (+97 more)}.
     *
     * @param items
     *         The plain-text forms of the items.
     * @param open
     *         The opening bracket.
     * @param close
     *         The closing bracket.
     * @param omitted
     *         The number of items left out.
     *
     * @return The joined items.
     */
    private static String join(
            final List<String> items,
            final String open,
            final String close,
            final int omitted
    ) {

        final StringJoiner joiner = new StringJoiner(", ", open, close);

        items.forEach(joiner::add);

        if (omitted == 0) {
            return joiner.toString();
        }

        joiner.add(Truncation.ELLIPSIS);

        return joiner + " " + Truncation.caption(omitted, "more");
    }

    /**
     * A textual description of a value, such as the string representation of an
     * object. If the value was abnormally large when it was captured, the text
     * is cut short, ending with an ellipsis, and the number of characters left
     * out is recorded, so that formatters can report it.
     *
     * @param text
     *         The captured text.
     * @param omitted
     *         The number of characters left out of the text when it was
     *         captured ({@code 0} if the text is complete).
     */
    record Text(String text, int omitted) implements Description {

        /**
         * Creates a textual description.
         *
         * @param text
         *         The captured text.
         * @param omitted
         *         The number of characters left out of the text when it was
         *         captured ({@code 0} if the text is complete).
         *
         * @throws NullPointerException
         *         The supplied text is {@code null}.
         * @throws IllegalArgumentException
         *         The supplied number of omitted characters is negative.
         */
        public Text {

            requireNonNull(text);

            if (omitted < 0) {
                throw new IllegalArgumentException(
                        "Omitted characters must not be negative. Was: " + omitted);
            }
        }

        /**
         * Creates a textual description of the supplied value, using its own
         * string representation: {@code (null)} for {@code null}, the elements
         * of an array (including nested arrays), or {@link Object#toString()}
         * for any other value. {@link Collection}s and {@link Map}s are
         * described using their own string representations, rather than element
         * by element (see {@link Description#of(Object)}).
         * <p>
         * If the string representation is longer than the limits defined in
         * {@link CaptureLimits}, it is truncated and an ellipsis is appended to
         * the end. The number of truncated characters is recorded in
         * {@link Text#omitted()}.
         *
         * @param value
         *         The value to describe.
         *
         * @return A textual description of the supplied value.
         */
        public static Text of(final @Nullable Object value) {

            final String text = stringOf(value);

            if (text.length() <= CaptureLimits.MAX_LENGTH) {
                return new Text(text, 0);
            }

            final int end = CaptureLimits.MAX_LENGTH - Truncation.ELLIPSIS.length();
            final String kept = Truncation.cut(text, end);
            final int omitted = text.length() - kept.length();

            return new Text(kept + Truncation.ELLIPSIS, omitted);
        }

        private static String stringOf(final @Nullable Object value) {
            return switch (value) {
                case null -> "(null)";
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
     * description holds only text, never the elements themselves.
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
     */
    record Sequence(
            List<Description> elements, int omitted
    ) implements Description {

        /**
         * Creates a description of a sequence.
         *
         * @param elements
         *         The descriptions of the captured elements, in order.
         * @param omitted
         *         The number of elements left out when the sequence was
         *         captured ({@code 0} if every element was captured).
         *
         * @throws NullPointerException
         *         The supplied elements, or any of the elements, are
         *         {@code null}.
         * @throws IllegalArgumentException
         *         The supplied number of omitted elements is negative.
         */
        public Sequence {

            elements = List.copyOf(elements);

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
            return of(elements.iterator(), elements.size(), 0);
        }

        /**
         * Creates a description of the supplied elements at the supplied depth
         * within a described value. Elements are described until their text
         * reaches the maximum length, or the maximum number of elements is
         * reached (see {@link CaptureLimits}), and the remaining elements are
         * counted without being iterated. At least one element is always
         * described, if there is one.
         *
         * @param elements
         *         The elements to describe.
         * @param size
         *         The total number of elements.
         * @param depth
         *         The depth of the sequence within the described value.
         *
         * @return A description of the supplied elements.
         */
        static Sequence of(final Iterator<?> elements, final int size, final int depth) {

            final List<Description> described = new ArrayList<>();
            int length = 0;

            while (elements.hasNext() && isWithinCaptureLimits(described.size(), length)) {

                final Description element = Description.of(elements.next(), depth + 1);

                described.add(element);
                length += element.text().length();
            }

            return new Sequence(described, Math.max(0, size - described.size()));
        }

        /**
         * {@inheritDoc}
         * <p>
         * The plain-text form lists the elements in brackets, followed by a
         * count of any elements left out, such as
         * {@code [1, 2, 3, ...] (+97 more)}.
         */
        @Override
        public String text() {
            return join(
                    elements.stream().map(Description::text).toList(),
                    "[",
                    "]",
                    omitted
            );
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
     * when it is captured, so the description holds only text, never the keys
     * or values themselves.
     * <p>
     * If the map was abnormally large when it was captured, only its first
     * entries are described, and the number of entries left out is recorded.
     *
     * @param entries
     *         The descriptions of the captured entries, in iteration order.
     * @param omitted
     *         The number of entries left out when the map was captured
     *         ({@code 0} if every entry was captured).
     */
    record Map(List<Entry> entries, int omitted) implements Description {

        /**
         * Creates a description of a map.
         *
         * @param entries
         *         The descriptions of the captured entries, in iteration
         *         order.
         * @param omitted
         *         The number of entries left out when the map was captured
         *         ({@code 0} if every entry was captured).
         *
         * @throws NullPointerException
         *         The supplied entries, or any of the entries, are
         *         {@code null}.
         * @throws IllegalArgumentException
         *         The supplied number of omitted entries is negative.
         */
        public Map {

            entries = List.copyOf(entries);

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
            return of(map, 0);
        }

        /**
         * Creates a description of the supplied map at the supplied depth
         * within a described value, following the same limits as
         * {@link Sequence#of(Iterator, int, int)}.
         *
         * @param map
         *         The map to describe.
         * @param depth
         *         The depth of the map within the described value.
         *
         * @return A description of the supplied map.
         */
        static Map of(final java.util.Map<?, ?> map, final int depth) {

            final List<Entry> described = new ArrayList<>();
            final Iterator<? extends java.util.Map.Entry<?, ?>> entries = map.entrySet().iterator();
            int length = 0;

            while (entries.hasNext() && isWithinCaptureLimits(described.size(), length)) {

                final java.util.Map.Entry<?, ?> entry = entries.next();
                final Entry element = new Entry(
                        Description.of(entry.getKey(), depth + 1),
                        Description.of(entry.getValue(), depth + 1)
                );

                described.add(element);
                length += element.text().length();
            }

            return new Map(described, Math.max(0, map.size() - described.size()));
        }

        /**
         * {@inheritDoc}
         * <p>
         * The plain-text form lists the entries in braces, followed by a count
         * of any entries left out, such as {@code {a=1, b=2, ...} (+8 more)}.
         */
        @Override
        public String text() {
            return join(
                    entries.stream().map(Entry::text).toList(),
                    "{",
                    "}",
                    omitted
            );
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

            /**
             * Obtains the plain-text form of the entry, such as {@code a=1}.
             *
             * @return The plain-text form of the entry.
             */
            public String text() {
                return key.text() + "=" + value.text();
            }
        }
    }
}
