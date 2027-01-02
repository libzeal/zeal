package io.github.libzeal.zeal.values.core;

import io.github.libzeal.zeal.values.core.test.Case;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static io.github.libzeal.zeal.values.core.test.Case.fails;
import static io.github.libzeal.zeal.values.core.test.Case.passes;
import static io.github.libzeal.zeal.values.core.test.Described.described;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DoubleValueTest extends BaseNumberValueTest<Double, DoubleValue> {

    @Override
    protected DoubleValue expression(final Double value) {
        return new DoubleValue(value);
    }

    @Override
    protected Double exampleNegativeValue() {
        return -1.0;
    }

    @Override
    protected Double exampleZeroValue() {
        return 0.0;
    }

    @Override
    protected Double examplePositiveValue() {
        return 1.0;
    }

    @Override
    protected Double exampleMaximumValue() {
        return Double.MAX_VALUE;
    }

    @Override
    protected Double exampleMinimumValue() {
        return -Double.MAX_VALUE;
    }

    // -------------------------------------------------------------------------
    // isEqualTo
    // -------------------------------------------------------------------------

    private static Stream<Case<Double>> isEqualToWithToleranceCases() {
        return Stream.of(
                fails(-0.1, described(-0.1), "Subject is not within 1.0 of 1.0"),
                passes(0.0, described(0.0), "Subject is within 1.0 of 1.0"),
                passes(0.1, described(0.1), "Subject is within 1.0 of 1.0"),
                passes(1.9, described(1.9), "Subject is within 1.0 of 1.0"),
                passes(2.0, described(2.0), "Subject is within 1.0 of 1.0"),
                fails(2.1, described(2.1), "Subject is not within 1.0 of 1.0")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isEqualToWithToleranceCases")
    void whenIsEqualToWithTolerance_thenOutcomeIsCorrect(final Case<Double> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isEqualTo(1.0, 1.0))
                .name("isEqualTo[1.0, 1.0]")
                .expected("1.0 +/- 1.0")
                .run();
    }

    // -------------------------------------------------------------------------
    // isFinite
    // -------------------------------------------------------------------------

    private static Stream<Case<Double>> isFiniteCases() {
        return Stream.of(
                fails(Double.POSITIVE_INFINITY, described(Double.POSITIVE_INFINITY)),
                fails(Double.NEGATIVE_INFINITY, described(Double.NEGATIVE_INFINITY)),
                passes(0.0, described(0.0))
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isFiniteCases")
    void whenIsFinite_thenOutcomeIsCorrect(final Case<Double> testCase) {
        newTestCase(testCase)
                .expression(DoubleValue::isFinite)
                .name("isFinite")
                .expected("finite")
                .run();
    }

    // -------------------------------------------------------------------------
    // isInfinite
    // -------------------------------------------------------------------------

    private static Stream<Case<Double>> isInfiniteCases() {
        return Stream.of(
                passes(Double.POSITIVE_INFINITY, described(Double.POSITIVE_INFINITY)),
                passes(Double.NEGATIVE_INFINITY, described(Double.NEGATIVE_INFINITY)),
                fails(0.0, described(0.0))
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isInfiniteCases")
    void whenIsInfinite_thenOutcomeIsCorrect(final Case<Double> testCase) {
        newTestCase(testCase)
                .expression(DoubleValue::isInfinite)
                .name("isInfinite")
                .expected("infinite")
                .run();
    }

    // -------------------------------------------------------------------------
    // isNaN
    // -------------------------------------------------------------------------

    @Test
    void givenNaN_whenIsNaN_thenTrue() {
        newTestCase()
                .subject(Double.NaN)
                .expression(DoubleValue::isNaN)
                .result(true)
                .name("isNaN")
                .expected("NaN")
                .actual(described(Double.NaN))
                .run();
    }

    @Test
    void givenZero_whenIsNaN_thenFalse() {
        newTestCase()
                .subject(exampleZeroValue())
                .expression(DoubleValue::isNaN)
                .result(false)
                .name("isNaN")
                .expected("NaN")
                .actual(described(exampleZeroValue()))
                .run();
    }

    // -------------------------------------------------------------------------
    // isMinValue
    // -------------------------------------------------------------------------

    @Test
    void givenSmallestPositive_whenIsMinValue_thenFalse() {
        newTestCase()
                .subject(Double.MIN_VALUE)
                .expression(DoubleValue::isMinValue)
                .result(false)
                .name("isMinValue")
                .expected(String.valueOf(-Double.MAX_VALUE))
                .actual(String.valueOf(Double.MIN_VALUE))
                .run();
    }

    @Test
    void givenNegativeMax_whenIsMinValue_thenTrue() {
        newTestCase()
                .subject(-Double.MAX_VALUE)
                .expression(DoubleValue::isMinValue)
                .result(true)
                .name("isMinValue")
                .expected(String.valueOf(-Double.MAX_VALUE))
                .actual(String.valueOf(-Double.MAX_VALUE))
                .run();
    }

    // -------------------------------------------------------------------------
    // isPositive
    // -------------------------------------------------------------------------

    @Test
    void givenNaN_whenIsPositive_thenFalse() {
        newTestCase()
                .subject(Double.NaN)
                .expression(DoubleValue::isPositive)
                .result(false)
                .name("isPositive")
                .expected("> 0.0")
                .actual("NaN")
                .run();
    }

    // -------------------------------------------------------------------------
    // isNegative
    // -------------------------------------------------------------------------

    @Test
    void givenNegativeZero_whenIsNegative_thenFalse() {
        newTestCase()
                .subject(-0.0)
                .expression(DoubleValue::isNegative)
                .result(false)
                .name("isNegative")
                .expected("< 0.0")
                .actual("-0.0")
                .run();
    }

    // -------------------------------------------------------------------------
    // isBetween
    // -------------------------------------------------------------------------

    private static Stream<Case<Double>> isBetweenSpecialCases() {

        final String within = " is between the lower bound of 0.0 and the upper bound of 1.0";

        return Stream.of(
                passes(0.0, "0.0", "0.0" + within),
                passes(-0.0, "-0.0", "-0.0" + within),
                fails(Double.NaN, "NaN", "NaN is not between any bounds"),
                fails(Double.POSITIVE_INFINITY, "Infinity", "Infinity is greater than the upper bound of 1.0"),
                fails(Double.NEGATIVE_INFINITY, "-Infinity", "-Infinity is less than the lower bound of 0.0")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isBetweenSpecialCases")
    void givenSpecialValue_whenIsBetween_thenOutcomeIsCorrect(final Case<Double> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isBetween(0.0, 1.0))
                .name("isBetween[0.0, 1.0]")
                .expected("0.0 to 1.0")
                .run();
    }

    @Test
    void givenNaNBound_whenIsBetween_thenThrows() {

        final DoubleValue value = expression(0.5);

        assertThrows(IllegalArgumentException.class, () -> value.isBetween(Double.NaN, 1.0));
        assertThrows(IllegalArgumentException.class, () -> value.isBetween(0.0, Double.NaN));
    }

    // -------------------------------------------------------------------------
    // isNotBetween
    // -------------------------------------------------------------------------

    private static Stream<Case<Double>> isNotBetweenSpecialCases() {

        final String within = " is between the lower bound of 0.0 and the upper bound of 1.0";

        return Stream.of(
                fails(0.0, "0.0", "0.0" + within),
                fails(-0.0, "-0.0", "-0.0" + within),
                passes(Double.NaN, "NaN", "NaN is not between any bounds"),
                passes(Double.POSITIVE_INFINITY, "Infinity", "Infinity is greater than the upper bound of 1.0"),
                passes(Double.NEGATIVE_INFINITY, "-Infinity", "-Infinity is less than the lower bound of 0.0")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isNotBetweenSpecialCases")
    void givenSpecialValue_whenIsNotBetween_thenOutcomeIsCorrect(final Case<Double> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isNotBetween(0.0, 1.0))
                .name("isNotBetween[0.0, 1.0]")
                .expected("not[0.0 to 1.0]")
                .run();
    }

    @Test
    void givenNaNBound_whenIsNotBetween_thenThrows() {

        final DoubleValue value = expression(0.5);

        assertThrows(IllegalArgumentException.class, () -> value.isNotBetween(Double.NaN, 1.0));
        assertThrows(IllegalArgumentException.class, () -> value.isNotBetween(0.0, Double.NaN));
    }

    // -------------------------------------------------------------------------
    // isNotEqualTo
    // -------------------------------------------------------------------------

    private static Stream<Case<Double>> isNotEqualToWithToleranceCases() {
        return Stream.of(
                passes(-0.1, "-0.1", "Subject is not within 1.0 of 1.0"),
                fails(0.0, "0.0", "Subject is within 1.0 of 1.0"),
                fails(2.0, "2.0", "Subject is within 1.0 of 1.0"),
                passes(2.1, "2.1", "Subject is not within 1.0 of 1.0"),
                passes(Double.NaN, "NaN", "Subject is not within 1.0 of 1.0"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isNotEqualToWithToleranceCases")
    void whenIsNotEqualToWithTolerance_thenOutcomeIsCorrect(final Case<Double> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isNotEqualTo(1.0, 1.0))
                .name("isNotEqualTo[1.0, 1.0]")
                .expected("not[1.0 +/- 1.0]")
                .run();
    }

    // -------------------------------------------------------------------------
    // isNotFinite
    // -------------------------------------------------------------------------

    private static Stream<Case<Double>> isNotFiniteCases() {
        return Stream.of(
                fails(1.0, "1.0"),
                passes(Double.NaN, "NaN"),
                passes(Double.POSITIVE_INFINITY, "Infinity"),
                passes(Double.NEGATIVE_INFINITY, "-Infinity"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isNotFiniteCases")
    void whenIsNotFinite_thenOutcomeIsCorrect(final Case<Double> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isNotFinite())
                .name("isNotFinite")
                .expected("not[finite]")
                .run();
    }

    // -------------------------------------------------------------------------
    // isNotInfinite
    // -------------------------------------------------------------------------

    private static Stream<Case<Double>> isNotInfiniteCases() {
        return Stream.of(
                passes(1.0, "1.0"),
                passes(Double.NaN, "NaN"),
                fails(Double.POSITIVE_INFINITY, "Infinity"),
                fails(Double.NEGATIVE_INFINITY, "-Infinity"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isNotInfiniteCases")
    void whenIsNotInfinite_thenOutcomeIsCorrect(final Case<Double> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isNotInfinite())
                .name("isNotInfinite")
                .expected("not[infinite]")
                .run();
    }

    // -------------------------------------------------------------------------
    // isNotNaN
    // -------------------------------------------------------------------------

    private static Stream<Case<Double>> isNotNaNCases() {
        return Stream.of(
                passes(1.0, "1.0"),
                fails(Double.NaN, "NaN"),
                passes(Double.POSITIVE_INFINITY, "Infinity"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isNotNaNCases")
    void whenIsNotNaN_thenOutcomeIsCorrect(final Case<Double> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isNotNaN())
                .name("isNotNaN")
                .expected("not[NaN]")
                .run();
    }

    // -------------------------------------------------------------------------
    // isWholeNumber
    // -------------------------------------------------------------------------

    private static Stream<Case<Double>> isWholeNumberCases() {
        return Stream.of(
                passes(2.0, "2.0"),
                passes(-0.0, "-0.0"),
                passes(-3.0, "-3.0"),
                fails(2.5, "2.5"),
                fails(-0.1, "-0.1"),
                fails(Double.NaN, "NaN"),
                fails(Double.POSITIVE_INFINITY, "Infinity"),
                fails(Double.NEGATIVE_INFINITY, "-Infinity"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isWholeNumberCases")
    void whenIsWholeNumber_thenOutcomeIsCorrect(final Case<Double> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isWholeNumber())
                .name("isWholeNumber")
                .expected("a whole number")
                .run();
    }

    // -------------------------------------------------------------------------
    // isNotWholeNumber
    // -------------------------------------------------------------------------

    private static Stream<Case<Double>> isNotWholeNumberCases() {
        return Stream.of(
                fails(2.0, "2.0"),
                fails(-0.0, "-0.0"),
                fails(-3.0, "-3.0"),
                passes(2.5, "2.5"),
                passes(-0.1, "-0.1"),
                passes(Double.NaN, "NaN"),
                passes(Double.POSITIVE_INFINITY, "Infinity"),
                passes(Double.NEGATIVE_INFINITY, "-Infinity"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isNotWholeNumberCases")
    void whenIsNotWholeNumber_thenOutcomeIsCorrect(final Case<Double> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isNotWholeNumber())
                .name("isNotWholeNumber")
                .expected("not a whole number")
                .run();
    }
}
