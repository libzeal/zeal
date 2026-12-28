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
 * An expression where one expression (the antecedent) implies another (the
 * consequent). This expression is represented symbolically as:
 * <pre>{@code a implies b}</pre>
 * or
 * <pre>{@code a -> b}</pre>
 * where {@code a} is the <strong>antecedent</strong> and {@code b} is the
 * <strong>consequent</strong>.
 * <p>
 * The expression evaluates to false only if the antecedent evaluates to true
 * and the consequent evaluates to false. If the antecedent evaluates to false,
 * the expression evaluates to true regardless of the consequent (it is
 * vacuously true). The truth table for this expression is:
 * <table>
 *     <caption>Implication Truth Table</caption>
 *     <thead>
 *         <tr>
 *             <th>{@code a}</th>
 *             <th>{@code b}</th>
 *             <th>Result</th>
 *         </tr>
 *     </thead>
 *     <tbody>
 *         <tr>
 *             <th>true</th>
 *             <th>true</th>
 *             <th>true</th>
 *         </tr>
 *         <tr>
 *             <th>true</th>
 *             <th>false</th>
 *             <th>false</th>
 *         </tr>
 *         <tr>
 *             <th>false</th>
 *             <th>true</th>
 *             <th>true</th>
 *         </tr>
 *         <tr>
 *             <th>false</th>
 *             <th>false</th>
 *             <th>true</th>
 *         </tr>
 *     </tbody>
 * </table>
 * The antecedent is evaluated first. If it is false, it alone decides the
 * result and the consequent is skipped. Otherwise, the consequent is evaluated.
 * If the consequent is true, it alone decides the result. If it is false, both
 * operands decide the result, because the expression fails only when the
 * antecedent is true and the consequent is false.
 * <p>
 * Chains of implications can be created by nesting, such as
 * {@code implies(a, implies(b, c))}.
 *
 * @author Justin Albano
 */
public final class ImplicationExpression extends CompoundLogicalExpression {

    static final String DEFAULT_NAME = "Implies";
    static final String EXPECTED = "if the first passes, the second passes";
    static final String NEGATED_EXPECTED = "the first passes and the second fails";

    /**
     * Creates a new implication expression.
     *
     * @param name
     *         The name of the expression.
     * @param antecedent
     *         The antecedent expression.
     * @param consequent
     *         The consequent expression.
     *
     * @throws NullPointerException
     *         The supplied name, antecedent, or consequent is {@code null}.
     * @throws InvalidExpressionException
     *         The expression would exceed {@link Expression#MAXIMUM_DEPTH}.
     */
    ImplicationExpression(final Description name, final Expression antecedent, final Expression consequent) {
        super(name, List.of(antecedent, consequent));
    }

    /**
     * Creates an implication expression with a default name.
     *
     * @param antecedent
     *         The antecedent expression.
     * @param consequent
     *         The consequent expression.
     *
     * @return An implication expression with a default name.
     *
     * @throws NullPointerException
     *         The supplied antecedent or consequent is {@code null}.
     */
    static ImplicationExpression unnamed(final Expression antecedent, final Expression consequent) {
        return new ImplicationExpression(Phrase.of(DEFAULT_NAME), antecedent, consequent);
    }

    /**
     * Creates an implication expression with the supplied name.
     *
     * @param name
     *         The name of the expression.
     * @param antecedent
     *         The antecedent expression.
     * @param consequent
     *         The consequent expression.
     *
     * @return An implication expression with the supplied name.
     *
     * @throws NullPointerException
     *         The supplied name, antecedent, or consequent is {@code null}.
     */
    public static ImplicationExpression named(
            final String name,
            final Expression antecedent,
            final Expression consequent
    ) {
        return new ImplicationExpression(Phrase.of(name), antecedent, consequent);
    }

    /**
     * Creates an implication expression with the supplied name.
     * <p>
     * The name is a description, such as a {@link Phrase} created by
     * {@link Names}, whose values are laid out by the formatter.
     *
     * @param name
     *         The name of the expression.
     * @param antecedent
     *         The antecedent expression.
     * @param consequent
     *         The consequent expression.
     *
     * @return An implication expression with the supplied name.
     *
     * @throws NullPointerException
     *         The supplied name, antecedent, or consequent is {@code null}.
     */
    public static ImplicationExpression named(
            final Description name,
            final Expression antecedent,
            final Expression consequent
    ) {
        return new ImplicationExpression(name, antecedent, consequent);
    }

    /**
     * Obtains the antecedent expression ({@code a} in * {@code a implies b}).
     *
     * @return The antecedent expression.
     */
    public Expression antecedent() {
        return children().getFirst();
    }

    /**
     * Obtains the consequent expression ({@code b} in {@code a implies b}).
     *
     * @return The consequent expression.
     */
    public Expression consequent() {
        return children().getLast();
    }

    @Override
    public CompoundEvaluation evaluate(final EvaluationConfiguration configuration) {
        return CompoundEvaluator.evaluate(
                this, configuration,
                EXPECTED,
                NEGATED_EXPECTED,
                StopRule.implication(),
                Tally::isImplied
        );
    }

    @Override
    public String toString() {
        return "ImplicationExpression[name=" + name().text() + ", antecedent="
                + antecedent() + ", consequent=" + consequent() + "]";
    }
}
