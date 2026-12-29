package io.github.libzeal.zeal.report.formatter.text.layout;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.Diff;
import io.github.libzeal.zeal.logic.describe.Description.Negated;
import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import io.github.libzeal.zeal.report.formatter.text.block.Space;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PhraseViewTest {

    private static final List<Integer> NUMBERS = IntStream.rangeClosed(1, 400).boxed().toList();

    private static String render(final Description description, final int maximumLines, final int width) {
        return DescribedValue.of(description).maximumLines(maximumLines).render(Space.of(width)).toString();
    }

    @Test
    void givenPhraseThatFits_whenRender_thenShownWhole() {
        assertEquals(
                "Key 'Frodo' maps to [Sam, Pippin]",
                render(Phrase.of("Key '").value("Frodo").literal("' maps to ").value(List.of("Sam", "Pippin")), 1, 40)
        );
    }

    @Test
    void givenEveryKindOfValue_whenRenderWhole_thenSameAsText() {

        final Diff diff = Diff.between("Frodo", "Fredo").expected();
        final Phrase phrase = Phrase.of("a ")
                .value(null)
                .literal(" b ")
                .value(Map.of("Frodo", "Shire"))
                .literal(" c ")
                .append(new Negated(Description.of(List.of("Sam"))))
                .literal(" d ")
                .append(new Negated(Description.of("Merry")))
                .literal(" e ")
                .append(new Negated(Phrase.of("f ").value(1)))
                .literal(" g ")
                .append(diff)
                .literal("");

        assertEquals(phrase.toString(), render(phrase, 1, 200));
        assertEquals(phrase.toString(), DescribedValue.of(phrase).render(Space.of(200)).toString());
    }

    @Test
    void givenSecret_whenRenderShortened_thenSecretKeptWhole() {

        final Phrase phrase = Phrase.of("a ")
                .append(new Description.Secret())
                .literal(" b ")
                .value(NUMBERS);

        assertTrue(render(phrase, 1, 40).startsWith("a (secret) b [1, 2, "));
    }

    @Test
    void givenNegatedPhrase_whenRender_thenMarkedAsNegated() {
        assertEquals("not[size = 3]", render(new Negated(Phrase.of("size = ").value(3)), 1, 40));
    }

    @Test
    void givenLongList_whenRender_thenListShortenedAndTextAfterItKept() {
        assertEquals(
                """
                        Not found: [1, 2, 3, 4,
                        5, 6, ...] (+394 more),
                        unexpected: [a]""",
                render(Phrase.of("Not found: ").value(NUMBERS).literal(", unexpected: ").value(List.of("a")), 3, 25)
        );
    }

    @Test
    void givenLongMap_whenRender_thenEntriesShortenedAndCounted() {

        final Map<Integer, String> map = new TreeMap<>();

        NUMBERS.forEach(number -> map.put(number, "a"));

        assertEquals("Has {1=a, 2=a, ...} (+398 more) only", render(Phrase.of("Has ").value(map).literal(" only"), 1, 38));
    }

    @Test
    void givenLongText_whenRender_thenTextShortenedAndTextAfterItKept() {
        assertEquals(
                "Name 'aaaaaaaaaa... (+490)' is long",
                render(Phrase.of("Name '").value("a".repeat(500)).literal("' is long"), 1, 35)
        );
    }

    @Test
    void givenNegatedLongText_whenRender_thenCountedAfterMarkers() {
        assertEquals(
                "Is not[aaaaa...] (+495) only",
                render(Phrase.of("Is ").append(new Negated(Description.of("a".repeat(500)))).literal(" only"), 1, 28)
        );
    }

    @Test
    void givenValuesCutWhenCaptured_whenRenderWhole_thenOmittedPartsCounted() {

        final Phrase phrase = Phrase.of("Key ")
                .append(new Description.Text("Frodo", 4, String.class))
                .literal(" maps to ")
                .append(new Description.Sequence(List.of(Description.of("Sam")), 3, List.class))
                .literal(" only");

        assertEquals("Key Frodo... (+4) maps to [Sam, ...] (+3 more) only", render(phrase, 1, 60));
    }

    @Test
    void givenListOfOneLongItem_whenRender_thenStartOfItemShown() {
        assertEquals("Has [aaaaaaaaaaa...] only", render(Phrase.of("Has ").value(List.of("a".repeat(500))).literal(" only"), 1, 25));
    }

    @Test
    void givenMapWithLongFirstEntry_whenRender_thenStartOfKeyAndValueShown() {

        final Phrase longValue = Phrase.of("Has ").value(Map.of("Frodo", "a".repeat(500))).literal(" only");
        final Phrase longKey = Phrase.of("Has ").value(Map.of("a".repeat(500), "Frodo")).literal(" only");

        assertEquals("Has {Frodo=aaaaa...} only", render(longValue, 1, 25));
        assertEquals("Has {aaaaaaa...=...} only", render(longKey, 1, 25));
    }

    @Test
    void givenLongListInList_whenRender_thenStartOfInnerListShown() {
        assertEquals(
                "Has [[1, 2, 3, 4, 5, ..., ...] (+1 more) only",
                render(Phrase.of("Has ").value(List.of(NUMBERS, NUMBERS)).literal(" only"), 1, 45)
        );
    }

    @Test
    void givenEveryKindOfValue_whenValuesShortened_thenShortValuesKeptWhole() {

        final Diff diff = Diff.between("Frodo", "Fredo").expected();
        final Phrase phrase = Phrase.of("a ")
                .value(null)
                .literal(" b ")
                .append(diff)
                .literal(" c ")
                .append(new Negated(Phrase.of("d ").value(1)))
                .literal(" e ")
                .value(NUMBERS);

        assertEquals("a (null) b Frodo c not[d 1] e [1, 2, 3, ...] (+397 more)", render(phrase, 1, 57));
    }

    @Test
    void givenShortAndLongValues_whenRender_thenShortValueKeptWhole() {

        final String rendered = render(Phrase.of("Key ").value("Frodo").literal(" maps to ").value(NUMBERS), 1, 50);

        assertEquals("Key Frodo maps to [1, 2, 3, 4, 5, ...] (+395 more)", rendered);
    }

    @Test
    void givenEmptyList_whenValuesShortened_thenEmptyListShown() {
        assertTrue(render(Phrase.of("Has ").value(List.of()).literal(" not ").value(NUMBERS), 1, 40).startsWith("Has [] not [1"));
    }

    @Test
    void givenNoRoomForAnyValue_whenRender_thenValuesOnlyCounted() {
        assertEquals("Has [...] (+400 more)", render(Phrase.of("Has ").value(NUMBERS), 1, 21));
    }

    @Test
    void givenLiteralTextTooLong_whenRender_thenCutLikeAnyOtherText() {

        final Phrase phrase = Phrase.of("Not all those who wander are lost ").value(List.of("Strider"));

        assertEquals(
                DescribedValue.of(Description.of(phrase.toString())).maximumLines(1).render(Space.of(20)),
                DescribedValue.of(phrase).maximumLines(1).render(Space.of(20))
        );
    }
}
