package io.github.libzeal.zeal.values.primitive;

import io.github.libzeal.zeal.values.BaseValueTest;
import io.github.libzeal.zeal.values.core.test.Case;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static io.github.libzeal.zeal.values.core.test.Case.fails;
import static io.github.libzeal.zeal.values.core.test.Case.passes;
import static org.junit.jupiter.params.provider.Arguments.arguments;

// Covers the sequence checks inherited by every primitive array (through the shared operations) and the checks shared
// by the whole-number arrays. The other whole-number array tests only cover what differs for their element type.
class IntArrayValueTest extends BaseValueTest<int[], IntArrayValue> {

    // Arrays use identity for equals, hashCode, and toString, so the same instances must be returned each time
    private static final int[] VALUE_A = {1};
    private static final int[] VALUE_B = {2};

    @Override
    protected IntArrayValue expression(final int[] value) {
        return new IntArrayValue(value);
    }

    @Override
    protected int[] nonNullValueA() {
        return VALUE_A;
    }

    @Override
    protected int[] nonNullValueB() {
        return VALUE_B;
    }

    // -------------------------------------------------------------------------
    // hasSizeOf
    // -------------------------------------------------------------------------

    @Test
    void givenNonEmpty_whenHasSizeOf_thenTrue() {
        newTestCase()
                .subject(new int[]{1, 2})
                .expression(value -> value.hasSizeOf(2))
                .result(true)
                .name("hasSizeOf[2]")
                .expected("size = 2")
                .actual("size = 2")
                .run();
    }

    // -------------------------------------------------------------------------
    // includes
    // -------------------------------------------------------------------------

    @Test
    void givenIncluded_whenIncludes_thenHintHasIndex() {
        newTestCase()
                .subject(new int[]{1, 2})
                .expression(value -> value.includes(2))
                .result(true)
                .name("includes[2]")
                .expected("includes[2]")
                .actual("includes[2]")
                .hint("'2' found at index 1")
                .run();
    }

    @Test
    void givenExcluded_whenIncludes_thenFalse() {
        newTestCase()
                .subject(new int[]{1, 2})
                .expression(value -> value.includes(3))
                .result(false)
                .name("includes[3]")
                .expected("includes[3]")
                .actual("excludes[3]")
                .hint("Subject does not include '3'")
                .run();
    }

    // -------------------------------------------------------------------------
    // hasAtIndex
    // -------------------------------------------------------------------------

    @Test
    void givenDesiredAtIndex_whenHasAtIndex_thenTrue() {
        newTestCase()
                .subject(new int[]{1, 2})
                .expression(value -> value.hasAtIndex(2, 1))
                .result(true)
                .name("hasAtIndex[2, 1]")
                .expected("2")
                .actual("2")
                .hint("Desired element found at index 1")
                .run();
    }

    // -------------------------------------------------------------------------
    // includesExactly
    // -------------------------------------------------------------------------

    @Test
    void givenTwoOccurrences_whenIncludesExactlyTwice_thenTrue() {
        newTestCase()
                .subject(new int[]{1, 1, 2})
                .expression(value -> value.includesExactly(1, 2))
                .result(true)
                .name("includesExactly[1, 2]")
                .expected("found '1' 2 times")
                .actual("found '1' 2 times")
                .run();
    }

    // -------------------------------------------------------------------------
    // allSatisfy
    // -------------------------------------------------------------------------

    @Test
    void givenSomeElementsFail_whenAllSatisfy_thenFirstFailingElementInHint() {
        newTestCase()
                .subject(new int[]{1, 2, 3})
                .expression(value -> value.allSatisfy(i -> i > 1))
                .result(false)
                .name("allSatisfy")
                .expected("All elements satisfy condition")
                .actual("At least one element does not satisfy condition")
                .hint("The first element that does not satisfy condition: 1")
                .run();
    }

    // -------------------------------------------------------------------------
    // isEqualTo
    // -------------------------------------------------------------------------

    @Test
    void givenDifferentInstanceWithSameElements_whenIsEqualTo_thenTrue() {
        newTestCase()
                .subject(new int[]{1, 2})
                .expression(value -> value.isEqualTo(new int[]{1, 2}))
                .result(true)
                .name("isEqualTo[[1, 2]]")
                .expected("[1, 2]")
                .actual("[1, 2]")
                .hint("Subject is equal to expected (using equals)")
                .run();
    }

    // -------------------------------------------------------------------------
    // sumIs
    // -------------------------------------------------------------------------

    private static Stream<Arguments> sumIsCases() {
        return Stream.of(
                arguments(6, passes(new int[]{1, 2, 3}, "sum = 6", "The sum of the elements is 6")),
                arguments(7, fails(new int[]{1, 2, 3}, "sum = 6", "The sum of the elements is not 7")),
                arguments(0, passes(new int[]{}, "sum = 0", "The sum of the elements is 0")),
                arguments(0, fails(null, "(null)"))
        );
    }

    @ParameterizedTest(name = "{0}, {1}")
    @MethodSource("sumIsCases")
    void whenSumIs_thenOutcomeIsCorrect(final int sum, final Case<int[]> testCase) {
        newTestCase(testCase)
                .expression(value -> value.sumIs(sum))
                .name("sumIs[" + sum + "]")
                .expected("sum = " + sum)
                .run();
    }

    @Test
    void givenNegativeElements_whenSumIs_thenTrue() {
        newTestCase()
                .subject(new int[]{-5, 2})
                .expression(value -> value.sumIs(-3))
                .result(true)
                .name("sumIs[-3]")
                .expected("sum = -3")
                .actual("sum = -3")
                .hint("The sum of the elements is -3")
                .run();
    }

    @Test
    void givenSumBeyondIntRange_whenSumIs_thenSumComputedAsLong() {
        newTestCase()
                .subject(new int[]{Integer.MAX_VALUE, Integer.MAX_VALUE})
                .expression(value -> value.sumIs(4294967294L))
                .result(true)
                .name("sumIs[4294967294]")
                .expected("sum = 4294967294")
                .actual("sum = 4294967294")
                .hint("The sum of the elements is 4294967294")
                .run();
    }

    // -------------------------------------------------------------------------
    // minimumIs
    // -------------------------------------------------------------------------

    private static Stream<Arguments> minimumIsCases() {
        return Stream.of(
                arguments(1, passes(new int[]{3, 1, 2}, "min = 1", "The minimum element is 1")),
                arguments(2, fails(new int[]{3, 1, 2}, "min = 1", "The minimum element is not 2")),
                arguments(0, fails(new int[]{}, "empty", "An empty array has no minimum element")),
                arguments(0, fails(null, "(null)"))
        );
    }

    @ParameterizedTest(name = "{0}, {1}")
    @MethodSource("minimumIsCases")
    void whenMinimumIs_thenOutcomeIsCorrect(final int minimum, final Case<int[]> testCase) {
        newTestCase(testCase)
                .expression(value -> value.minimumIs(minimum))
                .name("minimumIs[" + minimum + "]")
                .expected("min = " + minimum)
                .run();
    }

    // -------------------------------------------------------------------------
    // maximumIs
    // -------------------------------------------------------------------------

    private static Stream<Arguments> maximumIsCases() {
        return Stream.of(
                arguments(3, passes(new int[]{1, 3, 2}, "max = 3", "The maximum element is 3")),
                arguments(2, fails(new int[]{1, 3, 2}, "max = 3", "The maximum element is not 2")),
                arguments(0, fails(new int[]{}, "empty", "An empty array has no maximum element"))
        );
    }

    @ParameterizedTest(name = "{0}, {1}")
    @MethodSource("maximumIsCases")
    void whenMaximumIs_thenOutcomeIsCorrect(final int maximum, final Case<int[]> testCase) {
        newTestCase(testCase)
                .expression(value -> value.maximumIs(maximum))
                .name("maximumIs[" + maximum + "]")
                .expected("max = " + maximum)
                .run();
    }

    // -------------------------------------------------------------------------
    // isAscending
    // -------------------------------------------------------------------------

    private static Stream<Case<int[]>> isAscendingCases() {
        return Stream.of(
                passes(new int[]{1, 2, 2, 3}, "ascending", "All elements are in ascending order"),
                fails(
                        new int[]{1, 3, 2, 0},
                        "not ascending",
                        "Element 3 at index 1 is greater than element 2 at index 2"
                ),
                passes(new int[]{}, "ascending", "All elements are in ascending order"),
                passes(new int[]{5}, "ascending", "All elements are in ascending order"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isAscendingCases")
    void whenIsAscending_thenOutcomeIsCorrect(final Case<int[]> testCase) {
        newTestCase(testCase)
                .expression(BaseNumericArrayValue::isAscending)
                .name("isAscending")
                .expected("ascending")
                .run();
    }

    // -------------------------------------------------------------------------
    // isDescending
    // -------------------------------------------------------------------------

    @Test
    void givenDescendingWithDuplicates_whenIsDescending_thenTrue() {
        newTestCase()
                .subject(new int[]{3, 2, 2, 1})
                .expression(BaseNumericArrayValue::isDescending)
                .result(true)
                .name("isDescending")
                .expected("descending")
                .actual("descending")
                .hint("All elements are in descending order")
                .run();
    }

    @Test
    void givenOutOfOrder_whenIsDescending_thenFalse() {
        newTestCase()
                .subject(new int[]{3, 1, 2})
                .expression(BaseNumericArrayValue::isDescending)
                .result(false)
                .name("isDescending")
                .expected("descending")
                .actual("not descending")
                .hint("Element 1 at index 1 is less than element 2 at index 2")
                .run();
    }

    // -------------------------------------------------------------------------
    // doesNotIncludeExactly
    // -------------------------------------------------------------------------

    private static Stream<Case<int[]>> doesNotIncludeExactlyCases() {
        return Stream.of(
                fails(new int[]{1, 1, 2}, "found '1' 2 times"),
                passes(new int[]{1, 2}, "found '1' 1 time"),
                passes(new int[]{}, "found '1' 0 times"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("doesNotIncludeExactlyCases")
    void whenDoesNotIncludeExactly_thenOutcomeIsCorrect(final Case<int[]> testCase) {
        newTestCase(testCase)
                .expression(value -> value.doesNotIncludeExactly(1, 2))
                .name("doesNotIncludeExactly[1, 2]")
                .expected("not[found '1' 2 times]")
                .run();
    }

    // -------------------------------------------------------------------------
    // doesNotIncludeOnce
    // -------------------------------------------------------------------------

    private static Stream<Case<int[]>> doesNotIncludeOnceCases() {
        return Stream.of(
                passes(new int[]{1, 1, 2}, "found '1' 2 times"),
                fails(new int[]{1, 2}, "found '1' 1 time"),
                passes(new int[]{}, "found '1' 0 times"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("doesNotIncludeOnceCases")
    void whenDoesNotIncludeOnce_thenOutcomeIsCorrect(final Case<int[]> testCase) {
        newTestCase(testCase)
                .expression(value -> value.doesNotIncludeOnce(1))
                .name("doesNotIncludeExactly[1, 1]")
                .expected("not[found '1' 1 time]")
                .run();
    }

    // -------------------------------------------------------------------------
    // notAllSatisfy
    // -------------------------------------------------------------------------

    private static Stream<Case<int[]>> notAllSatisfyCases() {
        return Stream.of(
                passes(
                        new int[]{2, 3, 1, 0},
                        "At least one element does not satisfy condition",
                        "The first element that does not satisfy condition: 1"
                ),
                fails(new int[]{2, 3}, "All elements satisfy condition", "All elements satisfy condition"),
                fails(new int[]{}, "All elements satisfy condition", "All elements satisfy condition"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("notAllSatisfyCases")
    void whenNotAllSatisfy_thenOutcomeIsCorrect(final Case<int[]> testCase) {
        newTestCase(testCase)
                .expression(value -> value.notAllSatisfy(i -> i > 1))
                .name("notAllSatisfy")
                .expected("At least one element does not satisfy condition")
                .run();
    }

    // -------------------------------------------------------------------------
    // isNotAscending
    // -------------------------------------------------------------------------

    private static Stream<Case<int[]>> isNotAscendingCases() {
        return Stream.of(
                fails(new int[]{1, 2, 2}, "ascending", "All elements are in ascending order"),
                passes(new int[]{1, 3, 2}, "not ascending", "Element 3 at index 1 is greater than element 2 at index 2"),
                fails(new int[]{}, "ascending", "All elements are in ascending order"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isNotAscendingCases")
    void whenIsNotAscending_thenOutcomeIsCorrect(final Case<int[]> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isNotAscending())
                .name("isNotAscending")
                .expected("not ascending")
                .run();
    }

    // -------------------------------------------------------------------------
    // isNotDescending
    // -------------------------------------------------------------------------

    private static Stream<Case<int[]>> isNotDescendingCases() {
        return Stream.of(
                fails(new int[]{2, 2, 1}, "descending", "All elements are in descending order"),
                passes(new int[]{1, 3, 2}, "not descending", "Element 1 at index 0 is less than element 3 at index 1"),
                fails(new int[]{}, "descending", "All elements are in descending order"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isNotDescendingCases")
    void whenIsNotDescending_thenOutcomeIsCorrect(final Case<int[]> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isNotDescending())
                .name("isNotDescending")
                .expected("not descending")
                .run();
    }

    // -------------------------------------------------------------------------
    // minimumIsNot
    // -------------------------------------------------------------------------

    private static Stream<Case<int[]>> minimumIsNotCases() {
        return Stream.of(
                fails(new int[]{2, 2}, "min = 2", "The minimum element is 2"),
                passes(new int[]{4, 4}, "min = 4", "The minimum element is not 2"),
                passes(new int[]{}, "empty", "An empty array has no minimum element"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("minimumIsNotCases")
    void whenMinimumIsNot_thenOutcomeIsCorrect(final Case<int[]> testCase) {
        newTestCase(testCase)
                .expression(value -> value.minimumIsNot(2))
                .name("minimumIsNot[2]")
                .expected("not[min = 2]")
                .run();
    }

    // -------------------------------------------------------------------------
    // maximumIsNot
    // -------------------------------------------------------------------------

    private static Stream<Case<int[]>> maximumIsNotCases() {
        return Stream.of(
                fails(new int[]{2, 2}, "max = 2", "The maximum element is 2"),
                passes(new int[]{4, 4}, "max = 4", "The maximum element is not 2"),
                passes(new int[]{}, "empty", "An empty array has no maximum element"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("maximumIsNotCases")
    void whenMaximumIsNot_thenOutcomeIsCorrect(final Case<int[]> testCase) {
        newTestCase(testCase)
                .expression(value -> value.maximumIsNot(2))
                .name("maximumIsNot[2]")
                .expected("not[max = 2]")
                .run();
    }

    // -------------------------------------------------------------------------
    // sumIsNot
    // -------------------------------------------------------------------------

    private static Stream<Case<int[]>> sumIsNotCases() {
        return Stream.of(
                fails(new int[]{1, 2, 3}, "sum = 6", "The sum of the elements is 6"),
                passes(new int[]{1, 2}, "sum = 3", "The sum of the elements is not 6"),
                passes(new int[]{}, "sum = 0", "The sum of the elements is not 6"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("sumIsNotCases")
    void whenSumIsNot_thenOutcomeIsCorrect(final Case<int[]> testCase) {
        newTestCase(testCase)
                .expression(value -> value.sumIsNot(6))
                .name("sumIsNot[6]")
                .expected("not[sum = 6]")
                .run();
    }
}
