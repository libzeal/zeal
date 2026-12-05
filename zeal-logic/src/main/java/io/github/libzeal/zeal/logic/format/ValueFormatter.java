package io.github.libzeal.zeal.logic.format;

import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.Collection;

/**
 * A utility class containing methods that format values.
 *
 * @author Justin Albano
 */
public final class ValueFormatter {

    private static final int MAX_ABBREVIATED_DEPTH = 3;

    private ValueFormatter() {
    }

    /**
     * Formats an object as a string.
     * <p>
     * If the resulting string is excessively long, the string is abbreviated
     * using an ellipsis. This abbreviation is made to ensure that excessive
     * strings are capped and do not pollute log messages or the heap.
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
     * (e.g., {@code \n}). A long value is shortened, ending with {@code ...}.
     * Where possible, the value is cut after its last whole field and any open
     * brackets are closed, such as:
     * <pre>{@code
     * Order[id=2, status=OPEN, ...]
     * }</pre>
     * Arrays show their first elements, each shortened in the same way,
     * followed by a count of the remaining elements:
     * <pre>{@code
     * [1, 2, 3, 4, 5, 6, 7, 8, 9, 10, ...] (+40 more)
     * }</pre>
     * {@link Collection}s are not iterated, since iterating may be expensive or
     * have side effects. Instead, their {@link Object#toString()} values are
     * shortened. To abbreviate each element of a collection, use
     * {@link SequenceFormatter#abbreviate(Collection)}.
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
     * Formats an object as a short, single-line string in single quotes,
     * suitable for including a value in a sentence, such as a hint:
     * <pre>{@code
     * Key 'id' maps to 'OPEN'
     * }</pre>
     * The object is abbreviated using {@link #abbreviate(Object)}.
     *
     * @param o
     *         The object to format.
     *
     * @return The abbreviated object in single quotes (as a string).
     */
    public static String quote(@Nullable Object o) {
        return "'" + abbreviate(o) + "'";
    }

    static String abbreviate(final @Nullable Object o, final int depth) {

        // Array elements are abbreviated individually, up to a fixed depth, so
        // that an array nested within itself cannot recurse indefinitely.
        // Collections are not iterated, since iterating may be expensive or
        // have side effects (such as with lazy or single-use collections), so
        // their own string representations are shortened instead.
        if (depth < MAX_ABBREVIATED_DEPTH && o != null && o.getClass().isArray()) {
            return SequenceFormatter.abbreviateArray(o, depth);
        }

        return TextLayout.fitValue(stringify(o), FormatLimits.MAX_ABBREVIATED_LENGTH);
    }
}
