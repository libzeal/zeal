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
 * An expression whose children are XNORed together (XORed together and then
 * negated). This expression evaluates to true if there are an even number of
 * children that evaluate to true (even parity).
 * <p>
 * This expression evaluates using standard XNOR logic for two children, where
 * the XNOR expression evaluates to true if neither or both children evaluate to
 * true. For three or more children, the expression is treated as the negation
 * of successive XOR operations. For example, {@code XNOR(A, B, C)} is treated
 * as {@code !(A ^ B ^ C)} (or simply {@code !(XOR(A, B, C))}). Therefore, if an
 * even number of children evaluate to true, the XNOR expression will evaluate
 * to true. If there are no children, the expression evaluates to true.
 *
 * @author Justin Albano
 */
public final class XnorExpression extends CompoundLogicalExpression {

    static final String DEFAULT_NAME = "XNOR";
    static final String EXPECTED = "an even number pass";
    static final String NEGATED_EXPECTED = "an odd number pass";

    /**
     * Creates a new XNOR expression.
     *
     * @param name
     *         The name of the expression.
     * @param children
     *         The sub-expressions that are XNORed together. If no children are
     *         provided, the XNOR expression evaluates to true.
     *
     * @throws NullPointerException
     *         The supplied name or children are {@code null}, or if the
     *         supplied children list contains any {@code null}s.
     * @throws InvalidExpressionException
     *         The expression would exceed {@link Expression#MAXIMUM_DEPTH}.
     */
    XnorExpression(final Description name, final List<? extends Expression> children) {
        super(name, children);
    }

    /**
     * Creates an XNOR expression with a default name.
     *
     * @param children
     *         The sub-expressions to be XNORed together.
     *
     * @return An XNOR expression with a default name.
     *
     * @throws NullPointerException
     *         The supplied children list is {@code null} or the list contains
     *         any {@code null}s.
     */
    static XnorExpression unnamed(final List<? extends Expression> children) {
        return new XnorExpression(Phrase.of(DEFAULT_NAME), List.copyOf(children));
    }

    /**
     * Creates an XNOR expression with a default name.
     *
     * @param children
     *         The sub-expressions to be XNORed together.
     *
     * @return An XNOR expression with a default name.
     *
     * @throws NullPointerException
     *         The supplied children list is {@code null} or the list contains
     *         any {@code null}s.
     */
    static XnorExpression unnamed(final Expression... children) {
        return new XnorExpression(Phrase.of(DEFAULT_NAME), List.of(children));
    }

    /**
     * Creates an XNOR expression with the supplied name.
     *
     * @param name
     *         The name of the expression.
     * @param children
     *         The sub-expressions to be XNORed together.
     *
     * @return An XNOR expression with the supplied name.
     *
     * @throws NullPointerException
     *         The supplied name or children list is {@code null} or the list
     *         contains any {@code null}s.
     */
    public static XnorExpression named(final String name, final List<? extends Expression> children) {
        return new XnorExpression(Phrase.of(name), List.copyOf(children));
    }

    /**
     * Creates an XNOR expression with the supplied name.
     *
     * @param name
     *         The name of the expression.
     * @param children
     *         The sub-expressions to be XNORed together.
     *
     * @return An XNOR expression with the supplied name.
     *
     * @throws NullPointerException
     *         The supplied name or children list is {@code null} or the list
     *         contains any {@code null}s.
     */
    public static XnorExpression named(final String name, final Expression... children) {
        return new XnorExpression(Phrase.of(name), List.of(children));
    }

    /**
     * Creates an XNOR expression with the supplied name.
     * <p>
     * The name is a description, such as a {@link Phrase} created by
     * {@link Names}, whose values are laid out by the formatter.
     *
     * @param name
     *         The name of the expression.
     * @param children
     *         The sub-expressions to be XNORed together.
     *
     * @return An XNOR expression with the supplied name.
     *
     * @throws NullPointerException
     *         The supplied name or children list is {@code null} or the list
     *         contains any {@code null}s.
     */
    public static XnorExpression named(final Description name, final List<? extends Expression> children) {
        return new XnorExpression(name, children);
    }

    @Override
    public CompoundEvaluation evaluate(final EvaluationConfiguration configuration) {
        return CompoundEvaluator.evaluate(
                this, configuration,
                EXPECTED,
                NEGATED_EXPECTED,
                StopRule.never(),
                Tally::hasEvenTrues
        );
    }
}
