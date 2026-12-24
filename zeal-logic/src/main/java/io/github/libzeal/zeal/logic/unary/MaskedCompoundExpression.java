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
        return delegate.name().masked();
    }

    @Override
    public List<Expression> children() {
        return delegate.children()
                .stream()
                .<Expression>map(child -> Masking.mask(child, subject))
                .toList();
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
