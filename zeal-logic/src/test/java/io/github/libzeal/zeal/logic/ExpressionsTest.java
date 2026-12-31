package io.github.libzeal.zeal.logic;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.evaluation.DirectCause;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.Rationale;
import org.junit.jupiter.api.Test;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static io.github.libzeal.zeal.logic.test.Assertions.assertDepthFirstTraversalIsTerminal;
import static io.github.libzeal.zeal.logic.test.Assertions.assertRationaleEquals;
import static org.junit.jupiter.api.Assertions.*;

class ExpressionsTest {

    private static final String TRUE = "true";
    private static final String FALSE = "false";

    // -------------------------------------------------------------------------
    // tautology
    // -------------------------------------------------------------------------

    @Test
    void givenTautology_whenName_thenNameIsCorrect() {
        assertEquals(Tautology.NAME, Expressions.tautology().name());
    }

    @Test
    void givenTautology_whenEvaluate_thenEvaluationIsCorrect() {

        final Expression expression = Expressions.tautology();
        final Evaluation evaluation = expression.evaluate(defaults());
        final Rationale rationale = evaluation.rationale();

        assertTrue(evaluation.isTrue());
        assertEquals(Tautology.NAME, evaluation.name());
        assertRationaleEquals(rationale, TRUE, TRUE);
        assertEquals(DirectCause.self(), evaluation.cause().direct());
        assertDepthFirstTraversalIsTerminal(evaluation);
    }

    // -------------------------------------------------------------------------
    // contradiction
    // -------------------------------------------------------------------------

    @Test
    void givenContradiction_whenName_thenNameIsCorrect() {
        assertEquals(Contradiction.NAME, Expressions.contradiction().name());
    }

    @Test
    void givenContradiction_whenEvaluate_thenEvaluationIsCorrect() {

        final Expression expression = Expressions.contradiction();
        final Evaluation evaluation = expression.evaluate(defaults());
        final Rationale rationale = evaluation.rationale();

        assertFalse(evaluation.isTrue());
        assertEquals(Contradiction.NAME, evaluation.name());
        assertRationaleEquals(rationale, FALSE, FALSE);
        assertEquals(DirectCause.self(), evaluation.cause().direct());
        assertDepthFirstTraversalIsTerminal(evaluation);
    }

    // -------------------------------------------------------------------------
    // of
    // -------------------------------------------------------------------------

    @Test
    void givenNullSupplier_whenOf_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> Expressions.of(null)
        );
    }

    @Test
    void givenValidSupplier_whenOf_thenCorrectExpressionReturned() {

        final TerminalExpression expression = Expressions.of(() -> true);
        final Evaluation evaluation = expression.evaluate(defaults());

        assertEquals(Expression.DEFAULT_NAME, expression.name());
        assertTrue(evaluation.isTrue());
    }

    @Test
    void givenNullName_whenOfName_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Expressions.of((String) null, () -> true));
        assertThrows(NullPointerException.class, () -> Expressions.of((Description) null, () -> true));
    }

    @Test
    void givenNullSupplier_whenOfName_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Expressions.of("ringIsDestroyed", null));
    }

    @Test
    void givenNameAndSupplier_whenOfName_thenNamedExpressionReturned() {

        final Evaluation evaluation = Expressions.of("ringIsDestroyed", () -> false).evaluate(defaults());

        assertEquals("ringIsDestroyed", evaluation.name().toString());
        assertFalse(evaluation.isTrue());
    }

    @Test
    void givenDescriptionNameAndSupplier_whenOfName_thenValuesInNameKept() {

        final Description name = ConditionName.of("isCarriedBy", "Frodo");

        assertEquals(name, Expressions.of(name, () -> true).evaluate(defaults()).name());
    }
}
