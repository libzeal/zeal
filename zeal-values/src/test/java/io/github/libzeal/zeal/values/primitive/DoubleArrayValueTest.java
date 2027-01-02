package io.github.libzeal.zeal.values.primitive;

import io.github.libzeal.zeal.values.BaseValueTest;
import io.github.libzeal.zeal.values.core.test.Case;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.stream.Stream;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static io.github.libzeal.zeal.values.core.test.Case.fails;
import static io.github.libzeal.zeal.values.core.test.Case.passes;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class DoubleArrayValueTest extends BaseValueTest<double[], DoubleArrayValue> {

    // Arrays use identity for equals, hashCode, and toString, so the same instances must be returned each time
    private static final double[] VALUE_A = {1};
    private static final double[] VALUE_B = {2};

    @Override
    protected DoubleArrayValue expression(final double[] value) {
        return new DoubleArrayValue(value);
    }

    @Override
    protected double[] nonNullValueA() {
        return VALUE_A;
    }

    @Override
    protected double[] nonNullValueB() {
        return VALUE_B;
    }

    // -------------------------------------------------------------------------
    // includes
    // -------------------------------------------------------------------------

    @Test
    void givenIncluded_whenIncludes_thenTrue() {
        newTestCase()
                .subject(new double[]{1, 2})
                .expression(value -> value.includes(2.0))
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

    private static Stream<Arguments> sumIsCases() {
        return Stream.of(
                arguments(
                        4.0,
                        0.0,
                        passes(new double[]{1.5, 2.5}, "sum = 4.0", "The sum of the elements is within 0.0 of 4.0")
                ),
                arguments(
                        0.3,
                        0.0,
                        fails(
                                new double[]{0.1, 0.2},
                                "sum = 0.30000000000000004",
                                "The sum of the elements differs from 0.3 by more than 0.0"
                        )
                ),
                // NaN is never within a tolerance
                arguments(
                        1.0,
                        100.0,
                        fails(
                                new double[]{1, Double.NaN},
                                "sum = NaN",
                                "The sum of the elements differs from 1.0 by more than 100.0"
                        )
                ),
                arguments(
                        0.0,
                        0.0,
                        passes(new double[]{}, "sum = 0.0", "The sum of the elements is within 0.0 of 0.0")
                ),
                arguments(0.0, 0.0, fails(null, "(null)"))
        );
    }

    @ParameterizedTest(name = "{0}, {1}, {2}")
    @MethodSource("sumIsCases")
    void whenSumIs_thenOutcomeIsCorrect(final double sum, final double tolerance, final Case<double[]> testCase) {
        newTestCase(testCase)
                .expression(value -> value.sumIs(sum, tolerance))
                .name("sumIs[" + sum + ", " + tolerance + "]")
                .expected("sum within " + tolerance + " of " + sum)
                .run();
    }

    @Test
    void givenInexactSumWithinTolerance_whenSumIs_thenTrue() {
        newTestCase()
                .subject(new double[]{0.1, 0.2})
                .expression(value -> value.sumIs(0.3, 1e-9))
                .result(true)
                .name("sumIs[0.3, 1.0E-9]")
                .expected("sum within 1.0E-9 of 0.3")
                .actual("sum = 0.30000000000000004")
                .hint("The sum of the elements is within 1.0E-9 of 0.3")
                .run();
    }

    @Test
    void givenNegativeTolerance_whenSumIs_thenExceptionThrown() {

        final DoubleArrayValue value = new DoubleArrayValue(new double[]{1});

        assertThrows(IllegalArgumentException.class, () -> value.sumIs(1.0, -0.1));
    }

    @Test
    void givenNaNTolerance_whenSumIs_thenExceptionThrown() {

        final DoubleArrayValue value = new DoubleArrayValue(new double[]{1});

        assertThrows(IllegalArgumentException.class, () -> value.sumIs(1.0, Double.NaN));
    }

    // -------------------------------------------------------------------------
    // minimumIs
    // -------------------------------------------------------------------------

    private static Stream<Arguments> minimumIsCases() {
        return Stream.of(
                arguments(-1.5, passes(new double[]{2.5, -1.5}, "min = -1.5", "The minimum element is -1.5")),
                // NaN is ignored
                arguments(1.0, passes(new double[]{Double.NaN, 1}, "min = 1.0", "The minimum element is 1.0")),
                // Negative zero is less than positive zero
                arguments(0.0, fails(new double[]{0.0, -0.0}, "min = -0.0", "The minimum element is not 0.0"))
        );
    }

    @ParameterizedTest(name = "{0}, {1}")
    @MethodSource("minimumIsCases")
    void whenMinimumIs_thenOutcomeIsCorrect(final double minimum, final Case<double[]> testCase) {
        newTestCase(testCase)
                .expression(value -> value.minimumIs(minimum))
                .name("minimumIs[" + minimum + "]")
                .expected("min = " + minimum)
                .run();
    }

    @Test
    void givenDifferentMin_whenMinimumIs_thenFalse() {
        newTestCase()
                .subject(new double[]{0.5, 0.25})
                .expression(value -> value.minimumIs(0.5))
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
    void givenNaNElement_whenMaxIsNaN_thenTrue() {
        newTestCase()
                .subject(new double[]{1, Double.NaN})
                .expression(value -> value.maximumIs(Double.NaN))
                .result(true)
                .name("maximumIs[NaN]")
                .expected("max = NaN")
                .actual("max = NaN")
                .hint("The maximum element is NaN")
                .run();
    }

    @Test
    void givenEmpty_whenMaximumIs_thenFalse() {
        newTestCase()
                .subject(new double[]{})
                .expression(value -> value.maximumIs(0.0))
                .result(false)
                .name("maximumIs[0.0]")
                .expected("max = 0.0")
                .actual("empty")
                .hint("An empty array has no maximum element")
                .run();
    }

    @Test
    void givenDifferentMax_whenMaximumIs_thenFalse() {
        newTestCase()
                .subject(new double[]{0.5, 0.25})
                .expression(value -> value.maximumIs(0.25))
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
                .subject(new double[]{-0.0, 0.0, 1, Double.NaN})
                .expression(BaseNumericArrayValue::isAscending)
                .result(true)
                .name("isAscending")
                .expected("ascending")
                .actual("ascending")
                .hint("All elements are in ascending order")
                .run();
    }

    @Test
    void givenNaNFirst_whenIsAscending_thenFalse() {
        newTestCase()
                .subject(new double[]{Double.NaN, 1})
                .expression(BaseNumericArrayValue::isAscending)
                .result(false)
                .name("isAscending")
                .expected("ascending")
                .actual("not ascending")
                .hint("Element NaN at index 0 is greater than element 1.0 at index 1")
                .run();
    }

    // -------------------------------------------------------------------------
    // isDescending
    // -------------------------------------------------------------------------

    @Test
    void givenDescending_whenIsDescending_thenTrue() {
        newTestCase()
                .subject(new double[]{2.5, 1.5, -1})
                .expression(BaseNumericArrayValue::isDescending)
                .result(true)
                .name("isDescending")
                .expected("descending")
                .actual("descending")
                .hint("All elements are in descending order")
                .run();
    }

    // -------------------------------------------------------------------------
    // minimumIsNot
    // -------------------------------------------------------------------------

    private static Stream<Case<double[]>> minimumIsNotCases() {
        return Stream.of(
                fails(new double[]{0.0}, "min = 0.0", "The minimum element is 0.0"),
                passes(new double[]{-0.0}, "min = -0.0", "The minimum element is not 0.0"),
                passes(new double[]{}, "empty", "An empty array has no minimum element"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("minimumIsNotCases")
    void whenMinimumIsNot_thenOutcomeIsCorrect(final Case<double[]> testCase) {
        newTestCase(testCase)
                .expression(value -> value.minimumIsNot(0.0))
                .name("minimumIsNot[0.0]")
                .expected("not[min = 0.0]")
                .run();
    }

    // -------------------------------------------------------------------------
    // maximumIsNot
    // -------------------------------------------------------------------------

    private static Stream<Case<double[]>> maximumIsNotCases() {
        return Stream.of(
                fails(new double[]{0.0}, "max = 0.0", "The maximum element is 0.0"),
                passes(new double[]{-0.0}, "max = -0.0", "The maximum element is not 0.0"),
                passes(new double[]{}, "empty", "An empty array has no maximum element"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("maximumIsNotCases")
    void whenMaximumIsNot_thenOutcomeIsCorrect(final Case<double[]> testCase) {
        newTestCase(testCase)
                .expression(value -> value.maximumIsNot(0.0))
                .name("maximumIsNot[0.0]")
                .expected("not[max = 0.0]")
                .run();
    }

    // -------------------------------------------------------------------------
    // sumIsNot
    // -------------------------------------------------------------------------

    private static Stream<Case<double[]>> sumIsNotCases() {
        return Stream.of(
                fails(new double[]{1.5, 3.0}, "sum = 4.5", "The sum of the elements is within 0.5 of 4.0"),
                passes(new double[]{1.5, 3.5}, "sum = 5.0", "The sum of the elements differs from 4.0 by more than 0.5"),
                passes(
                        new double[]{Double.NaN},
                        "sum = NaN",
                        "The sum of the elements differs from 4.0 by more than 0.5"
                ),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("sumIsNotCases")
    void whenSumIsNot_thenOutcomeIsCorrect(final Case<double[]> testCase) {
        newTestCase(testCase)
                .expression(value -> value.sumIsNot(4.0, 0.5))
                .name("sumIsNot[4.0, 0.5]")
                .expected("not[sum within 0.5 of 4.0]")
                .run();
    }

    // -------------------------------------------------------------------------
    // isEqualTo
    // -------------------------------------------------------------------------

    private static Stream<Case<double[]>> isEqualToWithToleranceCases() {
        return Stream.of(
                passes(new double[] { 1.0, 2.0 }, "[1.0, 2.0]", "Every element is within 0.5 of expected"),
                passes(new double[] { 1.5, 1.5 }, "[1.5, 1.5]", "Every element is within 0.5 of expected"),
                fails(new double[] { 1.0, 3.0 }, "[1.0, 3.0]", "Element 3.0 at index 1 is not within 0.5 of 2.0"),
                fails(new double[] { 1.0, Double.NaN }, "[1.0, NaN]", "Element NaN at index 1 is not within 0.5 of 2.0"),
                fails(new double[] { 1.0 }, "[1.0]", "Size 1 is not equal to the expected size of 2"),
                fails(new double[0], "[]", "Size 0 is not equal to the expected size of 2"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isEqualToWithToleranceCases")
    void whenIsEqualToWithTolerance_thenOutcomeIsCorrect(final Case<double[]> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isEqualTo(new double[] { 1.0, 2.0 }, 0.5))
                .name("isEqualTo[[1.0, 2.0], 0.5]")
                .expected("[1.0, 2.0] +/- 0.5")
                .run();
    }

    @Test
    void givenNullArray_whenIsEqualToWithTolerance_thenFalse() {
        assertFalse(new DoubleArrayValue(new double[] { 1.0 }).isEqualTo(null, 0.5).evaluate(defaults()).isTrue());
    }

    @ParameterizedTest
    @ValueSource(doubles = { -0.1, Double.NaN })
    void givenInvalidTolerance_whenIsEqualTo_thenExceptionThrown(final double tolerance) {

        final DoubleArrayValue value = new DoubleArrayValue(new double[] { 1.0 });

        assertThrows(IllegalArgumentException.class, () -> value.isEqualTo(new double[] { 1.0 }, tolerance));
    }

    // -------------------------------------------------------------------------
    // isNotEqualTo
    // -------------------------------------------------------------------------

    private static Stream<Case<double[]>> isNotEqualToWithToleranceCases() {
        return Stream.of(
                fails(new double[] { 1.0, 2.0 }, "[1.0, 2.0]", "Every element is within 0.5 of expected"),
                fails(new double[] { 1.5, 1.5 }, "[1.5, 1.5]", "Every element is within 0.5 of expected"),
                passes(new double[] { 1.0, 3.0 }, "[1.0, 3.0]", "Element 3.0 at index 1 is not within 0.5 of 2.0"),
                passes(
                        new double[] { 1.0, Double.NaN },
                        "[1.0, NaN]",
                        "Element NaN at index 1 is not within 0.5 of 2.0"
                ),
                passes(new double[] { 1.0 }, "[1.0]", "Size 1 is not equal to the expected size of 2"),
                passes(new double[0], "[]", "Size 0 is not equal to the expected size of 2"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isNotEqualToWithToleranceCases")
    void whenIsNotEqualToWithTolerance_thenOutcomeIsCorrect(final Case<double[]> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isNotEqualTo(new double[] { 1.0, 2.0 }, 0.5))
                .name("isNotEqualTo[[1.0, 2.0], 0.5]")
                .expected("not[[1.0, 2.0] +/- 0.5]")
                .run();
    }

    @Test
    void givenNullArray_whenIsNotEqualToWithTolerance_thenFalse() {
        assertFalse(new DoubleArrayValue(new double[] { 1.0 }).isNotEqualTo(null, 0.5).evaluate(defaults()).isTrue());
    }

    @ParameterizedTest
    @ValueSource(doubles = { -0.1, Double.NaN })
    void givenInvalidTolerance_whenIsNotEqualTo_thenExceptionThrown(final double tolerance) {

        final DoubleArrayValue value = new DoubleArrayValue(new double[] { 1.0 });

        assertThrows(IllegalArgumentException.class, () -> value.isNotEqualTo(new double[] { 1.0 }, tolerance));
    }

    // -------------------------------------------------------------------------
    // includesOnlyFinite
    // -------------------------------------------------------------------------

    private static Stream<Case<double[]>> includesOnlyFiniteCases() {
        return Stream.of(
                passes(new double[] { 1.0, -0.0 }, "[1.0, -0.0]", "Every element is finite"),
                passes(new double[0], "[]", "Every element is finite"),
                fails(new double[] { 1.0, Double.NaN }, "[1.0, NaN]", "Element NaN at index 1 is not finite"),
                fails(
                        new double[] { Double.POSITIVE_INFINITY },
                        "[Infinity]",
                        "Element Infinity at index 0 is not finite"
                ),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("includesOnlyFiniteCases")
    void whenIncludesOnlyFinite_thenOutcomeIsCorrect(final Case<double[]> testCase) {
        newTestCase(testCase)
                .expression(value -> value.includesOnlyFinite())
                .name("includesOnlyFinite")
                .expected("only finite elements")
                .run();
    }

    // -------------------------------------------------------------------------
    // doesNotIncludeOnlyFinite
    // -------------------------------------------------------------------------

    private static Stream<Case<double[]>> doesNotIncludeOnlyFiniteCases() {
        return Stream.of(
                fails(new double[] { 1.0, -0.0 }, "[1.0, -0.0]", "Every element is finite"),
                fails(new double[0], "[]", "Every element is finite"),
                passes(new double[] { 1.0, Double.NaN }, "[1.0, NaN]", "Element NaN at index 1 is not finite"),
                passes(
                        new double[] { Double.POSITIVE_INFINITY },
                        "[Infinity]",
                        "Element Infinity at index 0 is not finite"
                ),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("doesNotIncludeOnlyFiniteCases")
    void whenDoesNotIncludeOnlyFinite_thenOutcomeIsCorrect(final Case<double[]> testCase) {
        newTestCase(testCase)
                .expression(value -> value.doesNotIncludeOnlyFinite())
                .name("doesNotIncludeOnlyFinite")
                .expected("not only finite elements")
                .run();
    }
}
