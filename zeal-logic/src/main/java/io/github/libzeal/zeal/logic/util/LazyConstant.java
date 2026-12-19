package io.github.libzeal.zeal.logic.util;

import org.jspecify.annotations.Nullable;

import java.util.function.Supplier;

import static java.util.Objects.requireNonNull;

/**
 * A constant that is computed the first time it is needed and then kept. The
 * constant is computed at most once, even if it is requested by several threads
 * at the same time: the first thread computes the constant while the others
 * wait for it.
 * <p>
 * <strong>Note</strong>: This class is a substitute for
 * {@code java.lang.LazyConstant}, which is not available yet. It has the same
 * name and the same methods, so that it can be replaced by deleting this class
 * and its imports.
 *
 * @param <T>
 *         The type of the constant.
 *
 * @author Justin Albano
 */
public final class LazyConstant<T> implements Supplier<T> {

    private final Supplier<? extends T> computingFunction;
    private volatile @Nullable T value = null;

    private LazyConstant(final Supplier<? extends T> computingFunction) {
        this.computingFunction = requireNonNull(computingFunction);
    }

    /**
     * Creates a constant that is computed by the supplied function. The
     * function is not called until the constant is first requested.
     *
     * @param computingFunction
     *         The function that computes the constant.
     * @param <T>
     *         The type of the constant.
     *
     * @return The lazy constant.
     *
     * @throws NullPointerException
     *         The supplied function is {@code null}.
     */
    public static <T> LazyConstant<T> of(final Supplier<? extends T> computingFunction) {
        return new LazyConstant<>(computingFunction);
    }

    /**
     * Obtains the constant, computing it if this is the first request. If the
     * computation throws an exception, the exception is thrown to the caller
     * and the next request computes the constant again.
     *
     * @return The constant.
     *
     * @throws NullPointerException
     *         The computed constant is {@code null}.
     */
    @Override
    public T get() {

        final T existing = value;

        return existing != null ? existing : compute();
    }

    private synchronized T compute() {

        // Another thread may have computed the constant while this one waited
        final T existing = value;

        if (existing != null) {
            return existing;
        }

        final T computed = requireNonNull(computingFunction.get());

        value = computed;

        return computed;
    }
}
