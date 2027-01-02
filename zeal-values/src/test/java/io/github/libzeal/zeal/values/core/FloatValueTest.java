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

class FloatValueTest extends BaseNumberValueTest<Float, FloatValue> {

    @Override
    protected FloatValue expression(final Float value) {
        return new FloatValue(value);
    }

    @Override
    protected Float exampleNegativeValue() {
        return -1.0f;
    }

    @Override
    protected Float exampleZeroValue() {
        return 0.0f;
    }

    @Override
    protected Float examplePositiveValue() {
        return 1.0f;
    }

    @Override
    protected Float exampleMaximumValue() {
        return Float.MAX_VALUE;
    }

    @Override
    protected Float exampleMinimumValue() {
        return -Float.MAX_VALUE;
    }

    // -------------------------------------------------------------------------
    // isEqualTo
    // -------------------------------------------------------------------------

    private static Stream<Case<Float>> isEqualToWithToleranceCases() {
        return Stream.of(
                fails(-0.1f, described(-0.1f), "Subject is not within 1.0 of 1.0"),
                passes(0.0f, described(0.0f), "Subject is within 1.0 of 1.0"),
                passes(0.1f, described(0.1f), "Subject is within 1.0 of 1.0"),
                passes(1.9f, described(1.9f), "Subject is within 1.0 of 1.0"),
                passes(2.0f, described(2.0f), "Subject is within 1.0 of 1.0"),
                fails(2.1f, described(2.1f), "Subject is not within 1.0 of 1.0")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isEqualToWithToleranceCases")
    void whenIsEqualToWithTolerance_thenOutcomeIsCorrect(final Case<Float> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isEqualTo(1.0f, 1.0f))
                .name("isEqualTo[1.0, 1.0]")
                .expected("1.0 +/- 1.0")
                .run();
    }

    @Test
    void givenDifferenceRoundedToDeltaInFloat_whenIsEqualToWithTolerance_thenTrue() {
        newTestCase()
                .subject(1.07f)
                .expression(value -> value.isEqualTo(0.1f, 0.97f))
                .result(true)
                .name("isEqualTo[0.1, 0.97]")
                .expected("0.1 +/- 0.97")
                .actual(described(1.07f))
                .hint("Subject is within 0.97 of 0.1")
                .run();
    }

    // -------------------------------------------------------------------------
    // isFinite
    // -------------------------------------------------------------------------

    private static Stream<Case<Float>> isFiniteCases() {
        return Stream.of(
                fails(Float.POSITIVE_INFINITY, described(Float.POSITIVE_INFINITY)),
                fails(Float.NEGATIVE_INFINITY, described(Float.NEGATIVE_INFINITY)),
                passes(0.0f, described(0.0f))
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isFiniteCases")
    void whenIsFinite_thenOutcomeIsCorrect(final Case<Float> testCase) {
        newTestCase(testCase)
                .expression(FloatValue::isFinite)
                .name("isFinite")
                .expected("finite")
                .run();
    }

    // -------------------------------------------------------------------------
    // isInfinite
    // -------------------------------------------------------------------------

    private static Stream<Case<Float>> isInfiniteCases() {
        return Stream.of(
                passes(Float.POSITIVE_INFINITY, described(Float.POSITIVE_INFINITY)),
                passes(Float.NEGATIVE_INFINITY, described(Float.NEGATIVE_INFINITY)),
                fails(0.0f, described(0.0f))
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isInfiniteCases")
    void whenIsInfinite_thenOutcomeIsCorrect(final Case<Float> testCase) {
        newTestCase(testCase)
                .expression(FloatValue::isInfinite)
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
                .subject(Float.NaN)
                .expression(FloatValue::isNaN)
                .result(true)
                .name("isNaN")
                .expected("NaN")
                .actual(described(Float.NaN))
                .run();
    }

    @Test
    void givenZero_whenIsNaN_thenFalse() {
        newTestCase()
                .subject(exampleZeroValue())
                .expression(FloatValue::isNaN)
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
                .subject(Float.MIN_VALUE)
                .expression(FloatValue::isMinValue)
                .result(false)
                .name("isMinValue")
                .expected(String.valueOf(-Float.MAX_VALUE))
                .actual(String.valueOf(Float.MIN_VALUE))
                .run();
    }

    @Test
    void givenNegativeMax_whenIsMinValue_thenTrue() {
        newTestCase()
                .subject(-Float.MAX_VALUE)
                .expression(FloatValue::isMinValue)
                .result(true)
                .name("isMinValue")
                .expected(String.valueOf(-Float.MAX_VALUE))
                .actual(String.valueOf(-Float.MAX_VALUE))
                .run();
    }

    // -------------------------------------------------------------------------
    // isPositive
    // -------------------------------------------------------------------------

    @Test
    void givenNaN_whenIsPositive_thenFalse() {
        newTestCase()
                .subject(Float.NaN)
                .expression(FloatValue::isPositive)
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
                .subject(-0.0f)
                .expression(FloatValue::isNegative)
                .result(false)
                .name("isNegative")
                .expected("< 0.0")
                .actual("-0.0")
                .run();
    }

    // -------------------------------------------------------------------------
    // isBetween
    // -------------------------------------------------------------------------

    private static Stream<Case<Float>> isBetweenSpecialCases() {

        final String within = " is between the lower bound of 0.0 and the upper bound of 1.0";

        return Stream.of(
                passes(0.0F, "0.0", "0.0" + within),
                passes(-0.0F, "-0.0", "-0.0" + within),
                fails(Float.NaN, "NaN", "NaN is not between any bounds"),
                fails(Float.POSITIVE_INFINITY, "Infinity", "Infinity is greater than the upper bound of 1.0"),
                fails(Float.NEGATIVE_INFINITY, "-Infinity", "-Infinity is less than the lower bound of 0.0")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isBetweenSpecialCases")
    void givenSpecialValue_whenIsBetween_thenOutcomeIsCorrect(final Case<Float> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isBetween(0.0F, 1.0F))
                .name("isBetween[0.0, 1.0]")
                .expected("0.0 to 1.0")
                .run();
    }

    @Test
    void givenNaNBound_whenIsBetween_thenThrows() {

        final FloatValue value = expression(0.5F);

        assertThrows(IllegalArgumentException.class, () -> value.isBetween(Float.NaN, 1.0F));
        assertThrows(IllegalArgumentException.class, () -> value.isBetween(0.0F, Float.NaN));
    }

    // -------------------------------------------------------------------------
    // isNotBetween
    // -------------------------------------------------------------------------

    private static Stream<Case<Float>> isNotBetweenSpecialCases() {

        final String within = " is between the lower bound of 0.0 and the upper bound of 1.0";

        return Stream.of(
                fails(0.0F, "0.0", "0.0" + within),
                fails(-0.0F, "-0.0", "-0.0" + within),
                passes(Float.NaN, "NaN", "NaN is not between any bounds"),
                passes(Float.POSITIVE_INFINITY, "Infinity", "Infinity is greater than the upper bound of 1.0"),
                passes(Float.NEGATIVE_INFINITY, "-Infinity", "-Infinity is less than the lower bound of 0.0")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isNotBetweenSpecialCases")
    void givenSpecialValue_whenIsNotBetween_thenOutcomeIsCorrect(final Case<Float> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isNotBetween(0.0F, 1.0F))
                .name("isNotBetween[0.0, 1.0]")
                .expected("not[0.0 to 1.0]")
                .run();
    }

    @Test
    void givenNaNBound_whenIsNotBetween_thenThrows() {

        final FloatValue value = expression(0.5F);

        assertThrows(IllegalArgumentException.class, () -> value.isNotBetween(Float.NaN, 1.0F));
        assertThrows(IllegalArgumentException.class, () -> value.isNotBetween(0.0F, Float.NaN));
    }

    // -------------------------------------------------------------------------
    // isNotEqualTo
    // -------------------------------------------------------------------------

    private static Stream<Case<Float>> isNotEqualToWithToleranceCases() {
        return Stream.of(
                passes(-0.1f, "-0.1", "Subject is not within 1.0 of 1.0"),
                fails(0.0f, "0.0", "Subject is within 1.0 of 1.0"),
                fails(2.0f, "2.0", "Subject is within 1.0 of 1.0"),
                passes(2.1f, "2.1", "Subject is not within 1.0 of 1.0"),
                passes(Float.NaN, "NaN", "Subject is not within 1.0 of 1.0"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isNotEqualToWithToleranceCases")
    void whenIsNotEqualToWithTolerance_thenOutcomeIsCorrect(final Case<Float> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isNotEqualTo(1.0f, 1.0f))
                .name("isNotEqualTo[1.0, 1.0]")
                .expected("not[1.0 +/- 1.0]")
                .run();
    }

    // -------------------------------------------------------------------------
    // isNotFinite
    // -------------------------------------------------------------------------

    private static Stream<Case<Float>> isNotFiniteCases() {
        return Stream.of(
                fails(1.0f, "1.0"),
                passes(Float.NaN, "NaN"),
                passes(Float.POSITIVE_INFINITY, "Infinity"),
                passes(Float.NEGATIVE_INFINITY, "-Infinity"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isNotFiniteCases")
    void whenIsNotFinite_thenOutcomeIsCorrect(final Case<Float> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isNotFinite())
                .name("isNotFinite")
                .expected("not[finite]")
                .run();
    }

    // -------------------------------------------------------------------------
    // isNotInfinite
    // -------------------------------------------------------------------------

    private static Stream<Case<Float>> isNotInfiniteCases() {
        return Stream.of(
                passes(1.0f, "1.0"),
                passes(Float.NaN, "NaN"),
                fails(Float.POSITIVE_INFINITY, "Infinity"),
                fails(Float.NEGATIVE_INFINITY, "-Infinity"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isNotInfiniteCases")
    void whenIsNotInfinite_thenOutcomeIsCorrect(final Case<Float> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isNotInfinite())
                .name("isNotInfinite")
                .expected("not[infinite]")
                .run();
    }

    // -------------------------------------------------------------------------
    // isNotNaN
    // -------------------------------------------------------------------------

    private static Stream<Case<Float>> isNotNaNCases() {
        return Stream.of(
                passes(1.0f, "1.0"),
                fails(Float.NaN, "NaN"),
                passes(Float.POSITIVE_INFINITY, "Infinity"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isNotNaNCases")
    void whenIsNotNaN_thenOutcomeIsCorrect(final Case<Float> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isNotNaN())
                .name("isNotNaN")
                .expected("not[NaN]")
                .run();
    }

    // -------------------------------------------------------------------------
    // isWholeNumber
    // -------------------------------------------------------------------------

    private static Stream<Case<Float>> isWholeNumberCases() {
        return Stream.of(
                passes(2.0f, "2.0"),
                passes(-0.0f, "-0.0"),
                passes(-3.0f, "-3.0"),
                fails(2.5f, "2.5"),
                fails(-0.1f, "-0.1"),
                fails(Float.NaN, "NaN"),
                fails(Float.POSITIVE_INFINITY, "Infinity"),
                fails(Float.NEGATIVE_INFINITY, "-Infinity"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isWholeNumberCases")
    void whenIsWholeNumber_thenOutcomeIsCorrect(final Case<Float> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isWholeNumber())
                .name("isWholeNumber")
                .expected("a whole number")
                .run();
    }

    // -------------------------------------------------------------------------
    // isNotWholeNumber
    // -------------------------------------------------------------------------

    private static Stream<Case<Float>> isNotWholeNumberCases() {
        return Stream.of(
                fails(2.0f, "2.0"),
                fails(-0.0f, "-0.0"),
                fails(-3.0f, "-3.0"),
                passes(2.5f, "2.5"),
                passes(-0.1f, "-0.1"),
                passes(Float.NaN, "NaN"),
                passes(Float.POSITIVE_INFINITY, "Infinity"),
                passes(Float.NEGATIVE_INFINITY, "-Infinity"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isNotWholeNumberCases")
    void whenIsNotWholeNumber_thenOutcomeIsCorrect(final Case<Float> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isNotWholeNumber())
                .name("isNotWholeNumber")
                .expected("not a whole number")
                .run();
    }
}
