package io.github.libzeal.zeal.report.formatter.json;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.evaluation.Cause;
import io.github.libzeal.zeal.report.describe.DescriptionText;
import io.github.libzeal.zeal.report.describe.DisplayNames;
import io.github.libzeal.zeal.report.describe.Outcome;

import java.util.List;

/**
 * Writes the causes of an evaluation as JSON.
 *
 * @author Justin Albano
 */
final class JsonCauses {

    private JsonCauses() {
    }

    /**
     * Writes the root cause of each of the supplied traces in the current
     * object, followed by the number of root causes left out, if any.
     *
     * @param json
     *         The writer.
     * @param traces
     *         The cause traces of the evaluation.
     * @param maximum
     *         The maximum number of root causes to write.
     */
    static void write(final JsonWriter json, final List<Cause.Trace> traces, final int maximum) {

        final int count = Math.min(traces.size(), maximum);
        final int omitted = traces.size() - count;

        json.name("causes").beginArray();

        for (final Cause.Trace trace : traces.subList(0, count)) {
            write(json, trace);
        }

        json.endArray();

        JsonOmitted.write(json, "causes", omitted);
    }

    private static void write(final JsonWriter json, final Cause.Trace trace) {

        json.beginObject().name("path").beginArray();

        for (final Description name : DisplayNames.ofTrace(trace)) {
            json.value(DescriptionText.of(name));
        }

        json.endArray();

        JsonCondition.write(json, trace.rootCause().name());

        json.name("outcome").value(Outcome.of(trace.rootCause()).text());

        JsonRationale.write(json, trace.expected(), trace.actual(), trace.hint().orElse(null));

        json.endObject();
    }
}
