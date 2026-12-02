package io.github.libzeal.zeal.values.sdk;

import io.github.libzeal.zeal.logic.AndExpression;
import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.evaluation.CompoundEvaluation;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder.Observing;
import io.github.libzeal.zeal.values.core.ObjectValue;
import org.jspecify.annotations.Nullable;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;

import static io.github.libzeal.zeal.logic.format.ObjectFormatter.abbreviate;
import static io.github.libzeal.zeal.logic.format.ObjectFormatter.stringify;
import static io.github.libzeal.zeal.logic.unary.Conditions.equalTo;
import static io.github.libzeal.zeal.logic.unary.Conditions.exactly;
import static io.github.libzeal.zeal.values.sdk.StandardMessages.CONDITION_SATISFIED;
import static io.github.libzeal.zeal.values.sdk.StandardMessages.CONDITION_UNSATISFIED;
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

    private final String name;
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
        this(subject, "Object[" + abbreviate(subject) + "] value");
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
        this.name = requireNonNull(name) + ": " + abbreviate(subject);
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
    protected final E append(final Condition<T> condition) {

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
    protected final E prepend(final Condition<T> condition) {

        chain.prepend(condition);

        return (E) this;
    }

    @Override
    public final @Nullable T subject() {
        return subject;
    }

    @Override
    public final String name() {
        return name;
    }

    @Override
    public final List<Expression> children() {
        return chain.bind(subject);
    }

    @Override
    public final CompoundEvaluation evaluate() {
        return new AndExpression(name, children()).evaluate();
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

    private ConditionBuilder<T, Class<?>> typeExpression(final Predicate<Class<?>> condition) {
        return ConditionBuilder.<T, Class<?>>observing(Object::getClass).passesIf(condition);
    }

    @Override
    public E isNull() {
        return append(
                nullableExpression(Objects::isNull)
                        .name("isNull")
                        .expected("(null)")
                        .build()
        );
    }

    @Override
    public final E isNotNull() {
        return prepend(
                nullableExpression(Objects::nonNull)
                        .name("isNotNull")
                        .expected("not[(null)]")
                        .build()
        );
    }

    @Override
    public E isType(final @Nullable Class<?> type) {

        final ConditionBuilder<T, Class<?>> builder = typeExpression(c -> c.equals(type));

        if (type == null) {
            builder.name("isType[(null)]")
                    .expected(StandardMessages.ALWAYS_FAIL_CANNOT_COMPARE_TO_NULL_TYPE)
                    .hint(StandardMessages.EVALUATION_WILL_ALWAYS_FAIL_WHEN_COMPARED_TO_A_NULL_TYPE);
        }
        else {
            builder.name("isType[" + type + "]")
                    .expected(type.toString())
                    .hint(context -> context.ifPassedOrElse(
                            "Actual is exactly of type " + type,
                            "Actual should be exactly of type " + type
                    ));
        }

        return append(
                builder.build()
        );
    }

    @Override
    public E isNotType(final @Nullable Class<?> type) {

        final ConditionBuilder<T, Class<?>> builder = typeExpression(c -> type != null && !c.equals(type));

        if (type == null) {
            builder.name("isNotType[(null)]")
                    .expected(StandardMessages.ALWAYS_FAIL_CANNOT_COMPARE_TO_NULL_TYPE)
                    .hint(StandardMessages.EVALUATION_WILL_ALWAYS_FAIL_WHEN_COMPARED_TO_A_NULL_TYPE);
        }
        else {
            builder.name("isNotType[" + type + "]")
                    .expected("not[" + type + "]")
                    .hint(context -> context.ifPassedOrElse(
                            "Actual is a type other than " + type,
                            "Actual should be any type other than " + type
                    ));
        }

        return append(
                builder.build()
        );
    }

    @Override
    public E isInstanceOf(final @Nullable Class<?> type) {

        final ConditionBuilder<T, Class<?>> builder = typeExpression(c -> type != null && type.isAssignableFrom(c));

        if (type == null) {
            builder.name("isInstanceOf[(null)]")
                    .expected(StandardMessages.ALWAYS_FAIL_CANNOT_COMPARE_TO_NULL_TYPE)
                    .hint(StandardMessages.EVALUATION_WILL_ALWAYS_FAIL_WHEN_COMPARED_TO_A_NULL_TYPE);
        }
        else {
            builder.name("isInstanceOf[" + type + "]")
                    .expected("instanceof[" + type + "]")
                    .hint(context -> context.ifPassedOrElse(
                            "Actual is exactly of type " + type + " or a subtype of type " + type,
                            "Actual should be exactly of type " + type + " or a subtype of type " + type
                    ));
        }

        return append(
                builder.build()
        );
    }

    @Override
    public E isNotInstanceOf(final @Nullable Class<?> type) {

        final ConditionBuilder<T, Class<?>> builder = typeExpression(c -> type != null && !type.isAssignableFrom(c));

        if (type == null) {
            builder.name("isNotInstanceOf[(null)]")
                    .expected(StandardMessages.ALWAYS_FAIL_CANNOT_COMPARE_TO_NULL_TYPE)
                    .hint(StandardMessages.EVALUATION_WILL_ALWAYS_FAIL_WHEN_COMPARED_TO_A_NULL_TYPE);
        }
        else {
            builder.name("isNotInstanceOf[" + type + "]")
                    .expected("not[instanceof[" + type + "]]")
                    .hint(context -> context.ifPassedOrElse(
                            "Actual is a type other than " + type + " and not a subtype of type " + type,
                            "Actual should be any type other than " + type + " and not a subtype of type " + type
                    ));
        }

        return append(
                builder.build()
        );
    }

    @Override
    public E isExactly(final @Nullable Object other) {
        return append(exactly(other));
    }

    @Override
    public E isNotExactly(final @Nullable Object other) {
        return append(
                nullableExpression(s -> s != other)
                        .name("isNotExactly[" + abbreviate(other) + "]")
                        .expected("not[" + stringify(other) + "]")
                        .hint(context -> context.ifPassedOrElse(
                                "Actual is not identical to " + other + " (using !=)",
                                "Actual should not be identical to " + other + " (using !=)"
                        ))
                        .build()
        );
    }

    @Override
    public E is(final @Nullable Condition<T> condition) {
        return append(Objects.requireNonNullElseGet(
                condition,
                () -> expression(s -> false)
                        .name("is[condition: (null)]")
                        .expected(StandardMessages.ALWAYS_FAIL_CANNOT_CHECK_TO_NULL_CONDITION)
                        .hint(StandardMessages.CANNOT_CHECK_USING_NULL_CONDITION)
                        .build()
        ));
    }

    @Override
    public E isEqualTo(final @Nullable Object other) {
        return append(equalTo(other));
    }

    @Override
    public E isEqualTo(final T other, final @Nullable Comparator<? super T> comparator) {
        return append(
                comparableEquals(other, comparator)
                        .name("isEqualTo[" + abbreviate(other) + ", comparator: " + abbreviate(comparator) + "]")
                        .expected(stringify(other))
                        .build()
        );
    }

    private static <T> ConditionBuilder<T, T> comparableEquals(
            T other,
            @Nullable Comparator<? super T> comparator
    ) {

        if (comparator == null) {
            return ConditionBuilder.of((T s) -> false).nullable()
                    .hint(StandardMessages.CANNOT_COMPARE_USING_NULL_COMPARATOR);
        }
        else {
            return ConditionBuilder.of((T s) -> comparator.compare(s, other) == 0).nullable();
        }
    }

    @Override
    public E isNotEqualTo(final @Nullable Object other) {
        return append(
                nullableExpression(s -> !Objects.deepEquals(s, other))
                        .name("isNotEqualTo[" + abbreviate(other) + "]")
                        .expected("not[" + stringify(other) + "]")
                        .hint(context -> context.ifPassedOrElse(
                                "Actual is not equal to " + abbreviate(other) + " (using !subject.equals(" + abbreviate(other) + "))",
                                "Actual should not be equal to " + abbreviate(other) + " (using !subject.equals(" + abbreviate(other) + "))"
                        ))
                        .build()
        );
    }

    @Override
    public E isNotEqualTo(final T other, final @Nullable Comparator<? super T> comparator) {
        return append(
                comparableNotEquals(other, comparator)
                        .name("isNotEqualTo[" + abbreviate(other) + ", comparator: " + abbreviate(comparator) + "]")
                        .expected(stringify(other))
                        .build()
        );
    }

    private static <T> ConditionBuilder<T, T> comparableNotEquals(
            T other,
            @Nullable Comparator<? super T> comparator
    ) {

        if (comparator == null) {
            return ConditionBuilder.of((T s) -> false).nullable()
                    .hint(StandardMessages.CANNOT_COMPARE_USING_NULL_COMPARATOR);
        }
        else {
            return ConditionBuilder.of((T s) -> comparator.compare(s, other) != 0).nullable();
        }
    }

    @Override
    public E hashCodeIs(final int hashCode) {
        return append(
                observing(Object::hashCode)
                        .passesIf(h -> h == hashCode)
                        .name("hashCode == " + hashCode)
                        .expected(hashCode)
                        .build()
        );
    }

    @Override
    public E hashCodeIsNot(final int hashCode) {
        return append(
                observing(Object::hashCode)
                        .passesIf(h -> h != hashCode)
                        .name("hashCode != " + hashCode)
                        .expected("not[" + hashCode + "]")
                        .build()
        );
    }

    @Override
    public E toStringIs(final @Nullable String expected) {
        return append(
                expression(s -> s.toString().equals(expected))
                        .name("toString().equals(" + abbreviate(expected) + ")")
                        .expected(stringify(expected))
                        .actual(context -> String.valueOf(context.subject()))
                        .hint(context -> context.ifPassedOrElse(
                                "Subject's toString() value equals " + abbreviate(expected) + " (using subject.toString().equals(" + abbreviate(expected) + "))",
                                "Subject's toString() value should equal " + abbreviate(expected) + " (using subject.toString().equals(" + abbreviate(expected) + "))"
                        ))
                        .build()
        );
    }

    @Override
    public E toStringIsNot(final @Nullable String expected) {
        return append(
                expression(s -> !s.toString().equals(expected))
                        .name("not[toString().equals(" + abbreviate(expected) + ")]")
                        .expected("not[" + stringify(expected) + "]")
                        .actual(context -> String.valueOf(context.subject()))
                        .hint(context -> context.ifPassedOrElse(
                                "Subject's toString() value does not equal " + abbreviate(expected) + " (using !subject.toString().equals(" + abbreviate(expected) + "))",
                                "Subject's toString() value should not equal " + abbreviate(expected) + " (using !subject.toString().equals(" + abbreviate(expected) + "))"
                        ))
                        .build()
        );
    }

    @Override
    public E satisfies(final Predicate<? super T> predicate) {
        return append(
                expression(predicate)
                        .name("condition")
                        .expected(StandardMessages.CONDITION_SATISFIED)
                        .actual(context -> context.ifPassedOrElse(CONDITION_SATISFIED, CONDITION_UNSATISFIED))
                        .build()
        );
    }

    @Override
    public E doesNotSatisfy(final Predicate<? super T> predicate) {
        return append(
                expression(o -> !predicate.test(o))
                        .name("not[condition]")
                        .expected(StandardMessages.CONDITION_UNSATISFIED)
                        .actual(context -> context.ifPassedOrElse(CONDITION_UNSATISFIED, CONDITION_SATISFIED))
                        .build()
        );
    }
}