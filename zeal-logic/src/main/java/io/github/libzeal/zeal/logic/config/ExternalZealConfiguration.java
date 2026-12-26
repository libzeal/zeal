package io.github.libzeal.zeal.logic.config;

import io.github.libzeal.zeal.logic.format.text.DetailedTextEvaluationFormatter;
import io.github.libzeal.zeal.logic.format.text.TextConfiguration;
import org.jspecify.annotations.Nullable;

import java.lang.System.Logger.Level;
import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

import static io.github.libzeal.zeal.logic.config.ConfigurationKey.*;

final class ExternalZealConfiguration {

    private static final String LOGGER_NAME = "io.github.libzeal.zeal";

    private final Function<String, @Nullable String> properties;
    private final Function<String, @Nullable String> variables;
    private final Consumer<String> warnings;

    private final Optional<Boolean> timing;
    private final Optional<Integer> maximumTraceNames;
    private final Optional<Integer> traceNamesPerEnd;
    private final List<UnaryOperator<TextConfiguration>> textChanges;

    ExternalZealConfiguration(
            final Function<String, @Nullable String> properties,
            final Function<String, @Nullable String> variables,
            final Consumer<String> warnings
    ) {
        this.properties = properties;
        this.variables = variables;
        this.warnings = warnings;
        this.timing = find(EVALUATION_TIMING, ExternalZealConfiguration::parseBoolean);
        this.maximumTraceNames = findNumber(
                TEXT_ROOT_CAUSES_MAXIMUM_TRACE_NAMES,
                (text, maximum) -> text.withRootCauses(causes -> causes.withTraceNames(maximum, 1))
        );
        this.traceNamesPerEnd = findNumber(
                TEXT_ROOT_CAUSES_TRACE_NAMES_PER_END,
                (text, perEnd) -> text.withRootCauses(causes -> causes.withTraceNames(Integer.MAX_VALUE, perEnd))
        );
        this.textChanges = Stream.of(
                findChange(TEXT_MAXIMUM_LINE_WIDTH, TextConfiguration::withMaximumLineWidth),
                findChange(
                        TEXT_ROOT_CAUSES_MAXIMUM_LISTED,
                        (text, maximum) -> text.withRootCauses(causes -> causes.withMaximumListed(maximum))
                ),
                findChange(
                        TEXT_ROOT_CAUSES_MAXIMUM_VALUE_WIDTH,
                        (text, maximum) -> text.withRootCauses(causes -> causes.withMaximumValueWidth(maximum))
                ),
                findChange(
                        TEXT_ROOT_CAUSES_MAXIMUM_VALUE_LINES,
                        (text, maximum) -> text.withRootCauses(causes -> causes.withMaximumValueLines(maximum))
                ),
                findChange(
                        TEXT_TREE_MAXIMUM_CHILDREN,
                        (text, maximum) -> text.withTree(tree -> tree.withMaximumChildren(maximum))
                ),
                findChange(
                        TEXT_TREE_MAXIMUM_LINES,
                        (text, maximum) -> text.withTree(tree -> tree.withMaximumLines(maximum))
                ),
                findChange(
                        TEXT_TREE_MAXIMUM_DEPTH,
                        (text, maximum) -> text.withTree(tree -> tree.withMaximumDepth(maximum))
                ),
                findChange(
                        TEXT_TREE_MAXIMUM_EXPANDED_DEPTH,
                        (text, maximum) -> text.withTree(tree -> tree.withMaximumExpandedDepth(maximum))
                )
        ).flatMap(Optional::stream).toList();
    }

    static ExternalZealConfiguration read() {
        return new ExternalZealConfiguration(System::getProperty, System::getenv, ExternalZealConfiguration::log);
    }

    ZealConfiguration applyTo(final ZealConfiguration code) {
        return applyText(applyTiming(code));
    }

    private ZealConfiguration applyTiming(final ZealConfiguration configuration) {
        return timing
                .map(isOn -> configuration.withEvaluation(e -> isOn ? e.withTimingOn() : e.withTimingOff()))
                .orElse(configuration);
    }

    private ZealConfiguration applyText(final ZealConfiguration configuration) {

        if (configuration.evaluationFormatter() instanceof final DetailedTextEvaluationFormatter formatter) {

            TextConfiguration text = applyTraceNames(formatter.configuration());

            for (final UnaryOperator<TextConfiguration> change : textChanges) {
                text = change.apply(text);
            }

            if (text != formatter.configuration()) {
                return configuration.withEvaluationFormatter(new DetailedTextEvaluationFormatter(text));
            }
        }

        return configuration;
    }

    private TextConfiguration applyTraceNames(final TextConfiguration text) {

        if (maximumTraceNames.isEmpty() && traceNamesPerEnd.isEmpty()) {
            return text;
        }

        // Each number is only valid if it fits the other, which may be set by the code
        final int maximum = maximumTraceNames.orElse(text.rootCauses().maximumTraceNames());
        final int perEnd = traceNamesPerEnd.orElse(text.rootCauses().traceNamesPerEnd());

        try {
            return text.withRootCauses(causes -> causes.withTraceNames(maximum, perEnd));
        }
        catch (final IllegalArgumentException e) {

            warnings.accept("Ignoring " + describe(TEXT_ROOT_CAUSES_MAXIMUM_TRACE_NAMES) + " and "
                    + describe(TEXT_ROOT_CAUSES_TRACE_NAMES_PER_END) + ": " + e.getMessage());

            return text;
        }
    }

    private static String describe(final ConfigurationKey key) {
        return key.property() + " (" + key.variable() + ")";
    }

    private Optional<UnaryOperator<TextConfiguration>> findChange(
            final ConfigurationKey key,
            final BiFunction<TextConfiguration, Integer, TextConfiguration> change
    ) {
        return findNumber(key, change).map(number -> text -> change.apply(text, number));
    }

    private Optional<Integer> findNumber(
            final ConfigurationKey key,
            final BiFunction<TextConfiguration, Integer, TextConfiguration> change
    ) {
        return find(key, value -> {

            final int number = parseNumber(value);

            // The configuration rejects numbers that are out of range
            change.apply(TextConfiguration.defaults(), number);

            return number;
        });
    }

    private <T> Optional<T> find(final ConfigurationKey key, final Function<String, T> parser) {
        return parse(key.property(), properties.apply(key.property()), parser)
                .or(() -> parse(key.variable(), variables.apply(key.variable()), parser));
    }

    private <T> Optional<T> parse(
            final String name,
            final @Nullable String value,
            final Function<String, T> parser
    ) {

        if (value == null) {
            return Optional.empty();
        }

        try {
            return Optional.of(parser.apply(value));
        }
        catch (final IllegalArgumentException e) {

            warnings.accept("Ignoring " + name + ": " + e.getMessage());

            return Optional.empty();
        }
    }

    private static boolean parseBoolean(final String value) {
        return switch (value) {
            case "true" -> true;
            case "false" -> false;
            default -> throw new IllegalArgumentException("Expected true or false, but was '" + value + "'");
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

    private static void log(final String warning) {
        System.getLogger(LOGGER_NAME).log(Level.WARNING, warning);
    }
}
