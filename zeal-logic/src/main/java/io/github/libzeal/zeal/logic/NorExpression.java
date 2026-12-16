package io.github.libzeal.zeal.logic;

import io.github.libzeal.zeal.logic.CompoundEvaluator.Tally;
import io.github.libzeal.zeal.logic.evaluation.CompoundEvaluation;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;

import java.util.List;

import static java.util.Objects.requireNonNull;

/**
 * An expression whose children are NORed together.
 *
 * @param name
 *         The name of the expression.
 * @param children
 *         The sub-expressions that are NORed together. If no children are
 *         provided, the NOR expression evaluates to true.
 *
 * @author Justin Albano
 * @since 0.5.0
 */
public record NorExpression(
        String name,
        List<Expression> children
) implements CompoundLogicalExpression {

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
     */
    public NorExpression {
        requireNonNull(name);
        children = List.copyOf(children);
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
    public static NorExpression unnamed(final List<? extends Expression> children) {
        return new NorExpression(DEFAULT_NAME, List.copyOf(children));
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
    public static NorExpression unnamed(final Expression... children) {
        return new NorExpression(DEFAULT_NAME, List.of(children));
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
        return new NorExpression(name, List.copyOf(children));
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
        return new NorExpression(name, List.of(children));
    }

    @Override
    public CompoundEvaluation evaluate() {
        return CompoundEvaluator.evaluate(
                this,
                EXPECTED,
                NEGATED_EXPECTED,
                Evaluation::isTrue,
                Tally::hasNoTrue
        );
    }
}
