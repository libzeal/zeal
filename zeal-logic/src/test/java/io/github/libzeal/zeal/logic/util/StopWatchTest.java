package io.github.libzeal.zeal.logic.util;

import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Optional;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StopWatchTest {

    // -------------------------------------------------------------------------
    // started
    // -------------------------------------------------------------------------

    @Test
    void givenTimingOff_whenStarted_thenSharedInstanceMeasuresNothing() {

        final StopWatch stopWatch = StopWatch.started(defaults());

        assertSame(stopWatch, StopWatch.started(defaults()));
        assertEquals(Optional.empty(), stopWatch.stop());
    }

    // -------------------------------------------------------------------------
    // stop
    // -------------------------------------------------------------------------

    @Test
    void givenTimingOn_whenStop_thenElapsedTimeMeasured() {

        final EvaluationConfiguration timed = defaults().withTimingOn();
        final StopWatch stopWatch = StopWatch.started(timed);

        final Duration first = stopWatch.stop().orElseThrow();
        final Duration second = stopWatch.stop().orElseThrow();

        assertFalse(first.isNegative());
        assertTrue(second.compareTo(first) >= 0);
    }
}
