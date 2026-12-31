package io.github.libzeal.zeal.logic.unary;

import io.github.libzeal.zeal.logic.CompoundExpression;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.evaluation.CompoundEvaluation;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.Rationale;
import io.github.libzeal.zeal.logic.operator.AndExpression;
import io.github.libzeal.zeal.logic.test.TestExpressions;
import io.github.libzeal.zeal.logic.unary.ObservableUnaryExpression.Hints;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;

class UnaryCompoundAdapterTest {

    private static final CompoundExpression DELEGATE = AndExpression.named(
            ConditionName.of("fellowship"),
            List.of(TestExpressions.expression("Frodo", false))
    );
    private static final UnaryCompoundAdapter<String> ADAPTER = new UnaryCompoundAdapter<>("Frodo", DELEGATE);

    // -------------------------------------------------------------------------
    // name
    // -------------------------------------------------------------------------

    @Test
    void whenName_thenNameOfDelegate() {
        assertSame(DELEGATE.name(), ADAPTER.name());
    }

    // -------------------------------------------------------------------------
    // children
    // -------------------------------------------------------------------------

    @Test
    void whenChildren_thenChildrenOfDelegate() {
        assertEquals(DELEGATE.children(), ADAPTER.children());
    }

    // -------------------------------------------------------------------------
    // evaluate
    // -------------------------------------------------------------------------

    @Test
    void givenNoHints_whenEvaluate_thenEvaluationOfDelegate() {
        assertEquals(DELEGATE.evaluate(defaults()), ADAPTER.evaluate(defaults()));
    }

    @Test
    void givenHints_whenEvaluate_thenOnlyHintsReplaced() {

        final Hints<String, CompoundEvaluation> hints =
                new Hints<>(context -> Statement.of("Not in the fellowship"), null, null, null);
        final Evaluation evaluation = new UnaryCompoundAdapter<>("Frodo", DELEGATE, hints).evaluate(defaults());
        final Rationale rationale = DELEGATE.evaluate(defaults()).rationale();

        assertFalse(evaluation.isTrue());
        assertEquals(rationale.expected(), evaluation.rationale().expected());
        assertEquals(rationale.actual(), evaluation.rationale().actual());
        assertEquals("Not in the fellowship", evaluation.rationale().hint().orElseThrow().toString());
    }

    // -------------------------------------------------------------------------
    // toString
    // -------------------------------------------------------------------------

    @Test
    void whenToString_thenSubjectLeftOut() {
        assertEquals("UnaryCompoundAdapter[delegate=" + DELEGATE + "]", ADAPTER.toString());
    }
}
