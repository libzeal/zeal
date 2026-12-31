package io.github.libzeal.zeal.logic.unary;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.Expressions;
import io.github.libzeal.zeal.logic.TerminalExpression;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import io.github.libzeal.zeal.logic.evaluation.SecretEvaluationException;
import io.github.libzeal.zeal.logic.evaluation.TerminalEvaluation;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MaskedTerminalExpressionTest {

    private static final Description HINT = Phrase.of("Speak, friend, and enter");
    private static final TerminalExpression DELEGATE =
            (TerminalExpression) Expressions.of(ConditionName.of("is", "mellon"), () -> true);
    private static final MaskedTerminalExpression<String> EXPRESSION =
            new MaskedTerminalExpression<>("mellon", DELEGATE, HINT);

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    @Test
    void givenNullDelegate_whenConstruct_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> new MaskedTerminalExpression<>("mellon", null, HINT));
    }

    // -------------------------------------------------------------------------
    // name
    // -------------------------------------------------------------------------

    @Test
    void whenName_thenValuesHidden() {
        assertEquals("is[(secret)]", EXPRESSION.name().toString());
    }

    // -------------------------------------------------------------------------
    // evaluate
    // -------------------------------------------------------------------------

    @Test
    void whenEvaluate_thenResultKeptAndActualHidden() {

        final TerminalEvaluation evaluation = EXPRESSION.evaluate(defaults());

        assertTrue(evaluation.isTrue());
        assertEquals(new Description.Secret(), evaluation.rationale().actual());
        assertEquals(Optional.of(HINT), evaluation.rationale().hint());
    }

    @Test
    void givenDelegateThatThrows_whenEvaluate_thenMessageHidden() {

        final TerminalExpression throwing = (TerminalExpression) Expressions.of("throws", () -> {
            throw new IllegalStateException("mellon");
        });
        final Expression expression = new MaskedTerminalExpression<>("mellon", throwing, null);
        final SecretEvaluationException thrown =
                assertThrows(SecretEvaluationException.class, () -> expression.evaluate(defaults()));

        assertFalse(thrown.getMessage().contains("mellon"));
    }

    // -------------------------------------------------------------------------
    // toString
    // -------------------------------------------------------------------------

    @Test
    void whenToString_thenSubjectLeftOut() {
        assertEquals("MaskedTerminalExpression[name=is[(secret)]]", EXPRESSION.toString());
    }
}
