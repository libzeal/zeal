package io.github.libzeal.zeal.logic;

import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;
import io.github.libzeal.zeal.logic.evaluation.TerminalEvaluation;
import io.github.libzeal.zeal.logic.unary.TerminalUnaryExpression;

/**
 * An expression that directly evaluates to a result (its result does not depend
 * on the results of any sub-expressions).
 *
 * @author Justin Albano
 * @since 0.5.0
 */
public sealed interface TerminalExpression extends Expression
        permits BooleanExpression, Contradiction, Tautology, TerminalUnaryExpression {

    @Override
    TerminalEvaluation evaluate(EvaluationConfiguration configuration);

    @Override
    default int depth() {
        return 0;
    }
}
