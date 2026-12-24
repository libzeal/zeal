package io.github.libzeal.zeal.logic.unary;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.evaluation.Rationale;
import io.github.libzeal.zeal.logic.evaluation.SimpleRationale;
import io.github.libzeal.zeal.logic.evaluation.TerminalEvaluation;
import io.github.libzeal.zeal.logic.util.StopWatch;
import org.jspecify.annotations.Nullable;

import java.time.Duration;
import java.util.function.Function;
import java.util.function.Predicate;

import static java.util.Objects.requireNonNull;

/**
 * An expression that caches an observed value to use during evaluation. The
 * observed value is the value computed during the evaluation of the expression.
 * Some evaluations can be expensive (such as finding which values are present
 * in a collection) and this caching allows for other parts of the rationale,
 * such as the actual value or hint, to reuse the computed value.
 * <p>
 * For example, when computing if two values are present in a collection, the
 * observed value may be the desired elements that were found in the collection.
 * This allows the hint to reuse this computed value to determine which values
 * were not found (by subtracting the found values from the desired values).
 * <p>
 * The condition is then used to inspect the observed value and determine when
 * the check passes. For example, if the observed value in the previous example
 * contained both of the desired values, then the check passes.
 * <p>
 * An expression can be negated (see {@link #negated(Description)}), in which
 * case it evaluates to true when its check fails, and its rationale is swapped
 * with the rationale of its negation (see {@link Rationale#negatedExpected()}
 * and {@link Rationale#negatedHint()}). A {@code null} subject always fails a
 * non-nullable expression, whether or not it is negated.
 *
 * @param name
 *         The name of the expression.
 * @param subject
 *         The subject of the expression.
 * @param observation
 *         The observation used to check the subject.
 * @param rationale
 *         The template used to create the rationale of the expression.
 * @param negated
 *         A flag denoting if the expression is negated.
 * @param <S>
 *         The type of the subject.
 * @param <O>
 *         The type of the observed output. In most cases, the observed output
 *         is the result of the computation performed during evaluation. For
 *         example, if an evaluation computes whether a one or more values is
 *         found in a collection, the observed value may be the values that are
 *         found. This ensures that the evaluation is only performed once. This
 *         observed value is then cached and can be leveraged by the actual
 *         value and hints without recomputing the observed value. In practice,
 *         this value can be thought of as a cached value.
 *
 * @author Justin Albano
 */
public record ObservableUnaryExpression<S, O>(
        Description name,
        @Nullable S subject,
        Observation<S, O> observation,
        RationaleTemplate<S, O> rationale,
        boolean negated
) implements TerminalUnaryExpression<S> {

    /**
     * Creates a new expression.
     *
     * @param name
     *         The name of the expression.
     * @param subject
     *         The subject of the expression.
     * @param observation
     *         The observation used to check the subject.
     * @param rationale
     *         The template used to create the rationale of the expression.
     * @param negated
     *         A flag denoting if the expression is negated.
     *
     * @throws NullPointerException
     *         The supplied name, observation, or rationale template are
     *         {@code null}.
     */
    public ObservableUnaryExpression {
        requireNonNull(name);
        requireNonNull(observation);
        requireNonNull(rationale);
    }

    /**
     * Creates the negation of this expression, which evaluates to true when the
     * check of this expression fails. The negated expected value and negated
     * hint is used as the expected value and hint of the negation,
     * respectively. The actual value of the negation is unchanged, since
     * negating does not change what was observed.
     *
     * @param name
     *         The name of the negation.
     *
     * @return The negation of this expression.
     *
     * @throws NullPointerException
     *         The supplied name is {@code null}.
     */
    @Override
    public ObservableUnaryExpression<S, O> negated(final Description name) {
        return new ObservableUnaryExpression<>(name, subject, observation, rationale, !negated);
    }

    @Override
    public TerminalEvaluation evaluate() {

        final StopWatch stopWatch = StopWatch.started();

        if (subject == null && !observation.nullable()) {
            return result(false, rationale.unobserved(), stopWatch.stop());
        }

        final O observed = observation.observe(subject);
        final boolean passed = observation.condition().test(observed);
        final Duration elapsedTime = stopWatch.stop();

        return result(passed != negated, rationale.render(new Context<>(subject, observed, passed)), elapsedTime);
    }

    private TerminalEvaluation result(final boolean result, final Rationale rationale, final Duration elapsedTime) {
        return new TerminalEvaluation(result, name, orient(rationale), elapsedTime);
    }

    private Rationale orient(final Rationale rationale) {

        if (!negated) {
            return rationale;
        }

        return new SimpleRationale(
                rationale.negatedExpected(),
                rationale.expected(),
                rationale.actual(),
                rationale.negatedHint().orElse(null),
                rationale.hint().orElse(null)
        );
    }

    /**
     * The observation used to check the subject of an expression.
     *
     * @param nullable
     *         A flag denoting if the subject can be {@code null}. A
     *         {@code null} subject always fails a non-nullable expression
     *         without being observed.
     * @param observe
     *         The function that computes the observed (cached) value from the
     *         subject.
     * @param condition
     *         The predicate used to determine when the check passes, based on
     *         the observed value.
     * @param <S>
     *         The type of the subject.
     * @param <O>
     *         The type of the observed value.
     */
    public record Observation<S, O>(
            boolean nullable,
            Function<? super S, ? extends O> observe,
            Predicate<? super O> condition
    ) {

        /**
         * Creates a new observation.
         *
         * @param nullable
         *         A flag denoting if the subject can be {@code null}. A
         *         {@code null} subject always fails a non-nullable expression
         *         without being observed.
         * @param observe
         *         The function that computes the observed (cached) value from
         *         the subject.
         * @param condition
         *         The predicate used to determine when the check passes, based
         *         on the observed value.
         *
         * @throws NullPointerException
         *         The supplied observation function or condition are
         *         {@code null}.
         */
        public Observation {
            requireNonNull(observe);
            requireNonNull(condition);
        }

        @SuppressWarnings("NullAway")
        private O observe(final @Nullable S subject) {
            // The subject is only null here when the observation is nullable,
            // and  nullable observations use functions that accept null
            return observe.apply(subject);
        }
    }

    /**
     * The template used to create the rationale of an expression from the
     * context of its evaluation.
     *
     * @param expected
     *         The description of the expected value when the subject is
     *         {@code null} and is not observed.
     * @param negatedExpected
     *         The optional description of the expected value of the negation of
     *         the expression. If {@code null}, the default of
     *         {@link Rationale#negatedExpected()} is used.
     * @param values
     *         A function that describes the expected and actual values when the
     *         subject is observed.
     * @param hints
     *         The hints of the expression.
     * @param <S>
     *         The type of the subject.
     * @param <O>
     *         The type of the observed value.
     */
    public record RationaleTemplate<S, O>(
            Description expected,
            @Nullable Description negatedExpected,
            Function<Context<S, O>, Comparison> values,
            Hints<S, O> hints
    ) {

        /**
         * Creates a new template.
         *
         * @param expected
         *         The description of the expected value when the subject is
         *         {@code null} and is not observed.
         * @param negatedExpected
         *         An optional function that describes the expected value of the
         *         negation of the expression. If {@code null}, the default of
         *         {@link Rationale#negatedExpected()} is used.
         * @param values
         *         A function that describes the expected and actual values when
         *         the subject is observed.
         * @param hints
         *         The hints of the expression.
         *
         * @throws NullPointerException
         *         The supplied expected value, values function, or hints are
         *         {@code null}.
         */
        public RationaleTemplate {
            requireNonNull(expected);
            requireNonNull(values);
            requireNonNull(hints);
        }

        private Rationale render(final Context<S, O> context) {

            final Comparison comparison = values.apply(context);

            return hints.rationale(comparison.expected(), negatedExpected, comparison.actual(), context);
        }

        private Rationale unobserved() {
            // A null subject is never observed by a non-nullable expression, so
            // there is no actual value or hint
            return new SimpleRationale(
                    expected,
                    negatedExpected,
                    Description.of(null),
                    null,
                    null
            );
        }
    }

    /**
     * The expected and actual values of an evaluation, which are described
     * together so that each description can depend on both values.
     *
     * @param expected
     *         The description of the expected value.
     * @param actual
     *         The description of the actual value.
     */
    public record Comparison(Description expected, Description actual) {

        /**
         * Creates a new comparison.
         *
         * @param expected
         *         The description of the expected value.
         * @param actual
         *         The description of the actual value.
         *
         * @throws NullPointerException
         *         Either of the supplied descriptions is {@code null}.
         */
        public Comparison {
            requireNonNull(expected);
            requireNonNull(actual);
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
     * A description, such as a hint, that is computed from the context of an
     * evaluation, which contains the subject, the observed value, and whether
     * the check passed. It is commonly a {@link Description.Phrase}.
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
        Description compute(Context<S, O> context);
    }

    /**
     * A value, such as the actual value of a rationale, that is computed from
     * the context of an evaluation. Unlike a {@link Message}, which computes a
     * description, a value is described automatically using
     * {@link Description#of(Object)}.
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

    /**
     * The hints of an expression, which explain the result of an evaluation.
     *
     * <h2>Checks, negations, and outcomes</h2>
     * An expression performs a <em>check</em> on its subject, such as whether a
     * list includes all the desired elements. The expression can also be
     * <em>negated</em> (see
     * {@link ObservableUnaryExpression#negated(Description)}), in which case it
     * is true when the check fails. For example, the negation of
     * {@code includesAll[a, b]} is {@code excludesAny[a, b]}: the list is
     * missing at least one desired element exactly when it does not include all
     * of them.
     * <p>
     * The <em>outcome</em> of an evaluation is whether the check itself passed
     * (see {@link Context#passed()}). The outcome is not affected by negation:
     * the check is performed the same way, on the same subject, whether or not
     * the expression is negated. Negation only changes how the outcome is
     * interpreted:
     * <pre>
     * Outcome of check   Expression (not negated)   Expression (negated)
     * passed             true                       false
     * failed             false                      true
     * </pre>
     *
     * <h2>The four hints</h2>
     * Each hint explains one combination of an outcome and whether the
     * expression is negated:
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
     * rationale of the evaluation contains both hints of that row: the hint of
     * the expression and the hint of its negation (see {@link Rationale#hint()}
     * and {@link Rationale#negatedHint()}). The formatter then shows the hint
     * that matches whether the expression was negated where it was used.
     *
     * <h2>The logical relationship</h2>
     * Both hints in a row explain the same outcome of the same check on the same
     * subject. The only difference is whether that outcome made the expression
     * true or false. Therefore, the fact that explains one also explains the
     * other:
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
     * <h2>Stating facts</h2>
     * The relationship only holds if hints state facts about the outcome (what
     * was observed), rather than what should have happened (what was desired).
     * A fact is true regardless of what was desired, but what was desired is
     * reversed by negation:
     * <pre>
     * Fact:       CLOSED is not one of [OPEN, PENDING]      (explains both oneOf and notOneOf)
     * Desire:     CLOSED should be one of [OPEN, PENDING]   (only explains oneOf)
     * </pre>
     * When hints state facts, the hints of the negation are the same as the
     * hints of the check, so {@code negatedHint} defaults to {@code explanation},
     * and {@code negatedExplanation} defaults to {@code hint} (see
     * {@link ConditionBuilder}). The negated hints only need to be set when the
     * negation should be worded differently, such as to describe the fact from
     * the point of view of the negation.
     *
     * @param hint
     *         Explains why the check failed.
     * @param explanation
     *         Explains why the check passed.
     * @param negatedHint
     *         Explains why the negation failed (the check passed). Explains the
     *         same fact as the explanation.
     * @param negatedExplanation
     *         Explains why the negation passed (the check failed). Explains the
     *         same fact as the hint.
     * @param <S>
     *         The type of the subject.
     * @param <O>
     *         The type of the observed value.
     */
    public record Hints<S, O>(
            @Nullable Message<S, O> hint,
            @Nullable Message<S, O> explanation,
            @Nullable Message<S, O> negatedHint,
            @Nullable Message<S, O> negatedExplanation
    ) {

        /**
         * Creates an empty set of hints.
         *
         * @param <S>
         *         The type of the subject.
         * @param <O>
         *         The type of the observed value.
         *
         * @return Hints where no hint is set.
         */
        public static <S, O> Hints<S, O> none() {
            return new Hints<>(null, null, null, null);
        }

        /**
         * Computes the hint for the outcome in the supplied context: the
         * explanation if the check passed, or the hint if it failed.
         *
         * @param context
         *         The context of the evaluation.
         *
         * @return The computed hint, or {@code null} if no hint is set for the
         * outcome.
         */
        public @Nullable Description forOutcome(final Context<S, O> context) {
            return compute(context.passed() ? explanation : hint, context);
        }

        /**
         * Computes the hint of the negation for the outcome in the supplied
         * context: the negated hint if the check passed (so the negation
         * failed), or the negated explanation if it failed (so the negation
         * passed).
         *
         * @param context
         *         The context of the evaluation.
         *
         * @return The computed hint, or {@code null} if no hint is set for the
         * outcome.
         */
        public @Nullable Description negatedForOutcome(final Context<S, O> context) {
            return compute(context.passed() ? negatedHint : negatedExplanation, context);
        }

        /**
         * Creates the rationale for the outcome in the supplied context, with
         * the hints computed from that context.
         *
         * @param expected
         *         The expected value.
         * @param negatedExpected
         *         The expected value of the negation, or {@code null} if it is
         *         not set.
         * @param actual
         *         The actual value.
         * @param context
         *         The context of the evaluation.
         *
         * @return The rationale.
         */
        Rationale rationale(
                final Description expected,
                final @Nullable Description negatedExpected,
                final Description actual,
                final Context<S, O> context
        ) {

            // The hint and its negated counterpart are commonly the same
            // message, which is then only computed once
            final Description forOutcome = forOutcome(context);
            final boolean isShared = context.passed() ? explanation == negatedHint : hint == negatedExplanation;

            return new SimpleRationale(
                    expected,
                    negatedExpected,
                    actual,
                    forOutcome,
                    isShared ? forOutcome : negatedForOutcome(context)
            );
        }

        /**
         * Creates the hints of the negation, which swaps each hint with its
         * negated counterpart.
         *
         * @return The hints of the negation.
         */
        public Hints<S, O> negated() {
            return new Hints<>(negatedHint, negatedExplanation, hint, explanation);
        }

        private static <S, O> @Nullable Description compute(
                final @Nullable Message<S, O> message,
                final Context<S, O> context
        ) {
            return message == null ? null : message.compute(context);
        }
    }
}
