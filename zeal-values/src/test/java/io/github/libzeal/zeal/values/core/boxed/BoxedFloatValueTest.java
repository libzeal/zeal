package io.github.libzeal.zeal.values.core.boxed;

import io.github.libzeal.zeal.values.core.test.Case;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static io.github.libzeal.zeal.values.core.test.Case.fails;
import static io.github.libzeal.zeal.values.core.test.Case.passes;
import static io.github.libzeal.zeal.values.core.test.Described.described;

class BoxedFloatValueTest extends BaseBoxedNumberValueTest<Float, BoxedFloatValue> {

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
                .expression(BoxedFloatValue::isFinite)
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
                .expression(BoxedFloatValue::isInfinite)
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
