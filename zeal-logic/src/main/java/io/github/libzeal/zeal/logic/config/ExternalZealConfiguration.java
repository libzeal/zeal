package io.github.libzeal.zeal.logic.config;

import io.github.libzeal.zeal.logic.format.text.DetailedTextEvaluationFormatter;
import io.github.libzeal.zeal.logic.format.text.TextConfiguration;
import org.jspecify.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;

import static io.github.libzeal.zeal.logic.config.ConfigurationKeys.Output.COLOR;
import static io.github.libzeal.zeal.logic.config.ConfigurationKeys.TextFormatter.ROOT_CAUSES_MAXIMUM_TRACE_NAMES;
import static io.github.libzeal.zeal.logic.config.ConfigurationKeys.TextFormatter.ROOT_CAUSES_TRACE_NAMES_PER_END;

// TODO - Updated documentation: Added NO_COLOR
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
 * configuration made by code (see {@link #applyTo(ZealConfiguration)}), which
 * gives them priority over the code. Settings that were not found are left as
 * they are. For example:
 * <pre>{@code
 *                        Line width   Children   Timing
 * Code                   100          20         off
 * Environment variable   90                      on
 * JVM property           80
 * Result                 80           20         on
 * }</pre>
 * <p>
 * Text formatter settings only apply to a
 * {@link DetailedTextEvaluationFormatter}, since the settings of other
 * formatters are not known.
 * <p>
 * The number of trace names and the number of trace names per end must fit each
 * other, and one of them may be set by code. They are therefore checked
 * together each time the settings are applied. If they do not fit, neither is
 * applied and a warning is logged.
 *
 * @author Justin Albano
 */
final class ExternalZealConfiguration {

    // TODO Review generated documentation
    /**
     * The environment variable that turns color off in many applications.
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
    ExternalZealConfiguration(final Environment environment) {

        this.environment = environment;

        readAll(ConfigurationKeys.Evaluation.values());
        readAll(ConfigurationKeys.Output.values());
        readAll(ConfigurationKeys.TextFormatter.values());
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
    static ExternalZealConfiguration read() {
        return new ExternalZealConfiguration(new SystemEnvironment());
    }

    private boolean read(final ConfigurationKey key, final String name, final @Nullable String value) {

        if (value == null) {
            return false;
        }

        try {
            // The configuration rejects a value that is invalid
            apply(ZealConfiguration.defaults(), key, value);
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
    ZealConfiguration applyTo(final ZealConfiguration code) {

        ZealConfiguration configuration = code;

        for (final Map.Entry<ConfigurationKey, String> entry : values.entrySet()) {
            if (!isTraceNames(entry.getKey())) {
                configuration = apply(configuration, entry.getKey(), entry.getValue());
            }
        }

        return applyTraceNames(configuration);
    }

    private static boolean isTraceNames(final ConfigurationKey key) {
        return key == ROOT_CAUSES_MAXIMUM_TRACE_NAMES || key == ROOT_CAUSES_TRACE_NAMES_PER_END;
    }

    private ZealConfiguration applyTraceNames(final ZealConfiguration configuration) {

        final String maximum = values.get(ROOT_CAUSES_MAXIMUM_TRACE_NAMES);
        final String perEnd = values.get(ROOT_CAUSES_TRACE_NAMES_PER_END);

        if ((maximum == null && perEnd == null)
                || !(configuration.evaluationFormatter() instanceof final DetailedTextEvaluationFormatter formatter)) {
            return configuration;
        }

        try {
            // Each number must fit the other, which the code may have set
            final TextConfiguration text = formatter.configuration().withRootCauses(causes -> causes.withTraceNames(
                    maximum == null ? causes.maximumTraceNames() : parseNumber(maximum),
                    perEnd == null ? causes.traceNamesPerEnd() : parseNumber(perEnd)
            ));

            return withText(configuration, text);
        }
        catch (final IllegalArgumentException e) {

            environment.warn("Ignoring " + describe(ROOT_CAUSES_MAXIMUM_TRACE_NAMES) + " and "
                    + describe(ROOT_CAUSES_TRACE_NAMES_PER_END) + ": " + e.getMessage());

            return configuration;
        }
    }

    private static String describe(final ConfigurationKey key) {
        return key.property() + " (" + key.variable() + ")";
    }

    private static ZealConfiguration apply(
            final ZealConfiguration configuration,
            final ConfigurationKey key,
            final String value
    ) {
        return switch (key) {
            case final ConfigurationKeys.Evaluation evaluation ->
                    configuration.withEvaluation(settings -> apply(settings, evaluation, value));
            case final ConfigurationKeys.Output output ->
                    configuration.withOutput(settings -> apply(settings, output, value));
            case final ConfigurationKeys.TextFormatter textFormatter ->
                    configuration.evaluationFormatter() instanceof final DetailedTextEvaluationFormatter formatter
                            ? withText(configuration, apply(formatter.configuration(), textFormatter, value))
                            : configuration;
        };
    }

    private static ZealConfiguration withText(final ZealConfiguration configuration, final TextConfiguration text) {
        return configuration.withEvaluationFormatter(new DetailedTextEvaluationFormatter(text));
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

    private static OutputConfiguration apply(
            final OutputConfiguration output,
            final ConfigurationKeys.Output key,
            final String value
    ) {
        return switch (key) {
            case COLOR ->
                    parseBoolean(value) ? output.withColorOn() : output.withColorOff();
        };
    }

    private static TextConfiguration apply(
            final TextConfiguration text,
            final ConfigurationKeys.TextFormatter key,
            final String value
    ) {
        return switch (key) {
            case MAXIMUM_LINE_WIDTH ->
                    text.withMaximumLineWidth(parseNumber(value));
            case ROOT_CAUSES_MAXIMUM_LISTED ->
                    text.withRootCauses(causes -> causes.withMaximumListed(parseNumber(value)));
            case ROOT_CAUSES_MAXIMUM_VALUE_WIDTH ->
                    text.withRootCauses(causes -> causes.withMaximumValueWidth(parseNumber(value)));
            case ROOT_CAUSES_MAXIMUM_VALUE_LINES ->
                    text.withRootCauses(causes -> causes.withMaximumValueLines(parseNumber(value)));
            // The other trace name number is replaced by one that always fits
            case ROOT_CAUSES_MAXIMUM_TRACE_NAMES ->
                    text.withRootCauses(causes -> causes.withTraceNames(parseNumber(value), 1));
            case ROOT_CAUSES_TRACE_NAMES_PER_END ->
                    text.withRootCauses(causes -> causes.withTraceNames(Integer.MAX_VALUE, parseNumber(value)));
            case TREE_MAXIMUM_CHILDREN ->
                    text.withTree(tree -> tree.withMaximumChildren(parseNumber(value)));
            case TREE_MAXIMUM_LINES ->
                    text.withTree(tree -> tree.withMaximumLines(parseNumber(value)));
            case TREE_MAXIMUM_DEPTH ->
                    text.withTree(tree -> tree.withMaximumDepth(parseNumber(value)));
            case TREE_MAXIMUM_EXPANDED_DEPTH ->
                    text.withTree(tree -> tree.withMaximumExpandedDepth(parseNumber(value)));
        };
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
}
