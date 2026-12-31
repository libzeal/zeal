package io.github.libzeal.zeal.report.formatter.json;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JsonRationaleTest {

    private static final String VALUES =
            "'expected':{'kind':'phrase','text':'open'},'actual':{'kind':'phrase','text':'closed'}";

    private static String write(final Description hint) {

        final JsonWriter json = new JsonWriter();

        JsonRationale.write(json, Phrase.of("open"), Phrase.of("closed"), hint);

        return json.toString().replace('"', '\'');
    }

    @Test
    void givenHint_whenWrite_thenHintAfterValues() {
        assertEquals(VALUES + ",'hint':'Speak, friend'", write(Phrase.of("Speak, friend")));
    }

    @Test
    void givenNoHint_whenWrite_thenHintLeftOut() {
        assertEquals(VALUES, write(null));
    }
}
