package io.github.libzeal.zeal.logic.format;

import io.github.libzeal.zeal.logic.CompoundExpression;
import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.evaluation.Cause;
import io.github.libzeal.zeal.logic.evaluation.CompoundEvaluation;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.SkipCause;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.SkippedCompound;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.github.libzeal.zeal.logic.test.NamedExpressions.*;
import static org.junit.jupiter.api.Assertions.*;

class DisplayNamesTest {

    // ------------------------------------------------------------------------
    // DisplayNames#ofChildren(SkippedCompound)
    // ------------------------------------------------------------------------

    @Test
    void givenRepeatedNames_whenOfChildrenOfSkipped_thenRepeatsNumberedInOrder() {
        assertEquals(
                List.of("anyOf #1", "isNull", "anyOf #2"),
                DisplayNames.ofChildren(skipped(or("OR", f("anyOf"), f("isNull"), f("anyOf"))))
        );
    }

    @Test
    void givenUniqueNames_whenOfChildrenOfSkipped_thenNamesUnchanged() {
        assertEquals(List.of("a", "b"), DisplayNames.ofChildren(skipped(or("OR", f("a"), f("b")))));
    }

    @Test
    void givenNoChildren_whenOfChildrenOfSkipped_thenEmpty() {
        assertEquals(List.of(), DisplayNames.ofChildren(skipped(or("OR"))));
    }

    // ------------------------------------------------------------------------
    // DisplayNames#ofChildren(CompoundEvaluation)
    // ------------------------------------------------------------------------

    @Test
    void givenDuplicateSiblings_whenOfChildrenOfEvaluation_thenSiblingsNumbered() {

        final CompoundEvaluation evaluation = (CompoundEvaluation) or("OR", f("a"), f("a")).evaluate();

        assertEquals(List.of("a #1", "a #2"), DisplayNames.ofChildren(evaluation));
    }

    @Test
    void givenSameExpressionInstanceTwice_whenOfChildrenOfEvaluation_thenBothNumbered() {

        final Expression a = f("a");
        final CompoundEvaluation evaluation = (CompoundEvaluation) or("OR", a, a).evaluate();

        assertEquals(List.of("a #1", "a #2"), DisplayNames.ofChildren(evaluation));
    }

    @Test
    void givenSkippedSibling_whenOfChildrenOfEvaluation_thenSkippedSiblingNumbered() {

        final CompoundEvaluation evaluation = (CompoundEvaluation) and("AND", f("a"), t("a")).evaluate();

        assertEquals(List.of("a #1", "a #2"), DisplayNames.ofChildren(evaluation));
    }

    // ------------------------------------------------------------------------
    // DisplayNames#ofTrace
    // ------------------------------------------------------------------------

    @Test
    void givenSingleEvaluationTrace_whenOfTrace_thenEvaluationKeepsItsName() {
        assertEquals(List.of("a"), DisplayNames.ofTrace(firstTraceOf(f("a").evaluate())));
    }

    @Test
    void givenRootCauseIsSecondOfDuplicateSiblings_whenOfTrace_thenRootCauseNumberedByPosition() {

        final Evaluation evaluation = and("AND", t("a"), f("a")).evaluate();

        assertEquals(List.of("AND", "a #2"), DisplayNames.ofTrace(firstTraceOf(evaluation)));
    }

    @Test
    void givenSameExpressionInstanceTwice_whenOfTrace_thenRootCauseNumberedByPosition() {

        // Both children are evaluations of the same expression instance, so
        // they are only told apart by their positions
        final Expression a = not("a", f("x"));
        final Evaluation evaluation = or("OR", a, a).evaluate();

        assertEquals(List.of("OR", "a #1", "x"), DisplayNames.ofTrace(firstTraceOf(evaluation)));
    }

    @Test
    void givenNestedTrace_whenOfTrace_thenEachEvaluationNamedAmongItsSiblings() {

        final Evaluation evaluation = and("AND", t("a"), and("a", t("b"), f("b"))).evaluate();

        assertEquals(List.of("AND", "a #2", "b #2"), DisplayNames.ofTrace(firstTraceOf(evaluation)));
    }

    @Test
    void givenSameNameAtDifferentLevels_whenOfTrace_thenNotNumbered() {

        final Evaluation evaluation = and("a", not("NOT", t("a"))).evaluate();

        assertEquals(List.of("a", "NOT", "a"), DisplayNames.ofTrace(firstTraceOf(evaluation)));
    }

    @Test
    void givenTraceWithEvaluationThatIsNotAChild_whenOfTrace_thenExceptionThrown() {

        final Cause.Trace trace = new Cause.Trace(List.of(t("a").evaluate(), t("b").evaluate()));

        assertThrows(IllegalArgumentException.class, () -> DisplayNames.ofTrace(trace));
    }

    private static SkippedCompound skipped(final Expression expression) {
        return new SkippedCompound((CompoundExpression) expression, SkipCause.of(f("decider").evaluate()));
    }

    private static Cause.Trace firstTraceOf(final Evaluation evaluation) {
        return evaluation.cause().traces().getFirst();
    }

    @Test
    void givenTraceThroughCompoundWithoutTheNextEvaluation_whenOfTrace_thenIllegalArgumentExceptionThrown() {

        final Evaluation compound = and("AND", f("a")).evaluate();
        final Cause.Trace trace = new Cause.Trace(List.of(compound, f("b").evaluate()));

        assertThrows(IllegalArgumentException.class, () -> DisplayNames.ofTrace(trace));
    }

    @Test
    void givenManyUniqueSiblings_whenOfChildrenOfEvaluation_thenNamesUnchanged() {

        final Expression[] children = new Expression[20];

        for (int i = 0; i < children.length; i++) {
            children[i] = f("hobbit " + i);
        }

        final CompoundEvaluation evaluation = (CompoundEvaluation) or("OR", children).evaluate();

        assertEquals("hobbit 19", DisplayNames.ofChildren(evaluation).getLast());
    }

    @Test
    void givenManySiblingsWithRepeatedName_whenOfChildrenOfEvaluation_thenRepeatsNumbered() {

        final Expression[] children = new Expression[20];

        for (int i = 0; i < children.length; i++) {
            children[i] = f(i == 19 ? "hobbit 0" : "hobbit " + i);
        }

        final CompoundEvaluation evaluation = (CompoundEvaluation) or("OR", children).evaluate();

        assertEquals("hobbit 0 #1", DisplayNames.ofChildren(evaluation).getFirst());
        assertEquals("hobbit 0 #2", DisplayNames.ofChildren(evaluation).getLast());
    }
}
