package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Evaluated;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation;
import io.github.libzeal.zeal.logic.format.DurationFormatter;
import io.github.libzeal.zeal.logic.format.text.layout.Block;
import io.github.libzeal.zeal.logic.format.text.layout.Line;
import io.github.libzeal.zeal.logic.format.text.layout.Lines;
import io.github.libzeal.zeal.logic.util.Truncation;

import java.util.ArrayList;
import java.util.List;

/**
 * The default {@link TreeStyle} for all formatters. Each evaluation is shown
 * with its result, name, and duration, and root causes (or the evaluations that
 * decided a passing result) are marked. Lines are indented by their depth, up
 * to a maximum depth, below which each line is tagged with how many levels
 * deeper it is. For example:
 * <pre>{@code
 * [F] AND (2ms)
 *     [T] isMember[Frodo] (1ms)
 *         (+8 more: 8 passed)
 *     [F] isMember[Gollum] (1ms)  <-- Root cause
 *     [-] isMember[Sam] (skipped)
 * }</pre>
 * Only the name is shortened to fit, so that the result, duration, and mark are
 * always shown.
 * <p>
 * This class can be extended to change how some lines look, while keeping the
 * rest (see {@link TreeStyle}).
 *
 * @author Justin Albano
 */
public class DefaultTreeStyle implements TreeStyle {

    private static final String ROOT_CAUSE = "Root cause";
    private static final String DECIDED_BY = "Decided by";
    private static final String MARK_ARROW = "  <-- ";
    private static final String SKIPPED_SUFFIX = " (skipped)";

    private static final String PASSED = bracketed("T");
    private static final String FAILED = bracketed("F");
    private static final String SKIPPED = bracketed("-");
    private static final String UNDER_NAME = " ".repeat(PASSED.length());

    private final String indent;
    private final int maximumIndentDepth;
    private final int minimumNameWidth;

    /**
     * Creates the default style, which indents each level by 4 spaces, stops
     * indenting at a depth of 10, and never shortens a name to fewer than 10
     * characters.
     */
    public DefaultTreeStyle() {
        this(4, 10, 10);
    }

    private static String bracketed(final String symbol) {
        return "[" + symbol + "] ";
    }

    /**
     * Creates a style with the supplied settings. The deepest indentation is
     * never wider than {@link Block#MAXIMUM_WIDTH}: an indent width greater
     * than {@link Block#MAXIMUM_WIDTH} is treated as
     * {@link Block#MAXIMUM_WIDTH}, and a maximum indent depth that would make
     * the indentation wider is treated as the deepest depth whose indentation
     * fits within {@link Block#MAXIMUM_WIDTH}.
     * <p>
     * For example, a style that indents each level by 2 spaces and stops
     * indenting at a depth of 2 tags the deeper root cause with how many levels
     * it is below that depth ({@code +1}):
     * <pre>{@code
     * final TreeStyle style = new DefaultTreeStyle(2, 2, 10);
     * }</pre>
     * This creates:
     * <pre>{@code
     * [F] AND1 (5ms)
     *   [T] isAlive[Bilbo] (1ms)
     *   [F] AND2 (4ms)
     *     [F] AND3 (3ms)
     *     +1 [F] isAlive[Boromir] (2ms)  <-- Root cause
     * }</pre>
     *
     * @param indentWidth
     *         The number of spaces that each level is indented by.
     * @param maximumIndentDepth
     *         The depth at which indentation stops growing, so that deep trees
     *         stay within the line width.
     * @param minimumNameWidth
     *         The minimum width of a name, even when the line has less room.
     *
     * @throws IllegalArgumentException
     *         The supplied indent width, maximum indent depth, or minimum name
     *         width is negative.
     */
    public DefaultTreeStyle(
            final int indentWidth,
            final int maximumIndentDepth,
            final int minimumNameWidth
    ) {
        if (indentWidth < 0 || maximumIndentDepth < 0 || minimumNameWidth < 0) {
            throw new IllegalArgumentException(
                    "The indent width, maximum indent depth, and minimum name width must not be negative, but were "
                            + indentWidth + ", " + maximumIndentDepth + ", and " + minimumNameWidth);
        }

        final int width = Math.min(indentWidth, Block.MAXIMUM_WIDTH);

        // An indent width of 0 never grows, so any depth fits
        final int widthOfLevel = Math.max(1, width);
        final int deepestWithinMaximumWidth = Block.MAXIMUM_WIDTH / widthOfLevel;

        this.indent = " ".repeat(width);
        this.maximumIndentDepth = Math.min(maximumIndentDepth, deepestWithinMaximumWidth);
        this.minimumNameWidth = minimumNameWidth;
    }

    /**
     * {@inheritDoc}
     * <p>
     * For example, {@code [T] isMember[Frodo] (1ms)}.
     */
    @Override
    public Block evaluation(final Description name, final Evaluation evaluation) {
        return completed(name, evaluation, "");
    }

    /**
     * {@inheritDoc}
     * <p>
     * For example, {@code [T] isMember[Frodo] (1ms)  <-- Decided by}.
     */
    @Override
    public Block decidingEvaluation(final Description name, final Evaluation evaluation) {
        return completed(name, evaluation, MARK_ARROW + DECIDED_BY);
    }

    /**
     * {@inheritDoc}
     * <p>
     * For example, {@code [F] isMember[Gollum] (1ms)  <-- Root cause}. The
     * number of the root cause is added if there is more than one, such as
     * {@code Root cause 2}.
     */
    @Override
    public Block rootCause(final Description name, final Evaluation evaluation, final int number, final int total) {

        final String mark = total == 1 ? ROOT_CAUSE : ROOT_CAUSE + " " + number;

        return completed(name, evaluation, MARK_ARROW + mark);
    }

    /**
     * {@inheritDoc}
     * <p>
     * For example, {@code [-] isMember[Sam] (skipped)}.
     */
    @Override
    public Block skipped(final Description name, final SkippableEvaluation.Skipped skipped) {
        return Line.of(name.text())
                .prefix(SKIPPED)
                .suffix(SKIPPED_SUFFIX)
                .minimumWidth(minimumNameWidth);
    }

    /**
     * {@inheritDoc}
     * <p>
     * The siblings are counted by result, such as
     * {@code (+6 more: 1 passed, 3 failed, 2 skipped)}, aligned with the names
     * of the siblings that are shown. Results with a count of zero are left
     * out. The count is never shortened.
     */
    @Override
    public Block collapsed(final List<SkippableEvaluation> evaluations) {

        int passed = 0;
        int failed = 0;
        int skipped = 0;

        for (final SkippableEvaluation evaluation : evaluations) {
            switch (evaluation) {
                case Evaluated(Evaluation evaluated) when evaluated.isTrue() ->
                        passed++;
                case Evaluated ignored -> failed++;
                case SkippableEvaluation.Skipped ignored -> skipped++;
            }
        }

        final List<String> results = new ArrayList<>(3);

        if (passed > 0) {
            results.add(passed + " passed");
        }

        if (failed > 0) {
            results.add(failed + " failed");
        }

        if (skipped > 0) {
            results.add(skipped + " skipped");
        }

        return underName(Truncation.caption(evaluations.size(), "more: " + String.join(", ", results)));
    }

    /**
     * {@inheritDoc}
     * <p>
     * The levels left out are counted, such as {@code (+4950 levels)}, aligned
     * with the names of the evaluations around them. The count is never
     * shortened.
     */
    @Override
    public Block elided(final List<Evaluation> evaluations) {
        return underName(Truncation.caption(evaluations.size(), "level", "levels"));
    }

    /**
     * {@inheritDoc}
     * <p>
     * Indentation stops growing at the maximum indent depth. Deeper lines are
     * tagged with how many levels they are below that depth, such as
     * {@code +2}.
     */
    @Override
    public String indent(final int depth) {

        if (depth <= maximumIndentDepth) {
            return indent.repeat(depth);
        }

        return indent.repeat(maximumIndentDepth) + "+" + (depth - maximumIndentDepth) + " ";
    }

    private Block completed(final Description name, final Evaluation evaluation, final String mark) {

        final String duration = evaluation.duration()
                .map(elapsed -> " (" + DurationFormatter.format(elapsed) + ")")
                .orElse("");

        return Line.of(name.text())
                .prefix(evaluation.isTrue() ? PASSED : FAILED)
                .suffix(duration + mark)
                .minimumWidth(minimumNameWidth);
    }

    private static Block underName(final String text) {
        return width -> Lines.of(UNDER_NAME + text);
    }
}
