package io.github.libzeal.zeal.logic.describe;

import io.github.libzeal.zeal.logic.util.Truncation;
import org.jspecify.annotations.Nullable;

import java.lang.reflect.Array;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.StringJoiner;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.stream.IntStream;

/**
 * A utility class containing methods that describe values as short strings, for
 * including inline in the names of expressions and in sentences, such as hints.
 * Arrays, collections, and maps are described element by element, showing their
 * first elements followed by a count of the rest, so that describing them takes
 * the same small amount of time and memory however large they are. Every other
 * value is described using its own string representation. To describe a value
 * in a rationale, such as an expected or actual value, use
 * {@link Description#of(Object)}.
 * <p>
 * Describing only bounds abnormally large values (see {@link CaptureLimits}),
 * so typical values are described in full. Fitting a value into the available
 * space is left to the evaluation formatters. In practice, this limits the
 * amount of data captured, while the formatter is responsible for limiting the
 * data shown. For example, if a String were 100,000 characters, we might only
 * capture the first 10,000 to limit the consumed memory, while the formatter
 * may only show the first 120 since additional characters would go beyond the
 * configured line width.
 * <p>
 * Arrays, collections, and maps can be nested within each other, so describing
 * one can recurse. Each recursion tracks its depth: how many levels the current
 * value is nested within the value being described. The value passed to an
 * entry point has a depth of {@code 0}, and each element is one level deeper.
 * For example, in {@code [[1, 2], [3]]}, the outer array has a depth of
 * {@code 0} and the inner arrays have a depth of {@code 1}. Values nested
 * beyond a fixed depth are described using their own string representations,
 * rather than element by element, for two reasons:
 * <ol>
 *     <li>A value that contains itself cannot recurse indefinitely.</li>
 *     <li>Nested values do not multiply the work of describing, since each
 *     level reads up to a fixed number of elements.</li>
 * </ol>
 * The depth is handled entirely within this class, so the public methods
 * do not expose it.
 *
 * @author Justin Albano
 */
public final class Inline {

    private static final String SEPARATOR = ", ";

    private Inline() {
    }

    /**
     * Describes an object as a string, suitable for including inline in a name
     * or a sentence, such as a hint. Arrays, {@link Collection}s, and
     * {@link java.util.Map}s are described element by element, showing their
     * first elements (or entries) followed by a count of the rest, which keeps
     * large values from overwhelming a name or taking long to describe:
     * <pre>{@code
     * [1, 2, 3, 4, 5, 6, 7, 8, 9, 10, ...] (+90 more)
     * {Frodo=Shire, Sam=Shire, Gollum=Misty Mountains}
     * }</pre>
     * Only the first elements of a collection or map are read, through its
     * iterator, so the size of the collection or map must be cheap to find. Any
     * other object is described using its own string representation.
     *
     * @param o
     *         The object to describe.
     *
     * @return The described object (as a string).
     */
    public static String inline(@Nullable Object o) {
        return value(o, 0);
    }

    /**
     * Describes the elements of a collection as a list. The first elements are
     * included, each described using {@link #inline(Object)}, followed by a
     * count of the remaining elements:
     * <pre>{@code
     * [OPEN, PENDING]
     * [1, 2, 3, 4, ...] (+40 more)
     * }</pre>
     * The supplied collection is described the same way as by
     * {@link #inline(Object)}.
     *
     * @param elements
     *         The elements to describe.
     *
     * @return The described elements (as a string).
     *
     * @throws NullPointerException
     *         The supplied collection is {@code null}.
     */
    public static String inlineElements(final Collection<?> elements) {
        return value(elements, 0);
    }

    /**
     * Describes a map entry as a string, suitable for including in a name or
     * hint. The key and value are each described using
     * {@link #inline(Object)}:
     * <pre>{@code
     * entry[order=Order[id=2, status=OPEN]]
     * }</pre>
     *
     * @param key
     *         The key of the entry.
     * @param value
     *         The value of the entry.
     *
     * @return The described entry (as a string).
     */
    public static String inlineEntry(
            final @Nullable Object key,
            final @Nullable Object value
    ) {
        return "entry[" + inline(key) + "=" + inline(value) + "]";
    }

    /**
     * Describes an object as a string in single quotes, suitable for including
     * a value in a sentence, such as a hint:
     * <pre>{@code
     * Key 'id' maps to 'OPEN'
     * }</pre>
     * The object is described using {@link #inline(Object)}.
     *
     * @param o
     *         The object to format.
     *
     * @return The described object in single quotes (as a string).
     */
    public static String quote(@Nullable Object o) {
        return "'" + inline(o) + "'";
    }

    /**
     * Describes a value at the supplied depth. Arrays, collections, and maps
     * within the maximum depth are abbreviated element by element, while any
     * other value (or one beyond the maximum depth) is described using its own
     * string representation.
     *
     * @param o
     *         The value to abbreviate.
     * @param depth
     *         How many levels the value is nested within the value being
     *         abbreviated ({@code 0} for the value passed to an entry point).
     *
     * @return The abbreviated value (as a string).
     */
    private static String value(final @Nullable Object o, final int depth) {

        if (depth >= CaptureLimits.MAX_DEPTH) {
            return counted(o);
        }

        return switch (o) {
            case Object[] a ->
                    join(Arrays.asList(a).iterator(), a.length, depth);
            case Collection<?> c -> join(c.iterator(), c.size(), depth);
            case java.util.Map<?, ?> m -> entries(m, depth);
            case int[] a -> array(a.length, i -> a[i], depth);
            case long[] a -> array(a.length, i -> a[i], depth);
            case double[] a -> array(a.length, i -> a[i], depth);
            case float[] a -> array(a.length, i -> a[i], depth);
            case short[] a -> array(a.length, i -> a[i], depth);
            case byte[] a -> array(a.length, i -> a[i], depth);
            case char[] a -> array(a.length, i -> a[i], depth);
            case boolean[] a -> array(a.length, i -> a[i], depth);
            case null, default -> Description.Text.of(o).text();
        };
    }

    /**
     * Describes the elements of a primitive array, which are read lazily
     * through the supplied function. Each element is boxed only when it is
     * read.
     *
     * @param length
     *         The length of the array.
     * @param elementAt
     *         A function that obtains the element of the array at an index.
     * @param depth
     *         How many levels the array is nested within the value being
     *         abbreviated.
     *
     * @return The abbreviated elements (as a string).
     */
    // A collection, map, or array at the maximum depth is shown without any of
    // its elements, only counting them, since its string representation may
    // hold every element, however many there are
    private static String counted(final @Nullable Object o) {
        return switch (o) {
            case Collection<?> c -> join(Collections.emptyIterator(), c.size(), CaptureLimits.MAX_DEPTH);
            case java.util.Map<?, ?> m -> join(Collections.emptyIterator(), m.size(), "{", "}", String::valueOf);
            case Object a when a.getClass().isArray() ->
                    join(Collections.emptyIterator(), Array.getLength(a), CaptureLimits.MAX_DEPTH);
            case null, default -> Description.Text.of(o).text();
        };
    }

    private static String array(final int length, final IntFunction<?> elementAt, final int depth) {

        final Iterator<?> elements = IntStream.range(0, length)
                .mapToObj(elementAt)
                .iterator();

        return join(elements, length, depth);
    }

    /**
     * Describes the first entries of a map, followed by a count of the entries
     * that are not included:
     * <pre>{@code
     * {Frodo=Shire, Sam=Shire, ...} (+7 more)
     * }</pre>
     * Each key and value is abbreviated one level deeper.
     *
     * @param map
     *         The map to describe.
     * @param depth
     *         How many levels the map is nested within the value being
     *         abbreviated.
     *
     * @return The abbreviated entries (as a string).
     */
    private static String entries(final java.util.Map<?, ?> map, final int depth) {

        final Iterator<String> entries = map.entrySet()
                .stream()
                .map(entry -> value(entry.getKey(), depth + 1) + "=" + value(entry.getValue(), depth + 1))
                .iterator();

        return join(entries, map.size(), "{", "}", Function.identity());
    }

    /**
     * Joins the first elements of a sequence into a list, followed by a count
     * of the elements that are not included:
     * <pre>{@code
     * [1, 2, 3, 4, ...] (+40 more)
     * }</pre>
     * Each element is abbreviated one level deeper. The joined list is capped
     * at the maximum captured length, so that many large elements cannot make
     * it arbitrarily long.
     *
     * @param elements
     *         The elements to include. Only the first elements are read, so the
     *         iterator may be lazy, reading each element only when it is
     *         included.
     * @param size
     *         The total number of elements in the sequence. This is supplied
     *         separately from the elements, since the iterator cannot tell how
     *         many elements are left without reading them all. The number of
     *         elements not included is {@code size} minus the number included.
     * @param depth
     *         How many levels the sequence is nested within the value being
     *         abbreviated ({@code 0} for the value passed to an entry point).
     *         Each element is abbreviated at {@code depth + 1}.
     *
     * @return The joined elements (as a string).
     */
    private static String join(
            final Iterator<?> elements,
            final int size,
            final int depth
    ) {
        return join(elements, size, "[", "]", element -> value(element, depth + 1));
    }

    private static <T extends @Nullable Object> String join(
            final Iterator<T> elements,
            final int size,
            final String open,
            final String close,
            final Function<? super T, String> describe
    ) {
        final StringJoiner joiner = new StringJoiner(SEPARATOR, open, close);

        int included = 0;
        int length = 0;

        // Elements are only described until the text is as long as it can be,
        // so that each level of a nested value describes a bounded number of
        // characters
        while (included < CaptureLimits.MAX_ELEMENTS && length < CaptureLimits.MAX_LENGTH && elements.hasNext()) {

            final String element = describe.apply(elements.next());

            joiner.add(element);
            length += element.length() + SEPARATOR.length();
            included++;
        }

        final int remaining = size - included;

        if (remaining > 0) {
            joiner.add(Truncation.ELLIPSIS);
        }

        final String joined = Description.Text.of(joiner.toString()).text();

        return remaining == 0 ? joined : joined + " " + Truncation.caption(remaining, "more");
    }
}
