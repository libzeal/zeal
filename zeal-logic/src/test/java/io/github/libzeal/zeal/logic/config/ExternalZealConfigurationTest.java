package io.github.libzeal.zeal.logic.config;

import io.github.libzeal.zeal.logic.format.EvaluationFormatter;
import io.github.libzeal.zeal.logic.format.text.DefaultTreeStyle;
import io.github.libzeal.zeal.logic.format.text.DetailedTextEvaluationFormatter;
import io.github.libzeal.zeal.logic.format.text.TextConfiguration;
import io.github.libzeal.zeal.logic.format.text.TreeStyle;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.ToIntFunction;
import java.util.stream.Stream;

import static io.github.libzeal.zeal.logic.config.ConfigurationKeys.Evaluation.TIMING;
import static io.github.libzeal.zeal.logic.config.ConfigurationKeys.Output.COLOR;
import static io.github.libzeal.zeal.logic.config.ConfigurationKeys.TextFormatter.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExternalZealConfigurationTest {

    private final Map<String, String> properties = new HashMap<>();
    private final Map<String, String> variables = new HashMap<>();
    private final List<String> warnings = new ArrayList<>();

    private ZealConfiguration applyTo(final ZealConfiguration code) {
        return new ExternalZealConfiguration(new TestEnvironment(properties, variables, warnings)).applyTo(code);
    }

    private ZealConfiguration applyToDefaults() {
        return applyTo(ZealConfiguration.defaults());
    }

    private static TextConfiguration textOf(final ZealConfiguration configuration) {
        return assertInstanceOf(DetailedTextEvaluationFormatter.class, configuration.evaluationFormatter())
                .configuration();
    }

    private static ZealConfiguration withText(final TextConfiguration text) {
        return ZealConfiguration.defaults().withEvaluationFormatter(new DetailedTextEvaluationFormatter(text));
    }

    // ------------------------------------------------------------------------
    // Priority
    // ------------------------------------------------------------------------

    @Test
    void givenNothingSet_whenApply_thenCodeUnchanged() {

        final ZealConfiguration code = withText(TextConfiguration.defaults().withMaximumLineWidth(100));

        assertSame(code, applyTo(code));
    }

    @Test
    void givenVariable_whenApply_thenReplacesCode() {

        variables.put(MAXIMUM_LINE_WIDTH.variable(), "90");

        final ZealConfiguration code = withText(TextConfiguration.defaults().withMaximumLineWidth(100));

        assertEquals(90, textOf(applyTo(code)).maximumLineWidth());
    }

    @Test
    void givenPropertyAndVariable_whenApply_thenPropertyUsed() {

        properties.put(MAXIMUM_LINE_WIDTH.property(), "80");
        variables.put(MAXIMUM_LINE_WIDTH.variable(), "90");

        assertEquals(80, textOf(applyToDefaults()).maximumLineWidth());
    }

    @Test
    void givenInvalidProperty_whenApply_thenVariableUsedWithWarning() {

        properties.put(MAXIMUM_LINE_WIDTH.property(), "wide");
        variables.put(MAXIMUM_LINE_WIDTH.variable(), "90");

        assertEquals(90, textOf(applyToDefaults()).maximumLineWidth());
        assertEquals(
                List.of("Ignoring zeal.text-formatter.maximum-line-width: Expected a whole number, but was 'wide'"),
                warnings
        );
    }

    @Test
    void givenVariableOutOfRange_whenApply_thenCodeUsedWithWarning() {

        variables.put(MAXIMUM_LINE_WIDTH.variable(), "0");

        final ZealConfiguration code = withText(TextConfiguration.defaults().withMaximumLineWidth(100));

        assertSame(code, applyTo(code));
        assertEquals(
                List.of("Ignoring ZEAL_TEXT_FORMATTER_MAXIMUM_LINE_WIDTH: "
                        + "The maximum line width must be at least 1, but was 0"),
                warnings
        );
    }

    @Test
    void givenAppliedTwice_whenInvalid_thenWarnedOnce() {

        properties.put(TIMING.property(), "yes");

        final ExternalZealConfiguration external =
                new ExternalZealConfiguration(new TestEnvironment(properties, variables, warnings));

        external.applyTo(ZealConfiguration.defaults());
        external.applyTo(ZealConfiguration.defaults());

        assertEquals(1, warnings.size());
    }

    // ------------------------------------------------------------------------
    // Timing
    // ------------------------------------------------------------------------

    @Test
    void givenTimingTrue_whenApply_thenTimingOn() {

        properties.put(TIMING.property(), "true");

        assertTrue(applyToDefaults().evaluation().isTimingOn());
    }

    @Test
    void givenTimingFalse_whenApplyToTimingOn_thenTimingOff() {

        variables.put(TIMING.variable(), "false");

        final ZealConfiguration code = ZealConfiguration.defaults().withEvaluation(e -> e.withTimingOn());

        assertFalse(applyTo(code).evaluation().isTimingOn());
    }

    @ParameterizedTest
    @ValueSource(strings = { "", "yes", "TRUE", "ture", "1", " true" })
    void givenInvalidTiming_whenApply_thenIgnoredWithWarning(final String value) {

        properties.put(TIMING.property(), value);

        assertFalse(applyToDefaults().evaluation().isTimingOn());
        assertEquals(
                List.of("Ignoring zeal.evaluation.timing: Expected true or false, but was '" + value + "'"),
                warnings
        );
    }

    // ------------------------------------------------------------------------
    // Color
    // ------------------------------------------------------------------------

    static Stream<Arguments> colors() {
        return Stream.of(
                // property, ZEAL_OUTPUT_COLOR, NO_COLOR, code, result
                Arguments.of(null, null, null, false, false),
                Arguments.of(null, null, null, true, true),
                Arguments.of(null, null, "1", true, false),
                Arguments.of(null, null, "false", true, false),
                Arguments.of(null, null, "", true, true),
                Arguments.of(null, null, "1", false, false),
                Arguments.of(null, null, "", false, false),
                Arguments.of(null, "true", "1", false, true),
                Arguments.of(null, "false", null, true, false),
                Arguments.of("true", "false", "1", false, true),
                Arguments.of("false", "true", null, true, false)
        );
    }

    @ParameterizedTest
    @MethodSource("colors")
    void givenColorSettings_whenApply_thenMostSpecificUsed(
            final String property,
            final String variable,
            final String noColor,
            final boolean isOnInCode,
            final boolean expected
    ) {

        properties.put(COLOR.property(), property);
        variables.put(COLOR.variable(), variable);
        variables.put(ExternalZealConfiguration.NO_COLOR, noColor);

        final ZealConfiguration code = ZealConfiguration.defaults()
                .withOutput(output -> isOnInCode ? output.withColorOn() : output.withColorOff());

        assertEquals(expected, applyTo(code).output().isColorOn());
        assertEquals(List.of(), warnings);
    }

    @Test
    void givenInvalidColorAndNoColor_whenApply_thenColorOffWithWarning() {

        variables.put(COLOR.variable(), "always");
        variables.put(ExternalZealConfiguration.NO_COLOR, "1");

        final ZealConfiguration code = ZealConfiguration.defaults().withOutput(output -> output.withColorOn());

        assertFalse(applyTo(code).output().isColorOn());
        assertEquals(
                List.of("Ignoring ZEAL_OUTPUT_COLOR: Expected true or false, but was 'always'"),
                warnings
        );
    }

    // ------------------------------------------------------------------------
    // Text
    // ------------------------------------------------------------------------

    static Stream<Arguments> numbers() {
        return Stream.of(
                number(MAXIMUM_LINE_WIDTH, TextConfiguration::maximumLineWidth),
                number(ROOT_CAUSES_MAXIMUM_LISTED, text -> text.rootCauses().maximumListed()),
                number(ROOT_CAUSES_MAXIMUM_VALUE_WIDTH, text -> text.rootCauses().maximumValueWidth()),
                number(ROOT_CAUSES_MAXIMUM_VALUE_LINES, text -> text.rootCauses().maximumValueLines()),
                number(ROOT_CAUSES_MAXIMUM_TRACE_NAMES, text -> text.rootCauses().maximumTraceNames()),
                number(ROOT_CAUSES_TRACE_NAMES_PER_END, text -> text.rootCauses().traceNamesPerEnd()),
                number(TREE_MAXIMUM_CHILDREN, text -> text.tree().maximumChildren()),
                number(TREE_MAXIMUM_LINES, text -> text.tree().maximumLines()),
                number(TREE_MAXIMUM_DEPTH, text -> text.tree().maximumDepth()),
                number(TREE_MAXIMUM_EXPANDED_DEPTH, text -> text.tree().maximumExpandedDepth())
        );
    }

    private static Arguments number(final ConfigurationKey key, final ToIntFunction<TextConfiguration> setting) {
        return Arguments.of(key, setting);
    }

    @ParameterizedTest
    @MethodSource("numbers")
    void givenNumber_whenApply_thenOnlyThatSettingChanged(
            final ConfigurationKey key,
            final ToIntFunction<TextConfiguration> setting
    ) {

        properties.put(key.property(), "4");
        // Both trace name settings must fit each other
        final ZealConfiguration code = withText(
                TextConfiguration.defaults().withRootCauses(causes -> causes.withTraceNames(12, 2))
        );

        final TextConfiguration changed = textOf(applyTo(code));

        assertEquals(4, setting.applyAsInt(changed));

        numbers().map(Arguments::get)
                .filter(other -> other[0] != key)
                .forEach(other -> assertEquals(valueOf(other[1], textOf(code)), valueOf(other[1], changed)));
    }

    @SuppressWarnings("unchecked")
    private static int valueOf(final Object setting, final TextConfiguration text) {
        return ((ToIntFunction<TextConfiguration>) setting).applyAsInt(text);
    }

    @ParameterizedTest
    @MethodSource("numbers")
    void givenNegativeNumber_whenApply_thenIgnoredWithWarning(
            final ConfigurationKey key,
            final ToIntFunction<TextConfiguration> setting
    ) {

        properties.put(key.property(), "-1");

        assertEquals(setting.applyAsInt(TextConfiguration.defaults()), setting.applyAsInt(textOf(applyToDefaults())));
        assertEquals(1, warnings.size());
        assertTrue(warnings.getFirst().startsWith("Ignoring " + key.property() + ": "));
    }

    @Test
    void whenNumbers_thenEveryTextFormatterKeyIsCovered() {
        assertEquals(ConfigurationKeys.TextFormatter.values().length, numbers().count());
    }

    @Test
    void givenCustomTreeStyle_whenApply_thenStyleKept() {

        final TreeStyle style = new DefaultTreeStyle();

        properties.put(TREE_MAXIMUM_CHILDREN.property(), "4");

        final ZealConfiguration code = withText(TextConfiguration.defaults().withTree(tree -> tree.withStyle(style)));

        assertSame(style, textOf(applyTo(code)).tree().style());
    }

    @Test
    void givenCustomFormatter_whenApply_thenFormatterKept() {

        final EvaluationFormatter custom = (evaluation, output) -> "Mellon";

        properties.put(MAXIMUM_LINE_WIDTH.property(), "80");
        properties.put(TIMING.property(), "true");

        final ZealConfiguration changed = applyTo(ZealConfiguration.defaults().withEvaluationFormatter(custom));

        assertSame(custom, changed.evaluationFormatter());
        assertTrue(changed.evaluation().isTimingOn());
    }

    // ------------------------------------------------------------------------
    // Trace names
    // ------------------------------------------------------------------------

    @Test
    void givenTraceNamesFromDifferentSources_whenApply_thenCombined() {

        variables.put(ROOT_CAUSES_TRACE_NAMES_PER_END.variable(), "8");
        properties.put(ROOT_CAUSES_MAXIMUM_TRACE_NAMES.property(), "20");

        final TextConfiguration text = textOf(applyToDefaults());

        assertEquals(20, text.rootCauses().maximumTraceNames());
        assertEquals(8, text.rootCauses().traceNamesPerEnd());
        assertEquals(List.of(), warnings);
    }

    @Test
    void givenTraceNamesThatDoNotFit_whenApply_thenBothIgnoredWithWarning() {

        properties.put(ROOT_CAUSES_MAXIMUM_TRACE_NAMES.property(), "5");
        properties.put(ROOT_CAUSES_TRACE_NAMES_PER_END.property(), "3");

        final TextConfiguration text = textOf(applyToDefaults());

        assertEquals(10, text.rootCauses().maximumTraceNames());
        assertEquals(2, text.rootCauses().traceNamesPerEnd());
        assertEquals(
                List.of("Ignoring zeal.text-formatter.root-causes.maximum-trace-names "
                        + "(ZEAL_TEXT_FORMATTER_ROOT_CAUSES_MAXIMUM_TRACE_NAMES) and "
                        + "zeal.text-formatter.root-causes.trace-names-per-end "
                        + "(ZEAL_TEXT_FORMATTER_ROOT_CAUSES_TRACE_NAMES_PER_END): "
                        + "The maximum number of trace names (twice the names per end) must be at least 6, but was 5"),
                warnings
        );
    }

    @Test
    void givenTraceNamesPerEndThatDoesNotFitCode_whenApply_thenIgnoredWithWarning() {

        variables.put(ROOT_CAUSES_TRACE_NAMES_PER_END.variable(), "6");

        assertEquals(2, textOf(applyToDefaults()).rootCauses().traceNamesPerEnd());
        assertEquals(1, warnings.size());
    }
}
