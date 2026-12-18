package io.github.libzeal.zeal.logic.format.text;

/**
 * The configuration of the {@link DetailedTextEvaluationFormatter}. The limits
 * keep the output readable, and only take effect for very large or abnormally
 * long content, so that typical output is shown in full.
 *
 * @param maximumLineWidth
 *         The maximum width of every line.
 * @param rootCauses
 *         The configuration of the root causes section.
 * @param tree
 *         The configuration of the evaluation tree.
 * @param diffFormatter
 *         The formatter of the expected and actual values of a root cause
 *         when they are a difference (see
 *         {@link io.github.libzeal.zeal.logic.describe.Description.Diff}).
 *
 * @author Justin Albano
 */
record TextConfiguration(
        int maximumLineWidth,
        RootCausesConfiguration rootCauses,
        TreeConfiguration tree,
        DiffFormatter diffFormatter
) {

    private static final TextConfiguration DEFAULTS = new TextConfiguration(
            120,
            new RootCausesConfiguration(
                    9,
                    100,
                    5,
                    10,
                    2
            ),
            new TreeConfiguration(
                    10,
                    200,
                    50,
                    10,
                    10
            ),
            new GuideLineDiffFormatter()
    );

    /**
     * Obtains the default configuration.
     *
     * @return The default configuration.
     */
    static TextConfiguration defaults() {
        return DEFAULTS;
    }

    /**
     * The configuration of the root causes section.
     *
     * @param maximumListed
     *         The maximum number of root causes listed. The root causes that
     *         are not listed are counted in a caption.
     * @param maximumValueWidth
     *         The maximum width of a value, such as the expected or actual
     *         value, before it wraps onto the next line.
     * @param maximumValueLines
     *         The maximum number of lines a single value is wrapped to.
     * @param maximumTraceNames
     *         The maximum number of names shown in a cause trace, before its
     *         middle is left out.
     * @param traceNamesPerEnd
     *         The number of names kept at each end of a cause trace when the
     *         cause trace is truncated (i.e., is longer than the maximum
     *         allowed space).
     */
    record RootCausesConfiguration(
            int maximumListed,
            int maximumValueWidth,
            int maximumValueLines,
            int maximumTraceNames,
            int traceNamesPerEnd
    ) {
    }

    /**
     * The configuration of the evaluation tree.
     *
     * @param maximumChildren
     *         The maximum number of unmarked children shown for each parent.
     * @param maximumLines
     *         The maximum number of lines in the tree, after which only marked
     *         evaluations are shown.
     * @param maximumDepth
     *         The maximum depth that the tree is walked to. A path to a root
     *         cause that goes deeper has its middle left out, so that the
     *         root cause is still shown, while unmarked evaluations below this
     *         depth are only counted.
     * @param maximumIndentDepth
     *         The depth at which indentation stops growing, and below which
     *         only marked evaluations are expanded.
     * @param minimumNameWidth
     *         The minimum width of a name, even when the line has less room.
     */
    record TreeConfiguration(
            int maximumChildren,
            int maximumLines,
            int maximumDepth,
            int maximumIndentDepth,
            int minimumNameWidth
    ) {
    }
}
