package io.github.libzeal.zeal.logic.util;

import io.github.libzeal.zeal.logic.config.EvaluationConfiguration;
import io.github.libzeal.zeal.logic.config.ZealConfiguration;

import java.time.Duration;
import java.util.Optional;

/**
 * Measures how long an evaluation takes, if the configuration has timing on
 * (see {@link EvaluationConfiguration#isTimingOn()}).
 *
 * @author Justin Albano
 */
public sealed interface StopWatch {

    /**
     * Creates a stop watch that is started. If timing is off, the stop watch
     * does not measure the elapsed time and an empty {@link Optional} is
     * returned from {@link #stop()}.
     *
     * @param configuration
     *         The configuration that decides if the time is measured.
     *
     * @return A started stop watch.
     */
    static StopWatch started(final ZealConfiguration configuration) {

        if (configuration.evaluation().isTimingOn()) {
            return EnabledStopWatch.started();
        }
        else {
            return DisabledStopWatch.INSTANCE;
        }
    }

    /**
     * Obtains the time elapsed since the stop watch was started.
     *
     * @return An {@link Optional} populated with the elapsed time if timing is
     * enabled; an empty {@link Optional} otherwise.
     */
    Optional<Duration> stop();

    /**
     * A stop watch that measures the elapsed time.
     *
     * @param startNanos
     *         The time that the stop watch was started, according to
     *         {@link System#nanoTime()}.
     */
    record EnabledStopWatch(long startNanos) implements StopWatch {

        private static EnabledStopWatch started() {
            return new EnabledStopWatch(System.nanoTime());
        }

        @Override
        public Optional<Duration> stop() {

            final long end = System.nanoTime();
            final Duration duration = Duration.ofNanos(end - startNanos);

            return Optional.of(duration);
        }
    }

    /**
     * A stop watch that never reads the clock. It has no state, so every
     * evaluation that is not timed shares a single instance.
     */
    record DisabledStopWatch() implements StopWatch {

        private static final DisabledStopWatch INSTANCE = new DisabledStopWatch();

        @Override
        public Optional<Duration> stop() {
            return Optional.empty();
        }
    }
}
