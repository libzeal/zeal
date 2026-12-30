package io.github.libzeal.zeal.logic.operator;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.InvalidExpressionException;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import io.github.libzeal.zeal.logic.evaluation.CompoundEvaluation;
import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;

import java.util.List;

/**
 * An expression whose children are ORed together. If there are no children, the
 * expression evaluates to false.
 *
 * @author Justin Albano
 */
public final class OrExpression extends CompoundLogicalExpression {

    static final String DEFAULT_NAME = "OR";

    /**
     * Creates a new OR expression.
     *
     * @param name
     *         The name of the expression.
     * @param children
     *         The sub-expressions to be ORed together.
     *
     * @throws NullPointerException
     *         The supplied name or children is {@code null} or the children
     *         contains any {@code null}s.
     * @throws InvalidExpressionException
     *         The expression would exceed {@link Expression#MAXIMUM_DEPTH}.
     */
    OrExpression(final Description name, final List<? extends Expression> children) {
        super(name, children);
    }

    /**
     * Creates an OR expression with a default name.
     *
     * @param children
     *         The sub-expressions to be ORed together.
     *
     * @return An OR expression with a default name.
     *
     * @throws NullPointerException
     *         The supplied children list is {@code null} or the list contains
     *         any {@code null}s.
     */
    static OrExpression unnamed(final List<? extends Expression> children) {
        return new OrExpression(Phrase.of(DEFAULT_NAME), List.copyOf(children));
    }

    /**
     * Creates an OR expression with a default name.
     *
     * @param children
     *         The sub-expressions to be ORed together.
     *
     * @return An OR expression with a default name.
     *
     * @throws NullPointerException
     *         The supplied children list is {@code null} or the list contains
     *         any {@code null}s.
     */
    static OrExpression unnamed(final Expression... children) {
        return new OrExpression(Phrase.of(DEFAULT_NAME), List.of(children));
    }

    /**
     * Creates an OR expression with the supplied name.
     *
     * @param name
     *         The name of the expression.
     * @param children
     *         The sub-expressions to be ORed together.
     *
     * @return An OR expression with the supplied name.
     *
     * @throws NullPointerException
     *         The supplied name or children list is {@code null} or the list
     *         contains any {@code null}s.
     */
    public static OrExpression named(
            final String name,
            final List<? extends Expression> children
    ) {
        return new OrExpression(Phrase.of(name), List.copyOf(children));
    }

    /**
     * Creates an OR expression with the supplied name.
     *
     * @param name
     *         The name of the expression.
     * @param children
     *         The sub-expressions to be ORed together.
     *
     * @return An OR expression with the supplied name.
     *
     * @throws NullPointerException
     *         The supplied name or children list is {@code null} or the list
     *         contains any {@code null}s.
     */
    public static OrExpression named(final String name, final Expression... children) {
        return new OrExpression(Phrase.of(name), List.of(children));
    }

    /**
     * Creates an OR expression with the supplied name.
     * <p>
     * The name is a description, such as a {@link Phrase} created by
     * {@link ConditionName}, whose values are laid out by the formatter.
     *
     * @param name
     *         The name of the expression.
     * @param children
     *         The sub-expressions to be ORed together.
     *
     * @return An OR expression with the supplied name.
     *
     * @throws NullPointerException
     *         The supplied name or children list is {@code null} or the list
     *         contains any {@code null}s.
     */
    public static OrExpression named(
            final Description name,
            final List<? extends Expression> children
    ) {
        return new OrExpression(name, children);
    }

    @Override
    public CompoundEvaluation evaluate(final EvaluationConfiguration configuration) {
        return CompoundEvaluator.evaluate(this, configuration, Criterion.any());
    }
}
