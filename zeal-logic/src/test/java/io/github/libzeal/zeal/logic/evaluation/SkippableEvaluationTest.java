package io.github.libzeal.zeal.logic.evaluation;

import io.github.libzeal.zeal.logic.TerminalExpression;
import io.github.libzeal.zeal.logic.Expressions;
import io.github.libzeal.zeal.logic.describe.Names;
import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Evaluated;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Skipped;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.SkippedCompound;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.SkippedTerminal;
import io.github.libzeal.zeal.logic.operator.AndExpression;
import io.github.libzeal.zeal.logic.test.TestExpressions;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SkippableEvaluationTest {

    private static final Evaluation DECIDER = TestExpressions.evaluation("decider", false);
    private static final TerminalExpression EXPRESSION = Expressions.of("skipped", () -> true);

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
            () -> Skipped.of(null, directCause)
        );
    }

    @Test
    void givenNullDirectCause_whenSkipped_thenExceptionThrown() {
        assertThrows(
            NullPointerException.class,
            () -> Skipped.of(EXPRESSION, null)
        );
    }

    @Test
    void givenDecider_whenSkipped_thenNameIsExpressionNameAndDirectCauseIsDecider() {

        final Skipped skipped = Skipped.of(EXPRESSION, SkipCause.of(DECIDER));

        assertEquals("skipped", skipped.name().text());
        assertEquals(List.of(DECIDER), skipped.directCause().decidedBy());
    }

    @Test
    void givenTerminalExpression_whenSkipped_thenSkippedTerminal() {

        final SkipCause cause = SkipCause.of(DECIDER);

        assertEquals(new SkippedTerminal(EXPRESSION, cause), Skipped.of(EXPRESSION, cause));
    }

    @Test
    void givenCompoundExpression_whenSkipped_thenSkippedCompound() {

        final AndExpression compound = AndExpression.named(Names.of("compound"), List.of(EXPRESSION));
        final SkipCause cause = SkipCause.of(DECIDER);

        assertEquals(new SkippedCompound(compound, cause), Skipped.of(compound, cause));
    }

    @Test
    void givenNestedExpressions_whenChildren_thenEachCausedByItsParentAndDecidedByDecider() {

        final Expression inner = AndExpression.named(Names.of("inner"), List.of(EXPRESSION));
        final AndExpression outer = AndExpression.named(Names.of("outer"), List.of(EXPRESSION, inner));
        final SkippedCompound skipped = new SkippedCompound(outer, SkipCause.of(DECIDER));

        final List<Skipped> children = skipped.children();
        final Skipped grandchild = assertInstanceOf(SkippedCompound.class, children.get(1)).children().getFirst();

        assertEquals(List.of(EXPRESSION, inner), children.stream().map(Skipped::expression).toList());
        assertEquals(new SkipCause.Inherited(skipped), children.get(0).directCause());
        assertEquals(new SkipCause.Inherited(skipped), children.get(1).directCause());
        assertEquals(new SkipCause.Inherited(children.get(1)), grandchild.directCause());
        assertEquals(List.of(DECIDER), grandchild.directCause().decidedBy());
    }
}
