package io.github.libzeal.zeal.logic;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;
import io.github.libzeal.zeal.logic.evaluation.SimpleRationale;
import io.github.libzeal.zeal.logic.evaluation.TerminalEvaluation;

import java.time.Duration;

/**
 * An expression that is always true.
 *
 * @author Justin Albano
 * @since 0.5.0
 */
record Tautology() implements TerminalExpression {

    static final Description NAME = Phrase.of("Tautology");
    private static final String TRUE = "true";

    @Override
    public Description name() {
        return NAME;
    }

    @Override
    public TerminalEvaluation evaluate(final EvaluationConfiguration configuration) {
        return new TerminalEvaluation(
                true,
                NAME,
                new SimpleRationale(TRUE, TRUE),
                configuration.isTimingOn() ? Duration.ZERO : null
        );
    }
}
