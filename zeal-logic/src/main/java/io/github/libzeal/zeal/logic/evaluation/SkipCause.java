package io.github.libzeal.zeal.logic.evaluation;

import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Skipped;

import java.util.List;

import static java.util.Objects.requireNonNull;

/**
 * The direct cause of an expression being skipped.
 * <p>
 * For example, if A fails in {@code AND(A, OR(B, C))}:
 * <pre>{@code
 * AND
 *   - A
 *   - OR
 *     - B
 *     - C
 * }</pre>
 * Then OR is skipped because A decided the result ({@link Decided}), and B and
 * C are skipped because OR was skipped ({@link Inherited}).
 * <p>
 * <strong>Note</strong>: While a {@link DirectCause}
 * is the reason for the result of an evaluation, a skipped expression has no
 * result. Instead, this is the reason that the expression was not evaluated.
 *
 * @author Justin Albano
 */
public sealed interface SkipCause {

    /**
     * Obtains the evaluations that ultimately caused the expression to be
     * skipped, following any skipped parents. For example, if A fails in AND(A,
     * OR(B, C)), this is A for each of OR, B, and C.
     *
     * @return The evaluations that ultimately caused the expression to be
     * skipped.
     */
    List<Evaluation> decidedBy();

    /**
     * Creates a cause for an expression that was skipped because the supplied
     * evaluation decided the result.
     *
     * @param evaluation
     *         The evaluation that decided the result.
     *
     * @return A cause that references the supplied evaluation.
     *
     * @throws NullPointerException
     *         The supplied evaluation is {@code null}.
     */
    static Decided of(final Evaluation evaluation) {
        return new Decided(List.of(evaluation));
    }

    /**
     * Creates a cause for an expression that was skipped because the supplied
     * evaluations decided the result.
     *
     * @param evaluations
     *         The evaluations that decided the result.
     *
     * @return A cause that references the supplied evaluations.
     *
     * @throws NullPointerException
     *         The supplied evaluations is {@code null} or any of the
     *         evaluations in the supplied list are {@code null}.
     * @throws IllegalArgumentException
     *         The supplied evaluations list is empty.
     */
    static Decided of(final List<Evaluation> evaluations) {
        return new Decided(evaluations);
    }

    /**
     * An expression was skipped because its evaluated siblings had already
     * decided the result.
     *
     * @param evaluations
     *         The evaluations that decided the result.
     */
    record Decided(List<Evaluation> evaluations) implements SkipCause {

        /**
         * Creates a new decided cause.
         *
         * @param evaluations
         *         The evaluations that decided the result.
         *
         * @throws NullPointerException
         *         The supplied evaluations is {@code null} or any of the
         *         evaluations in the supplied list are {@code null}.
         * @throws IllegalArgumentException
         *         The supplied evaluations list is empty.
         */
        public Decided {

            if (evaluations.isEmpty()) {
                throw new IllegalArgumentException(
                        "A decided skip cause requires at least one evaluation");
            }

            evaluations = List.copyOf(evaluations);
        }

        @Override
        public List<Evaluation> decidedBy() {
            return evaluations;
        }
    }

    /**
     * An expression was skipped because the expression that contains it was
     * skipped.
     *
     * @param parent
     *         The skipped parent.
     */
    record Inherited(Skipped parent) implements SkipCause {

        /**
         * Creates a new inherited cause.
         *
         * @param parent
         *         The skipped parent.
         *
         * @throws NullPointerException
         *         The supplied parent is {@code null}.
         */
        public Inherited {
            requireNonNull(parent);
        }

        @Override
        public List<Evaluation> decidedBy() {
            return parent.directCause().decidedBy();
        }
    }
}
