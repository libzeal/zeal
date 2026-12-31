package io.github.libzeal.zeal.report.formatter.json;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JsonConditionTest {

    private static String write(final Description name) {

        final JsonWriter json = new JsonWriter();

        JsonCondition.write(json, name);

        return json.toString().replace('"', '\'');
    }

    @Test
    void givenConditionName_whenWrite_thenConditionAndArguments() {
        assertEquals(
                "'condition':'includes','arguments':[{'kind':'value','text':'Frodo','type':'java.lang.String'}]",
                write(ConditionName.of("includes", "Frodo"))
        );
    }

    @Test
    void givenOtherName_whenWrite_thenNothingWritten() {
        assertEquals("", write(Phrase.of("Fellowship")));
    }
}
