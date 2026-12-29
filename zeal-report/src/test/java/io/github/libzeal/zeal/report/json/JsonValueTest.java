package io.github.libzeal.zeal.report.json;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.Diff;
import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonValueTest {

    private static String write(final Description value) {

        final JsonWriter json = new JsonWriter();

        JsonValue.write(json, value);

        return json.toString();
    }

    static Stream<Arguments> values() {

        final Description one = new Description.Text("1", 0, Integer.class);

        return Stream.of(
                Arguments.of(Description.of(null), "null"),
                Arguments.of(new Description.Secret(), "{'secret':true}"),
                Arguments.of(Description.of("Frodo"), "{'text':'Frodo','type':'java.lang.String'}"),
                Arguments.of(
                        new Description.Text("Fro", 2, String.class),
                        "{'text':'Fro','omitted':2,'type':'java.lang.String'}"
                ),
                Arguments.of(
                        Description.of(new int[] { 1 }),
                        "{'elements':[{'text':'1','type':'java.lang.Integer'}],'type':'int[]'}"
                ),
                Arguments.of(
                        new Description.Sequence(List.of(one, new Description.Null()), 3, List.class),
                        "{'elements':[{'text':'1','type':'java.lang.Integer'},null],'omitted':3,'type':'java.util.List'}"
                ),
                Arguments.of(
                        Description.of(new TreeMap<>(Map.of("ring", 1))),
                        "{'entries':[{'key':{'text':'ring','type':'java.lang.String'},"
                                + "'value':{'text':'1','type':'java.lang.Integer'}}],'type':'java.util.TreeMap'}"
                ),
                Arguments.of(
                        new Description.Map(List.of(), 4, Map.class),
                        "{'entries':[],'omitted':4,'type':'java.util.Map'}"
                ),
                Arguments.of(Phrase.of("is ").value(1), "{'text':'is 1'}"),
                Arguments.of(new Description.Negated(one), "{'not':{'text':'1','type':'java.lang.Integer'}}")
        );
    }

    @ParameterizedTest
    @MethodSource("values")
    void givenDescription_whenWrite_thenStructured(final Description value, final String expected) {
        assertEquals(expected.replace('\'', '"'), write(value));
    }

    @Test
    void givenDiffs_whenWrite_thenSegmentsAreNamedByChange() {

        final Diff.Pair pair = Diff.between("Not all those who wander", "Not all those who wonder are lost");

        assertEquals(
                ("{'text':'Not all those who wander','segments':[{'same':'Not all those who w'},"
                        + "{'updated':'ander'}]}").replace('\'', '"'),
                write(pair.expected())
        );
        assertEquals(
                ("{'text':'Not all those who wonder are lost','segments':[{'same':'Not all those who w'},"
                        + "{'updated':'onder are lost'}]}").replace('\'', '"'),
                write(pair.actual())
        );
    }

    @Test
    void givenDiffWithEmptyText_whenWrite_thenAddedOrRemovedSegment() {
        assertEquals(
                "{\"text\":\"ring\",\"segments\":[{\"removed\":\"ring\"}]}",
                write(Diff.between("ring", "").expected())
        );
        assertEquals(
                "{\"text\":\"ring\",\"segments\":[{\"added\":\"ring\"}]}",
                write(Diff.between("", "ring").actual())
        );
    }

    @Test
    void givenLongDiff_whenWrite_thenOmittedTextIsCounted() {

        final String same = "Not all those who wander are lost. ".repeat(1_000);

        assertTrue(write(Diff.between(same + "a", same + "b").expected()).matches(".*\\{\"omitted\":\\d+}.*"));
    }

    @Test
    void givenDiffWithoutChanges_whenWrite_thenOnlyText() {
        assertEquals("{\"text\":\"ring\"}", write(Diff.between("ring", "ring").expected()));
        assertEquals("{\"text\":\"\"}", write(Diff.between("", "").expected()));
    }
}
