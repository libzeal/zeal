package io.github.libzeal.zeal.report.formatter.json;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;

import java.util.List;

final class JsonCondition {

    private JsonCondition() {
    }

    static void write(final JsonWriter json, final Description name) {

        if (name instanceof ConditionName(
                final String condition,
                final List<Description> arguments
        )) {

            json.name("condition").value(condition).name("arguments").beginArray();

            for (final Description argument : arguments) {
                JsonValue.write(json, argument);
            }

            json.endArray();
        }
    }
}
