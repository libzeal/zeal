package io.github.libzeal.zeal.report.json;

import java.util.Map;

final class JsonOmitted {

    private JsonOmitted() {
    }

    static void write(final JsonWriter json, final String name, final int count) {
        if (count > 0) {
            write(json, Map.of(name, count));
        }
    }

    static void write(final JsonWriter json, final Map<String, Integer> counts) {

        if (counts.isEmpty()) {
            return;
        }

        json.name("omitted").beginObject();

        counts.forEach((name, count) -> json.name(name).value(count));

        json.endObject();
    }
}
