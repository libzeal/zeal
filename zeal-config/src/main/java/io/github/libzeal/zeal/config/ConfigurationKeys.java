package io.github.libzeal.zeal.config;

import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;
import io.github.libzeal.zeal.report.TextReportConfiguration;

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
     * The settings for text reports. They apply to every formatter that creates
     * text and follows them, including the default formatter.
     *
     * @see TextReportConfiguration
     */
    public enum TextReport implements ConfigurationKey {

        /**
         * Updates whether reports are colored ({@code true} or {@code false}).
         * This takes priority over the {@code NO_COLOR} environment variable.
         *
         * @see TextReportConfiguration#isColorOn()
         */
        COLOR(
                "zeal.report.text.color",
                "ZEAL_REPORT_TEXT_COLOR"
        ),

        /**
         * Updates the maximum width of a line in a report. Names and values
         * that do not fit are wrapped or shortened. A lower number creates
         * narrower reports, which usually have more lines.
         *
         * @see TextReportConfiguration#withMaximumLineWidth(int)
         */
        MAXIMUM_LINE_WIDTH(
                "zeal.report.text.maximum-line-width",
                "ZEAL_REPORT_TEXT_MAXIMUM_LINE_WIDTH"
        );

        private final String property;
        private final String variable;

        TextReport(final String property, final String variable) {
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
