package io.github.libzeal.zeal.logic.format;

import org.jspecify.annotations.Nullable;

import java.lang.reflect.Array;
import java.util.*;

/**
 * A utility class containing methods that format values.
 *
 * @author Justin Albano
 */
public final class ObjectFormatter {

    private static final int MAX_ABBREVIATED_DEPTH = 3;
    private static final String SEPARATOR = ", ";

    private ObjectFormatter() {
    }

    /**
     * Formats an object as a string.
     * <p>
     * If the resulting string is longer than 10,000 characters, the string is
     * abbreviated using an ellipsis. This abbreviation is made to ensure that
     * excessive strings are capped and do not populate log messages or the
     * heap.
     *
     * @param o
     *         The object to format.
     *
     * @return A formatted object (as a string).
     */
    public static String stringify(@Nullable Object o) {

        final String text = switch (o) {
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
            default -> o.toString();
        };

        // Protects against values with very large string representations
        // filling memory and output
        if (text.length() > FormatLimits.MAX_STRINGIFIED_LENGTH) {
            return TextLayout.cut(text, FormatLimits.MAX_STRINGIFIED_LENGTH - TextLayout.ELLIPSIS.length()) + TextLayout.ELLIPSIS;
        }

        return text;
    }

    /**
     * Formats an object as a short, single-line string, suitable for including
     * in a name or hint. Newlines, carriage returns, and tabs are escaped
     * (e.g., {@code \n}). A value longer than 50 characters is shortened,
     * ending with {@code ...}. Where possible, the value is cut after its last
     * whole field and any open brackets are closed, such as:
     * <pre>{@code
     * Order[id=2, status=OPEN, ...]
     * }</pre>
     * Arrays show at most 10 elements, each shortened in the same way, followed
     * by a count of the remaining elements:
     * <pre>{@code
     * [1, 2, 3, 4, 5, 6, 7, 8, 9, 10, ...] (+40 more)
     * }</pre>
     * {@link Collection}s are not iterated, since iterating may be expensive or
     * have side effects. Instead, their {@link Object#toString()} values are
     * shortened. To abbreviate each element of a collection, use
     * {@link #abbreviateAll(Collection)}.
     *
     * @param o
     *         The object to format.
     *
     * @return The abbreviated object (as a string).
     */
    public static String abbreviate(@Nullable Object o) {
        return abbreviate(o, 0);
    }

    /**
     * Formats the elements of a collection as a short, single-line list. At
     * most 10 elements are shown, each abbreviated using
     * {@link #abbreviate(Object)}, followed by a count of the remaining
     * elements:
     * <pre>{@code
     * [OPEN, PENDING]
     * [1, 2, 3, 4, 5, 6, 7, 8, 9, 10, ...] (+40 more)
     * }</pre>
     * Unlike {@link #abbreviate(Object)}, this method iterates the supplied
     * collection, so it should only be used for collections that are safe to
     * iterate.
     *
     * @param elements
     *         The elements to format.
     *
     * @return The abbreviated elements (as a string).
     *
     * @throws NullPointerException
     *         The supplied collection is {@code null}.
     */
    public static String abbreviateAll(final Collection<?> elements) {
        return abbreviateAll(elements.iterator(), elements.size(), 0);
    }

    private static String abbreviate(final @Nullable Object o, final int depth) {

        // Array elements are abbreviated individually, up to a fixed depth, so
        // that an array nested within itself cannot recurse indefinitely.
        // Collections are not iterated, since iterating may be expensive or
        // have side effects (such as with lazy or single-use collections), so
        // their own string representations are shortened instead.
        if (depth < MAX_ABBREVIATED_DEPTH && o != null && o.getClass().isArray()) {
            return abbreviateAll(arrayIterator(o), Array.getLength(o), depth);
        }

        return TextLayout.fitValue(stringify(o), FormatLimits.MAX_ABBREVIATED_LENGTH);
    }

    private static String abbreviateAll(final Iterator<?> elements, final int size, final int depth) {

        final StringJoiner joiner = new StringJoiner(SEPARATOR, "[", "]");

        for (int i = 0; i < FormatLimits.MAX_ABBREVIATED_ELEMENTS && elements.hasNext(); i++) {
            joiner.add(TextLayout.shorten(abbreviate(elements.next(), depth + 1), FormatLimits.MAX_ABBREVIATED_LENGTH));
        }

        if (size > FormatLimits.MAX_ABBREVIATED_ELEMENTS) {
            joiner.add(TextLayout.ELLIPSIS);
            return joiner + " " + TextLayout.caption(TextLayout.count(size - FormatLimits.MAX_ABBREVIATED_ELEMENTS) + " more");
        }

        return joiner.toString();
    }

    private static Iterator<@Nullable Object> arrayIterator(final Object array) {

        final int length = Math.min(Array.getLength(array), FormatLimits.MAX_ABBREVIATED_ELEMENTS);
        final List<@Nullable Object> elements = new ArrayList<>(length);

        for (int i = 0; i < length; i++) {
            elements.add(Array.get(array, i));
        }

        return elements.iterator();
    }
}
