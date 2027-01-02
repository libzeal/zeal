package io.github.libzeal.zeal.values.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

public abstract class BaseWholeNumberValueTest<T extends Number, E extends BaseWholeNumberValue<T, E>>
    extends BaseNumberValueTest<T, E> {

    // -------------------------------------------------------------------------
    // isEven
    // -------------------------------------------------------------------------

    @Test
    void givenPositiveEven_whenIsEven_thenTrue() {
        newTestCase()
            .subject(add(exampleZeroValue(), (short) 2))
            .expression(BaseWholeNumberValue::isEven)
            .result(true)
            .name("isEven")
            .expected("even")
            .actual("2")
            .run();
    }

    @Test
    void givenPositiveOdd_whenIsEven_thenFalse() {
        newTestCase()
            .subject(add(exampleZeroValue(), (short) 1))
            .expression(BaseWholeNumberValue::isEven)
            .result(false)
            .name("isEven")
            .expected("even")
            .actual("1")
            .run();
    }

    @Test
    void givenZero_whenIsEven_thenTrue() {
        newTestCase()
            .subject(exampleZeroValue())
            .expression(BaseWholeNumberValue::isEven)
            .result(true)
            .name("isEven")
            .expected("even")
            .actual("0")
            .run();
    }

    @Test
    void givenNegativeOdd_whenIsEven_thenFalse() {
        newTestCase()
            .subject(subtract(exampleZeroValue(), (short) 1))
            .expression(BaseWholeNumberValue::isEven)
            .result(false)
            .name("isEven")
            .expected("even")
            .actual("-1")
            .run();
    }

    @Test
    void givenNegativeEven_whenIsEven_thenTrue() {
        newTestCase()
            .subject(subtract(exampleZeroValue(), (short) 2))
            .expression(BaseWholeNumberValue::isEven)
            .result(true)
            .name("isEven")
            .expected("even")
            .actual("-2")
            .run();
    }

    // -------------------------------------------------------------------------
    // isOdd
    // -------------------------------------------------------------------------

    @Test
    void givenPositiveEven_whenIsOdd_thenFalse() {
        newTestCase()
            .subject(add(exampleZeroValue(), (short) 2))
            .expression(BaseWholeNumberValue::isOdd)
            .result(false)
            .name("isOdd")
            .expected("odd")
            .actual("2")
            .run();
    }

    @Test
    void givenPositiveOdd_whenIsOdd_thenTrue() {
        newTestCase()
            .subject(add(exampleZeroValue(), (short) 1))
            .expression(BaseWholeNumberValue::isOdd)
            .result(true)
            .name("isOdd")
            .expected("odd")
            .actual("1")
            .run();
    }

    @Test
    void givenZero_whenIsOdd_thenFalse() {
        newTestCase()
            .subject(exampleZeroValue())
            .expression(BaseWholeNumberValue::isOdd)
            .result(false)
            .name("isOdd")
            .expected("odd")
            .actual("0")
            .run();
    }

    @Test
    void givenNegativeOdd_whenIsOdd_thenTrue() {
        newTestCase()
            .subject(subtract(exampleZeroValue(), (short) 1))
            .expression(BaseWholeNumberValue::isOdd)
            .result(true)
            .name("isOdd")
            .expected("odd")
            .actual("-1")
            .run();
    }

    @Test
    void givenNegativeEven_whenIsOdd_thenFalse() {
        newTestCase()
            .subject(subtract(exampleZeroValue(), (short) 2))
            .expression(BaseWholeNumberValue::isOdd)
            .result(false)
            .name("isOdd")
            .expected("odd")
            .actual("-2")
            .run();
    }

    // -------------------------------------------------------------------------
    // isMultipleOf
    // -------------------------------------------------------------------------

    @Test
    void givenZeroDivisor_whenIsMultipleOf_thenExceptionThrown() {

        final E value = expression(exampleZeroValue());

        assertThrows(IllegalArgumentException.class, () -> value.isMultipleOf(0));
    }

    // -------------------------------------------------------------------------
    // isNotMultipleOf
    // -------------------------------------------------------------------------

    @Test
    void givenZeroDivisor_whenIsNotMultipleOf_thenExceptionThrown() {

        final E value = expression(exampleZeroValue());

        assertThrows(IllegalArgumentException.class, () -> value.isNotMultipleOf(0));
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    protected abstract T add(T a, short b);

    protected abstract T subtract(T a, short b);
}
