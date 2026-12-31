package io.github.libzeal.zeal.values.core.boxed;

import org.junit.jupiter.api.Test;

import static io.github.libzeal.zeal.values.core.test.Described.described;

class BoxedFloatValueTest extends BoxedNumberValueTest<Float, BoxedFloatValue> {

    @Override
    protected BoxedFloatValue expression(final Float value) {
        return new BoxedFloatValue(value);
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

    @Test
    void givenBelowRange_whenIsEqualToWithTolerance_thenFalse() {
        newTestCase()
                .subject(-0.1f)
                .expression(value -> value.isEqualTo(1.0f, 1.0f))
                .result(false)
                .name("isEqualTo[1.0, 1.0]")
                .expected("1.0 +/- 1.0")
                .actual(described(-0.1f))
                .hint("Subject is not within 1.0 of 1.0")
                .run();
    }

    @Test
    void givenLowerBound_whenIsEqualToWithTolerance_thenTrue() {
        newTestCase()
                .subject(0.0f)
                .expression(value -> value.isEqualTo(1.0f, 1.0f))
                .result(true)
                .name("isEqualTo[1.0, 1.0]")
                .expected("1.0 +/- 1.0")
                .actual(described(0.0f))
                .hint("Subject is within 1.0 of 1.0")
                .run();
    }

    @Test
    void givenNearLowerBound_whenIsEqualToWithTolerance_thenTrue() {
        newTestCase()
                .subject(0.1f)
                .expression(value -> value.isEqualTo(1.0f, 1.0f))
                .result(true)
                .name("isEqualTo[1.0, 1.0]")
                .expected("1.0 +/- 1.0")
                .actual(described(0.1f))
                .hint("Subject is within 1.0 of 1.0")
                .run();
    }

    @Test
    void givenNearUpperBound_whenIsEqualToWithTolerance_thenTrue() {
        newTestCase()
                .subject(1.9f)
                .expression(value -> value.isEqualTo(1.0f, 1.0f))
                .result(true)
                .name("isEqualTo[1.0, 1.0]")
                .expected("1.0 +/- 1.0")
                .actual(described(1.9f))
                .hint("Subject is within 1.0 of 1.0")
                .run();
    }

    @Test
    void givenUpperBound_whenIsEqualToWithTolerance_thenTrue() {
        newTestCase()
                .subject(2.0f)
                .expression(value -> value.isEqualTo(1.0f, 1.0f))
                .result(true)
                .name("isEqualTo[1.0, 1.0]")
                .expected("1.0 +/- 1.0")
                .actual(described(2.0f))
                .hint("Subject is within 1.0 of 1.0")
                .run();
    }

    @Test
    void givenAboveRange_whenIsEqualToWithTolerance_thenFalse() {
        newTestCase()
                .subject(2.1f)
                .expression(value -> value.isEqualTo(1.0f, 1.0f))
                .result(false)
                .name("isEqualTo[1.0, 1.0]")
                .expected("1.0 +/- 1.0")
                .actual(described(2.1f))
                .hint("Subject is not within 1.0 of 1.0")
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

    @Test
    void givenPositiveInfinity_whenIsFinite_thenFalse() {
        newTestCase()
                .subject(Float.POSITIVE_INFINITY)
                .expression(BoxedFloatValue::isFinite)
                .result(false)
                .name("isFinite")
                .expected("finite")
                .actual(described(Float.POSITIVE_INFINITY))
                .run();
    }

    @Test
    void givenNegativeInfinity_whenIsFinite_thenFalse() {
        newTestCase()
                .subject(Float.NEGATIVE_INFINITY)
                .expression(BoxedFloatValue::isFinite)
                .result(false)
                .name("isFinite")
                .expected("finite")
                .actual(described(Float.NEGATIVE_INFINITY))
                .run();
    }

    @Test
    void givenZero_whenIsFinite_thenTrue() {
        newTestCase()
                .subject(exampleZeroValue())
                .expression(BoxedFloatValue::isFinite)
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
                .subject(Float.POSITIVE_INFINITY)
                .expression(BoxedFloatValue::isInfinite)
                .result(true)
                .name("isInfinite")
                .expected("infinite")
                .actual(described(Float.POSITIVE_INFINITY))
                .run();
    }

    @Test
    void givenNegativeInfinity_whenIsInfinite_thenTrue() {
        newTestCase()
                .subject(Float.NEGATIVE_INFINITY)
                .expression(BoxedFloatValue::isInfinite)
                .result(true)
                .name("isInfinite")
                .expected("infinite")
                .actual(described(Float.NEGATIVE_INFINITY))
                .run();
    }

    @Test
    void givenZero_whenIsInfinite_thenFalse() {
        newTestCase()
                .subject(exampleZeroValue())
                .expression(BoxedFloatValue::isInfinite)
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
                .subject(Float.NaN)
                .expression(BoxedFloatValue::isNaN)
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
                .expression(BoxedFloatValue::isNaN)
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
                .expression(BoxedFloatValue::isMinValue)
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
                .expression(BoxedFloatValue::isMinValue)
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
                .expression(BoxedFloatValue::isPositive)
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
                .expression(BoxedFloatValue::isNegative)
                .result(false)
                .name("isNegative")
                .expected("< 0.0")
                .actual("-0.0")
                .run();
    }
}
