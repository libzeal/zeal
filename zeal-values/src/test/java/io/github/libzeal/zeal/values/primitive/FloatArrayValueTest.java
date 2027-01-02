package io.github.libzeal.zeal.values.primitive;

import io.github.libzeal.zeal.values.BaseValueTest;
import io.github.libzeal.zeal.values.core.test.Case;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.stream.Stream;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static io.github.libzeal.zeal.values.core.test.Case.fails;
import static io.github.libzeal.zeal.values.core.test.Case.passes;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FloatArrayValueTest extends BaseValueTest<float[], FloatArrayValue> {

    // Arrays use identity for equals, hashCode, and toString, so the same instances must be returned each time
    private static final float[] VALUE_A = {1};
    private static final float[] VALUE_B = {2};

    @Override
    protected FloatArrayValue expression(final float[] value) {
        return new FloatArrayValue(value);
    }

    @Override
    protected float[] nonNullValueA() {
        return VALUE_A;
    }

    @Override
    protected float[] nonNullValueB() {
        return VALUE_B;
    }

    // -------------------------------------------------------------------------
    // includes
    // -------------------------------------------------------------------------

    @Test
    void givenIncluded_whenIncludes_thenTrue() {
        newTestCase()
                .subject(new float[]{1, 2})
                .expression(value -> value.includes(2.0f))
                .result(true)
                .name("includes[2.0]")
                .expected("includes[2.0]")
                .actual("includes[2.0]")
                .hint("'2.0' found at index 1")
                .run();
    }

    // -------------------------------------------------------------------------
    // sumIs
    // -------------------------------------------------------------------------

    @Test
    void givenExactSum_whenSumIs_thenTrue() {
        newTestCase()
                .subject(new float[]{0.5f, 0.25f})
                .expression(value -> value.sumIs(0.75, 0.0))
                .result(true)
                .name("sumIs[0.75, 0.0]")
                .expected("sum within 0.0 of 0.75")
                .actual("sum = 0.75")
                .hint("The sum of the elements is within 0.0 of 0.75")
                .run();
    }

    // -------------------------------------------------------------------------
    // minimumIs
    // -------------------------------------------------------------------------

    // 0.1f is not exactly 0.1, so this only passes because the expected value is compared as a float
    @Test
    void givenInexactFloatElement_whenMinimumIs_thenTrue() {
        newTestCase()
                .subject(new float[]{0.5f, 0.1f})
                .expression(value -> value.minimumIs(0.1f))
                .result(true)
                .name("minimumIs[0.1]")
                .expected("min = 0.1")
                .actual("min = 0.1")
                .hint("The minimum element is 0.1")
                .run();
    }

    @Test
    void givenDifferentMin_whenMinimumIs_thenFalse() {
        newTestCase()
                .subject(new float[]{0.5f, 0.25f})
                .expression(value -> value.minimumIs(0.5f))
                .result(false)
                .name("minimumIs[0.5]")
                .expected("min = 0.5")
                .actual("min = 0.25")
                .hint("The minimum element is not 0.5")
                .run();
    }

    // -------------------------------------------------------------------------
    // maximumIs
    // -------------------------------------------------------------------------

    @Test
    void givenMatchingMax_whenMaximumIs_thenTrue() {
        newTestCase()
                .subject(new float[]{0.5f, 0.1f})
                .expression(value -> value.maximumIs(0.5f))
                .result(true)
                .name("maximumIs[0.5]")
                .expected("max = 0.5")
                .actual("max = 0.5")
                .hint("The maximum element is 0.5")
                .run();
    }

    @Test
    void givenDifferentMax_whenMaximumIs_thenFalse() {
        newTestCase()
                .subject(new float[]{0.5f, 0.25f})
                .expression(value -> value.maximumIs(0.25f))
                .result(false)
                .name("maximumIs[0.25]")
                .expected("max = 0.25")
                .actual("max = 0.5")
                .hint("The maximum element is not 0.25")
                .run();
    }

    // -------------------------------------------------------------------------
    // isAscending
    // -------------------------------------------------------------------------

    @Test
    void givenNaNLast_whenIsAscending_thenTrue() {
        newTestCase()
                .subject(new float[]{1, 2, Float.NaN})
                .expression(BaseNumericArrayValue::isAscending)
                .result(true)
                .name("isAscending")
                .expected("ascending")
                .actual("ascending")
                .hint("All elements are in ascending order")
                .run();
    }

    // -------------------------------------------------------------------------
    // isDescending
    // -------------------------------------------------------------------------

    @Test
    void givenOutOfOrder_whenIsDescending_thenFalse() {
        newTestCase()
                .subject(new float[]{1, 2})
                .expression(BaseNumericArrayValue::isDescending)
                .result(false)
                .name("isDescending")
                .expected("descending")
                .actual("not descending")
                .hint("Element 1.0 at index 0 is less than element 2.0 at index 1")
                .run();
    }

    // -------------------------------------------------------------------------
    // minimumIsNot
    // -------------------------------------------------------------------------

    private static Stream<Case<float[]>> minimumIsNotCases() {
        return Stream.of(
                fails(new float[]{0.0f}, "min = 0.0", "The minimum element is 0.0"),
                passes(new float[]{-0.0f}, "min = -0.0", "The minimum element is not 0.0"),
                passes(new float[]{}, "empty", "An empty array has no minimum element"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("minimumIsNotCases")
    void whenMinimumIsNot_thenOutcomeIsCorrect(final Case<float[]> testCase) {
        newTestCase(testCase)
                .expression(value -> value.minimumIsNot(0.0f))
                .name("minimumIsNot[0.0]")
                .expected("not[min = 0.0]")
                .run();
    }

    // -------------------------------------------------------------------------
    // maximumIsNot
    // -------------------------------------------------------------------------

    private static Stream<Case<float[]>> maximumIsNotCases() {
        return Stream.of(
                fails(new float[]{0.0f}, "max = 0.0", "The maximum element is 0.0"),
                passes(new float[]{-0.0f}, "max = -0.0", "The maximum element is not 0.0"),
                passes(new float[]{}, "empty", "An empty array has no maximum element"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("maximumIsNotCases")
    void whenMaximumIsNot_thenOutcomeIsCorrect(final Case<float[]> testCase) {
        newTestCase(testCase)
                .expression(value -> value.maximumIsNot(0.0f))
                .name("maximumIsNot[0.0]")
                .expected("not[max = 0.0]")
                .run();
    }

    // -------------------------------------------------------------------------
    // sumIsNot
    // -------------------------------------------------------------------------

    private static Stream<Case<float[]>> sumIsNotCases() {
        return Stream.of(
                fails(new float[]{1.5f, 3.0f}, "sum = 4.5", "The sum of the elements is within 0.5 of 4.0"),
                passes(
                        new float[]{1.5f, 3.5f},
                        "sum = 5.0",
                        "The sum of the elements differs from 4.0 by more than 0.5"
                ),
                passes(new float[]{Float.NaN}, "sum = NaN", "The sum of the elements differs from 4.0 by more than 0.5"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("sumIsNotCases")
    void whenSumIsNot_thenOutcomeIsCorrect(final Case<float[]> testCase) {
        newTestCase(testCase)
                .expression(value -> value.sumIsNot(4.0, 0.5))
                .name("sumIsNot[4.0, 0.5]")
                .expected("not[sum within 0.5 of 4.0]")
                .run();
    }

    // -------------------------------------------------------------------------
    // isEqualTo
    // -------------------------------------------------------------------------

    private static Stream<Case<float[]>> isEqualToWithToleranceCases() {
        return Stream.of(
                passes(new float[] { 1.0f, 2.0f }, "[1.0, 2.0]", "Every element is within 0.5 of expected"),
                passes(new float[] { 1.5f, 1.5f }, "[1.5, 1.5]", "Every element is within 0.5 of expected"),
                fails(new float[] { 1.0f, 3.0f }, "[1.0, 3.0]", "Element 3.0 at index 1 is not within 0.5 of 2.0"),
                fails(new float[] { 1.0f, Float.NaN }, "[1.0, NaN]", "Element NaN at index 1 is not within 0.5 of 2.0"),
                fails(new float[] { 1.0f }, "[1.0]", "Size 1 is not equal to the expected size of 2"),
                fails(new float[0], "[]", "Size 0 is not equal to the expected size of 2"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isEqualToWithToleranceCases")
    void whenIsEqualToWithTolerance_thenOutcomeIsCorrect(final Case<float[]> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isEqualTo(new float[] { 1.0f, 2.0f }, 0.5f))
                .name("isEqualTo[[1.0, 2.0], 0.5]")
                .expected("[1.0, 2.0] +/- 0.5")
                .run();
    }

    @Test
    void givenNullArray_whenIsEqualToWithTolerance_thenFalse() {
        assertFalse(new FloatArrayValue(new float[] { 1.0f }).isEqualTo(null, 0.5f).evaluate(defaults()).isTrue());
    }

    @ParameterizedTest
    @ValueSource(floats = { -0.1f, Float.NaN })
    void givenInvalidTolerance_whenIsEqualTo_thenExceptionThrown(final float tolerance) {

        final FloatArrayValue value = new FloatArrayValue(new float[] { 1.0f });

        assertThrows(IllegalArgumentException.class, () -> value.isEqualTo(new float[] { 1.0f }, tolerance));
    }

    // -------------------------------------------------------------------------
    // isNotEqualTo
    // -------------------------------------------------------------------------

    private static Stream<Case<float[]>> isNotEqualToWithToleranceCases() {
        return Stream.of(
                fails(new float[] { 1.0f, 2.0f }, "[1.0, 2.0]", "Every element is within 0.5 of expected"),
                fails(new float[] { 1.5f, 1.5f }, "[1.5, 1.5]", "Every element is within 0.5 of expected"),
                passes(new float[] { 1.0f, 3.0f }, "[1.0, 3.0]", "Element 3.0 at index 1 is not within 0.5 of 2.0"),
                passes(new float[] { 1.0f, Float.NaN }, "[1.0, NaN]", "Element NaN at index 1 is not within 0.5 of 2.0"),
                passes(new float[] { 1.0f }, "[1.0]", "Size 1 is not equal to the expected size of 2"),
                passes(new float[0], "[]", "Size 0 is not equal to the expected size of 2"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isNotEqualToWithToleranceCases")
    void whenIsNotEqualToWithTolerance_thenOutcomeIsCorrect(final Case<float[]> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isNotEqualTo(new float[] { 1.0f, 2.0f }, 0.5f))
                .name("isNotEqualTo[[1.0, 2.0], 0.5]")
                .expected("not[[1.0, 2.0] +/- 0.5]")
                .run();
    }

    @Test
    void givenNullArray_whenIsNotEqualToWithTolerance_thenFalse() {
        assertFalse(new FloatArrayValue(new float[] { 1.0f }).isNotEqualTo(null, 0.5f).evaluate(defaults()).isTrue());
    }

    @ParameterizedTest
    @ValueSource(floats = { -0.1f, Float.NaN })
    void givenInvalidTolerance_whenIsNotEqualTo_thenExceptionThrown(final float tolerance) {

        final FloatArrayValue value = new FloatArrayValue(new float[] { 1.0f });

        assertThrows(IllegalArgumentException.class, () -> value.isNotEqualTo(new float[] { 1.0f }, tolerance));
    }

    // -------------------------------------------------------------------------
    // includesOnlyFinite
    // -------------------------------------------------------------------------

    private static Stream<Case<float[]>> includesOnlyFiniteCases() {
        return Stream.of(
                passes(new float[] { 1.0f, -0.0f }, "[1.0, -0.0]", "Every element is finite"),
                passes(new float[0], "[]", "Every element is finite"),
                fails(new float[] { 1.0f, Float.NaN }, "[1.0, NaN]", "Element NaN at index 1 is not finite"),
                fails(
                        new float[] { Float.POSITIVE_INFINITY },
                        "[Infinity]",
                        "Element Infinity at index 0 is not finite"
                ),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("includesOnlyFiniteCases")
    void whenIncludesOnlyFinite_thenOutcomeIsCorrect(final Case<float[]> testCase) {
        newTestCase(testCase)
                .expression(value -> value.includesOnlyFinite())
                .name("includesOnlyFinite")
                .expected("only finite elements")
                .run();
    }

    // -------------------------------------------------------------------------
    // doesNotIncludeOnlyFinite
    // -------------------------------------------------------------------------

    private static Stream<Case<float[]>> doesNotIncludeOnlyFiniteCases() {
        return Stream.of(
                fails(new float[] { 1.0f, -0.0f }, "[1.0, -0.0]", "Every element is finite"),
                fails(new float[0], "[]", "Every element is finite"),
                passes(new float[] { 1.0f, Float.NaN }, "[1.0, NaN]", "Element NaN at index 1 is not finite"),
                passes(
                        new float[] { Float.POSITIVE_INFINITY },
                        "[Infinity]",
                        "Element Infinity at index 0 is not finite"
                ),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("doesNotIncludeOnlyFiniteCases")
    void whenDoesNotIncludeOnlyFinite_thenOutcomeIsCorrect(final Case<float[]> testCase) {
        newTestCase(testCase)
                .expression(value -> value.doesNotIncludeOnlyFinite())
                .name("doesNotIncludeOnlyFinite")
                .expected("not only finite elements")
                .run();
    }
}
