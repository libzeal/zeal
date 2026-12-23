package io.github.libzeal.zeal.logic.describe;

import org.jspecify.annotations.Nullable;

import java.util.Collection;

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
 * A value is described the same way as by {@link Description#of(Object)},
 * including how deeply nested values are described, except that only the first
 * few elements of each array, collection, and map are described (see
 * {@link CaptureLimits}).
 *
 * @author Justin Albano
 */
public final class Inline {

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
        return Description.of(o, CaptureLimits.MAX_ELEMENTS).text();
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
        return inline(elements);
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
}
