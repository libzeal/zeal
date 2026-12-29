package io.github.libzeal.zeal.report.tree;

public final class Limits {

    private Limits() {
    }

    public static int requireAtLeast(final int minimum, final int value, final String name) {

        if (value < minimum) {
            throw new IllegalArgumentException("The " + name + " must be at least " + minimum + ", but was " + value);
        }

        return value;
    }
}
