package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation;
import io.github.libzeal.zeal.logic.format.text.layout.Block;

import java.util.List;

/**
 * Decides how each line of a {@link Tree} looks. The tree decides which
 * evaluations are shown and where, and asks its style for the content of each
 * line, along with the indentation in front of it. Each method receives the
 * whole evaluation, so that a style can show anything about it, not only what
 * the {@link DefaultTreeStyle} shows.
 * <p>
 * The content is rendered to the width that remains after the indentation.
 * Content with more than one line is kept beside its indentation, so that every
 * line of it lines up.
 * <p>
 * For example, a style that marks root causes differently can extend the
 * default style:
 * <pre>{@code
 * final TreeStyle style = new DefaultTreeStyle() {
 *
 *     @Override
 *     public Block rootCause(Description name, Evaluation evaluation, int number, int total) {
 *         return Line.of(name.text()).prefix("[F] ").suffix("  <-- You shall not pass!");
 *     }
 * };
 * }</pre>
 *
 * @author Justin Albano
 */
public interface TreeStyle {

    // TODO - Updated documentation: An unrelated evaluation has its own method
    /**
     * Creates the content of an evaluation that is shown without a mark. It may
     * have contributed to the result without being the root cause of it.
     *
     * @param name
     *         The display name of the evaluation, which can differ from
     *         {@link Evaluation#name()}, such as a number added to tell
     *         siblings with the same name apart.
     * @param evaluation
     *         The evaluation.
     *
     * @return The content of the line.
     */
    Block evaluation(Description name, Evaluation evaluation);

    // TODO Review generated documentation
    /**
     * Creates the content of an evaluation that did not contribute to the
     * result, such as one that passed within an {@code AND} that failed. By
     * default, it is shown in the same way as an evaluation that did (see
     * {@link #evaluation(Description, Evaluation)}).
     *
     * @param name
     *         The display name of the evaluation (see
     *         {@link #evaluation(Description, Evaluation)}).
     * @param evaluation
     *         The evaluation.
     *
     * @return The content of the line.
     */
    default Block unrelatedEvaluation(final Description name, final Evaluation evaluation) {
        return evaluation(name, evaluation);
    }

    /**
     * Creates the content of an evaluation that decided the result of a passing
     * evaluation (the root cause of a passing result).
     *
     * @param name
     *         The display name of the evaluation (see
     *         {@link #evaluation(Description, Evaluation)}).
     * @param evaluation
     *         The evaluation.
     *
     * @return The content of the line.
     */
    Block decidingEvaluation(Description name, Evaluation evaluation);

    /**
     * Creates the content of an evaluation that is a root cause of a failing
     * evaluation.
     *
     * @param name
     *         The display name of the evaluation (see
     *         {@link #evaluation(Description, Evaluation)}).
     * @param evaluation
     *         The evaluation.
     * @param number
     *         The number of the root cause, starting at 1, in the order in
     *         which the root causes are listed.
     * @param total
     *         The total number of root causes.
     *
     * @return The content of the line.
     */
    Block rootCause(Description name, Evaluation evaluation, int number, int total);

    /**
     * Creates the content of an evaluation that was skipped.
     *
     * @param name
     *         The display name of the skipped evaluation (see
     *         {@link #evaluation(Description, Evaluation)}).
     * @param skipped
     *         The skipped evaluation, including why it was skipped.
     *
     * @return The content of the line.
     */
    Block skipped(Description name, SkippableEvaluation.Skipped skipped);

    /**
     * Creates the content that stands in for a run of siblings that are not
     * shown, such as the children beyond the maximum number shown.
     * <p>
     * For example, with at most 2 unmarked children shown for each parent, the
     * {@link DefaultTreeStyle} counts the remaining siblings by result
     * ({@code (+6 more: 6 passed)}):
     * <pre>{@code
     * [F] AND (2ms)
     *     [T] isMember[Frodo] (1ms)
     *     [T] isMember[Sam] (1ms)
     *         (+6 more: 6 passed)
     *     [F] isMember[Gollum] (1ms)  <-- Root cause
     * }</pre>
     *
     * @param evaluations
     *         The siblings that are not shown, in order. There is always at
     *         least one.
     *
     * @return The content of the line.
     */
    Block collapsed(List<SkippableEvaluation> evaluations);

    /**
     * Creates the content that stands in for the middle of a path to a root
     * cause, which is left out because the path goes deeper than the maximum
     * depth of the tree. The root cause itself is shown on the next line.
     * <p>
     * For example, with a maximum depth of 1, the {@link DefaultTreeStyle}
     * counts the 2 levels between {@code AND2} and its root cause
     * ({@code (+2 levels)}):
     * <pre>{@code
     * [F] AND1 (5ms)
     *     [T] isAlive[Bilbo] (1ms)
     *     [F] AND2 (4ms)
     *             (+2 levels)
     *                 [F] isAlive[Boromir] (1ms)  <-- Root cause
     * }</pre>
     *
     * @param evaluations
     *         The evaluations left out, from the shallowest to the deepest.
     *         There is always at least one.
     *
     * @return The content of the line.
     */
    Block elided(List<Evaluation> evaluations);

    /**
     * Creates the indentation in front of the content of a line.
     * <p>
     * The indentation must depend only on the supplied depth: each time a tree
     * is rendered, this method is called once for each depth, and the
     * indentation is reused for every line at that depth.
     *
     * @param depth
     *         The depth of the line, where the root of the tree is at depth 0.
     *
     * @return The indentation, which is placed beside the content.
     */
    String indent(int depth);
}
