package io.github.libzeal.zeal.config;

import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;
import io.github.libzeal.zeal.report.EvaluationFormatter;
import io.github.libzeal.zeal.report.OutputConfiguration;
import io.github.libzeal.zeal.report.text.DetailedTextEvaluationFormatter;
import io.github.libzeal.zeal.report.text.TextConfiguration;
import io.github.libzeal.zeal.report.text.TextConfiguration.RootCausesConfiguration;
import io.github.libzeal.zeal.report.text.TextConfiguration.TreeConfiguration;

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
     * The settings for all outputs, including formatters and other forms of
     * output written to logs and consoles (such as colorization).
     *
     * @see OutputConfiguration
     */
    public enum Output implements ConfigurationKey {

        /**
         * Updates whether output is colored ({@code true} or {@code false}).
         * This takes priority over the {@code NO_COLOR} environment variable.
         *
         * @see OutputConfiguration#isColorOn()
         */
        COLOR(
                "zeal.output.color",
                "ZEAL_OUTPUT_COLOR"
        );

        private final String property;
        private final String variable;

        Output(final String property, final String variable) {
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
     * The settings of the {@link DetailedTextEvaluationFormatter}. These
     * settings do not apply to any other formatter. For example, if the default
     * {@link EvaluationFormatter} formatter is changed, these settings are
     * ignored.
     *
     * @see TextConfiguration
     */
    public enum TextFormatter implements ConfigurationKey {

        /**
         * Updates the maximum width of a line in a report. Names and values
         * that do not fit are wrapped or shortened. A lower number creates
         * narrower reports, which usually have more lines.
         *
         * @see TextConfiguration#withMaximumLineWidth(int)
         */
        MAXIMUM_LINE_WIDTH(
                "zeal.text-formatter.maximum-line-width",
                "ZEAL_TEXT_FORMATTER_MAXIMUM_LINE_WIDTH"
        ),

        /**
         * Updates the maximum number of root causes listed in a report. The
         * remaining root causes are only counted, so a higher number shows the
         * details of more failures.
         *
         * @see RootCausesConfiguration#withMaximumListed(int)
         */
        ROOT_CAUSES_MAXIMUM_LISTED(
                "zeal.text-formatter.root-causes.maximum-listed",
                "ZEAL_TEXT_FORMATTER_ROOT_CAUSES_MAXIMUM_LISTED"
        ),

        /**
         * Updates the maximum width of a value in a root cause, such as the
         * expected or actual value. A longer value is wrapped onto the next
         * line.
         *
         * @see RootCausesConfiguration#withMaximumValueWidth(int)
         */
        ROOT_CAUSES_MAXIMUM_VALUE_WIDTH(
                "zeal.text-formatter.root-causes.maximum-value-width",
                "ZEAL_TEXT_FORMATTER_ROOT_CAUSES_MAXIMUM_VALUE_WIDTH"
        ),

        /**
         * Updates the maximum number of lines that a value in a root cause is
         * wrapped to. A value that needs more lines is shortened, so a higher
         * number shows more of a long value.
         *
         * @see RootCausesConfiguration#withMaximumValueLines(int)
         */
        ROOT_CAUSES_MAXIMUM_VALUE_LINES(
                "zeal.text-formatter.root-causes.maximum-value-lines",
                "ZEAL_TEXT_FORMATTER_ROOT_CAUSES_MAXIMUM_VALUE_LINES"
        ),

        /**
         * Updates the maximum number of names shown in a cause trace, which is
         * the path to a root cause. The middle of a longer trace is left out.
         * This must be at least twice {@link #ROOT_CAUSES_TRACE_NAMES_PER_END}.
         * If they do not fit each other, both are ignored.
         *
         * @see RootCausesConfiguration#withTraceNames(int, int)
         */
        ROOT_CAUSES_MAXIMUM_TRACE_NAMES(
                "zeal.text-formatter.root-causes.maximum-trace-names",
                "ZEAL_TEXT_FORMATTER_ROOT_CAUSES_MAXIMUM_TRACE_NAMES"
        ),

        /**
         * Updates the number of names kept at each end of a cause trace when
         * its middle is left out (see
         * {@link #ROOT_CAUSES_MAXIMUM_TRACE_NAMES}). For example, {@code 1}
         * only keeps the first and last names.
         *
         * @see RootCausesConfiguration#withTraceNames(int, int)
         */
        ROOT_CAUSES_TRACE_NAMES_PER_END(
                "zeal.text-formatter.root-causes.trace-names-per-end",
                "ZEAL_TEXT_FORMATTER_ROOT_CAUSES_TRACE_NAMES_PER_END"
        ),

        /**
         * Updates the maximum number of children shown for each evaluation in
         * the tree. The remaining children are only counted. Root causes and
         * the paths to them are always shown and do not count towards this
         * maximum.
         *
         * @see TreeConfiguration#withMaximumChildren(int)
         */
        TREE_MAXIMUM_CHILDREN(
                "zeal.text-formatter.tree.maximum-children",
                "ZEAL_TEXT_FORMATTER_TREE_MAXIMUM_CHILDREN"
        ),

        /**
         * Updates the maximum number of lines in the tree. After this many
         * lines, only root causes and the paths to them are shown, so the tree
         * can still be longer than this maximum.
         *
         * @see TreeConfiguration#withMaximumLines(int)
         */
        TREE_MAXIMUM_LINES(
                "zeal.text-formatter.tree.maximum-lines",
                "ZEAL_TEXT_FORMATTER_TREE_MAXIMUM_LINES"
        ),

        /**
         * Updates the maximum depth of the tree. Evaluations that are deeper
         * are only counted. A root cause that is deeper is still shown, but the
         * middle of the path to it is left out.
         *
         * @see TreeConfiguration#withMaximumDepth(int)
         */
        TREE_MAXIMUM_DEPTH(
                "zeal.text-formatter.tree.maximum-depth",
                "ZEAL_TEXT_FORMATTER_TREE_MAXIMUM_DEPTH"
        ),

        /**
         * Updates the depth to which every evaluation in the tree is expanded.
         * Below this depth, only root causes and the evaluations on the paths
         * to them show their children. The children of others are only counted.
         * A lower number keeps the tree focused on what failed.
         *
         * @see TreeConfiguration#withMaximumExpandedDepth(int)
         */
        TREE_MAXIMUM_EXPANDED_DEPTH(
                "zeal.text-formatter.tree.maximum-expanded-depth",
                "ZEAL_TEXT_FORMATTER_TREE_MAXIMUM_EXPANDED_DEPTH"
        );

        private final String property;
        private final String variable;

        TextFormatter(final String property, final String variable) {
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
