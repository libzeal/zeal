package io.github.libzeal.zeal.values.core;

import org.jspecify.annotations.Nullable;

public interface Ranked<T, V extends Ranked<T, V>> {

    V isLessThan(@Nullable T value);

    V isLessThanOrEqualTo(@Nullable T value);

    V isGreaterThan(@Nullable T value);

    V isGreaterThanOrEqualTo(@Nullable T value);

    V isBetween(@Nullable T lower, @Nullable T upper);

    V isNotBetween(@Nullable T lower, @Nullable T upper);
}
