package io.github.libzeal.zeal.report.formatter.json;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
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

    private static final String ONE = "{'kind':'value','text':'1','type':'java.lang.Integer'}";

    private static String write(final Description value) {

        final JsonWriter json = new JsonWriter();

        JsonValue.write(json, value);

        return json.toString();
    }

    static Stream<Arguments> values() {

        final Description one = new Description.Text("1", 0, Integer.class);

        return Stream.of(
                Arguments.of(Description.of(null), "{'kind':'null','text':'(null)'}"),
                Arguments.of(new Description.Secret(), "{'kind':'secret','text':'(secret)'}"),
                Arguments.of(Phrase.of("is ").value(1), "{'kind':'phrase','text':'is 1'}"),
                Arguments.of(ConditionName.of("isNull"), "{'kind':'phrase','text':'isNull'}"),
                Arguments.of(Description.of("Frodo"), "{'kind':'value','text':'Frodo','type':'java.lang.String'}"),
                Arguments.of(
                        new Description.Text("Fro", 2, String.class),
                        "{'kind':'value','text':'Fro...','type':'java.lang.String','omitted':{'characters':2}}"
                ),
                Arguments.of(
                        Description.of(new int[] { 1 }),
                        "{'kind':'list','text':'[1]','type':'int[]','elements':[" + ONE + "]}"
                ),
                Arguments.of(
                        new Description.Sequence(List.of(one, new Description.Null()), 3, List.class),
                        "{'kind':'list','text':'[1, (null), ...] (+3 more)','type':'java.util.List',"
                                + "'elements':[" + ONE + ",{'kind':'null','text':'(null)'}],'omitted':{'elements':3}}"
                ),
                Arguments.of(
                        Description.of(new TreeMap<>(Map.of("ring", 1))),
                        "{'kind':'map','text':'{ring=1}','type':'java.util.TreeMap','entries':["
                                + "{'key':{'kind':'value','text':'ring','type':'java.lang.String'},'value':" + ONE + "}]}"
                ),
                Arguments.of(
                        new Description.Map(List.of(), 4, Map.class),
                        "{'kind':'map','text':'{...} (+4 more)','type':'java.util.Map','entries':[],'omitted':{'entries':4}}"
                ),
                Arguments.of(
                        new Description.Negated(one),
                        "{'kind':'not','text':'not[1]','value':" + ONE + "}"
                )
        );
    }

    @ParameterizedTest
    @MethodSource("values")
    void givenDescription_whenWrite_thenStructured(final Description value, final String expected) {
        assertEquals(expected.replace('\'', '"'), write(value));
    }

    @Test
    void givenDiff_whenWrite_thenSameAsAnyOtherValue() {

        final Diff.Pair pair = Diff.between("Frodo Gamgee", "Frodo Baggins");

        assertEquals(write(Description.of("Frodo Gamgee")), write(pair.expected()));
        assertEquals(write(Description.of("Frodo Baggins")), write(pair.actual()));
        assertEquals(write(Description.of("")), write(Diff.between("", "ring").expected()));
        assertEquals(write(Description.of("ring")), write(Diff.between("ring", "ring").actual()));
    }

    @Test
    void givenLongDiff_whenWrite_thenOmittedCharactersAreTotaled() {

        final String same = "Not all those who wander are lost. ".repeat(1_000);
        final Diff diff = Diff.between(same + "a" + same, same + "b" + same).expected();
        final int shown = diff.segments().stream()
                .mapToInt(segment -> segment instanceof final Diff.Captured captured ? captured.text().length() : 0)
                .sum();
        final int omitted = same.length() * 2 + 1 - shown;

        assertTrue(omitted > 0);
        assertTrue(write(diff).endsWith("\"type\":\"java.lang.String\",\"omitted\":{\"characters\":" + omitted + "}}"));
    }
}
