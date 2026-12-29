package io.github.libzeal.zeal.assertion.config;

import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;
import io.github.libzeal.zeal.report.Formatter;
import io.github.libzeal.zeal.report.ReportConfiguration;
import io.github.libzeal.zeal.report.json.JsonFormatter;
import io.github.libzeal.zeal.report.text.CompactFormatter;
import io.github.libzeal.zeal.report.text.MessageFormatter;
import io.github.libzeal.zeal.report.text.TextFormatter;
import org.jspecify.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

import static io.github.libzeal.zeal.assertion.config.ConfigurationKeys.ExceptionReport.COLOR;

/**
 * The settings that are made outside the code, using JVM properties and
 * environment variables.
 * <p>
 * <strong>Reading</strong>: The settings are read once, when this object is
 * created. For each of the {@link ConfigurationKeys}, the JVM property is tried
 * first, followed by the environment variable. The first valid value is kept,
 * which gives JVM properties priority over environment variables. An invalid
 * value is treated as if it was not set and results in a warning. If neither
 * one sets the color, the {@code NO_COLOR} environment variable is read as
 * well, which can only turn color off.
 * <p>
 * <strong>Applying</strong>: The settings that were found are applied to the
 * configuration made by code (see {@link #applyTo(AssertionConfiguration)}),
 * which gives them priority over the code. Settings that were not found are
 * left as they are. For example:
 * <pre>{@code
 *                        Line width   Color   Timing
 * Code                   100          on      off
 * Environment variable   90                   on
 * JVM property           80
 * Result                 80           on      on
 * }</pre>
 *
 * @author Justin Albano
 */
final class ExternalAssertionConfiguration {

    /**
     * The standard environment variable to turn off color.
     */
    static final String NO_COLOR = "NO_COLOR";

    private final Environment environment;
    private final Map<ConfigurationKey, String> values = new LinkedHashMap<>();

    /**
     * Reads the settings from the supplied environment.
     *
     * @param environment
     *         The environment to read the settings from.
     */
    ExternalAssertionConfiguration(final Environment environment) {

        this.environment = environment;

        readAll(ConfigurationKeys.Evaluation.values());
        readAll(ConfigurationKeys.ExceptionReport.values());
        readNoColor();
    }

    private void readNoColor() {

        // See https://no-color.org: Any value turns color off, except an empty
        // one. Zeal's own settings are more specific, so they come first.
        final String noColor = environment.variable(NO_COLOR);

        if (noColor != null && !noColor.isEmpty()) {
            values.putIfAbsent(COLOR, "false");
        }
    }

    private void readAll(final ConfigurationKey... keys) {
        for (final ConfigurationKey key : keys) {
            if (!read(key, key.property(), environment.property(key.property()))) {
                read(key, key.variable(), environment.variable(key.variable()));
            }
        }
    }

    /**
     * Reads the settings from the JVM properties and environment variables of
     * the current process.
     *
     * @return The settings that were found.
     */
    static ExternalAssertionConfiguration read() {
        return new ExternalAssertionConfiguration(new SystemEnvironment());
    }

    private boolean read(final ConfigurationKey key, final String name, final @Nullable String value) {

        if (value == null) {
            return false;
        }

        try {
            // The configuration rejects a value that is invalid
            apply(AssertionConfiguration.defaults(), key, value);
            values.put(key, value);

            return true;
        }
        catch (final IllegalArgumentException e) {

            environment.warn("Ignoring " + name + ": " + e.getMessage());

            return false;
        }
    }

    /**
     * Applies the settings that were found to the supplied configuration.
     *
     * @param code
     *         The configuration made by code.
     *
     * @return A changed copy, or the supplied configuration if no settings
     * apply to it.
     */
    AssertionConfiguration applyTo(final AssertionConfiguration code) {

        AssertionConfiguration configuration = code;

        for (final Map.Entry<ConfigurationKey, String> entry : values.entrySet()) {
            configuration = apply(configuration, entry.getKey(), entry.getValue());
        }

        return configuration;
    }

    private static AssertionConfiguration apply(
            final AssertionConfiguration configuration,
            final ConfigurationKey key,
            final String value
    ) {
        return switch (key) {
            case final ConfigurationKeys.Evaluation evaluation ->
                    configuration.withEvaluation(settings -> apply(settings, evaluation, value));
            case final ConfigurationKeys.ExceptionReport report ->
                    configuration.withExceptionReport(settings -> apply(settings, report, value));
        };
    }

    private static EvaluationConfiguration apply(
            final EvaluationConfiguration evaluation,
            final ConfigurationKeys.Evaluation key,
            final String value
    ) {
        return switch (key) {
            case TIMING ->
                    parseBoolean(value) ? evaluation.withTimingOn() : evaluation.withTimingOff();
        };
    }

    private static ReportConfiguration apply(
            final ReportConfiguration report,
            final ConfigurationKeys.ExceptionReport key,
            final String value
    ) {
        return switch (key) {
            case FORMAT ->
                    withFormat(report, value);
            case COLOR ->
                    parseBoolean(value) ? report.withColorOn() : report.withColorOff();
            case TEXT_MAXIMUM_LINE_WIDTH ->
                    withTextMaximumLineWidth(report, parseNumber(value));
        };
    }

    private static ReportConfiguration withFormat(final ReportConfiguration report, final String format) {
        return switch (format) {
            case "text" -> withFormatter(report, TextFormatter.class, TextFormatter::new);
            case "compact" -> withFormatter(report, CompactFormatter.class, CompactFormatter::new);
            case "json" -> withFormatter(report, JsonFormatter.class, JsonFormatter::new);
            case "none" -> withFormatter(report, MessageFormatter.class, MessageFormatter::new);
            default -> throw new UnsupportedFormatException(format);
        };
    }

    private static <T extends Formatter> ReportConfiguration withFormatter(
            final ReportConfiguration report,
            final Class<T> type,
            final Supplier<T> defaultFormatter
    ) {
        // A formatter of the same kind is kept, since code may have changed
        // its settings
        return type.isInstance(report.formatter()) ? report : report.withFormatter(defaultFormatter.get());
    }

    private static ReportConfiguration withTextMaximumLineWidth(final ReportConfiguration report, final int width) {
        return report.formatter() instanceof final TextFormatter formatter ?
                report.withFormatter(formatter.withMaximumLineWidth(width)) :
                report;
    }

    private static boolean parseBoolean(final String value) {
        return switch (value) {
            case "true" -> true;
            case "false" -> false;
            default ->
                    throw new IllegalArgumentException("Expected true or false, but was '" + value + "'");
        };
    }

    private static int parseNumber(final String value) {
        try {
            return Integer.parseInt(value);
        }
        catch (final NumberFormatException e) {
            throw new IllegalArgumentException("Expected a whole number, but was '" + value + "'", e);
        }
    }

    private static final class UnsupportedFormatException extends IllegalArgumentException {

        private UnsupportedFormatException(final String format) {
            super("Expected text, compact, json, or none, but was '" + format + "'");
        }
    }
}
