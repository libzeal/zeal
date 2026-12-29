package io.github.libzeal.zeal.assertion.config;

import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;
import io.github.libzeal.zeal.report.ReportConfiguration;
import io.github.libzeal.zeal.report.text.TextFormatter;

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
     * The settings for text reports.
     *
     * @see ReportConfiguration
     */
    public enum ExceptionReport implements ConfigurationKey {

        FORMAT(
                "zeal.report.exception.format",
                "ZEAL_REPORT_EXCEPTION_FORMAT"
        ),

        /**
         * Updates whether reports are colored ({@code true} or {@code false}).
         * This takes priority over the {@code NO_COLOR} environment variable.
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
         * narrower reports, which usually have more lines.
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
