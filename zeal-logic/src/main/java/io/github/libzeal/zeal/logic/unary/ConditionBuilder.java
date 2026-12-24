package io.github.libzeal.zeal.logic.unary;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import io.github.libzeal.zeal.logic.describe.Names;
import io.github.libzeal.zeal.logic.evaluation.Rationale;
import io.github.libzeal.zeal.logic.unary.ObservableUnaryExpression.*;
import org.jspecify.annotations.Nullable;

import java.util.function.Function;
import java.util.function.Predicate;

import static java.util.Objects.requireNonNull;

/**
 * A builder used to create conditions. To check that a string equals another
 * string, use {@link StringEqualityBuilder} instead, which shows where the
 * strings differ.
 * <p>
 * The rationale of a condition is made up of text and values:
 * <ul>
 *     <li>Text, such as {@link #expected(String)} and {@link #hint(String)}, is
 *     written by the author of the condition and shown as is.</li>
 *     <li>Values, such as {@link #expectedValue(Object)} and
 *     {@link #actualValue(Value)}, are captured from the evaluation and
 *     described by the builder (see {@link Description#of(Object)}).
 *     </li>
 * </ul>
 * Text that contains values, such as a hint that lists the missing elements of a
 * collection, is supplied as a {@link Phrase}, which keeps the values as values
 * so that they can be laid out and shortened by the formatter. If the text
 * depends on the evaluation, it is supplied as a {@link Message}, while a value
 * that depends on the evaluation is supplied as a {@link Value}.
 * <p>
 * Each hint applies to a single outcome, so a hint never needs to check
 * whether the condition passed:
 * <ul>
 *     <li>{@link #hint(String)}: why the condition failed</li>
 *     <li>{@link #explanation(String)}: why the condition passed</li>
 *     <li>{@link #negatedHint(String)}: why the negation of the condition
 *     failed</li>
 *     <li>{@link #negatedExplanation(String)}: why the negation of the condition
 *     passed</li>
 * </ul>
 * Hints should state facts (such as {@code "3 is not one of [1, 2]"}) rather
 * than what should happen (such as {@code "3 should be one of [1, 2]"}). The
 * negated hint then defaults to the explanation, and the negated explanation
 * defaults to the hint, so only the hint and explanation are commonly needed
 * (see {@link Hints} for why).
 *
 * @param <S>
 *         The type of the subject.
 * @param <O>
 *         The type of the observed value. See
 *         {@link ObservableUnaryExpression}.
 */
public final class ConditionBuilder<S, O> {

    private static final Description NOT_SET = Phrase.of("<not set>");

    private final Function<? super S, ? extends O> observe;
    private final Predicate<? super O> condition;
    private boolean nullable = false;
    private Description name = Expression.DEFAULT_NAME;
    private Description expected = NOT_SET;
    private @Nullable Description negatedExpected = null;
    private Message<S, O> actual = context -> Description.of(context.observed());
    private @Nullable Message<S, O> hint = null;
    private @Nullable Message<S, O> explanation = null;
    private @Nullable Message<S, O> negatedHint = null;
    private @Nullable Message<S, O> negatedExplanation = null;

    private ConditionBuilder(final Function<? super S, ? extends O> observe, final Predicate<? super O> condition) {
        this.observe = requireNonNull(observe);
        this.condition = requireNonNull(condition);
    }

    /**
     * Creates a builder based on the supplied predicate. This method should be
     * used when observation (caching) is not needed. If observation is needed,
     * the {@link #observing(Function)} method should be used instead.
     *
     * @param condition
     *         The predicate used for evaluating the expression.
     * @param <S>
     *         The type of the subject.
     *
     * @return The builder (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied predicate is {@code null}.
     */
    public static <S> ConditionBuilder<S, S> of(final Predicate<? super S> condition) {
        return new ConditionBuilder<>(Function.identity(), condition);
    }

    /**
     * Creates a builder based on the supplied observation function. This method
     * should be used when observation (caching) is needed. If observation is
     * not needed, the {@link #of(Predicate)} method should be used instead.
     *
     * @param observe
     *         The function used to compute the observed value.
     * @param <S>
     *         The type of the subject.
     * @param <O>
     *         The type of the observed value.
     *
     * @return The observation builder (fluent interface). This observation
     * build will be used to select the condition in which the observed value
     * passes.
     *
     * @throws NullPointerException
     *         The supplied observation function is {@code null}.
     */
    public static <S, O> Observing<S, O> observing(final Function<? super S, ? extends O> observe) {
        return new Observing<>(observe);
    }

    /**
     * Allows the expression to have a null subject.
     *
     * @return The builder (fluent interface).
     */
    public ConditionBuilder<S, O> nullable() {
        this.nullable = true;
        return this;
    }

    /**
     * Sets the name of the expression.
     *
     * @param name
     *         The desired name.
     *
     * @return The builder (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied name is {@code null}.
     */
    public ConditionBuilder<S, O> name(final String name) {
        return name(Phrase.of(name));
    }

    /**
     * Sets the name of the expression.
     * <p>
     * The name is a description, such as a {@link Phrase} created by
     * {@link Names}, whose values are laid out by the formatter.
     *
     * @param name
     *         The desired name.
     *
     * @return The builder (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied name is {@code null}.
     */
    public ConditionBuilder<S, O> name(final Description name) {
        this.name = requireNonNull(name);
        return this;
    }

    /**
     * Sets the expected value as text, such as {@code "> 5"}.
     *
     * @param expected
     *         The expected text.
     *
     * @return The builder (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied text is {@code null}.
     */
    public ConditionBuilder<S, O> expected(final String expected) {

        this.expected = Phrase.of(requireNonNull(expected));

        return this;
    }

    /**
     * Sets the expected value as a description, such as a {@link Description}
     * of a sequence whose elements should be laid out individually.
     *
     * @param expected
     *         The description of the expected value.
     *
     * @return The builder (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied description is {@code null}.
     */
    public ConditionBuilder<S, O> expected(final Description expected) {

        this.expected = requireNonNull(expected);

        return this;
    }

    /**
     * Sets the expected value to a captured value, which is described using
     * {@link Description#of(Object)}.
     *
     * @param expected
     *         The expected value.
     *
     * @return The builder (fluent interface).
     */
    public ConditionBuilder<S, O> expectedValue(final @Nullable Object expected) {

        this.expected = Description.of(expected);

        return this;
    }

    /**
     * Sets the expected value of the negation of the condition as text. If not
     * set, the default of {@link Rationale#negatedExpected()} is used.
     *
     * @param negatedExpected
     *         The negated expected text.
     *
     * @return The builder (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied text is {@code null}.
     */
    public ConditionBuilder<S, O> negatedExpected(final String negatedExpected) {

        this.negatedExpected = Phrase.of(requireNonNull(negatedExpected));

        return this;
    }

    /**
     * Sets the expected value of the negation of the condition as a
     * description. If not set, the default of
     * {@link Rationale#negatedExpected()} is used.
     *
     * @param negatedExpected
     *         The description of the negated expected value.
     *
     * @return The builder (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied description is {@code null}.
     */
    public ConditionBuilder<S, O> negatedExpected(final Description negatedExpected) {

        this.negatedExpected = requireNonNull(negatedExpected);

        return this;
    }

    /**
     * Sets the actual value as text.
     *
     * @param actual
     *         The actual text.
     *
     * @return The builder (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied text is {@code null}.
     */
    public ConditionBuilder<S, O> actual(final String actual) {

        final Description description = Phrase.of(requireNonNull(actual));

        this.actual = context -> description;

        return this;
    }

    /**
     * Sets the actual value as a description computed from the evaluation, such
     * as a {@link Phrase} like {@code "sum = 5"}, where {@code 5} is a value.
     *
     * @param actual
     *         The message that computes the description of the actual value. It
     *         must not return {@code null}.
     *
     * @return The builder (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied message is {@code null}.
     */
    public ConditionBuilder<S, O> actual(final Message<S, O> actual) {

        requireNonNull(actual);

        this.actual = context -> requireNonNull(actual.compute(context));

        return this;
    }

    /**
     * Sets the actual value to a value captured from the evaluation, which is
     * described using {@link Description#of(Object)}. If no actual value is
     * set, the observed value is used.
     *
     * @param actual
     *         The value that computes the actual value from the context of the
     *         evaluation.
     *
     * @return The builder (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied value is {@code null}.
     */
    public ConditionBuilder<S, O> actualValue(final Value<S, O> actual) {

        requireNonNull(actual);

        this.actual = context -> {

            final Object value = actual.compute(context);

            return Description.of(value);
        };

        return this;
    }

    /**
     * Sets the hint that explains why the condition failed.
     *
     * @param hint
     *         The hint.
     *
     * @return The builder (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied hint is {@code null}.
     */
    public ConditionBuilder<S, O> hint(final String hint) {
        return hint(constant(hint));
    }

    /**
     * Sets the hint that explains why the condition failed as a description,
     * such as a {@link Phrase} that contains values known before the
     * evaluation. For example:
     * <pre>{@code
     * final List<String> hobbits = List.of("Frodo", "Sam");
     *
     * ConditionBuilder.<String>of(hobbits::contains)
     *         .hint(Phrase.of("Subject is not one of ").value(hobbits));
     * }</pre>
     *
     * @param hint
     *         The description of the hint.
     *
     * @return The builder (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied description is {@code null}.
     */
    public ConditionBuilder<S, O> hint(final Description hint) {

        requireNonNull(hint);

        return hint(context -> hint);
    }

    /**
     * Sets the hint that explains why the condition failed, computed from the
     * evaluation.
     *
     * @param hint
     *         The message that computes the hint.
     *
     * @return The builder (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied message is {@code null}.
     */
    public ConditionBuilder<S, O> hint(final Message<S, O> hint) {
        this.hint = requireNonNull(hint);
        return this;
    }

    /**
     * Sets the explanation of why the condition passed.
     *
     * @param explanation
     *         The explanation.
     *
     * @return The builder (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied explanation is {@code null}.
     */
    public ConditionBuilder<S, O> explanation(final String explanation) {
        return explanation(constant(explanation));
    }

    /**
     * Sets the explanation of why the condition passed as a description, such
     * as a {@link Phrase} that contains values known before the evaluation.
     *
     * @param explanation
     *         The description of the explanation.
     *
     * @return The builder (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied description is {@code null}.
     */
    public ConditionBuilder<S, O> explanation(final Description explanation) {

        requireNonNull(explanation);

        return explanation(context -> explanation);
    }

    /**
     * Sets the explanation of why the condition passed, computed from the
     * evaluation.
     *
     * @param explanation
     *         The message that computes the explanation.
     *
     * @return The builder (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied message is {@code null}.
     */
    public ConditionBuilder<S, O> explanation(final Message<S, O> explanation) {
        this.explanation = requireNonNull(explanation);
        return this;
    }

    /**
     * Sets the hint that explains why the negation of the condition failed (the
     * condition passed while negated, such as when it is wrapped by a NOT
     * expression). If not set, the explanation is used (see {@link Hints}).
     *
     * @param negatedHint
     *         The negated hint.
     *
     * @return The builder (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied hint is {@code null}.
     */
    public ConditionBuilder<S, O> negatedHint(final String negatedHint) {
        return negatedHint(constant(negatedHint));
    }

    /**
     * Sets the hint that explains why the negation of the condition failed as a
     * description, such as a {@link Phrase} that contains values known before
     * the evaluation. If not set, the explanation is used (see {@link Hints}).
     *
     * @param negatedHint
     *         The description of the negated hint.
     *
     * @return The builder (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied description is {@code null}.
     */
    public ConditionBuilder<S, O> negatedHint(final Description negatedHint) {

        requireNonNull(negatedHint);

        return negatedHint(context -> negatedHint);
    }

    /**
     * Sets the hint that explains why the negation of the condition failed,
     * computed from the evaluation. If not set, the explanation is used (see
     * {@link Hints}).
     *
     * @param negatedHint
     *         The message that computes the negated hint.
     *
     * @return The builder (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied message is {@code null}.
     */
    public ConditionBuilder<S, O> negatedHint(final Message<S, O> negatedHint) {
        this.negatedHint = requireNonNull(negatedHint);
        return this;
    }

    /**
     * Sets the explanation of why the negation of the condition passed (the
     * condition failed while negated). If not set, the hint is used (see
     * {@link Hints}).
     *
     * @param negatedExplanation
     *         The negated explanation.
     *
     * @return The builder (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied explanation is {@code null}.
     */
    public ConditionBuilder<S, O> negatedExplanation(final String negatedExplanation) {
        return negatedExplanation(constant(negatedExplanation));
    }

    /**
     * Sets the explanation of why the negation of the condition passed as a
     * description, such as a {@link Phrase} that contains values known before
     * the evaluation. If not set, the hint is used (see {@link Hints}).
     *
     * @param negatedExplanation
     *         The description of the negated explanation.
     *
     * @return The builder (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied description is {@code null}.
     */
    public ConditionBuilder<S, O> negatedExplanation(final Description negatedExplanation) {

        requireNonNull(negatedExplanation);

        return negatedExplanation(context -> negatedExplanation);
    }

    /**
     * Sets the explanation of why the negation of the condition passed,
     * computed from the evaluation. If not set, the hint is used (see
     * {@link Hints}).
     *
     * @param negatedExplanation
     *         The message that computes the negated explanation.
     *
     * @return The builder (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied message is {@code null}.
     */
    public ConditionBuilder<S, O> negatedExplanation(final Message<S, O> negatedExplanation) {
        this.negatedExplanation = requireNonNull(negatedExplanation);
        return this;
    }

    /**
     * Creates the condition based on the current state of the builder.
     *
     * @return The built condition.
     */
    public Condition<S> build() {

        final Description name = this.name;
        final Description expected = this.expected;
        final Message<S, O> actual = this.actual;
        final Observation<S, O> observation = new Observation<>(nullable, observe, condition);
        final Hints<S, O> hints = new Hints<>(
                hint,
                explanation,
                negatedHint != null ? negatedHint : explanation,
                negatedExplanation != null ? negatedExplanation : hint
        );
        final RationaleTemplate<S, O> rationale = new RationaleTemplate<>(
                expected,
                negatedExpected,
                context -> new Comparison(expected, actual.compute(context)),
                hints
        );

        return subject -> new ObservableUnaryExpression<>(name, subject, observation, rationale, false);
    }

    private static <S, O> Message<S, O> constant(final String text) {

        final Phrase phrase = Phrase.of(text);

        return context -> phrase;
    }

    /**
     * Builder interface used to configure how the observed value should be
     * interpreted. Particularly, when the observed value is considered passed
     * (true).
     *
     * @param observe
     *         The observation function.
     * @param <S>
     *         The type of the subject.
     * @param <O>
     *         The type of the observed value.
     */
    public record Observing<S, O>(Function<? super S, ? extends O> observe) {

        /**
         * Creates a new observation builder.
         *
         * @param observe
         *         The observation function.
         *
         * @throws NullPointerException
         *         The supplied observation function is {@code null}.
         */
        public Observing {
            requireNonNull(observe);
        }

        /**
         * Defines when the observed value is considered passed (true).
         *
         * @param condition
         *         The predicate when the observed value is considered passed.
         *
         * @return A builder interface (fluent interface).
         *
         * @throws NullPointerException
         *         The supplied predicate is {@code null}.
         */
        public ConditionBuilder<S, O> passesIf(final Predicate<? super O> condition) {
            return new ConditionBuilder<>(observe, condition);
        }
    }
}
