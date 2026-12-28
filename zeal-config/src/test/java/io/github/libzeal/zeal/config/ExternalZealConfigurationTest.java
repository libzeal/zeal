package io.github.libzeal.zeal.config;

import io.github.libzeal.zeal.report.EvaluationFormatter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static io.github.libzeal.zeal.config.ConfigurationKeys.Evaluation.TIMING;
import static io.github.libzeal.zeal.config.ConfigurationKeys.TextReport.COLOR;
import static io.github.libzeal.zeal.config.ConfigurationKeys.TextReport.MAXIMUM_LINE_WIDTH;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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

    private static ZealConfiguration withLineWidth(final int width) {
        return ZealConfiguration.defaults().withReport(report -> report.withText(text -> text.withMaximumLineWidth(width)));
    }

    private static int lineWidthOf(final ZealConfiguration configuration) {
        return configuration.report().text().maximumLineWidth();
    }

    // ------------------------------------------------------------------------
    // Priority
    // ------------------------------------------------------------------------

    @Test
    void givenNothingSet_whenApply_thenCodeUnchanged() {

        final ZealConfiguration code = withLineWidth(100);

        assertSame(code, applyTo(code));
    }

    @Test
    void givenVariable_whenApply_thenReplacesCode() {

        variables.put(MAXIMUM_LINE_WIDTH.variable(), "90");

        final ZealConfiguration code = withLineWidth(100);

        assertEquals(90, lineWidthOf(applyTo(code)));
    }

    @Test
    void givenPropertyAndVariable_whenApply_thenPropertyUsed() {

        properties.put(MAXIMUM_LINE_WIDTH.property(), "80");
        variables.put(MAXIMUM_LINE_WIDTH.variable(), "90");

        assertEquals(80, lineWidthOf(applyToDefaults()));
    }

    @Test
    void givenInvalidProperty_whenApply_thenVariableUsedWithWarning() {

        properties.put(MAXIMUM_LINE_WIDTH.property(), "wide");
        variables.put(MAXIMUM_LINE_WIDTH.variable(), "90");

        assertEquals(90, lineWidthOf(applyToDefaults()));
        assertEquals(
                List.of("Ignoring zeal.report.text.maximum-line-width: Expected a whole number, but was 'wide'"),
                warnings
        );
    }

    @Test
    void givenVariableOutOfRange_whenApply_thenCodeUsedWithWarning() {

        variables.put(MAXIMUM_LINE_WIDTH.variable(), "0");

        final ZealConfiguration code = withLineWidth(100);

        assertSame(code, applyTo(code));
        assertEquals(
                List.of("Ignoring ZEAL_REPORT_TEXT_MAXIMUM_LINE_WIDTH: "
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
                // property, ZEAL_REPORT_TEXT_COLOR, NO_COLOR, code, result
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
                .withReport(report -> report.withText(text -> isOnInCode ? text.withColorOn() : text.withColorOff()));

        assertEquals(expected, applyTo(code).report().text().isColorOn());
        assertEquals(List.of(), warnings);
    }

    @Test
    void givenInvalidColorAndNoColor_whenApply_thenColorOffWithWarning() {

        variables.put(COLOR.variable(), "always");
        variables.put(ExternalZealConfiguration.NO_COLOR, "1");

        final ZealConfiguration code = ZealConfiguration.defaults().withReport(report -> report.withText(text -> text.withColorOn()));

        assertFalse(applyTo(code).report().text().isColorOn());
        assertEquals(
                List.of("Ignoring ZEAL_REPORT_TEXT_COLOR: Expected true or false, but was 'always'"),
                warnings
        );
    }

    // ------------------------------------------------------------------------
    // Line width
    // ------------------------------------------------------------------------

    @Test
    void givenLineWidth_whenApply_thenOtherTextSettingsKept() {

        properties.put(MAXIMUM_LINE_WIDTH.property(), "80");

        final ZealConfiguration code = ZealConfiguration.defaults()
                .withReport(report -> report.withText(text -> text.withColorOn()));

        assertEquals(80, lineWidthOf(applyTo(code)));
        assertTrue(applyTo(code).report().text().isColorOn());
    }

    @Test
    void givenCustomFormatter_whenApply_thenFormatterKeptAndSettingsApplied() {

        final EvaluationFormatter custom = (evaluation, configuration) -> "Mellon";

        properties.put(MAXIMUM_LINE_WIDTH.property(), "80");
        properties.put(TIMING.property(), "true");

        final ZealConfiguration changed = applyTo(ZealConfiguration.defaults().withEvaluationFormatter(custom));

        assertSame(custom, changed.evaluationFormatter());
        assertEquals(80, lineWidthOf(changed));
        assertTrue(changed.evaluation().isTimingOn());
    }
}
