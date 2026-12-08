package io.github.libzeal.zeal.logic.unary;

import io.github.libzeal.zeal.logic.AndExpression;
import io.github.libzeal.zeal.logic.NorExpression;
import io.github.libzeal.zeal.logic.OrExpression;
import io.github.libzeal.zeal.logic.describe.SequenceDescriber;
import io.github.libzeal.zeal.logic.evaluation.CompoundEvaluation;
import io.github.libzeal.zeal.logic.unary.ObservableUnaryExpression.Hints;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

import static io.github.libzeal.zeal.logic.Expression.DEFAULT_NAME;
import static io.github.libzeal.zeal.logic.describe.ValueDescriber.inline;
import static java.util.Objects.requireNonNull;

/**
 * A set of common conditions.
 *
 * @author Justin Albano
 */
public final class Conditions {

    private static final String ANY_OF = "anyOf";
    private static final String ALL_OF = "allOf";
    private static final String NONE_OF = "noneOf";
    private static final String ONE_OF = "oneOf";
    private static final String NOT_ONE_OF = "notOneOf";
    private static final String IN = "in";
    private static final String NOT_IN = "notIn";
    private static final String NOT_NULL = "not (null)";

    private Conditions() {
    }

    /**
     * Creates a new condition with the supplied name and predicate.
     *
     * @param name
     *         The name of the condition.
     * @param predicate
     *         The predicate used to evaluate the subject of the condition.
     * @param <T>
     *         The type of the subject.
     *
     * @return A new condition.
     *
     * @throws NullPointerException
     *         Any of the supplied arguments are {@code null}.
     */
    public static <T> Condition<T> of(final String name, final Predicate<? super T> predicate) {
        return ConditionBuilder.<T>of(predicate)
                .nullable()
                .name(name)
                .expected("satisfied")
                .actual(context -> context.passed() ? "satisfied" : "unsatisfied")
                .build();
    }


    /**
     * Creates a new condition with a default name and the supplied predicate.
     *
     * @param predicate
     *         The predicate used to evaluate the subject of the condition.
     * @param <T>
     *         The type of the subject.
     *
     * @return A new condition.
     *
     * @throws NullPointerException
     *         The supplied predicate is {@code null}.
     */
    public static <T> Condition<T> of(final Predicate<? super T> predicate) {
        return of(DEFAULT_NAME, predicate);
    }

    /**
     * Creates a condition that evaluates to true if the subject exactly matches
     * the supplied desired value.
     *
     * @param desired
     *         The desired value that the subject should exactly match.
     * @param <T>
     *         The type of the subject.
     *
     * @return A new condition that evaluates to true if the subject exactly
     * matches the supplied desired value.
     */
    public static <T> Condition<T> exactly(final @Nullable Object desired) {
        return ConditionBuilder.of((T o) -> o == desired)
                .nullable()
                .name(exactlyName(desired))
                .expectedValue(desired)
                .negatedExpected(anyInstanceExcept(desired))
                .hint(exactlyHint(desired))
                .explanation(exactlyExplanation(desired))
                .negatedHint(exactlyNegatedHint(desired))
                .negatedExplanation(exactlyNegatedExplanation(desired))
                .build();
    }

    static <T> String exactlyName(final @Nullable T desired) {
        return Names.of("isExactly", desired);
    }

    static <T> String exactlyHint(final @Nullable T desired) {
        return "Actual should be identical to " + inline(desired) + " (using ==)";
    }

    static <T> String exactlyExplanation(final @Nullable T desired) {
        return "Actual is identical to " + inline(desired) + " (using ==)";
    }

    static <T> String exactlyNegatedHint(final @Nullable T desired) {
        return "Actual should not be identical to " + inline(desired) + " (using !=)";
    }

    static <T> String exactlyNegatedExplanation(final @Nullable T desired) {
        return "Actual is not identical to " + inline(desired) + " (using !=)";
    }

    /**
     * Creates a condition that evaluates to true if the subject matches the
     * supplied desired value.
     *
     * @param desired
     *         The desired value that the subject should match.
     * @param <T>
     *         The type of the subject.
     *
     * @return A new condition that evaluates to true if the subject matches the
     * supplied desired value.
     */
    public static <T> Condition<T> equalTo(final @Nullable Object desired) {
        return ConditionBuilder.of((T o) -> Objects.deepEquals(o, desired))
                .nullable()
                .name(equalToName(desired))
                .expectedValue(desired)
                .negatedExpected(anythingExcept(desired))
                .hint(equalToHint(desired))
                .explanation(equalToExplanation(desired))
                .negatedHint(equalToNegatedHint(desired))
                .negatedExplanation(equalToNegatedExplanation(desired))
                .build();
    }

    static <T> String equalToName(final @Nullable T desired) {
        return Names.of("isEqualTo", desired);
    }

    static String anythingExcept(final @Nullable Object desired) {
        return desired == null ? NOT_NULL : "anything except " + inline(desired);
    }

    static String anyInstanceExcept(final @Nullable Object desired) {
        return desired == null ? NOT_NULL : "any instance except " + inline(desired);
    }

    static <T> String equalToHint(final @Nullable T desired) {
        return "Actual should be equal to expected (using subject.equals(expected))";
    }

    static <T> String equalToExplanation(final @Nullable T desired) {
        return "Actual is equal to expected (using subject.equals(expected))";
    }

    static <T> String equalToNegatedHint(final @Nullable T desired) {
        return "Actual should not be equal to expected (using !subject.equals(expected))";
    }

    static <T> String equalToNegatedExplanation(final @Nullable T desired) {
        return "Actual is not equal to expected (using !subject.equals(expected))";
    }

    /**
     * Creates a condition that always fails, such as a condition that cannot be
     * checked because one of its arguments is invalid. Negating the condition
     * (see {@link Condition#negated(String)}) only renames it, so the negation
     * also fails.
     *
     * @param name
     *         The name of the condition.
     * @param reason
     *         The reason the condition always fails, such as
     *         {@code Cannot compare to a (null) type}, which is used as the
     *         hint.
     * @param <T>
     *         The type of the subject.
     *
     * @return A condition that always fails.
     *
     * @throws NullPointerException
     *         The supplied name or reason is {@code null}.
     */
    public static <T> Condition<T> fail(final String name, final String reason) {
        return fixed(name, false, reason);
    }

    /**
     * Creates a condition that always passes, such as a condition that has
     * nothing to check (for example, finding an empty set of elements).
     * Negating the condition (see {@link Condition#negated(String)}) only
     * renames it, so the negation also passes.
     *
     * @param name
     *         The name of the condition.
     * @param reason
     *         The reason the condition always passes, which is used as the
     *         hint.
     * @param <T>
     *         The type of the subject.
     *
     * @return A condition that always passes.
     *
     * @throws NullPointerException
     *         The supplied name or reason is {@code null}.
     */
    public static <T> Condition<T> pass(final String name, final String reason) {
        return fixed(name, true, reason);
    }

    private static <T> Condition<T> fixed(final String name, final boolean result, final String reason) {

        requireNonNull(name);
        requireNonNull(reason);

        return subject -> new FixedUnaryExpression<>(name, subject, result, reason);
    }

    /**
     * Creates a condition that evaluates if any the supplied conditions are
     * true.
     *
     * @param conditions
     *         The conditions to check.
     * @param <T>
     *         The type of the subject.
     *
     * @return A new condition that evaluates to true if any the supplied
     * conditions are true.
     */
    @SafeVarargs
    public static <T> Condition<T> anyOf(final Condition<? super T>... conditions) {

        requireNonNull(conditions);

        return Conditions.anyOf(Arrays.<Condition<? super T>>asList(conditions));
    }

    /**
     * Creates a condition that evaluates if any of the supplied conditions are
     * true.
     *
     * @param conditions
     *         The conditions to check.
     * @param <T>
     *         The type of the subject.
     *
     * @return A new condition that evaluates to true if any of the supplied
     * conditions are true.
     *
     * @throws NullPointerException
     *         The supplied {@link List} is {@code null}.
     */
    public static <T> Condition<T> anyOf(
            final List<? extends Condition<? super T>> conditions
    ) {
        requireNonNull(conditions);

        return subject -> {
            final var collected = conditions.stream()
                    .map(c -> c.bind(subject))
                    .toList();

            return new UnaryCompoundAdapter<>(
                    subject,
                    OrExpression.named(ANY_OF, collected)
            );
        };
    }

    /**
     * Creates a condition that evaluates if all the supplied conditions are
     * true.
     *
     * @param conditions
     *         The conditions to check.
     * @param <T>
     *         The type of the subject.
     *
     * @return A new condition that evaluates to true if all the supplied
     * conditions are true.
     */
    @SafeVarargs
    public static <T> Condition<T> allOf(final Condition<? super T>... conditions) {

        requireNonNull(conditions);

        return Conditions.allOf(Arrays.<Condition<? super T>>asList(conditions));
    }

    /**
     * Creates a condition that evaluates if all the supplied conditions are
     * true.
     *
     * @param conditions
     *         The conditions to check.
     * @param <T>
     *         The type of the subject.
     *
     * @return A new condition that evaluates to true if all the supplied
     * conditions are true.
     *
     * @throws NullPointerException
     *         The supplied {@link List} is {@code null}.
     */
    public static <T> Condition<T> allOf(
            final List<? extends Condition<? super T>> conditions
    ) {
        requireNonNull(conditions);

        return subject -> {
            final var collected = conditions.stream()
                    .map(c -> c.bind(subject))
                    .toList();

            return new UnaryCompoundAdapter<>(
                    subject,
                    AndExpression.named(ALL_OF, collected)
            );
        };
    }

    /**
     * Creates a condition that evaluates if none of the supplied conditions are
     * true.
     *
     * @param conditions
     *         The conditions to check.
     * @param <T>
     *         The type of the subject.
     *
     * @return A new condition that evaluates to true if none of the supplied
     * conditions are true.
     */
    @SafeVarargs
    public static <T> Condition<T> noneOf(final Condition<? super T>... conditions) {

        requireNonNull(conditions);

        return Conditions.noneOf(Arrays.<Condition<? super T>>asList(conditions));
    }

    /**
     * Creates a condition that evaluates if none of the supplied conditions are
     * true.
     *
     * @param conditions
     *         The conditions to check.
     * @param <T>
     *         The type of the subject.
     *
     * @return A new condition that evaluates to true if none of the supplied
     * conditions are true.
     *
     * @throws NullPointerException
     *         The supplied {@link List} is {@code null}.
     */
    public static <T> Condition<T> noneOf(
            final List<? extends Condition<? super T>> conditions
    ) {
        requireNonNull(conditions);

        return subject -> {
            final var collected = conditions.stream()
                    .map(c -> c.bind(subject))
                    .toList();

            return new UnaryCompoundAdapter<>(
                    subject,
                    NorExpression.named(NONE_OF, collected)
            );
        };
    }

    /**
     * Creates a condition that evaluates if the subject is equal to one of the
     * supplied values. Values are compared to the subject using
     * {@link Objects#deepEquals(Object, Object)}.
     *
     * @param values
     *         The values to check.
     * @param <T>
     *         The type of the subject.
     *
     * @return A new condition that evaluates to true if the subject is equal to
     * one of the supplied values.
     *
     * @throws NullPointerException
     *         The supplied array is {@code null}.
     */
    @SafeVarargs
    public static <T> Condition<T> oneOf(final @Nullable T... values) {

        requireNonNull(values);

        return equalToAnyOf(ONE_OF, Arrays.asList(values));
    }

    /**
     * Creates a condition that evaluates if the subject is equal to one of the
     * values in the supplied list. Values are compared to the subject using
     * {@link Objects#deepEquals(Object, Object)}.
     *
     * @param values
     *         The values to check.
     * @param <T>
     *         The type of the subject.
     *
     * @return A new condition that evaluates to true if the subject is equal to
     * one of the values in the supplied list.
     *
     * @throws NullPointerException
     *         The supplied {@link List} is {@code null}.
     */
    public static <T> Condition<T> in(final List<? extends @Nullable T> values) {

        requireNonNull(values);

        return equalToAnyOf(IN, values);
    }

    /**
     * Creates a condition that evaluates if the subject is not equal to any of
     * the supplied values. Values are compared to the subject using
     * {@link Objects#deepEquals(Object, Object)}.
     *
     * @param values
     *         The values to check.
     * @param <T>
     *         The type of the subject.
     *
     * @return A new condition that evaluates to true if the subject is not
     * equal to any of the supplied values.
     *
     * @throws NullPointerException
     *         The supplied array is {@code null}.
     */
    @SafeVarargs
    public static <T> Condition<T> notOneOf(final @Nullable T... values) {

        requireNonNull(values);

        return equalToNoneOf(NOT_ONE_OF, Arrays.asList(values));
    }

    /**
     * Creates a condition that evaluates if the subject is not equal to any of
     * the values in the supplied list. Values are compared to the subject using
     * {@link Objects#deepEquals(Object, Object)}.
     *
     * @param values
     *         The values to check.
     * @param <T>
     *         The type of the subject.
     *
     * @return A new condition that evaluates to true if the subject is not
     * equal to any of the values in the supplied list.
     *
     * @throws NullPointerException
     *         The supplied {@link List} is {@code null}.
     */
    public static <T> Condition<T> notIn(final List<? extends @Nullable T> values) {

        requireNonNull(values);

        return equalToNoneOf(NOT_IN, values);
    }

    private static <T> Condition<T> equalToAnyOf(final String name, final List<? extends @Nullable T> values) {
        return subject -> new UnaryCompoundAdapter<>(
                subject,
                OrExpression.named(name, equalToAll(values, subject)),
                oneOfHints(subject, values)
        );
    }

    private static <T> Condition<T> equalToNoneOf(final String name, final List<? extends @Nullable T> values) {
        return subject -> new UnaryCompoundAdapter<>(
                subject,
                NorExpression.named(name, equalToAll(values, subject)),
                Conditions.<T>oneOfHints(subject, values).negated()
        );
    }

    static <T> Hints<T, CompoundEvaluation> oneOfHints(final @Nullable Object subject, final List<?> values) {

        final String actual = inline(subject);
        final String list = SequenceDescriber.inline(values);

        return new Hints<>(
                context -> actual + " should be one of " + list,
                context -> actual + " is one of " + list,
                context -> actual + " should not be one of " + list,
                context -> actual + " is not one of " + list
        );
    }

    private static <T> List<UnaryExpression<T>> equalToAll(
            final List<? extends @Nullable T> values,
            final @Nullable T subject
    ) {
        return values.stream()
                .map(value -> Conditions.<T>equalTo(value).bind(subject))
                .toList();
    }
}
