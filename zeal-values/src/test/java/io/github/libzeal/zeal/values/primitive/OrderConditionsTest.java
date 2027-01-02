package io.github.libzeal.zeal.values.primitive;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Comparator;
import java.util.stream.Stream;

import static io.github.libzeal.zeal.values.core.test.ConditionAssertions.assertFails;
import static io.github.libzeal.zeal.values.core.test.ConditionAssertions.assertPasses;

class OrderConditionsTest {

    private static final PrimitiveArrayOperations<Integer, int[]> OPERATIONS =
            new PrimitiveArrayOperations<>(array -> array.length, (array, index) -> array[index]);
    private static final OrderConditions<int[]> CONDITIONS =
            OrderConditions.of(OPERATIONS, Comparator.<Integer>naturalOrder());

    // -------------------------------------------------------------------------
    // isAscending
    // -------------------------------------------------------------------------

    private static Stream<int[]> ascending() {
        return Stream.of(new int[] { }, new int[] { 1 }, new int[] { 1, 1, 2 });
    }

    @ParameterizedTest
    @MethodSource("ascending")
    void givenAscending_whenIsAscending_thenPasses(final int[] array) {
        assertPasses(CONDITIONS.isAscending(), array, "isAscending", "All elements are in ascending order");
    }

    @Test
    void givenOutOfOrder_whenIsAscending_thenFailsWithFirstPair() {
        assertFails(
                CONDITIONS.isAscending(),
                new int[] { 1, 3, 2, 1 },
                "isAscending",
                "Element 3 at index 1 is greater than element 2 at index 2"
        );
    }

    // -------------------------------------------------------------------------
    // isDescending
    // -------------------------------------------------------------------------

    private static Stream<int[]> descending() {
        return Stream.of(new int[] { }, new int[] { 1 }, new int[] { 2, 1, 1 });
    }

    @ParameterizedTest
    @MethodSource("descending")
    void givenDescending_whenIsDescending_thenPasses(final int[] array) {
        assertPasses(CONDITIONS.isDescending(), array, "isDescending", "All elements are in descending order");
    }

    @Test
    void givenOutOfOrder_whenIsDescending_thenFailsWithFirstPair() {
        assertFails(
                CONDITIONS.isDescending(),
                new int[] { 3, 1, 2 },
                "isDescending",
                "Element 1 at index 1 is less than element 2 at index 2"
        );
    }

    // -------------------------------------------------------------------------
    // isNotAscending
    // -------------------------------------------------------------------------

    @ParameterizedTest
    @MethodSource("ascending")
    void givenAscending_whenIsNotAscending_thenFails(final int[] array) {
        assertFails(CONDITIONS.isNotAscending(), array, "isNotAscending", "All elements are in ascending order");
    }

    @Test
    void givenOutOfOrder_whenIsNotAscending_thenPassesWithFirstPair() {
        assertPasses(
                CONDITIONS.isNotAscending(),
                new int[] { 1, 3, 2, 1 },
                "isNotAscending",
                "Element 3 at index 1 is greater than element 2 at index 2"
        );
    }

    // -------------------------------------------------------------------------
    // isNotDescending
    // -------------------------------------------------------------------------

    @ParameterizedTest
    @MethodSource("descending")
    void givenDescending_whenIsNotDescending_thenFails(final int[] array) {
        assertFails(CONDITIONS.isNotDescending(), array, "isNotDescending", "All elements are in descending order");
    }

    @Test
    void givenOutOfOrder_whenIsNotDescending_thenPassesWithFirstPair() {
        assertPasses(
                CONDITIONS.isNotDescending(),
                new int[] { 3, 1, 2, 1 },
                "isNotDescending",
                "Element 1 at index 1 is less than element 2 at index 2"
        );
    }
}
