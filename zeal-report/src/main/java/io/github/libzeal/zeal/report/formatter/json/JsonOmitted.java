package io.github.libzeal.zeal.report.formatter.json;

import java.util.Map;

/**
 * Writes how much was left out of a report as JSON. The counts are always in an
 * object named {@code omitted}, which is only written if something was left
 * out. For example:
 * <pre>{@code
 * "omitted": {"children": 1234, "levels": 40}
 * }</pre>
 *
 * @author Justin Albano
 */
final class JsonOmitted {

    private JsonOmitted() {
    }

    /**
     * Writes a single count in the current object, unless it is 0.
     *
     * @param json
     *         The writer.
     * @param name
     *         The name of what was left out, such as {@code elements}.
     * @param count
     *         The number left out.
     */
    static void write(final JsonWriter json, final String name, final int count) {
        if (count > 0) {
            write(json, Map.of(name, count));
        }
    }

    /**
     * Writes the supplied counts in the current object, unless there are none.
     *
     * @param json
     *         The writer.
     * @param counts
     *         The number left out by the name of what was left out.
     */
    static void write(final JsonWriter json, final Map<String, Integer> counts) {

        if (counts.isEmpty()) {
            return;
        }

        json.name("omitted").beginObject();

        counts.forEach((name, count) -> json.name(name).value(count));

        json.endObject();
    }
}
