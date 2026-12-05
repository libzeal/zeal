package io.github.libzeal.zeal.logic.format;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class SequenceFormatterTest {

    // ------------------------------------------------------------------------
    // SequenceFormatter#abbreviate(Collection)
    // ------------------------------------------------------------------------

    @Test
    void givenEmptyList_whenAbbreviate_thenEmptyBrackets() {
        assertEquals("[]", SequenceFormatter.abbreviate(List.of()));
    }

    @Test
    void givenShortList_whenAbbreviate_thenAllElementsShown() {
        assertEquals("[OPEN, (null)]", SequenceFormatter.abbreviate(Arrays.asList("OPEN", null)));
    }

    @Test
    void givenTenElements_whenAbbreviate_thenAllElementsShown() {
        assertEquals(
                "[1, 2, 3, 4, 5, 6, 7, 8, 9, 10]",
                SequenceFormatter.abbreviate(IntStream.rangeClosed(1, 10).boxed().toList())
        );
    }

    @Test
    void givenMoreThanTenElements_whenAbbreviate_thenRemainderCounted() {
        assertEquals(
                "[1, 2, 3, 4, 5, 6, 7, 8, 9, 10, ...] (+40 more)",
                SequenceFormatter.abbreviate(IntStream.rangeClosed(1, 50).boxed().toList())
        );
    }

    @Test
    void givenLongElements_whenAbbreviate_thenEachElementShortened() {
        assertEquals(
                "[" + "z".repeat(47) + "..., b]",
                SequenceFormatter.abbreviate(List.of("z".repeat(80), "b"))
        );
    }

    @Test
    void givenNestedList_whenAbbreviate_thenNestedListNotIterated() {
        assertEquals("[[1, 2], [3]]", SequenceFormatter.abbreviate(List.of(List.of(1, 2), List.of(3))));
    }

    // ------------------------------------------------------------------------
    // SequenceFormatter#abbreviate(array)
    // ------------------------------------------------------------------------

    @Test
    void givenObjectArray_whenAbbreviate_thenElementsShown() {
        assertEquals("[a, (null)]", SequenceFormatter.abbreviate(new String[]{"a", null}));
    }

    @Test
    void givenPrimitiveArrays_whenAbbreviate_thenElementsShown() {
        assertEquals("[1, 2]", SequenceFormatter.abbreviate(new int[]{1, 2}));
        assertEquals("[1, 2]", SequenceFormatter.abbreviate(new long[]{1, 2}));
        assertEquals("[1.5]", SequenceFormatter.abbreviate(new double[]{1.5}));
        assertEquals("[1.5]", SequenceFormatter.abbreviate(new float[]{1.5f}));
        assertEquals("[1]", SequenceFormatter.abbreviate(new short[]{1}));
        assertEquals("[1]", SequenceFormatter.abbreviate(new byte[]{1}));
        assertEquals("[a]", SequenceFormatter.abbreviate(new char[]{'a'}));
        assertEquals("[true]", SequenceFormatter.abbreviate(new boolean[]{true}));
    }

    @Test
    void givenLargePrimitiveArray_whenAbbreviate_thenRemainderCounted() {
        assertEquals(
                "[0, 0, 0, 0, 0, 0, 0, 0, 0, 0, ...] (+90 more)",
                SequenceFormatter.abbreviate(new int[100])
        );
    }
}
