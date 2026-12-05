package io.github.libzeal.zeal.logic.format;

import org.jspecify.annotations.Nullable;

import java.util.Map;

/**
 * A utility class containing methods that format the entries of {@link Map},
 * such as:
 * <pre>{@code
 * entry[id=OPEN]
 * }</pre>
 *
 * @author Justin Albano
 */
public final class MapFormatter {

    private MapFormatter() {
    }

    /**
     * Formats a map entry as a string, with its key and value each formatted
     * using {@link ValueFormatter#stringify(Object)}:
     * <pre>{@code
     * entry[id=OPEN]
     * }</pre>
     * This format is suitable for expected and actual values, which are
     * shortened and wrapped when displayed.
     *
     * @param key
     *         The key of the entry.
     * @param value
     *         The value of the entry.
     *
     * @return The formatted entry (as a string).
     */
    public static String stringifyEntry(
            final @Nullable Object key,
            final @Nullable Object value
    ) {
        return entry(
                ValueFormatter.stringify(key),
                ValueFormatter.stringify(value)
        );
    }

    /**
     * Formats a map entry as a short, single-line string, suitable for
     * including in a name or hint. The key and value are each abbreviated using
     * {@link ValueFormatter#abbreviate(Object)}:
     * <pre>{@code
     * entry[order=Order[id=2, status=OPEN, ...]]
     * }</pre>
     *
     * @param key
     *         The key of the entry.
     * @param value
     *         The value of the entry.
     *
     * @return The abbreviated entry (as a string).
     */
    public static String abbreviateEntry(
            final @Nullable Object key,
            final @Nullable Object value
    ) {
        return entry(
                ValueFormatter.abbreviate(key),
                ValueFormatter.abbreviate(value)
        );
    }

    private static String entry(final String key, final String value) {
        return "entry[" + key + "=" + value + "]";
    }
}
