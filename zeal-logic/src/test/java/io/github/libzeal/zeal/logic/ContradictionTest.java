package io.github.libzeal.zeal.logic;

import io.github.libzeal.zeal.logic.evaluation.DirectCause;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.Rationale;
import io.github.libzeal.zeal.logic.operator.Operators;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Optional;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static io.github.libzeal.zeal.logic.test.Assertions.assertDepthFirstTraversalIsTerminal;
import static io.github.libzeal.zeal.logic.test.Assertions.assertRationaleEquals;
import static org.junit.jupiter.api.Assertions.*;

class ContradictionTest {

    private static final String FALSE = "false";
    private Contradiction contradiction;

    @BeforeEach
    void setUp() {
        contradiction = new Contradiction();
    }

    // -------------------------------------------------------------------------
    // name
    // -------------------------------------------------------------------------

    @Test
    void givenDefaults_whenName_thenNameIsCorrect() {
        assertEquals(Contradiction.NAME, contradiction.name());
    }

    // -------------------------------------------------------------------------
    // evaluate
    // -------------------------------------------------------------------------

    @Test
    void givenDefault_whenEvaluate_thenEvaluationIsCorrect() {

        final Evaluation evaluation = contradiction.evaluate(defaults());
        final Rationale rationale = evaluation.rationale();

        assertFalse(evaluation.isTrue());
        assertEquals(Contradiction.NAME, evaluation.name());
        assertRationaleEquals(rationale, FALSE, FALSE);
        assertEquals(DirectCause.self(), evaluation.cause().direct());
        assertDepthFirstTraversalIsTerminal(evaluation);
    }

    @Test
    void givenDefault_whenEvaluateTwice_thenDistinctEvaluationsReturned() {
        assertNotSame(contradiction.evaluate(defaults()), contradiction.evaluate(defaults()));
    }

    @Test
    void givenTimingOff_whenEvaluate_thenNoDuration() {
        assertEquals(Optional.empty(), contradiction.evaluate(defaults().withTimingOff()).duration());
    }

    @Test
    void givenTimingOn_whenEvaluate_thenDurationIsZero() {
        assertEquals(Optional.of(Duration.ZERO), contradiction.evaluate(defaults().withTimingOn()).duration());
    }

    // -------------------------------------------------------------------------
    // equals
    // -------------------------------------------------------------------------

    @Test
    void givenTwoContradictions_whenEquals_thenEqual() {

        final Contradiction other = new Contradiction();

        assertNotSame(contradiction, other);
        assertEquals(contradiction, other);
        assertEquals(contradiction.hashCode(), other.hashCode());
    }

    @Test
    void givenTautology_whenEquals_thenNotEqual() {
        assertNotEquals(contradiction, new Tautology());
    }

    @Test
    void givenCompoundsOfContradictions_whenEquals_thenEqual() {
        assertEquals(
                Operators.or(new Contradiction()),
                Operators.or(new Contradiction())
        );
    }
}
