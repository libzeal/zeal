package io.github.libzeal.zeal.values.core.boxed;

import org.junit.jupiter.api.Test;

public abstract class BaseBoxedWholeNumberValueTest<T extends Number, E extends BaseBoxedWholeNumberValue<T, E>>
    extends BaseBoxedNumberValueTest<T, E> {

    // -------------------------------------------------------------------------
    // isEven
    // -------------------------------------------------------------------------

    @Test
    void givenPositiveEven_whenIsEven_thenTrue() {
        newTestCase()
            .subject(add(exampleZeroValue(), (short) 2))
            .expression(BaseBoxedWholeNumberValue::isEven)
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
            .expression(BaseBoxedWholeNumberValue::isEven)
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
            .expression(BaseBoxedWholeNumberValue::isEven)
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
            .expression(BaseBoxedWholeNumberValue::isEven)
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
            .expression(BaseBoxedWholeNumberValue::isEven)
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
            .expression(BaseBoxedWholeNumberValue::isOdd)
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
            .expression(BaseBoxedWholeNumberValue::isOdd)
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
            .expression(BaseBoxedWholeNumberValue::isOdd)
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
            .expression(BaseBoxedWholeNumberValue::isOdd)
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
            .expression(BaseBoxedWholeNumberValue::isOdd)
            .result(false)
            .name("isOdd")
            .expected("odd")
            .actual("-2")
            .run();
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    protected abstract T add(T a, short b);

    protected abstract T subtract(T a, short b);
}
