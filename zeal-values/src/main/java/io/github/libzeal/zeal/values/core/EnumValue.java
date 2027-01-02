package io.github.libzeal.zeal.values.core;

import org.jspecify.annotations.Nullable;

/**
 * A value used to evaluate {@link Enum} instances.
 *
 * @param <T>
 *         The type of the enum being evaluated.
 *
 * @author Justin Albano
 */
public final class EnumValue<T extends Enum<T>> extends BaseEnumValue<T, EnumValue<T>> {

    /**
     * Creates a new expression for the supplied subject.
     *
     * @param subject
     *         The subject of the expression.
     */
    public EnumValue(final @Nullable T subject) {
        super(subject);
    }
}