package io.github.libzeal.zeal.assertion.config;

import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;
import io.github.libzeal.zeal.report.formatter.Formatter;
import io.github.libzeal.zeal.report.ReportConfiguration;
import io.github.libzeal.zeal.report.formatter.json.JsonFormatter;
import io.github.libzeal.zeal.report.formatter.text.CompactFormatter;
import io.github.libzeal.zeal.report.formatter.text.MessageFormatter;
import io.github.libzeal.zeal.report.formatter.text.TextFormatter;

/**
 * Every setting that can be changed from outside the code, grouped by what it
 * configures. See {@link ConfigurationKey} for how to set them.
 *
 * @author Justin Albano
 */
public final class ConfigurationKeys {

    private ConfigurationKeys() {
    }

    /**
     * The settings for evaluating expressions.
     *
     * @see EvaluationConfiguration
     */
    public enum Evaluation implements ConfigurationKey {

        /**
         * Updates whether evaluations are timed ({@code true} or
         * {@code false}). If {@code true}, reports show how long each
         * evaluation took, which makes each evaluation slightly slower. This
         * option is intended for debugging or showing maximal information, at
         * the expense of longer evaluation execution times. If {@code false},
         * the clock is never read and no durations are shown.
         *
         * @see EvaluationConfiguration#isTimingOn()
         */
        TIMING(
                "zeal.evaluation.timing",
                "ZEAL_EVALUATION_TIMING"
        );

        private final String property;
        private final String variable;

        Evaluation(final String property, final String variable) {
            this.property = property;
            this.variable = variable;
        }

        @Override
        public String property() {
            return property;
        }

        @Override
        public String variable() {
            return variable;
        }
    }

    /**
     * The settings for the report in the message of the exception that a failed
     * assertion throws. They do not affect the report of a failure listener.
     *
     * @see ReportConfiguration
     */
    public enum ExceptionReport implements ConfigurationKey {

        /**
         * Updates the format of the report, which is one of the following:
         * <ul>
         *     <li>{@code text}: The full report, which is the default (see
         *     {@link TextFormatter})</li>
         *     <li>{@code compact}: The message and a single line of text (see
         *     {@link CompactFormatter})</li>
         *     <li>{@code json}: JSON (see {@link JsonFormatter})</li>
         *     <li>{@code none}: Only the message supplied to the assertion (see
         *     {@link MessageFormatter})</li>
         * </ul>
         * If code already uses a formatter of the same kind, that formatter is
         * kept, along with its settings. Otherwise, it is replaced by the
         * default formatter of that kind. For example, if assertions are
         * configured to use {@link JsonFormatter} and {@code json} is selected,
         * the configured {@link JsonFormatter} is used rather than using a
         * default {@link JsonFormatter}.
         *
         * @see ReportConfiguration#withFormatter(Formatter)
         */
        FORMAT(
                "zeal.report.exception.format",
                "ZEAL_REPORT_EXCEPTION_FORMAT"
        ),

        /**
         * Updates whether reports are colored ({@code true} or {@code false}).
         * This takes priority over the {@code NO_COLOR} environment variable.
         * Formats that do not support color ignore it.
         *
         * @see ReportConfiguration#withColorOn()
         */
        COLOR(
                "zeal.report.exception.color",
                "ZEAL_REPORT_EXCEPTION_COLOR"
        ),

        /**
         * Updates the maximum width of a line in a report. Names and values
         * that do not fit are wrapped or shortened. A lower number creates
         * narrower reports, which usually have more lines. This only affects a
         * {@link TextFormatter} (the {@code text} format).
         *
         * @see TextFormatter#withMaximumLineWidth(int)
         */
        TEXT_MAXIMUM_LINE_WIDTH(
                "zeal.report.exception.text.maximum-line-width",
                "ZEAL_REPORT_EXCEPTION_TEXT_MAXIMUM_LINE_WIDTH"
        );

        private final String property;
        private final String variable;

        ExceptionReport(final String property, final String variable) {
            this.property = property;
            this.variable = variable;
        }

        @Override
        public String property() {
            return property;
        }

        @Override
        public String variable() {
            return variable;
        }
    }
}
