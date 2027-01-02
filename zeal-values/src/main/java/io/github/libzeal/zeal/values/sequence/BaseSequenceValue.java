package io.github.libzeal.zeal.values.sequence;

import io.github.libzeal.zeal.values.BaseValue;
import io.github.libzeal.zeal.values.sdk.SequenceConditions;
import io.github.libzeal.zeal.values.sdk.SequenceOperations;
import io.github.libzeal.zeal.values.sdk.SizeConditions;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.Collection;
import java.util.function.Predicate;

import static java.util.Objects.requireNonNull;

/**
 * A value that represents a sequence of elements. This is not limited to
 * collection-based values; string-based values and third-party values may also
 * extend this class. The conditions are based on the operations supplied by the
 * subclass (see {@link SequenceOperations}).
 *
 * @param <S>
 *         The type of the sequence.
 * @param <T>
 *         The type of the elements of the sequence.
 * @param <V>
 *         The type of the subclass (used for fluent interfaces).
 *
 * @author Justin Albano
 */
public abstract class BaseSequenceValue<S, T extends @Nullable Object, V extends BaseSequenceValue<S, T, V>>
        extends BaseValue<S, V>
        implements Sized<V> {

    private final SequenceOperations<T, S> operations;

    /**
     * Creates a base sequence value.
     *
     * @param subject
     *         The subject of the value.
     * @param name
     *         The name of the value.
     * @param operations
     *         The operations to use in the value.
     *
     * @throws NullPointerException
     *         The name or operations are {@code null}.
     */
    protected BaseSequenceValue(final @Nullable S subject, final String name, final SequenceOperations<T, S> operations) {
        super(subject, name);
        this.operations = requireNonNull(operations);
    }

    @Override
    public V isEmpty() {
        return append(
                SizeConditions.isEmpty(operations::size)
        );
    }

    @Override
    public V isNotEmpty() {
        return append(
                SizeConditions.isNotEmpty(operations::size)
        );
    }

    @Override
    public V hasSizeOf(final int size) {
        return append(
                SizeConditions.hasSizeOf(size, operations::size)
        );
    }

    @Override
    public V doesNotHaveSizeOf(final int size) {
        return append(
                SizeConditions.doesNotHaveSizeOf(size, operations::size)
        );
    }

    @Override
    public V isLongerThan(final int size) {
        return append(
                SizeConditions.isLongerThan(size, operations::size)
        );
    }

    @Override
    public V isLongerThanOrEqualTo(final int size) {
        return append(
                SizeConditions.isLongerThanOrEqualTo(size, operations::size)
        );
    }

    @Override
    public V isShorterThan(final int size) {
        return append(
                SizeConditions.isShorterThan(size, operations::size)
        );
    }

    @Override
    public V isShorterThanOrEqualTo(final int size) {
        return append(
                SizeConditions.isShorterThanOrEqualTo(size, operations::size)
        );
    }

    @Override
    public V hasSizeBetween(final int lower, final int upper) {
        return append(
                SizeConditions.hasSizeBetween(lower, upper, operations::size)
        );
    }

    @Override
    public V doesNotHaveSizeBetween(final int lower, final int upper) {
        return append(
                SizeConditions.doesNotHaveSizeBetween(lower, upper, operations::size)
        );
    }

    /**
     * Checks that the value includes the supplied element.
     *
     * @param desired
     *         The desired element.
     *
     * @return This value (fluent interface).
     */
    public V includes(final @Nullable T desired) {
        return append(
                SequenceConditions.includes(desired, operations)
        );
    }

    /**
     * Checks that the value includes the supplied elements.
     *
     * @param desired
     *         The desired elements.
     *
     * @return This value (fluent interface).
     */
    public V includesAll(final @Nullable Collection<? extends @Nullable T> desired) {
        return append(
                SequenceConditions.includesAll(desired, operations)
        );
    }

    /**
     * Checks that the value includes the supplied elements.
     *
     * @param desired
     *         The desired elements.
     *
     * @return This value (fluent interface).
     */
    @SafeVarargs
    public final V includesAllOf(final @Nullable T... desired) {
        return includesAll(Arrays.asList(desired));
    }

    /**
     * Checks that the value includes any of the supplied elements.
     *
     * @param desired
     *         The desired elements.
     *
     * @return This value (fluent interface).
     */
    public V includesAny(final @Nullable Collection<? extends @Nullable T> desired) {
        return append(
                SequenceConditions.includesAny(desired, operations)
        );
    }

    /**
     * Checks that the value includes any of the supplied elements.
     *
     * @param desired
     *         The desired elements.
     *
     * @return This value (fluent interface).
     */
    @SafeVarargs
    public final V includesAnyOf(final @Nullable T... desired) {
        return includesAny(Arrays.asList(desired));
    }

    /**
     * Checks that the value excludes the supplied element.
     *
     * @param desired
     *         The desired element to exclude.
     *
     * @return This value (fluent interface).
     */
    public V excludes(final @Nullable T desired) {
        return append(
                SequenceConditions.excludes(desired, operations)
        );
    }

    /**
     * Checks that the value excludes the supplied elements.
     *
     * @param desired
     *         The desired elements to exclude.
     *
     * @return This value (fluent interface).
     */
    public V excludesAll(final @Nullable Collection<? extends @Nullable T> desired) {
        return append(
                SequenceConditions.excludesAll(desired, operations)
        );
    }

    /**
     * Checks that the value excludes the supplied elements.
     *
     * @param desired
     *         The desired elements to exclude.
     *
     * @return This value (fluent interface).
     */
    @SafeVarargs
    public final V excludesAllOf(final @Nullable T... desired) {
        return excludesAll(Arrays.asList(desired));
    }

    /**
     * Checks that the value excludes any of the supplied elements.
     *
     * @param desired
     *         The desired elements to exclude.
     *
     * @return This value (fluent interface).
     */
    public V excludesAny(final @Nullable Collection<? extends @Nullable T> desired) {
        return append(
                SequenceConditions.excludesAny(desired, operations)
        );
    }

    /**
     * Checks that the value excludes any of the supplied elements.
     *
     * @param desired
     *         The desired elements to exclude.
     *
     * @return This value (fluent interface).
     */
    @SafeVarargs
    public final V excludesAnyOf(final @Nullable T... desired) {
        return excludesAny(Arrays.asList(desired));
    }

    /**
     * Checks if every element of the value is one of the supplied elements. The
     * value does not need to include all of the supplied elements, and it can
     * include the same element more than once. If the value is empty, the
     * condition passes.
     * <p>
     * For example, {@code [Frodo, Frodo]} includes only {@code Frodo} and
     * {@code Sam}, but {@code [Frodo, Gollum]} does not.
     *
     * @param desired
     *         The elements that the value can include. The condition passes if
     *         this collection is {@code null}.
     *
     * @return This value (fluent interface).
     */
    public V includesOnly(final @Nullable Collection<? extends @Nullable T> desired) {
        return append(
                SequenceConditions.includesOnly(desired, operations)
        );
    }

    /**
     * Checks if every element of the value is one of the supplied elements. The
     * value does not need to include all of the supplied elements, and it can
     * include the same element more than once. If the value is empty, the
     * condition passes.
     * <p>
     * For example, {@code [Frodo, Frodo]} includes only {@code Frodo} and
     * {@code Sam}, but {@code [Frodo, Gollum]} does not.
     *
     * @param desired
     *         The elements that the value can include.
     *
     * @return This value (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied varargs argument is {@code null}.
     * @see #includesOnly(Collection)
     */
    @SafeVarargs
    public final V includesOnlyOf(final @Nullable T... desired) {
        return includesOnly(Arrays.asList(desired));
    }

    /**
     * Checks if at least one element of the value is not one of the supplied
     * elements. If the value is empty, the condition fails.
     *
     * @param undesired
     *         The elements to compare. The condition passes if this collection
     *         is {@code null}.
     *
     * @return This value (fluent interface).
     */
    public V doesNotIncludeOnly(final @Nullable Collection<? extends @Nullable T> undesired) {
        return append(
                SequenceConditions.doesNotIncludeOnly(undesired, operations)
        );
    }

    /**
     * Checks if at least one element of the value is not one of the supplied
     * elements. If the value is empty, the condition fails.
     *
     * @param undesired
     *         The elements to compare.
     *
     * @return This value (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied varargs argument is {@code null}.
     * @see #doesNotIncludeOnly(Collection)
     */
    @SafeVarargs
    public final V doesNotIncludeOnlyOf(final @Nullable T... undesired) {
        return doesNotIncludeOnly(Arrays.asList(undesired));
    }

    /**
     * Checks if the value has exactly the supplied elements, in any order. An
     * element that is supplied twice must also occur twice in the value. For
     * example, {@code [Sam, Frodo]} has exactly the elements {@code Frodo} and
     * {@code Sam}, but {@code [Sam, Frodo, Frodo]} does not.
     * <p>
     * Elements are only compared using {@link Object#equals(Object)}, so they
     * do not need a hash code or an order. Each element can be compared to all
     * of the others, so this condition is slow for very large values, such as
     * those with more than 100,000 elements.
     *
     * @param desired
     *         The desired elements. The condition fails if this collection is
     *         {@code null}.
     *
     * @return This value (fluent interface).
     */
    public V hasElementsExactly(final @Nullable Collection<? extends @Nullable T> desired) {
        return append(
                SequenceConditions.hasElementsExactly(desired, operations)
        );
    }

    /**
     * Checks if the value has exactly the supplied elements, in any order. An
     * element that is supplied twice must also occur twice in the value. For
     * example, {@code [Sam, Frodo]} has exactly the elements {@code Frodo} and
     * {@code Sam}, but {@code [Sam, Frodo, Frodo]} does not.
     * <p>
     * Elements are only compared using {@link Object#equals(Object)}, so they
     * do not need a hash code or an order. Each element can be compared to all
     * of the others, so this condition is slow for very large values, such as
     * those with more than 100,000 elements.
     *
     * @param desired
     *         The desired elements.
     *
     * @return This value (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied varargs argument is {@code null}.
     * @see #hasElementsExactly(Collection)
     */
    @SafeVarargs
    public final V hasElementsExactlyOf(final @Nullable T... desired) {
        return hasElementsExactly(Arrays.asList(desired));
    }

    /**
     * Checks if the value does not have exactly the supplied elements, in any
     * order. This condition passes if an element is missing, is not one of the
     * supplied elements, or occurs a different number of times.
     * <p>
     * Elements are only compared using {@link Object#equals(Object)}, so they
     * do not need a hash code or an order. Each element can be compared to all
     * of the others, so this condition is slow for very large values, such as
     * those with more than 100,000 elements.
     *
     * @param undesired
     *         The undesired elements. The condition fails if this collection is
     *         {@code null}.
     *
     * @return This value (fluent interface).
     */
    public V doesNotHaveElementsExactly(final @Nullable Collection<? extends @Nullable T> undesired) {
        return append(
                SequenceConditions.doesNotHaveElementsExactly(undesired, operations)
        );
    }

    /**
     * Checks if the value does not have exactly the supplied elements, in any
     * order. This condition passes if an element is missing, is not one of the
     * supplied elements, or occurs a different number of times.
     * <p>
     * Elements are only compared using {@link Object#equals(Object)}, so they
     * do not need a hash code or an order. Each element can be compared to all
     * of the others, so this condition is slow for very large values, such as
     * those with more than 100,000 elements.
     *
     * @param undesired
     *         The undesired elements.
     *
     * @return This value (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied varargs argument is {@code null}.
     * @see #doesNotHaveElementsExactly(Collection)
     */
    @SafeVarargs
    public final V doesNotHaveElementsExactlyOf(final @Nullable T... undesired) {
        return doesNotHaveElementsExactly(Arrays.asList(undesired));
    }

    /**
     * Checks if at least one element occurs more than once in the value.
     * <p>
     * Elements are only compared using {@link Object#equals(Object)}, so they
     * do not need a hash code or an order. Each element can be compared to all
     * of the others, so this condition is slow for very large values, such as
     * those with more than 100,000 elements.
     *
     * @return This value (fluent interface).
     */
    public V hasDuplicates() {
        return append(
                SequenceConditions.hasDuplicates(operations)
        );
    }

    /**
     * Checks if every element occurs only once in the value. If the value is
     * empty, the condition passes.
     * <p>
     * Elements are only compared using {@link Object#equals(Object)}, so they
     * do not need a hash code or an order. Each element can be compared to all
     * of the others, so this condition is slow for very large values, such as
     * those with more than 100,000 elements.
     *
     * @return This value (fluent interface).
     */
    public V doesNotHaveDuplicates() {
        return append(
                SequenceConditions.doesNotHaveDuplicates(operations)
        );
    }

    /**
     * Checks that the desired element occurs the desired number of times.
     *
     * @param desired
     *         The desired element.
     * @param times
     *         The desired number of times the supplied element should occur.
     *
     * @return This value (fluent interface).
     */
    public V includesExactly(final @Nullable T desired, final long times) {
        return append(
                SequenceConditions.includesExactly(desired, times, operations)
        );
    }

    /**
     * Checks that the desired element occurs exactly once.
     *
     * @param desired
     *         The desired element.
     *
     * @return This value (fluent interface).
     */
    public V includesOnce(final @Nullable T desired) {
        return includesExactly(desired, 1);
    }

    /**
     * Checks that the supplied element does not occur the supplied number of
     * times. It may occur more or fewer times, or not at all.
     *
     * @param desired
     *         The element to search for.
     * @param times
     *         The number of times it should not occur.
     *
     * @return This value (fluent interface).
     */
    public V doesNotIncludeExactly(final @Nullable T desired, final long times) {
        return append(
                SequenceConditions.doesNotIncludeExactly(desired, times, operations)
        );
    }

    /**
     * Checks that the supplied element does not occur exactly once. It may
     * occur more than once, or not at all.
     *
     * @param desired
     *         The element to search for.
     *
     * @return This value (fluent interface).
     */
    public V doesNotIncludeOnce(final @Nullable T desired) {
        return doesNotIncludeExactly(desired, 1);
    }

    /**
     * Checks that the desired element occurs more than the desired number of
     * times.
     *
     * @param desired
     *         The desired element.
     * @param times
     *         The minimum number of times, exclusively, the supplied element
     *         should occur.
     *
     * @return This value (fluent interface).
     */
    public V includesMoreThan(final @Nullable T desired, final long times) {
        return append(
                SequenceConditions.includesMoreThan(desired, times, operations)
        );
    }

    /**
     * Checks that the desired element occurs more than or equal the desired
     * number of times.
     *
     * @param desired
     *         The desired element.
     * @param times
     *         The minimum number of times, inclusively, the supplied element
     *         should occur.
     *
     * @return This value (fluent interface).
     */
    public V includesMoreThanOrEqualTo(final @Nullable T desired, final long times) {
        return append(
                SequenceConditions.includesMoreThanOrEqualTo(desired, times, operations)
        );
    }

    /**
     * Checks that the desired element occurs less than the desired number of
     * times.
     *
     * @param desired
     *         The desired element.
     * @param times
     *         The maximum number of times, exclusively, the supplied element
     *         should occur.
     *
     * @return This value (fluent interface).
     */
    public V includesLessThan(final @Nullable T desired, final long times) {
        return append(
                SequenceConditions.includesLessThan(desired, times, operations)
        );
    }

    /**
     * Checks that the desired element occurs less than or equal the desired
     * number of times.
     *
     * @param desired
     *         The desired element.
     * @param times
     *         The maximum number of times, inclusively, the supplied element
     *         should occur.
     *
     * @return This value (fluent interface).
     */
    public V includesLessThanOrEqualTo(final @Nullable T desired, final long times) {
        return append(
                SequenceConditions.includesLessThanOrEqualTo(desired, times, operations)
        );
    }

    /**
     * Checks that all elements of the value satisfy the supplied predicate. If
     * the value is empty, the condition passes.
     *
     * @param predicate
     *         The predicate that all elements should satisfy.
     *
     * @return This value (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied predicate is {@code null}.
     */
    public V allSatisfy(final Predicate<? super T> predicate) {
        return append(
                SequenceConditions.allSatisfy(predicate, operations)
        );
    }

    /**
     * Checks that at least one element of the value does not satisfy the
     * supplied predicate. If the value is empty, the condition fails.
     *
     * @param predicate
     *         The predicate that at least one element should not satisfy.
     *
     * @return This value (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied predicate is {@code null}.
     */
    public V notAllSatisfy(final Predicate<? super T> predicate) {
        return append(
                SequenceConditions.notAllSatisfy(predicate, operations)
        );
    }

    /**
     * Checks that at least one element of the value satisfies the supplied
     * predicate. If the value is empty, the condition fails.
     *
     * @param predicate
     *         The predicate that at least one element should satisfy.
     *
     * @return This value (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied predicate is {@code null}.
     */
    public V anySatisfies(final Predicate<? super T> predicate) {
        return append(
                SequenceConditions.anySatisfies(predicate, operations)
        );
    }

    /**
     * Checks that no element of the value satisfies the supplied predicate. If
     * the value is empty, the condition passes.
     *
     * @param predicate
     *         The predicate that no element should satisfy.
     *
     * @return This value (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied predicate is {@code null}.
     */
    public V noneSatisfies(final Predicate<? super T> predicate) {
        return append(
                SequenceConditions.noneSatisfies(predicate, operations)
        );
    }

    /**
     * Checks if exactly the supplied number of elements satisfy the supplied
     * predicate.
     *
     * @param count
     *         The desired number of elements.
     * @param predicate
     *         The predicate used to test each element.
     *
     * @return This value (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied predicate is {@code null}.
     */
    public V exactlySatisfy(final long count, final Predicate<? super T> predicate) {
        return append(
                SequenceConditions.exactlySatisfy(count, predicate, operations)
        );
    }

    /**
     * Checks if the number of elements that satisfy the supplied predicate
     * differs from the supplied number.
     *
     * @param count
     *         The undesired number of elements.
     * @param predicate
     *         The predicate used to test each element.
     *
     * @return This value (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied predicate is {@code null}.
     */
    public V doesNotExactlySatisfy(final long count, final Predicate<? super T> predicate) {
        return append(
                SequenceConditions.doesNotExactlySatisfy(count, predicate, operations)
        );
    }
}
