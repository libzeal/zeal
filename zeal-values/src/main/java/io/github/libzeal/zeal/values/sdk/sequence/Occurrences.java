package io.github.libzeal.zeal.values.sdk.sequence;

import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder;
import io.github.libzeal.zeal.logic.unary.Names;
import org.jspecify.annotations.Nullable;

import java.util.function.LongPredicate;
import java.util.function.ToLongBiFunction;

import static io.github.libzeal.zeal.logic.describe.ValueDescriber.quote;
import static java.util.Objects.requireNonNull;

/**
 * A fluent builder for conditions that count the occurrences of an element in a
 * sequence, created using
 * {@link SequenceConditions#occurrences(SequenceOperations)}:
 * <pre>{@code
 * SequenceConditions.occurrences(ops).of(desired).moreThan(2)
 * }</pre>
 * Each condition is named after the method of the value that it mirrors, such
 * as {@code includesMoreThan[a, 2]}. Occurrences can be counted in any subject,
 * such as the values of a map (see
 * {@link #counting(String, ToLongBiFunction)}).
 *
 * @param <T>
 *         The type of the elements of the sequence.
 * @param <S>
 *         The type of the sequence.
 *
 * @author Justin Albano
 */
public final class Occurrences<T extends @Nullable Object, S> {

    private final String method;
    private final ToLongBiFunction<? super S, ? super T> count;

    private Occurrences(final String method, final ToLongBiFunction<? super S, ? super T> count) {
        this.method = requireNonNull(method);
        this.count = requireNonNull(count);
    }

    /**
     * Starts a condition that counts the occurrences of an element using the
     * supplied function. The name of each condition starts with the supplied
     * method prefix, followed by the comparison, such as
     * {@code includesValueMoreThan} for a prefix of {@code includesValue}.
     *
     * @param method
     *         The prefix of the names of the conditions.
     * @param count
     *         The function that counts the occurrences of an element in a
     *         subject.
     * @param <T>
     *         The type of the elements.
     * @param <S>
     *         The type of the subject.
     *
     * @return The builder (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied prefix or function is {@code null}.
     */
    public static <T extends @Nullable Object, S> Occurrences<T, S> counting(
            final String method,
            final ToLongBiFunction<? super S, ? super T> count
    ) {
        return new Occurrences<>(method, count);
    }

    /**
     * Sets the element whose occurrences are counted.
     *
     * @param desired
     *         The element to count.
     *
     * @return The builder (fluent interface), which accepts the desired number
     * of occurrences.
     */
    public Of<T, S> of(final @Nullable T desired) {
        return new Of<>(this, desired);
    }

    /**
     * The final step of the builder, which creates a condition from the desired
     * number of occurrences.
     *
     * @param <T>
     *         The type of the elements of the sequence.
     * @param <S>
     *         The type of the sequence.
     */
    public static final class Of<T extends @Nullable Object, S> {

        private final Occurrences<T, S> occurrences;
        private final @Nullable T desired;

        private Of(final Occurrences<T, S> occurrences, final @Nullable T desired) {
            this.occurrences = occurrences;
            this.desired = desired;
        }

        /**
         * Creates a condition that passes if the element occurs exactly the
         * supplied number of times.
         *
         * @param times
         *         The desired number of occurrences.
         *
         * @return The condition.
         */
        public Condition<S> exactly(final long times) {
            return count("Exactly", "", times, count -> count == times);
        }

        /**
         * Creates a condition that passes if the element occurs more than the
         * supplied number of times.
         *
         * @param times
         *         The number of occurrences to exceed.
         *
         * @return The condition.
         */
        public Condition<S> moreThan(final long times) {
            return count("MoreThan", "more than ", times, count -> count > times);
        }

        /**
         * Creates a condition that passes if the element occurs at least the
         * supplied number of times.
         *
         * @param times
         *         The minimum number of occurrences.
         *
         * @return The condition.
         */
        public Condition<S> moreThanOrEqualTo(final long times) {
            return count("MoreThanOrEqualTo", "more than or equal to ", times, count -> count >= times);
        }

        /**
         * Creates a condition that passes if the element occurs fewer than the
         * supplied number of times.
         *
         * @param times
         *         The number of occurrences to stay below.
         *
         * @return The condition.
         */
        public Condition<S> lessThan(final long times) {
            return count("LessThan", "less than ", times, count -> count < times);
        }

        /**
         * Creates a condition that passes if the element occurs at most the
         * supplied number of times.
         *
         * @param times
         *         The maximum number of occurrences.
         *
         * @return The condition.
         */
        public Condition<S> lessThanOrEqualTo(final long times) {
            return count("LessThanOrEqualTo", "less than or equal to ", times, count -> count <= times);
        }

        private Condition<S> count(
                final String suffix,
                final String comparison,
                final long times,
                final LongPredicate test
        ) {
            final String found = "found " + quote(desired) + " ";

            return ConditionBuilder.observing((S s) -> occurrences.count.applyAsLong(s, desired))
                    .passesIf(test::test)
                    .name(Names.of(occurrences.method + suffix, desired, times))
                    .expected(found + comparison + times(times))
                    .actual(context -> found + times(context.observed()))
                    .hint(context -> context.observed() == 0 ?
                            "Desired value not found in subject" :
                            "Desired value was found, but " + times(context.observed()))
                    .explanation(context -> context.observed() == 0 ?
                            "Desired value not found in subject" :
                            "Desired value was found " + times(context.observed()))
                    .build();
        }

        private static String times(final long times) {
            return times + (times == 1 ? " time" : " times");
        }
    }
}
