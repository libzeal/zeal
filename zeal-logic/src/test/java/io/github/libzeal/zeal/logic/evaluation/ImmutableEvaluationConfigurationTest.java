package io.github.libzeal.zeal.logic.evaluation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ImmutableEvaluationConfigurationTest {

    // -------------------------------------------------------------------------
    // Defaults
    // -------------------------------------------------------------------------

    @Test
    void whenDefaults_thenTimingOff() {
        assertFalse(ImmutableEvaluationConfiguration.DEFAULTS.isTimingOn());
    }

    // -------------------------------------------------------------------------
    // withTimingOn
    // -------------------------------------------------------------------------

    @Test
    void givenTimingOff_whenWithTimingOn_thenTimingOn() {
        assertTrue(new ImmutableEvaluationConfiguration(false).withTimingOn().isTimingOn());
    }

    // -------------------------------------------------------------------------
    // withTimingOff
    // -------------------------------------------------------------------------

    @Test
    void givenTimingOn_whenWithTimingOff_thenTimingOff() {
        assertFalse(new ImmutableEvaluationConfiguration(true).withTimingOff().isTimingOn());
    }
}
