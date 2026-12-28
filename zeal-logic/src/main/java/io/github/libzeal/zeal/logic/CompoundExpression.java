package io.github.libzeal.zeal.logic;

import io.github.libzeal.zeal.logic.evaluation.CompoundEvaluation;
import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;
import io.github.libzeal.zeal.logic.operator.CompoundLogicalExpression;
import io.github.libzeal.zeal.logic.unary.CompoundUnaryExpression;

import java.util.List;

/**
 * An expression composed of sub-expressions.
 *
 * @author Justin Albano
 * @since 0.5.0
 */
public sealed interface CompoundExpression extends Expression
        permits CompoundLogicalExpression, CompoundUnaryExpression {

    /**
     * Obtains the children of the compound expression.
     *
     * @return The children of the compound expression.
     */
    List<Expression> children();

    @Override
    CompoundEvaluation evaluate(EvaluationConfiguration configuration);

    @Override
    default int depth() {

        int deepest = 0;

        for (final Expression child : children()) {
            deepest = Math.max(deepest, child.depth());
        }

        return 1 + deepest;
    }
}
