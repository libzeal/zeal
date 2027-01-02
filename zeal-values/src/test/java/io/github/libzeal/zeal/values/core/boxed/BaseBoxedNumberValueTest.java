package io.github.libzeal.zeal.values.core.boxed;

import io.github.libzeal.zeal.values.BaseValueTest;
import org.junit.jupiter.api.Test;

import static io.github.libzeal.zeal.values.core.test.Described.described;

public abstract class BaseBoxedNumberValueTest<T extends Number, E extends BaseBoxedNumberValue<T, E>>
        extends BaseValueTest<T, E> {

    private static final String CANNOT_COMPARE_TO_NULL = "(always fails)";

    // -------------------------------------------------------------------------
    // isEqualTo
    // -------------------------------------------------------------------------

    @Test
    void givenEqualNumber_whenIsEqualTo_thenTrue() {
        final T a = nonNullValueA();
        newTestCase()
                .subject(a)
                .expression(value -> value.isEqualTo(a))
                .result(true)
                .name("isEqualTo[" + described(a) + "]")
                .expected(described(a))
                .actual(described(a))
                .hint("Subject is equal to expected (using equals)")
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
                .name("isEqualTo[" + described(a) + "]")
                .expected(described(a))
                .actual(described(b))
                .hint("Subject is not equal to expected (using equals)")
                .run();
    }

    // -------------------------------------------------------------------------
    // isNotEqualTo
    // -------------------------------------------------------------------------

    @Test
    void givenEqualNumber_whenIsNotEqualTo_thenFalse() {
        final T a = nonNullValueA();
        newTestCase()
                .subject(a)
                .expression(value -> value.isNotEqualTo(a))
                .result(false)
                .name("isNotEqualTo[" + described(a) + "]")
                .expected("anything except " + described(a))
                .actual(described(a))
                .hint("Subject is equal to expected (using equals)")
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
                .name("isNotEqualTo[" + described(a) + "]")
                .expected("anything except " + described(a))
                .actual(described(b))
                .hint("Subject is not equal to expected (using equals)")
                .run();
    }

    // -------------------------------------------------------------------------
    // isLessThan
    // -------------------------------------------------------------------------

    @Test
    void givenPositive_whenIsLessThanZero_thenFalse() {
        final T zero = exampleZeroValue();
        final T positive = examplePositiveValue();
        newTestCase()
                .subject(positive)
                .expression(value -> value.isLessThan(zero))
                .result(false)
                .name("isLessThan[" + described(zero) + "]")
                .expected("< " + described(zero))
                .actual(described(positive))
                .run();
    }

    @Test
    void givenZero_whenIsLessThanZero_thenFalse() {
        final T zero = exampleZeroValue();
        newTestCase()
                .subject(zero)
                .expression(value -> value.isLessThan(zero))
                .result(false)
                .name("isLessThan[" + described(zero) + "]")
                .expected("< " + described(zero))
                .actual(described(zero))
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
                .name("isLessThan[" + described(zero) + "]")
                .expected("< " + described(zero))
                .actual(described(negative))
                .run();
    }

    @Test
    void givenNullValue_whenIsLessThan_thenFalse() {
        final T zero = exampleZeroValue();
        newTestCase()
                .subject(zero)
                .expression(value -> value.isLessThan(null))
                .result(false)
                .name("isLessThan[(null)]")
                .expected(CANNOT_COMPARE_TO_NULL)
                .actual(described(zero))
                .hint("Cannot compare to (null)")
                .run();
    }

    // -------------------------------------------------------------------------
    // lt
    // -------------------------------------------------------------------------

    @Test
    void givenPositive_whenLtZero_thenFalse() {
        final T zero = exampleZeroValue();
        final T positive = examplePositiveValue();
        newTestCase()
                .subject(positive)
                .expression(value -> value.lt(zero))
                .result(false)
                .name("isLessThan[" + described(zero) + "]")
                .expected("< " + described(zero))
                .actual(described(positive))
                .run();
    }

    @Test
    void givenZero_whenLtZero_thenFalse() {
        final T zero = exampleZeroValue();
        newTestCase()
                .subject(zero)
                .expression(value -> value.lt(zero))
                .result(false)
                .name("isLessThan[" + described(zero) + "]")
                .expected("< " + described(zero))
                .actual(described(zero))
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
                .name("isLessThan[" + described(zero) + "]")
                .expected("< " + described(zero))
                .actual(described(negative))
                .run();
    }

    // -------------------------------------------------------------------------
    // isGreaterThan
    // -------------------------------------------------------------------------

    @Test
    void givenPositive_whenIsGreaterThanZero_thenTrue() {
        final T zero = exampleZeroValue();
        final T positive = examplePositiveValue();
        newTestCase()
                .subject(positive)
                .expression(value -> value.isGreaterThan(zero))
                .result(true)
                .name("isGreaterThan[" + described(zero) + "]")
                .expected("> " + described(zero))
                .actual(described(positive))
                .run();
    }

    @Test
    void givenZero_whenIsGreaterThanZero_thenFalse() {
        final T zero = exampleZeroValue();
        newTestCase()
                .subject(zero)
                .expression(value -> value.isGreaterThan(zero))
                .result(false)
                .name("isGreaterThan[" + described(zero) + "]")
                .expected("> " + described(zero))
                .actual(described(zero))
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
                .name("isGreaterThan[" + described(zero) + "]")
                .expected("> " + described(zero))
                .actual(described(negative))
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
                .actual(described(zero))
                .hint("Cannot compare to (null)")
                .run();
    }

    // -------------------------------------------------------------------------
    // gt
    // -------------------------------------------------------------------------

    @Test
    void givenPositive_whenGtZero_thenTrue() {
        final T zero = exampleZeroValue();
        final T positive = examplePositiveValue();
        newTestCase()
                .subject(positive)
                .expression(value -> value.gt(zero))
                .result(true)
                .name("isGreaterThan[" + described(zero) + "]")
                .expected("> " + described(zero))
                .actual(described(positive))
                .run();
    }

    @Test
    void givenZero_whenGtZero_thenFalse() {
        final T zero = exampleZeroValue();
        newTestCase()
                .subject(zero)
                .expression(value -> value.gt(zero))
                .result(false)
                .name("isGreaterThan[" + described(zero) + "]")
                .expected("> " + described(zero))
                .actual(described(zero))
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
                .name("isGreaterThan[" + described(zero) + "]")
                .expected("> " + described(zero))
                .actual(described(negative))
                .run();
    }

    // -------------------------------------------------------------------------
    // isLessThanOrEqualTo
    // -------------------------------------------------------------------------

    @Test
    void givenPositive_whenIsLessThanOrEqualToZero_thenFalse() {
        final T zero = exampleZeroValue();
        final T positive = examplePositiveValue();
        newTestCase()
                .subject(positive)
                .expression(value -> value.isLessThanOrEqualTo(zero))
                .result(false)
                .name("isLessThanOrEqualTo[" + described(zero) + "]")
                .expected("<= " + described(zero))
                .actual(described(positive))
                .run();
    }

    @Test
    void givenZero_whenIsLessThanOrEqualToZero_thenTrue() {
        final T zero = exampleZeroValue();
        newTestCase()
                .subject(zero)
                .expression(value -> value.isLessThanOrEqualTo(zero))
                .result(true)
                .name("isLessThanOrEqualTo[" + described(zero) + "]")
                .expected("<= " + described(zero))
                .actual(described(zero))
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
                .name("isLessThanOrEqualTo[" + described(zero) + "]")
                .expected("<= " + described(zero))
                .actual(described(negative))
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
                .actual(described(zero))
                .hint("Cannot compare to (null)")
                .run();
    }

    // -------------------------------------------------------------------------
    // lte
    // -------------------------------------------------------------------------

    @Test
    void givenPositive_whenLteZero_thenFalse() {
        final T zero = exampleZeroValue();
        final T positive = examplePositiveValue();
        newTestCase()
                .subject(positive)
                .expression(value -> value.lte(zero))
                .result(false)
                .name("isLessThanOrEqualTo[" + described(zero) + "]")
                .expected("<= " + described(zero))
                .actual(described(positive))
                .run();
    }

    @Test
    void givenZero_whenLteZero_thenTrue() {
        final T zero = exampleZeroValue();
        newTestCase()
                .subject(zero)
                .expression(value -> value.lte(zero))
                .result(true)
                .name("isLessThanOrEqualTo[" + described(zero) + "]")
                .expected("<= " + described(zero))
                .actual(described(zero))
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
                .name("isLessThanOrEqualTo[" + described(zero) + "]")
                .expected("<= " + described(zero))
                .actual(described(negative))
                .run();
    }

    // -------------------------------------------------------------------------
    // isGreaterThanOrEqualTo
    // -------------------------------------------------------------------------

    @Test
    void givenPositive_whenIsGreaterThanOrEqualToZero_thenTrue() {
        final T zero = exampleZeroValue();
        final T positive = examplePositiveValue();
        newTestCase()
                .subject(positive)
                .expression(value -> value.isGreaterThanOrEqualTo(zero))
                .result(true)
                .name("isGreaterThanOrEqualTo[" + described(zero) + "]")
                .expected(">= " + described(zero))
                .actual(described(positive))
                .run();
    }

    @Test
    void givenZero_whenIsGreaterThanOrEqualToZero_thenTrue() {
        final T zero = exampleZeroValue();
        newTestCase()
                .subject(zero)
                .expression(value -> value.isGreaterThanOrEqualTo(zero))
                .result(true)
                .name("isGreaterThanOrEqualTo[" + described(zero) + "]")
                .expected(">= " + described(zero))
                .actual(described(zero))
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
                .name("isGreaterThanOrEqualTo[" + described(zero) + "]")
                .expected(">= " + described(zero))
                .actual(described(negative))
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
                .actual(described(zero))
                .hint("Cannot compare to (null)")
                .run();
    }

    // -------------------------------------------------------------------------
    // gte
    // -------------------------------------------------------------------------

    @Test
    void givenPositive_whenGteZero_thenTrue() {
        final T zero = exampleZeroValue();
        final T positive = examplePositiveValue();
        newTestCase()
                .subject(positive)
                .expression(value -> value.gte(zero))
                .result(true)
                .name("isGreaterThanOrEqualTo[" + described(zero) + "]")
                .expected(">= " + described(zero))
                .actual(described(positive))
                .run();
    }

    @Test
    void givenZero_whenGteZero_thenTrue() {
        final T zero = exampleZeroValue();
        newTestCase()
                .subject(zero)
                .expression(value -> value.gte(zero))
                .result(true)
                .name("isGreaterThanOrEqualTo[" + described(zero) + "]")
                .expected(">= " + described(zero))
                .actual(described(zero))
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
                .name("isGreaterThanOrEqualTo[" + described(zero) + "]")
                .expected(">= " + described(zero))
                .actual(described(negative))
                .run();
    }

    // -------------------------------------------------------------------------
    // isMaxValue
    // -------------------------------------------------------------------------

    @Test
    void givenMax_whenIsMaxValue_thenTrue() {
        final T max = exampleMaximumValue();
        newTestCase()
                .subject(max)
                .expression(BaseBoxedNumberValue::isMaxValue)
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
                .expression(BaseBoxedNumberValue::isMaxValue)
                .result(false)
                .name("isMaxValue")
                .expected(String.valueOf(max))
                .actual(String.valueOf(min))
                .run();
    }

    // -------------------------------------------------------------------------
    // isMinValue
    // -------------------------------------------------------------------------

    @Test
    void givenMax_whenIsMinValue_thenFalse() {
        final T max = exampleMaximumValue();
        final T min = exampleMinimumValue();
        newTestCase()
                .subject(max)
                .expression(BaseBoxedNumberValue::isMinValue)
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
                .expression(BaseBoxedNumberValue::isMinValue)
                .result(true)
                .name("isMinValue")
                .expected(String.valueOf(min))
                .actual(String.valueOf(min))
                .run();
    }

    // -------------------------------------------------------------------------
    // isZero
    // -------------------------------------------------------------------------

    @Test
    void givenPositive_whenIsZero_thenFalse() {
        final T zero = exampleZeroValue();
        final T positive = examplePositiveValue();
        newTestCase()
                .subject(positive)
                .expression(BaseBoxedNumberValue::isZero)
                .result(false)
                .name("isZero")
                .expected(described(zero))
                .actual(described(positive))
                .run();
    }

    @Test
    void givenZero_whenIsZero_thenTrue() {
        final T zero = exampleZeroValue();
        newTestCase()
                .subject(zero)
                .expression(BaseBoxedNumberValue::isZero)
                .result(true)
                .name("isZero")
                .expected(described(zero))
                .actual(described(zero))
                .run();
    }

    @Test
    void givenNegative_whenIsZero_thenFalse() {
        final T zero = exampleZeroValue();
        final T negative = exampleNegativeValue();
        newTestCase()
                .subject(negative)
                .expression(BaseBoxedNumberValue::isZero)
                .result(false)
                .name("isZero")
                .expected(described(zero))
                .actual(described(negative))
                .run();
    }

    // -------------------------------------------------------------------------
    // isNotZero
    // -------------------------------------------------------------------------

    @Test
    void givenPositive_whenIsNotZero_thenTrue() {
        final T zero = exampleZeroValue();
        final T positive = examplePositiveValue();
        newTestCase()
                .subject(positive)
                .expression(BaseBoxedNumberValue::isNotZero)
                .result(true)
                .name("isNotZero")
                .expected("not[" + described(zero) + "]")
                .actual(described(positive))
                .run();
    }

    @Test
    void givenZero_whenIsNotZero_thenFalse() {
        final T zero = exampleZeroValue();
        newTestCase()
                .subject(zero)
                .expression(BaseBoxedNumberValue::isNotZero)
                .result(false)
                .name("isNotZero")
                .expected("not[" + described(zero) + "]")
                .actual(described(zero))
                .run();
    }

    @Test
    void givenNegative_whenIsNotZero_thenTrue() {
        final T zero = exampleZeroValue();
        final T negative = exampleNegativeValue();
        newTestCase()
                .subject(negative)
                .expression(BaseBoxedNumberValue::isNotZero)
                .result(true)
                .name("isNotZero")
                .expected("not[" + described(zero) + "]")
                .actual(described(negative))
                .run();
    }

    // -------------------------------------------------------------------------
    // isPositive
    // -------------------------------------------------------------------------

    @Test
    void givenPositive_whenIsPositive_thenTrue() {
        final T zero = exampleZeroValue();
        final T positive = examplePositiveValue();
        newTestCase()
                .subject(positive)
                .expression(BaseBoxedNumberValue::isPositive)
                .result(true)
                .name("isPositive")
                .expected("> " + described(zero))
                .actual(described(positive))
                .run();
    }

    @Test
    void givenZero_whenIsPositive_thenFalse() {
        final T zero = exampleZeroValue();
        newTestCase()
                .subject(zero)
                .expression(BaseBoxedNumberValue::isPositive)
                .result(false)
                .name("isPositive")
                .expected("> " + described(zero))
                .actual(described(zero))
                .run();
    }

    @Test
    void givenNegative_whenIsPositive_thenFalse() {
        final T zero = exampleZeroValue();
        final T negative = exampleNegativeValue();
        newTestCase()
                .subject(negative)
                .expression(BaseBoxedNumberValue::isPositive)
                .result(false)
                .name("isPositive")
                .expected("> " + described(zero))
                .actual(described(negative))
                .run();
    }

    // -------------------------------------------------------------------------
    // isNotPositive
    // -------------------------------------------------------------------------

    @Test
    void givenPositive_whenIsNotPositive_thenFalse() {
        final T zero = exampleZeroValue();
        final T positive = examplePositiveValue();
        newTestCase()
                .subject(positive)
                .expression(BaseBoxedNumberValue::isNotPositive)
                .result(false)
                .name("isNotPositive")
                .expected("<= " + described(zero))
                .actual(described(positive))
                .run();
    }

    @Test
    void givenZero_whenIsNotPositive_thenTrue() {
        final T zero = exampleZeroValue();
        newTestCase()
                .subject(zero)
                .expression(BaseBoxedNumberValue::isNotPositive)
                .result(true)
                .name("isNotPositive")
                .expected("<= " + described(zero))
                .actual(described(zero))
                .run();
    }

    @Test
    void givenNegative_whenIsNotPositive_thenTrue() {
        final T zero = exampleZeroValue();
        final T negative = exampleNegativeValue();
        newTestCase()
                .subject(negative)
                .expression(BaseBoxedNumberValue::isNotPositive)
                .result(true)
                .name("isNotPositive")
                .expected("<= " + described(zero))
                .actual(described(negative))
                .run();
    }

    // -------------------------------------------------------------------------
    // isNegative
    // -------------------------------------------------------------------------

    @Test
    void givenPositive_whenIsNegative_thenFalse() {
        final T zero = exampleZeroValue();
        final T positive = examplePositiveValue();
        newTestCase()
                .subject(positive)
                .expression(BaseBoxedNumberValue::isNegative)
                .result(false)
                .name("isNegative")
                .expected("< " + described(zero))
                .actual(described(positive))
                .run();
    }

    @Test
    void givenZero_whenIsNegative_thenFalse() {
        final T zero = exampleZeroValue();
        newTestCase()
                .subject(zero)
                .expression(BaseBoxedNumberValue::isNegative)
                .result(false)
                .name("isNegative")
                .expected("< " + described(zero))
                .actual(described(zero))
                .run();
    }

    @Test
    void givenNegative_whenIsNegative_thenTrue() {
        final T zero = exampleZeroValue();
        final T negative = exampleNegativeValue();
        newTestCase()
                .subject(negative)
                .expression(BaseBoxedNumberValue::isNegative)
                .result(true)
                .name("isNegative")
                .expected("< " + described(zero))
                .actual(described(negative))
                .run();
    }

    // -------------------------------------------------------------------------
    // isNotNegative
    // -------------------------------------------------------------------------

    @Test
    void givenPositive_whenIsNotNegative_thenTrue() {
        final T zero = exampleZeroValue();
        final T positive = examplePositiveValue();
        newTestCase()
                .subject(positive)
                .expression(BaseBoxedNumberValue::isNotNegative)
                .result(true)
                .name("isNotNegative")
                .expected(">= " + described(zero))
                .actual(described(positive))
                .run();
    }

    @Test
    void givenZero_whenIsNotNegative_thenTrue() {
        final T zero = exampleZeroValue();
        newTestCase()
                .subject(zero)
                .expression(BaseBoxedNumberValue::isNotNegative)
                .result(true)
                .name("isNotNegative")
                .expected(">= " + described(zero))
                .actual(described(zero))
                .run();
    }

    @Test
    void givenNegative_whenIsNotNegative_thenFalse() {
        final T zero = exampleZeroValue();
        final T negative = exampleNegativeValue();
        newTestCase()
                .subject(negative)
                .expression(BaseBoxedNumberValue::isNotNegative)
                .result(false)
                .name("isNotNegative")
                .expected(">= " + described(zero))
                .actual(described(negative))
                .run();
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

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
