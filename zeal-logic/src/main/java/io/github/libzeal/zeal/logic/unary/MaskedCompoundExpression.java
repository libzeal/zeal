package io.github.libzeal.zeal.logic.unary;

import io.github.libzeal.zeal.logic.CompoundExpression;
import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.evaluation.CompoundEvaluation;
import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;
import org.jspecify.annotations.Nullable;

import java.util.List;

import static java.util.Objects.requireNonNull;

/**
 * A compound expression that evaluates another expression without revealing its
 * subject, including in any of its children (see {@link Masking}).
 *
 * @param subject
 *         The secret subject.
 * @param delegate
 *         The expression to evaluate.
 * @param <S>
 *         The type of the subject.
 *
 * @author Justin Albano
 */
record MaskedCompoundExpression<S>(
        @Nullable S subject,
        CompoundExpression delegate
) implements CompoundUnaryExpression<S> {

    /**
     * Creates a masked compound expression.
     *
     * @param subject
     *         The subject of the expression.
     * @param delegate
     *         The underlying expression being mapped.
     *
     * @throws NullPointerException
     *         The supplied delegate is {@code null}.
     */
    MaskedCompoundExpression {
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
    public List<Expression> children() {

        try {
            return delegate.children()
                    .stream()
                    .<Expression>map(child -> Masking.mask(child, subject))
                    .toList();
        }
        catch (final Throwable thrown) {
            throw Masking.replace(thrown, name());
        }
    }

    @Override
    public CompoundEvaluation evaluate(final EvaluationConfiguration configuration) {
        
        try {
            return Masking.mask(delegate.evaluate(configuration), subject);
        }
        catch (final Throwable thrown) {
            throw Masking.replace(thrown, name());
        }
    }

    @Override
    public String toString() {
        // The generated method would include the subject
        return "MaskedCompoundExpression[name=" + name().text() + "]";
    }
}
