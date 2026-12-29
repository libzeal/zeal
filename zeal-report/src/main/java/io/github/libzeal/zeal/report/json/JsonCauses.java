package io.github.libzeal.zeal.report.json;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.evaluation.Cause;
import io.github.libzeal.zeal.report.describe.DescriptionText;
import io.github.libzeal.zeal.report.describe.DisplayNames;

import java.util.List;

final class JsonCauses {

    private JsonCauses() {
    }

    static void write(final JsonWriter json, final List<Cause.Trace> traces, final int maximum) {

        final int count = Math.min(traces.size(), maximum);
        final int omitted = traces.size() - count;

        json.name("causes").beginArray();

        for (final Cause.Trace trace : traces.subList(0, count)) {
            write(json, trace);
        }

        json.endArray();

        if (omitted > 0) {
            json.name("omittedCauses").value(omitted);
        }
    }

    private static void write(final JsonWriter json, final Cause.Trace trace) {

        json.beginObject().name("path").beginArray();

        for (final Description name : DisplayNames.ofTrace(trace)) {
            json.value(DescriptionText.of(name));
        }

        json.endArray();

        JsonRationale.write(json, trace.expected(), trace.actual(), trace.hint().orElse(null));

        json.endObject();
    }
}
