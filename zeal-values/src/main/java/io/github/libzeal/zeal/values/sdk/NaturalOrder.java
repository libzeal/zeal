package io.github.libzeal.zeal.values.sdk;

/**
 * The operations that rank values using {@link Comparable#compareTo(Object)}.
 *
 * @param <T>
 *         The type of the values.
 *
 * @author Justin Albano
 */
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
