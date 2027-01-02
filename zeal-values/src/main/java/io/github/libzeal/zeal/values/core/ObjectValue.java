package io.github.libzeal.zeal.values.core;

import io.github.libzeal.zeal.values.BaseValue;
import org.jspecify.annotations.Nullable;

/**
 * A value used to evaluate arrays.
 *
 * @param <T>
 *         The type of the elements in the array.
 *
 * @author Justin Albano
 */
public final class ObjectValue<T> extends BaseValue<T, ObjectValue<T>> {

    /**
     * Creates a new expression for the supplied subject.
     *
     * @param subject
     *         The subject of the expression.
     */
    public ObjectValue(final @Nullable T subject) {
        super(subject);
    }
}