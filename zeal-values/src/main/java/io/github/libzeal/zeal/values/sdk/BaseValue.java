package io.github.libzeal.zeal.values.sdk;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Names;
import io.github.libzeal.zeal.logic.evaluation.CompoundEvaluation;
import io.github.libzeal.zeal.logic.operator.AndExpression;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder.Observing;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder;
import io.github.libzeal.zeal.logic.unary.Conditions;
import io.github.libzeal.zeal.logic.unary.Statement;
import io.github.libzeal.zeal.logic.unary.StringEqualityBuilder;
import io.github.libzeal.zeal.values.core.ObjectValue;
import org.jspecify.annotations.Nullable;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;

import static java.util.Objects.requireNonNull;

/**
 * The abstract base class for all Object-based (non-primitive) values.
 * <p>
 * This base class should be extended when creating values for any specialized
 * class. For example, if creating a {@code StringExpression} class, the
 * {@code StringExpression} class should extend this class, with {@code T} set
 * to {@link String}. An example of a proper extension of this class (to create
 * a {@code StringExpression} for example) would be:
 * <pre>{@code class StringExpression extends ObjectExpression<String,
 * StringExpression>}</pre>
 *
 * @param <T>
 *         The type of the subject.
 * @param <E>
 *         The type of the subclass. This type is an example of the
 *         <a href="https://stackoverflow.com/q/4173254/2403253">Curiously
 *         Recurring Template Pattern (CRTP)</a>. This type allows for the
 *         fluent interface methods of this class to return the subtype object,
 *         rather than {@link BaseValue}. If {@link BaseValue} were returned
 *         from the fluent interface methods, then the subclass type would be
 *         lost, resulting in the methods available on the subtype to no longer
 *         be available as methods from {@link BaseValue} are called. For
 *         example, if a {@code StringExpression} (extending this class) had a
 *         method called {@code includesCharacter(char)}, the following would
 *         cause an error:
 *         <pre>{@code new
 *                                                                                                 StringExpression("foo").isNotNull().includeCharacter('c');}</pre>
 *         Since the {@code isNotNull()} method would return a {@link BaseValue}
 *         object, rather than a {@code StringExpression}, thus hiding the
 *         {@code includesCharacter(char)} method of {@code  StringExpression}.
 *
 * @author Justin Albano
 * @since 0.5.0
 */
public abstract class BaseValue<T, E extends BaseValue<T, E>> implements ObjectValue<T, E> {

    private static final String NULL_TYPE = "Cannot compare to a (null) type";
    private static final String NULL_COMPARATOR = "Cannot compare using a (null) comparator";
    private static final String SATISFIES_PREDICATE = "satisfies predicate";
    private static final String DOES_NOT_SATISFY_PREDICATE = "does not satisfy predicate";

    private final Description name;
    private final @Nullable T subject;
    private final UnaryExpressionChain<T> chain;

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
        this.name = Names.ofValue(name, subject);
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

    @Override
    public final @Nullable T subject() {
        return subject;
    }

    @Override
    public final Description name() {
        return name;
    }

    @Override
    public final List<Expression> children() {
        return chain.bind(subject);
    }

    @Override
    public final CompoundEvaluation evaluate() {
        return AndExpression.named(name, children()).evaluate();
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

    @Override
    public E isNull() {
        return append(nullCondition());
    }

    @Override
    public final E isNotNull() {
        return prepend(nullCondition().negated(Names.of("isNotNull")));
    }

    private Condition<T> nullCondition() {
        return nullableExpression(Objects::isNull)
                .name(Names.of("isNull"))
                .expected("(null)")
                .negatedExpected("not (null)")
                .build();
    }

    @Override
    public E isType(final @Nullable Class<?> type) {
        return append(
                type == null ?
                        Conditions.fail(Names.of("isType", null), NULL_TYPE) :
                        typeCondition(type)
        );
    }

    @Override
    public E isNotType(final @Nullable Class<?> type) {
        return append(
                type == null ?
                        Conditions.fail(Names.of("isNotType", null), NULL_TYPE) :
                        typeCondition(type).negated(Names.of("isNotType", type))
        );
    }

    private Condition<T> typeCondition(final Class<?> type) {
        return observing(Object::getClass)
                .passesIf(c -> c.equals(type))
                .name(Names.of("isType", type))
                .expectedValue(type)
                .hint(Statement.of("Subject is not exactly of type ").value(type))
                .explanation(Statement.of("Subject is exactly of type ").value(type))
                .build();
    }

    @Override
    public E isInstanceOf(final @Nullable Class<?> type) {
        return append(
                type == null ?
                        Conditions.fail(Names.of("isInstanceOf", null), NULL_TYPE) :
                        instanceOfCondition(type)
        );
    }

    @Override
    public E isNotInstanceOf(final @Nullable Class<?> type) {
        return append(
                type == null ?
                        Conditions.fail(Names.of("isNotInstanceOf", null), NULL_TYPE) :
                        instanceOfCondition(type).negated(Names.of("isNotInstanceOf", type))
        );
    }

    private Condition<T> instanceOfCondition(final Class<?> type) {

        final Statement subtypes = Statement.ofValue(type).literal(" or a subtype of type ").value(type);

        return observing(Object::getClass)
                .passesIf(type::isAssignableFrom)
                .name(Names.of("isInstanceOf", type))
                .expected(Statement.of("instanceof[").value(type).literal("]"))
                .hint(Statement.of("Subject is not of type ").append(subtypes))
                .explanation(Statement.of("Subject is of type ").append(subtypes))
                .build();
    }

    @Override
    public E isExactly(final @Nullable Object other) {
        return append(Conditions.exactly(other));
    }

    @Override
    public E isNotExactly(final @Nullable Object other) {
        return append(Conditions.<T>exactly(other).negated(Names.of("isNotExactly", other)));
    }

    @Override
    public E is(final @Nullable Condition<? super T> condition) {
        return append(
                condition == null ?
                        Conditions.fail(Names.of("is", null), "Cannot check using a (null) condition") :
                        condition
        );
    }

    @Override
    public E isEqualTo(final @Nullable Object other) {
        return append(Conditions.equalTo(other));
    }

    @Override
    public E isEqualTo(final T other, final @Nullable Comparator<? super T> comparator) {
        return append(comparatorEqualTo(other, comparator));
    }

    @Override
    public E isNotEqualTo(final @Nullable Object other) {
        return append(Conditions.<T>equalTo(other).negated(Names.of("isNotEqualTo", other)));
    }

    @Override
    public E isNotEqualTo(final T other, final @Nullable Comparator<? super T> comparator) {

        final Description name = Names.of("isNotEqualTo", other, comparator);

        return append(
                comparator == null ?
                        Conditions.fail(name, NULL_COMPARATOR) :
                        comparatorEqualTo(other, comparator).negated(name)
        );
    }

    private Condition<T> comparatorEqualTo(final T other, final @Nullable Comparator<? super T> comparator) {

        final Description name = Names.of("isEqualTo", other, comparator);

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

    @Override
    public E hashCodeIs(final int hashCode) {
        return append(hashCodeCondition(hashCode));
    }

    @Override
    public E hashCodeIsNot(final int hashCode) {
        return append(hashCodeCondition(hashCode).negated(Names.of("hashCodeIsNot", hashCode)));
    }

    private Condition<T> hashCodeCondition(final int hashCode) {
        return observing(Object::hashCode)
                .passesIf(h -> h == hashCode)
                .name(Names.of("hashCodeIs", hashCode))
                .expectedValue(hashCode)
                .build();
    }

    @Override
    public E toStringIs(final @Nullable String expected) {
        return append(toStringCondition(expected));
    }

    @Override
    public E toStringIsNot(final @Nullable String expected) {
        return append(toStringCondition(expected).negated(Names.of("toStringIsNot", expected)));
    }

    private Condition<T> toStringCondition(final @Nullable String expected) {
        return StringEqualityBuilder.<T>observing(Object::toString)
                .equalTo(expected)
                .name(Names.of("toStringIs", expected))
                .hint("Subject's toString() value does not equal expected")
                .explanation("Subject's toString() value equals expected")
                .build();
    }

    @Override
    public E satisfies(final Predicate<? super T> predicate) {
        return append(satisfiesCondition(predicate));
    }

    @Override
    public E doesNotSatisfy(final Predicate<? super T> predicate) {
        return append(satisfiesCondition(predicate).negated(Names.of("doesNotSatisfy")));
    }

    @Override
    public E satisfies(final String name, final Predicate<? super T> predicate) {
        return append(satisfiesCondition(name, predicate));
    }

    @Override
    public E doesNotSatisfy(final String name, final Predicate<? super T> predicate) {
        return append(satisfiesCondition(name, predicate).negated(Names.of("doesNotSatisfy", name)));
    }

    private Condition<T> satisfiesCondition(final String name, final Predicate<? super T> predicate) {
        return expression(predicate)
                .name(Names.of("satisfies", requireNonNull(name)))
                .expected(name)
                .build();
    }

    private Condition<T> satisfiesCondition(final Predicate<? super T> predicate) {
        return expression(predicate)
                .name(Names.of("satisfies"))
                .expected(SATISFIES_PREDICATE)
                .negatedExpected(DOES_NOT_SATISFY_PREDICATE)
                .build();
    }
}
