package io.github.libzeal.zeal.report.describe;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.evaluation.Cause;
import io.github.libzeal.zeal.logic.evaluation.CompoundEvaluation;
import io.github.libzeal.zeal.logic.evaluation.DirectCause;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.SkipCause;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Evaluated;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Skipped;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.SkippedCompound;
import io.github.libzeal.zeal.logic.operator.Operators;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.Conditions;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static io.github.libzeal.zeal.report.test.NamedExpressions.*;
import static org.junit.jupiter.api.Assertions.*;

class DisplayNamesTest {

    // -------------------------------------------------------------------------
    // ofChildren
    // -------------------------------------------------------------------------

    private static SkippedCompound skipped(final Expression expression) {
        return (SkippedCompound) Skipped.of(expression, SkipCause.of(f("decider").evaluate(defaults())));
    }

    @Test
    void givenRepeatedNames_whenOfChildrenOfSkipped_thenRepeatsNumberedInOrder() {
        assertEquals(
                List.of("anyOf #1", "isNull", "anyOf #2"),
                texts(DisplayNames.ofChildren(skipped(or("OR", f("anyOf"), f("isNull"), f("anyOf")))))
        );
    }

    @Test
    void givenUniqueNames_whenOfChildrenOfSkipped_thenNamesUnchanged() {
        assertEquals(List.of("a", "b"), texts(DisplayNames.ofChildren(skipped(or("OR", f("a"), f("b"))))));
    }

    @Test
    void givenNoChildren_whenOfChildrenOfSkipped_thenEmpty() {
        assertEquals(List.of(), texts(DisplayNames.ofChildren(skipped(or("OR")))));
    }

    @Test
    void givenDuplicateSiblings_whenOfChildrenOfEvaluation_thenSiblingsNumbered() {

        final CompoundEvaluation evaluation = (CompoundEvaluation) or("OR", f("a"), f("a")).evaluate(defaults());

        assertEquals(List.of("a #1", "a #2"), texts(DisplayNames.ofChildren(evaluation)));
    }

    @Test
    void givenSameExpressionInstanceTwice_whenOfChildrenOfEvaluation_thenBothNumbered() {

        final Expression a = f("a");
        final CompoundEvaluation evaluation = (CompoundEvaluation) or("OR", a, a).evaluate(defaults());

        assertEquals(List.of("a #1", "a #2"), texts(DisplayNames.ofChildren(evaluation)));
    }

    @Test
    void givenSkippedSibling_whenOfChildrenOfEvaluation_thenSkippedSiblingNumbered() {

        final CompoundEvaluation evaluation = (CompoundEvaluation) and("AND", f("a"), t("a")).evaluate(defaults());

        assertEquals(List.of("a #1", "a #2"), texts(DisplayNames.ofChildren(evaluation)));
    }

    @Test
    void givenNamesWithSameTextButDifferentParts_whenOfChildren_thenNumbered() {

        final Condition<Integer> withValue = Conditions.of(ConditionName.of("isEqualTo", 5), i -> false);
        final Condition<Integer> withText = Conditions.of("isEqualTo[5]", i -> false);
        final CompoundEvaluation evaluation = Operators.or(withValue.bind(1), withText.bind(1)).evaluate(defaults());

        assertEquals(List.of("isEqualTo[5] #1", "isEqualTo[5] #2"), texts(DisplayNames.ofChildren(evaluation)));
    }

    @Test
    void givenNumberedName_whenOfChildren_thenValuesInNameKept() {

        final Condition<Integer> condition = Conditions.of(ConditionName.of("isEqualTo", 5), i -> false);
        final CompoundEvaluation evaluation = Operators.or(condition.bind(1), condition.bind(1)).evaluate(defaults());

        assertEquals(ConditionName.of("isEqualTo", 5).phrase().literal(" #1"), DisplayNames.ofChildren(evaluation).getFirst());
    }

    @Test
    void givenManyUniqueSiblings_whenOfChildrenOfEvaluation_thenNamesUnchanged() {

        final Expression[] children = new Expression[20];

        for (int i = 0; i < children.length; i++) {
            children[i] = f("hobbit " + i);
        }

        final CompoundEvaluation evaluation = (CompoundEvaluation) or("OR", children).evaluate(defaults());

        assertEquals("hobbit 19", texts(DisplayNames.ofChildren(evaluation)).getLast());
    }

    @Test
    void givenManySiblingsWithRepeatedName_whenOfChildrenOfEvaluation_thenRepeatsNumbered() {

        final Expression[] children = new Expression[20];

        for (int i = 0; i < children.length; i++) {
            children[i] = f(i == 19 ? "hobbit 0" : "hobbit " + i);
        }

        final CompoundEvaluation evaluation = (CompoundEvaluation) or("OR", children).evaluate(defaults());

        assertEquals("hobbit 0 #1", texts(DisplayNames.ofChildren(evaluation)).getFirst());
        assertEquals("hobbit 0 #2", texts(DisplayNames.ofChildren(evaluation)).getLast());
    }

    // -------------------------------------------------------------------------
    // ofTrace
    // -------------------------------------------------------------------------

    private static Cause.Trace firstTraceOf(final Evaluation evaluation) {
        return evaluation.cause().traces().getFirst();
    }

    @Test
    void givenSingleEvaluationTrace_whenOfTrace_thenEvaluationKeepsItsName() {
        assertEquals(List.of("a"), texts(DisplayNames.ofTrace(firstTraceOf(f("a").evaluate(defaults())))));
    }

    @Test
    void givenRootCauseIsSecondOfDuplicateSiblings_whenOfTrace_thenRootCauseNumberedByPosition() {

        final Evaluation evaluation = and("AND", t("a"), f("a")).evaluate(defaults());

        assertEquals(List.of("AND", "a #2"), texts(DisplayNames.ofTrace(firstTraceOf(evaluation))));
    }

    @Test
    void givenSameExpressionInstanceTwice_whenOfTrace_thenRootCauseNumberedByPosition() {

        // Both children are evaluations of the same expression instance, so
        // they are only told apart by their positions
        final Expression a = not("a", f("x"));
        final Evaluation evaluation = or("OR", a, a).evaluate(defaults());

        assertEquals(List.of("OR", "a #1", "x"), texts(DisplayNames.ofTrace(firstTraceOf(evaluation))));
    }

    @Test
    void givenNestedTrace_whenOfTrace_thenEachEvaluationNamedAmongItsSiblings() {

        final Evaluation evaluation = and("AND", t("a"), and("a", t("b"), f("b"))).evaluate(defaults());

        assertEquals(List.of("AND", "a #2", "b #2"), texts(DisplayNames.ofTrace(firstTraceOf(evaluation))));
    }

    @Test
    void givenSameNameAtDifferentLevels_whenOfTrace_thenNotNumbered() {

        final Evaluation evaluation = and("a", not("NOT", t("a"))).evaluate(defaults());

        assertEquals(List.of("a", "NOT", "a"), texts(DisplayNames.ofTrace(firstTraceOf(evaluation))));
    }

    @Test
    void givenTraceWithEvaluationThatIsNotAChild_whenOfTrace_thenExceptionThrown() {

        final Cause.Trace trace = new Cause.Trace(List.of(t("a").evaluate(defaults()), t("b").evaluate(defaults())));

        assertThrows(IllegalArgumentException.class, () -> DisplayNames.ofTrace(trace));
    }

    @Test
    void givenTraceThroughCompoundWithoutTheNextEvaluation_whenOfTrace_thenIllegalArgumentExceptionThrown() {

        final Evaluation compound = and("AND", f("a")).evaluate(defaults());
        final Cause.Trace trace = new Cause.Trace(List.of(compound, f("b").evaluate(defaults())));

        assertThrows(IllegalArgumentException.class, () -> DisplayNames.ofTrace(trace));
    }

    @Test
    void givenSkippedSiblingBeforeRootCause_whenOfTrace_thenRootCauseNumberedByPosition() {

        final Evaluation cause = f("a").evaluate(defaults());
        final Evaluation evaluation = new CompoundEvaluation(
                false, ConditionName.of("GROUP"), cause.rationale(), null, DirectCause.of(cause),
                List.of(Skipped.of(t("a"), SkipCause.of(cause)), new Evaluated(cause))
        );

        assertEquals(List.of("GROUP", "a #2"), texts(DisplayNames.ofTrace(firstTraceOf(evaluation))));
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private static List<String> texts(final List<Description> names) {
        return names.stream()
                .map(Description::toString)
                .toList();
    }
}
