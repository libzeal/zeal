package io.github.libzeal.zeal.values.primitive;

import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder;
import io.github.libzeal.zeal.logic.unary.Statement;

import java.util.Comparator;
import java.util.Optional;
import java.util.function.Function;

record OrderConditions<A>(Condition<A> isAscending, Condition<A> isDescending) {

    static <A, T> OrderConditions<A> of(
            final PrimitiveArrayOperations<T, A> operations,
            final Comparator<? super T> order
    ) {

        final Comparator<? super T> reversed = order.reversed();

        return new OrderConditions<>(
                condition("isAscending", "ascending", "greater", array -> firstOutOfOrder(array, operations, order)),
                condition("isDescending", "descending", "less", array -> firstOutOfOrder(array, operations, reversed))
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
