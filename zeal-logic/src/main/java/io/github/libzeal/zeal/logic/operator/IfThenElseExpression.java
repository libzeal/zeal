package io.github.libzeal.zeal.logic.operator;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.InvalidExpressionException;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import io.github.libzeal.zeal.logic.describe.Names;
import io.github.libzeal.zeal.logic.evaluation.*;
import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Evaluated;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Skipped;
import io.github.libzeal.zeal.logic.util.StopWatch;

import java.time.Duration;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * An expression that chooses between two branches based on a condition (if the
 * condition, then one branch, else the other). If the condition evaluates to
 * true, the expression evaluates to the result of the "then" branch; otherwise,
 * the expression evaluates to the result of the "else" branch.
 * <p>
 * <strong>Note</strong>: {@code else} is a keyword in Java. Therefore, the
 * "else" branch is sometimes referred to as the "otherwise" branch in methods
 * and variables for this class, since the name {@code else} cannot be a method
 * or variable name.
 * <p>
 * The condition is evaluated first, and only the chosen branch is evaluated
 * (the other branch is skipped). The cause of the result is the condition
 * together with the chosen branch, since the branch decides the result only
 * because the condition chose it.
 * <p>
 * Chains of conditions (such as if, else-if, else) can be created by nesting,
 * such as {@code ifThenElse(a, b, ifThenElse(c, d, e))}.
 *
 * @author Justin Albano
 */
public final class IfThenElseExpression extends CompoundLogicalExpression {

    static final String DEFAULT_NAME = "If-Then-Else";
    static final String EXPECTED = "the chosen branch passes";
    static final String NEGATED_EXPECTED = "the chosen branch fails";

    /**
     * Creates a new if-then-else expression.
     *
     * @param name
     *         The name of the expression.
     * @param condition
     *         The expression that chooses the branch.
     * @param then
     *         The branch that is evaluated if the condition evaluates to true.
     * @param otherwise
     *         The branch that is evaluated if the condition evaluates to
     *         false.
     *
     * @throws NullPointerException
     *         The supplied name, condition, then branch, or else branch is
     *         {@code null}.
     * @throws InvalidExpressionException
     *         The expression would exceed {@link Expression#MAXIMUM_DEPTH}.
     */
    IfThenElseExpression(
            final Description name,
            final Expression condition,
            final Expression then,
            final Expression otherwise
    ) {
        super(name, List.of(condition, then, otherwise));
    }

    /**
     * Creates an if-then-else expression with a default name.
     *
     * @param condition
     *         The expression that chooses the branch.
     * @param then
     *         The branch that is evaluated if the condition evaluates to true.
     * @param otherwise
     *         The branch that is evaluated if the condition evaluates to
     *         false.
     *
     * @return An if-then-else expression with a default name.
     *
     * @throws NullPointerException
     *         The supplied condition, then branch, or else branch is
     *         {@code null}.
     */
    static IfThenElseExpression unnamed(
            final Expression condition,
            final Expression then,
            final Expression otherwise
    ) {
        return new IfThenElseExpression(Phrase.of(DEFAULT_NAME), condition, then, otherwise);
    }

    /**
     * Creates an if-then-else expression with the supplied name.
     *
     * @param name
     *         The name of the expression.
     * @param condition
     *         The expression that chooses the branch.
     * @param then
     *         The branch that is evaluated if the condition evaluates to true.
     * @param otherwise
     *         The branch that is evaluated if the condition evaluates to
     *         false.
     *
     * @return An if-then-else expression with the supplied name.
     *
     * @throws NullPointerException
     *         The supplied name, condition, then branch, or else branch is
     *         {@code null}.
     */
    public static IfThenElseExpression named(
            final String name,
            final Expression condition,
            final Expression then,
            final Expression otherwise
    ) {
        return new IfThenElseExpression(Phrase.of(name), condition, then, otherwise);
    }

    /**
     * Creates an if-then-else expression with the supplied name.
     * <p>
     * The name is a description, such as a {@link Phrase} created by
     * {@link Names}, whose values are laid out by the formatter.
     *
     * @param name
     *         The name of the expression.
     * @param condition
     *         The expression that chooses the branch.
     * @param then
     *         The branch that is evaluated if the condition evaluates to true.
     * @param otherwise
     *         The branch that is evaluated if the condition evaluates to
     *         false.
     *
     * @return An if-then-else expression with the supplied name.
     *
     * @throws NullPointerException
     *         The supplied name, condition, then branch, or else branch is
     *         {@code null}.
     */
    public static IfThenElseExpression named(
            final Description name,
            final Expression condition,
            final Expression then,
            final Expression otherwise
    ) {
        return new IfThenElseExpression(name, condition, then, otherwise);
    }

    /**
     * Obtains the expression that chooses the branch.
     *
     * @return The expression that chooses the branch.
     */
    public Expression condition() {
        return children().getFirst();
    }

    /**
     * Obtains the branch that is evaluated if the condition evaluates to true.
     *
     * @return The branch that is evaluated if the condition evaluates to true.
     */
    public Expression then() {
        return children().get(1);
    }

    /**
     * Obtains the branch that is evaluated if the condition evaluates to
     * false.
     *
     * @return The branch that is evaluated if the condition evaluates to false.
     */
    public Expression otherwise() {
        return children().get(2);
    }

    @Override
    public CompoundEvaluation evaluate(final EvaluationConfiguration configuration) {

        final StopWatch stopWatch = StopWatch.started(configuration);
        final Evaluation condition = condition().evaluate(configuration);
        final SkipCause byCondition = SkipCause.of(condition);
        final Evaluation branch;
        final List<SkippableEvaluation> children;

        if (condition.isTrue()) {
            branch = then().evaluate(configuration);
            children = List.of(new Evaluated(condition), new Evaluated(branch), Skipped.of(otherwise(), byCondition));
        }
        else {
            branch = otherwise().evaluate(configuration);
            children = List.of(new Evaluated(condition), Skipped.of(then(), byCondition), new Evaluated(branch));
        }

        final @Nullable Duration elapsedTime = stopWatch.stop().orElse(null);
        final Rationale rationale = new SimpleRationale(
                Phrase.of(EXPECTED),
                Phrase.of(NEGATED_EXPECTED),
                Phrase.of(actual(condition, branch)),
                null,
                null
        );

        return CompoundEvaluation.of(
                this,
                branch.isTrue(),
                rationale,
                elapsedTime,
                DirectCause.of(List.of(condition, branch)),
                children
        );
    }

    /**
     * Creates the actual text of the evaluation, such as
     * {@code "condition passed, then failed"}.
     *
     * @param condition
     *         The evaluation of the condition.
     * @param branch
     *         The evaluation of the chosen branch.
     *
     * @return The actual text of the evaluation.
     */
    static String actual(final Evaluation condition, final Evaluation branch) {

        final String branchName = condition.isTrue() ? "then " : "else ";

        return "condition " + result(condition) + ", " + branchName + result(branch);
    }

    private static String result(final Evaluation evaluation) {
        return evaluation.isTrue() ? "passed" : "failed";
    }

    @Override
    public String toString() {
        return "IfThenElseExpression[name=" + name().text() + ", condition="
                + condition() + ", then=" + then() + ", otherwise=" + otherwise() + "]";
    }
}
