package io.github.libzeal.zeal.report.formatter.json;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;

import java.util.List;

// TODO Review generated documentation
/**
 * Writes the condition of an evaluation separately from its arguments (see
 * {@link JsonFormatter} for the form of each one).
 *
 * @author Justin Albano
 */
final class JsonCondition {

    private JsonCondition() {
    }

    // TODO Review generated documentation
    /**
     * Writes the condition and arguments of the supplied name. Nothing is
     * written if the name is not the name of a condition, such as the name of a
     * value.
     *
     * @param json
     *         The writer.
     * @param name
     *         The name of the evaluation, before it is numbered.
     */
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
