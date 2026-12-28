package io.github.libzeal.zeal.logic.unary;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;
import io.github.libzeal.zeal.logic.evaluation.Rationale;
import io.github.libzeal.zeal.logic.evaluation.SimpleRationale;
import io.github.libzeal.zeal.logic.evaluation.TerminalEvaluation;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder.Context;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder.Message;
import io.github.libzeal.zeal.logic.util.StopWatch;
import org.jspecify.annotations.Nullable;

import java.time.Duration;
import java.util.function.BiFunction;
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
record ObservableUnaryExpression<S, O>(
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
    ObservableUnaryExpression {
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
    public TerminalEvaluation evaluate(final EvaluationConfiguration configuration) {

        final StopWatch stopWatch = StopWatch.started(configuration);

        if (subject == null && !observation.nullable()) {
            return result(false, rationale.unobserved(), stopWatch.stop().orElse(null));
        }

        final O observed = observation.observe(subject);
        final boolean passed = observation.condition().test(observed);
        final @Nullable Duration elapsedTime = stopWatch.stop().orElse(null);

        final boolean result = passed != negated;
        final Context<S, O> context = new Context<>(subject, observed, passed);

        return result(result, rationale.render(context, Capture.forResult(result)), elapsedTime);
    }

    private TerminalEvaluation result(final boolean result, final Rationale rationale, final @Nullable Duration elapsedTime) {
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
    record Observation<S, O>(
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
        Observation {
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
     *         A function that describes the expected value when the subject is
     *         {@code null} and is not observed.
     * @param negatedExpected
     *         An optional function that describes the expected value of the
     *         negation of the expression from the description of the expected
     *         value. If {@code null}, the default of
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
    record RationaleTemplate<S, O>(
            Function<Capture, Description> expected,
            @Nullable BiFunction<Description, Capture, Description> negatedExpected,
            BiFunction<Context<S, O>, Capture, Comparison> values,
            Hints<S, O> hints
    ) {

        /**
         * Creates a new template.
         *
         * @param expected
         *         A function that describes the expected value when the subject
         *         is {@code null} and is not observed.
         * @param negatedExpected
         *         An optional function that describes the expected value of the
         *         negation of the expression from the description of the
         *         expected value. If {@code null}, the default of
         *         {@link Rationale#negatedExpected()} is used.
         * @param values
         *         A function that describes the expected and actual values when
         *         the subject is observed.
         * @param hints
         *         The hints of the expression.
         *
         * @throws NullPointerException
         *         The supplied expected function, values function, or hints are
         *         {@code null}.
         */
        RationaleTemplate {
            requireNonNull(expected);
            requireNonNull(values);
            requireNonNull(hints);
        }

        private Rationale render(final Context<S, O> context, final Capture capture) {

            final Comparison comparison = values.apply(context, capture);
            final Description expected = comparison.expected();

            return hints.rationale(expected, negate(expected, capture), comparison.actual(), context, capture);
        }

        private Rationale unobserved() {

            // A null subject is never observed by a non-nullable expression, so
            // there is no actual value or hint
            final Description expected = this.expected.apply(Capture.FULL);

            return new SimpleRationale(
                    expected,
                    negate(expected, Capture.FULL),
                    Description.of(null),
                    null,
                    null
            );
        }

        private @Nullable Description negate(final Description expected, final Capture capture) {
            return negatedExpected == null ? null : negatedExpected.apply(expected, capture);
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
    record Comparison(Description expected, Description actual) {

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
        Comparison {
            requireNonNull(expected);
            requireNonNull(actual);
        }

        /**
         * Checks if both values have the same plain-text form.
         *
         * @return True if the values look the same; false otherwise.
         */
        boolean looksTheSame() {
            return expected.text().equals(actual.text());
        }
    }

    /**
     * The hints of an expression, which explain the result of an evaluation
     * (see {@link ConditionBuilder} for how the four hints are related).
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
    record Hints<S, O>(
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
        static <S, O> Hints<S, O> none() {
            return new Hints<>(null, null, null, null);
        }

        /**
         * Computes the hint for the outcome in the supplied context: the
         * explanation if the check passed, or the hint if it failed.
         *
         * @param context
         *         The context of the evaluation.
         * @param capture
         *         How much of the values in the hint to capture.
         *
         * @return The computed hint, or {@code null} if no hint is set for the
         * outcome.
         */
        @Nullable Description forOutcome(final Context<S, O> context, final Capture capture) {
            return describe(context.passed() ? explanation : hint, context, capture);
        }

        /**
         * Computes the hint of the negation for the outcome in the supplied
         * context: the negated hint if the check passed (so the negation
         * failed), or the negated explanation if it failed (so the negation
         * passed).
         *
         * @param context
         *         The context of the evaluation.
         * @param capture
         *         How much of the values in the hint to capture.
         *
         * @return The computed hint, or {@code null} if no hint is set for the
         * outcome.
         */
        @Nullable Description negatedForOutcome(final Context<S, O> context, final Capture capture) {
            return describe(context.passed() ? negatedHint : negatedExplanation, context, capture);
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
         * @param capture
         *         How much of the values in the hints to capture.
         *
         * @return The rationale.
         */
        Rationale rationale(
                final Description expected,
                final @Nullable Description negatedExpected,
                final Description actual,
                final Context<S, O> context,
                final Capture capture
        ) {

            // The hint and its negated counterpart are commonly the same
            // message, which is then only computed once
            final Description forOutcome = forOutcome(context, capture);
            final boolean isShared = context.passed() ? explanation == negatedHint : hint == negatedExplanation;

            return new SimpleRationale(
                    expected,
                    negatedExpected,
                    actual,
                    forOutcome,
                    isShared ? forOutcome : negatedForOutcome(context, capture)
            );
        }

        /**
         * Creates the hints of the negation, which swaps each hint with its
         * negated counterpart.
         *
         * @return The hints of the negation.
         */
        Hints<S, O> negated() {
            return new Hints<>(negatedHint, negatedExplanation, hint, explanation);
        }

        private static <S, O> @Nullable Description describe(
                final @Nullable Message<S, O> message,
                final Context<S, O> context,
                final Capture capture
        ) {
            return message == null ? null : message.compute(context).describe(capture);
        }
    }
}
