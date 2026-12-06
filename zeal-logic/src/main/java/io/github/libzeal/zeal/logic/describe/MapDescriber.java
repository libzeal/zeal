package io.github.libzeal.zeal.logic.describe;

import org.jspecify.annotations.Nullable;

import java.util.Map;

// TODO Review generated documentation
/**
 * A utility class containing methods that describe the entries of
 * {@link Map}s,
 * such as:
 * <pre>{@code
 * entry[id=OPEN]
 * }</pre>
 *
 * @author Justin Albano
 */
public final class MapDescriber {

    private MapDescriber() {
    }

    // TODO Review generated documentation
    /**
     * Describes a map entry as a string, with its key and value each
     * described using {@link ValueDescriber#stringify(Object)}:
     * <pre>{@code
     * entry[id=OPEN]
     * }</pre>
     * This is suitable for expected and actual values.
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
                ValueDescriber.stringify(key),
                ValueDescriber.stringify(value)
        );
    }

    // TODO Review generated documentation
    /**
     * Describes a map entry as a string, suitable for including in a name or
     * hint. The key and value are each described using
     * {@link ValueDescriber#abbreviate(Object)}:
     * <pre>{@code
     * entry[order=Order[id=2, status=OPEN]]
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
                ValueDescriber.abbreviate(key),
                ValueDescriber.abbreviate(value)
        );
    }

    private static String entry(final String key, final String value) {
        return "entry[" + key + "=" + value + "]";
    }
}
