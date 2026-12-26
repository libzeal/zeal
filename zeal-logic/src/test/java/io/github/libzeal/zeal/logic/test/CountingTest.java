package io.github.libzeal.zeal.logic.test;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.Expressions;

import java.util.function.BooleanSupplier;

public final class CountingTest implements BooleanSupplier {

    private final boolean result;
    private int count = 0;

    public CountingTest(final boolean result) {
        this.result = result;
    }

    @Override
    public boolean getAsBoolean() {

        count++;

        return result;
    }

    public Expression expression() {
        return Expressions.of("counting test", this);
    }

    public int count() {
        return count;
    }
}
