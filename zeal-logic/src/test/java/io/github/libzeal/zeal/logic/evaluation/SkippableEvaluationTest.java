package io.github.libzeal.zeal.logic.evaluation;

import io.github.libzeal.zeal.logic.BooleanExpression;
import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Evaluated;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Skipped;
import io.github.libzeal.zeal.logic.operator.AndExpression;
import io.github.libzeal.zeal.logic.test.TestExpressions;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SkippableEvaluationTest {

    private static final Evaluation DECIDER = TestExpressions.evaluation("decider", false);
    private static final Expression EXPRESSION = new BooleanExpression("skipped", () -> true);

    @Test
    void givenNullEvaluation_whenEvaluated_thenExceptionThrown() {
        assertThrows(
            NullPointerException.class,
            () -> new Evaluated(null)
        );
    }

    @Test
    void givenEvaluation_whenEvaluated_thenDelegatesToEvaluation() {

        final Evaluated evaluated = new Evaluated(DECIDER);

        assertEquals(DECIDER.name(), evaluated.name());
        assertSame(DECIDER, evaluated.evaluation());
    }

    @Test
    void givenNullExpression_whenSkipped_thenExceptionThrown() {

        final SkipCause directCause = SkipCause.of(DECIDER);

        assertThrows(
            NullPointerException.class,
            () -> new Skipped(null, directCause)
        );
    }

    @Test
    void givenNullDirectCause_whenSkipped_thenExceptionThrown() {
        assertThrows(
            NullPointerException.class,
            () -> new Skipped(EXPRESSION, null)
        );
    }

    @Test
    void givenDecider_whenSkipped_thenNameIsExpressionNameAndDirectCauseIsDecider() {

        final Skipped skipped = new Skipped(EXPRESSION, SkipCause.of(DECIDER));

        assertEquals("skipped", skipped.name());
        assertEquals(List.of(DECIDER), skipped.directCause().decidedBy());
    }

    @Test
    void givenTerminalExpression_whenChildren_thenEmpty() {
        assertEquals(List.of(), new Skipped(EXPRESSION, SkipCause.of(DECIDER)).children());
    }

    @Test
    void givenNestedExpressions_whenChildren_thenEachCausedByItsParentAndDecidedByDecider() {

        final Expression inner = new AndExpression("inner", List.of(EXPRESSION));
        final Expression outer = new AndExpression("outer", List.of(EXPRESSION, inner));
        final Skipped skipped = new Skipped(outer, SkipCause.of(DECIDER));

        final List<Skipped> children = skipped.children();
        final Skipped grandchild = children.get(1).children().getFirst();

        assertEquals(List.of(EXPRESSION, inner), children.stream().map(Skipped::expression).toList());
        assertEquals(new SkipCause.Inherited(skipped), children.get(0).directCause());
        assertEquals(new SkipCause.Inherited(skipped), children.get(1).directCause());
        assertEquals(new SkipCause.Inherited(children.get(1)), grandchild.directCause());
        assertEquals(List.of(DECIDER), grandchild.directCause().decidedBy());
    }
}
