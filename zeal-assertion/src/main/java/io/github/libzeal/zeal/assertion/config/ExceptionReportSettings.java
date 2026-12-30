package io.github.libzeal.zeal.assertion.config;

import io.github.libzeal.zeal.config.ExternalSetting;
import io.github.libzeal.zeal.report.ReportConfiguration;
import io.github.libzeal.zeal.report.formatter.Formatter;
import io.github.libzeal.zeal.report.formatter.json.JsonFormatter;
import io.github.libzeal.zeal.report.formatter.text.CompactFormatter;
import io.github.libzeal.zeal.report.formatter.text.MessageFormatter;
import io.github.libzeal.zeal.report.formatter.text.TextFormatter;

import java.util.List;
import java.util.function.Supplier;

import static io.github.libzeal.zeal.config.SettingValues.parseBoolean;
import static io.github.libzeal.zeal.config.SettingValues.parsePositiveNumber;

/**
 * The external settings for the report in the message of the exception that a
 * failed assertion throws. They are listed in {@link AssertionConfiguration}.
 *
 * @author Justin Albano
 */
final class ExceptionReportSettings {

    private ExceptionReportSettings() {
    }

    /**
     * Creates the settings in the order that they are applied.
     *
     * @return Every setting.
     */
    static List<ExternalSetting<ReportConfiguration>> all() {
        // Each setting is applied to the result of the previous one, so the
        // format comes before the settings of a single format, and NO_COLOR
        // before Zeal's own color setting, which is more specific
        return List.of(
                ExternalSetting.of("zeal.report.exception.format", ExceptionReportSettings::withFormat),
                ExternalSetting.ofVariable("NO_COLOR", ExceptionReportSettings::withNoColor),
                ExternalSetting.of("zeal.report.exception.color", ExceptionReportSettings::withColor),
                ExternalSetting.of(
                        "zeal.report.exception.text.maximum-line-width",
                        ExceptionReportSettings::withTextMaximumLineWidth
                )
        );
    }

    private static ReportConfiguration withFormat(final ReportConfiguration report, final String format) {
        return switch (format) {
            case "text" ->
                    withFormatter(report, TextFormatter.class, TextFormatter::new);
            case "compact" ->
                    withFormatter(report, CompactFormatter.class, CompactFormatter::new);
            case "json" ->
                    withFormatter(report, JsonFormatter.class, JsonFormatter::new);
            case "none" ->
                    withFormatter(report, MessageFormatter.class, MessageFormatter::new);
            default -> throw new UnsupportedFormatException(format);
        };
    }

    private static <T extends Formatter> ReportConfiguration withFormatter(
            final ReportConfiguration report,
            final Class<T> type,
            final Supplier<T> defaultFormatter
    ) {
        // A formatter of the same type is kept, since returning a new formatter
        // would wipe away any configuration changes made to the formatter
        return type.isInstance(report.formatter()) ?
                report :
                report.withFormatter(defaultFormatter.get());
    }

    private static ReportConfiguration withNoColor(final ReportConfiguration report, final String value) {
        // See https://no-color.org: Any value turns color off, except an empty
        // one
        return value.isEmpty() ? report : report.withColorOff();
    }

    private static ReportConfiguration withColor(final ReportConfiguration report, final String value) {
        return parseBoolean(value) ? report.withColorOn() : report.withColorOff();
    }

    private static ReportConfiguration withTextMaximumLineWidth(
            final ReportConfiguration report,
            final String value
    ) {
        // The value is only checked if there is a text formatter to use it
        return report.formatter() instanceof final TextFormatter formatter ?
                report.withFormatter(formatter.withMaximumLineWidth(parsePositiveNumber(value))) :
                report;
    }

    /**
     * Thrown if there is no format with the supplied name. Its message is
     * logged as a warning.
     */
    private static final class UnsupportedFormatException extends IllegalArgumentException {

        private UnsupportedFormatException(final String format) {
            super("Expected text, compact, json, or none, but was '" + format + "'");
        }
    }
}
