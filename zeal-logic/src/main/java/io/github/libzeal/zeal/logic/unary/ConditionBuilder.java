package io.github.libzeal.zeal.logic.unary;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import io.github.libzeal.zeal.logic.describe.Names;
import io.github.libzeal.zeal.logic.evaluation.Rationale;
import io.github.libzeal.zeal.logic.unary.ObservableUnaryExpression.Comparison;
import io.github.libzeal.zeal.logic.unary.ObservableUnaryExpression.Hints;
import io.github.libzeal.zeal.logic.unary.ObservableUnaryExpression.Observation;
import io.github.libzeal.zeal.logic.unary.ObservableUnaryExpression.RationaleTemplate;
import org.jspecify.annotations.Nullable;

import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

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
 *     described by the builder (see {@link Statement}).
 *     </li>
 * </ul>
 * Text that contains values, such as a hint that lists the missing elements of a
 * collection, is supplied as a {@link Statement}, which keeps the values as
 * values so that they can be captured once the result is known, and then laid
 * out and shortened by the formatter. If the text depends on the evaluation, it
 * is supplied as a {@link Message}, while a value that depends on the evaluation
 * is supplied as a {@link Value}.
 * <p>
 * If the check fails, but the expected and actual values look the same, the
 * types that differ are added to the values, such as {@code 1 (Long)} and
 * {@code 1 (Integer)}.
 * <p>
 * Hints should state facts (such as {@code "3 is not one of [1, 2]"}) rather
 * than what should happen (such as {@code "3 should be one of [1, 2]"}). The
 * negated hint then defaults to the explanation, and the negated explanation
 * defaults to the hint, so only the hint and explanation are commonly needed.
 * The following sections explain why.
 *
 * <h2>Checks, Negations, and Outcomes</h2>
 * A condition performs a <em>check</em> on its subject, such as whether a list
 * includes all the desired elements. The expression can also be
 * <em>negated</em> (see {@link Condition#negated(Description)}), in which case
 * it is true when the check fails. For example, the negation of
 * {@code includesAll[a, b]} is {@code excludesAny[a, b]}: the list is missing
 * at least one desired element exactly when it does not include all of them.
 * <p>
 * The <em>outcome</em> of an evaluation is whether the check itself passed (see
 * {@link Context#passed()}). The outcome is not affected by negation: the check
 * is performed the same way, on the same subject, whether or not the expression
 * is negated. Negation only changes how the outcome is interpreted:
 * <pre>
 * Outcome of check   Expression (not negated)   Expression (negated)
 * passed             true                       false
 * failed             false                      true
 * </pre>
 *
 * <h2>The Four Hints</h2>
 * Each hint explains one combination of an outcome and whether the expression
 * is negated:
 * <pre>
 * Outcome of check   Expression (not negated)   Expression (negated)
 * passed             explanation                negatedHint
 * failed             hint                       negatedExplanation
 * </pre>
 * <ul>
 *     <li>{@code hint}: why the check failed</li>
 *     <li>{@code explanation}: why the check passed</li>
 *     <li>{@code negatedHint}: why the negation failed (the check passed)</li>
 *     <li>{@code negatedExplanation}: why the negation passed (the check
 *     failed)</li>
 * </ul>
 * Since an evaluation has a single outcome, only one row applies to it. The
 * rationale of the evaluation contains both hints of that row: the hint of the
 * expression and the hint of its negation (see {@link Rationale#hint()} and
 * {@link Rationale#negatedHint()}). The formatter then shows the hint that
 * matches whether the expression was negated where it was used.
 *
 * <h2>The Logical Relationship</h2>
 * Both hints in a row explain the same outcome of the same check on the same
 * subject. The only difference is whether that outcome made the expression true
 * or false. Therefore, the fact that explains one also explains the other:
 * <ul>
 *     <li>If the check passed, the fact that explains why it passed also
 *     explains why its negation failed: {@code explanation} and
 *     {@code negatedHint} explain the same fact.</li>
 *     <li>If the check failed, the fact that explains why it failed also
 *     explains why its negation passed: {@code hint} and
 *     {@code negatedExplanation} explain the same fact.</li>
 * </ul>
 * For example, if the list {@code [a, c]} is checked for {@code [a, b]}, the
 * check fails, and both hints of the row state the same fact:
 * <pre>
 * includesAll[a, b]   false   hint:               The following desired elements were not found: [b]
 * excludesAny[a, b]   true    negatedExplanation: The following desired elements were not found: [b]
 * </pre>
 *
 * <h2>Standard Wording</h2>
 * The relationship only holds if hints state facts about the outcome (what was
 * observed), rather than what should have happened (what was desired). A fact
 * is true regardless of what was desired, but what was desired is reversed by
 * negation:
 * <pre>
 * Fact:       CLOSED is not one of [OPEN, PENDING]      (explains both oneOf and notOneOf)
 * Desire:     CLOSED should be one of [OPEN, PENDING]   (only explains oneOf)
 * </pre>
 * When hints state facts, the hints of the negation are the same as the hints
 * of the check, so {@code negatedHint} defaults to {@code explanation}, and
 * {@code negatedExplanation} defaults to {@code hint}. The negated hints only
 * need to be set when the negation should be worded differently, such as to
 * describe the fact from the point of view of the negation.
 *
 * @param <S>
 *         The type of the subject.
 * @param <O>
 *         The type of the observed value, which is computed once and shared by
 *         the check, the actual value, and the hints (see
 *         {@link #observing(Function)}).
 */
public final class ConditionBuilder<S, O> {

    private static final Statement NOT_SET = Statement.of("<not set>");

    private final Function<? super S, ? extends O> observe;
    private final Predicate<? super O> condition;
    private boolean nullable = false;
    private Description name = Expression.DEFAULT_NAME;
    private Statement expected = NOT_SET;
    private @Nullable BiFunction<Description, Capture, Description> negatedExpected = null;
    private Message<S, O> actual = context -> Statement.ofValue(context.observed());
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

        return expected(Statement.of(expected));
    }

    /**
     * Sets the expected value as a statement that contains values, such as
     * {@code "sum = 5"}, where {@code 5} is a value.
     *
     * @param expected
     *         The statement of the expected value.
     *
     * @return The builder (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied statement is {@code null}.
     */
    public ConditionBuilder<S, O> expected(final Statement expected) {

        this.expected = requireNonNull(expected);

        return this;
    }

    /**
     * Sets the expected value to a captured value, which is described when the
     * condition is evaluated (see {@link Statement#ofValue(Object)}).
     *
     * @param expected
     *         The expected value.
     *
     * @return The builder (fluent interface).
     */
    public ConditionBuilder<S, O> expectedValue(final @Nullable Object expected) {
        return expected(Statement.ofValue(expected));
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

        return negatedExpected(Statement.of(negatedExpected));
    }

    /**
     * Sets the expected value of the negation of the condition as a statement
     * that contains values. If not set, the default of
     * {@link Rationale#negatedExpected()} is used.
     *
     * @param negatedExpected
     *         The statement of the negated expected value.
     *
     * @return The builder (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied statement is {@code null}.
     */
    public ConditionBuilder<S, O> negatedExpected(final Statement negatedExpected) {

        requireNonNull(negatedExpected);

        this.negatedExpected = (expected, capture) -> negatedExpected.describe(capture);

        return this;
    }

    /**
     * Sets the expected value of the negation of the condition to a description
     * created from the description of the expected value, so that the expected
     * value is only captured once.
     *
     * @param negatedExpected
     *         The function that creates the description of the negated expected
     *         value.
     *
     * @return The builder (fluent interface).
     */
    ConditionBuilder<S, O> negatedExpectedFrom(final UnaryOperator<Description> negatedExpected) {

        this.negatedExpected = (expected, capture) -> negatedExpected.apply(expected);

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

        return actual(constant(actual));
    }

    /**
     * Sets the actual value as a statement computed from the evaluation, such
     * as {@code "sum = 5"}, where {@code 5} is a value.
     *
     * @param actual
     *         The message that computes the statement of the actual value. It
     *         must not return {@code null}.
     *
     * @return The builder (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied message is {@code null}.
     */
    public ConditionBuilder<S, O> actual(final Message<S, O> actual) {

        this.actual = requireNonNull(actual);

        return this;
    }

    /**
     * Sets the actual value to a value captured from the evaluation (see
     * {@link Statement#ofValue(Object)}). If no actual value is set, the
     * observed value is used.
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

        return actual(context -> Statement.ofValue(actual.compute(context)));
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
     * Sets the hint that explains why the condition failed as a statement that
     * contains values known before the evaluation. For example:
     * <pre>{@code
     * final List<String> hobbits = List.of("Frodo", "Sam");
     *
     * ConditionBuilder.<String>of(hobbits::contains)
     *         .hint(Statement.of("Subject is not one of ").value(hobbits));
     * }</pre>
     *
     * @param hint
     *         The statement of the hint.
     *
     * @return The builder (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied statement is {@code null}.
     */
    public ConditionBuilder<S, O> hint(final Statement hint) {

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
     * Sets the explanation of why the condition passed as a statement that
     * contains values known before the evaluation.
     *
     * @param explanation
     *         The statement of the explanation.
     *
     * @return The builder (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied statement is {@code null}.
     */
    public ConditionBuilder<S, O> explanation(final Statement explanation) {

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
     * expression). If not set, the explanation is used.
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
     * statement that contains values known before the evaluation. If not set,
     * the explanation is used.
     *
     * @param negatedHint
     *         The statement of the negated hint.
     *
     * @return The builder (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied statement is {@code null}.
     */
    public ConditionBuilder<S, O> negatedHint(final Statement negatedHint) {

        requireNonNull(negatedHint);

        return negatedHint(context -> negatedHint);
    }

    /**
     * Sets the hint that explains why the negation of the condition failed,
     * computed from the evaluation. If not set, the explanation is used.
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
     * condition failed while negated). If not set, the hint is used.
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
     * statement that contains values known before the evaluation. If not set,
     * the hint is used.
     *
     * @param negatedExplanation
     *         The statement of the negated explanation.
     *
     * @return The builder (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied statement is {@code null}.
     */
    public ConditionBuilder<S, O> negatedExplanation(final Statement negatedExplanation) {

        requireNonNull(negatedExplanation);

        return negatedExplanation(context -> negatedExplanation);
    }

    /**
     * Sets the explanation of why the negation of the condition passed,
     * computed from the evaluation. If not set, the hint is used.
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
        final Statement expected = this.expected;
        final Message<S, O> actual = this.actual;
        final Observation<S, O> observation = new Observation<>(nullable, observe, condition);
        final RationaleTemplate<S, O> rationale = rationale(expected, actual);

        return subject -> new ObservableUnaryExpression<>(name, subject, observation, rationale, false);
    }

    private RationaleTemplate<S, O> rationale(final Statement expected, final Message<S, O> actual) {

        final Hints<S, O> hints = new Hints<>(
                hint,
                explanation,
                negatedHint != null ? negatedHint : explanation,
                negatedExplanation != null ? negatedExplanation : hint
        );

        return new RationaleTemplate<>(
                expected::describe,
                negatedExpected,
                (context, capture) -> compare(expected, actual.compute(context), context, capture),
                hints
        );
    }

    private static Comparison compare(
            final Statement expected,
            final Statement actual,
            final Context<?, ?> context,
            final Capture capture
    ) {

        final Comparison comparison = new Comparison(expected.describe(capture), actual.describe(capture));

        // A reported mismatch is confusing if both values look the same, such
        // as 1 and 1L, so the types that differ are included
        if (!context.passed() && capture == Capture.FULL && comparison.looksTheSame()) {
            return new Comparison(
                    expected.withTypesUnlike(actual).describe(capture),
                    actual.withTypesUnlike(expected).describe(capture)
            );
        }

        return comparison;
    }

    private static <S, O> Message<S, O> constant(final String text) {

        final Statement statement = Statement.of(text);

        return context -> statement;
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

    /**
     * The context used when computing messages, such as hints.
     *
     * @param subject
     *         The subject.
     * @param observed
     *         The observed value.
     * @param passed
     *         A flag denoting if the check of the expression passed. This is
     *         the outcome of the check itself, which is unaffected by negating
     *         the expression.
     * @param <S>
     *         The type of the subject.
     * @param <O>
     *         The type of the observed value.
     */
    public record Context<S, O>(
            @Nullable S subject, O observed, boolean passed
    ) {
    }

    /**
     * A statement, such as a hint, that is computed from the context of an
     * evaluation, which contains the subject, the observed value, and whether
     * the check passed.
     *
     * @param <S>
     *         The type of the subject.
     * @param <O>
     *         The type of the observed value.
     */
    @FunctionalInterface
    public interface Message<S, O> {

        /**
         * Computes the message based on the supplied context.
         *
         * @param context
         *         The context to use when computing the message.
         *
         * @return The computed message.
         */
        Statement compute(Context<S, O> context);
    }

    /**
     * A value, such as the actual value of a rationale, that is computed from
     * the context of an evaluation. Unlike a {@link Message}, which computes a
     * statement, a value is described automatically (see
     * {@link #actualValue(Value)}).
     *
     * @param <S>
     *         The type of the subject.
     * @param <O>
     *         The type of the observed value.
     */
    @FunctionalInterface
    public interface Value<S, O> {

        /**
         * Computes the value based on the supplied context.
         *
         * @param context
         *         The context to use when computing the value.
         *
         * @return The computed value (which may be {@code null}).
         */
        @Nullable Object compute(Context<S, O> context);
    }
}
