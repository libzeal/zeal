package io.github.libzeal.zeal.report.tree;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation;
import io.github.libzeal.zeal.report.describe.DisplayNames;

import java.util.List;

import static java.util.Objects.requireNonNull;

/**
 * An entry in the tree of an evaluation, such as a single line of a text
 * report. An entry only describes what is shown and not how it looks, so that
 * it can be shared between formatters and reports. The implementation types
 * represent the possible entries, including an evaluation (marked or not), a
 * skipped evaluation, and the evaluations that are left out.
 *
 * @author Justin Albano
 */
public sealed interface TreeEntry {

    /**
     * Obtains the depth of the entry.
     *
     * @return The depth of the entry.
     */
    int depth();

    /**
     * An entry for a single evaluation that was completed (not skipped).
     */
    sealed interface EvaluationEntry extends TreeEntry permits Completed, Deciding, RootCause {

        /**
         * Obtains the display name of the evaluation (see
         * {@link DisplayNames}).
         *
         * @return The display name of the evaluation.
         */
        Description name();

        /**
         * Obtains the evaluation.
         *
         * @return The evaluation.
         */
        Evaluation evaluation();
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
     * @param isContributor
     *         True if the evaluation contributed to the result; false
     *         otherwise.
     */
    record Completed(
            int depth, Description name, Evaluation evaluation,
            boolean isContributor
    ) implements EvaluationEntry {

        /**
         * Creates an entry for an evaluation that is shown without a mark.
         *
         * @param depth
         *         The depth of the entry.
         * @param name
         *         The display name of the evaluation.
         * @param evaluation
         *         The evaluation.
         * @param isContributor
         *         True if the evaluation contributed to the result; false
         *         otherwise.
         *
         * @throws NullPointerException
         *         The supplied name or evaluation is {@code null}.
         */
        public Completed {
            requireNonNull(name);
            requireNonNull(evaluation);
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
            int depth, Description name, Evaluation evaluation
    ) implements EvaluationEntry {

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
        public Deciding {
            requireNonNull(name);
            requireNonNull(evaluation);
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
            int depth, Description name, Evaluation evaluation, int number,
            int total
    ) implements EvaluationEntry {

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
        public RootCause {
            requireNonNull(name);
            requireNonNull(evaluation);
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
            int depth, Description name, SkippableEvaluation.Skipped skipped
    ) implements TreeEntry {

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
        public Skipped {
            requireNonNull(name);
            requireNonNull(skipped);
        }
    }

    /**
     * An entry for a run of siblings that are not shown. For example, with a
     * text report and at most 2 unmarked children shown for each parent, the
     * passing siblings after the first 2 are counted on a single line:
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
    ) implements TreeEntry {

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
        public Collapsed {
            evaluations = List.copyOf(evaluations);
        }
    }

    /**
     * An entry for the middle of a path to a root cause, which is left out
     * because the path goes deeper than the maximum depth of the tree. The root
     * cause itself follows this entry, so it is still shown.
     * <p>
     * For example, with a text report and a maximum depth of 1, the 2 levels
     * between {@code AND2} and its root cause are counted on a single line:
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
    record Elided(
            int depth, List<Evaluation> evaluations
    ) implements TreeEntry {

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
        public Elided {
            evaluations = List.copyOf(evaluations);
        }
    }
}
