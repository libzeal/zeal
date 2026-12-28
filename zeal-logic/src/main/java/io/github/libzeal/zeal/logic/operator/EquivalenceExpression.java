package io.github.libzeal.zeal.logic.operator;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.InvalidExpressionException;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import io.github.libzeal.zeal.logic.describe.Names;
import io.github.libzeal.zeal.logic.evaluation.CompoundEvaluation;
import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;
import io.github.libzeal.zeal.logic.operator.CompoundEvaluator.Tally;

import java.util.List;

/**
 * An expression where two expressions are equivalent (if and only if, or iff).
 * The expression evaluates to true if both expressions evaluate to true or both
 * evaluate to false.
 * <p>
 * For two expressions, this is the same result as an XNOR or unanimity
 * expression, but an equivalence expression always has exactly two operands.
 * This avoids the ambiguity of equivalence with more than two operands, where
 * successive equivalences result in even parity (XNOR) rather than agreement
 * (unanimity).
 * <p>
 * Both expressions are always evaluated, since neither can decide the result
 * alone. If the expressions disagree, both are the cause of the result, since a
 * disagreement is a result of both sides disagreeing.
 *
 * @author Justin Albano
 * @see UnanimityExpression
 */
public final class EquivalenceExpression extends CompoundLogicalExpression {

    static final String DEFAULT_NAME = "Iff";
    static final String EXPECTED = "both pass or both fail";
    static final String NEGATED_EXPECTED = "one passes and the other fails";

    /**
     * Creates a new equivalence expression.
     *
     * @param name
     *         The name of the expression.
     * @param left
     *         The first expression.
     * @param right
     *         The second expression.
     *
     * @throws NullPointerException
     *         The supplied name, left, or right expression is {@code null}.
     * @throws InvalidExpressionException
     *         The expression would exceed {@link Expression#MAXIMUM_DEPTH}.
     */
    EquivalenceExpression(
            final Description name,
            final Expression left,
            final Expression right
    ) {
        super(name, List.of(left, right));
    }

    /**
     * Creates an equivalence expression with a default name.
     *
     * @param left
     *         The first expression.
     * @param right
     *         The second expression.
     *
     * @return An equivalence expression with a default name.
     *
     * @throws NullPointerException
     *         The supplied left or right expression is {@code null}.
     */
    static EquivalenceExpression unnamed(
            final Expression left,
            final Expression right
    ) {
        return new EquivalenceExpression(Phrase.of(DEFAULT_NAME), left, right);
    }

    /**
     * Creates an equivalence expression with the supplied name.
     *
     * @param name
     *         The name of the expression.
     * @param left
     *         The first expression.
     * @param right
     *         The second expression.
     *
     * @return An equivalence expression with the supplied name.
     *
     * @throws NullPointerException
     *         The supplied name, left, or right expression is {@code null}.
     */
    public static EquivalenceExpression named(
            final String name,
            final Expression left,
            final Expression right
    ) {
        return new EquivalenceExpression(Phrase.of(name), left, right);
    }

    /**
     * Creates an equivalence expression with the supplied name.
     * <p>
     * The name is a description, such as a {@link Phrase} created by
     * {@link Names}, whose values are laid out by the formatter.
     *
     * @param name
     *         The name of the expression.
     * @param left
     *         The first expression.
     * @param right
     *         The second expression.
     *
     * @return An equivalence expression with the supplied name.
     *
     * @throws NullPointerException
     *         The supplied name, left, or right expression is {@code null}.
     */
    public static EquivalenceExpression named(
            final Description name,
            final Expression left,
            final Expression right
    ) {
        return new EquivalenceExpression(name, left, right);
    }

    /**
     * Obtains the first expression (left-hand expression).
     *
     * @return The first expression.
     */
    public Expression left() {
        return children().getFirst();
    }

    /**
     * Obtains the second expression (right-hand expression).
     *
     * @return The second expression.
     */
    public Expression right() {
        return children().getLast();
    }

    @Override
    public CompoundEvaluation evaluate(final EvaluationConfiguration configuration) {
        return CompoundEvaluator.evaluate(
                this, configuration,
                EXPECTED,
                NEGATED_EXPECTED,
                StopRule.unanimous(),
                Tally::isUnanimous
        );
    }

    @Override
    public String toString() {
        return "EquivalenceExpression[name=" + name().text() + ", left=" + left()
                + ", right=" + right() + "]";
    }
}
