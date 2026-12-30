package io.github.libzeal.zeal.report.formatter.json;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.Diff;
import io.github.libzeal.zeal.report.describe.DescriptionText;

/**
 * Writes values as JSON (see {@link JsonFormatter} for the form of each one).
 *
 * @author Justin Albano
 */
final class JsonValue {

    private JsonValue() {
    }

    /**
     * Writes the supplied value.
     *
     * @param json
     *         The writer.
     * @param value
     *         The value to write.
     */
    static void write(final JsonWriter json, final Description value) {

        json.beginObject();

        switch (value) {
            case Description.Null ignored -> writeText(json, "null", value);
            case Description.Secret ignored -> writeText(json, "secret", value);
            case Description.Phrase ignored -> writeText(json, "phrase", value);
            case Description.ConditionName ignored -> writeText(json, "phrase", value);
            case Description.Text text -> writeValue(json, text, text.type(), text.omitted());
            // A program that needs the difference can compare the values
            case Diff diff -> writeValue(json, diff, String.class, omittedFrom(diff));
            case Description.Sequence sequence -> writeSequence(json, sequence);
            case Description.Map map -> writeMap(json, map);
            case Description.Negated(Description negated) -> {
                writeText(json, "not", value);
                json.name("value");
                write(json, negated);
            }
        }

        json.endObject();
    }

    private static void writeText(final JsonWriter json, final String kind, final Description value) {
        json.name("kind").value(kind).name("text").value(DescriptionText.of(value));
    }

    private static void writeType(final JsonWriter json, final Class<?> type) {
        json.name("type").value(type.getTypeName());
    }

    private static void writeValue(
            final JsonWriter json,
            final Description value,
            final Class<?> type,
            final int omitted
    ) {
        writeText(json, "value", value);
        writeType(json, type);

        JsonOmitted.write(json, "characters", omitted);
    }

    private static int omittedFrom(final Diff diff) {

        int omitted = 0;

        for (final Diff.Segment segment : diff.segments()) {
            if (segment instanceof Diff.Omitted(int count)) {
                omitted += count;
            }
        }

        return omitted;
    }

    private static void writeSequence(final JsonWriter json, final Description.Sequence sequence) {

        writeText(json, "list", sequence);
        writeType(json, sequence.type());

        json.name("elements").beginArray();

        for (final Description element : sequence.elements()) {
            write(json, element);
        }

        json.endArray();

        JsonOmitted.write(json, "elements", sequence.omitted());
    }

    private static void writeMap(final JsonWriter json, final Description.Map map) {

        writeText(json, "map", map);
        writeType(json, map.type());

        json.name("entries").beginArray();

        for (final Description.Map.Entry entry : map.entries()) {

            json.beginObject().name("key");
            write(json, entry.key());
            json.name("value");
            write(json, entry.value());
            json.endObject();
        }

        json.endArray();

        JsonOmitted.write(json, "entries", map.omitted());
    }
}
