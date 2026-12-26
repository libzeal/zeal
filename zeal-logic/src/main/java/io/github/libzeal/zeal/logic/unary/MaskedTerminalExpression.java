package io.github.libzeal.zeal.logic.unary;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.TerminalExpression;
import io.github.libzeal.zeal.logic.config.ZealConfiguration;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.evaluation.TerminalEvaluation;
import org.jspecify.annotations.Nullable;

import static java.util.Objects.requireNonNull;

/**
 * A terminal expression that evaluates another expression without revealing its
 * subject (see {@link Masking}).
 *
 * @param subject
 *         The secret subject.
 * @param delegate
 *         The expression to evaluate.
 * @param hint
 *         The hint to show, or {@code null} if no hint should be shown.
 * @param <S>
 *         The type of the subject.
 *
 * @author Justin Albano
 */
record MaskedTerminalExpression<S>(
        @Nullable S subject,
        TerminalExpression delegate,
        @Nullable Description hint
) implements TerminalUnaryExpression<S> {

    /**
     * Creates a masked terminal expression.
     *
     * @param subject
     *         The subject of the expression.
     * @param delegate
     *         The underlying expression being mapped.
     * @param hint
     *         The hint to show, or {@code null} if no hint should be shown.
     *
     * @throws NullPointerException
     *         The supplied delegate is {@code null}.
     */
    MaskedTerminalExpression {
        requireNonNull(delegate);
    }

    @Override
    public Description name() {

        try {
            return delegate.name().masked();
        }
        catch (final Throwable thrown) {
            throw Masking.replace(thrown, Expression.DEFAULT_NAME);
        }
    }

    @Override
    public TerminalEvaluation evaluate(final ZealConfiguration configuration) {

        try {
            return Masking.mask(delegate.evaluate(configuration), subject, hint);
        }
        catch (final Throwable thrown) {
            throw Masking.replace(thrown, name());
        }
    }

    @Override
    public String toString() {
        // The generated method would include the subject
        return "MaskedTerminalExpression[name=" + name().text() + "]";
    }
}
