package io.github.libzeal.zeal.logic.evaluation;

import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class TerminalEvaluationTest {

    private static final String NAME = "foo";
    private static final Rationale RATIONALE = new SimpleRationale("expected", "actual");
    private static final Duration ELAPSED_TIME = Duration.ofMillis(7);

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    @Test
    void givenNullName_whenConstruct_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> new TerminalEvaluation(true, null, RATIONALE, ELAPSED_TIME)
        );
    }

    @Test
    void givenNullRationale_whenConstruct_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> new TerminalEvaluation(true, ConditionName.of(NAME), null, ELAPSED_TIME)
        );
    }

    @Test
    void givenNullDuration_whenConstruct_thenNoDuration() {
        assertEquals(Optional.empty(), new TerminalEvaluation(true, ConditionName.of(NAME), RATIONALE, null).duration());
    }

    @Test
    void givenTrueResult_whenConstruct_thenDataIsCorrect() {

        final TerminalEvaluation evaluation = new TerminalEvaluation(true, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME);

        assertTrue(evaluation.isTrue());
        assertFalse(evaluation.isFalse());
        assertEquals(NAME, evaluation.name().toString());
        assertEquals(RATIONALE, evaluation.rationale());
        assertEquals(Optional.of(ELAPSED_TIME), evaluation.duration());
        assertEquals(DirectCause.self(), evaluation.cause().direct());
    }

    @Test
    void givenFalseResult_whenConstruct_thenDataIsCorrect() {

        final TerminalEvaluation evaluation = new TerminalEvaluation(false, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME);

        assertFalse(evaluation.isTrue());
        assertTrue(evaluation.isFalse());
        assertEquals(DirectCause.self(), evaluation.cause().direct());
    }

    // -------------------------------------------------------------------------
    // equals
    // -------------------------------------------------------------------------

    @Test
    void givenMatchingEvaluations_whenEquals_thenEqual() {

        final TerminalEvaluation evaluation1 = new TerminalEvaluation(true, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME);
        final TerminalEvaluation evaluation2 = new TerminalEvaluation(true, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME);

        assertEquals(evaluation1, evaluation2);
        assertEquals(evaluation1.hashCode(), evaluation2.hashCode());
    }

    @Test
    void givenDifferentResults_whenEquals_thenNotEqual() {

        final TerminalEvaluation evaluation1 = new TerminalEvaluation(true, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME);
        final TerminalEvaluation evaluation2 = new TerminalEvaluation(false, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME);

        assertNotEquals(evaluation1, evaluation2);
    }

    @Test
    void givenDifferentParts_whenEquals_thenNotEqual() {

        final TerminalEvaluation evaluation = new TerminalEvaluation(true, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME);
        final Rationale otherRationale = new SimpleRationale("expected", "other");

        assertNotEquals(evaluation, new TerminalEvaluation(true, ConditionName.of("bar"), RATIONALE, ELAPSED_TIME));
        assertNotEquals(evaluation, new TerminalEvaluation(true, ConditionName.of(NAME), otherRationale, ELAPSED_TIME));
        assertNotEquals(evaluation, new TerminalEvaluation(true, ConditionName.of(NAME), RATIONALE, null));
        assertNotEquals(evaluation, new Object());
    }

    // -------------------------------------------------------------------------
    // toString
    // -------------------------------------------------------------------------

    @Test
    void whenToString_thenContainsParts() {

        final String string = new TerminalEvaluation(true, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME).toString();

        assertTrue(string.contains("isTrue=true"));
        assertTrue(string.contains(NAME));
        assertTrue(string.contains("duration=PT0.007S"));
    }

    // -------------------------------------------------------------------------
    // depth
    // -------------------------------------------------------------------------

    @Test
    void whenDepth_thenZero() {
        assertEquals(0, new TerminalEvaluation(true, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME).depth());
    }

    // -------------------------------------------------------------------------
    // size
    // -------------------------------------------------------------------------

    @Test
    void whenSize_thenOne() {
        assertEquals(1, new TerminalEvaluation(true, ConditionName.of(NAME), RATIONALE, ELAPSED_TIME).size());
    }
}
