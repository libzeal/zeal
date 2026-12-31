package io.github.libzeal.zeal.assertion.config;

import io.github.libzeal.zeal.config.Environment;
import io.github.libzeal.zeal.config.ExternalSettings;
import io.github.libzeal.zeal.report.ReportConfiguration;
import io.github.libzeal.zeal.report.formatter.Formatter;
import io.github.libzeal.zeal.report.formatter.json.JsonFormatter;
import io.github.libzeal.zeal.report.formatter.text.CompactFormatter;
import io.github.libzeal.zeal.report.formatter.text.MessageFormatter;
import io.github.libzeal.zeal.report.formatter.text.TextFormatter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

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
import static org.junit.jupiter.params.provider.Arguments.arguments;

class ExceptionReportSettingsTest {

    private static final String FORMAT = "zeal.report.exception.format";
    private static final String COLOR = "zeal.report.exception.color";
    private static final String LINE_WIDTH = "zeal.report.exception.text.maximum-line-width";

    private final Map<String, String> properties = new HashMap<>();
    private final Map<String, String> variables = new HashMap<>();
    private final List<String> warnings = new ArrayList<>();

    private ReportConfiguration applyTo(final ReportConfiguration report) {

        final Environment environment = new TestEnvironment(properties, variables, warnings);

        return ExternalSettings.read(ExceptionReportSettings.all(), environment).applyTo(report);
    }

    private static ReportConfiguration withFormatter(final Formatter formatter) {
        return ReportConfiguration.defaults().withFormatter(formatter);
    }

    private static Stream<Arguments> formats() {
        return Stream.of(
                arguments("text", new TextFormatter()),
                arguments("compact", new CompactFormatter()),
                arguments("json", new JsonFormatter()),
                arguments("none", new MessageFormatter())
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("formats")
    void givenFormat_whenAll_thenFormatterOfThatKindUsed(final String format, final Formatter expected) {

        properties.put(FORMAT, format);

        final Formatter formatter = applyTo(withFormatter(new FixedFormatter("Mellon"))).formatter();

        assertInstanceOf(expected.getClass(), formatter);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("formats")
    void givenFormatOfSameKind_whenAll_thenFormatterKept(final String format, final Formatter formatter) {

        properties.put(FORMAT, format);

        assertSame(formatter, applyTo(withFormatter(formatter)).formatter());
    }

    @Test
    void givenUnsupportedFormat_whenAll_thenIgnoredWithWarning() {

        properties.put(FORMAT, "xml");

        assertEquals(ReportConfiguration.defaults(), applyTo(ReportConfiguration.defaults()));
        assertEquals(
                List.of("Ignoring " + FORMAT + ": Expected text, compact, json, or none, but was 'xml'"),
                warnings
        );
    }

    @Test
    void givenNoColor_whenAll_thenColorOff() {

        variables.put("NO_COLOR", "1");

        assertFalse(applyTo(ReportConfiguration.defaults().withColorOn()).formatConfiguration().isColorOn());
    }

    @Test
    void givenEmptyNoColor_whenAll_thenColorKept() {

        variables.put("NO_COLOR", "");

        assertTrue(applyTo(ReportConfiguration.defaults().withColorOn()).formatConfiguration().isColorOn());
    }

    @Test
    void givenColorTrue_whenAll_thenColorOn() {

        properties.put(COLOR, "true");

        assertTrue(applyTo(ReportConfiguration.defaults()).formatConfiguration().isColorOn());
    }

    @Test
    void givenColorFalse_whenAll_thenColorOff() {

        properties.put(COLOR, "false");

        assertFalse(applyTo(ReportConfiguration.defaults().withColorOn()).formatConfiguration().isColorOn());
    }

    @Test
    void givenLineWidth_whenAll_thenUsedByTextFormatter() {

        properties.put(LINE_WIDTH, "80");

        final Formatter formatter = applyTo(withFormatter(new TextFormatter())).formatter();

        assertEquals(80, assertInstanceOf(TextFormatter.class, formatter).maximumLineWidth());
    }

    @Test
    void givenLineWidthAndOtherFormatter_whenAll_thenFormatterKept() {

        properties.put(LINE_WIDTH, "80");

        final Formatter formatter = new CompactFormatter();

        assertSame(formatter, applyTo(withFormatter(formatter)).formatter());
    }
}
