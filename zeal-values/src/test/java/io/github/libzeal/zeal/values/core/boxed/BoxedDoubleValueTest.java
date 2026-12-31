package io.github.libzeal.zeal.values.core.boxed;

import org.junit.jupiter.api.Test;

import static io.github.libzeal.zeal.values.core.test.Described.described;

class BoxedDoubleValueTest extends BoxedNumberValueTest<Double, BoxedDoubleValue> {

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

    @Test
    void givenBelowRange_whenIsEqualToWithTolerance_thenFalse() {
        newTestCase()
                .subject(-0.1)
                .expression(value -> value.isEqualTo(1.0, 1.0))
                .result(false)
                .name("isEqualTo[1.0, 1.0]")
                .expected("1.0 +/- 1.0")
                .actual(described(-0.1))
                .hint("Subject is not within 1.0 of 1.0")
                .run();
    }

    @Test
    void givenLowerBound_whenIsEqualToWithTolerance_thenTrue() {
        newTestCase()
                .subject(0.0)
                .expression(value -> value.isEqualTo(1.0, 1.0))
                .result(true)
                .name("isEqualTo[1.0, 1.0]")
                .expected("1.0 +/- 1.0")
                .actual(described(0.0))
                .hint("Subject is within 1.0 of 1.0")
                .run();
    }

    @Test
    void givenNearLowerBound_whenIsEqualToWithTolerance_thenTrue() {
        newTestCase()
                .subject(0.1)
                .expression(value -> value.isEqualTo(1.0, 1.0))
                .result(true)
                .name("isEqualTo[1.0, 1.0]")
                .expected("1.0 +/- 1.0")
                .actual(described(0.1))
                .hint("Subject is within 1.0 of 1.0")
                .run();
    }

    @Test
    void givenNearUpperBound_whenIsEqualToWithTolerance_thenTrue() {
        newTestCase()
                .subject(1.9)
                .expression(value -> value.isEqualTo(1.0, 1.0))
                .result(true)
                .name("isEqualTo[1.0, 1.0]")
                .expected("1.0 +/- 1.0")
                .actual(described(1.9))
                .hint("Subject is within 1.0 of 1.0")
                .run();
    }

    @Test
    void givenUpperBound_whenIsEqualToWithTolerance_thenTrue() {
        newTestCase()
                .subject(2.0)
                .expression(value -> value.isEqualTo(1.0, 1.0))
                .result(true)
                .name("isEqualTo[1.0, 1.0]")
                .expected("1.0 +/- 1.0")
                .actual(described(2.0))
                .hint("Subject is within 1.0 of 1.0")
                .run();
    }

    @Test
    void givenAboveRange_whenIsEqualToWithTolerance_thenFalse() {
        newTestCase()
                .subject(2.1)
                .expression(value -> value.isEqualTo(1.0, 1.0))
                .result(false)
                .name("isEqualTo[1.0, 1.0]")
                .expected("1.0 +/- 1.0")
                .actual(described(2.1))
                .hint("Subject is not within 1.0 of 1.0")
                .run();
    }

    // -------------------------------------------------------------------------
    // isFinite
    // -------------------------------------------------------------------------

    @Test
    void givenPositiveInfinity_whenIsFinite_thenFalse() {
        newTestCase()
                .subject(Double.POSITIVE_INFINITY)
                .expression(BoxedDoubleValue::isFinite)
                .result(false)
                .name("isFinite")
                .expected("finite")
                .actual(described(Double.POSITIVE_INFINITY))
                .run();
    }

    @Test
    void givenNegativeInfinity_whenIsFinite_thenFalse() {
        newTestCase()
                .subject(Double.NEGATIVE_INFINITY)
                .expression(BoxedDoubleValue::isFinite)
                .result(false)
                .name("isFinite")
                .expected("finite")
                .actual(described(Double.NEGATIVE_INFINITY))
                .run();
    }

    @Test
    void givenZero_whenIsFinite_thenTrue() {
        newTestCase()
                .subject(exampleZeroValue())
                .expression(BoxedDoubleValue::isFinite)
                .result(true)
                .name("isFinite")
                .expected("finite")
                .actual(described(exampleZeroValue()))
                .run();
    }

    // -------------------------------------------------------------------------
    // isInfinite
    // -------------------------------------------------------------------------

    @Test
    void givenPositiveInfinity_whenIsInfinite_thenTrue() {
        newTestCase()
                .subject(Double.POSITIVE_INFINITY)
                .expression(BoxedDoubleValue::isInfinite)
                .result(true)
                .name("isInfinite")
                .expected("infinite")
                .actual(described(Double.POSITIVE_INFINITY))
                .run();
    }

    @Test
    void givenNegativeInfinity_whenIsInfinite_thenTrue() {
        newTestCase()
                .subject(Double.NEGATIVE_INFINITY)
                .expression(BoxedDoubleValue::isInfinite)
                .result(true)
                .name("isInfinite")
                .expected("infinite")
                .actual(described(Double.NEGATIVE_INFINITY))
                .run();
    }

    @Test
    void givenZero_whenIsInfinite_thenFalse() {
        newTestCase()
                .subject(exampleZeroValue())
                .expression(BoxedDoubleValue::isInfinite)
                .result(false)
                .name("isInfinite")
                .expected("infinite")
                .actual(described(exampleZeroValue()))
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
