package io.github.libzeal.zeal.logic.evaluation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EvaluationConfigurationTest {

    @Test
    void whenDefaults_thenTimingOff() {
        assertFalse(EvaluationConfiguration.defaults().isTimingOn());
    }

    @Test
    void whenWithTimingOn_thenOnlyCopyIsChanged() {

        final EvaluationConfiguration defaults = EvaluationConfiguration.defaults();

        assertTrue(defaults.withTimingOn().isTimingOn());
        assertFalse(defaults.isTimingOn());
    }

    @Test
    void givenTimingOn_whenWithTimingOff_thenTimingOff() {

        final EvaluationConfiguration timed = EvaluationConfiguration.defaults().withTimingOn();

        assertEquals(EvaluationConfiguration.defaults(), timed.withTimingOff());
    }
}
