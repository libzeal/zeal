package io.github.libzeal.zeal.logic.evaluation;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.config.EvaluationConfiguration;
import io.github.libzeal.zeal.logic.describe.Description;

import java.time.Duration;
import java.util.Optional;

/**
 * An {@link Expression} that has been evaluated. An evaluation contains:
 * <ul>
 *     <li>A boolean result {@link #isTrue()}</li>
 *     <li>The name of the evaluation (commonly the name of the expression that
 *     was evaluated</li>
 *     <li>A rationale that describes the expected and actual values of the
 *     evaluation</li>
 *     <li>The cause of the evaluation (that describes the evaluations that led
 *     to the true or false value of this evaluation)</li>
 * </ul>
 *
 * @author Justin Albano
 */
public sealed interface Evaluation permits TerminalEvaluation, CompoundEvaluation {

    /**
     * The maximum depth of an evaluation.
     *
     * @see #depth()
     */
    int MAXIMUM_DEPTH = Expression.MAXIMUM_DEPTH;

    /**
     * The maximum size of an evaluation (total number of evaluations completed
     * during evaluation, not ignoring skipped evaluations).
     *
     * @see #size()
     */
    int MAXIMUM_SIZE = 100_000;

    /**
     * Checks whether the evaluation is true.
     *
     * @return True if the evaluation is true; false otherwise.
     */
    boolean isTrue();

    /**
     * Checks whether the evaluation is false.
     *
     * @return True if the evaluation is false; false otherwise.
     */
    default boolean isFalse() {
        return !isTrue();
    }

    /**
     * Obtains the name of the evaluation that was preformed.
     *
     * @return The name of the evaluation that was performed.
     */
    Description name();

    /**
     * Obtains the rationale for the evaluation.
     *
     * @return The rationale for the evaluation.
     */
    Rationale rationale();

    /**
     * Obtains the duration of the evaluation (how long the evaluation took to
     * complete). Evaluations are only timed if the configuration has timing on
     * (see {@link EvaluationConfiguration#withTimingOn()}).
     * <p>
     * <strong>Note</strong>: An evaluation of a secret, such as a password,
     * has no duration, since how long a condition takes to evaluate can reveal
     * something about the secret (such as how many of its characters match).
     *
     * @return An {@link Optional} populated with the duration of the evaluation
     * if the evaluation has a recorded duration; an empty {@link Optional}
     * otherwise (such as when timing is off or the evaluation is of a secret).
     */
    Optional<Duration> duration();

    /**
     * Obtains the cause of the evaluation.
     *
     * @return The cause of the evaluation.
     */
    Cause cause();

    /**
     * Obtains the depth of the evaluation.
     * <p>
     * The depth of an evaluation is defined as the level of sub-evaluations
     * contained in the evaluation. For example, a {@link CompoundEvaluation}
     * that has another {@link CompoundEvaluation} ({@code A[B[C]]}) has a depth
     * of 2. Likewise, a {@link TerminalEvaluation} that has no children has a
     * depth of 0.
     * <p>
     * The depth is never greater than {@link Evaluation#MAXIMUM_DEPTH}.
     *
     * @return The depth of the evaluation.
     */
    int depth();

    /**
     * Obtains the size of the evaluation.
     * <p>
     * The size of an evaluation is the number of evaluations in its tree,
     * counting the evaluation itself and every evaluated descendant. Skipped
     * children are not evaluations and are not counted. For example, a
     * {@link CompoundEvaluation} with two evaluated {@link TerminalEvaluation}
     * children and one skipped child ({@code A[B, C, (D)]}) has a size of 3.
     * Likewise, a {@link TerminalEvaluation} has a size of 1.
     * <p>
     * The size is never greater than {@link Evaluation#MAXIMUM_SIZE}.
     *
     * @return The size of the evaluation.
     */
    int size();
}
