package io.github.libzeal.zeal.report.json;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.Diff;
import io.github.libzeal.zeal.report.describe.DescriptionText;

import java.util.List;

/**
 * Writes values as JSON (see {@link JsonFormatter} for the form of each one).
 *
 * @author Justin Albano
 */
final class JsonValue {

    private static final String TEXT = "text";
    private static final String OMITTED = "omitted";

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
        switch (value) {
            case Description.Null ignored -> json.nullValue();
            case Description.Secret ignored ->
                    json.beginObject().name("secret").value(true).endObject();
            case Description.Text text -> writeText(json, text);
            case Description.Sequence sequence -> writeSequence(json, sequence);
            case Description.Map map -> writeMap(json, map);
            case Diff diff -> writeDiff(json, diff);
            case Description.Phrase phrase ->
                    json.beginObject().name(TEXT).value(DescriptionText.of(phrase)).endObject();
            case Description.Negated(Description negated) -> {
                json.beginObject().name("not");
                write(json, negated);
                json.endObject();
            }
        }
    }

    private static void writeText(final JsonWriter json, final Description.Text text) {

        json.beginObject().name(TEXT).value(text.captured());

        writeOmitted(json, text.omitted());
        writeType(json, text.type());

        json.endObject();
    }

    private static void writeSequence(final JsonWriter json, final Description.Sequence sequence) {

        json.beginObject().name("elements").beginArray();

        for (final Description element : sequence.elements()) {
            write(json, element);
        }

        json.endArray();

        writeOmitted(json, sequence.omitted());
        writeType(json, sequence.type());

        json.endObject();
    }

    private static void writeMap(final JsonWriter json, final Description.Map map) {

        json.beginObject().name("entries").beginArray();

        for (final Description.Map.Entry entry : map.entries()) {

            json.beginObject().name("key");
            write(json, entry.key());
            json.name("value");
            write(json, entry.value());
            json.endObject();
        }

        json.endArray();

        writeOmitted(json, map.omitted());
        writeType(json, map.type());

        json.endObject();
    }

    private static void writeDiff(final JsonWriter json, final Diff diff) {

        final boolean isWholeText = !diff.hasChanges() && diff.segments().size() <= 1;

        json.beginObject().name(TEXT).value(DescriptionText.of(diff));

        if (!isWholeText) {
            json.name("segments");
            writeSegments(json, diff.segments());
        }

        json.endObject();
    }

    private static void writeSegments(final JsonWriter json, final List<Diff.Segment> segments) {

        json.beginArray();

        for (final Diff.Segment segment : segments) {

            json.beginObject();

            switch (segment) {
                case Diff.Same(String text) -> json.name("same").value(text);
                case Diff.Removed(String text) ->
                        json.name("removed").value(text);
                case Diff.Added(String text) -> json.name("added").value(text);
                case Diff.Updated(String text) ->
                        json.name("updated").value(text);
                case Diff.Omitted(int count) -> json.name(OMITTED).value(count);
            }

            json.endObject();
        }

        json.endArray();
    }

    private static void writeOmitted(final JsonWriter json, final int omitted) {
        if (omitted > 0) {
            json.name(OMITTED).value(omitted);
        }
    }

    private static void writeType(final JsonWriter json, final Class<?> type) {
        json.name("type").value(type.getTypeName());
    }
}
