package io.github.libzeal.zeal.logic.evaluation;

import io.github.libzeal.zeal.logic.test.TestExpressions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SkipCauseTest {

    private static final Evaluation FIRST = TestExpressions.evaluation("first", false);
    private static final Evaluation SECOND = TestExpressions.evaluation("second", false);

    // -------------------------------------------------------------------------
    // of
    // -------------------------------------------------------------------------

    @Test
    void givenEvaluations_whenOf_thenDecidedByEvaluations() {
        assertEquals(List.of(FIRST), SkipCause.of(FIRST).decidedBy());
        assertEquals(List.of(FIRST, SECOND), SkipCause.of(List.of(FIRST, SECOND)).decidedBy());
    }

    @Test
    void givenNoEvaluations_whenOf_thenExceptionThrown() {

        final List<Evaluation> evaluations = List.of();

        assertThrows(IllegalArgumentException.class, () -> SkipCause.of(evaluations));
    }

    @Test
    void givenMutableEvaluations_whenOf_thenEvaluationsAreCopied() {

        final List<Evaluation> evaluations = new ArrayList<>(List.of(FIRST));
        final SkipCause cause = SkipCause.of(evaluations);

        evaluations.add(SECOND);

        assertEquals(List.of(FIRST), cause.decidedBy());
    }

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    @Test
    void givenNull_whenConstruct_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> SkipCause.of((Evaluation) null));
        assertThrows(NullPointerException.class, () -> new SkipCause.Decided(null));
        assertThrows(NullPointerException.class, () -> new SkipCause.Inherited(null));
    }
}
