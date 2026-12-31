package io.github.libzeal.zeal.logic.evaluation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EvaluationConfigurationTest {

    // -------------------------------------------------------------------------
    // defaults
    // -------------------------------------------------------------------------

    @Test
    void whenDefaults_thenTimingOff() {
        assertFalse(EvaluationConfiguration.defaults().isTimingOn());
    }

    // -------------------------------------------------------------------------
    // withTimingOn
    // -------------------------------------------------------------------------

    @Test
    void whenWithTimingOn_thenOnlyCopyIsChanged() {

        final EvaluationConfiguration defaults = EvaluationConfiguration.defaults();

        assertTrue(defaults.withTimingOn().isTimingOn());
        assertFalse(defaults.isTimingOn());
    }

    // -------------------------------------------------------------------------
    // withTimingOff
    // -------------------------------------------------------------------------

    @Test
    void givenTimingOn_whenWithTimingOff_thenTimingOff() {

        final EvaluationConfiguration timed = EvaluationConfiguration.defaults().withTimingOn();

        assertEquals(EvaluationConfiguration.defaults(), timed.withTimingOff());
    }
}
