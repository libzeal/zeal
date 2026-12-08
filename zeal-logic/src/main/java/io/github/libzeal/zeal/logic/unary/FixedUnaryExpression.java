package io.github.libzeal.zeal.logic.unary;

import io.github.libzeal.zeal.logic.describe.ValueDescriber;
import io.github.libzeal.zeal.logic.evaluation.Description;
import io.github.libzeal.zeal.logic.evaluation.SimpleRationale;
import io.github.libzeal.zeal.logic.evaluation.TerminalEvaluation;
import org.jspecify.annotations.Nullable;

import java.time.Duration;

import static java.util.Objects.requireNonNull;

/**
 * An expression whose result is fixed, regardless of its subject, such as a
 * condition that cannot be checked because one of its arguments is invalid (see
 * {@link Conditions#fail(String, String)} and
 * {@link Conditions#pass(String, String)}). Negating the expression only
 * renames it, since the reason for the fixed result applies to the negation as
 * well.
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
        String name,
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
    public FixedUnaryExpression<S> negated(final String name) {
        return new FixedUnaryExpression<>(name, subject, result, reason);
    }

    @Override
    public TerminalEvaluation evaluate() {

        final SimpleRationale rationale = new SimpleRationale(
                Description.of(result ? ALWAYS_PASSES : ALWAYS_FAILS),
                null,
                ValueDescriber.describe(subject),
                reason,
                reason
        );

        return new TerminalEvaluation(result, name, rationale, Duration.ZERO);
    }
}
