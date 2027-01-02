package io.github.libzeal.zeal.values.core.boxed;

import io.github.libzeal.zeal.values.core.test.Case;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static io.github.libzeal.zeal.values.core.test.Case.fails;
import static io.github.libzeal.zeal.values.core.test.Case.passes;
import static io.github.libzeal.zeal.values.core.test.Described.described;

class BoxedDoubleValueTest extends BaseBoxedNumberValueTest<Double, BoxedDoubleValue> {

    @Override
    protected BoxedDoubleValue expression(final Double value) {
        return new BoxedDoubleValue(value);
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
                .expression(BoxedDoubleValue::isFinite)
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
                .expression(BoxedDoubleValue::isInfinite)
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
                .expression(BoxedDoubleValue::isNaN)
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
                .expression(BoxedDoubleValue::isNaN)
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
                .expression(BoxedDoubleValue::isMinValue)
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
                .expression(BoxedDoubleValue::isMinValue)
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
                .expression(BoxedDoubleValue::isPositive)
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
                .expression(BoxedDoubleValue::isNegative)
                .result(false)
                .name("isNegative")
                .expected("< 0.0")
                .actual("-0.0")
                .run();
    }
}
