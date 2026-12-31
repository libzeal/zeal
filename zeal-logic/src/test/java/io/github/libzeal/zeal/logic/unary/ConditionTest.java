package io.github.libzeal.zeal.logic.unary;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.SecretEvaluationException;
import org.junit.jupiter.api.Test;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConditionTest {

    private static final Condition<String> IS_FRODO = ConditionBuilder.<String>of("Frodo"::equals)
            .name(ConditionName.of("is", "Frodo"))
            .build();

    // -------------------------------------------------------------------------
    // negated
    // -------------------------------------------------------------------------

    @Test
    void givenName_whenNegated_thenResultInvertedAndRenamed() {

        final Evaluation evaluation = IS_FRODO.negated("isNotFrodo").bind("Sam").evaluate(defaults());

        assertTrue(evaluation.isTrue());
        assertEquals("isNotFrodo", evaluation.name().toString());
    }

    @Test
    void givenNullName_whenNegated_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> IS_FRODO.negated((Description) null));
    }

    // -------------------------------------------------------------------------
    // masked
    // -------------------------------------------------------------------------

    @Test
    void givenCondition_whenMasked_thenValuesHidden() {
        assertEquals("is[(secret)]", IS_FRODO.masked().bind("Sam").name().toString());
    }

    @Test
    void givenConditionThatFailsToBind_whenMasked_thenMessageHidden() {

        final Condition<String> failing = subject -> {
            throw new IllegalStateException(subject);
        };
        final Condition<String> masked = failing.masked();
        final SecretEvaluationException thrown =
                assertThrows(SecretEvaluationException.class, () -> masked.bind("mellon"));

        assertFalse(thrown.getMessage().contains("mellon"));
    }

    // -------------------------------------------------------------------------
    // tautology
    // -------------------------------------------------------------------------

    @Test
    void givenSubject_whenTautology_thenPassesForSubject() {

        final UnaryExpression<String> expression = Condition.<String>tautology().bind("Frodo");

        assertEquals("Frodo", expression.subject());
        assertTrue(expression.evaluate(defaults()).isTrue());
    }

    // -------------------------------------------------------------------------
    // contradiction
    // -------------------------------------------------------------------------

    @Test
    void givenSubject_whenContradiction_thenFailsForSubject() {

        final UnaryExpression<String> expression = Condition.<String>contradiction().bind("Frodo");

        assertEquals("Frodo", expression.subject());
        assertFalse(expression.evaluate(defaults()).isTrue());
    }
}
