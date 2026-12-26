package io.github.libzeal.zeal.logic.unary;

import io.github.libzeal.zeal.logic.config.ZealConfiguration;
import io.github.libzeal.zeal.logic.evaluation.CompoundEvaluation;
import io.github.libzeal.zeal.logic.operator.AndExpression;

public abstract non-sealed class UnaryAndExpression<S> implements CompoundUnaryExpression<S> {

    @Override
    public final CompoundEvaluation evaluate(final ZealConfiguration configuration) {
        return AndExpression.named(name(), children()).evaluate(configuration);
    }
}
