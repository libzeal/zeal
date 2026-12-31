package io.github.libzeal.zeal.report.formatter.json;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JsonWriterTest {

    // -------------------------------------------------------------------------
    // toString
    // -------------------------------------------------------------------------

    @Test
    void givenNestedParts_whenToString_thenSeparatedByCommas() {

        final JsonWriter json = new JsonWriter().beginObject()
                .name("names").beginArray().value("Frodo").value("Sam").endArray()
                .name("empty").beginObject().endObject()
                .name("count").value(-2)
                .name("isRing").value(true)
                .name("rows").beginArray().beginObject().endObject().beginArray().endArray().value(false).endArray()
                .endObject();

        assertEquals(
                "{\"names\":[\"Frodo\",\"Sam\"],\"empty\":{},\"count\":-2,\"isRing\":true,"
                        + "\"rows\":[{},[],false]}",
                json.toString()
        );
    }

    // -------------------------------------------------------------------------
    // value
    // -------------------------------------------------------------------------

    @Test
    void givenTextThatEndsWithSeparator_whenValue_thenStillSeparated() {
        assertEquals(
                "[\"{\",\"[\",\":\",\",\"]",
                new JsonWriter().beginArray().value("{").value("[").value(":").value(",").endArray().toString()
        );
    }

    static Stream<Arguments> texts() {
        return Stream.of(
                Arguments.of("", ""),
                Arguments.of("\"C:\\Shire\"", "\\\"C:\\\\Shire\\\""),
                Arguments.of("a\nb\rc\td", "a\\nb\\rc\\td"),
                Arguments.of("\u0000\u001B[31m\u007F\u009B", "\\u0000\\u001b[31m\\u007f\\u009b"),
                Arguments.of("\u0085\u2028\u2029", "\\u0085\\u2028\\u2029"),
                Arguments.of("\u00c9owyn \uD83D\uDC8D", "\u00c9owyn \uD83D\uDC8D"),
                Arguments.of("\uD83D", "\\ud83d"),
                Arguments.of("\uDC8D\uD83D!", "\\udc8d\\ud83d!")
        );
    }

    @ParameterizedTest
    @MethodSource("texts")
    void givenText_whenValue_thenEscaped(final String text, final String expected) {
        assertEquals("\"" + expected + "\"", new JsonWriter().value(text).toString());
    }
}
