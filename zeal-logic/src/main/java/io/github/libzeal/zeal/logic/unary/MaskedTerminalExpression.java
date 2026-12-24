package io.github.libzeal.zeal.logic.unary;

import io.github.libzeal.zeal.logic.TerminalExpression;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.evaluation.TerminalEvaluation;
import org.jspecify.annotations.Nullable;

import static java.util.Objects.requireNonNull;

record MaskedTerminalExpression<S>(
        @Nullable S subject,
        TerminalExpression delegate
) implements TerminalUnaryExpression<S> {

    MaskedTerminalExpression {
        requireNonNull(delegate);
    }

    @Override
    public Description name() {
        return delegate.name().masked();
    }

    @Override
    public TerminalEvaluation evaluate() {
        try {
            return Masking.mask(delegate.evaluate(), subject, delegate instanceof FixedUnaryExpression<?>);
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
