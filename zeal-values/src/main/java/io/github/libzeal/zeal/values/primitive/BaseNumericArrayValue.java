package io.github.libzeal.zeal.values.primitive;

import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.Statement;
import io.github.libzeal.zeal.values.sequence.OrderedSequenceValue;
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
        extends OrderedSequenceValue<A, T, V> {

    private final PrimitiveArrayOperations<T, A> operations;
    private final Comparator<? super T> order;

    BaseNumericArrayValue(
            final @Nullable A subject,
            final String name,
            final PrimitiveArrayOperations<T, A> operations,
            final Comparator<? super T> order
    ) {
        super(subject, name, operations);
        this.operations = requireNonNull(operations);
        this.order = requireNonNull(order);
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
        return append(isAscendingCondition());
    }

    private Condition<A> isAscendingCondition() {
        return orderCondition("isAscending", "ascending", "greater", this::firstDescent);
    }

    /**
     * Checks if the value (array) is sorted in descending order. Duplicates are
     * allowed for this condition.
     *
     * @return This value (fluent interface).
     */
    public V isDescending() {
        return append(isDescendingCondition());
    }

    private Condition<A> isDescendingCondition() {
        return orderCondition("isDescending", "descending", "less", this::firstAscent);
    }

    private Condition<A> orderCondition(
            final String method,
            final String order,
            final String comparison,
            final Function<A, Optional<OutOfOrder<T>>> findOutOfOrder
    ) {
        return observing(findOutOfOrder)
                .passesIf(Optional::isEmpty)
                .name(ConditionName.of(method))
                .expected(order)
                .actual(context -> Statement.of(context.passed() ? order : "not " + order))
                .hint(context -> context.observed()
                        .map(pair -> pair.describe(comparison))
                        .orElseGet(() -> Statement.of(""))
                )
                .explanation("All elements are in " + order + " order")
                .build();
    }

    final V minimumIs(final Object expected, final Predicate<? super T> matches) {
        return append(minIsCondition(expected, matches));
    }

    private Condition<A> minIsCondition(final Object expected, final Predicate<? super T> matches) {
        return extremeCondition("minIs", "min", "minimum", expected, matches, this::min);
    }

    private Optional<T> min(final A array) {
        return smallest(array, order);
    }

    final V maximumIs(final Object expected, final Predicate<? super T> matches) {
        return append(maxIsCondition(expected, matches));
    }

    private Condition<A> maxIsCondition(final Object expected, final Predicate<? super T> matches) {
        return extremeCondition("maxIs", "max", "maximum", expected, matches, this::max);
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

    private Optional<OutOfOrder<T>> firstDescent(final A array) {
        return firstOutOfOrder(array, order);
    }

    private Optional<OutOfOrder<T>> firstAscent(final A array) {
        return firstOutOfOrder(array, order.reversed());
    }

    /**
     * Finds the first element that is greater than its next element using the
     * supplied comparator.
     *
     * @param array
     *         The array to search for the out-of-order element.
     * @param comparator
     *         The comparator used to compare each subsequent element.
     *
     * @return An {@link Optional} populated with the first out-of-order element
     * if an out-of-order element is found; an empty {@link Optional}
     * otherwise.
     */
    private Optional<OutOfOrder<T>> firstOutOfOrder(final A array, final Comparator<? super T> comparator) {

        for (int i = 0; i + 1 < operations.size(array); i++) {

            final T current = operations.elementAt(array, i);
            final T next = operations.elementAt(array, i + 1);

            if (comparator.compare(current, next) > 0) {
                return Optional.of(new OutOfOrder<>(i, current, next));
            }
        }

        return Optional.empty();
    }

    private record OutOfOrder<T>(int index, T current, T next) {

        Statement describe(final String comparison) {
            return Statement.of("Element ")
                    .value(current)
                    .literal(" at index ")
                    .value(index)
                    .literal(" is " + comparison + " than element ")
                    .value(next)
                    .literal(" at index ")
                    .value(index + 1);
        }
    }
}
