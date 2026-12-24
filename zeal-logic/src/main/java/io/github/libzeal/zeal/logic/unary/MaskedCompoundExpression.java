package io.github.libzeal.zeal.logic.unary;

import io.github.libzeal.zeal.logic.CompoundExpression;
import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.evaluation.CompoundEvaluation;
import org.jspecify.annotations.Nullable;

import java.util.List;

import static java.util.Objects.requireNonNull;

record MaskedCompoundExpression<S>(
        @Nullable S subject,
        CompoundExpression delegate
) implements CompoundUnaryExpression<S> {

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
    public CompoundEvaluation evaluate() {
        try {
            return Masking.mask(delegate.evaluate(), subject);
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
