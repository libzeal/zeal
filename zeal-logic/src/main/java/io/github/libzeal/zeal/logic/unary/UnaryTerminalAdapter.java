package io.github.libzeal.zeal.logic.unary;

import io.github.libzeal.zeal.logic.TerminalExpression;
import io.github.libzeal.zeal.logic.config.ZealConfiguration;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.evaluation.TerminalEvaluation;
import org.jspecify.annotations.Nullable;

record UnaryTerminalAdapter<T>(
        @Nullable T subject, TerminalExpression delegate
) implements TerminalUnaryExpression<T> {

    @Override
    public Description name() {
        return delegate.name();
    }

    @Override
    public TerminalEvaluation evaluate(final ZealConfiguration configuration) {
        return delegate.evaluate(configuration);
    }
}
