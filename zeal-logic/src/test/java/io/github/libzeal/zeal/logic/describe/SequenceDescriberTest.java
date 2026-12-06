package io.github.libzeal.zeal.logic.describe;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class SequenceDescriberTest {

    // ------------------------------------------------------------------------
    // SequenceDescriber#abbreviate(Collection)
    // ------------------------------------------------------------------------

    @Test
    void givenEmptyList_whenAbbreviate_thenEmptyBrackets() {
        assertEquals("[]", SequenceDescriber.abbreviate(List.of()));
    }

    @Test
    void givenShortList_whenAbbreviate_thenAllElementsShown() {
        assertEquals("[OPEN, (null)]", SequenceDescriber.abbreviate(Arrays.asList("OPEN", null)));
    }

    @Test
    void givenTwentyFiveElements_whenAbbreviate_thenAllElementsShown() {

        final List<Integer> elements = IntStream.rangeClosed(1, 25).boxed().toList();

        assertEquals(elements.toString(), SequenceDescriber.abbreviate(elements));
    }

    @Test
    void givenMoreThanTwentyFiveElements_whenAbbreviate_thenRemainderCounted() {

        final String first = IntStream.rangeClosed(1, 25).mapToObj(String::valueOf).collect(Collectors.joining(", "));

        assertEquals(
                "[" + first + ", ...] (+25 more)",
                SequenceDescriber.abbreviate(IntStream.rangeClosed(1, 50).boxed().toList())
        );
    }

    @Test
    void givenLongElements_whenAbbreviate_thenElementsDescribedInFull() {
        assertEquals(
                "[" + "z".repeat(80) + ", b]",
                SequenceDescriber.abbreviate(List.of("z".repeat(80), "b"))
        );
    }

    @Test
    void givenNestedList_whenAbbreviate_thenNestedListNotIterated() {
        assertEquals("[[1, 2], [3]]", SequenceDescriber.abbreviate(List.of(List.of(1, 2), List.of(3))));
    }

    // ------------------------------------------------------------------------
    // SequenceDescriber#abbreviate(array)
    // ------------------------------------------------------------------------

    @Test
    void givenObjectArray_whenAbbreviate_thenElementsShown() {
        assertEquals("[a, (null)]", SequenceDescriber.abbreviate(new String[]{"a", null}));
    }

    @Test
    void givenPrimitiveArrays_whenAbbreviate_thenElementsShown() {
        assertEquals("[1, 2]", SequenceDescriber.abbreviate(new int[]{1, 2}));
        assertEquals("[1, 2]", SequenceDescriber.abbreviate(new long[]{1, 2}));
        assertEquals("[1.5]", SequenceDescriber.abbreviate(new double[]{1.5}));
        assertEquals("[1.5]", SequenceDescriber.abbreviate(new float[]{1.5f}));
        assertEquals("[1]", SequenceDescriber.abbreviate(new short[]{1}));
        assertEquals("[1]", SequenceDescriber.abbreviate(new byte[]{1}));
        assertEquals("[a]", SequenceDescriber.abbreviate(new char[]{'a'}));
        assertEquals("[true]", SequenceDescriber.abbreviate(new boolean[]{true}));
    }

    @Test
    void givenLargePrimitiveArray_whenAbbreviate_thenRemainderCounted() {
        assertEquals(
                "[" + "0, ".repeat(25) + "...] (+75 more)",
                SequenceDescriber.abbreviate(new int[100])
        );
    }
}
