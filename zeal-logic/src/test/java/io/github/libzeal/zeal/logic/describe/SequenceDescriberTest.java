package io.github.libzeal.zeal.logic.describe;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class SequenceDescriberTest {

    // ------------------------------------------------------------------------
    // SequenceDescriber#inline(Collection)
    // ------------------------------------------------------------------------

    @Test
    void givenEmptyList_whenAbbreviate_thenEmptyBrackets() {
        assertEquals("[]", SequenceDescriber.inline(List.of()));
    }

    @Test
    void givenShortList_whenAbbreviate_thenAllElementsShown() {
        assertEquals("[OPEN, (null)]", SequenceDescriber.inline(Arrays.asList("OPEN", null)));
    }

    @Test
    void givenTwentyFiveElements_whenAbbreviate_thenAllElementsShown() {

        final List<Integer> elements = IntStream.rangeClosed(1, 25).boxed().toList();

        assertEquals(elements.toString(), SequenceDescriber.inline(elements));
    }

    @Test
    void givenMoreThanTwentyFiveElements_whenAbbreviate_thenRemainderCounted() {

        final String first = IntStream.rangeClosed(1, 25).mapToObj(String::valueOf).collect(Collectors.joining(", "));

        assertEquals(
                "[" + first + ", ...] (+25 more)",
                SequenceDescriber.inline(IntStream.rangeClosed(1, 50).boxed().toList())
        );
    }

    @Test
    void givenLongElements_whenAbbreviate_thenElementsDescribedInFull() {
        assertEquals(
                "[" + "z".repeat(80) + ", b]",
                SequenceDescriber.inline(List.of("z".repeat(80), "b"))
        );
    }

    @Test
    void givenNestedList_whenAbbreviate_thenNestedListNotIterated() {
        assertEquals("[[1, 2], [3]]", SequenceDescriber.inline(List.of(List.of(1, 2), List.of(3))));
    }

    // ------------------------------------------------------------------------
    // SequenceDescriber#inline(array)
    // ------------------------------------------------------------------------

    @Test
    void givenObjectArray_whenAbbreviate_thenElementsShown() {
        assertEquals("[a, (null)]", SequenceDescriber.inline(new String[]{"a", null}));
    }

    @Test
    void givenPrimitiveArrays_whenAbbreviate_thenElementsShown() {
        assertEquals("[1, 2]", SequenceDescriber.inline(new int[]{1, 2}));
        assertEquals("[1, 2]", SequenceDescriber.inline(new long[]{1, 2}));
        assertEquals("[1.5]", SequenceDescriber.inline(new double[]{1.5}));
        assertEquals("[1.5]", SequenceDescriber.inline(new float[]{1.5f}));
        assertEquals("[1]", SequenceDescriber.inline(new short[]{1}));
        assertEquals("[1]", SequenceDescriber.inline(new byte[]{1}));
        assertEquals("[a]", SequenceDescriber.inline(new char[]{'a'}));
        assertEquals("[true]", SequenceDescriber.inline(new boolean[]{true}));
    }

    @Test
    void givenLargePrimitiveArray_whenAbbreviate_thenRemainderCounted() {
        assertEquals(
                "[" + "0, ".repeat(25) + "...] (+75 more)",
                SequenceDescriber.inline(new int[100])
        );
    }
}
