package io.github.libzeal.zeal.assertion.config;

import io.github.libzeal.zeal.config.ImplicitConfiguration;
import io.github.libzeal.zeal.report.formatter.Formatter;
import io.github.libzeal.zeal.report.formatter.json.JsonFormatter;
import io.github.libzeal.zeal.report.formatter.text.CompactFormatter;
import io.github.libzeal.zeal.report.formatter.text.MessageFormatter;
import io.github.libzeal.zeal.report.formatter.text.TextFormatter;
import io.github.libzeal.zeal.report.formatter.text.layout.DetailedLayout;
import io.github.libzeal.zeal.report.formatter.text.theme.Theme;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ImplicitAssertionConfigurationTest {

    private static final Name TIMING = new Name("zeal.evaluation.timing", "ZEAL_EVALUATION_TIMING");
    private static final Name FORMAT = new Name("zeal.report.exception.format", "ZEAL_REPORT_EXCEPTION_FORMAT");
    private static final Name COLOR = new Name("zeal.report.exception.color", "ZEAL_REPORT_EXCEPTION_COLOR");
    private static final Name TEXT_MAXIMUM_LINE_WIDTH = new Name(
            "zeal.report.exception.text.maximum-line-width",
            "ZEAL_REPORT_EXCEPTION_TEXT_MAXIMUM_LINE_WIDTH"
    );
    private static final String NO_COLOR = "NO_COLOR";

    private record Name(String property, String variable) {
    }

    private final Map<String, String> properties = new HashMap<>();
    private final Map<String, String> variables = new HashMap<>();
    private final List<String> warnings = new ArrayList<>();

    private ImplicitConfiguration<AssertionConfiguration> implicit() {
        return ImplicitAssertionConfiguration.readFrom(new TestEnvironment(properties, variables, warnings));
    }

    private AssertionConfiguration updateTo(final AssertionConfiguration code) {

        final ImplicitConfiguration<AssertionConfiguration> implicit = implicit();

        implicit.update(ignored -> code);

        return implicit.current();
    }

    private AssertionConfiguration updateToDefaults() {
        return updateTo(AssertionConfiguration.defaults());
    }

    private static AssertionConfiguration withLineWidth(final int width) {
        return AssertionConfiguration.defaults().withExceptionReport(
                report -> report.withFormatter(new TextFormatter().withMaximumLineWidth(width))
        );
    }

    private static int lineWidthOf(final AssertionConfiguration configuration) {
        return assertInstanceOf(TextFormatter.class, configuration.exceptionReport().formatter()).maximumLineWidth();
    }

    // ------------------------------------------------------------------------
    // Priority
    // ------------------------------------------------------------------------

    @Test
    void givenNothingSet_whenUpdate_thenCodeUnchanged() {

        final AssertionConfiguration code = withLineWidth(100);

        assertEquals(code, updateTo(code));
    }

    @Test
    void givenVariable_whenUpdate_thenReplacesCode() {

        variables.put(TEXT_MAXIMUM_LINE_WIDTH.variable(), "90");

        final AssertionConfiguration code = withLineWidth(100);

        assertEquals(90, lineWidthOf(updateTo(code)));
    }

    @Test
    void givenVariableOutOfRange_whenUpdate_thenCodeUsedWithWarning() {

        variables.put(TEXT_MAXIMUM_LINE_WIDTH.variable(), "0");

        final AssertionConfiguration code = withLineWidth(100);

        assertEquals(code, updateTo(code));
        assertEquals(
                List.of("Ignoring ZEAL_REPORT_EXCEPTION_TEXT_MAXIMUM_LINE_WIDTH: "
                        + "Expected a whole number that is at least 1, but was '0'"),
                warnings
        );
    }

    @Test
    void givenProperty_whenUpdate_thenPropertyKeptAndChangeReceivesOnlyCode() {

        properties.put(TIMING.property(), "true");

        final ImplicitConfiguration<AssertionConfiguration> implicit = implicit();

        assertTrue(implicit.current().evaluation().isTimingOn());

        implicit.update(code -> {

            assertFalse(code.evaluation().isTimingOn());

            return code.withEvaluation(evaluation -> evaluation.withTimingOff());
        });

        assertTrue(implicit.current().evaluation().isTimingOn());
    }

    // ------------------------------------------------------------------------
    // Timing
    // ------------------------------------------------------------------------

    @Test
    void givenTimingTrue_whenUpdate_thenTimingOn() {

        properties.put(TIMING.property(), "true");

        assertTrue(updateToDefaults().evaluation().isTimingOn());
    }

    @Test
    void givenTimingFalse_whenUpdateToTimingOn_thenTimingOff() {

        variables.put(TIMING.variable(), "false");

        final AssertionConfiguration code = AssertionConfiguration.defaults().withEvaluation(e -> e.withTimingOn());

        assertFalse(updateTo(code).evaluation().isTimingOn());
    }

    @ParameterizedTest
    @ValueSource(strings = { "", "yes", "TRUE", "ture", "1", " true" })
    void givenInvalidTiming_whenUpdate_thenIgnoredWithWarning(final String value) {

        properties.put(TIMING.property(), value);

        assertFalse(updateToDefaults().evaluation().isTimingOn());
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
                // property, ZEAL_REPORT_EXCEPTION_COLOR, NO_COLOR, code, result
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
    void givenColorSettings_whenUpdate_thenMostSpecificUsed(
            final String property,
            final String variable,
            final String noColor,
            final boolean isOnInCode,
            final boolean expected
    ) {

        properties.put(COLOR.property(), property);
        variables.put(COLOR.variable(), variable);
        variables.put(NO_COLOR, noColor);

        final AssertionConfiguration code = AssertionConfiguration.defaults()
                .withExceptionReport(report -> isOnInCode ? report.withColorOn() : report.withColorOff());

        assertEquals(expected, updateTo(code).exceptionReport().formatConfiguration().isColorOn());
        assertEquals(List.of(), warnings);
    }

    @Test
    void givenInvalidColorAndNoColor_whenUpdate_thenColorOffWithWarning() {

        variables.put(COLOR.variable(), "always");
        variables.put(NO_COLOR, "1");

        final AssertionConfiguration code = AssertionConfiguration.defaults().withExceptionReport(report -> report.withColorOn());

        assertFalse(updateTo(code).exceptionReport().formatConfiguration().isColorOn());
        assertEquals(
                List.of("Ignoring ZEAL_REPORT_EXCEPTION_COLOR: Expected true or false, but was 'always'"),
                warnings
        );
    }

    // ------------------------------------------------------------------------
    // Line width
    // ------------------------------------------------------------------------

    @Test
    void givenLineWidth_whenUpdate_thenOtherReportSettingsKept() {

        properties.put(TEXT_MAXIMUM_LINE_WIDTH.property(), "80");

        final AssertionConfiguration code = AssertionConfiguration.defaults()
                .withExceptionReport(report -> report.withColorOn());

        assertEquals(80, lineWidthOf(updateTo(code)));
        assertTrue(updateTo(code).exceptionReport().formatConfiguration().isColorOn());
    }

    @Test
    void givenLineWidthAndOtherFormatter_whenUpdate_thenFormatterKeptAndOtherSettingsApplied() {

        final Formatter custom = new FixedFormatter("Mellon");

        properties.put(TEXT_MAXIMUM_LINE_WIDTH.property(), "80");
        properties.put(TIMING.property(), "true");

        final AssertionConfiguration changed = updateTo(AssertionConfiguration.defaults()
                .withExceptionReport(report -> report.withFormatter(custom)));

        assertSame(custom, changed.exceptionReport().formatter());
        assertTrue(changed.evaluation().isTimingOn());
    }

    @Test
    void givenLineWidthAndCustomTextFormatter_whenUpdate_thenLayoutAndThemeKept() {

        final DetailedLayout layout = DetailedLayout.defaults().withTree(tree -> tree.withMaximumChildren(20));
        final Theme theme = new Theme() {};

        properties.put(TEXT_MAXIMUM_LINE_WIDTH.property(), "80");

        final AssertionConfiguration changed = updateTo(AssertionConfiguration.defaults()
                .withExceptionReport(report -> report.withFormatter(new TextFormatter(layout, theme))));

        assertEquals(new TextFormatter(layout, theme, 80), changed.exceptionReport().formatter());
    }

    @Test
    void givenFailureListener_whenUpdate_thenItsReportIsNotChanged() {

        properties.put(TEXT_MAXIMUM_LINE_WIDTH.property(), "80");
        variables.put(NO_COLOR, "1");

        final AssertionConfiguration code = AssertionConfiguration.defaults()
                .withFailureListener(failure -> { }, report -> report.withColorOn());

        assertEquals(code.failureListeners(), updateTo(code).failureListeners());
    }

    // ------------------------------------------------------------------------
    // Format
    // ------------------------------------------------------------------------

    private static AssertionConfiguration withFormatter(final Formatter formatter) {
        return AssertionConfiguration.defaults().withExceptionReport(report -> report.withFormatter(formatter));
    }

    static Stream<Arguments> formats() {
        return Stream.of(
                Arguments.of("text", TextFormatter.class),
                Arguments.of("compact", CompactFormatter.class),
                Arguments.of("json", JsonFormatter.class),
                Arguments.of("none", MessageFormatter.class)
        );
    }

    @ParameterizedTest
    @MethodSource("formats")
    void givenFormat_whenUpdate_thenFormatterOfThatKindReplacesCode(
            final String format,
            final Class<? extends Formatter> expected
    ) {

        properties.put(FORMAT.property(), format);

        final AssertionConfiguration changed = updateTo(withFormatter(new FixedFormatter("Mellon")));

        assertInstanceOf(expected, changed.exceptionReport().formatter());
        assertEquals(List.of(), warnings);
    }

    static Stream<Arguments> formattersInCode() {
        return Stream.of(
                Arguments.of("text", new TextFormatter().withMaximumLineWidth(100)),
                Arguments.of("compact", new CompactFormatter()),
                Arguments.of("json", new JsonFormatter().withCauses(causes -> causes.withMaximum(5))),
                Arguments.of("none", new MessageFormatter())
        );
    }

    @ParameterizedTest
    @MethodSource("formattersInCode")
    void givenFormatOfSameKindInCode_whenUpdate_thenFormatterInCodeKept(final String format, final Formatter formatter) {

        variables.put(FORMAT.variable(), format);

        assertSame(formatter, updateTo(withFormatter(formatter)).exceptionReport().formatter());
    }

    @Test
    void givenTextFormatAndOtherSettings_whenUpdate_thenAllApplied() {

        properties.put(TEXT_MAXIMUM_LINE_WIDTH.property(), "80");
        properties.put(COLOR.property(), "true");
        properties.put(FORMAT.property(), "text");

        final AssertionConfiguration changed = updateTo(withFormatter(new JsonFormatter()));

        assertEquals(80, lineWidthOf(changed));
        assertTrue(changed.exceptionReport().formatConfiguration().isColorOn());
    }

    @Test
    void givenLineWidthAndOtherFormat_whenUpdate_thenLineWidthIgnored() {

        properties.put(FORMAT.property(), "compact");
        properties.put(TEXT_MAXIMUM_LINE_WIDTH.property(), "80");

        assertInstanceOf(CompactFormatter.class, updateToDefaults().exceptionReport().formatter());
        assertEquals(List.of(), warnings);
    }

    @Test
    void givenInvalidLineWidth_whenFormatterChanges_thenOnlyWarnedIfItApplies() {

        properties.put(TEXT_MAXIMUM_LINE_WIDTH.property(), "wide");

        updateTo(withFormatter(new TextFormatter()));

        assertEquals(1, warnings.size());

        warnings.clear();
        properties.put(FORMAT.property(), "json");
        updateToDefaults();

        assertEquals(List.of(), warnings);
    }

    @ParameterizedTest
    @ValueSource(strings = { "", "TEXT", "xml", "io.github.libzeal.zeal.report.formatter.json.JsonFormatter" })
    void givenUnknownFormat_whenUpdate_thenIgnoredWithWarning(final String format) {

        properties.put(FORMAT.property(), format);

        final AssertionConfiguration code = AssertionConfiguration.defaults();

        assertEquals(code, updateTo(code));
        assertEquals(
                List.of("Ignoring zeal.report.exception.format: "
                        + "Expected text, compact, json, or none, but was '" + format + "'"),
                warnings
        );
    }
}
