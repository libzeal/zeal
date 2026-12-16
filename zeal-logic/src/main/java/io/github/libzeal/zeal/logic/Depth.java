package io.github.libzeal.zeal.logic;

final class Depth {

    private Depth() {
    }

    public static int of(final CompoundExpression expression) {

        int deepest = 0;

        for (final Expression child : expression.children()) {
            deepest = Math.max(deepest, child.depth());
        }

        return 1 + deepest;
    }
}
