package io.github.libzeal.zeal.values.core.boxed;

import io.github.libzeal.zeal.logic.describe.ValueDescriber;
import io.github.libzeal.zeal.values.sdk.BaseValueTest;
import org.junit.jupiter.api.Test;


public abstract class BoxedNumberValueTest<T extends Number, E extends BoxedNumberValue<T, E>>
        extends BaseValueTest<T, E> {

    private static final String CANNOT_COMPARE_TO_NULL = "(always fails)";

    // ---- isEqualTo ----

    @Test
    void givenEqualNumber_whenIsEqualTo_thenTrue() {
        final T a = nonNullValueA();
        newTestCase()
                .subject(a)
                .expression(value -> value.isEqualTo(a))
                .result(true)
                .name("isEqualTo[" + ValueDescriber.inline(a) + "]")
                .expected(ValueDescriber.inline(a))
                .actual(ValueDescriber.inline(a))
                .run();
    }

    @Test
    void givenDifferentNumber_whenIsEqualTo_thenFalse() {
        final T a = nonNullValueA();
        final T b = nonNullValueB();
        newTestCase()
                .subject(b)
                .expression(value -> value.isEqualTo(a))
                .result(false)
                .name("isEqualTo[" + ValueDescriber.inline(a) + "]")
                .expected(ValueDescriber.inline(a))
                .actual(ValueDescriber.inline(b))
                .run();
    }

    // ---- isNotEqualTo ----

    @Test
    void givenEqualNumber_whenIsNotEqualTo_thenFalse() {
        final T a = nonNullValueA();
        newTestCase()
                .subject(a)
                .expression(value -> value.isNotEqualTo(a))
                .result(false)
                .name("isNotEqualTo[" + ValueDescriber.inline(a) + "]")
                .expected("anything except " + ValueDescriber.inline(a))
                .actual(ValueDescriber.inline(a))
                .run();
    }

    @Test
    void givenDifferentNumber_whenIsNotEqualTo_thenTrue() {
        final T a = nonNullValueA();
        final T b = nonNullValueB();
        newTestCase()
                .subject(b)
                .expression(value -> value.isNotEqualTo(a))
                .result(true)
                .name("isNotEqualTo[" + ValueDescriber.inline(a) + "]")
                .expected("anything except " + ValueDescriber.inline(a))
                .actual(ValueDescriber.inline(b))
                .run();
    }

    // ---- isLessThan ----

    @Test
    void givenPositive_whenIsLessThanZero_thenFalse() {
        final T zero = exampleZeroValue();
        final T positive = examplePositiveValue();
        newTestCase()
                .subject(positive)
                .expression(value -> value.isLessThan(zero))
                .result(false)
                .name("isLessThan[" + ValueDescriber.inline(zero) + "]")
                .expected("< " + ValueDescriber.inline(zero))
                .actual(ValueDescriber.inline(positive))
                .run();
    }

    @Test
    void givenZero_whenIsLessThanZero_thenFalse() {
        final T zero = exampleZeroValue();
        newTestCase()
                .subject(zero)
                .expression(value -> value.isLessThan(zero))
                .result(false)
                .name("isLessThan[" + ValueDescriber.inline(zero) + "]")
                .expected("< " + ValueDescriber.inline(zero))
                .actual(ValueDescriber.inline(zero))
                .run();
    }

    @Test
    void givenNegative_whenIsLessThanZero_thenTrue() {
        final T zero = exampleZeroValue();
        final T negative = exampleNegativeValue();
        newTestCase()
                .subject(negative)
                .expression(value -> value.isLessThan(zero))
                .result(true)
                .name("isLessThan[" + ValueDescriber.inline(zero) + "]")
                .expected("< " + ValueDescriber.inline(zero))
                .actual(ValueDescriber.inline(negative))
                .run();
    }

    // ---- lt ----

    @Test
    void givenPositive_whenLtZero_thenFalse() {
        final T zero = exampleZeroValue();
        final T positive = examplePositiveValue();
        newTestCase()
                .subject(positive)
                .expression(value -> value.lt(zero))
                .result(false)
                .name("isLessThan[" + ValueDescriber.inline(zero) + "]")
                .expected("< " + ValueDescriber.inline(zero))
                .actual(ValueDescriber.inline(positive))
                .run();
    }

    @Test
    void givenZero_whenLtZero_thenFalse() {
        final T zero = exampleZeroValue();
        newTestCase()
                .subject(zero)
                .expression(value -> value.lt(zero))
                .result(false)
                .name("isLessThan[" + ValueDescriber.inline(zero) + "]")
                .expected("< " + ValueDescriber.inline(zero))
                .actual(ValueDescriber.inline(zero))
                .run();
    }

    @Test
    void givenNegative_whenLtZero_thenTrue() {
        final T zero = exampleZeroValue();
        final T negative = exampleNegativeValue();
        newTestCase()
                .subject(negative)
                .expression(value -> value.lt(zero))
                .result(true)
                .name("isLessThan[" + ValueDescriber.inline(zero) + "]")
                .expected("< " + ValueDescriber.inline(zero))
                .actual(ValueDescriber.inline(negative))
                .run();
    }

    // ---- isGreaterThan ----

    @Test
    void givenPositive_whenIsGreaterThanZero_thenTrue() {
        final T zero = exampleZeroValue();
        final T positive = examplePositiveValue();
        newTestCase()
                .subject(positive)
                .expression(value -> value.isGreaterThan(zero))
                .result(true)
                .name("isGreaterThan[" + ValueDescriber.inline(zero) + "]")
                .expected("> " + ValueDescriber.inline(zero))
                .actual(ValueDescriber.inline(positive))
                .run();
    }

    @Test
    void givenZero_whenIsGreaterThanZero_thenFalse() {
        final T zero = exampleZeroValue();
        newTestCase()
                .subject(zero)
                .expression(value -> value.isGreaterThan(zero))
                .result(false)
                .name("isGreaterThan[" + ValueDescriber.inline(zero) + "]")
                .expected("> " + ValueDescriber.inline(zero))
                .actual(ValueDescriber.inline(zero))
                .run();
    }

    @Test
    void givenNegative_whenIsGreaterThanZero_thenFalse() {
        final T zero = exampleZeroValue();
        final T negative = exampleNegativeValue();
        newTestCase()
                .subject(negative)
                .expression(value -> value.isGreaterThan(zero))
                .result(false)
                .name("isGreaterThan[" + ValueDescriber.inline(zero) + "]")
                .expected("> " + ValueDescriber.inline(zero))
                .actual(ValueDescriber.inline(negative))
                .run();
    }

    // ---- gt ----

    @Test
    void givenPositive_whenGtZero_thenTrue() {
        final T zero = exampleZeroValue();
        final T positive = examplePositiveValue();
        newTestCase()
                .subject(positive)
                .expression(value -> value.gt(zero))
                .result(true)
                .name("isGreaterThan[" + ValueDescriber.inline(zero) + "]")
                .expected("> " + ValueDescriber.inline(zero))
                .actual(ValueDescriber.inline(positive))
                .run();
    }

    @Test
    void givenZero_whenGtZero_thenFalse() {
        final T zero = exampleZeroValue();
        newTestCase()
                .subject(zero)
                .expression(value -> value.gt(zero))
                .result(false)
                .name("isGreaterThan[" + ValueDescriber.inline(zero) + "]")
                .expected("> " + ValueDescriber.inline(zero))
                .actual(ValueDescriber.inline(zero))
                .run();
    }

    @Test
    void givenNegative_whenGtZero_thenFalse() {
        final T zero = exampleZeroValue();
        final T negative = exampleNegativeValue();
        newTestCase()
                .subject(negative)
                .expression(value -> value.gt(zero))
                .result(false)
                .name("isGreaterThan[" + ValueDescriber.inline(zero) + "]")
                .expected("> " + ValueDescriber.inline(zero))
                .actual(ValueDescriber.inline(negative))
                .run();
    }

    // ---- isLessThanOrEqualTo ----

    @Test
    void givenPositive_whenIsLessThanOrEqualToZero_thenFalse() {
        final T zero = exampleZeroValue();
        final T positive = examplePositiveValue();
        newTestCase()
                .subject(positive)
                .expression(value -> value.isLessThanOrEqualTo(zero))
                .result(false)
                .name("isLessThanOrEqualTo[" + ValueDescriber.inline(zero) + "]")
                .expected("<= " + ValueDescriber.inline(zero))
                .actual(ValueDescriber.inline(positive))
                .run();
    }

    @Test
    void givenZero_whenIsLessThanOrEqualToZero_thenTrue() {
        final T zero = exampleZeroValue();
        newTestCase()
                .subject(zero)
                .expression(value -> value.isLessThanOrEqualTo(zero))
                .result(true)
                .name("isLessThanOrEqualTo[" + ValueDescriber.inline(zero) + "]")
                .expected("<= " + ValueDescriber.inline(zero))
                .actual(ValueDescriber.inline(zero))
                .run();
    }

    @Test
    void givenNegative_whenIsLessThanOrEqualToZero_thenTrue() {
        final T zero = exampleZeroValue();
        final T negative = exampleNegativeValue();
        newTestCase()
                .subject(negative)
                .expression(value -> value.isLessThanOrEqualTo(zero))
                .result(true)
                .name("isLessThanOrEqualTo[" + ValueDescriber.inline(zero) + "]")
                .expected("<= " + ValueDescriber.inline(zero))
                .actual(ValueDescriber.inline(negative))
                .run();
    }

    // ---- lte ----

    @Test
    void givenPositive_whenLteZero_thenFalse() {
        final T zero = exampleZeroValue();
        final T positive = examplePositiveValue();
        newTestCase()
                .subject(positive)
                .expression(value -> value.lte(zero))
                .result(false)
                .name("isLessThanOrEqualTo[" + ValueDescriber.inline(zero) + "]")
                .expected("<= " + ValueDescriber.inline(zero))
                .actual(ValueDescriber.inline(positive))
                .run();
    }

    @Test
    void givenZero_whenLteZero_thenTrue() {
        final T zero = exampleZeroValue();
        newTestCase()
                .subject(zero)
                .expression(value -> value.lte(zero))
                .result(true)
                .name("isLessThanOrEqualTo[" + ValueDescriber.inline(zero) + "]")
                .expected("<= " + ValueDescriber.inline(zero))
                .actual(ValueDescriber.inline(zero))
                .run();
    }

    @Test
    void givenNegative_whenLteZero_thenTrue() {
        final T zero = exampleZeroValue();
        final T negative = exampleNegativeValue();
        newTestCase()
                .subject(negative)
                .expression(value -> value.lte(zero))
                .result(true)
                .name("isLessThanOrEqualTo[" + ValueDescriber.inline(zero) + "]")
                .expected("<= " + ValueDescriber.inline(zero))
                .actual(ValueDescriber.inline(negative))
                .run();
    }

    // ---- isGreaterThanOrEqualTo ----

    @Test
    void givenPositive_whenIsGreaterThanOrEqualToZero_thenTrue() {
        final T zero = exampleZeroValue();
        final T positive = examplePositiveValue();
        newTestCase()
                .subject(positive)
                .expression(value -> value.isGreaterThanOrEqualTo(zero))
                .result(true)
                .name("isGreaterThanOrEqualTo[" + ValueDescriber.inline(zero) + "]")
                .expected(">= " + ValueDescriber.inline(zero))
                .actual(ValueDescriber.inline(positive))
                .run();
    }

    @Test
    void givenZero_whenIsGreaterThanOrEqualToZero_thenTrue() {
        final T zero = exampleZeroValue();
        newTestCase()
                .subject(zero)
                .expression(value -> value.isGreaterThanOrEqualTo(zero))
                .result(true)
                .name("isGreaterThanOrEqualTo[" + ValueDescriber.inline(zero) + "]")
                .expected(">= " + ValueDescriber.inline(zero))
                .actual(ValueDescriber.inline(zero))
                .run();
    }

    @Test
    void givenNegative_whenIsGreaterThanOrEqualToZero_thenFalse() {
        final T zero = exampleZeroValue();
        final T negative = exampleNegativeValue();
        newTestCase()
                .subject(negative)
                .expression(value -> value.isGreaterThanOrEqualTo(zero))
                .result(false)
                .name("isGreaterThanOrEqualTo[" + ValueDescriber.inline(zero) + "]")
                .expected(">= " + ValueDescriber.inline(zero))
                .actual(ValueDescriber.inline(negative))
                .run();
    }

    // ---- gte ----

    @Test
    void givenPositive_whenGteZero_thenTrue() {
        final T zero = exampleZeroValue();
        final T positive = examplePositiveValue();
        newTestCase()
                .subject(positive)
                .expression(value -> value.gte(zero))
                .result(true)
                .name("isGreaterThanOrEqualTo[" + ValueDescriber.inline(zero) + "]")
                .expected(">= " + ValueDescriber.inline(zero))
                .actual(ValueDescriber.inline(positive))
                .run();
    }

    @Test
    void givenZero_whenGteZero_thenTrue() {
        final T zero = exampleZeroValue();
        newTestCase()
                .subject(zero)
                .expression(value -> value.gte(zero))
                .result(true)
                .name("isGreaterThanOrEqualTo[" + ValueDescriber.inline(zero) + "]")
                .expected(">= " + ValueDescriber.inline(zero))
                .actual(ValueDescriber.inline(zero))
                .run();
    }

    @Test
    void givenNegative_whenGteZero_thenFalse() {
        final T zero = exampleZeroValue();
        final T negative = exampleNegativeValue();
        newTestCase()
                .subject(negative)
                .expression(value -> value.gte(zero))
                .result(false)
                .name("isGreaterThanOrEqualTo[" + ValueDescriber.inline(zero) + "]")
                .expected(">= " + ValueDescriber.inline(zero))
                .actual(ValueDescriber.inline(negative))
                .run();
    }

    // ---- isMaxValue ----

    @Test
    void givenMax_whenIsMaxValue_thenTrue() {
        final T max = exampleMaximumValue();
        newTestCase()
                .subject(max)
                .expression(BoxedNumberValue::isMaxValue)
                .result(true)
                .name("isMaxValue")
                .expected(String.valueOf(max))
                .actual(String.valueOf(max))
                .run();
    }

    @Test
    void givenMin_whenIsMaxValue_thenFalse() {
        final T max = exampleMaximumValue();
        final T min = exampleMinimumValue();
        newTestCase()
                .subject(min)
                .expression(BoxedNumberValue::isMaxValue)
                .result(false)
                .name("isMaxValue")
                .expected(String.valueOf(max))
                .actual(String.valueOf(min))
                .run();
    }

    // ---- isMinValue ----

    @Test
    void givenMax_whenIsMinValue_thenFalse() {
        final T max = exampleMaximumValue();
        final T min = exampleMinimumValue();
        newTestCase()
                .subject(max)
                .expression(BoxedNumberValue::isMinValue)
                .result(false)
                .name("isMinValue")
                .expected(String.valueOf(min))
                .actual(String.valueOf(max))
                .run();
    }

    @Test
    void givenMin_whenIsMinValue_thenTrue() {
        final T min = exampleMinimumValue();
        newTestCase()
                .subject(min)
                .expression(BoxedNumberValue::isMinValue)
                .result(true)
                .name("isMinValue")
                .expected(String.valueOf(min))
                .actual(String.valueOf(min))
                .run();
    }

    // ---- isZero ----

    @Test
    void givenPositive_whenIsZero_thenFalse() {
        final T zero = exampleZeroValue();
        final T positive = examplePositiveValue();
        newTestCase()
                .subject(positive)
                .expression(BoxedNumberValue::isZero)
                .result(false)
                .name("isZero")
                .expected(ValueDescriber.inline(zero))
                .actual(ValueDescriber.inline(positive))
                .run();
    }

    @Test
    void givenZero_whenIsZero_thenTrue() {
        final T zero = exampleZeroValue();
        newTestCase()
                .subject(zero)
                .expression(BoxedNumberValue::isZero)
                .result(true)
                .name("isZero")
                .expected(ValueDescriber.inline(zero))
                .actual(ValueDescriber.inline(zero))
                .run();
    }

    @Test
    void givenNegative_whenIsZero_thenFalse() {
        final T zero = exampleZeroValue();
        final T negative = exampleNegativeValue();
        newTestCase()
                .subject(negative)
                .expression(BoxedNumberValue::isZero)
                .result(false)
                .name("isZero")
                .expected(ValueDescriber.inline(zero))
                .actual(ValueDescriber.inline(negative))
                .run();
    }

    // ---- isNotZero ----

    @Test
    void givenPositive_whenIsNotZero_thenTrue() {
        final T zero = exampleZeroValue();
        final T positive = examplePositiveValue();
        newTestCase()
                .subject(positive)
                .expression(BoxedNumberValue::isNotZero)
                .result(true)
                .name("isNotZero")
                .expected("not[" + ValueDescriber.inline(zero) + "]")
                .actual(ValueDescriber.inline(positive))
                .run();
    }

    @Test
    void givenZero_whenIsNotZero_thenFalse() {
        final T zero = exampleZeroValue();
        newTestCase()
                .subject(zero)
                .expression(BoxedNumberValue::isNotZero)
                .result(false)
                .name("isNotZero")
                .expected("not[" + ValueDescriber.inline(zero) + "]")
                .actual(ValueDescriber.inline(zero))
                .run();
    }

    @Test
    void givenNegative_whenIsNotZero_thenTrue() {
        final T zero = exampleZeroValue();
        final T negative = exampleNegativeValue();
        newTestCase()
                .subject(negative)
                .expression(BoxedNumberValue::isNotZero)
                .result(true)
                .name("isNotZero")
                .expected("not[" + ValueDescriber.inline(zero) + "]")
                .actual(ValueDescriber.inline(negative))
                .run();
    }

    // ---- isPositive ----

    @Test
    void givenPositive_whenIsPositive_thenTrue() {
        final T zero = exampleZeroValue();
        final T positive = examplePositiveValue();
        newTestCase()
                .subject(positive)
                .expression(BoxedNumberValue::isPositive)
                .result(true)
                .name("isPositive")
                .expected("> " + ValueDescriber.inline(zero))
                .actual(ValueDescriber.inline(positive))
                .run();
    }

    @Test
    void givenZero_whenIsPositive_thenFalse() {
        final T zero = exampleZeroValue();
        newTestCase()
                .subject(zero)
                .expression(BoxedNumberValue::isPositive)
                .result(false)
                .name("isPositive")
                .expected("> " + ValueDescriber.inline(zero))
                .actual(ValueDescriber.inline(zero))
                .run();
    }

    @Test
    void givenNegative_whenIsPositive_thenFalse() {
        final T zero = exampleZeroValue();
        final T negative = exampleNegativeValue();
        newTestCase()
                .subject(negative)
                .expression(BoxedNumberValue::isPositive)
                .result(false)
                .name("isPositive")
                .expected("> " + ValueDescriber.inline(zero))
                .actual(ValueDescriber.inline(negative))
                .run();
    }

    // ---- isNotPositive ----

    @Test
    void givenPositive_whenIsNotPositive_thenFalse() {
        final T zero = exampleZeroValue();
        final T positive = examplePositiveValue();
        newTestCase()
                .subject(positive)
                .expression(BoxedNumberValue::isNotPositive)
                .result(false)
                .name("isNotPositive")
                .expected("<= " + ValueDescriber.inline(zero))
                .actual(ValueDescriber.inline(positive))
                .run();
    }

    @Test
    void givenZero_whenIsNotPositive_thenTrue() {
        final T zero = exampleZeroValue();
        newTestCase()
                .subject(zero)
                .expression(BoxedNumberValue::isNotPositive)
                .result(true)
                .name("isNotPositive")
                .expected("<= " + ValueDescriber.inline(zero))
                .actual(ValueDescriber.inline(zero))
                .run();
    }

    @Test
    void givenNegative_whenIsNotPositive_thenTrue() {
        final T zero = exampleZeroValue();
        final T negative = exampleNegativeValue();
        newTestCase()
                .subject(negative)
                .expression(BoxedNumberValue::isNotPositive)
                .result(true)
                .name("isNotPositive")
                .expected("<= " + ValueDescriber.inline(zero))
                .actual(ValueDescriber.inline(negative))
                .run();
    }

    // ---- isNegative ----

    @Test
    void givenPositive_whenIsNegative_thenFalse() {
        final T zero = exampleZeroValue();
        final T positive = examplePositiveValue();
        newTestCase()
                .subject(positive)
                .expression(BoxedNumberValue::isNegative)
                .result(false)
                .name("isNegative")
                .expected("< " + ValueDescriber.inline(zero))
                .actual(ValueDescriber.inline(positive))
                .run();
    }

    @Test
    void givenZero_whenIsNegative_thenFalse() {
        final T zero = exampleZeroValue();
        newTestCase()
                .subject(zero)
                .expression(BoxedNumberValue::isNegative)
                .result(false)
                .name("isNegative")
                .expected("< " + ValueDescriber.inline(zero))
                .actual(ValueDescriber.inline(zero))
                .run();
    }

    @Test
    void givenNegative_whenIsNegative_thenTrue() {
        final T zero = exampleZeroValue();
        final T negative = exampleNegativeValue();
        newTestCase()
                .subject(negative)
                .expression(BoxedNumberValue::isNegative)
                .result(true)
                .name("isNegative")
                .expected("< " + ValueDescriber.inline(zero))
                .actual(ValueDescriber.inline(negative))
                .run();
    }

    // ---- isNotNegative ----

    @Test
    void givenPositive_whenIsNotNegative_thenTrue() {
        final T zero = exampleZeroValue();
        final T positive = examplePositiveValue();
        newTestCase()
                .subject(positive)
                .expression(BoxedNumberValue::isNotNegative)
                .result(true)
                .name("isNotNegative")
                .expected(">= " + ValueDescriber.inline(zero))
                .actual(ValueDescriber.inline(positive))
                .run();
    }

    @Test
    void givenZero_whenIsNotNegative_thenTrue() {
        final T zero = exampleZeroValue();
        newTestCase()
                .subject(zero)
                .expression(BoxedNumberValue::isNotNegative)
                .result(true)
                .name("isNotNegative")
                .expected(">= " + ValueDescriber.inline(zero))
                .actual(ValueDescriber.inline(zero))
                .run();
    }

    @Test
    void givenNegative_whenIsNotNegative_thenFalse() {
        final T zero = exampleZeroValue();
        final T negative = exampleNegativeValue();
        newTestCase()
                .subject(negative)
                .expression(BoxedNumberValue::isNotNegative)
                .result(false)
                .name("isNotNegative")
                .expected(">= " + ValueDescriber.inline(zero))
                .actual(ValueDescriber.inline(negative))
                .run();
    }

    // ---- comparisons to null ----

    @Test
    void givenNullValue_whenIsLessThan_thenFalse() {
        final T zero = exampleZeroValue();
        newTestCase()
                .subject(zero)
                .expression(value -> value.isLessThan(null))
                .result(false)
                .name("isLessThan[(null)]")
                .expected(CANNOT_COMPARE_TO_NULL)
                .actual(ValueDescriber.inline(zero))
                .run();
    }

    @Test
    void givenNullValue_whenIsGreaterThan_thenFalse() {
        final T zero = exampleZeroValue();
        newTestCase()
                .subject(zero)
                .expression(value -> value.isGreaterThan(null))
                .result(false)
                .name("isGreaterThan[(null)]")
                .expected(CANNOT_COMPARE_TO_NULL)
                .actual(ValueDescriber.inline(zero))
                .run();
    }

    @Test
    void givenNullValue_whenIsLessThanOrEqualTo_thenFalse() {
        final T zero = exampleZeroValue();
        newTestCase()
                .subject(zero)
                .expression(value -> value.isLessThanOrEqualTo(null))
                .result(false)
                .name("isLessThanOrEqualTo[(null)]")
                .expected(CANNOT_COMPARE_TO_NULL)
                .actual(ValueDescriber.inline(zero))
                .run();
    }

    @Test
    void givenNullValue_whenIsGreaterThanOrEqualTo_thenFalse() {
        final T zero = exampleZeroValue();
        newTestCase()
                .subject(zero)
                .expression(value -> value.isGreaterThanOrEqualTo(null))
                .result(false)
                .name("isGreaterThanOrEqualTo[(null)]")
                .expected(CANNOT_COMPARE_TO_NULL)
                .actual(ValueDescriber.inline(zero))
                .run();
    }

    @Override
    protected T nonNullValueA() {
        return exampleZeroValue();
    }

    @Override
    protected T nonNullValueB() {
        return examplePositiveValue();
    }

    protected abstract T exampleNegativeValue();

    protected abstract T exampleZeroValue();

    protected abstract T examplePositiveValue();

    protected abstract T exampleMaximumValue();

    protected abstract T exampleMinimumValue();
}
