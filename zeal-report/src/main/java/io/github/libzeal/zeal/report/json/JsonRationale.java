package io.github.libzeal.zeal.report.json;

import io.github.libzeal.zeal.logic.describe.Description;
import org.jspecify.annotations.Nullable;

final class JsonRationale {

    private JsonRationale() {
    }

    static void write(
            final JsonWriter json,
            final Description expected,
            final Description actual,
            final @Nullable Description hint
    ) {
        json.name("expected");
        JsonValue.write(json, expected);
        json.name("actual");
        JsonValue.write(json, actual);

        if (hint != null) {
            json.name("hint");
            JsonValue.write(json, hint);
        }
    }
}
