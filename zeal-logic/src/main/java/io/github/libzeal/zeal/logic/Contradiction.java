package io.github.libzeal.zeal.logic;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;
import io.github.libzeal.zeal.logic.evaluation.SimpleRationale;
import io.github.libzeal.zeal.logic.evaluation.TerminalEvaluation;

import java.time.Duration;

/**
 * An expression that is always false.
 *
 * @author Justin Albano
 * @since 0.5.0
 */
record Contradiction() implements TerminalExpression {

    static final Description NAME = Phrase.of("Contradiction");
    private static final String FALSE = "false";

    @Override
    public Description name() {
        return NAME;
    }

    @Override
    public TerminalEvaluation evaluate(final EvaluationConfiguration configuration) {
        return new TerminalEvaluation(
                false,
                NAME,
                new SimpleRationale(FALSE, FALSE),
                configuration.isTimingOn() ? Duration.ZERO : null
        );
    }
}
