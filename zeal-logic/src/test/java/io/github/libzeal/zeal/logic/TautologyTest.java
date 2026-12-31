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

class TautologyTest {

    private static final String TRUE = "true";
    private Tautology tautology;

    @BeforeEach
    void setUp() {
        tautology = new Tautology();
    }

    // -------------------------------------------------------------------------
    // name
    // -------------------------------------------------------------------------

    @Test
    void givenDefaults_whenName_thenNameIsCorrect() {
        assertEquals(Tautology.NAME, tautology.name());
    }

    // -------------------------------------------------------------------------
    // evaluate
    // -------------------------------------------------------------------------

    @Test
    void givenDefault_whenEvaluate_thenEvaluationIsCorrect() {

        final Evaluation evaluation = tautology.evaluate(defaults());
        final Rationale rationale = evaluation.rationale();

        assertTrue(evaluation.isTrue());
        assertEquals(Tautology.NAME, evaluation.name());
        assertRationaleEquals(rationale, TRUE, TRUE);
        assertEquals(DirectCause.self(), evaluation.cause().direct());
        assertDepthFirstTraversalIsTerminal(evaluation);
    }

    @Test
    void givenDefault_whenEvaluateTwice_thenDistinctEvaluationsReturned() {
        assertNotSame(tautology.evaluate(defaults()), tautology.evaluate(defaults()));
    }

    @Test
    void givenTimingOff_whenEvaluate_thenNoDuration() {
        assertEquals(Optional.empty(), tautology.evaluate(defaults().withTimingOff()).duration());
    }

    @Test
    void givenTimingOn_whenEvaluate_thenDurationIsZero() {
        assertEquals(Optional.of(Duration.ZERO), tautology.evaluate(defaults().withTimingOn()).duration());
    }

    // -------------------------------------------------------------------------
    // equals
    // -------------------------------------------------------------------------

    @Test
    void givenTwoTautologies_whenEquals_thenEqual() {

        final Tautology other = new Tautology();

        assertNotSame(tautology, other);
        assertEquals(tautology, other);
        assertEquals(tautology.hashCode(), other.hashCode());
    }

    @Test
    void givenContradiction_whenEquals_thenNotEqual() {
        assertNotEquals(tautology, new Contradiction());
    }

    @Test
    void givenCompoundsOfTautologies_whenEquals_thenEqual() {
        assertEquals(
                Operators.and(new Tautology()),
                Operators.and(new Tautology())
        );
    }
}
