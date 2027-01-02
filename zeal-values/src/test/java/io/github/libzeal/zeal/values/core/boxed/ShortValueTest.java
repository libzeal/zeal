package io.github.libzeal.zeal.values.core.boxed;

class ShortValueTest extends BaseBoxedWholeNumberValueTest<Short, ShortValue> {

    @Override
    protected ShortValue expression(final Short value) {
        return new ShortValue(value);
    }

    @Override
    protected Short exampleNegativeValue() {
        return -1;
    }

    @Override
    protected Short exampleZeroValue() {
        return 0;
    }

    @Override
    protected Short examplePositiveValue() {
        return 1;
    }

    @Override
    protected Short exampleMaximumValue() {
        return Short.MAX_VALUE;
    }

    @Override
    protected Short exampleMinimumValue() {
        return Short.MIN_VALUE;
    }

    @Override
    protected Short add(final Short a, final short b) {
        return (short) (a + b);
    }

    @Override
    protected Short subtract(final Short a, final short b) {
        return (short) (a - b);
    }
}
