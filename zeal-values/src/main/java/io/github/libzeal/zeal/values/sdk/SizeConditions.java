package io.github.libzeal.zeal.values.sdk;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder;
import io.github.libzeal.zeal.logic.unary.Statement;

import java.util.function.IntPredicate;
import java.util.function.ToIntFunction;

/**
 * A set of common conditions for sized values. These conditions are used by
 * the supported first-party sized values and is also intended for use by
 * third-party sized values.
 *
 * @author Justin Albano
 */
public final class SizeConditions {

    private static final String SIZE = "size ";

    private SizeConditions() {
    }

    /**
     * Creates a condition that checks if a value is empty.
     *
     * @param size
     *         The function used to obtain the size of the value.
     * @param <S>
     *         The type of the value.
     *
     * @return A condition that checks if a value is empty.
     */
    public static <S> Condition<S> isEmpty(final ToIntFunction<? super S> size) {
        return size(size, ConditionName.of("isEmpty"), "= ", 0, observed -> observed == 0);
    }

    private static <S> Condition<S> size(
            final ToIntFunction<? super S> size,
            final Description name,
            final String comparison,
            final int expected,
            final IntPredicate test
    ) {
        return ConditionBuilder.observing((S s) -> size.applyAsInt(s))
                .passesIf(test::test)
                .name(name)
                .expected(Statement.of(SIZE + comparison).value(expected))
                .actual(context -> Statement.of(SIZE + "= ").value(context.observed()))
                .build();
    }

    /**
     * Creates a condition that checks if a value is not empty.
     *
     * @param size
     *         The function used to obtain the size of the value.
     * @param <S>
     *         The type of the value.
     *
     * @return A condition that checks if a value is not empty.
     */
    public static <S> Condition<S> isNotEmpty(final ToIntFunction<? super S> size) {
        return size(size, ConditionName.of("isNotEmpty"), "> ", 0, observed -> observed > 0);
    }

    /**
     * Creates a condition that checks if a value has the supplied size.
     *
     * @param expected
     *         The desired size.
     * @param size
     *         The function used to obtain the size of the value.
     * @param <S>
     *         The type of the value.
     *
     * @return A condition that checks if a value has the supplied size.
     */
    public static <S> Condition<S> hasSizeOf(final int expected, final ToIntFunction<? super S> size) {
        return size(size, ConditionName.of("hasSizeOf", expected), "= ", expected, observed -> observed == expected);
    }

    /**
     * Creates a condition that checks if a value does not have the supplied
     * size.
     *
     * @param expected
     *         The undesired size.
     * @param size
     *         The function used to obtain the size of the value.
     * @param <S>
     *         The type of the value.
     *
     * @return A condition that checks if a value does not have the supplied
     * size.
     */
    public static <S> Condition<S> doesNotHaveSizeOf(final int expected, final ToIntFunction<? super S> size) {
        return size(size, ConditionName.of("doesNotHaveSizeOf", expected), "!= ", expected, observed -> observed != expected);
    }

    /**
     * Creates a condition that checks if a value is shorter than the supplied
     * size.
     *
     * @param expected
     *         The desired upper bound.
     * @param size
     *         The function used to obtain the size of the value.
     * @param <S>
     *         The type of the value.
     *
     * @return A condition that checks if a value is shorter than the supplied
     * size.
     */
    public static <S> Condition<S> isShorterThan(final int expected, final ToIntFunction<? super S> size) {
        return size(size, ConditionName.of("isShorterThan", expected), "< ", expected, observed -> observed < expected);
    }

    /**
     * Creates a condition that checks if a value is shorter than or equal to
     * the supplied size.
     *
     * @param expected
     *         The desired upper bound.
     * @param size
     *         The function used to obtain the size of the value.
     * @param <S>
     *         The type of the value.
     *
     * @return A condition that checks if a value is shorter than or equal to
     * the supplied size.
     */
    public static <S> Condition<S> isShorterThanOrEqualTo(final int expected, final ToIntFunction<? super S> size) {
        return size(size, ConditionName.of("isShorterThanOrEqualTo", expected), "<= ", expected, observed -> observed <= expected);
    }

    /**
     * Creates a condition that checks if a value is longer than the supplied
     * size.
     *
     * @param expected
     *         The desired lower bound.
     * @param size
     *         The function used to obtain the size of the value.
     * @param <S>
     *         The type of the value.
     *
     * @return A condition that checks if a value is longer than the supplied
     * size.
     */
    public static <S> Condition<S> isLongerThan(final int expected, final ToIntFunction<? super S> size) {
        return size(size, ConditionName.of("isLongerThan", expected), "> ", expected, observed -> observed > expected);
    }

    /**
     * Creates a condition that checks if a value is longer than or equal to
     * the supplied size.
     *
     * @param expected
     *         The desired lower bound.
     * @param size
     *         The function used to obtain the size of the value.
     * @param <S>
     *         The type of the value.
     *
     * @return A condition that checks if a value is longer than or equal to
     * the supplied size.
     */
    public static <S> Condition<S> isLongerThanOrEqualTo(final int expected, final ToIntFunction<? super S> size) {
        return size(size, ConditionName.of("isLongerThanOrEqualTo", expected), ">= ", expected, observed -> observed >= expected);
    }
}
