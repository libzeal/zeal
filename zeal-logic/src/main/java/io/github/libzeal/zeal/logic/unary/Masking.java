package io.github.libzeal.zeal.logic.unary;

import io.github.libzeal.zeal.logic.CompoundExpression;
import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.TerminalExpression;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.evaluation.*;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Evaluated;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Skipped;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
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
            case final TerminalExpression terminal ->
                    new MaskedTerminalExpression<>(subject, terminal);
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
     * @param isFixed
     *         Denotes if the evaluation has the same result for any subject.
     *         Its hint is then the reason for that result, which does not
     *         depend on the subject and is kept.
     *
     * @return The masked evaluation.
     */
    static TerminalEvaluation mask(
            final TerminalEvaluation evaluation,
            final @Nullable Object subject,
            final boolean isFixed
    ) {

        final Rationale rationale = evaluation.rationale();
        final Description actual = subject == null ? new Description.Null() : new Description.Secret();

        final Description maskedHint = isFixed
                ? rationale.hint().map(Description::masked).orElse(null)
                : null;
        final Description maskedNegatedHint = isFixed
                ? rationale.negatedHint().map(Description::masked).orElse(null)
                : null;

        final SimpleRationale maskedRationale = new SimpleRationale(
                rationale.expected().masked(),
                rationale.negatedExpected().masked(),
                actual,
                maskedHint,
                maskedNegatedHint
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

        // Causes refer to the children by identity, so each child must only be
        // masked once
        final Map<Evaluation, Evaluation> masked = new IdentityHashMap<>();

        for (final Evaluation child : evaluation.evaluated()) {
            masked.put(
                    child, switch (child) {
                        case final TerminalEvaluation terminal ->
                                mask(terminal, subject, false);
                        case final CompoundEvaluation compound ->
                                mask(compound, subject);
                    }
            );
        }

        final List<SkippableEvaluation> children = new ArrayList<>(evaluation.children().size());

        for (final SkippableEvaluation child : evaluation.children()) {
            children.add(switch (child) {
                case Evaluated(final Evaluation evaluated) ->
                        new Evaluated(maskedOf(evaluated, masked));
                // The name of a skipped child is obtained from its expression
                case final Skipped skipped -> Skipped.of(
                        mask(skipped.expression(), subject),
                        SkipCause.of(maskedOf(skipped.directCause().decidedBy(), masked))
                );
            });
        }

        final Rationale rationale = evaluation.rationale();

        return new CompoundEvaluation(
                evaluation.isTrue(),
                evaluation.name().masked(),
                new SimpleRationale(
                        rationale.expected().masked(),
                        rationale.negatedExpected().masked(),
                        rationale.actual().masked(),
                        null,
                        null
                ),
                null,
                switch (evaluation.directCause()) {
                    case final DirectCause.Self self -> self;
                    case DirectCause.Delegated(final List<Evaluation> causes) ->
                            DirectCause.of(maskedOf(causes, masked));
                },
                children
        );
    }

    private static List<Evaluation> maskedOf(
            final List<Evaluation> evaluations,
            final Map<Evaluation, Evaluation> masked
    ) {
        return evaluations.stream()
                .map(evaluation -> maskedOf(evaluation, masked))
                .toList();
    }

    private static Evaluation maskedOf(final Evaluation evaluation, final Map<Evaluation, Evaluation> masked) {
        return requireNonNull(masked.get(evaluation));
    }
}
