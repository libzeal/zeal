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
 * An expression whose children are ANDed together. If there are no children,
 * the expression evaluates to true.
 *
 * @author Justin Albano
 * @since 0.5.0
 */
public final class AndExpression extends CompoundLogicalExpression {

    static final String DEFAULT_NAME = "AND";
    static final String EXPECTED = "all pass";
    static final String NEGATED_EXPECTED = "at least one fails";

    /**
     * Creates a new AND expression.
     *
     * @param name
     *         The name of the expression.
     * @param children
     *         The sub-expressions to be ANDed together.
     *
     * @throws NullPointerException
     *         The supplied name or children is {@code null} or the children
     *         contains any {@code null}s.
     * @throws InvalidExpressionException
     *         The expression would exceed {@link Expression#MAXIMUM_DEPTH}.
     */
    AndExpression(final Description name, final List<? extends Expression> children) {
        super(name, children);
    }

    /**
     * Creates an AND expression with a default name.
     *
     * @param children
     *         The sub-expressions to be ANDed together.
     *
     * @return An AND expression with a default name.
     *
     * @throws NullPointerException
     *         The supplied children list is {@code null} or the list contains
     *         any {@code null}s.
     */
    static AndExpression unnamed(final List<? extends Expression> children) {
        return new AndExpression(Phrase.of(DEFAULT_NAME), List.copyOf(children));
    }

    /**
     * Creates an AND expression with a default name.
     *
     * @param children
     *         The sub-expressions to be ANDed together.
     *
     * @return An AND expression with a default name.
     *
     * @throws NullPointerException
     *         The supplied children list is {@code null} or the list contains
     *         any {@code null}s.
     */
    static AndExpression unnamed(final Expression... children) {
        return new AndExpression(Phrase.of(DEFAULT_NAME), List.of(children));
    }

    /**
     * Creates an AND expression with the supplied name.
     *
     * @param name
     *         The name of the expression.
     * @param children
     *         The sub-expressions to be ANDed together.
     *
     * @return An AND expression with the supplied name.
     *
     * @throws NullPointerException
     *         The supplied name or children list is {@code null} or the list
     *         contains any {@code null}s.
     */
    public static AndExpression named(
            final String name,
            final List<? extends Expression> children
    ) {
        return new AndExpression(Phrase.of(name), List.copyOf(children));
    }

    /**
     * Creates an AND expression with the supplied name.
     *
     * @param name
     *         The name of the expression.
     * @param children
     *         The sub-expressions to be ANDed together.
     *
     * @return An AND expression with the supplied name.
     *
     * @throws NullPointerException
     *         The supplied name or children list is {@code null} or the list
     *         contains any {@code null}s.
     */
    public static AndExpression named(final String name, final Expression... children) {
        return new AndExpression(Phrase.of(name), List.of(children));
    }

    /**
     * Creates an AND expression with the supplied name.
     * <p>
     * The name is a description, such as a {@link Phrase} created by
     * {@link Names}, whose values are laid out by the formatter.
     *
     * @param name
     *         The name of the expression.
     * @param children
     *         The sub-expressions to be ANDed together.
     *
     * @return An AND expression with the supplied name.
     *
     * @throws NullPointerException
     *         The supplied name or children list is {@code null} or the list
     *         contains any {@code null}s.
     */
    public static AndExpression named(
            final Description name,
            final List<? extends Expression> children
    ) {
        return new AndExpression(name, children);
    }

    @Override
    public CompoundEvaluation evaluate(final EvaluationConfiguration configuration) {
        return CompoundEvaluator.evaluate(
                this, configuration, EXPECTED,
                NEGATED_EXPECTED,
                StopRule.when(Evaluation::isFalse),
                Tally::hasNoFalse
        );
    }
}
