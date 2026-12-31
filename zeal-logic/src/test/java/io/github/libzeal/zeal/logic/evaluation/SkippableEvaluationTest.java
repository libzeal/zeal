package io.github.libzeal.zeal.logic.evaluation;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.Expressions;
import io.github.libzeal.zeal.logic.TerminalExpression;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Evaluated;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Skipped;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.SkippedCompound;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.SkippedTerminal;
import io.github.libzeal.zeal.logic.operator.AndExpression;
import io.github.libzeal.zeal.logic.test.TestExpressions;
import io.github.libzeal.zeal.logic.unary.UnaryAndExpression;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class SkippableEvaluationTest {

    private static final Evaluation DECIDER = TestExpressions.evaluation("decider", false);
    private static final TerminalExpression EXPRESSION = Expressions.of("skipped", () -> true);

    // -------------------------------------------------------------------------
    // Evaluated
    // -------------------------------------------------------------------------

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

    // -------------------------------------------------------------------------
    // Skipped.of
    // -------------------------------------------------------------------------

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

        assertEquals("skipped", skipped.name().toString());
        assertEquals(List.of(DECIDER), skipped.directCause().decidedBy());
    }

    @Test
    void givenTerminalExpression_whenSkipped_thenSkippedTerminal() {

        final SkipCause cause = SkipCause.of(DECIDER);

        assertEquals(new SkippedTerminal(EXPRESSION.name(), cause), Skipped.of(EXPRESSION, cause));
    }

    @Test
    void givenCompoundExpression_whenSkipped_thenSkippedCompound() {

        final AndExpression compound = AndExpression.named(ConditionName.of("compound"), List.of(EXPRESSION));
        final SkipCause cause = SkipCause.of(DECIDER);

        final SkippedCompound skipped = assertInstanceOf(SkippedCompound.class, Skipped.of(compound, cause));

        assertEquals("compound", skipped.name().toString());
        assertSame(cause, skipped.directCause());
    }

    @Test
    void givenSharedChildren_whenSkipped_thenCopiedComparedAndMaskedQuickly() {

        Expression shared = EXPRESSION;

        for (int i = 0; i < Expression.MAXIMUM_DEPTH; i++) {
            shared = AndExpression.named(ConditionName.of("level"), List.of(shared, shared));
        }

        final Expression expression = shared;
        final SkipCause cause = SkipCause.of(DECIDER);

        assertTimeoutPreemptively(Duration.ofSeconds(5), () -> {

            final Skipped a = Skipped.of(expression, cause);
            final Skipped b = Skipped.of(expression, cause);

            assertEquals(a, b);
            assertEquals(a.hashCode(), b.hashCode());
            assertEquals(a, a.masked(cause));
        });
    }

    // -------------------------------------------------------------------------
    // name
    // -------------------------------------------------------------------------

    @Test
    void givenExpressionChangesAfterSkipped_whenName_thenUnchanged() {

        final List<Expression> children = new ArrayList<>(List.of(EXPRESSION));
        final Skipped skipped = Skipped.of(new ChangingExpression(children), SkipCause.of(DECIDER));

        children.add(EXPRESSION);

        assertEquals("has1", skipped.name().toString());
    }

    // -------------------------------------------------------------------------
    // equals
    // -------------------------------------------------------------------------

    @Test
    void givenSameStructure_whenEquals_thenEqualWithSameHashCode() {

        final SkipCause cause = SkipCause.of(DECIDER);
        final Skipped a = Skipped.of(compound("a", "b"), cause);
        final Skipped b = Skipped.of(compound("a", "b"), cause);

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void givenDifferences_whenEquals_thenNotEqual() {

        final Skipped skipped = Skipped.of(compound("a", "b"), SkipCause.of(DECIDER));
        final Evaluation otherDecider = TestExpressions.evaluation("other", false);

        assertNotEquals(skipped, Skipped.of(compound("a", "c"), SkipCause.of(DECIDER)));
        assertNotEquals(skipped, Skipped.of(compound("a", "b"), SkipCause.of(otherDecider)));
        assertNotEquals(skipped, Skipped.of(EXPRESSION, SkipCause.of(DECIDER)));
    }

    // -------------------------------------------------------------------------
    // toString
    // -------------------------------------------------------------------------

    @Test
    void givenCompound_whenToString_thenNameIncluded() {
        assertTrue(Skipped.of(compound("a"), SkipCause.of(DECIDER)).toString().startsWith("SkippedCompound[name=compound, "));
    }

    // -------------------------------------------------------------------------
    // masked
    // -------------------------------------------------------------------------

    @Test
    void givenValuesInNames_whenMasked_thenHiddenAndCausedBySuppliedCause() {

        final Expression child = Expressions.of(ConditionName.of("child", "mellon"), () -> true);
        final AndExpression parent = AndExpression.named(ConditionName.of("parent", "mellon"), List.of(child));
        final Evaluation other = TestExpressions.evaluation("other", false);
        final SkippedCompound masked = assertInstanceOf(
                SkippedCompound.class,
                Skipped.of(parent, SkipCause.of(DECIDER)).masked(SkipCause.of(other))
        );

        assertEquals("parent[(secret)]", masked.name().toString());
        assertEquals("child[(secret)]", masked.children().getFirst().name().toString());
        assertSame(other, masked.children().getFirst().directCause().decidedBy().getFirst());
    }

    // -------------------------------------------------------------------------
    // children
    // -------------------------------------------------------------------------

    @Test
    void givenNestedExpressions_whenChildren_thenEachCausedByItsParentAndDecidedByDecider() {

        final Expression inner = AndExpression.named(ConditionName.of("inner"), List.of(EXPRESSION));
        final AndExpression outer = AndExpression.named(ConditionName.of("outer"), List.of(EXPRESSION, inner));
        final SkippedCompound skipped =
                assertInstanceOf(SkippedCompound.class, Skipped.of(outer, SkipCause.of(DECIDER)));

        final List<Skipped> children = skipped.children();
        final Skipped grandchild = assertInstanceOf(SkippedCompound.class, children.get(1)).children().getFirst();

        assertEquals(List.of(EXPRESSION.name(), inner.name()), children.stream().map(Skipped::name).toList());
        assertEquals(new SkipCause.Inherited(skipped), children.get(0).directCause());
        assertEquals(new SkipCause.Inherited(skipped), children.get(1).directCause());
        assertEquals(new SkipCause.Inherited(children.get(1)), grandchild.directCause());
        assertEquals(List.of(DECIDER), grandchild.directCause().decidedBy());
    }

    @Test
    void givenExpressionChangesAfterSkipped_whenChildren_thenUnchanged() {

        final List<Expression> children = new ArrayList<>(List.of(EXPRESSION));
        final Expression expression = new ChangingExpression(children);
        final SkippedCompound skipped =
                assertInstanceOf(SkippedCompound.class, Skipped.of(expression, SkipCause.of(DECIDER)));

        children.add(EXPRESSION);

        assertEquals(1, skipped.children().size());
    }

    // -------------------------------------------------------------------------
    // outline
    // -------------------------------------------------------------------------

    @Test
    void givenCompoundExpression_whenOutline_thenOutlineOfExpression() {

        final AndExpression expression = AndExpression.named(ConditionName.of("compound"), List.of(EXPRESSION));
        final SkippedCompound skipped =
                assertInstanceOf(SkippedCompound.class, Skipped.of(expression, SkipCause.of(DECIDER)));

        assertEquals(ExpressionOutline.of(expression), skipped.outline());
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private static Expression compound(final String... children) {
        return AndExpression.named(
                ConditionName.of("compound"),
                Stream.of(children).<Expression>map(name -> Expressions.of(name, () -> true)).toList()
        );
    }

    private static final class ChangingExpression extends UnaryAndExpression<String> {

        private final List<Expression> children;

        private ChangingExpression(final List<Expression> children) {
            this.children = children;
        }

        @Override
        public String subject() {
            return "Frodo";
        }

        @Override
        public Description name() {
            return ConditionName.of("has" + children.size());
        }

        @Override
        public List<Expression> children() {
            return children;
        }
    }
}
