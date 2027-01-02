package io.github.libzeal.zeal.values;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import io.github.libzeal.zeal.logic.describe.LookAlike;
import io.github.libzeal.zeal.logic.unary.*;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder.Observing;
import org.jspecify.annotations.Nullable;

import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;

import static java.util.Objects.requireNonNull;

/**
 * The base class of all values, which includes the conditions that are common
 * to every type of subject. A value is a unary expression that is made of the
 * conditions that are added to it. The value passes if every condition passes.
 * <p>
 * This class should be extended when creating values for a specific type. Each
 * of its methods appends a condition to the value. For example:
 * <pre>{@code
 * record Hobbit(String name, int age) {}
 *
 * final class HobbitValue extends BaseValue<Hobbit, HobbitValue> {
 *
 *     HobbitValue(@Nullable Hobbit hobbit) {
 *         super(hobbit, "Hobbit");
 *     }
 *
 *     HobbitValue isOlderThan(int age) {
 *         return append(
 *                 expression(hobbit -> hobbit.age() > age)
 *                         .name(ConditionName.of("isOlderThan", age))
 *                         .expected(Statement.of("age > ").value(age))
 *                         .build()
 *         );
 *     }
 * }
 * }</pre>
 * <p>
 * A value can be marked as secret (see {@link Secrets#secret(BaseValue)}),
 * which hides the subject and the parameters of its conditions. This also
 * applies to the conditions of subclasses, as long as they describe parameters
 * as values, rather than as part of the literal text around them. For example,
 * {@code ConditionName.of("isOlderThan", age)} is hidden, but
 * {@code ConditionName.of("isOlderThan " + age)} is not. If adding a condition
 * throws an exception, the exception must also leave out the subject and the
 * parameters of the condition if the value is secret (see
 * {@link #isSecret()}).
 *
 * @param <T>
 *         The type of the subject.
 * @param <E>
 *         The type of the subclass. This type is an example of the
 *         <a href="https://stackoverflow.com/q/4173254/2403253">Curiously
 *         Recurring Template Pattern (CRTP)</a>, which allows the methods of
 *         this class to return the subclass, rather than {@link BaseValue}. The
 *         methods of the subclass are then still available after calling a
 *         method of this class, such as
 *         {@code new HobbitValue(frodo).isNotNull().isOlderThan(33)}.
 *
 * @author Justin Albano
 */
public abstract class BaseValue<T, E extends BaseValue<T, E>> extends UnaryAndExpression<T> {

    private static final String NULL_TYPE = "Cannot compare to a (null) type";
    private static final String NULL_COMPARATOR = "Cannot compare using a (null) comparator";
    private static final String WRAPPED_VALUE = "Cannot compare to a wrapped value. Pass the value itself, such as "
            + "value(name).isEqualTo(\"Frodo\"), instead of value(name).isEqualTo(value(\"Frodo\")). If either one is "
            + "secret, mark the value being checked, such as secret(value(password)).isNotEqualTo(username).";
    private static final String NULL_VALUES = "Cannot compare to (null) values";
    private static final String SATISFIES_PREDICATE = "satisfies predicate";
    private static final String DOES_NOT_SATISFY_PREDICATE = "does not satisfy predicate";

    // These conditions have no arguments, so every value shares them
    private static final Condition<Object> IS_NULL = ConditionBuilder.of(Objects::isNull)
            .nullable()
            .name(ConditionName.of("isNull"))
            .expected("(null)")
            .negatedExpected("not (null)")
            .build();
    private static final Condition<Object> IS_NOT_NULL = IS_NULL.negated(ConditionName.of("isNotNull"));

    private final Description name;
    private final @Nullable T subject;
    private final UnaryExpressionChain<T> chain;
    private boolean isSecret = false;

    /**
     * Creates an object expression with the supplied subject. This constructor
     * uses a default name for the expression.
     *
     * @param subject
     *         The subject of the value.
     */
    protected BaseValue(final @Nullable T subject) {
        this(subject, "Object value");
    }

    /**
     * Creates an object expression with the supplied subject and name.
     *
     * @param subject
     *         The subject of the value.
     * @param name
     *         The name of the value.
     */
    protected BaseValue(final @Nullable T subject, final String name) {
        this.name = Phrase.labeled(name, subject);
        this.subject = subject;
        this.chain = new UnaryExpressionChain<>();
    }

    /**
     * Appends a new condition to the value.
     *
     * @param condition
     *         The condition to append.
     *
     * @return This value (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied condition is {@code null}.
     */
    @SuppressWarnings("unchecked")
    protected final E append(final Condition<? super T> condition) {

        chain.append(condition);

        return (E) this;
    }

    /**
     * Prepends a new condition to the value.
     *
     * @param condition
     *         The condition to prepend.
     *
     * @return This value (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied condition is {@code null}.
     */
    @SuppressWarnings("unchecked")
    protected final E prepend(final Condition<? super T> condition) {

        chain.prepend(condition);

        return (E) this;
    }

    /**
     * Marks this value as secret (see {@link Secrets#secret(BaseValue)}).
     *
     * @throws PossibleSecretLeakException
     *         Conditions were added to this value before it was marked.
     */
    final void markSecret() {

        if (!isSecret && !chain.isEmpty()) {
            throw new PossibleSecretLeakException();
        }

        isSecret = true;
    }

    /**
     * Checks if this value was marked as secret (see
     * {@link Secrets#secret(BaseValue)}).
     * <p>
     * <strong>Note</strong>: Evaluating a secret value already hides the
     * subject and the parameters of its conditions. A subclass only needs this
     * method if adding a condition throws an exception, which must not include
     * either of them if the value is secret.
     *
     * @return True if this value is secret; false otherwise.
     */
    protected final boolean isSecret() {
        return isSecret;
    }

    @Override
    public final @Nullable T subject() {
        return subject;
    }

    @Override
    public final Description name() {
        return isSecret ? name.masked() : name;
    }

    @Override
    public final List<Expression> children() {
        return (isSecret ? chain.masked() : chain).bind(subject);
    }

    /**
     * Creates a builder for a new expression.
     *
     * @param test
     *         The predicate (test) for the expression. The supplied predicate
     *         can assume that the subject will never be {@code null} (a
     *         {@code null} check will be performed before the predicate is
     *         evaluated.
     *
     * @return The expression builder.
     *
     * @throws NullPointerException
     *         The supplied test was {@code null}.
     */
    protected final ConditionBuilder<T, T> expression(final Predicate<? super T> test) {
        return ConditionBuilder.of(test);
    }

    /**
     * Creates a builder for a new expression, where the supplied test may
     * receive a {@code null} subject.
     * <p>
     * For example, if the supplied test is
     * {@code subject, passed) -> subject.toString().equals("hi")}, the value of
     * {@code o} may be {@code null} and should be handled accordingly.
     *
     * @param test
     *         The predicate (test) for the expression. The subject supplied to
     *         the predicate <em>may be {@code null}</em>.
     *
     * @return The expression builder.
     *
     * @throws NullPointerException
     *         The supplied test was {@code null}.
     */
    protected final ConditionBuilder<T, T> nullableExpression(final Predicate<? super @Nullable T> test) {
        return ConditionBuilder.<T>of(test).nullable();
    }

    /**
     * Creates a builder for a new expression that tests a value observed from
     * the subject (such as its size), rather than the subject itself. The
     * observed value is computed once and is available to the rationale.
     *
     * @param observe
     *         The function that observes the tested value from the subject. The
     *         supplied function can assume that the subject will never be
     *         {@code null} (a {@code null} check will be performed before the
     *         function is applied).
     * @param <O>
     *         The type of the observed value.
     *
     * @return The first step of the value builder, which accepts the condition
     * for the observed value.
     *
     * @throws NullPointerException
     *         The supplied function was {@code null}.
     */
    protected final <O> Observing<T, O> observing(final Function<? super T, ? extends O> observe) {
        return ConditionBuilder.observing(observe);
    }

    /**
     * Checks if the subject is {@code null}.
     *
     * @return This value (fluent interface).
     */
    public E isNull() {
        return append(IS_NULL);
    }

    /**
     * Checks if the subject is not {@code null}.
     * <p>
     * Note: This evaluation takes precedent over all other evaluations. For
     * example, if the chain {@code expression.someFooCheck().isNotNull()} were
     * created, the {@code #isNotNull()} evaluation would be evaluated before
     * the {@code someFooCheck()} evaluation when the expression is evaluated
     * (using the {@link Expression#evaluate} method), even though it was second
     * in the chain.
     * <p>
     * Note: The precedence of this evaluation is due to the nature of
     * evaluations on objects. Every evaluation, expect for nullity evaluations
     * (such as "is @{code null}" or "is not {@code null}") or equality
     * evaluations assume that the subject of the evaluation is not
     * {@code null}. For example, assume the following chain is called:
     * <pre>{@code expression.toStringIs("foo").isNotNull()}</pre>
     * <p>
     * If the subject of the expression is {@code null}, then the
     * {@code toStringIs("foo")} evaluation will fail, but not because the
     * {@link Object#toString()} value of the expression is not equal to
     * {@code "foo"}, but because the subject of the expression is {@code null}
     * (the {@link Object#toString} method could not be called on the subject,
     * or else a {@link NullPointerException} would be thrown).
     * <p>
     * Therefore, if an expression has a {@code #isNotNull()} evaluation, this
     * evaluation is automatically evaluated first. If the expression does not
     * include {@code #isNotNull()}, then the evaluations are evaluated in the
     * order in which they are chained on the expression.
     *
     * @return This value (fluent interface).
     */
    public final E isNotNull() {
        return prepend(IS_NOT_NULL);
    }

    /**
     * Checks if the subject exactly matches the supplied type.
     * <p>
     * Note: If the subject is a subtype of the supplied type, this condition
     * will fail.
     *
     * @param type
     *         The type to test the subject against. This evaluation will always
     *         fail if the supplied type is {@code null}
     *
     * @return This value (fluent interface).
     */
    public E isType(final @Nullable Class<?> type) {
        return append(
                type == null ?
                        Conditions.fail(ConditionName.of("isType", null), NULL_TYPE) :
                        typeCondition(type)
        );
    }

    /**
     * Checks if the subject is not an exact match of the supplied type.
     *
     * @param type
     *         The type to test the subject against. This evaluation will always
     *         fail if the supplied type is {@code null}.
     *
     * @return This value (fluent interface).
     */
    public E isNotType(final @Nullable Class<?> type) {
        return append(
                type == null ?
                        Conditions.fail(ConditionName.of("isNotType", null), NULL_TYPE) :
                        typeCondition(type).negated(ConditionName.of("isNotType", type))
        );
    }

    private Condition<T> typeCondition(final Class<?> type) {
        return observing(Object::getClass)
                .passesIf(c -> c.equals(type))
                .name(ConditionName.of("isType", type))
                .expectedValue(type)
                .hint(Statement.of("Subject is not exactly of type ").value(type))
                .explanation(Statement.of("Subject is exactly of type ").value(type))
                .build();
    }

    /**
     * Checks if the subject matches or is a subtype of the supplied type.
     * <p>
     * Note: This condition is equivalent to the following statement, where
     * {@code type} is the supplied type and {@code subject} is the subject of
     * the expression:
     * <pre>{@code
     * type.isAssignableFrom(subject.getClass())
     * }</pre>
     *
     * @param type
     *         The type to test the subject against. This evaluation will always
     *         fail if the supplied type is {@code null}.
     *
     * @return This value (fluent interface).
     *
     * @see Class#isAssignableFrom(Class)
     */
    public E isInstanceOf(final @Nullable Class<?> type) {
        return append(
                type == null ?
                        Conditions.fail(ConditionName.of("isInstanceOf", null), NULL_TYPE) :
                        instanceOfCondition(type)
        );
    }

    /**
     * Checks if the subject does not exactly match or is not a subtype of the
     * supplied type.
     * <p>
     * Note: This condition is equivalent to the following statement, where
     * {@code type} is the supplied type and {@code subject} is the subject of
     * the expression:
     * <pre>{@code
     * !type.isAssignableFrom(subject.getClass())
     * }</pre>
     *
     * @param type
     *         The type to test the subject against. This evaluation will always
     *         fail if the supplied type is {@code null}.
     *
     * @return This value (fluent interface).
     *
     * @see Class#isAssignableFrom(Class)
     */
    public E isNotInstanceOf(final @Nullable Class<?> type) {
        return append(
                type == null ?
                        Conditions.fail(ConditionName.of("isNotInstanceOf", null), NULL_TYPE) :
                        instanceOfCondition(type).negated(ConditionName.of("isNotInstanceOf", type))
        );
    }

    private Condition<T> instanceOfCondition(final Class<?> type) {

        final Statement subtypes = Statement.ofValue(type).literal(" or a subtype of type ").value(type);

        return observing(Object::getClass)
                .passesIf(type::isAssignableFrom)
                .name(ConditionName.of("isInstanceOf", type))
                .expected(Statement.of("instanceof[").value(type).literal("]"))
                .hint(Statement.of("Subject is not of type ").append(subtypes))
                .explanation(Statement.of("Subject is of type ").append(subtypes))
                .build();
    }

    /**
     * Checks if the subject is the same as the supplied object.
     * <p>
     * This evaluation will pass if the subject and supplied object are both
     * {@code null}.
     * <p>
     * Note: This condition is equivalent to the following statement, where
     * {@code other} is the supplied object and {@code subject} is the subject
     * of the expression:
     * <pre>{@code
     * subject == object
     * }</pre>
     * <p>
     * If the supplied object is a wrapped value, such as
     * {@code value("Frodo")}, this evaluation always fails, since the subject
     * is never compared to a wrapped value. Supply the object itself instead.
     *
     * @param other
     *         The object to test against.
     *
     * @return This value (fluent interface).
     */
    public E isExactly(final @Nullable Object other) {
        return append(
                other instanceof BaseValue<?, ?> ?
                        Conditions.fail(ConditionName.of("isExactly", other), WRAPPED_VALUE) :
                        Conditions.exactly(other)
        );
    }

    /**
     * Checks if the subject is not the same as the supplied object.
     * <p>
     * This evaluation will fail if the subject and supplied object are both
     * {@code null}.
     * <p>
     * Note: This condition is equivalent to the following statement, where
     * {@code other} is the supplied object and {@code subject} is the subject
     * of the expression:
     * <pre>{@code
     * subject != object
     * }</pre>
     * <p>
     * If the supplied object is a wrapped value, such as
     * {@code value("Frodo")}, this evaluation always fails, since the subject
     * is never compared to a wrapped value. Supply the object itself instead.
     *
     * @param other
     *         The object to test against.
     *
     * @return This value (fluent interface).
     */
    public E isNotExactly(final @Nullable Object other) {

        final Description name = ConditionName.of("isNotExactly", other);

        return append(
                other instanceof BaseValue<?, ?> ?
                        Conditions.fail(name, WRAPPED_VALUE) :
                        Conditions.<T>exactly(other).negated(name)
        );
    }

    /**
     * Checks if the subject satisfies the supplied condition.
     *
     * @param condition
     *         The condition to check.
     *
     * @return This value (fluent interface).
     */
    public E is(final @Nullable Condition<? super T> condition) {
        return append(
                condition == null ?
                        Conditions.fail(ConditionName.of("is", null), "Cannot check using a (null) condition") :
                        condition
        );
    }

    /**
     * Checks if the subject is equal to the supplied object.
     * <p>
     * This evaluation will pass if the subject and supplied object are both
     * {@code null}. Arrays (including primitive and nested arrays) are compared
     * by their contents rather than by identity.
     * <p>
     * Note: This condition is equivalent to the following statement, where
     * {@code other} is the supplied object and {@code subject} is the subject
     * of the expression:
     * <pre>{@code
     * Objects.deepEquals(subject, other);
     * }</pre>
     * <p>
     * If the supplied object is a wrapped value, such as
     * {@code value("Frodo")}, this evaluation always fails, since the subject
     * is never compared to a wrapped value. Supply the object itself instead.
     *
     * @param other
     *         The object to test against.
     *
     * @return This value (fluent interface).
     *
     * @see Objects#deepEquals(Object, Object)
     */
    public E isEqualTo(final @Nullable Object other) {
        return append(
                other instanceof BaseValue<?, ?> ?
                        Conditions.fail(ConditionName.of("isEqualTo", other), WRAPPED_VALUE) :
                        Conditions.equalTo(other)
        );
    }

    /**
     * Checks if the subject is equal to the supplied object using the supplied
     * comparator.
     * <p>
     * This evaluation will fail if the supplied comparator is {@code null}. If
     * the comparator is not {@code null}, this evaluation will pass if the
     * subject and supplied object are both {@code null}.
     *
     * @param other
     *         The object to test against.
     * @param comparator
     *         The {@link Comparator} to use when checking the equality of the
     *         supplied object and the subject.
     *
     * @return This value (fluent interface).
     *
     * @see Comparator#compare(Object, Object)
     */
    public E isEqualTo(final T other, final @Nullable Comparator<? super T> comparator) {
        return append(comparatorEqualTo(other, comparator));
    }

    /**
     * Checks if the subject is not equal to the supplied object.
     * <p>
     * This evaluation will fail if the subject and supplied object are both
     * {@code null}. Arrays (including primitive and nested arrays) are compared
     * by their contents rather than by identity.
     * <p>
     * Note: This condition is equivalent to the following statement, where
     * {@code other} is the supplied object and {@code subject} is the subject
     * of the expression:
     * <pre>{@code
     * !Objects.deepEquals(subject, other);
     * }</pre>
     * <p>
     * If the supplied object is a wrapped value, such as
     * {@code value("Frodo")}, this evaluation always fails, since the subject
     * is never compared to a wrapped value. Supply the object itself instead.
     *
     * @param other
     *         The object to test against.
     *
     * @return This value (fluent interface).
     *
     * @see Objects#deepEquals(Object, Object)
     */
    public E isNotEqualTo(final @Nullable Object other) {

        final Description name = ConditionName.of("isNotEqualTo", other);

        return append(
                other instanceof BaseValue<?, ?> ?
                        Conditions.fail(name, WRAPPED_VALUE) :
                        Conditions.<T>equalTo(other).negated(name)
        );
    }

    /**
     * Checks if the subject is not equal to the supplied object using the
     * supplied comparator.
     * <p>
     * This evaluation will fail if the supplied comparator is {@code null}. If
     * the comparator is not {@code null}, this evaluation will fail if the
     * subject and supplied object are both {@code null}.
     *
     * @param other
     *         The object to test against.
     * @param comparator
     *         The {@link Comparator} to use when checking the equality of the
     *         supplied object and the subject.
     *
     * @return This value (fluent interface).
     *
     * @see Comparator#compare(Object, Object)
     */
    public E isNotEqualTo(final T other, final @Nullable Comparator<? super T> comparator) {

        final Description name = ConditionName.of("isNotEqualTo", other, comparator);

        return append(
                comparator == null ?
                        Conditions.fail(name, NULL_COMPARATOR) :
                        comparatorEqualTo(other, comparator).negated(name)
        );
    }

    /**
     * Checks if the subject is equal to at least one of the supplied values.
     * Arrays are compared by their elements.
     * <p>
     * For example, {@code value(name).isOneOf("Frodo", "Sam")} passes if the
     * name is {@code Sam}.
     * <p>
     * A {@code null} subject is only equal to a supplied value that is
     * {@code null}. To supply a single {@code null}, use a collection instead,
     * such as {@code isIn(Collections.singletonList(null))}. Otherwise, the
     * {@code null} value will be confused as a {@code null} {@code Object[]}
     * rather than an array containing a single {@code null} value (which will
     * throw a {@link NullPointerException}).
     *
     * @param values
     *         The values to compare. The condition fails if any of them is a
     *         Zeal value, such as {@code value("Frodo")}.
     *
     * @return This value (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied varargs argument is {@code null}.
     * @see #isIn(Collection)
     */
    @SafeVarargs
    public final E isOneOf(final @Nullable T... values) {
        return append(oneOfCondition("isOneOf", Arrays.asList(values)));
    }

    /**
     * Checks if the subject is not equal to any of the supplied values. Arrays
     * are compared by their elements.
     * <p>
     * For example, {@code value(name).isNotOneOf("Sauron", "Saruman")} passes
     * if the name is {@code Frodo}.
     * <p>
     * A {@code null} subject is only equal to a supplied value that is
     * {@code null}. To supply a single {@code null}, use a collection instead,
     * such as {@code isNotIn(Collections.singletonList(null))}. Otherwise, the
     * {@code null} value will be confused as a {@code null} {@code Object[]}
     * rather than an array containing a single {@code null} value (which will
     * throw a {@link NullPointerException}).
     *
     * @param values
     *         The values to compare. The condition fails if any of them is a
     *         Zeal value, such as {@code value("Frodo")}.
     *
     * @return This value (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied varargs argument is {@code null}.
     * @see #isNotIn(Collection)
     */
    @SafeVarargs
    public final E isNotOneOf(final @Nullable T... values) {
        return append(notOneOfCondition("isNotOneOf", Arrays.asList(values)));
    }

    /**
     * Checks if the subject is equal to at least one of the values in the
     * supplied collection. Arrays are compared by their elements.
     * <p>
     * Two arrays are equal if they have equal elements in the same order,
     * including any nested arrays. For example, two separate arrays that both
     * contain {@code "Frodo"} and {@code "Sam"} are equal, even though
     * {@link Object#equals(Object)} only considers an array equal to itself.
     * <p>
     * All other values are compared one at a time using {@code equals}, rather
     * than using {@link Collection#contains(Object)}, so a collection that does
     * not permit {@code null} can still be compared to a {@code null} subject.
     *
     * @param values
     *         The values to compare. The condition fails if the collection is
     *         {@code null} or if any of the values is a Zeal value, such as
     *         {@code value("Frodo")}.
     *
     * @return This value (fluent interface).
     *
     * @see #isOneOf(Object[])
     */
    public E isIn(final @Nullable Collection<? extends @Nullable T> values) {
        return append(oneOfCondition("isIn", values));
    }

    /**
     * Checks if the subject is not equal to any of the values in the supplied
     * collection. Arrays are compared by their elements.
     * <p>
     * Two arrays are equal if they have equal elements in the same order,
     * including any nested arrays. For example, two separate arrays that both
     * contain {@code "Frodo"} and {@code "Sam"} are equal, even though
     * {@link Object#equals(Object)} only considers an array equal to itself.
     * <p>
     * All other values are compared one at a time using {@code equals}, rather
     * than using {@link Collection#contains(Object)}, so a collection that does
     * not permit {@code null} can still be compared to a {@code null} subject.
     *
     * @param values
     *         The values to compare. The condition fails if the collection is
     *         {@code null} or if any of the values is a Zeal value, such as
     *         {@code value("Frodo")}.
     *
     * @return This value (fluent interface).
     *
     * @see #isNotOneOf(Object[])
     */
    public E isNotIn(final @Nullable Collection<? extends @Nullable T> values) {
        return append(notOneOfCondition("isNotIn", values));
    }

    private Condition<T> oneOfCondition(
            final String method,
            final @Nullable Collection<? extends @Nullable T> values
    ) {

        final Description name = ConditionName.of(method);

        return invalidValues(values)
                .map(reason -> Conditions.<T>fail(name, reason))
                .orElseGet(() -> equalToAny(name, requireNonNull(values)));
    }

    private Condition<T> notOneOfCondition(
            final String method,
            final @Nullable Collection<? extends @Nullable T> values
    ) {

        final Description name = ConditionName.of(method);

        return invalidValues(values)
                .map(reason -> Conditions.<T>fail(name, reason))
                .orElseGet(() -> equalToAny(name, requireNonNull(values)).negated(name));
    }

    private static Optional<String> invalidValues(final @Nullable Collection<?> values) {

        if (values == null) {
            return Optional.of(NULL_VALUES);
        }

        final boolean isAnyWrapped = values.stream().anyMatch(BaseValue.class::isInstance);

        return isAnyWrapped ? Optional.of(WRAPPED_VALUE) : Optional.empty();
    }

    private Condition<T> equalToAny(final Description name, final Collection<? extends @Nullable T> values) {
        return nullableExpression(subject -> values.stream().anyMatch(value -> Objects.deepEquals(subject, value)))
                .name(name)
                .expected(Statement.of("one of ").value(values))
                .negatedExpected(Statement.of("none of ").value(values))
                .hint(context -> notOneOfHint(context.subject(), values))
                .explanation(context -> Statement.ofValue(context.subject()).literal(" is one of ").value(values))
                .build();
    }

    private static Statement notOneOfHint(final @Nullable Object subject, final Collection<?> values) {

        final Statement hint = Statement.ofValue(subject).literal(" is not one of ").value(values);

        return LookAlike.find(Collections.singletonList(subject), values)
                .map(lookAlike -> Statement.of(lookAlike.desired())
                        .literal(" is not one of ")
                        .value(values)
                        .literal(", but ")
                        .append(Statement.of(lookAlike.found()))
                        .literal(" is"))
                .orElse(hint);
    }

    private Condition<T> comparatorEqualTo(final T other, final @Nullable Comparator<? super T> comparator) {

        final Description name = ConditionName.of("isEqualTo", other, comparator);

        if (comparator == null) {
            return Conditions.fail(name, NULL_COMPARATOR);
        }

        return nullableExpression(s -> comparator.compare(s, other) == 0)
                .name(name)
                .expectedValue(other)
                .hint("Subject is not equal to expected (using comparator)")
                .explanation("Subject is equal to expected (using comparator)")
                .build();
    }

    /**
     * Checks if the hash code of the subject is equal to the supplied hash
     * code.
     * <p>
     * Note: This condition is equivalent to the following statement, where
     * {@code hashCode} is the supplied hash code and {@code subject} is the
     * subject of the expression:
     * <pre>{@code
     * subject.hashCode() == hashCode
     * }</pre>
     *
     * @param hashCode
     *         The hash code to test against.
     *
     * @return This value (fluent interface).
     */
    public E hashCodeIs(final int hashCode) {
        return append(hashCodeCondition(hashCode));
    }

    /**
     * Checks if the hash code of the subject is not equal to the supplied hash
     * code.
     * <p>
     * Note: This condition is equivalent to the following statement, where
     * {@code hashCode} is the supplied hash code and {@code subject} is the
     * subject of the expression:
     * <pre>{@code
     * subject.hashCode() != hashCode
     * }</pre>
     *
     * @param hashCode
     *         The hash code to test against.
     *
     * @return This value (fluent interface).
     */
    public E hashCodeIsNot(final int hashCode) {
        return append(hashCodeCondition(hashCode).negated(ConditionName.of("hashCodeIsNot", hashCode)));
    }

    private Condition<T> hashCodeCondition(final int hashCode) {
        return observing(Object::hashCode)
                .passesIf(h -> h == hashCode)
                .name(ConditionName.of("hashCodeIs", hashCode))
                .expectedValue(hashCode)
                .build();
    }

    /**
     * Checks if the {@code toString()} value of the subject is equal to the
     * supplied value.
     * <p>
     * Note: This condition is equivalent to the following statement, where
     * {@code hashCode} is the supplied hash code and {@code subject} is the
     * subject of the expression:
     * <pre>{@code
     * subject.toString().equals(expected)
     * }</pre>
     *
     * @param expected
     *         The string to test against.
     *
     * @return This value (fluent interface).
     */
    public E toStringIs(final @Nullable String expected) {
        return append(toStringCondition(expected));
    }

    /**
     * Checks if the {@code toString()} value of the subject is not equal to the
     * supplied value.
     * <p>
     * Note: This condition is equivalent to the following statement, where
     * {@code hashCode} is the supplied hash code and {@code subject} is the
     * subject of the expression:
     * <pre>{@code
     * !subject.toString().equals(expected)
     * }</pre>
     *
     * @param expected
     *         The string to test against.
     *
     * @return This value (fluent interface).
     */
    public E toStringIsNot(final @Nullable String expected) {
        return append(toStringCondition(expected).negated(ConditionName.of("toStringIsNot", expected)));
    }

    private Condition<T> toStringCondition(final @Nullable String expected) {
        return StringEqualityBuilder.<T>observing(Object::toString)
                .equalTo(expected)
                .name(ConditionName.of("toStringIs", expected))
                .hint("Subject's toString() value does not equal expected")
                .explanation("Subject's toString() value equals expected")
                .build();
    }

    /**
     * Checks if the supplied predicate is true.
     *
     * @param predicate
     *         The predicate to test.
     *
     * @return This value (fluent interface).
     */
    public E satisfies(final Predicate<? super T> predicate) {
        return append(satisfiesCondition(predicate));
    }

    /**
     * Checks if the supplied predicate is false.
     *
     * @param predicate
     *         The predicate to test.
     *
     * @return This value (fluent interface).
     */
    public E doesNotSatisfy(final Predicate<? super T> predicate) {
        return append(satisfiesCondition(predicate).negated(ConditionName.of("doesNotSatisfy")));
    }

    /**
     * Checks if the supplied predicate is true. The supplied name describes the
     * predicate if the condition fails. For example, the following condition
     * fails with an expected value of {@code a hobbit}:
     * <pre>{@code
     * value("Gandalf").satisfies("a hobbit", List.of("Frodo", "Sam")::contains);
     * }</pre>
     *
     * @param name
     *         The name of the predicate. The name is shown even if this value
     *         is secret, so it must not include the secret.
     * @param predicate
     *         The predicate to test.
     *
     * @return This value (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied name or predicate is {@code null}.
     */
    public E satisfies(final String name, final Predicate<? super T> predicate) {
        return append(satisfiesCondition(name, predicate));
    }

    /**
     * Checks if the supplied predicate is false. The supplied name describes
     * the predicate if the condition fails. For example, the following
     * condition fails with an expected value of {@code not[a hobbit]}:
     * <pre>{@code
     * value("Frodo").doesNotSatisfy("a hobbit", List.of("Frodo", "Sam")::contains);
     * }</pre>
     *
     * @param name
     *         The name of the predicate. The name is shown even if this value
     *         is secret, so it must not include the secret.
     * @param predicate
     *         The predicate to test.
     *
     * @return This value (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied name or predicate is {@code null}.
     */
    public E doesNotSatisfy(final String name, final Predicate<? super T> predicate) {
        return append(satisfiesCondition(name, predicate).negated(labeled("doesNotSatisfy", name)));
    }

    private Condition<T> satisfiesCondition(final String name, final Predicate<? super T> predicate) {
        return expression(predicate)
                .name(labeled("satisfies", requireNonNull(name)))
                .expected(name)
                .build();
    }

    private static Description labeled(final String method, final String label) {
        // The label is wording, rather than a value, so it is still shown if
        // the value is secret
        return ConditionName.of(method + "[" + label + "]");
    }

    private Condition<T> satisfiesCondition(final Predicate<? super T> predicate) {
        return expression(predicate)
                .name(ConditionName.of("satisfies"))
                .expected(SATISFIES_PREDICATE)
                .negatedExpected(DOES_NOT_SATISFY_PREDICATE)
                .build();
    }
}
