package io.github.libzeal.zeal.logic.unary;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;
import io.github.libzeal.zeal.logic.evaluation.SimpleRationale;
import io.github.libzeal.zeal.logic.evaluation.TerminalEvaluation;
import org.jspecify.annotations.Nullable;

import java.time.Duration;

import static java.util.Objects.requireNonNull;

/**
 * An expression whose result is fixed, regardless of its subject, such as a
 * condition that cannot be checked because one of its arguments is invalid (see
 * {@link Conditions#fail(String, String)} and
 * {@link Conditions#pass(String, String)}). Negating the expression flips its
 * result and keeps its reason.
 *
 * @param name
 *         The name of the expression.
 * @param subject
 *         The subject of the expression.
 * @param result
 *         The fixed result of the expression.
 * @param reason
 *         The reason the result is fixed, which is used as the hint.
 * @param <S>
 *         The type of the subject.
 */
record FixedUnaryExpression<S>(
        Description name,
        @Nullable S subject,
        boolean result,
        String reason
) implements TerminalUnaryExpression<S> {

    static final String ALWAYS_PASSES = "(always passes)";
    static final String ALWAYS_FAILS = "(always fails)";

    FixedUnaryExpression {
        requireNonNull(name);
        requireNonNull(reason);
    }

    @Override
    public FixedUnaryExpression<S> negated(final Description name) {
        return new FixedUnaryExpression<>(name, subject, !result, reason);
    }

    @Override
    public TerminalEvaluation evaluate(final EvaluationConfiguration configuration) {

        final Phrase hint = Phrase.of(reason);
        final SimpleRationale rationale = new SimpleRationale(
                expected(result),
                expected(!result),
                Description.of(subject),
                hint,
                hint
        );

        final @Nullable Duration elapsedTime = configuration.isTimingOn() ? Duration.ZERO : null;

        return new TerminalEvaluation(result, name, rationale, elapsedTime);
    }

    private static Phrase expected(final boolean result) {
        return Phrase.of(result ? ALWAYS_PASSES : ALWAYS_FAILS);
    }
}
