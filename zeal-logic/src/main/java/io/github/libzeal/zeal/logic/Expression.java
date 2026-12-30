package io.github.libzeal.zeal.logic;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;
import io.github.libzeal.zeal.logic.unary.UnaryExpression;

/**
 * A logical expression that can be evaluated.
 *
 * @author Justin Albano
 * @since 0.4.0
 */
public sealed interface Expression
        permits TerminalExpression, CompoundExpression, UnaryExpression {

    /**
     * The default name for all unnamed expressions.
     */
    Description DEFAULT_NAME = Phrase.of("(unnamed)");

    /**
     * The maximum depth of an expression.
     */
    int MAXIMUM_DEPTH = 100;

    /**
     * Obtains the name of the expression.
     *
     * @return The name of the expression.
     */
    default Description name() {
        return DEFAULT_NAME;
    }

    /**
     * Evaluates the expression using the supplied configuration.
     *
     * @param configuration
     *         The configuration to use, such as
     *         {@link EvaluationConfiguration#defaults()}.
     *
     * @return The evaluated expression. This evaluation must not be
     * {@code null}.
     *
     * @throws NullPointerException
     *         The supplied configuration is {@code null}.
     */
    Evaluation evaluate(EvaluationConfiguration configuration);

    /**
     * Obtains the depth of the expression.
     * <p>
     * The depth of an expression is defined as the level of sub-expressions
     * contained in the expression. For example, a {@link CompoundExpression}
     * that has another {@link CompoundExpression} ({@code A[B[C]]}) has a depth
     * of 2. Likewise, a {@link TerminalExpression} that has no children has a
     * depth of 0.
     * <p>
     * The depth is never greater than {@link Expression#MAXIMUM_DEPTH}.
     *
     * @return The depth of the expression.
     */
    int depth();
}
