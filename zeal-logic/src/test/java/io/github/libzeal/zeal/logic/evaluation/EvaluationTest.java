package io.github.libzeal.zeal.logic.evaluation;

import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.test.TestExpressions;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class EvaluationTest {

    @Test
    void givenSelfCause_whenCauseTraces_thenTraceContainsOnlyEvaluation() {

        final Evaluation evaluation = terminal("a");

        assertEquals(List.of(new Cause.Trace(List.of(evaluation))), evaluation.cause().traces());
    }

    @Test
    void givenSelfCause_whenRootCauses_thenEvaluationReturned() {

        final Evaluation evaluation = terminal("a");

        assertSame(evaluation, evaluation.cause().rootCauses().getFirst());
        assertEquals(1, evaluation.cause().rootCauses().size());
    }

    @Test
    void givenSingleDelegatedCause_whenCauseTraces_thenTraceEndsAtCause() {

        final Evaluation child = terminal("child");
        final Evaluation parent = compound("parent", DirectCause.of(child), child);

        assertEquals(List.of(new Cause.Trace(List.of(parent, child))), parent.cause().traces());
        assertSame(child, parent.cause().rootCauses().getFirst());
    }

    @Test
    void givenMultipleDelegatedCauses_whenCauseTraces_thenOneTracePerCauseInOrder() {

        final Evaluation first = terminal("first");
        final Evaluation second = terminal("second");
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

        final Evaluation a = terminal("a");
        final Evaluation b = terminal("b");
        final Evaluation c = terminal("c");
        final Evaluation inner = compound("inner", DirectCause.of(List.of(a, b)), a, b);
        final Evaluation outer = compound("outer", DirectCause.of(List.of(inner, c)), inner, c);

        final List<String> traces = outer.cause().traces()
                .stream()
                .map(Cause.Trace::toString)
                .toList();

        assertEquals(List.of("outer -> inner -> a", "outer -> inner -> b", "outer -> c"), traces);
        assertEquals(List.of(a, b, c), outer.cause().rootCauses());
    }

    private static Evaluation terminal(final String name) {
        return new TerminalEvaluation(false, ConditionName.of(name), new SimpleRationale("expected", "actual"), Duration.ZERO);
    }

    private static Evaluation compound(final String name, final DirectCause cause, final Evaluation... children) {
        return TestExpressions.compound(false, name, cause, children);
    }
}
