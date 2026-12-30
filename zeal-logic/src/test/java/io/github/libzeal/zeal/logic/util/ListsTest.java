package io.github.libzeal.zeal.logic.util;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ListsTest {

    @Test
    void givenAnyCount_whenSizedFor_thenEmptyListThatCanGrow() {

        final List<Integer> elements = IntStream.range(0, 100).boxed().toList();

        for (final int count : new int[]{0, 1, 10, 11, Integer.MAX_VALUE}) {
            final List<Integer> list = Lists.sizedFor(count);

            assertEquals(List.of(), list);

            list.addAll(elements);

            assertEquals(elements, list);
        }
    }
}
