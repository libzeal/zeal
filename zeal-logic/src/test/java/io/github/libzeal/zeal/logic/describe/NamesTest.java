package io.github.libzeal.zeal.logic.describe;

import io.github.libzeal.zeal.logic.describe.Description.Phrase;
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

class NamesTest {

    @Test
    void givenMethodOnly_whenOf_thenMethodReturned() {
        assertEquals("isNull", Names.of("isNull").text());
    }

    @Test
    void givenOneArgument_whenOf_thenArgumentInBrackets() {
        assertEquals("isEqualTo[5]", Names.of("isEqualTo", 5).text());
    }

    @Test
    void givenTwoArguments_whenOf_thenArgumentsJoinedInBrackets() {
        assertEquals("hasAtIndex[foo, 2]", Names.of("hasAtIndex", "foo", 2).text());
    }

    @Test
    void givenNullArgument_whenOf_thenNullDescribed() {
        assertEquals("isEqualTo[(null)]", Names.of("isEqualTo", null).text());
    }

    @Test
    void givenNullArguments_whenOf_thenEachNullDescribed() {
        assertEquals("hasAtIndex[(null), (null)]", Names.of("hasAtIndex", null, null).text());
    }

    @Test
    void givenCollectionArgument_whenOf_thenElementsDescribed() {
        assertEquals("includesAll[[a, b]]", Names.of("includesAll", List.of("a", "b")).text());
    }

    @Test
    void givenLongArgument_whenOf_thenArgumentDescribedInFull() {

        final String argument = "x".repeat(10_000);

        assertEquals("isEqualTo[" + argument + "]", Names.of("isEqualTo", argument).text());
    }

    @Test
    void givenNullMethod_whenOf_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Names.of(null));
    }

    @Test
    void givenNullMethodAndArgument_whenOf_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Names.of(null, 5));
    }

    @Test
    void givenNullMethodAndArguments_whenOf_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Names.of(null, 5, 6));
    }

    @Test
    void givenArguments_whenOf_thenArgumentsKeptAsValues() {
        assertEquals(
                Phrase.of("hasAtIndex[").value("Frodo").literal(", ").value(2).literal("]"),
                Names.of("hasAtIndex", "Frodo", 2)
        );
    }

    @Test
    void givenValue_whenOfValue_thenLabelThenValue() {

        final Phrase name = Names.ofValue("Hobbit value", "Frodo");

        assertEquals(Phrase.of("Hobbit value: ").value("Frodo"), name);
        assertEquals("Hobbit value: Frodo", name.text());
    }

    @Test
    void givenNullLabel_whenOfValue_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Names.ofValue(null, "Frodo"));
    }

    // ------------------------------------------------------------------------
    // Limits on the values in names
    // ------------------------------------------------------------------------

    private static String described(final Object value) {

        final String name = Names.ofValue("Value", value).text();

        return name.substring("Value: ".length());
    }

    @Test
    void givenNull_whenOfValue_thenNullPlaceholderReturned() {
        assertEquals("(null)", described(null));
    }

    @Test
    void givenShortValue_whenOfValue_thenUnchanged() {
        assertEquals("OPEN", described("OPEN"));
    }

    @Test
    void givenNewlinesAndTabs_whenOfValue_thenKeptForFormattersToEscape() {
        assertEquals("a\nb\r\nc\td", described("a\nb\r\nc\td"));
    }

    @Test
    void givenLongRecordLikeValue_whenOfValue_thenDescribedInFull() {

        final String value = "Order[id=2, status=OPEN, customer=Customer[name=Alice Smith, email=alice@example.com]]";

        assertEquals(value, described(value));
    }

    @Test
    void givenVeryLongValue_whenOfValue_thenCappedWithEllipsis() {

        final String result = described("y".repeat(20_000));

        assertEquals(10_003, result.length());
        assertTrue(result.endsWith("y..."));
    }

    @Test
    void givenLargeCollection_whenOfValue_thenFirstElementsAndRemainderCounted() {
        assertEquals(
                IntStream.rangeClosed(1, 25).boxed().toList().toString().replace("]", ", ...] (+25 more)"),
                described(IntStream.rangeClosed(1, 50).boxed().toList())
        );
    }

    @Test
    void givenCollection_whenOfValue_thenOnlyFirstElementsRead() {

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

        assertTrue(described(list).endsWith("(+25 more)"));
    }

    @Test
    void givenMap_whenOfValue_thenEntriesDescribed() {

        final java.util.Map<String, Object> map = new java.util.LinkedHashMap<>();

        map.put("Frodo", "Shire");
        map.put("Sam", new int[]{1, 2});

        assertEquals("{Frodo=Shire, Sam=[1, 2]}", described(map));
    }

    @Test
    void givenLargeMap_whenOfValue_thenFirstEntriesAndRemainderCounted() {

        final java.util.Map<Integer, Integer> map = new java.util.LinkedHashMap<>();

        for (int i = 0; i < 30; i++) {
            map.put(i, i);
        }

        assertTrue(described(map).startsWith("{0=0, 1=1, "));
        assertTrue(described(map).endsWith("24=24, ...} (+5 more)"));
    }

    @Test
    void givenLargePrimitiveArray_whenOfValue_thenRemainderCounted() {
        assertEquals(
                "[" + "0, ".repeat(25) + "...] (+75 more)",
                described(new int[100])
        );
    }

    @Test
    void givenNestedArray_whenOfValue_thenNestedElementsShown() {
        assertEquals("[[1], [2, 3]]", described(new int[][]{{1}, {2, 3}}));
    }

    @Test
    void givenLongArrayElements_whenOfValue_thenElementsDescribedInFull() {

        final String element = "z".repeat(80);

        assertEquals("[" + element + ", b]", described(new String[]{element, "b"}));
    }

    @Test
    void givenManyVeryLongArrayElements_whenOfValue_thenCappedWithEllipsisAndUndescribedCounted() {

        final String[] elements = IntStream.range(0, 25).mapToObj(i -> "x".repeat(1_000)).toArray(String[]::new);
        final String result = described(elements);

        // Elements are only described until the text reaches the maximum
        // length, which takes 10 of them
        assertEquals(10_000 + "... (+15 more)".length(), result.length());
        assertTrue(result.endsWith("x... (+15 more)"));
    }

    @Test
    void givenArrayContainingItself_whenOfValue_thenDoesNotRecurseIndefinitely() {

        final Object[] array = new Object[1];
        array[0] = array;

        assertDoesNotThrow(() -> described(array));
    }

    @Test
    void givenEmptyList_whenOfValue_thenEmptyBrackets() {
        assertEquals("[]", described(List.of()));
    }

    @Test
    void givenShortList_whenOfValue_thenAllElementsShown() {
        assertEquals("[OPEN, (null)]", described(Arrays.asList("OPEN", null)));
    }

    @Test
    void givenTwentyFiveElements_whenOfValue_thenAllElementsShown() {

        final List<Integer> elements = IntStream.rangeClosed(1, 25).boxed().toList();

        assertEquals(elements.toString(), described(elements));
    }

    @Test
    void givenMoreThanTwentyFiveElements_whenOfValue_thenRemainderCounted() {

        final String first = IntStream.rangeClosed(1, 25).mapToObj(String::valueOf).collect(Collectors.joining(", "));

        assertEquals(
                "[" + first + ", ...] (+25 more)",
                described(IntStream.rangeClosed(1, 50).boxed().toList())
        );
    }

    @Test
    void givenLongElements_whenOfValue_thenElementsDescribedInFull() {
        assertEquals(
                "[" + "z".repeat(80) + ", b]",
                described(List.of("z".repeat(80), "b"))
        );
    }

    @Test
    void givenNestedList_whenOfValue_thenNestedListNotIterated() {
        assertEquals("[[1, 2], [3]]", described(List.of(List.of(1, 2), List.of(3))));
    }

    @Test
    void givenObjectArray_whenOfValue_thenElementsShown() {
        assertEquals("[a, (null)]", described(new String[]{"a", null}));
    }

    @Test
    void givenPrimitiveArrays_whenOfValue_thenElementsShown() {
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
    void givenHugeCollectionsMapsAndArraysAtMaximumDepth_whenOfValue_thenOnlyCounted() {

        final Object nested = List.of(List.of(List.of(new DescriptionTest.HugeCollection(), Map.of(1, 2), new int[3], List.of())));

        assertEquals("[[[[...] (+2147483647 more), {...} (+1 more), [...] (+3 more), []]]]", described(nested));
    }

    @Test
    void givenNestedValuesWithLongElements_whenOfValue_thenEachLevelStopsAtMaximumLength() {

        final List<Object> inner = Collections.nCopies(25, "z".repeat(CaptureLimits.MAX_LENGTH));
        final List<Object> middle = Collections.nCopies(25, inner);
        final List<Object> outer = Collections.nCopies(25, middle);

        // Each level describes a single element, which is as long as the text
        // can be, rather than all 25
        assertEquals("[[[" + "z".repeat(CaptureLimits.MAX_LENGTH - 3) + "...", described(outer).substring(0, CaptureLimits.MAX_LENGTH + 3));
        assertTrue(described(outer).endsWith(" (+24 more)"));
    }
}
