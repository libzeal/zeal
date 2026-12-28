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
 * An expression that evaluates to true if more than half of its children
 * evaluate to true. A tie (exactly half of the children evaluate to true)
 * evaluates to false. If there are no children, the expression evaluates to
 * false.
 * <p>
 * Children are evaluated in order, and evaluation stops as soon as the result
 * is certain: once more than half of the children evaluate to true (those
 * children are the cause of the result), or once at least half of the children
 * evaluate to false (the false children are the cause of the result). Any
 * remaining children are skipped.
 *
 * @author Justin Albano
 */
public final class MajorityExpression extends CompoundLogicalExpression {

    static final String DEFAULT_NAME = "Majority";
    static final String EXPECTED = "more than half pass";
    static final String NEGATED_EXPECTED = "at most half pass";

    /**
     * Creates a new majority expression.
     *
     * @param name
     *         The name of the expression.
     * @param children
     *         The sub-expressions of the expression. If no children are
     *         provided, the expression evaluates to false.
     *
     * @throws NullPointerException
     *         The supplied name or children are {@code null}, or the supplied
     *         children list contains any {@code null}s.
     * @throws InvalidExpressionException
     *         The expression would exceed {@link Expression#MAXIMUM_DEPTH}.
     */
    MajorityExpression(final Description name, final List<? extends Expression> children) {
        super(name, children);
    }

    /**
     * Creates a majority expression with a default name.
     *
     * @param children
     *         The sub-expressions of the expression. If no children are
     *         provided, the expression evaluates to false.
     *
     * @return A majority expression with a default name.
     *
     * @throws NullPointerException
     *         The supplied children list is {@code null} or the list contains
     *         any {@code null}s.
     */
    static MajorityExpression unnamed(final List<? extends Expression> children) {
        return new MajorityExpression(Phrase.of(DEFAULT_NAME), children);
    }

    /**
     * Creates a majority expression with a default name.
     *
     * @param children
     *         The sub-expressions of the expression. If no children are
     *         provided, the expression evaluates to false.
     *
     * @return A majority expression with a default name.
     *
     * @throws NullPointerException
     *         The supplied children array is {@code null} or the array contains
     *         any {@code null}s.
     */
    static MajorityExpression unnamed(final Expression... children) {
        return new MajorityExpression(Phrase.of(DEFAULT_NAME), List.of(children));
    }

    /**
     * Creates a majority expression with the supplied name.
     *
     * @param name
     *         The name of the expression.
     * @param children
     *         The sub-expressions of the expression. If no children are
     *         provided, the expression evaluates to false.
     *
     * @return A majority expression with the supplied name.
     *
     * @throws NullPointerException
     *         The supplied name or children list is {@code null} or the list
     *         contains any {@code null}s.
     */
    public static MajorityExpression named(
            final String name,
            final List<? extends Expression> children
    ) {
        return new MajorityExpression(Phrase.of(name), children);
    }

    /**
     * Creates a majority expression with the supplied name.
     *
     * @param name
     *         The name of the expression.
     * @param children
     *         The sub-expressions of the expression. If no children are
     *         provided, the expression evaluates to false.
     *
     * @return A majority expression with the supplied name.
     *
     * @throws NullPointerException
     *         The supplied name or children array is {@code null} or the array
     *         contains any {@code null}s.
     */
    public static MajorityExpression named(final String name, final Expression... children) {
        return new MajorityExpression(Phrase.of(name), List.of(children));
    }

    /**
     * Creates a majority expression with the supplied name.
     * <p>
     * The name is a description, such as a {@link Phrase} created by
     * {@link Names}, whose values are laid out by the formatter.
     *
     * @param name
     *         The name of the expression.
     * @param children
     *         The sub-expressions of the expression. If no children are
     *         provided, the expression evaluates to false.
     *
     * @return A majority expression with the supplied name.
     *
     * @throws NullPointerException
     *         The supplied name or children list is {@code null} or the list
     *         contains any {@code null}s.
     */
    public static MajorityExpression named(
            final Description name,
            final List<? extends Expression> children
    ) {
        return new MajorityExpression(name, children);
    }

    @Override
    public CompoundEvaluation evaluate(final EvaluationConfiguration configuration) {
        return CompoundEvaluator.evaluate(
                this, configuration,
                EXPECTED,
                NEGATED_EXPECTED,
                StopRule.atLeast(children().size() / 2 + 1),
                Tally::hasMoreThanHalfTrue
        );
    }
}
