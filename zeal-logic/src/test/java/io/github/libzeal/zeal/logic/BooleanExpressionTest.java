package io.github.libzeal.zeal.logic;

import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import org.junit.jupiter.api.Test;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static io.github.libzeal.zeal.logic.test.CauseAssertions.*;
import static io.github.libzeal.zeal.logic.test.NamedExpressions.*;
import static org.junit.jupiter.api.Assertions.*;

class BooleanExpressionTest {

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    @Test
    void givenNullName_whenConstruct_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> new BooleanExpression(null, () -> true)
        );
    }

    @Test
    void givenNullSupplier_whenConstruct_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> new BooleanExpression(ConditionName.of("foo"), null)
        );
    }

    @Test
    void givenNullSupplier_whenConstructWithDefaultName_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> new BooleanExpression(null)
        );
    }

    @Test
    void givenValidSupplier_whenConstructWithDefaultName_thenNameIsDefault() {
        assertEquals(Expression.DEFAULT_NAME, new BooleanExpression(() -> true).name());
    }

    // -------------------------------------------------------------------------
    // name
    // -------------------------------------------------------------------------

    @Test
    void givenName_whenName_thenNameIsCorrect() {
        assertEquals("foo", new BooleanExpression(ConditionName.of("foo"), () -> true).name().toString());
    }

    // -------------------------------------------------------------------------
    // evaluate
    // -------------------------------------------------------------------------

    @Test
    void givenTrueTerminal_whenEvaluate_thenCauseIsSelf() {

        final Evaluation evaluation = t("t").evaluate(defaults());

        assertTrue(evaluation.isTrue());
        assertCauseIsSelf(evaluation);
        assertTraces(evaluation, "t");
        assertRootCauses(evaluation, evaluation);
    }

    @Test
    void givenFalseTerminal_whenEvaluate_thenCauseIsSelf() {

        final Evaluation evaluation = f("f").evaluate(defaults());

        assertFalse(evaluation.isTrue());
        assertCauseIsSelf(evaluation);
        assertTraces(evaluation, "f");
        assertRootCauses(evaluation, evaluation);
    }
}
