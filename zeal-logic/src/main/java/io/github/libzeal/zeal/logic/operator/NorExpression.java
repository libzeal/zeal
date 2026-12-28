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
 * An expression whose children are NORed together. If there are no children,
 * the expression evaluates to true.
 *
 * @author Justin Albano
 */
public final class NorExpression extends CompoundLogicalExpression {

    static final String DEFAULT_NAME = "NOR";
    static final String EXPECTED = "none pass";
    static final String NEGATED_EXPECTED = "at least one passes";

    /**
     * Creates a new NOR expression.
     *
     * @param name
     *         The name of the expression.
     * @param children
     *         The sub-expressions to be NORed together.
     *
     * @throws NullPointerException
     *         The supplied name or children is {@code null} or the children
     *         contains any {@code null}s.
     * @throws InvalidExpressionException
     *         The expression would exceed {@link Expression#MAXIMUM_DEPTH}.
     */
    NorExpression(final Description name, final List<? extends Expression> children) {
        super(name, children);
    }

    /**
     * Creates a NOR expression with a default name.
     *
     * @param children
     *         The sub-expressions to be NORed together.
     *
     * @return A NOR expression with a default name.
     *
     * @throws NullPointerException
     *         The supplied children list is {@code null} or the list contains
     *         any {@code null}s.
     */
    static NorExpression unnamed(final List<? extends Expression> children) {
        return new NorExpression(Phrase.of(DEFAULT_NAME), List.copyOf(children));
    }

    /**
     * Creates a NOR expression with a default name.
     *
     * @param children
     *         The sub-expressions to be NORed together.
     *
     * @return A NOR expression with a default name.
     *
     * @throws NullPointerException
     *         The supplied children list is {@code null} or the list contains
     *         any {@code null}s.
     */
    static NorExpression unnamed(final Expression... children) {
        return new NorExpression(Phrase.of(DEFAULT_NAME), List.of(children));
    }

    /**
     * Creates a NOR expression with the supplied name.
     *
     * @param name
     *         The name of the expression.
     * @param children
     *         The sub-expressions to be NORed together.
     *
     * @return A NOR expression with the supplied name.
     *
     * @throws NullPointerException
     *         The supplied name or children list is {@code null} or the list
     *         contains any {@code null}s.
     */
    public static NorExpression named(
            final String name,
            final List<? extends Expression> children
    ) {
        return new NorExpression(Phrase.of(name), List.copyOf(children));
    }

    /**
     * Creates a NOR expression with the supplied name.
     *
     * @param name
     *         The name of the expression.
     * @param children
     *         The sub-expressions to be NORed together.
     *
     * @return A NOR expression with the supplied name.
     *
     * @throws NullPointerException
     *         The supplied name or children list is {@code null} or the list
     *         contains any {@code null}s.
     */
    public static NorExpression named(final String name, final Expression... children) {
        return new NorExpression(Phrase.of(name), List.of(children));
    }

    /**
     * Creates a NOR expression with the supplied name.
     * <p>
     * The name is a description, such as a {@link Phrase} created by
     * {@link Names}, whose values are laid out by the formatter.
     *
     * @param name
     *         The name of the expression.
     * @param children
     *         The sub-expressions to be NORed together.
     *
     * @return A NOR expression with the supplied name.
     *
     * @throws NullPointerException
     *         The supplied name or children list is {@code null} or the list
     *         contains any {@code null}s.
     */
    public static NorExpression named(
            final Description name,
            final List<? extends Expression> children
    ) {
        return new NorExpression(name, children);
    }

    @Override
    public CompoundEvaluation evaluate(final EvaluationConfiguration configuration) {
        return CompoundEvaluator.evaluate(
                this, configuration,
                EXPECTED,
                NEGATED_EXPECTED,
                StopRule.when(Evaluation::isTrue),
                Tally::hasNoTrue
        );
    }
}
