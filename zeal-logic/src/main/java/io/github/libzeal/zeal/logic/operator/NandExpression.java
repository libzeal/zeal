package io.github.libzeal.zeal.logic.operator;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.InvalidExpressionException;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import io.github.libzeal.zeal.logic.describe.Names;
import io.github.libzeal.zeal.logic.evaluation.CompoundEvaluation;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;
import io.github.libzeal.zeal.logic.operator.CompoundEvaluator.Tally;

import java.util.List;

/**
 * An expression whose children are NANDed together. If there are no children,
 * the expression evaluates to false.
 *
 * @author Justin Albano
 */
public final class NandExpression extends CompoundLogicalExpression {

    static final String DEFAULT_NAME = "NAND";
    static final String EXPECTED = "at least one fails";
    static final String NEGATED_EXPECTED = "all pass";

    /**
     * Creates a new NAND expression.
     *
     * @param name
     *         The name of the expression.
     * @param children
     *         The sub-expressions to be NANDed together.
     *
     * @throws NullPointerException
     *         The supplied name or children is {@code null} or the children
     *         contains any {@code null}s.
     * @throws InvalidExpressionException
     *         The expression would exceed {@link Expression#MAXIMUM_DEPTH}.
     */
    NandExpression(final Description name, final List<? extends Expression> children) {
        super(name, children);
    }

    /**
     * Creates a NAND expression with a default name.
     *
     * @param children
     *         The sub-expressions to be NANDed together.
     *
     * @return A NAND expression with a default name.
     *
     * @throws NullPointerException
     *         The supplied children list is {@code null} or the list contains
     *         any {@code null}s.
     */
    static NandExpression unnamed(final List<? extends Expression> children) {
        return new NandExpression(Phrase.of(DEFAULT_NAME), List.copyOf(children));
    }

    /**
     * Creates a NAND expression with a default name.
     *
     * @param children
     *         The sub-expressions to be NANDed together.
     *
     * @return A NAND expression with a default name.
     *
     * @throws NullPointerException
     *         The supplied children list is {@code null} or the list contains
     *         any {@code null}s.
     */
    static NandExpression unnamed(final Expression... children) {
        return new NandExpression(Phrase.of(DEFAULT_NAME), List.of(children));
    }

    /**
     * Creates a NAND expression with the supplied name.
     *
     * @param name
     *         The name of the expression.
     * @param children
     *         The sub-expressions to be NANDed together.
     *
     * @return A NAND expression with the supplied name.
     *
     * @throws NullPointerException
     *         The supplied name or children list is {@code null} or the list
     *         contains any {@code null}s.
     */
    public static NandExpression named(final String name, final List<? extends Expression> children) {
        return new NandExpression(Phrase.of(name), List.copyOf(children));
    }

    /**
     * Creates a NAND expression with the supplied name.
     *
     * @param name
     *         The name of the expression.
     * @param children
     *         The sub-expressions to be NANDed together.
     *
     * @return A NAND expression with the supplied name.
     *
     * @throws NullPointerException
     *         The supplied name or children list is {@code null} or the list
     *         contains any {@code null}s.
     */
    public static NandExpression named(final String name, final Expression... children) {
        return new NandExpression(Phrase.of(name), List.of(children));
    }

    /**
     * Creates a NAND expression with the supplied name.
     * <p>
     * The name is a description, such as a {@link Phrase} created by
     * {@link Names}, whose values are laid out by the formatter.
     *
     * @param name
     *         The name of the expression.
     * @param children
     *         The sub-expressions to be NANDed together.
     *
     * @return A NAND expression with the supplied name.
     *
     * @throws NullPointerException
     *         The supplied name or children list is {@code null} or the list
     *         contains any {@code null}s.
     */
    public static NandExpression named(final Description name, final List<? extends Expression> children) {
        return new NandExpression(name, children);
    }

    @Override
    public CompoundEvaluation evaluate(final EvaluationConfiguration configuration) {
        return CompoundEvaluator.evaluate(
                this, configuration,
                EXPECTED,
                NEGATED_EXPECTED,
                StopRule.when(Evaluation::isFalse),
                Tally::hasAtLeastOneFalse
        );
    }
}
