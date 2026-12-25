package io.github.libzeal.zeal.logic.unary;

import io.github.libzeal.zeal.logic.CompoundExpression;
import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.TerminalExpression;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import io.github.libzeal.zeal.logic.evaluation.*;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Evaluated;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Skipped;
import org.jspecify.annotations.Nullable;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import static java.util.Objects.requireNonNull;

/**
 * Masks expressions and evaluations that have a secret subject, so that they
 * only reveal which conditions were evaluated and whether each one passed.
 * <p>
 * Names and expected values are wording around values, so only the values in
 * them are masked (see {@link Description#masked()}). Actual values and hints
 * are computed from the subject, so even their literal text can reveal
 * something about it, such as {@code Subject is empty}. They are therefore left
 * out, except that a {@code null} subject is still shown, since there is no
 * secret to hide.
 *
 * @author Justin Albano
 */
final class Masking {

    private Masking() {
    }

    /**
     * Masks an expression.
     *
     * @param expression
     *         The expression to mask.
     * @param subject
     *         The secret subject.
     * @param <S>
     *         The type of the subject.
     *
     * @return An expression with the same result that does not reveal the
     * subject.
     */
    static <S> UnaryExpression<S> mask(
            final Expression expression,
            final @Nullable S subject
    ) {
        return switch (expression) {
            case final FixedUnaryExpression<?> fixed ->
                    new MaskedTerminalExpression<>(subject, fixed, Phrase.of(fixed.reason()));
            case final TerminalExpression terminal ->
                    new MaskedTerminalExpression<>(subject, terminal, null);
            case final CompoundExpression compound ->
                    new MaskedCompoundExpression<>(subject, compound);
        };
    }

    /**
     * Replaces an exception thrown by a condition on a secret.
     *
     * @param thrown
     *         The exception to replace.
     * @param name
     *         The name of the condition.
     *
     * @return The exception to throw instead.
     *
     * @throws VirtualMachineError
     *         The supplied exception is a {@link VirtualMachineError}, which is
     *         not replaced.
     */
    static SecretEvaluationException replace(
            final Throwable thrown,
            final Description name
    ) {
        // The virtual machine throws these errors, such as when it is out of
        // memory, so their messages do not include the secret
        if (thrown instanceof final VirtualMachineError error) {
            throw error;
        }

        return SecretEvaluationException.of(name, thrown);
    }

    /**
     * Masks a terminal evaluation.
     *
     * @param evaluation
     *         The evaluation to mask.
     * @param subject
     *         The secret subject.
     * @param hint
     *         The hint to show instead of the hints of the evaluation, or
     *         {@code null} if no hint should be shown.
     *
     * @return The masked evaluation.
     */
    static TerminalEvaluation mask(
            final TerminalEvaluation evaluation,
            final @Nullable Object subject,
            final @Nullable Description hint
    ) {

        final Rationale rationale = evaluation.rationale();
        final Description actual = subject == null ? new Description.Null() : new Description.Secret();

        final SimpleRationale maskedRationale = new SimpleRationale(
                rationale.expected().masked(),
                rationale.negatedExpected().masked(),
                actual,
                hint,
                hint
        );

        return new TerminalEvaluation(
                evaluation.isTrue(),
                evaluation.name().masked(),
                maskedRationale,
                null
        );
    }

    /**
     * Masks a compound evaluation and each of its children. The actual value of
     * a compound evaluation counts the results of its children, which are shown
     * regardless, so its literal text is kept.
     *
     * @param evaluation
     *         The evaluation to mask.
     * @param subject
     *         The secret subject.
     *
     * @return The masked evaluation.
     */
    static CompoundEvaluation mask(final CompoundEvaluation evaluation, final @Nullable Object subject) {

        final MaskedChildren children = MaskedChildren.of(evaluation, subject);
        final Rationale rationale = evaluation.rationale();
        final SimpleRationale maskedRationale = new SimpleRationale(
                rationale.expected().masked(),
                rationale.negatedExpected().masked(),
                rationale.actual().masked(),
                null,
                null
        );

        return new CompoundEvaluation(
                evaluation.isTrue(),
                evaluation.name().masked(),
                maskedRationale,
                null,
                children.cause(evaluation.directCause()),
                evaluation.children().stream().map(children::child).toList()
        );
    }

    /**
     * The masked children of a compound evaluation, which are used to point the
     * causes of the evaluation at its masked children.
     *
     * @param masked
     *         Each evaluated child with its masked evaluation.
     */
    private record MaskedChildren(Map<Evaluation, Evaluation> masked) {

        private static MaskedChildren of(final CompoundEvaluation evaluation, final @Nullable Object subject) {

            // Causes refer to the children by identity, so each child must only
            // be masked once
            final Map<Evaluation, Evaluation> masked = new IdentityHashMap<>();

            for (final Evaluation child : evaluation.evaluated()) {
                masked.put(
                        child, switch (child) {
                            case final TerminalEvaluation terminal ->
                                    mask(terminal, subject, null);
                            case final CompoundEvaluation compound ->
                                    mask(compound, subject);
                        }
                );
            }

            return new MaskedChildren(masked);
        }

        private SkippableEvaluation child(final SkippableEvaluation child) {
            return switch (child) {
                case Evaluated(final Evaluation evaluated) ->
                        new Evaluated(maskedOf(evaluated));
                case final Skipped skipped ->
                        skipped.masked(SkipCause.of(maskedOf(skipped.directCause().decidedBy())));
            };
        }

        private DirectCause cause(final DirectCause cause) {
            return switch (cause) {
                case final DirectCause.Self self -> self;
                case DirectCause.Delegated(final List<Evaluation> causes) ->
                        DirectCause.of(maskedOf(causes));
            };
        }

        private List<Evaluation> maskedOf(final List<Evaluation> evaluations) {
            return evaluations.stream()
                    .map(this::maskedOf)
                    .toList();
        }

        private Evaluation maskedOf(final Evaluation evaluation) {
            return requireNonNull(masked.get(evaluation));
        }
    }
}
