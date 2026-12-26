package io.github.libzeal.zeal.logic.util;

import io.github.libzeal.zeal.logic.config.ZealConfiguration;

import java.time.Duration;
import java.util.Optional;

/**
 * A utility class that tracks time.
 *
 * @author Justin Albano
 */
public final class StopWatch {

    private static final StopWatch OFF = new StopWatch(false, 0);

    private final boolean isOn;
    private final long startNanos;

    private StopWatch(final boolean isOn, final long startNanos) {
        this.isOn = isOn;
        this.startNanos = startNanos;
    }

    /**
     * Creates a stop watch that is started.
     *
     * @return A new started stop watch.
     */
    public static StopWatch started(final ZealConfiguration configuration) {
        return configuration.evaluation().isTimingOn() ? new StopWatch(true, System.nanoTime()) : OFF;
    }

    /**
     * Stops the stop watch and returns the time elapsed since the last time
     * {@link StopWatch#started}.
     *
     * @return The time elapsed since the stop watch was started.
     */
    public Optional<Duration> stop() {
        return isOn ? Optional.of(Duration.ofNanos(System.nanoTime() - startNanos)) : Optional.empty();
    }
}
