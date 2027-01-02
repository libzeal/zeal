package io.github.libzeal.zeal.values.sdk;

import io.github.libzeal.zeal.logic.unary.Condition;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Stream;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SizeConditionsTest {

    // The sizes from 0 through 3 that pass
    private static List<Integer> passing(final Condition<Integer> condition) {
        return Stream.of(0, 1, 2, 3)
                .filter(size -> condition.bind(size).evaluate(defaults()).isTrue())
                .toList();
    }

    // -------------------------------------------------------------------------
    // isEmpty
    // -------------------------------------------------------------------------

    @Test
    void whenIsEmpty_thenOnlyZeroPasses() {
        assertEquals(List.of(0), passing(SizeConditions.isEmpty(size -> size)));
    }

    // -------------------------------------------------------------------------
    // isNotEmpty
    // -------------------------------------------------------------------------

    @Test
    void whenIsNotEmpty_thenAllButZeroPass() {
        assertEquals(List.of(1, 2, 3), passing(SizeConditions.isNotEmpty(size -> size)));
    }

    // -------------------------------------------------------------------------
    // hasSizeOf
    // -------------------------------------------------------------------------

    @Test
    void whenHasSizeOf_thenOnlySizePasses() {
        assertEquals(List.of(2), passing(SizeConditions.hasSizeOf(2, size -> size)));
    }

    // -------------------------------------------------------------------------
    // doesNotHaveSizeOf
    // -------------------------------------------------------------------------

    @Test
    void whenDoesNotHaveSizeOf_thenAllOtherSizesPass() {
        assertEquals(List.of(0, 1, 3), passing(SizeConditions.doesNotHaveSizeOf(2, size -> size)));
    }

    // -------------------------------------------------------------------------
    // isShorterThan
    // -------------------------------------------------------------------------

    @Test
    void whenIsShorterThan_thenSmallerSizesPass() {
        assertEquals(List.of(0, 1), passing(SizeConditions.isShorterThan(2, size -> size)));
    }

    // -------------------------------------------------------------------------
    // isShorterThanOrEqualTo
    // -------------------------------------------------------------------------

    @Test
    void whenIsShorterThanOrEqualTo_thenSizeAndSmallerPass() {
        assertEquals(List.of(0, 1, 2), passing(SizeConditions.isShorterThanOrEqualTo(2, size -> size)));
    }

    // -------------------------------------------------------------------------
    // isLongerThan
    // -------------------------------------------------------------------------

    @Test
    void whenIsLongerThan_thenLargerSizesPass() {
        assertEquals(List.of(3), passing(SizeConditions.isLongerThan(2, size -> size)));
    }

    // -------------------------------------------------------------------------
    // isLongerThanOrEqualTo
    // -------------------------------------------------------------------------

    @Test
    void whenIsLongerThanOrEqualTo_thenSizeAndLargerPass() {
        assertEquals(List.of(2, 3), passing(SizeConditions.isLongerThanOrEqualTo(2, size -> size)));
    }

    // -------------------------------------------------------------------------
    // hasSizeBetween
    // -------------------------------------------------------------------------

    @Test
    void whenHasSizeBetween_thenOnlySizesWithinBoundsPass() {
        assertEquals(List.of(1, 2), passing(SizeConditions.hasSizeBetween(1, 2, size -> size)));
    }

    @Test
    void givenEqualBounds_whenHasSizeBetween_thenOnlySizePasses() {
        assertEquals(List.of(2), passing(SizeConditions.hasSizeBetween(2, 2, size -> size)));
    }

    @Test
    void givenReversedBounds_whenHasSizeBetween_thenExceptionThrown() {
        assertThrows(
                IllegalArgumentException.class,
                () -> SizeConditions.<Integer>hasSizeBetween(2, 1, size -> size)
        );
    }

    // -------------------------------------------------------------------------
    // doesNotHaveSizeBetween
    // -------------------------------------------------------------------------

    @Test
    void whenDoesNotHaveSizeBetween_thenOnlySizesOutsideBoundsPass() {
        assertEquals(List.of(0, 3), passing(SizeConditions.doesNotHaveSizeBetween(1, 2, size -> size)));
    }

    @Test
    void givenEqualBounds_whenDoesNotHaveSizeBetween_thenAllOtherSizesPass() {
        assertEquals(List.of(0, 1, 3), passing(SizeConditions.doesNotHaveSizeBetween(2, 2, size -> size)));
    }

    @Test
    void givenReversedBounds_whenDoesNotHaveSizeBetween_thenExceptionThrown() {
        assertThrows(
                IllegalArgumentException.class,
                () -> SizeConditions.<Integer>doesNotHaveSizeBetween(2, 1, size -> size)
        );
    }
}
