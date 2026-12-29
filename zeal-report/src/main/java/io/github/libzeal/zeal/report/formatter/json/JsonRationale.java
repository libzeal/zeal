package io.github.libzeal.zeal.report.formatter.json;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.report.describe.DescriptionText;
import org.jspecify.annotations.Nullable;

/**
 * Writes why an evaluation passed or failed as JSON.
 *
 * @author Justin Albano
 */
final class JsonRationale {

    private JsonRationale() {
    }

    /**
     * Writes the supplied parts of a rationale in the current object.
     *
     * @param json
     *         The writer.
     * @param expected
     *         The expected value.
     * @param actual
     *         The actual value.
     * @param hint
     *         The hint, or {@code null} if there is none.
     */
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
            json.name("hint").value(DescriptionText.of(hint));
        }
    }
}
