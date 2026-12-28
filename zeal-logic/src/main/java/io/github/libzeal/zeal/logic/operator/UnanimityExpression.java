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
 * An expression that evaluates to true if all of its children agree: either all
 * children evaluate to true or all children evaluate to false. If there are no
 * children or a single child, the expression evaluates to true.
 * <p>
 * Children are evaluated in order, and evaluation stops on the first child that
 * disagrees with the children before it. Any remaining children are skipped.
 * <p>
 * The cause of a false result is the first child together with the first
 * disagreeing child, rather than the disagreeing child alone. Unlike an AND
 * expression, where a single false child is enough to make the expression false
 * regardless of its siblings, no single child can break unanimity on its own. A
 * failing child only breaks unanimity because an earlier child passed; if every
 * child had failed, that same failing child would be part of a true result. The
 * failure is a disagreement between two children, so the cause includes both
 * sides. Reporting only the disagreeing child would read as though its result
 * were the problem (for example, "{@code c} failed" rather than "{@code a}
 * passed and {@code c} failed"). Only the first child is included from the
 * children before the disagreeing child, since they all agree with it and any
 * one of them is enough to show the other side of the disagreement.
 *
 * @author Justin Albano
 */
public final class UnanimityExpression extends CompoundLogicalExpression {

    static final String DEFAULT_NAME = "Unanimous";
    static final String EXPECTED = "all pass or all fail";
    static final String NEGATED_EXPECTED = "some pass and some fail";

    /**
     * Creates a new unanimity expression.
     *
     * @param name
     *         The name of the expression.
     * @param children
     *         The sub-expressions of the expression. If no children are
     *         provided, the expression evaluates to true.
     *
     * @throws NullPointerException
     *         The supplied name or children are {@code null}, or the supplied
     *         children list contains any {@code null}s.
     * @throws InvalidExpressionException
     *         The expression would exceed {@link Expression#MAXIMUM_DEPTH}.
     */
    UnanimityExpression(final Description name, final List<? extends Expression> children) {
        super(name, children);
    }

    /**
     * Creates a unanimity expression with a default name.
     *
     * @param children
     *         The sub-expressions of the expression.
     *
     * @return A unanimity expression with a default name.
     *
     * @throws NullPointerException
     *         The supplied children list is {@code null} or the list contains
     *         any {@code null}s.
     */
    static UnanimityExpression unnamed(final List<? extends Expression> children) {
        return new UnanimityExpression(Phrase.of(DEFAULT_NAME), children);
    }

    /**
     * Creates a unanimity expression with a default name.
     *
     * @param children
     *         The sub-expressions of the expression.
     *
     * @return A unanimity expression with a default name.
     *
     * @throws NullPointerException
     *         The supplied children array is {@code null} or the array contains
     *         any {@code null}s.
     */
    static UnanimityExpression unnamed(final Expression... children) {
        return new UnanimityExpression(Phrase.of(DEFAULT_NAME), List.of(children));
    }

    /**
     * Creates a unanimity expression with the supplied name.
     *
     * @param name
     *         The name of the expression.
     * @param children
     *         The sub-expressions of the expression.
     *
     * @return A unanimity expression with the supplied name.
     *
     * @throws NullPointerException
     *         The supplied name or children list is {@code null} or the list
     *         contains any {@code null}s.
     */
    public static UnanimityExpression named(final String name, final List<? extends Expression> children) {
        return new UnanimityExpression(Phrase.of(name), children);
    }

    /**
     * Creates a unanimity expression with the supplied name.
     *
     * @param name
     *         The name of the expression.
     * @param children
     *         The sub-expressions of the expression.
     *
     * @return A unanimity expression with the supplied name.
     *
     * @throws NullPointerException
     *         The supplied name or children array is {@code null} or the array
     *         contains any {@code null}s.
     */
    public static UnanimityExpression named(final String name, final Expression... children) {
        return new UnanimityExpression(Phrase.of(name), List.of(children));
    }

    /**
     * Creates a unanimity expression with the supplied name.
     * <p>
     * The name is a description, such as a {@link Phrase} created by
     * {@link Names}, whose values are laid out by the formatter.
     *
     * @param name
     *         The name of the expression.
     * @param children
     *         The sub-expressions of the expression.
     *
     * @return A unanimity expression with the supplied name.
     *
     * @throws NullPointerException
     *         The supplied name or children list is {@code null} or the list
     *         contains any {@code null}s.
     */
    public static UnanimityExpression named(final Description name, final List<? extends Expression> children) {
        return new UnanimityExpression(name, children);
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
}
