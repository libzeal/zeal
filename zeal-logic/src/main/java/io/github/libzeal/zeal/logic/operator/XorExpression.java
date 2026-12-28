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
 * An expression whose children are XORed together. This expression evaluates to
 * true if there are an odd number of children that evaluate to true (odd
 * parity).
 * <p>
 * This expression evaluates using standard XOR logic for two children, where
 * the XOR expression evaluates to true if exactly one child evaluates to true.
 * For three or more children, the expression is treated as successive XOR
 * operations. For example, {@code A ^ B ^ C} is treated as {@code (A ^ B) ^ C}.
 * Therefore, if an odd number of children evaluate to true, the XOR expression
 * will evaluate to true. If there are no children, the expression evaluates to
 * false.
 *
 * @author Justin Albano
 */
public final class XorExpression extends CompoundLogicalExpression {

    static final String DEFAULT_NAME = "XOR";
    static final String EXPECTED = "an odd number pass";
    static final String NEGATED_EXPECTED = "an even number pass";

    /**
     * Creates a new XOR expression.
     *
     * @param name
     *         The name of the expression.
     * @param children
     *         The sub-expressions that are XORed together. If no children are
     *         provided, the XOR expression evaluates to false.
     *
     * @throws NullPointerException
     *         The supplied name or children are {@code null}, or if the
     *         supplied children list contains any {@code null}s.
     * @throws InvalidExpressionException
     *         The expression would exceed {@link Expression#MAXIMUM_DEPTH}.
     */
    XorExpression(final Description name, final List<? extends Expression> children) {
        super(name, children);
    }

    /**
     * Creates an XOR expression with a default name.
     *
     * @param children
     *         The sub-expressions to be XORed together.
     *
     * @return An XOR expression with a default name.
     *
     * @throws NullPointerException
     *         The supplied children list is {@code null} or the list contains
     *         any {@code null}s.
     */
    static XorExpression unnamed(final List<? extends Expression> children) {
        return new XorExpression(Phrase.of(DEFAULT_NAME), List.copyOf(children));
    }

    /**
     * Creates an XOR expression with a default name.
     *
     * @param children
     *         The sub-expressions to be XORed together.
     *
     * @return An XOR expression with a default name.
     *
     * @throws NullPointerException
     *         The supplied children list is {@code null} or the list contains
     *         any {@code null}s.
     */
    static XorExpression unnamed(final Expression... children) {
        return new XorExpression(Phrase.of(DEFAULT_NAME), List.of(children));
    }

    /**
     * Creates an XOR expression with the supplied name.
     *
     * @param name
     *         The name of the expression.
     * @param children
     *         The sub-expressions to be XORed together.
     *
     * @return An XOR expression with the supplied name.
     *
     * @throws NullPointerException
     *         The supplied name or children list is {@code null} or the list
     *         contains any {@code null}s.
     */
    public static XorExpression named(final String name, final List<? extends Expression> children) {
        return new XorExpression(Phrase.of(name), List.copyOf(children));
    }

    /**
     * Creates an XOR expression with the supplied name.
     *
     * @param name
     *         The name of the expression.
     * @param children
     *         The sub-expressions to be XORed together.
     *
     * @return An XOR expression with the supplied name.
     *
     * @throws NullPointerException
     *         The supplied name or children list is {@code null} or the list
     *         contains any {@code null}s.
     */
    public static XorExpression named(final String name, final Expression... children) {
        return new XorExpression(Phrase.of(name), List.of(children));
    }

    /**
     * Creates an XOR expression with the supplied name.
     * <p>
     * The name is a description, such as a {@link Phrase} created by
     * {@link Names}, whose values are laid out by the formatter.
     *
     * @param name
     *         The name of the expression.
     * @param children
     *         The sub-expressions to be XORed together.
     *
     * @return An XOR expression with the supplied name.
     *
     * @throws NullPointerException
     *         The supplied name or children list is {@code null} or the list
     *         contains any {@code null}s.
     */
    public static XorExpression named(final Description name, final List<? extends Expression> children) {
        return new XorExpression(name, children);
    }

    @Override
    public CompoundEvaluation evaluate(final EvaluationConfiguration configuration) {
        return CompoundEvaluator.evaluate(
                this, configuration,
                EXPECTED,
                NEGATED_EXPECTED,
                StopRule.never(),
                Tally::hasOddTrues
        );
    }
}
