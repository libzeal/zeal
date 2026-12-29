package io.github.libzeal.zeal.assertion.config;

import io.github.libzeal.zeal.report.ReportConfiguration;

import static java.util.Objects.requireNonNull;

/**
 * A failure listener and the settings for the report that it receives.
 *
 * @param listener
 *         The listener.
 * @param report
 *         The settings for the report.
 *
 * @author Justin Albano
 */
public record FailureListenerConfiguration(
        FailureListener listener, ReportConfiguration report
) {

    /**
     * Creates a configuration of a listener.
     *
     * @param listener
     *         The listener.
     * @param report
     *         The settings for the report.
     *
     * @throws NullPointerException
     *         Either of the supplied arguments is {@code null}.
     */
    public FailureListenerConfiguration {
        requireNonNull(listener);
        requireNonNull(report);
    }
}
