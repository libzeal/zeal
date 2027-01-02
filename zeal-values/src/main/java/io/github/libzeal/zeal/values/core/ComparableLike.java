package io.github.libzeal.zeal.values.core;

import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.values.sdk.RankOperations;
import io.github.libzeal.zeal.values.sdk.RankedConditions;
import org.jspecify.annotations.Nullable;

public interface ComparableLike<T extends Comparable<? super T>, V extends ComparableLike<T, V>> extends Ranked<T, V> {

    V is(@Nullable Condition<? super T> condition);

    @Override
    default V isLessThan(final @Nullable T value) {
        return is(RankedConditions.isLessThan(value, RankOperations.natural()));
    }

    @Override
    default V isLessThanOrEqualTo(final @Nullable T value) {
        return is(RankedConditions.isLessThanOrEqualTo(value, RankOperations.natural()));
    }

    @Override
    default V isGreaterThan(final @Nullable T value) {
        return is(RankedConditions.isGreaterThan(value, RankOperations.natural()));
    }

    @Override
    default V isGreaterThanOrEqualTo(final @Nullable T value) {
        return is(RankedConditions.isGreaterThanOrEqualTo(value, RankOperations.natural()));
    }

    @Override
    default V isBetween(final @Nullable T lower, final @Nullable T upper) {
        return is(RankedConditions.isBetween(lower, upper, RankOperations.natural()));
    }

    @Override
    default V isNotBetween(final @Nullable T lower, final @Nullable T upper) {
        return is(RankedConditions.isNotBetween(lower, upper, RankOperations.natural()));
    }
}
