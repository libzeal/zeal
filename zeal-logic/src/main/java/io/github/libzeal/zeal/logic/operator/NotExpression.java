package io.github.libzeal.zeal.logic.operator;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.InvalidExpressionException;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import io.github.libzeal.zeal.logic.describe.Names;
import io.github.libzeal.zeal.logic.evaluation.*;
import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Evaluated;
import io.github.libzeal.zeal.logic.util.StopWatch;

import java.time.Duration;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * An expression whose wrapped expression is negated. The NOT expression
 * evaluates to true only if the wrapped expression evaluates to false.
 *
 * @author Justin Albano
 */
public final class NotExpression extends CompoundLogicalExpression {

    static final String EXPECTED = "fails";
    static final String NEGATED_EXPECTED = "passes";
    static final String ACTUAL_PASSED = "passed";
    static final String ACTUAL_FAILED = "failed";
    static final String DEFAULT_NAME = "NOT";

    /**
     * Creates a new expression that negates the supplied expression.
     *
     * @param name
     *         The name of the expression.
     * @param wrapped
     *         The expression to negate.
     *
     * @throws NullPointerException
     *         The supplied name or wrapped expression is {@code null}.
     * @throws InvalidExpressionException
     *         The expression would exceed {@link Expression#MAXIMUM_DEPTH}.
     */
    NotExpression(final Description name, final Expression wrapped) {
        super(name, List.of(wrapped));
    }

    /**
     * Creates a NOT expression with a default name.
     *
     * @param wrapped
     *         The expression to negate.
     *
     * @return A negated expression that evaluates to the negative of the
     * supplied expression.
     *
     * @throws NullPointerException
     *         The supplied wrapped expression is {@code null}.
     */
    static NotExpression unnamed(final Expression wrapped) {
        return new NotExpression(Phrase.of(DEFAULT_NAME), wrapped);
    }

    /**
     * Creates a NOT expression with the supplied name.
     *
     * @param name
     *         The name of the expression.
     * @param wrapped
     *         The expression to negate.
     *
     * @return A negated expression that evaluates to the negative of the
     * supplied expression.
     *
     * @throws NullPointerException
     *         The supplied name or wrapped expression is {@code null}.
     */
    public static NotExpression named(
            final String name,
            final Expression wrapped
    ) {
        return new NotExpression(Phrase.of(name), wrapped);
    }

    /**
     * Creates a NOT expression with the supplied name.
     * <p>
     * The name is a description, such as a {@link Phrase} created by
     * {@link Names}, whose values are laid out by the formatter.
     *
     * @param name
     *         The name of the expression.
     * @param wrapped
     *         The expression to negate.
     *
     * @return A NOT expression with the supplied name.
     *
     * @throws NullPointerException
     *         The supplied name or expression is {@code null}.
     */
    public static NotExpression named(final Description name, final Expression wrapped) {
        return new NotExpression(name, wrapped);
    }

    /**
     * Obtains the expression that is negated.
     *
     * @return The expression that is negated.
     */
    public Expression wrapped() {
        return children().getFirst();
    }

    @Override
    public String toString() {
        return "NotExpression[name=" + name().text() + ", wrapped=" + wrapped() + "]";
    }

    @Override
    public CompoundEvaluation evaluate(final EvaluationConfiguration configuration) {

        final StopWatch stopWatch = StopWatch.started(configuration);
        final Evaluation wrappedEvaluation = wrapped().evaluate(configuration);
        final String actual = wrappedEvaluation.isTrue() ? ACTUAL_PASSED : ACTUAL_FAILED;
        final Rationale rationale = new SimpleRationale(
                Phrase.of(EXPECTED),
                Phrase.of(NEGATED_EXPECTED),
                Phrase.of(actual),
                null,
                null
        );
        final @Nullable Duration elapsedTime = stopWatch.stop().orElse(null);

        return CompoundEvaluation.of(
                this, !wrappedEvaluation.isTrue(), rationale, elapsedTime,
                DirectCause.of(wrappedEvaluation), List.of(new Evaluated(wrappedEvaluation))
        );
    }
}
