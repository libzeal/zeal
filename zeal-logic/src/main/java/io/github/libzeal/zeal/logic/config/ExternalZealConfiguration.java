package io.github.libzeal.zeal.logic.config;

import io.github.libzeal.zeal.logic.format.text.DetailedTextEvaluationFormatter;
import io.github.libzeal.zeal.logic.format.text.TextConfiguration;
import org.jspecify.annotations.Nullable;

import java.lang.System.Logger.Level;
import java.util.EnumMap;
import java.util.Map;

import static io.github.libzeal.zeal.logic.config.ConfigurationKey.TEXT_ROOT_CAUSES_MAXIMUM_TRACE_NAMES;
import static io.github.libzeal.zeal.logic.config.ConfigurationKey.TEXT_ROOT_CAUSES_TRACE_NAMES_PER_END;

final class ExternalZealConfiguration {

    private final Environment environment;
    private final Map<ConfigurationKey, Integer> numbers = new EnumMap<>(ConfigurationKey.class);
    private @Nullable Boolean timing;

    ExternalZealConfiguration(final Environment environment) {

        this.environment = environment;

        for (final ConfigurationKey key : ConfigurationKey.values()) {
            if (!read(key, key.property(), environment.property(key.property()))) {
                read(key, key.variable(), environment.variable(key.variable()));
            }
        }
    }

    static ExternalZealConfiguration read() {
        return new ExternalZealConfiguration(new SystemEnvironment());
    }

    private boolean read(final ConfigurationKey key, final String name, final @Nullable String value) {

        if (value == null) {
            return false;
        }

        try {

            if (key == ConfigurationKey.EVALUATION_TIMING) {
                timing = parseBoolean(value);
            }
            else {
                numbers.put(key, parseNumber(key, value));
            }

            return true;
        }
        catch (final IllegalArgumentException e) {

            environment.warn("Ignoring " + name + ": " + e.getMessage());

            return false;
        }
    }

    private static boolean parseBoolean(final String value) {
        return switch (value) {
            case "true" -> true;
            case "false" -> false;
            default -> throw new IllegalArgumentException("Expected true or false, but was '" + value + "'");
        };
    }

    private static int parseNumber(final ConfigurationKey key, final String value) {

        final int number;

        try {
            number = Integer.parseInt(value);
        }
        catch (final NumberFormatException e) {
            throw new IllegalArgumentException("Expected a whole number, but was '" + value + "'", e);
        }

        // The text configuration rejects a number that is out of range
        apply(TextConfiguration.defaults(), key, number);

        return number;
    }

    ZealConfiguration applyTo(final ZealConfiguration code) {
        return applyText(applyTiming(code));
    }

    private ZealConfiguration applyTiming(final ZealConfiguration configuration) {

        if (timing == null) {
            return configuration;
        }

        return timing
                ? configuration.withEvaluation(EvaluationConfiguration::withTimingOn)
                : configuration.withEvaluation(EvaluationConfiguration::withTimingOff);
    }

    private ZealConfiguration applyText(final ZealConfiguration configuration) {

        if (numbers.isEmpty()
                || !(configuration.evaluationFormatter() instanceof final DetailedTextEvaluationFormatter formatter)) {
            return configuration;
        }

        TextConfiguration text = applyTraceNames(formatter.configuration());

        for (final Map.Entry<ConfigurationKey, Integer> entry : numbers.entrySet()) {
            if (!isTraceNames(entry.getKey())) {
                text = apply(text, entry.getKey(), entry.getValue());
            }
        }

        return configuration.withEvaluationFormatter(new DetailedTextEvaluationFormatter(text));
    }

    private static boolean isTraceNames(final ConfigurationKey key) {
        return key == TEXT_ROOT_CAUSES_MAXIMUM_TRACE_NAMES || key == TEXT_ROOT_CAUSES_TRACE_NAMES_PER_END;
    }

    private TextConfiguration applyTraceNames(final TextConfiguration text) {

        final Integer maximum = numbers.get(TEXT_ROOT_CAUSES_MAXIMUM_TRACE_NAMES);
        final Integer perEnd = numbers.get(TEXT_ROOT_CAUSES_TRACE_NAMES_PER_END);

        if (maximum == null && perEnd == null) {
            return text;
        }

        try {
            // Each number must fit the other, which the code may have set
            return text.withRootCauses(text.rootCauses().withTraceNames(
                    maximum == null ? text.rootCauses().maximumTraceNames() : maximum,
                    perEnd == null ? text.rootCauses().traceNamesPerEnd() : perEnd
            ));
        }
        catch (final IllegalArgumentException e) {

            environment.warn("Ignoring " + describe(TEXT_ROOT_CAUSES_MAXIMUM_TRACE_NAMES) + " and "
                    + describe(TEXT_ROOT_CAUSES_TRACE_NAMES_PER_END) + ": " + e.getMessage());

            return text;
        }
    }

    private static String describe(final ConfigurationKey key) {
        return key.property() + " (" + key.variable() + ")";
    }

    private static TextConfiguration apply(
            final TextConfiguration text,
            final ConfigurationKey key,
            final int number
    ) {
        return switch (key) {
            case EVALUATION_TIMING -> text;
            case TEXT_MAXIMUM_LINE_WIDTH -> text.withMaximumLineWidth(number);
            case TEXT_ROOT_CAUSES_MAXIMUM_LISTED ->
                    text.withRootCauses(text.rootCauses().withMaximumListed(number));
            case TEXT_ROOT_CAUSES_MAXIMUM_VALUE_WIDTH ->
                    text.withRootCauses(text.rootCauses().withMaximumValueWidth(number));
            case TEXT_ROOT_CAUSES_MAXIMUM_VALUE_LINES ->
                    text.withRootCauses(text.rootCauses().withMaximumValueLines(number));
            // The other trace name number is replaced by one that always fits
            case TEXT_ROOT_CAUSES_MAXIMUM_TRACE_NAMES ->
                    text.withRootCauses(text.rootCauses().withTraceNames(number, 1));
            case TEXT_ROOT_CAUSES_TRACE_NAMES_PER_END ->
                    text.withRootCauses(text.rootCauses().withTraceNames(Integer.MAX_VALUE, number));
            case TEXT_TREE_MAXIMUM_CHILDREN ->
                    text.withTree(text.tree().withMaximumChildren(number));
            case TEXT_TREE_MAXIMUM_LINES ->
                    text.withTree(text.tree().withMaximumLines(number));
            case TEXT_TREE_MAXIMUM_DEPTH ->
                    text.withTree(text.tree().withMaximumDepth(number));
            case TEXT_TREE_MAXIMUM_EXPANDED_DEPTH ->
                    text.withTree(text.tree().withMaximumExpandedDepth(number));
        };
    }

    interface Environment {

        @Nullable String property(String name);

        @Nullable String variable(String name);

        void warn(String warning);
    }

    private static final class SystemEnvironment implements Environment {

        private static final String LOGGER_NAME = "io.github.libzeal.zeal";

        @Override
        public @Nullable String property(final String name) {
            return System.getProperty(name);
        }

        @Override
        public @Nullable String variable(final String name) {
            return System.getenv(name);
        }

        @Override
        public void warn(final String warning) {
            System.getLogger(LOGGER_NAME).log(Level.WARNING, warning);
        }
    }
}
