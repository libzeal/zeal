package io.github.libzeal.zeal.values.core;

import org.junit.jupiter.api.Test;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LongValueTest extends BaseWholeNumberValueTest<Long, LongValue> {

    @Override
    protected LongValue expression(final Long value) {
        return new LongValue(value);
    }

    @Override
    protected Long exampleNegativeValue() {
        return -1L;
    }

    @Override
    protected Long exampleZeroValue() {
        return 0L;
    }

    @Override
    protected Long examplePositiveValue() {
        return 1L;
    }

    @Override
    protected Long exampleMaximumValue() {
        return Long.MAX_VALUE;
    }

    @Override
    protected Long exampleMinimumValue() {
        return Long.MIN_VALUE;
    }

    @Override
    protected Long add(final Long a, final short b) {
        return a + b;
    }

    @Override
    protected Long subtract(final Long a, final short b) {
        return a - b;
    }

    // -------------------------------------------------------------------------
    // isPowerOfTwo
    // -------------------------------------------------------------------------

    @Test
    void givenLargestPowerOfTwo_whenIsPowerOfTwo_thenTrue() {
        assertTrue(new LongValue(1L << 62).isPowerOfTwo().evaluate(defaults()).isTrue());
        assertFalse(new LongValue(Long.MIN_VALUE).isPowerOfTwo().evaluate(defaults()).isTrue());
    }
}
