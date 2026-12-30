package io.github.libzeal.zeal.logic.unary;

import io.github.libzeal.zeal.logic.CompoundExpression;
import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import io.github.libzeal.zeal.logic.describe.LookAlike;
import io.github.libzeal.zeal.logic.evaluation.CompoundEvaluation;
import io.github.libzeal.zeal.logic.operator.AndExpression;
import io.github.libzeal.zeal.logic.operator.NorExpression;
import io.github.libzeal.zeal.logic.operator.OrExpression;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder.Message;
import io.github.libzeal.zeal.logic.unary.ObservableUnaryExpression.Hints;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;

import static io.github.libzeal.zeal.logic.Expression.DEFAULT_NAME;
import static java.util.Objects.requireNonNull;

/**
 * A set of common conditions.
 *
 * @author Justin Albano
 */
public final class Conditions {

    private static final Description ANY_OF = ConditionName.of("anyOf");
    private static final Description ALL_OF = ConditionName.of("allOf");
    private static final Description NONE_OF = ConditionName.of("noneOf");
    private static final Description ONE_OF = ConditionName.of("oneOf");
    private static final Description NOT_ONE_OF = ConditionName.of("notOneOf");
    private static final Description IN = ConditionName.of("in");
    private static final Description NOT_IN = ConditionName.of("notIn");
    private static final String NOT_NULL = "not (null)";
    private static final String SATISFIES_PREDICATE = "satisfies predicate";
    private static final String DOES_NOT_SATISFY_PREDICATE = "does not satisfy predicate";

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
        return of(ConditionName.of(name), predicate);
    }

    /**
     * Creates a new condition with the supplied name and predicate.
     * <p>
     * The name is a description, such as a {@link ConditionName}, whose
     * arguments are laid out by the formatter.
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
    public static <T> Condition<T> of(final Description name, final Predicate<? super T> predicate) {
        return ConditionBuilder.<T>of(predicate)
                .nullable()
                .name(name)
                .expected(SATISFIES_PREDICATE)
                .negatedExpected(DOES_NOT_SATISFY_PREDICATE)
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
                .negatedExpectedFrom(Conditions::anyInstanceExcept)
                .hint(exactlyHint(desired))
                .explanation(exactlyExplanation(desired))
                .build();
    }

    static <T> ConditionName exactlyName(final @Nullable T desired) {
        return ConditionName.of("isExactly", desired);
    }

    static Statement exactlyHint(final @Nullable Object desired) {
        return Statement.of("Subject is not identical to ").value(desired).literal(" (using ==)");
    }

    static Statement exactlyExplanation(final @Nullable Object desired) {
        return Statement.of("Subject is identical to ").value(desired).literal(" (using ==)");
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
                .negatedExpectedFrom(Conditions::anythingExcept)
                .hint(equalToHint(desired))
                .explanation(equalToExplanation(desired))
                .build();
    }

    static <T> ConditionName equalToName(final @Nullable T desired) {
        return ConditionName.of("isEqualTo", desired);
    }

    static Phrase anythingExcept(final Description desired) {
        return isNull(desired) ? Phrase.of(NOT_NULL) : Phrase.of("anything except ").append(desired);
    }

    static Phrase anyInstanceExcept(final Description desired) {
        return isNull(desired) ? Phrase.of(NOT_NULL) : Phrase.of("any instance except ").append(desired);
    }

    /**
     * Checks if the supplied description describes {@code null}.
     *
     * @param desired
     *         The description of the desired value.
     *
     * @return True if the described value is {@code null}; false otherwise.
     */
    private static boolean isNull(final Description desired) {
        return desired instanceof Description.Null;
    }

    static <T> String equalToHint(final @Nullable T desired) {
        return "Subject is not equal to expected (using equals)";
    }

    static <T> String equalToExplanation(final @Nullable T desired) {
        return "Subject is equal to expected (using equals)";
    }

    /**
     * Creates a condition that always fails, such as a condition that cannot be
     * checked because one of its arguments is invalid. Negating the condition
     * (see {@link Condition#negated(String)}) creates a condition that always
     * passes, so if an invalid argument should also fail the negation, check
     * the argument before negating:
     * <pre>{@code
     * static Condition<Hobbit> isNotFriendOf(final @Nullable Hobbit other) {
     *     return other == null ?
     *             Conditions.fail("isNotFriendOf", "Cannot check a (null) hobbit") :
     *             isFriendOf(other).negated("isNotFriendOf");
     * }
     * }</pre>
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
        return fail(ConditionName.of(name), reason);
    }

    /**
     * Creates a condition that always fails, such as a condition that cannot be
     * checked because one of its arguments is invalid. Negating the condition
     * (see {@link Condition#negated(String)}) creates a condition that always
     * passes, so if an invalid argument should also fail the negation, check
     * the argument before negating:
     * <pre>{@code
     * static Condition<Hobbit> isNotFriendOf(final @Nullable Hobbit other) {
     *     return other == null ?
     *             Conditions.fail("isNotFriendOf", "Cannot check a (null) hobbit") :
     *             isFriendOf(other).negated("isNotFriendOf");
     * }
     * }</pre>
     * <p>
     * The name is a description, such as a {@link ConditionName}, whose
     * arguments are laid out by the formatter.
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
    public static <T> Condition<T> fail(final Description name, final String reason) {
        return fixed(name, false, reason);
    }

    /**
     * Creates a condition that always passes, such as a condition that has
     * nothing to check (for example, finding an empty set of elements).
     * Negating the condition (see {@link Condition#negated(String)}) creates a
     * condition that always fails, so if the negation should also pass, check
     * for this case before negating (see {@link #fail(String, String)} for an
     * example).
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
        return pass(ConditionName.of(name), reason);
    }

    /**
     * Creates a condition that always passes, such as a condition that has
     * nothing to check (for example, finding an empty set of elements).
     * Negating the condition (see {@link Condition#negated(String)}) creates a
     * condition that always fails, so if the negation should also pass, check
     * for this case before negating (see {@link #fail(String, String)} for an
     * example).
     * <p>
     * The name is a description, such as a {@link ConditionName}, whose
     * arguments are laid out by the formatter.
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
    public static <T> Condition<T> pass(final Description name, final String reason) {
        return fixed(name, true, reason);
    }

    private static <T> Condition<T> fixed(final Description name, final boolean result, final String reason) {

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

        return group(conditions, bound -> OrExpression.named(ANY_OF, bound));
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

        return group(conditions, bound -> AndExpression.named(ALL_OF, bound));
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

        return group(conditions, bound -> NorExpression.named(NONE_OF, bound));
    }

    /**
     * Creates a condition that combines the supplied conditions using an
     * operator.
     *
     * @param conditions
     *         The conditions.
     * @param operator
     *         Creates the expression that combines the conditions once they are
     *         bound to a subject.
     * @param <T>
     *         The type of the subject.
     *
     * @return The condition.
     */
    private static <T> Condition<T> group(
            final List<? extends Condition<? super T>> conditions,
            final Function<List<? extends Expression>, CompoundExpression> operator
    ) {
        return subject -> {

            final List<? extends Expression> bound = conditions.stream()
                    .map(condition -> condition.bind(subject))
                    .toList();

            return new UnaryCompoundAdapter<>(subject, operator.apply(bound));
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

    private static <T> Condition<T> equalToAnyOf(final Description name, final List<? extends @Nullable T> values) {
        return subject -> new UnaryCompoundAdapter<>(
                subject,
                OrExpression.named(name, equalToAll(values, subject)),
                hintsWithLookAlike(subject, values)
        );
    }

    private static <T> Condition<T> equalToNoneOf(final Description name, final List<? extends @Nullable T> values) {
        return subject -> new UnaryCompoundAdapter<>(
                subject,
                NorExpression.named(name, equalToAll(values, subject)),
                Conditions.<T>oneOfHints(subject, values).negated()
        );
    }

    static <T> Hints<T, CompoundEvaluation> oneOfHints(final @Nullable Object subject, final List<?> values) {

        final Message<T, CompoundEvaluation> isOneOf =
                context -> Statement.ofValue(subject).literal(" is one of ").value(values);
        final Message<T, CompoundEvaluation> isNotOneOf =
                context -> Statement.ofValue(subject).literal(" is not one of ").value(values);

        return new Hints<>(
                isNotOneOf,
                isOneOf,
                isOneOf,
                isNotOneOf
        );
    }

    /**
     * Creates hints that also name the types of the subject and a value that
     * looks the same, if there is one, when the subject is missing from the
     * supplied values.
     *
     * @param subject
     *         The subject.
     * @param values
     *         The values that the subject is compared to.
     * @param <T>
     *         The type of the subject.
     *
     * @return The hints.
     */
    private static <T> Hints<T, CompoundEvaluation> hintsWithLookAlike(
            final @Nullable T subject,
            final List<? extends @Nullable T> values
    ) {

        final Hints<T, CompoundEvaluation> hints = oneOfHints(subject, values);
        final Message<T, CompoundEvaluation> isNotOneOf =
                context -> LookAlike.find(Collections.singletonList(subject), values)
                        .map(lookAlike -> Statement.of(lookAlike.desired())
                                .literal(" is not one of ")
                                .value(values)
                                .literal(", but ")
                                .append(Statement.of(lookAlike.found()))
                                .literal(" is"))
                        .orElseGet(() -> Statement.ofValue(subject).literal(" is not one of ").value(values));

        return new Hints<>(isNotOneOf, hints.explanation(), hints.negatedHint(), hints.negatedExplanation());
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
