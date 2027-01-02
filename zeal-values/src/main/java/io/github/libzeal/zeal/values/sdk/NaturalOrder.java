package io.github.libzeal.zeal.values.sdk;

record NaturalOrder<T extends Comparable<? super T>>() implements RankOperations<T> {

    @Override
    public boolean lt(final T a, final T b) {
        return a.compareTo(b) < 0;
    }

    @Override
    public boolean lte(final T a, final T b) {
        return a.compareTo(b) <= 0;
    }
}
