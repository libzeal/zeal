package io.github.libzeal.zeal.values.primitive;

import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.Statement;
import io.github.libzeal.zeal.values.sequence.BaseOrderedSequenceValue;
import org.jspecify.annotations.Nullable;

import java.util.Comparator;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;

import static java.util.Objects.requireNonNull;

/**
 * Value containing conditions shared by all numeric array values.
 * <p>
 * Comparison is performed using the supplied comparator.
 *
 * @param <A>
 *         The type of the array (such as {@code int[]}).
 * @param <T>
 *         The type of the elements in the array (such as {@link Integer}).
 * @param <V>
 *         The implementation type (the value type) used for fluent interface
 *         return values.
 *
 * @author Justin Albano
 */
abstract class BaseNumericArrayValue<A, T extends Number, V extends BaseNumericArrayValue<A, T, V>>
        extends BaseOrderedSequenceValue<A, T, V> {

    private final PrimitiveArrayOperations<T, A> operations;
    private final Comparator<? super T> order;
    private final OrderConditions<A> orderConditions;

    BaseNumericArrayValue(
            final @Nullable A subject,
            final String name,
            final PrimitiveArrayOperations<T, A> operations,
            final Comparator<? super T> order,
            final OrderConditions<A> orderConditions
    ) {
        super(subject, name, operations);
        this.operations = requireNonNull(operations);
        this.order = requireNonNull(order);
        this.orderConditions = requireNonNull(orderConditions);
    }

    final PrimitiveArrayOperations<T, A> operations() {
        return operations;
    }

    /**
     * Checks if the value (array) is sorted in ascending order. Duplicates are
     * allowed for this condition.
     *
     * @return This value (fluent interface).
     */
    public V isAscending() {
        return append(orderConditions.isAscending());
    }

    /**
     * Checks if the value (array) is not sorted in ascending order. An array
     * with fewer than two elements is always sorted, so the condition fails.
     *
     * @return This value (fluent interface).
     */
    public V isNotAscending() {
        return append(orderConditions.isNotAscending());
    }

    /**
     * Checks if the value (array) is sorted in descending order. Duplicates are
     * allowed for this condition.
     *
     * @return This value (fluent interface).
     */
    public V isDescending() {
        return append(orderConditions.isDescending());
    }

    /**
     * Checks if the value (array) is not sorted in descending order. An array
     * with fewer than two elements is always sorted, so the condition fails.
     *
     * @return This value (fluent interface).
     */
    public V isNotDescending() {
        return append(orderConditions.isNotDescending());
    }

    final V minimumIs(final Object expected, final Predicate<? super T> matches) {
        return append(minimumIsCondition(expected, matches));
    }

    final V minimumIsNot(final Object expected, final Predicate<? super T> matches) {
        return append(
                minimumIsCondition(expected, matches).negated(ConditionName.of("minimumIsNot", expected))
        );
    }

    private Condition<A> minimumIsCondition(final Object expected, final Predicate<? super T> matches) {
        return extremeCondition("minimumIs", "min", "minimum", expected, matches, this::min);
    }

    private Optional<T> min(final A array) {
        return smallest(array, order);
    }

    final V maximumIs(final Object expected, final Predicate<? super T> matches) {
        return append(maximumIsCondition(expected, matches));
    }

    final V maximumIsNot(final Object expected, final Predicate<? super T> matches) {
        return append(
                maximumIsCondition(expected, matches).negated(ConditionName.of("maximumIsNot", expected))
        );
    }

    private Condition<A> maximumIsCondition(final Object expected, final Predicate<? super T> matches) {
        return extremeCondition("maximumIs", "max", "maximum", expected, matches, this::max);
    }

    private Condition<A> extremeCondition(
            final String method,
            final String label,
            final String extreme,
            final Object expected,
            final Predicate<? super T> matches,
            final Function<A, Optional<T>> find
    ) {
        return observing(find)
                .passesIf(found -> found.filter(matches).isPresent())
                .name(ConditionName.of(method, expected))
                .expected(Statement.of(label + " = ").value(expected))
                .actual(context -> context.observed()
                        .map(found -> Statement.of(label + " = ").value(found))
                        .orElseGet(() -> Statement.of("empty"))
                )
                .hint(context -> context.observed().isPresent() ?
                        Statement.of("The " + extreme + " element is not ").value(expected) :
                        Statement.of("An empty array has no " + extreme + " element")
                )
                .explanation(Statement.of("The " + extreme + " element is ").value(expected))
                .build();
    }

    private Optional<T> max(final A array) {
        return smallest(array, order.reversed());
    }

    private Optional<T> smallest(final A array, final Comparator<? super T> comparator) {

        final int size = operations.size(array);

        if (size == 0) {
            return Optional.empty();
        }

        T smallest = operations.elementAt(array, 0);

        for (int i = 1; i < size; i++) {

            final T current = operations.elementAt(array, i);

            if (comparator.compare(current, smallest) < 0) {
                smallest = current;
            }
        }

        return Optional.of(smallest);
    }
}
