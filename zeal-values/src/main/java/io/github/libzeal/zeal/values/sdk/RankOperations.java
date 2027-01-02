package io.github.libzeal.zeal.values.sdk;

public interface RankOperations<T> {

    static <T extends Comparable<? super T>> RankOperations<T> natural() {
        return new NaturalOrder<>();
    }

    boolean lt(T a, T b);

    boolean lte(T a, T b);

    default boolean gt(final T a, final T b) {
        return lt(b, a);
    }

    default boolean gte(final T a, final T b) {
        return lte(b, a);
    }
}
