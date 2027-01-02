package io.github.libzeal.zeal.values.primitive;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.evaluation.SecretEvaluationException;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder.Context;
import io.github.libzeal.zeal.logic.unary.Conditions;
import io.github.libzeal.zeal.logic.unary.Statement;
import org.jspecify.annotations.Nullable;

import java.util.Comparator;
import java.util.Optional;
import java.util.function.BiPredicate;
import java.util.function.ToDoubleFunction;

/**
 * Value containing common floating-point array conditions.
 * <p>
 * Comparison is done using the
 * {@link Comparator#comparingDouble(ToDoubleFunction)}, with {@code NaN}
 * ordered after all other numbers and {@code -0.0} ordered before {@code 0.0}.
 * Note that widening a float is an exact operation, so the same rules apply to
 * both {@code float} and {@code double}.
 *
 * @param <A>
 *         The array type, such as {@code float[]} or {@code double[]}.
 * @param <T>
 *         The element type, such as {@link Float} or {@link Double}.
 * @param <V>
 *         The implementation type (the value type) used for fluent interface
 *         return values.
 *
 * @author Justin Albano
 */
abstract class BaseFloatingPointArrayValue<A, T extends Number, V extends BaseFloatingPointArrayValue<A, T, V>>
        extends BaseNumericArrayValue<A, T, V> {

    private static final Comparator<Number> ORDER = Comparator.comparingDouble(Number::doubleValue);

    BaseFloatingPointArrayValue(final @Nullable A subject, final String name, final PrimitiveArrayOperations<T, A> operations, final OrderConditions<A> orderConditions) {
        super(subject, name, operations, ORDER, orderConditions);
    }

    static Comparator<Number> order() {
        return ORDER;
    }

    /**
     * Checks if the sum of all elements in the array is equal to the supplied
     * expected value within the supplied tolerance.
     * <p>
     * Floating point values are rarely exact and the supplied tolerance should
     * be used to define the allowable deviation for the expected value. A
     * {@code NaN} or infinite sum never passes.
     * <p>
     * Summation is performed using a standard {@code for} loop, which may be
     * slow for very large floating point arrays. The <a
     * href="https://docs.oracle.com/javase/specs/jls/se21/html/jls-15.html#jls-15.18.2">Java
     * Language Specification (JLS) 15.18.2</a> specifies that floating point
     * additions are not associative (and cannot be reordered); thus summations
     * are not auto-vectorized and lack the benefits of Single Instruction,
     * Multiple Data (SIMD). Therefore, there may be some performance loss when
     * checking very large arrays.
     *
     * @param expected
     *         The expected sum.
     * @param tolerance
     *         The allowable tolerance to account for the imprecision of
     *         floating point numbers.
     *
     * @return This value (fluent interface).
     *
     * @throws IllegalArgumentException
     *         The supplied tolerance is negative or {@code NaN}.
     * @throws SecretEvaluationException
     *         The supplied tolerance is negative or {@code NaN} and this value
     *         is secret. The message does not include the tolerance.
     */
    public V sumIs(final double expected, final double tolerance) {
        return append(sumIsCondition(ConditionName.of("sumIs", expected, tolerance), expected, tolerance));
    }

    /**
     * Checks if the sum of all elements in the array is not equal to the
     * supplied value, within the supplied tolerance. This condition passes if
     * the sum is {@code NaN} or infinite.
     * <p>
     * See {@link #sumIs(double, double)} for how the sum is computed.
     *
     * @param undesired
     *         The undesired sum.
     * @param tolerance
     *         The tolerance to account for the imprecision of floating point
     *         numbers.
     *
     * @return This value (fluent interface).
     *
     * @throws IllegalArgumentException
     *         The supplied tolerance is negative or {@code NaN}.
     * @throws SecretEvaluationException
     *         The supplied tolerance is negative or {@code NaN} and this value
     *         is secret. The message does not include the tolerance.
     */
    public V sumIsNot(final double undesired, final double tolerance) {

        final ConditionName name = ConditionName.of("sumIsNot", undesired, tolerance);

        return append(sumIsCondition(name, undesired, tolerance).negated(name));
    }

    private Condition<A> sumIsCondition(final ConditionName name, final double expected, final double tolerance) {

        if (!(tolerance >= 0)) {
            throw invalidTolerance(name, tolerance);
        }

        return observing(this::sum)
                .passesIf(sum -> Math.abs(sum - expected) <= tolerance)
                .name(name)
                .expected(Statement.of("sum within ").value(tolerance).literal(" of ").value(expected))
                .actual(context -> Statement.of("sum = ").value(context.observed()))
                .hint(Statement.of("The sum of the elements differs from ")
                        .value(expected)
                        .literal(" by more than ")
                        .value(tolerance))
                .explanation(Statement.of("The sum of the elements is within ")
                        .value(tolerance)
                        .literal(" of ")
                        .value(expected))
                .build();
    }

    private RuntimeException invalidTolerance(final Description name, final Number tolerance) {

        final IllegalArgumentException invalid =
                new IllegalArgumentException("Tolerance must be zero or greater, but was " + tolerance);

        return isSecret() ? SecretEvaluationException.of(name, invalid) : invalid;
    }

    private double sum(final A array) {

        double sum = 0;

        for (int i = 0; i < operations().size(array); i++) {
            sum += operations().elementAt(array, i).doubleValue();
        }

        return sum;
    }

    /**
     * {@inheritDoc}
     * <p>
     * Note: {@code NaN} counts as the largest value.
     *
     * @return This value (fluent interface).
     */
    @Override
    public V isAscending() {
        return super.isAscending();
    }

    /**
     * {@inheritDoc}
     * <p>
     * Note: {@code NaN} counts as the largest value.
     *
     * @return This value (fluent interface).
     */
    @Override
    public V isDescending() {
        return super.isDescending();
    }

    /**
     * Checks if every element of the array is finite (it is neither infinite
     * nor {@code NaN}). If the array is empty, the condition passes.
     *
     * @return This value (fluent interface).
     */
    public V includesOnlyFinite() {
        return append(onlyFiniteCondition());
    }

    /**
     * Checks if at least one element of the array is infinite or {@code NaN}.
     * If the array is empty, the condition fails.
     *
     * @return This value (fluent interface).
     */
    public V doesNotIncludeOnlyFinite() {
        return append(
                onlyFiniteCondition()
                        .negated(
                                ConditionName.of("doesNotIncludeOnlyFinite")
                        )
        );
    }

    private Condition<A> onlyFiniteCondition() {
        return observing(this::firstNotFinite)
                .passesIf(Optional::isEmpty)
                .name(ConditionName.of("includesOnlyFinite"))
                .expected("only finite elements")
                .negatedExpected("not only finite elements")
                .actualValue(Context::subject)
                .hint(context -> context.observed().orElseGet(Statement::empty))
                .explanation("Every element is finite")
                .build();
    }

    private Optional<Statement> firstNotFinite(final A array) {

        for (int i = 0; i < operations().size(array); i++) {

            final T element = operations().elementAt(array, i);

            if (!Double.isFinite(element.doubleValue())) {
                return Optional.of(elementAt(i, element).literal(" is not finite"));
            }
        }

        return Optional.empty();
    }

    private static Statement elementAt(final int index, final Object element) {
        return Statement.of("Element ").value(element).literal(" at index ").value(index);
    }

    final V isEqualTo(final @Nullable A other, final T tolerance, final BiPredicate<T, T> isWithinTolerance) {

        final ConditionName name = ConditionName.of("isEqualTo", other, tolerance);

        return append(isEqualToCondition(name, other, tolerance, isWithinTolerance));
    }

    final V isNotEqualTo(final @Nullable A other, final T tolerance, final BiPredicate<T, T> isWithinTolerance) {

        final ConditionName name = ConditionName.of("isNotEqualTo", other, tolerance);
        final Condition<A> condition = isEqualToCondition(name, other, tolerance, isWithinTolerance);

        return append(other == null ? condition : condition.negated(name));
    }

    private Condition<A> isEqualToCondition(
            final ConditionName name,
            final @Nullable A other,
            final T tolerance,
            final BiPredicate<T, T> isWithinTolerance
    ) {

        if (!(tolerance.doubleValue() >= 0)) {
            throw invalidTolerance(name, tolerance);
        }

        if (other == null) {
            return Conditions.fail(name, "Cannot compare to a (null) array");
        }

        return observing(array -> firstDifference(array, other, tolerance, isWithinTolerance))
                .passesIf(Optional::isEmpty)
                .name(name)
                .expected(Statement.ofValue(other).literal(" +/- ").value(tolerance))
                .actualValue(Context::subject)
                .hint(context -> context.observed().orElseGet(Statement::empty))
                .explanation(Statement.of("Every element is within ").value(tolerance).literal(" of expected"))
                .build();
    }

    private Optional<Statement> firstDifference(
            final A array,
            final A other,
            final T tolerance,
            final BiPredicate<T, T> isWithinTolerance
    ) {

        final int size = operations().size(array);
        final int otherSize = operations().size(other);

        if (size != otherSize) {
            return Optional.of(
                    Statement.of("Size ")
                            .value(size)
                            .literal(" is not equal to the expected size of ")
                            .value(otherSize)
            );
        }

        for (int i = 0; i < size; i++) {

            final T element = operations().elementAt(array, i);
            final T expected = operations().elementAt(other, i);

            if (!isWithinTolerance.test(element, expected)) {
                return Optional.of(
                        elementAt(i, element)
                                .literal(" is not within ")
                                .value(tolerance)
                                .literal(" of ")
                                .value(expected)
                );
            }
        }

        return Optional.empty();
    }
}
