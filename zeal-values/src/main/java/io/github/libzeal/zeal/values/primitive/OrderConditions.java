package io.github.libzeal.zeal.values.primitive;

import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder;
import io.github.libzeal.zeal.logic.unary.Statement;

import java.util.Comparator;
import java.util.Optional;
import java.util.function.Function;

/**
 * The conditions that check the order of the elements in an array.
 * <p>
 * These conditions have no arguments, so they are created once for each type of
 * array and shared by every value of that type.
 *
 * @param isAscending
 *         Checks if no element is greater than the next element.
 * @param isNotAscending
 *         Checks if any element is greater than the next element.
 * @param isDescending
 *         Checks if no element is less than the next element.
 * @param isNotDescending
 *         Checks if any element is less than the next element.
 * @param <A>
 *         The type of the array (such as {@code int[]}).
 *
 * @author Justin Albano
 */
record OrderConditions<A>(
        Condition<A> isAscending,
        Condition<A> isNotAscending,
        Condition<A> isDescending,
        Condition<A> isNotDescending
) {

    /**
     * Creates the order conditions of a type of array.
     *
     * @param operations
     *         The operations used to read the elements of an array.
     * @param order
     *         The comparator that defines the ascending order of the elements.
     * @param <A>
     *         The type of the array (such as {@code int[]}).
     * @param <T>
     *         The type of the elements in the array (such as {@link Integer}).
     *
     * @return The order conditions of the type of array.
     */
    static <A, T> OrderConditions<A> of(
            final PrimitiveArrayOperations<T, A> operations,
            final Comparator<? super T> order
    ) {

        final Comparator<? super T> reversed = order.reversed();

        final Condition<A> isAscending =
                condition("isAscending", "ascending", "greater", array -> firstOutOfOrder(array, operations, order));
        final Condition<A> isDescending =
                condition("isDescending", "descending", "less", array -> firstOutOfOrder(array, operations, reversed));

        return new OrderConditions<>(
                isAscending,
                isAscending.negated(ConditionName.of("isNotAscending")),
                isDescending,
                isDescending.negated(ConditionName.of("isNotDescending"))
        );
    }

    private static <A, T> Condition<A> condition(
            final String method,
            final String order,
            final String comparison,
            final Function<A, Optional<OutOfOrder<T>>> findOutOfOrder
    ) {
        return ConditionBuilder.observing(findOutOfOrder)
                .passesIf(Optional::isEmpty)
                .name(ConditionName.of(method))
                .expected(order)
                .negatedExpected("not " + order)
                .actual(context -> Statement.of(context.passed() ? order : "not " + order))
                .hint(context -> context.observed()
                        .map(pair -> pair.describe(comparison))
                        .orElseGet(() -> Statement.of(""))
                )
                .explanation("All elements are in " + order + " order")
                .build();
    }

    /**
     * Finds the first element that is greater than its next element using the
     * supplied comparator.
     *
     * @param array
     *         The array to search for the out-of-order element.
     * @param operations
     *         The operations used to read the elements of the array.
     * @param comparator
     *         The comparator used to compare each subsequent element.
     *
     * @return An {@link Optional} populated with the first out-of-order element
     * if an out-of-order element is found; an empty {@link Optional}
     * otherwise.
     */
    private static <A, T> Optional<OutOfOrder<T>> firstOutOfOrder(
            final A array,
            final PrimitiveArrayOperations<T, A> operations,
            final Comparator<? super T> comparator
    ) {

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
