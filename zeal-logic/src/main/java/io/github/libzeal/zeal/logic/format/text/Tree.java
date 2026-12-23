package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation;
import io.github.libzeal.zeal.logic.format.text.Lines.EscapedLinedBuilder;
import io.github.libzeal.zeal.logic.format.text.TextConfiguration.TreeConfiguration;

import java.util.ArrayList;
import java.util.List;

import static java.util.Objects.requireNonNull;

/**
 * A block that displays an evaluation as a tree, with one line for each
 * evaluation that is shown. The tree decides which evaluations are shown: root
 * causes (or the evaluations that decided a passing result) and the path to
 * them are always shown, while the rest are shown only within the limits of its
 * configuration and are otherwise counted. How each line looks is decided by
 * the {@link TreeStyle} of the configuration. For example, with the
 * {@link DefaultTreeStyle}:
 * <pre>{@code
 * Tree.of(evaluation, TextConfiguration.defaults().tree()).render(120);
 * }</pre>
 * This creates:
 * <pre>{@code
 * [F] AND (2ms)
 *     [T] isMember[Frodo] (1ms)
 *         (+8 more: 8 passed)
 *     [F] isMember[Gollum] (1ms)  <-- Root cause
 * }</pre>
 *
 * @author Justin Albano
 */
public final class Tree implements Block {

    private static final TreePlanner PLANNER = new TreePlanner();

    private final List<Entry> entries;
    private final TreeStyle style;

    private Tree(final List<Entry> entries, final TreeStyle style) {
        this.entries = List.copyOf(entries);
        this.style = style;
    }

    /**
     * Creates a tree of the supplied evaluation.
     *
     * @param evaluation
     *         The evaluation at the root of the tree.
     * @param configuration
     *         The configuration of the tree, which decides which evaluations
     *         are shown and how they look.
     *
     * @return A tree of the supplied evaluation.
     *
     * @throws NullPointerException
     *         The supplied evaluation or configuration is {@code null}.
     */
    public static Tree of(final Evaluation evaluation, final TreeConfiguration configuration) {

        requireNonNull(evaluation);
        requireNonNull(configuration);

        return new Tree(PLANNER.plan(evaluation, evaluation.cause().traces(), configuration), configuration.style());
    }

    /**
     * Obtains the entries of the tree, in the order in which they are
     * displayed.
     *
     * @return The entries of the tree.
     */
    List<Entry> entries() {
        return entries;
    }

    @Override
    public Lines render(final int width) {

        final EscapedLinedBuilder lines = Lines.builder(entries.size());
        final List<String> indents = new ArrayList<>();

        for (final Entry entry : entries) {
            addLines(lines, entry, style, width, indents);
        }

        return lines.build();
    }

    /**
     * Renders a single entry with the supplied style, placing its content
     * beside its indentation.
     *
     * @param entry
     *         The entry.
     * @param style
     *         The style of the tree.
     * @param width
     *         The width of the line, including the indentation.
     *
     * @return The rendered entry.
     */
    static Lines render(final Entry entry, final TreeStyle style, final int width) {

        final EscapedLinedBuilder lines = Lines.builder(1);

        addLines(lines, entry, style, width, new ArrayList<>());

        return lines.build();
    }

    /**
     * Obtains the escaped indentation of the supplied depth. The indentation of
     * each depth is obtained from the style once, and kept in the supplied list
     * for the other entries at the same depth.
     *
     * @param style
     *         The style that creates the indentation.
     * @param depth
     *         The depth.
     * @param indents
     *         The escaped indentation of each depth obtained so far.
     *
     * @return The escaped indentation of the depth.
     */
    private static String indent(
            final TreeStyle style,
            final int depth,
            final List<String> indents
    ) {
        while (indents.size() <= depth) {
            indents.add(null);
        }

        String indent = indents.get(depth);

        if (indent == null) {
            indent = Escaper.escape(style.indent(depth));
            indents.set(depth, indent);
        }

        return indent;
    }

    private static void addLines(
            final EscapedLinedBuilder lines,
            final Entry entry,
            final TreeStyle style,
            final int width,
            final List<String> indents
    ) {

        // The first line of the content follows the indentation, and the lines
        // after it are aligned with the first, as with Lines#beside. The
        // indentation is escaped and the content is made of escaped lines, so
        // the joined lines are escaped as well.

        final String indent = indent(style, entry.depth(), indents);
        final List<String> content = entry.content(style).render(width - indent.length()).asList();

        if (content.isEmpty()) {
            lines.add(Escaped.trusted(indent));
            return;
        }

        lines.add(Escaped.trusted(indent + content.getFirst()));

        if (content.size() > 1) {

            final String alignment = " ".repeat(indent.length());

            for (final String line : content.subList(1, content.size())) {
                lines.add(Escaped.trusted(alignment + line));
            }
        }
    }

    /**
     * An entry in the tree, which is usually displayed as a single line. The
     * implementation types represent the possible entries, including an
     * evaluation (marked or not), a skipped evaluation, and the evaluations
     * that are left out.
     *
     * @author Justin Albano
     */
    sealed interface Entry permits Completed, Deciding, RootCause, Skipped, Collapsed, Elided {

        /**
         * Obtains the depth of the entry.
         *
         * @return The depth of the entry.
         */
        int depth();

        /**
         * Creates the content of this entry, without its indentation.
         *
         * @param style
         *         The style of the tree.
         *
         * @return The content of this entry.
         */
        Block content(TreeStyle style);
    }

    /**
     * An entry for a completed (non-skipped) evaluation that is shown without a
     * mark.
     *
     * @param depth
     *         The depth of the entry.
     * @param name
     *         The display name of the evaluation.
     * @param evaluation
     *         The evaluation.
     */
    record Completed(
            int depth, String name, Evaluation evaluation
    ) implements Entry {

        /**
         * Creates an entry for an evaluation that is shown without a mark.
         *
         * @param depth
         *         The depth of the entry.
         * @param name
         *         The display name of the evaluation.
         * @param evaluation
         *         The evaluation.
         *
         * @throws NullPointerException
         *         The supplied name or evaluation is {@code null}.
         */
        Completed {
            requireNonNull(name);
            requireNonNull(evaluation);
        }

        @Override
        public Block content(final TreeStyle style) {
            return style.evaluation(name, evaluation);
        }
    }

    /**
     * An entry for an evaluation that decided the result of a passing
     * evaluation.
     *
     * @param depth
     *         The depth of the entry.
     * @param name
     *         The display name of the evaluation.
     * @param evaluation
     *         The evaluation.
     */
    record Deciding(
            int depth, String name, Evaluation evaluation
    ) implements Entry {

        /**
         * Creates an entry for an evaluation that decided the result of a
         * passing evaluation.
         *
         * @param depth
         *         The depth of the entry.
         * @param name
         *         The display name of the evaluation.
         * @param evaluation
         *         The evaluation.
         *
         * @throws NullPointerException
         *         The supplied name or evaluation is {@code null}.
         */
        Deciding {
            requireNonNull(name);
            requireNonNull(evaluation);
        }

        @Override
        public Block content(final TreeStyle style) {
            return style.decidingEvaluation(name, evaluation);
        }
    }

    /**
     * An entry for an evaluation that is a root cause of a failing evaluation.
     *
     * @param depth
     *         The depth of the entry.
     * @param name
     *         The display name of the evaluation.
     * @param evaluation
     *         The evaluation.
     * @param number
     *         The number of the root cause, starting at 1.
     * @param total
     *         The total number of root causes.
     */
    record RootCause(
            int depth, String name, Evaluation evaluation, int number, int total
    ) implements Entry {

        /**
         * Creates an entry for an evaluation that is a root cause of a failing
         * evaluation.
         *
         * @param depth
         *         The depth of the entry.
         * @param name
         *         The display name of the evaluation.
         * @param evaluation
         *         The evaluation.
         * @param number
         *         The number of the root cause, starting at 1.
         * @param total
         *         The total number of root causes.
         *
         * @throws NullPointerException
         *         The supplied name or evaluation is {@code null}.
         */
        RootCause {
            requireNonNull(name);
            requireNonNull(evaluation);
        }

        @Override
        public Block content(final TreeStyle style) {
            return style.rootCause(name, evaluation, number, total);
        }
    }

    /**
     * An entry for an evaluation that was skipped.
     *
     * @param depth
     *         The depth of the entry.
     * @param name
     *         The display name of the skipped evaluation.
     * @param skipped
     *         The skipped evaluation.
     */
    record Skipped(
            int depth, String name, SkippableEvaluation.Skipped skipped
    ) implements Entry {

        /**
         * Creates an entry for an evaluation that was skipped.
         *
         * @param depth
         *         The depth of the entry.
         * @param name
         *         The display name of the skipped evaluation.
         * @param skipped
         *         The skipped evaluation.
         *
         * @throws NullPointerException
         *         The supplied name or skipped evaluation is {@code null}.
         */
        Skipped {
            requireNonNull(name);
            requireNonNull(skipped);
        }

        @Override
        public Block content(final TreeStyle style) {
            return style.skipped(name, skipped);
        }
    }

    /**
     * An entry for a run of siblings that are not shown. For example, with the
     * {@link DefaultTreeStyle} and at most 2 unmarked children shown for each
     * parent, the passing siblings after the first 2 are counted on a single
     * line:
     * <pre>{@code
     * [F] AND (2ms)
     *     [T] isMember[Frodo] (1ms)
     *     [T] isMember[Sam] (1ms)
     *         (+6 more: 6 passed)
     *     [F] isMember[Gollum] (1ms)  <-- Root cause
     * }</pre>
     *
     * @param depth
     *         The depth of the entry.
     * @param evaluations
     *         The siblings that are not shown, in order.
     */
    record Collapsed(
            int depth, List<SkippableEvaluation> evaluations
    ) implements Entry {

        /**
         * Creates an entry for a run of siblings that are not shown. The
         * supplied list is copied.
         *
         * @param depth
         *         The depth of the entry.
         * @param evaluations
         *         The siblings that are not shown, in order.
         *
         * @throws NullPointerException
         *         The supplied list is {@code null} or contains a {@code null}
         *         sibling.
         */
        Collapsed {
            evaluations = List.copyOf(evaluations);
        }

        @Override
        public Block content(final TreeStyle style) {
            return style.collapsed(evaluations);
        }
    }

    /**
     * An entry for the middle of a path to a root cause, which is left out
     * because the path goes deeper than the maximum depth of the tree. The root
     * cause itself follows this entry, so it is still shown.
     * <p>
     * For example, with the {@link DefaultTreeStyle} and a maximum depth of 1,
     * the 2 levels between {@code AND2} and its root cause are counted on a
     * single line:
     * <pre>{@code
     * [F] AND1 (5ms)
     *     [T] isAlive[Bilbo] (1ms)
     *     [F] AND2 (4ms)
     *             (+2 levels)
     *                 [F] isAlive[Boromir] (1ms)  <-- Root cause
     * }</pre>
     *
     * @param depth
     *         The depth of the entry.
     * @param evaluations
     *         The evaluations left out, from the shallowest to the deepest.
     */
    record Elided(int depth, List<Evaluation> evaluations) implements Entry {

        /**
         * Creates an entry for the middle of a path to a root cause that is
         * left out. The supplied list is copied.
         *
         * @param depth
         *         The depth of the entry.
         * @param evaluations
         *         The evaluations left out, from the shallowest to the
         *         deepest.
         *
         * @throws NullPointerException
         *         The supplied list is {@code null} or contains a {@code null}
         *         evaluation.
         */
        Elided {
            evaluations = List.copyOf(evaluations);
        }

        @Override
        public Block content(final TreeStyle style) {
            return style.elided(evaluations);
        }
    }
}
