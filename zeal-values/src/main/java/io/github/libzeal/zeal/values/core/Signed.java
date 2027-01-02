package io.github.libzeal.zeal.values.core;

public interface Signed<V extends Signed<V>> {

    V isZero();

    V isNotZero();

    V isPositive();

    V isNotPositive();

    V isNegative();

    V isNotNegative();
}
