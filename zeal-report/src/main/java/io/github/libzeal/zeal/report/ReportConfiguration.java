package io.github.libzeal.zeal.report;

import io.github.libzeal.zeal.report.formatter.FormatConfiguration;
import io.github.libzeal.zeal.report.formatter.Formatter;
import io.github.libzeal.zeal.report.formatter.text.TextFormatter;

/**
 * The settings for the reports of a single destination, such as the message of
 * an exception. They consist of the {@link Formatter} that creates the reports
 * and the settings that it receives. Each destination has its own settings, so
 * changing one destination never affects another. For example, the message of
 * an exception can be plain text while a log receives JSON.
 * <p>
 * A report configuration is immutable. Each {@code with} method returns a
 * changed copy, so ignoring its result has no effect. For example:
 * <pre>{@code
 * ReportConfiguration.defaults()
 *         .withFormatter(new TextFormatter().withMaximumLineWidth(100))
 *         .withColorOn();
 * }</pre>
 *
 * @author Justin Albano
 */
public sealed interface ReportConfiguration permits ImmutableReportConfiguration {

    /**
     * Obtains the default settings, which create reports using a
     * {@link TextFormatter} with its default settings and without color.
     *
     * @return The default settings.
     */
    static ReportConfiguration defaults() {
        return ImmutableReportConfiguration.DEFAULTS;
    }

    /**
     * Obtains the formatter that creates the reports.
     *
     * @return The formatter that creates the reports.
     */
    Formatter formatter();

    /**
     * Obtains the settings that the formatter receives, such as whether to use
     * color.
     *
     * @return The settings that the formatter receives.
     */
    FormatConfiguration formatConfiguration();

    /**
     * Creates a copy of these settings with the supplied formatter. For
     * example:
     * <pre>{@code
     * configuration.withFormatter(new JsonFormatter());
     * }</pre>
     * The formatter replaces the previous one, along with any settings of the
     * previous formatter, such as its layout.
     *
     * @param formatter
     *         The formatter that creates the reports.
     *
     * @return The changed copy.
     *
     * @throws NullPointerException
     *         The supplied formatter is {@code null}.
     */
    ReportConfiguration withFormatter(Formatter formatter);

    /**
     * Creates a copy of these settings that colors reports, using ANSI color
     * codes. Color applies to any formatter that supports it, so it is kept
     * when the formatter is changed. Support for color (such as in a console or
     * terminal) is not checked, so color is off by default. In a file or a log
     * viewer that does not support them, the color codes are shown as text.
     *
     * @return The changed copy.
     */
    ReportConfiguration withColorOn();

    /**
     * Creates a copy of these settings that does not color reports (color is
     * off by default).
     *
     * @return The changed copy.
     */
    ReportConfiguration withColorOff();
}
