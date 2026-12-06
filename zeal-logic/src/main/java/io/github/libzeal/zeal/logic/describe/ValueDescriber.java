package io.github.libzeal.zeal.logic.describe;

import io.github.libzeal.zeal.logic.evaluation.Description;
import io.github.libzeal.zeal.logic.util.Truncation;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.Collection;

// TODO Review generated documentation
/**
 * A utility class containing methods that describe values as text, for use in
 * the names and rationales of expressions. Values are described in full, unless
 * they are abnormally large (see {@link CaptureLimits}). Fitting a described
 * value into the available space is left to the evaluation formatters.
 *
 * @author Justin Albano
 */
public final class ValueDescriber {

    private ValueDescriber() {
    }

    // TODO Review generated documentation
    /**
     * Describes an object as a string, using its own string representation (or
     * the elements of an array, including nested arrays).
     * <p>
     * If the resulting string is abnormally long, it is cut, ending with an
     * ellipsis. This ensures that enormous strings do not fill log messages or
     * the heap.
     *
     * @param o
     *         The object to describe.
     *
     * @return The described object (as a string).
     */
    public static String stringify(@Nullable Object o) {
        return describe(o).text();
    }

    // TODO Review generated documentation
    /**
     * Describes an object, using its own string representation (or the
     * elements of an array, including nested arrays), as
     * {@link #stringify(Object)} does. Unlike {@link #stringify(Object)}, the
     * description records how many characters were left out if the string
     * was abnormally long, which allows formatters to report it.
     *
     * @param o
     *         The object to describe.
     *
     * @return The description of the object.
     */
    public static Description.Text describe(@Nullable Object o) {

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

        if (text.length() <= CaptureLimits.MAX_LENGTH) {
            return Description.of(text);
        }

        final String capped = capped(text);

        return new Description.Text(capped, text.length() - (capped.length() - Truncation.ELLIPSIS.length()));
    }

    // TODO Review generated documentation
    /**
     * Caps the supplied text at the maximum captured length, protecting
     * against values with enormous string representations filling memory and
     * output. Text within the limit is returned unchanged, while longer text is
     * cut, ending with an ellipsis.
     *
     * @param text
     *         The text to cap.
     *
     * @return The supplied text, cut if it is longer than the maximum captured
     * length.
     */
    static String capped(final String text) {

        if (text.length() <= CaptureLimits.MAX_LENGTH) {
            return text;
        }

        final int end = CaptureLimits.MAX_LENGTH - Truncation.ELLIPSIS.length();

        return Truncation.cut(text, end) + Truncation.ELLIPSIS;
    }

    // TODO Review generated documentation
    /**
     * Describes an object as a string, suitable for including in a name or
     * hint. Arrays are described element by element, showing their first
     * elements followed by a count of the remaining elements, which keeps
     * large arrays from overwhelming a name:
     * <pre>{@code
     * [1, 2, 3, 4, 5, 6, 7, 8, 9, 10, ...] (+90 more)
     * }</pre>
     * Any other object is described using {@link #stringify(Object)}.
     * {@link Collection}s are not iterated, since iterating may be expensive or
     * have side effects. To describe each element of a collection, use
     * {@link SequenceDescriber#abbreviate(Collection)}.
     *
     * @param o
     *         The object to describe.
     *
     * @return The described object (as a string).
     */
    public static String abbreviate(@Nullable Object o) {
        return Abbreviator.value(o);
    }

    /**
     * Describes an object as a string in single quotes, suitable for including
     * a value in a sentence, such as a hint:
     * <pre>{@code
     * Key 'id' maps to 'OPEN'
     * }</pre>
     * The object is described using {@link #abbreviate(Object)}.
     *
     * @param o
     *         The object to format.
     *
     * @return The abbreviated object in single quotes (as a string).
     */
    public static String quote(@Nullable Object o) {
        return "'" + abbreviate(o) + "'";
    }
}
