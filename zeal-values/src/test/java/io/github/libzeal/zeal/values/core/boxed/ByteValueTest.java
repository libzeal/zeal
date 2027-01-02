package io.github.libzeal.zeal.values.core.boxed;

class ByteValueTest extends BaseBoxedWholeNumberValueTest<Byte, ByteValue> {

    @Override
    protected ByteValue expression(final Byte value) {
        return new ByteValue(value);
    }

    @Override
    protected Byte exampleNegativeValue() {
        return -1;
    }

    @Override
    protected Byte exampleZeroValue() {
        return 0;
    }

    @Override
    protected Byte examplePositiveValue() {
        return 1;
    }

    @Override
    protected Byte exampleMaximumValue() {
        return Byte.MAX_VALUE;
    }

    @Override
    protected Byte exampleMinimumValue() {
        return Byte.MIN_VALUE;
    }

    @Override
    protected Byte add(final Byte a, final short b) {
        return (byte) (a + b);
    }

    @Override
    protected Byte subtract(final Byte a, final short b) {
        return (byte) (a - b);
    }
}
