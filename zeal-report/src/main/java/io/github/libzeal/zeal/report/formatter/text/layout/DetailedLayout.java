package io.github.libzeal.zeal.report.formatter.text.layout;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.report.FailedAssertion;
import io.github.libzeal.zeal.report.formatter.text.block.Block;
import io.github.libzeal.zeal.report.formatter.text.block.Blocks;
import io.github.libzeal.zeal.report.formatter.text.block.Lines;
import io.github.libzeal.zeal.report.formatter.text.block.Section;
import io.github.libzeal.zeal.report.tree.TreeLimits;

import java.util.function.UnaryOperator;

import static io.github.libzeal.zeal.report.tree.Limits.requireAtLeast;
import static java.util.Objects.requireNonNull;

/**
 * The default layout, which provides a summary of an evaluation, information
 * about the root causes if it failed, and a tree-based view of the evaluation.
 * The limits keep a report readable, and only take effect for very large or
 * abnormally long content, so that typical content is shown in full.
 * <p>
 * This layout is immutable. Each {@code with} method returns a copy with some
 * of its settings changed, so a layout is created by starting from the
 * defaults. For example:
 * <pre>{@code
 * final DetailedLayout layout = DetailedLayout.defaults()
 *         .withRootCauses(r -> r.withMaximumListed(5))
 *         .withTree(t -> t.withMaximumChildren(9));
 * }</pre>
 *
 * @author Justin Albano
 */
public final class DetailedLayout implements Layout {

    private static final DetailedLayout DEFAULTS = new DetailedLayout(
            RootCausesConfiguration.DEFAULTS,
            TreeConfiguration.DEFAULTS
    );

    private final RootCausesConfiguration rootCauses;
    private final TreeConfiguration tree;

    private DetailedLayout(final RootCausesConfiguration rootCauses, final TreeConfiguration tree) {
        this.rootCauses = requireNonNull(rootCauses);
        this.tree = requireNonNull(tree);
    }

    /**
     * Obtains the default layout.
     *
     * @return The default layout.
     */
    public static DetailedLayout defaults() {
        return DEFAULTS;
    }

    /**
     * Obtains the configuration of the root causes section.
     *
     * @return The configuration of the root causes section.
     */
    public RootCausesConfiguration rootCauses() {
        return rootCauses;
    }

    /**
     * Creates a copy of this layout with changed settings for the root causes
     * section. For example:
     * <pre>{@code
     * DetailedLayout.defaults().withRootCauses(r -> r.withMaximumListed(5));
     * }</pre>
     *
     * @param change
     *         Creates the new settings from the current ones.
     *
     * @return The copy of this layout.
     *
     * @throws NullPointerException
     *         The supplied function or its result is {@code null}.
     */
    public DetailedLayout withRootCauses(final UnaryOperator<RootCausesConfiguration> change) {
        return new DetailedLayout(change.apply(rootCauses), tree);
    }

    /**
     * Obtains the configuration of the evaluation tree.
     *
     * @return The configuration of the evaluation tree.
     */
    public TreeConfiguration tree() {
        return tree;
    }

    /**
     * Creates a copy of this layout with changed settings for the evaluation
     * tree. For example:
     * <pre>{@code
     * DetailedLayout.defaults().withTree(t -> t.withMaximumChildren(20));
     * }</pre>
     *
     * @param change
     *         Creates the new settings from the current ones.
     *
     * @return The copy of this layout.
     *
     * @throws NullPointerException
     *         The supplied function or its result is {@code null}.
     */
    public DetailedLayout withTree(final UnaryOperator<TreeConfiguration> change) {
        return new DetailedLayout(rootCauses, change.apply(tree));
    }

    @Override
    public Block arrange(final Evaluation evaluation) {
        return Blocks.stacked()
                .add(Summary.of(evaluation))
                .addIf(!evaluation.isTrue(), () -> RootCauses.of(evaluation, rootCauses))
                .add(Section.of(Tree.of(evaluation, tree)).heading("Evaluation").spaceAbove(1));
    }

    @Override
    public Block arrangeFailure(final FailedAssertion failure) {
        return Blocks.stacked()
                .add(Blocks.fixed(Lines.verbatim(failure.message().orElse(""))))
                .add(Section.of(arrange(failure.evaluation())).spaceAbove(1).spaceBelow(1))
                // Java prints the stack trace right after the message
                .add(Blocks.fixed(Lines.of("Stack trace:")));
    }

    /**
     * The configuration of the root causes section (see {@link RootCauses}).
     *
     * @author Justin Albano
     */
    public static final class RootCausesConfiguration {

        private static final RootCausesConfiguration DEFAULTS = new RootCausesConfiguration(
                9,
                100,
                5,
                10,
                2,
                new SplitDiffFormatter()
        );

        private final int maximumListed;
        private final int maximumValueWidth;
        private final int maximumValueLines;
        private final int maximumTraceNames;
        private final int traceNamesPerEnd;
        private final DiffFormatter diffFormatter;

        private RootCausesConfiguration(
                final int maximumListed,
                final int maximumValueWidth,
                final int maximumValueLines,
                final int maximumTraceNames,
                final int traceNamesPerEnd,
                final DiffFormatter diffFormatter
        ) {
            this.maximumListed = requireAtLeast(1, maximumListed, "maximum number of root causes listed");
            this.maximumValueWidth = requireAtLeast(1, maximumValueWidth, "maximum value width");
            this.maximumValueLines = requireAtLeast(1, maximumValueLines, "maximum number of value lines");
            this.traceNamesPerEnd = requireAtLeast(1, traceNamesPerEnd, "number of trace names per end");
            this.maximumTraceNames = requireAtLeast(
                    (int) Math.min(2L * traceNamesPerEnd, Integer.MAX_VALUE),
                    maximumTraceNames,
                    "maximum number of trace names (twice the names per end)"
            );
            this.diffFormatter = requireNonNull(diffFormatter);
        }

        /**
         * Obtains the maximum number of root causes listed. The root causes
         * that are not listed are counted in a caption.
         *
         * @return The maximum number of root causes listed.
         */
        public int maximumListed() {
            return maximumListed;
        }

        /**
         * Creates a copy of this configuration with the supplied maximum number
         * of root causes listed.
         *
         * @param maximumListed
         *         The maximum number of root causes listed.
         *
         * @return The copy of this configuration.
         *
         * @throws IllegalArgumentException
         *         The supplied maximum is less than 1.
         */
        public RootCausesConfiguration withMaximumListed(final int maximumListed) {
            return new RootCausesConfiguration(
                    maximumListed, maximumValueWidth, maximumValueLines, maximumTraceNames, traceNamesPerEnd, diffFormatter
            );
        }

        /**
         * Obtains the maximum width of a value, such as the expected or actual
         * value, before it wraps onto the next line.
         *
         * @return The maximum width of a value.
         */
        public int maximumValueWidth() {
            return maximumValueWidth;
        }

        /**
         * Creates a copy of this configuration with the supplied maximum value
         * width.
         *
         * @param maximumValueWidth
         *         The maximum width of a value. A width greater than
         *         {@link Block#MAXIMUM_WIDTH} is treated as
         *         {@link Block#MAXIMUM_WIDTH}.
         *
         * @return The copy of this configuration.
         *
         * @throws IllegalArgumentException
         *         The supplied width is less than 1.
         */
        public RootCausesConfiguration withMaximumValueWidth(final int maximumValueWidth) {
            return new RootCausesConfiguration(
                    maximumListed, maximumValueWidth, maximumValueLines, maximumTraceNames, traceNamesPerEnd, diffFormatter
            );
        }

        /**
         * Obtains the maximum number of lines a single value is wrapped to.
         *
         * @return The maximum number of lines of a value.
         */
        public int maximumValueLines() {
            return maximumValueLines;
        }

        /**
         * Creates a copy of this configuration with the supplied maximum number
         * of lines of a value.
         *
         * @param maximumValueLines
         *         The maximum number of lines of a value.
         *
         * @return The copy of this configuration.
         *
         * @throws IllegalArgumentException
         *         The supplied maximum is less than 1.
         */
        public RootCausesConfiguration withMaximumValueLines(final int maximumValueLines) {
            return new RootCausesConfiguration(
                    maximumListed, maximumValueWidth, maximumValueLines, maximumTraceNames, traceNamesPerEnd, diffFormatter
            );
        }

        /**
         * Obtains the maximum number of names shown in a cause trace, before
         * its middle is left out.
         *
         * @return The maximum number of names in a cause trace.
         */
        public int maximumTraceNames() {
            return maximumTraceNames;
        }

        /**
         * Obtains the number of names kept at each end of a cause trace when
         * its middle is left out.
         *
         * @return The number of names kept at each end of a cause trace.
         */
        public int traceNamesPerEnd() {
            return traceNamesPerEnd;
        }

        /**
         * Creates a copy of this configuration with the supplied limits on the
         * names of a cause trace. Both are set at once, since the names kept at
         * both ends must fit within the maximum. For example, with a maximum of
         * 4 and 1 name per end, a trace of 6 names is shown as:
         * <pre>{@code
         * Fellowship -> ... (+4) -> Bridge
         * }</pre>
         *
         * @param maximumTraceNames
         *         The maximum number of names in a cause trace.
         * @param traceNamesPerEnd
         *         The number of names kept at each end of a cause trace when
         *         its middle is left out.
         *
         * @return The copy of this configuration.
         *
         * @throws IllegalArgumentException
         *         The supplied number of names per end is less than 1, or the
         *         supplied maximum is less than twice the number per end.
         */
        public RootCausesConfiguration withTraceNames(final int maximumTraceNames, final int traceNamesPerEnd) {
            return new RootCausesConfiguration(
                    maximumListed, maximumValueWidth, maximumValueLines, maximumTraceNames, traceNamesPerEnd, diffFormatter
            );
        }

        /**
         * Obtains the diff formatter (see {@link Description.Diff}).
         *
         * @return The formatter of differences.
         */
        public DiffFormatter diffFormatter() {
            return diffFormatter;
        }

        /**
         * Creates a copy of this configuration with the supplied diff
         * formatter.
         *
         * @param diffFormatter
         *         The formatter of differences.
         *
         * @return The copy of this configuration.
         *
         * @throws NullPointerException
         *         The supplied formatter is {@code null}.
         */
        public RootCausesConfiguration withDiffFormatter(final DiffFormatter diffFormatter) {
            return new RootCausesConfiguration(
                    maximumListed, maximumValueWidth, maximumValueLines, maximumTraceNames, traceNamesPerEnd, diffFormatter
            );
        }
    }

    /**
     * The configuration of the evaluation tree (see {@link Tree}). These
     * settings decide which evaluations are shown, while the style decides how
     * each of them looks.
     *
     * @author Justin Albano
     */
    public static final class TreeConfiguration {

        private static final TreeConfiguration DEFAULTS = new TreeConfiguration(
                100,
                10,
                200,
                50,
                10,
                new DefaultTreeStyle()
        );

        private final int maximumRootCauses;
        private final int maximumChildren;
        private final int maximumLines;
        private final int maximumDepth;
        private final int maximumExpandedDepth;
        private final TreeStyle style;

        private TreeConfiguration(
                final int maximumRootCauses,
                final int maximumChildren,
                final int maximumLines,
                final int maximumDepth,
                final int maximumExpandedDepth,
                final TreeStyle style
        ) {
            this.maximumRootCauses = requireAtLeast(1, maximumRootCauses, "maximum number of root causes");
            this.maximumChildren = requireAtLeast(0, maximumChildren, "maximum number of children");
            this.maximumLines = requireAtLeast(0, maximumLines, "maximum number of lines");
            this.maximumDepth = requireAtLeast(0, maximumDepth, "maximum depth");
            this.maximumExpandedDepth = requireAtLeast(0, maximumExpandedDepth, "maximum expanded depth");
            this.style = requireNonNull(style);
        }

        /**
         * Obtains the maximum number of root causes shown in the tree. The rest
         * are counted, in the same way as any other evaluation that is not
         * shown. This only limits the tree, not the list of root causes above
         * it (see {@link RootCausesConfiguration#maximumListed()}).
         *
         * @return The maximum number of root causes shown in the tree.
         */
        public int maximumRootCauses() {
            return maximumRootCauses;
        }

        /**
         * Creates a copy of this configuration with the supplied maximum number
         * of root causes shown in the tree.
         *
         * @param maximumRootCauses
         *         The maximum number of root causes shown in the tree.
         *
         * @return The copy of this configuration.
         *
         * @throws IllegalArgumentException
         *         The supplied maximum is less than 1.
         */
        public TreeConfiguration withMaximumRootCauses(final int maximumRootCauses) {
            return new TreeConfiguration(
                    maximumRootCauses, maximumChildren, maximumLines, maximumDepth, maximumExpandedDepth, style
            );
        }

        /**
         * Obtains the maximum number of unmarked children shown for each
         * parent. Marked children, such as root causes and the path to them,
         * are not limited by this maximum (see {@link #maximumRootCauses()}).
         *
         * @return The maximum number of unmarked children for each parent.
         */
        public int maximumChildren() {
            return maximumChildren;
        }

        /**
         * Creates a copy of this configuration with the supplied maximum number
         * of unmarked children for each parent.
         *
         * @param maximumChildren
         *         The maximum number of unmarked children for each parent.
         *
         * @return The copy of this configuration.
         *
         * @throws IllegalArgumentException
         *         The supplied maximum is negative.
         */
        public TreeConfiguration withMaximumChildren(final int maximumChildren) {
            return new TreeConfiguration(
                    maximumRootCauses, maximumChildren, maximumLines, maximumDepth, maximumExpandedDepth, style
            );
        }

        /**
         * Obtains the maximum number of lines in the tree, after which only
         * marked evaluations are shown.
         *
         * @return The maximum number of lines in the tree.
         */
        public int maximumLines() {
            return maximumLines;
        }

        /**
         * Creates a copy of this configuration with the supplied maximum number
         * of lines.
         *
         * @param maximumLines
         *         The maximum number of lines in the tree.
         *
         * @return The copy of this configuration.
         *
         * @throws IllegalArgumentException
         *         The supplied maximum is negative.
         */
        public TreeConfiguration withMaximumLines(final int maximumLines) {
            return new TreeConfiguration(
                    maximumRootCauses, maximumChildren, maximumLines, maximumDepth, maximumExpandedDepth, style
            );
        }

        /**
         * Obtains the maximum depth that the tree is walked to. A path to a
         * root cause that goes deeper has its middle left out, so that the root
         * cause is still shown, while unmarked evaluations below this depth are
         * only counted.
         *
         * @return The maximum depth of the tree.
         */
        public int maximumDepth() {
            return maximumDepth;
        }

        /**
         * Creates a copy of this configuration with the supplied maximum
         * depth.
         *
         * @param maximumDepth
         *         The maximum depth of the tree.
         *
         * @return The copy of this configuration.
         *
         * @throws IllegalArgumentException
         *         The supplied depth is negative.
         */
        public TreeConfiguration withMaximumDepth(final int maximumDepth) {
            return new TreeConfiguration(
                    maximumRootCauses, maximumChildren, maximumLines, maximumDepth, maximumExpandedDepth, style
            );
        }

        /**
         * Obtains the depth below which only marked evaluations are expanded.
         * Unmarked evaluations below this depth are shown, but their children
         * are only counted.
         *
         * @return The maximum depth at which unmarked evaluations are expanded.
         */
        public int maximumExpandedDepth() {
            return maximumExpandedDepth;
        }

        /**
         * Creates a copy of this configuration with the supplied maximum depth
         * at which unmarked evaluations are expanded.
         *
         * @param maximumExpandedDepth
         *         The maximum depth at which unmarked evaluations are
         *         expanded.
         *
         * @return The copy of this configuration.
         *
         * @throws IllegalArgumentException
         *         The supplied depth is negative.
         */
        public TreeConfiguration withMaximumExpandedDepth(final int maximumExpandedDepth) {
            return new TreeConfiguration(
                    maximumRootCauses, maximumChildren, maximumLines, maximumDepth, maximumExpandedDepth, style
            );
        }

        /**
         * Obtains the settings that decide which evaluations are shown, without
         * the style.
         *
         * @return The limits of the tree.
         */
        TreeLimits limits() {
            return new TreeLimits(maximumRootCauses, maximumChildren, maximumLines, maximumDepth, maximumExpandedDepth);
        }

        /**
         * Obtains the style that decides how each line of the tree looks.
         *
         * @return The style of the tree.
         */
        public TreeStyle style() {
            return style;
        }

        /**
         * Creates a copy of this configuration with the supplied style.
         *
         * @param style
         *         The style of the tree.
         *
         * @return The copy of this configuration.
         *
         * @throws NullPointerException
         *         The supplied style is {@code null}.
         */
        public TreeConfiguration withStyle(final TreeStyle style) {
            return new TreeConfiguration(
                    maximumRootCauses, maximumChildren, maximumLines, maximumDepth, maximumExpandedDepth, style
            );
        }
    }
}
