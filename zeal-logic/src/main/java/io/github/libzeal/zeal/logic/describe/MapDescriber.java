package io.github.libzeal.zeal.logic.describe;

import org.jspecify.annotations.Nullable;

import java.util.Map;

/**
 * A utility class containing methods that describe the entries of {@link Map}s,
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

    /**
     * Describes a map entry as a string, suitable for including in a name or
     * hint. The key and value are each described using
     * {@link ValueDescriber#inline(Object)}:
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
        return entry(
                ValueDescriber.inline(key),
                ValueDescriber.inline(value)
        );
    }

    private static String entry(final String key, final String value) {
        return "entry[" + key + "=" + value + "]";
    }
}
