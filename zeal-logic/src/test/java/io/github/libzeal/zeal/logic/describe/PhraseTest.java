package io.github.libzeal.zeal.logic.describe;

import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import io.github.libzeal.zeal.logic.describe.Description.Phrase.Literal;
import io.github.libzeal.zeal.logic.describe.Description.Phrase.Value;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PhraseTest {

    @Test
    void givenLiteralsAndValues_whenText_thenPartsJoined() {
        assertEquals(
                "Key 'Frodo' maps to [Sam, Pippin]",
                Phrase.of("Key '").value("Frodo").literal("' maps to ").value(List.of("Sam", "Pippin")).toString()
        );
    }

    @Test
    void givenNullValue_whenText_thenNullShown() {
        assertEquals("(null) found", Phrase.ofValue(null).literal(" found").toString());
        assertEquals("found (null)", Phrase.of("found ").value(null).toString());
    }

    @Test
    void givenLiteralsAndValues_whenParts_thenKeptApart() {
        assertEquals(
                List.of(new Literal("Key "), new Value(Description.of("Frodo"))),
                Phrase.of("Key ").value("Frodo").fragments()
        );
    }

    @Test
    void givenPhrase_whenAdd_thenOriginalUnchanged() {

        final Phrase phrase = Phrase.of("Frodo");

        phrase.literal(" and ").value("Sam");

        assertEquals("Frodo", phrase.toString());
    }

    @Test
    void givenValueChangedAfterwards_whenText_thenValueAtCaptureShown() {

        final List<String> hobbits = new ArrayList<>(List.of("Frodo"));
        final Phrase phrase = Phrase.of("Found ").value(hobbits);

        hobbits.add("Sam");

        assertEquals("Found [Frodo]", phrase.toString());
    }

    @Test
    void givenPhrase_whenAppend_thenPartsAdded() {

        final Phrase entry = Phrase.of("entry[").value("Frodo").literal("]");

        assertEquals(
                Phrase.of("Includes ").literal("entry[").value("Frodo").literal("]"),
                Phrase.of("Includes ").append(entry)
        );
    }

    @Test
    void givenOtherDescription_whenAppend_thenAddedAsValue() {

        final Description description = Description.of(List.of("Frodo"));

        assertEquals(
                List.of(new Literal("Includes "), new Value(description)),
                Phrase.of("Includes ").append(description).fragments()
        );
    }

    @Test
    void givenNulls_whenCreate_thenExceptionThrown() {

        final Phrase phrase = Phrase.of("Frodo");

        assertThrows(NullPointerException.class, () -> Phrase.of(null));
        assertThrows(NullPointerException.class, () -> phrase.literal(null));
        assertThrows(NullPointerException.class, () -> phrase.append(null));
        assertThrows(NullPointerException.class, () -> new Value(null));
    }

    @Test
    void givenManyElements_whenValue_thenSummarized() {

        final List<Integer> many = IntStream.range(0, 100).boxed().toList();
        final Description summary = Description.summaryOf(many);

        assertEquals(Phrase.of("").append(summary), Phrase.of("").value(many));
        assertEquals(new Phrase(List.of(new Phrase.Value(summary))), Phrase.ofValue(many));
    }

    @Test
    void givenManyElementsDescribedInFull_whenAppend_thenAllElementsKept() {

        final Description full = Description.of(IntStream.range(0, 100).boxed().toList());

        assertEquals(new Phrase(List.of(new Phrase.Value(full))), new Phrase(List.of()).append(full));
    }
}
