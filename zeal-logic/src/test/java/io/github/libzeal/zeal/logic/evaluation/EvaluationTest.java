package io.github.libzeal.zeal.logic.evaluation;

import io.github.libzeal.zeal.logic.test.TestExpressions;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class EvaluationTest {

    @Test
    void givenSelfCause_whenCauseTraces_thenTraceContainsOnlyEvaluation() {

        final Evaluation evaluation = TestExpressions.evaluation("a", false);

        assertEquals(List.of(new Cause.Trace(List.of(evaluation))), evaluation.cause().traces());
    }

    @Test
    void givenSelfCause_whenRootCauses_thenEvaluationReturned() {

        final Evaluation evaluation = TestExpressions.evaluation("a", false);

        assertSame(evaluation, evaluation.cause().rootCauses().getFirst());
        assertEquals(1, evaluation.cause().rootCauses().size());
    }

    @Test
    void givenSingleDelegatedCause_whenCauseTraces_thenTraceEndsAtCause() {

        final Evaluation child = TestExpressions.evaluation("child", false);
        final Evaluation parent = compound("parent", DirectCause.of(child), child);

        assertEquals(List.of(new Cause.Trace(List.of(parent, child))), parent.cause().traces());
        assertSame(child, parent.cause().rootCauses().getFirst());
    }

    @Test
    void givenMultipleDelegatedCauses_whenCauseTraces_thenOneTracePerCauseInOrder() {

        final Evaluation first = TestExpressions.evaluation("first", false);
        final Evaluation second = TestExpressions.evaluation("second", false);
        final Evaluation parent = compound("parent", DirectCause.of(List.of(first, second)), first, second);

        assertEquals(
                List.of(
                        new Cause.Trace(List.of(parent, first)),
                        new Cause.Trace(List.of(parent, second))
                ),
                parent.cause().traces()
        );
        assertEquals(List.of(first, second), parent.cause().rootCauses());
    }

    @Test
    void givenNestedDelegatedCauses_whenCauseTraces_thenTracesBranchAtEachLevel() {

        final Evaluation a = TestExpressions.evaluation("a", false);
        final Evaluation b = TestExpressions.evaluation("b", false);
        final Evaluation c = TestExpressions.evaluation("c", false);
        final Evaluation inner = compound("inner", DirectCause.of(List.of(a, b)), a, b);
        final Evaluation outer = compound("outer", DirectCause.of(List.of(inner, c)), inner, c);

        final List<String> traces = outer.cause().traces()
                .stream()
                .map(Cause.Trace::toString)
                .toList();

        assertEquals(List.of("outer -> inner -> a", "outer -> inner -> b", "outer -> c"), traces);
        assertEquals(List.of(a, b, c), outer.cause().rootCauses());
    }

    private static Evaluation compound(final String name, final DirectCause cause, final Evaluation... children) {
        return TestExpressions.compound(false, name, cause, children);
    }
}
