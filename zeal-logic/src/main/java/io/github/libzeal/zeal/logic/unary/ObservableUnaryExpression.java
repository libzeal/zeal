package io.github.libzeal.zeal.logic.unary;

import io.github.libzeal.zeal.logic.describe.ValueDescriber;
import io.github.libzeal.zeal.logic.evaluation.Description;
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
 * An expression can be negated (see {@link #negated(String)}), in which case it
 * evaluates to true when its check fails, and its rationale is swapped with the
 * rationale of its negation (see {@link Rationale#negatedExpected()} and
 * {@link Rationale#negatedHint()}). A {@code null} subject always fails a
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
        String name,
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
    public ObservableUnaryExpression<S, O> negated(final String name) {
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
     *         The description of the expected value.
     * @param negatedExpected
     *         The optional description of the expected value of the negation of
     *         the expression. If {@code null}, the default of
     *         {@link Rationale#negatedExpected()} is used.
     * @param actual
     *         A function that describes the actual value.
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
            Function<Context<S, O>, Description> actual,
            Hints<S, O> hints
    ) {

        /**
         * Creates a new template.
         *
         * @param expected
         *         A function that describes the expected value.
         * @param negatedExpected
         *         An optional function that describes the expected value of the
         *         negation of the expression. If {@code null}, the default of
         *         {@link Rationale#negatedExpected()} is used.
         * @param actual
         *         A function that describes the actual value.
         * @param hints
         *         The hints of the expression.
         *
         * @throws NullPointerException
         *         The supplied expected value, actual value, or hints are
         *         {@code null}.
         */
        public RationaleTemplate {
            requireNonNull(expected);
            requireNonNull(actual);
            requireNonNull(hints);
        }

        private Rationale render(final Context<S, O> context) {

            return new SimpleRationale(
                    expected,
                    negatedExpected,
                    actual.apply(context),
                    hints.forOutcome(context),
                    hints.negatedForOutcome(context)
            );
        }

        private Rationale unobserved() {
            // A null subject is never observed by a non-nullable expression, so
            // there is no actual value or hint
            return new SimpleRationale(
                    expected,
                    negatedExpected,
                    ValueDescriber.describe(null),
                    null,
                    null
            );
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
     * Text, such as a hint, that is computed from the context of an evaluation,
     * which contains the subject, the observed value, and whether the check
     * passed.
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
        String compute(Context<S, O> context);
    }

    /**
     * A value, such as the actual value of a rationale, that is computed from
     * the context of an evaluation. Unlike a {@link Message}, which computes
     * text that is shown as is, a value is described automatically using
     * {@link ValueDescriber}.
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
     * The hints of an expression, each of which applies to a different outcome.
     * Each hint is optional ({@code null} if not set).
     *
     * @param hint
     *         Explains why the check failed.
     * @param explanation
     *         Explains why the check passed.
     * @param negatedHint
     *         Explains why the negation of the expression failed (the check
     *         passed while negated).
     * @param negatedExplanation
     *         Explains why the negation of the expression passed (the check
     *         failed while negated).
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
        public @Nullable String forOutcome(final Context<S, O> context) {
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
        public @Nullable String negatedForOutcome(final Context<S, O> context) {
            return compute(context.passed() ? negatedHint : negatedExplanation, context);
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

        private static <S, O> @Nullable String compute(
                final @Nullable Message<S, O> message,
                final Context<S, O> context
        ) {
            return message == null ? null : message.compute(context);
        }
    }
}
