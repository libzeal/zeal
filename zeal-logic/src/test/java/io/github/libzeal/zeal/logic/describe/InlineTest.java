package io.github.libzeal.zeal.logic.describe;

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

class InlineTest {

    // ------------------------------------------------------------------------
    // Inline#inline and Inline#quote
    // ------------------------------------------------------------------------

    @Test
    void givenValue_whenQuote_thenDescribedInQuotes() {
        assertEquals("'OPEN'", Inline.quote("OPEN"));
    }

    @Test
    void givenNull_whenAbbreviate_thenNullPlaceholderReturned() {
        assertEquals("(null)", Inline.inline(null));
    }

    @Test
    void givenShortValue_whenAbbreviate_thenUnchanged() {
        assertEquals("OPEN", Inline.inline("OPEN"));
    }

    @Test
    void givenNewlinesAndTabs_whenAbbreviate_thenKeptForFormattersToEscape() {
        assertEquals("a\nb\r\nc\td", Inline.inline("a\nb\r\nc\td"));
    }

    @Test
    void givenLongRecordLikeValue_whenAbbreviate_thenDescribedInFull() {

        final String value = "Order[id=2, status=OPEN, customer=Customer[name=Alice Smith, email=alice@example.com]]";

        assertEquals(value, Inline.inline(value));
    }

    @Test
    void givenVeryLongValue_whenAbbreviate_thenCappedWithEllipsis() {

        final String result = Inline.inline("y".repeat(20_000));

        assertEquals(10_003, result.length());
        assertTrue(result.endsWith("y..."));
    }

    @Test
    void givenLargeCollection_whenAbbreviate_thenFirstElementsAndRemainderCounted() {
        assertEquals(
                IntStream.rangeClosed(1, 25).boxed().toList().toString().replace("]", ", ...] (+25 more)"),
                Inline.inline(IntStream.rangeClosed(1, 50).boxed().toList())
        );
    }

    @Test
    void givenCollection_whenAbbreviate_thenOnlyFirstElementsRead() {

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

        assertTrue(Inline.inline(list).endsWith("(+25 more)"));
    }

    @Test
    void givenMap_whenAbbreviate_thenEntriesDescribed() {

        final java.util.Map<String, Object> map = new java.util.LinkedHashMap<>();

        map.put("Frodo", "Shire");
        map.put("Sam", new int[]{1, 2});

        assertEquals("{Frodo=Shire, Sam=[1, 2]}", Inline.inline(map));
    }

    @Test
    void givenLargeMap_whenAbbreviate_thenFirstEntriesAndRemainderCounted() {

        final java.util.Map<Integer, Integer> map = new java.util.LinkedHashMap<>();

        for (int i = 0; i < 30; i++) {
            map.put(i, i);
        }

        assertTrue(Inline.inline(map).startsWith("{0=0, 1=1, "));
        assertTrue(Inline.inline(map).endsWith("24=24, ...} (+5 more)"));
    }

    @Test
    void givenLargePrimitiveArray_whenAbbreviate_thenRemainderCounted() {
        assertEquals(
                "[" + "0, ".repeat(25) + "...] (+75 more)",
                Inline.inline(new int[100])
        );
    }

    @Test
    void givenNestedArray_whenAbbreviate_thenNestedElementsShown() {
        assertEquals("[[1], [2, 3]]", Inline.inline(new int[][]{{1}, {2, 3}}));
    }

    @Test
    void givenLongArrayElements_whenAbbreviate_thenElementsDescribedInFull() {

        final String element = "z".repeat(80);

        assertEquals("[" + element + ", b]", Inline.inline(new String[]{element, "b"}));
    }

    @Test
    void givenManyVeryLongArrayElements_whenAbbreviate_thenCappedWithEllipsisAndUndescribedCounted() {

        final String[] elements = IntStream.range(0, 25).mapToObj(i -> "x".repeat(1_000)).toArray(String[]::new);
        final String result = Inline.inline(elements);

        // Elements are only described until the text reaches the maximum
        // length, which takes 10 of them
        assertEquals(10_000 + "... (+15 more)".length(), result.length());
        assertTrue(result.endsWith("x... (+15 more)"));
    }

    @Test
    void givenArrayContainingItself_whenAbbreviate_thenDoesNotRecurseIndefinitely() {

        final Object[] array = new Object[1];
        array[0] = array;

        assertDoesNotThrow(() -> Inline.inline(array));
    }


    // ------------------------------------------------------------------------
    // Inline#inlineElements
    // ------------------------------------------------------------------------

    @Test
    void givenEmptyList_whenAbbreviate_thenEmptyBrackets() {
        assertEquals("[]", Inline.inlineElements(List.of()));
    }

    @Test
    void givenShortList_whenAbbreviate_thenAllElementsShown() {
        assertEquals("[OPEN, (null)]", Inline.inlineElements(Arrays.asList("OPEN", null)));
    }

    @Test
    void givenTwentyFiveElements_whenAbbreviate_thenAllElementsShown() {

        final List<Integer> elements = IntStream.rangeClosed(1, 25).boxed().toList();

        assertEquals(elements.toString(), Inline.inlineElements(elements));
    }

    @Test
    void givenMoreThanTwentyFiveElements_whenAbbreviate_thenRemainderCounted() {

        final String first = IntStream.rangeClosed(1, 25).mapToObj(String::valueOf).collect(Collectors.joining(", "));

        assertEquals(
                "[" + first + ", ...] (+25 more)",
                Inline.inlineElements(IntStream.rangeClosed(1, 50).boxed().toList())
        );
    }

    @Test
    void givenLongElements_whenAbbreviate_thenElementsDescribedInFull() {
        assertEquals(
                "[" + "z".repeat(80) + ", b]",
                Inline.inlineElements(List.of("z".repeat(80), "b"))
        );
    }

    @Test
    void givenNestedList_whenAbbreviate_thenNestedListNotIterated() {
        assertEquals("[[1, 2], [3]]", Inline.inlineElements(List.of(List.of(1, 2), List.of(3))));
    }

    // ------------------------------------------------------------------------
    // Inline#inline (arrays)
    // ------------------------------------------------------------------------

    @Test
    void givenObjectArray_whenAbbreviate_thenElementsShown() {
        assertEquals("[a, (null)]", Inline.inline(new String[]{"a", null}));
    }

    @Test
    void givenPrimitiveArrays_whenAbbreviate_thenElementsShown() {
        assertEquals("[1, 2]", Inline.inline(new int[]{1, 2}));
        assertEquals("[1, 2]", Inline.inline(new long[]{1, 2}));
        assertEquals("[1.5]", Inline.inline(new double[]{1.5}));
        assertEquals("[1.5]", Inline.inline(new float[]{1.5f}));
        assertEquals("[1]", Inline.inline(new short[]{1}));
        assertEquals("[1]", Inline.inline(new byte[]{1}));
        assertEquals("[a]", Inline.inline(new char[]{'a'}));
        assertEquals("[true]", Inline.inline(new boolean[]{true}));
    }

    // ------------------------------------------------------------------------
    // Inline#inlineEntry
    // ------------------------------------------------------------------------

    @Test
    void givenKeyAndValue_whenInlineEntry_thenEntryShown() {
        assertEquals("entry[a=1]", Inline.inlineEntry("a", 1));
    }

    @Test
    void givenNullKeyAndValue_whenInlineEntry_thenNullPlaceholdersShown() {
        assertEquals("entry[(null)=(null)]", Inline.inlineEntry(null, null));
    }

    @Test
    void givenLongValue_whenInlineEntry_thenValueDescribedInFull() {
        assertEquals("entry[a=" + "x".repeat(80) + "]", Inline.inlineEntry("a", "x".repeat(80)));
    }

    @Test
    void givenHugeCollectionsMapsAndArraysAtMaximumDepth_whenInline_thenOnlyCounted() {

        final Object nested = List.of(List.of(List.of(new DescriptionTest.HugeCollection(), Map.of(1, 2), new int[3], List.of())));

        assertEquals("[[[[...] (+2147483647 more), {...} (+1 more), [...] (+3 more), []]]]", Inline.inline(nested));
    }

    @Test
    void givenNestedValuesWithLongElements_whenInline_thenEachLevelStopsAtMaximumLength() {

        final List<Object> inner = Collections.nCopies(25, "z".repeat(CaptureLimits.MAX_LENGTH));
        final List<Object> middle = Collections.nCopies(25, inner);
        final List<Object> outer = Collections.nCopies(25, middle);

        // Each level describes a single element, which is as long as the text
        // can be, rather than all 25
        assertEquals("[[[" + "z".repeat(CaptureLimits.MAX_LENGTH - 3) + "...", Inline.inline(outer).substring(0, CaptureLimits.MAX_LENGTH + 3));
        assertTrue(Inline.inline(outer).endsWith(" (+24 more)"));
    }
}
