package io.github.libzeal.zeal.report.formatter.json;

import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JsonOmittedTest {

    private final JsonWriter json = new JsonWriter();

    @Test
    void givenCount_whenWrite_thenCountUnderName() {

        JsonOmitted.write(json, "causes", 3);

        assertEquals("\"omitted\":{\"causes\":3}", json.toString());
    }

    @Test
    void givenZero_whenWrite_thenNothingWritten() {

        JsonOmitted.write(json, "causes", 0);

        assertEquals("", json.toString());
    }

    @Test
    void givenSeveralCounts_whenWrite_thenAllInOneObject() {

        final Map<String, Integer> counts = new LinkedHashMap<>();

        counts.put("levels", 1);
        counts.put("children", 2);
        JsonOmitted.write(json, counts);

        assertEquals("\"omitted\":{\"levels\":1,\"children\":2}", json.toString());
    }

    @Test
    void givenNoCounts_whenWrite_thenNothingWritten() {

        JsonOmitted.write(json, Map.of());

        assertEquals("", json.toString());
    }
}
