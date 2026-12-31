package io.github.libzeal.zeal.logic.describe;

import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import io.github.libzeal.zeal.logic.describe.Description.Phrase.Literal;
import io.github.libzeal.zeal.logic.describe.Description.Phrase.Value;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PhraseTest {

    // -------------------------------------------------------------------------
    // toString
    // -------------------------------------------------------------------------

    @Test
    void givenLiteralsAndValues_whenToString_thenFragmentsJoined() {
        assertEquals(
                "Key 'Frodo' maps to [Sam, Pippin]",
                Phrase.of("Key '").value("Frodo").literal("' maps to ").value(List.of("Sam", "Pippin")).toString()
        );
    }

    @Test
    void givenNullValue_whenToString_thenNullShown() {
        assertEquals("(null) found", Phrase.ofValue(null).literal(" found").toString());
        assertEquals("found (null)", Phrase.of("found ").value(null).toString());
    }

    @Test
    void givenValueChangedAfterwards_whenToString_thenValueAtCaptureShown() {

        final List<String> hobbits = new ArrayList<>(List.of("Frodo"));
        final Phrase phrase = Phrase.of("Found ").value(hobbits);

        hobbits.add("Sam");

        assertEquals("Found [Frodo]", phrase.toString());
    }

    // -------------------------------------------------------------------------
    // fragments
    // -------------------------------------------------------------------------

    @Test
    void givenLiteralsAndValues_whenFragments_thenKeptApart() {
        assertEquals(
                List.of(new Literal("Key "), new Value(Description.of("Frodo"))),
                Phrase.of("Key ").value("Frodo").fragments()
        );
    }

    // -------------------------------------------------------------------------
    // literal and value
    // -------------------------------------------------------------------------

    @Test
    void givenPhrase_whenAdd_thenOriginalUnchanged() {

        final Phrase phrase = Phrase.of("Frodo");

        phrase.literal(" and ").value("Sam");

        assertEquals("Frodo", phrase.toString());
    }

    // -------------------------------------------------------------------------
    // append
    // -------------------------------------------------------------------------

    @Test
    void givenPhrase_whenAppend_thenFragmentsAdded() {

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
    void givenManyElementsDescribedInFull_whenAppend_thenAllElementsKept() {

        final Description full = Description.of(IntStream.range(0, 100).boxed().toList());

        assertEquals(new Phrase(List.of(new Phrase.Value(full))), new Phrase(List.of()).append(full));
    }

    // -------------------------------------------------------------------------
    // of
    // -------------------------------------------------------------------------

    @Test
    void givenNulls_whenCreate_thenExceptionThrown() {

        final Phrase phrase = Phrase.of("Frodo");

        assertThrows(NullPointerException.class, () -> Phrase.of(null));
        assertThrows(NullPointerException.class, () -> phrase.literal(null));
        assertThrows(NullPointerException.class, () -> phrase.append(null));
        assertThrows(NullPointerException.class, () -> new Value(null));
    }

    // -------------------------------------------------------------------------
    // value
    // -------------------------------------------------------------------------

    @Test
    void givenManyElements_whenValue_thenSummarized() {

        final List<Integer> many = IntStream.range(0, 100).boxed().toList();
        final Description summary = Description.summaryOf(many);

        assertEquals(Phrase.of("").append(summary), Phrase.of("").value(many));
        assertEquals(new Phrase(List.of(new Phrase.Value(summary))), Phrase.ofValue(many));
    }

    // -------------------------------------------------------------------------
    // labeled
    // -------------------------------------------------------------------------

    @Test
    void givenValue_whenLabeled_thenLabelThenValue() {

        final Phrase name = Phrase.labeled("Hobbit value", "Frodo");

        assertEquals(Phrase.of("Hobbit value: ").value("Frodo"), name);
        assertEquals("Hobbit value: Frodo", name.toString());
    }

    @Test
    void givenNullLabel_whenLabeled_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Phrase.labeled(null, "Frodo"));
    }

    private static String described(final Object value) {

        final String name = Phrase.labeled("Value", value).toString();

        return name.substring("Value: ".length());
    }

    @Test
    void givenNull_whenLabeled_thenNullPlaceholderReturned() {
        assertEquals("(null)", described(null));
    }

    @Test
    void givenShortValue_whenLabeled_thenUnchanged() {
        assertEquals("OPEN", described("OPEN"));
    }

    @Test
    void givenNewlinesAndTabs_whenLabeled_thenKeptForFormattersToEscape() {
        assertEquals("a\nb\r\nc\td", described("a\nb\r\nc\td"));
    }

    @Test
    void givenLongRecordLikeValue_whenLabeled_thenDescribedInFull() {

        final String value = "Order[id=2, status=OPEN, customer=Customer[name=Alice Smith, email=alice@example.com]]";

        assertEquals(value, described(value));
    }

    @Test
    void givenVeryLongValue_whenLabeled_thenCappedWithEllipsis() {

        final String result = described("y".repeat(20_000));

        assertEquals(10_003, result.length());
        assertTrue(result.endsWith("y..."));
    }

    @Test
    void givenLargeCollection_whenLabeled_thenOnlyFirstElementsDescribed() {
        assertEquals(
                IntStream.rangeClosed(1, 25).boxed().toList().toString().replace("]", ", ...]"),
                described(IntStream.rangeClosed(1, 50).boxed().toList())
        );
    }

    @Test
    void givenCollection_whenLabeled_thenOnlyFirstElementsRead() {

        final List<Integer> list = new ArrayList<>(IntStream.rangeClosed(1, 50).boxed().toList()) {
            @Override
            public String toString() {
                throw new UnsupportedOperationException("The whole collection should not be described");
            }

            @Override
            public Iterator<Integer> iterator() {

                final Iterator<Integer> elements = super.iterator();

                return new Iterator<>() {

                    private int read = 0;

                    @Override
                    public boolean hasNext() {
                        return elements.hasNext();
                    }

                    @Override
                    public Integer next() {
                        assertTrue(++read <= 25, "Only the first elements should be read");
                        return elements.next();
                    }
                };
            }
        };

        assertTrue(described(list).endsWith("25, ...]"));
    }

    @Test
    void givenMap_whenLabeled_thenEntriesDescribed() {

        final java.util.Map<String, Object> map = new java.util.LinkedHashMap<>();

        map.put("Frodo", "Shire");
        map.put("Sam", new int[]{1, 2});

        assertEquals("{Frodo=Shire, Sam=[1, 2]}", described(map));
    }

    @Test
    void givenLargeMap_whenLabeled_thenOnlyFirstEntriesDescribed() {

        final java.util.Map<Integer, Integer> map = new java.util.LinkedHashMap<>();

        for (int i = 0; i < 30; i++) {
            map.put(i, i);
        }

        assertTrue(described(map).startsWith("{0=0, 1=1, "));
        assertTrue(described(map).endsWith("24=24, ...}"));
    }

    @Test
    void givenLargePrimitiveArray_whenLabeled_thenOnlyFirstElementsDescribed() {
        assertEquals(
                "[" + "0, ".repeat(25) + "...]",
                described(new int[100])
        );
    }

    @Test
    void givenNestedArray_whenLabeled_thenNestedElementsShown() {
        assertEquals("[[1], [2, 3]]", described(new int[][]{{1}, {2, 3}}));
    }

    @Test
    void givenLongArrayElements_whenLabeled_thenElementsDescribedInFull() {

        final String element = "z".repeat(80);

        assertEquals("[" + element + ", b]", described(new String[]{element, "b"}));
    }

    @Test
    void givenManyVeryLongArrayElements_whenLabeled_thenDescribedUntilMaximumLength() {

        final String[] elements = IntStream.range(0, 25).mapToObj(i -> "x".repeat(1_000)).toArray(String[]::new);
        final String result = described(elements);

        // Elements are only described until the text reaches the maximum
        // length, which takes 10 of them
        assertEquals(("x".repeat(1_000) + ", ").repeat(10), result.substring(1, result.length() - "...]".length()));
        assertTrue(result.endsWith(", ...]"));
    }

    @Test
    void givenArrayContainingItself_whenLabeled_thenDoesNotRecurseIndefinitely() {

        final Object[] array = new Object[1];
        array[0] = array;

        assertDoesNotThrow(() -> described(array));
    }

    @Test
    void givenEmptyList_whenLabeled_thenEmptyBrackets() {
        assertEquals("[]", described(List.of()));
    }

    @Test
    void givenShortList_whenLabeled_thenAllElementsShown() {
        assertEquals("[OPEN, (null)]", described(Arrays.asList("OPEN", null)));
    }

    @Test
    void givenTwentyFiveElements_whenLabeled_thenAllElementsShown() {

        final List<Integer> elements = IntStream.rangeClosed(1, 25).boxed().toList();

        assertEquals(elements.toString(), described(elements));
    }

    @Test
    void givenMoreThanTwentyFiveElements_whenLabeled_thenOnlyFirstElementsDescribed() {

        final String first = IntStream.rangeClosed(1, 25).mapToObj(String::valueOf).collect(Collectors.joining(", "));

        assertEquals(
                "[" + first + ", ...]",
                described(IntStream.rangeClosed(1, 50).boxed().toList())
        );
    }

    @Test
    void givenLongElements_whenLabeled_thenElementsDescribedInFull() {
        assertEquals(
                "[" + "z".repeat(80) + ", b]",
                described(List.of("z".repeat(80), "b"))
        );
    }

    @Test
    void givenNestedList_whenLabeled_thenNestedListNotIterated() {
        assertEquals("[[1, 2], [3]]", described(List.of(List.of(1, 2), List.of(3))));
    }

    @Test
    void givenObjectArray_whenLabeled_thenElementsShown() {
        assertEquals("[a, (null)]", described(new String[]{"a", null}));
    }

    @Test
    void givenPrimitiveArrays_whenLabeled_thenElementsShown() {
        assertEquals("[1, 2]", described(new int[]{1, 2}));
        assertEquals("[1, 2]", described(new long[]{1, 2}));
        assertEquals("[1.5]", described(new double[]{1.5}));
        assertEquals("[1.5]", described(new float[]{1.5f}));
        assertEquals("[1]", described(new short[]{1}));
        assertEquals("[1]", described(new byte[]{1}));
        assertEquals("[a]", described(new char[]{'a'}));
        assertEquals("[true]", described(new boolean[]{true}));
    }

    @Test
    void givenHugeCollectionsMapsAndArraysAtMaximumDepth_whenLabeled_thenElementsLeftOut() {

        final Object nested = List.of(List.of(List.of(new DescriptionTest.HugeCollection(), Map.of(1, 2), new int[3], List.of())));

        assertEquals("[[[[...], {...}, [...], []]]]", described(nested));
    }

    @Test
    void givenNestedValuesWithLongElements_whenLabeled_thenEachLevelStopsAtMaximumLength() {

        final List<Object> inner = Collections.nCopies(25, "z".repeat(CaptureLimits.MAX_LENGTH));
        final List<Object> middle = Collections.nCopies(25, inner);
        final List<Object> outer = Collections.nCopies(25, middle);

        // Each level describes a single element, which is as long as the text
        // can be, rather than all 25
        assertEquals("[[[" + "z".repeat(CaptureLimits.MAX_LENGTH) + ", ...], ...], ...]", described(outer));
    }

    // -------------------------------------------------------------------------
    // masked
    // -------------------------------------------------------------------------

    @Test
    void givenValueAtStart_whenMasked_thenHidden() {
        assertEquals("(secret) is a friend", Phrase.ofValue("mellon").literal(" is a friend").masked().toString());
    }

    @Test
    void givenOnlyLiterals_whenMasked_thenUnchanged() {
        assertEquals(Phrase.of("Speak, ").literal("friend"), Phrase.of("Speak, ").literal("friend").masked());
    }
}
