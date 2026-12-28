package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.config.OutputConfiguration;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.format.EvaluationFormatter;
import io.github.libzeal.zeal.logic.format.text.layout.Block;
import io.github.libzeal.zeal.logic.format.text.layout.Symbols;

import java.util.function.UnaryOperator;

import static java.util.Objects.requireNonNull;

/**
 * The configuration of text-based {@link EvaluationFormatter}s. The limits keep
 * the output readable, and only take effect for very large or abnormally long
 * content, so that typical output is shown in full.
 * <p>
 * This configuration is immutable. Each {@code with} method returns a copy with
 * a single setting changed, so a configuration is created by starting from the
 * defaults. For example:
 * <pre>{@code
 * final TextConfiguration configuration = TextConfiguration.defaults()
 *         .withMaximumLineWidth(80)
 *         .withTree(t -> t.withMaximumChildren(9));
 * }</pre>
 *
 * @author Justin Albano
 */
public final class TextConfiguration {

    private static final TextConfiguration DEFAULTS = new TextConfiguration(
            120,
            RootCausesConfiguration.DEFAULTS,
            TreeConfiguration.DEFAULTS,
            Theme.plain().symbols(),
            Theme.color()
    );

    private final int maximumLineWidth;
    private final RootCausesConfiguration rootCauses;
    private final TreeConfiguration tree;
    private final Symbols plainSymbols;
    private final Theme colorTheme;

    private TextConfiguration(
            final int maximumLineWidth,
            final RootCausesConfiguration rootCauses,
            final TreeConfiguration tree,
            final Symbols plainSymbols,
            final Theme colorTheme
    ) {
        this.maximumLineWidth = requireAtLeast(1, maximumLineWidth, "maximum line width");
        this.rootCauses = requireNonNull(rootCauses);
        this.tree = requireNonNull(tree);
        this.plainSymbols = requireNonNull(plainSymbols);
        this.colorTheme = requireNonNull(colorTheme);
    }

    /**
     * Obtains the default configuration.
     *
     * @return The default configuration.
     */
    public static TextConfiguration defaults() {
        return DEFAULTS;
    }

    /**
     * Obtains the maximum line width (see {@link #withMaximumLineWidth(int)}).
     *
     * @return The maximum line width.
     */
    public int maximumLineWidth() {
        return maximumLineWidth;
    }

    /**
     * Creates a copy of this configuration with the supplied maximum line
     * width. Text, such as names and values, is wrapped or cut to fit within
     * the width. The fixed parts of a line, such as labels, markers, counts,
     * and indentation, are never cut, so a line can be wider than a width that
     * is too narrow for them.
     *
     * @param maximumLineWidth
     *         The maximum line width. A width greater than
     *         {@link Block#MAXIMUM_WIDTH} is treated as
     *         {@link Block#MAXIMUM_WIDTH}.
     *
     * @return The copy of this configuration.
     *
     * @throws IllegalArgumentException
     *         The supplied width is less than 1.
     */
    public TextConfiguration withMaximumLineWidth(final int maximumLineWidth) {
        return new TextConfiguration(maximumLineWidth, rootCauses, tree, plainSymbols, colorTheme);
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
     * Creates a copy of this configuration with changed settings for the root
     * causes section. For example:
     * <pre>{@code
     * TextConfiguration.defaults().withRootCauses(r -> r.withMaximumListed(5));
     * }</pre>
     *
     * @param change
     *         Creates the new settings from the current ones.
     *
     * @return The copy of this configuration.
     *
     * @throws NullPointerException
     *         The supplied function or its result is {@code null}.
     */
    public TextConfiguration withRootCauses(final UnaryOperator<RootCausesConfiguration> change) {
        return new TextConfiguration(maximumLineWidth, change.apply(rootCauses), tree, plainSymbols, colorTheme);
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
     * Creates a copy of this configuration with changed settings for the
     * evaluation tree. For example:
     * <pre>{@code
     * TextConfiguration.defaults().withTree(t -> t.withMaximumChildren(20));
     * }</pre>
     *
     * @param change
     *         Creates the new settings from the current ones.
     *
     * @return The copy of this configuration.
     *
     * @throws NullPointerException
     *         The supplied function or its result is {@code null}.
     */
    public TextConfiguration withTree(final UnaryOperator<TreeConfiguration> change) {
        return new TextConfiguration(maximumLineWidth, rootCauses, change.apply(tree), plainSymbols, colorTheme);
    }

    /**
     * Obtains the symbols that are used when color is off.
     *
     * @return The symbols.
     */
    public Symbols plainSymbols() {
        return plainSymbols;
    }

    /**
     * Creates a copy of this configuration with the supplied symbols for output
     * without color. They replace all of the default symbols, so a role that
     * they leave out has none. For example:
     * <pre>{@code
     * TextConfiguration.defaults().withPlainSymbols(role -> switch (role) {
     *     case REMOVED -> new Symbols.Pair("<", ">");
     *     case ADDED -> new Symbols.Pair("(", ")");
     *     default -> Symbols.Pair.NONE;
     * });
     * }</pre>
     * Output with color uses the symbols of its theme instead (see
     * {@link #withColorTheme(Theme)}).
     *
     * @param plainSymbols
     *         The symbols. The default is the symbols of
     *         {@link Theme#plain()}.
     *
     * @return The copy of this configuration.
     *
     * @throws NullPointerException
     *         The supplied symbols are {@code null}.
     */
    public TextConfiguration withPlainSymbols(final Symbols plainSymbols) {
        return new TextConfiguration(maximumLineWidth, rootCauses, tree, plainSymbols, colorTheme);
    }

    /**
     * Obtains the theme that is used when color is on.
     *
     * @return The color theme.
     */
    public Theme colorTheme() {
        return colorTheme;
    }

    /**
     * Creates a copy of this configuration with the supplied theme for output
     * with color. This does not turn color on (use
     * {@link OutputConfiguration#withColorOn()} to turn color on).
     *
     * @param colorTheme
     *         The theme. The default is {@link Theme#color()}.
     *
     * @return The copy of this configuration.
     *
     * @throws NullPointerException
     *         The supplied theme is {@code null}.
     */
    public TextConfiguration withColorTheme(final Theme colorTheme) {
        return new TextConfiguration(maximumLineWidth, rootCauses, tree, plainSymbols, colorTheme);
    }

    private static int requireAtLeast(final int minimum, final int value, final String name) {

        if (value < minimum) {
            throw new IllegalArgumentException(
                    "The " + name + " must be at least " + minimum + ", but was " + value);
        }

        return value;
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
                10,
                200,
                50,
                10,
                new DefaultTreeStyle()
        );

        private final int maximumChildren;
        private final int maximumLines;
        private final int maximumDepth;
        private final int maximumExpandedDepth;
        private final TreeStyle style;

        private TreeConfiguration(
                final int maximumChildren,
                final int maximumLines,
                final int maximumDepth,
                final int maximumExpandedDepth,
                final TreeStyle style
        ) {
            this.maximumChildren = requireAtLeast(0, maximumChildren, "maximum number of children");
            this.maximumLines = requireAtLeast(0, maximumLines, "maximum number of lines");
            this.maximumDepth = requireAtLeast(0, maximumDepth, "maximum depth");
            this.maximumExpandedDepth = requireAtLeast(0, maximumExpandedDepth, "maximum expanded depth");
            this.style = requireNonNull(style);
        }

        /**
         * Obtains the maximum number of unmarked children shown for each
         * parent. Marked children, such as root causes and the path to them,
         * are always shown.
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
            return new TreeConfiguration(maximumChildren, maximumLines, maximumDepth, maximumExpandedDepth, style);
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
            return new TreeConfiguration(maximumChildren, maximumLines, maximumDepth, maximumExpandedDepth, style);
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
            return new TreeConfiguration(maximumChildren, maximumLines, maximumDepth, maximumExpandedDepth, style);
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
            return new TreeConfiguration(maximumChildren, maximumLines, maximumDepth, maximumExpandedDepth, style);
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
            return new TreeConfiguration(maximumChildren, maximumLines, maximumDepth, maximumExpandedDepth, style);
        }
    }
}
