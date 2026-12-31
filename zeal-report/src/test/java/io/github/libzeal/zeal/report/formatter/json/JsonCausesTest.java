package io.github.libzeal.zeal.report.formatter.json;

import io.github.libzeal.zeal.logic.evaluation.Cause;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.github.libzeal.zeal.report.test.FormatFixtures.traceOf;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonCausesTest {

    private static final Cause.Trace TRACE = traceOf("OPEN", "CLOSED", "Speak, friend", "Moria", "door");

    private static String write(final List<Cause.Trace> traces, final int maximum) {

        final JsonWriter json = new JsonWriter();

        json.beginObject();
        JsonCauses.write(json, traces, maximum);
        json.endObject();

        return json.toString().replace('"', '\'');
    }

    @Test
    void givenTrace_whenWrite_thenPathOutcomeAndValues() {

        final String json = write(List.of(TRACE), 1);

        assertTrue(json.startsWith("{'causes':[{'path':['Moria','door'],"), json);
        assertTrue(json.contains("'outcome':'failed','expected':{"), json);
        assertTrue(json.endsWith("'hint':'Speak, friend'}]}"), json);
    }

    @Test
    void givenNoTraces_whenWrite_thenEmptyArray() {
        assertEquals("{'causes':[]}", write(List.of(), 1));
    }

    @Test
    void givenMoreTracesThanMaximum_whenWrite_thenRestCounted() {
        assertEquals("{'causes':[],'omitted':{'causes':2}}", write(List.of(TRACE, TRACE), 0));
    }
}
