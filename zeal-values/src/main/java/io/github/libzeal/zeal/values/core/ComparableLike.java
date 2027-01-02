package io.github.libzeal.zeal.values.core;

import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.values.BaseValue;
import io.github.libzeal.zeal.values.sdk.RankOperations;
import io.github.libzeal.zeal.values.sdk.RankedConditions;
import org.jspecify.annotations.Nullable;

/**
 * A value whose subject is {@link Comparable}, such as a string, a character,
 * or an enum. Subjects are compared using
 * {@link Comparable#compareTo(Object)}.
 * <p>
 * A value that extends {@link BaseValue} only has to implement this interface
 * to inherit the comparison conditions, such as {@link #isLessThan} and
 * {@link #isBetween}. For example:
 * <pre>{@code
 * public final class RingValue extends BaseValue<Ring, RingValue>
 *         implements ComparableLike<Ring, RingValue> {
 *
 *     public RingValue(final @Nullable Ring subject) {
 *         super(subject, "Ring value");
 *     }
 * }
 * }</pre>
 *
 * @param <T>
 *         The type of the subject.
 * @param <V>
 *         The type of the implementing value (used for fluent interfaces).
 *
 * @author Justin Albano
 */
public interface ComparableLike<T extends Comparable<? super T>, V extends ComparableLike<T, V>> extends Ranked<T, V> {

    /**
     * Checks if the subject passes the supplied condition. The check fails if
     * the supplied condition is {@code null}.
     *
     * @param condition
     *         The condition.
     *
     * @return This value (fluent interface).
     */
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
