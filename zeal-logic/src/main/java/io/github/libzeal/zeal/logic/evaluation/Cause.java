package io.github.libzeal.zeal.logic.evaluation;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.evaluation.DirectCause.Delegated;
import io.github.libzeal.zeal.logic.evaluation.DirectCause.Self;
import io.github.libzeal.zeal.logic.util.LazyConstant;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import static java.util.Objects.requireNonNull;

/**
 * The causal information for an evaluation that represents the logic that
 * caused the evaluation result. This information includes the direct cause of
 * the evaluation, the root causes, and the traces that show the chain of
 * evaluations that led to the result of the evaluation.
 * <p>
 * The traces are found the first time they are requested and then kept, since
 * most evaluations are never traced.
 */
public final class Cause {

    private final Evaluation evaluation;
    private final DirectCause direct;
    private final LazyConstant<List<Trace>> traces = LazyConstant.of(this::findTraces);

    /**
     * Creates a new cause.
     *
     * @param evaluation
     *         The evaluation associated with this cause.
     * @param direct
     *         The direct cause of the evaluation.
     *
     * @throws NullPointerException
     *         The supplied evaluation or direct cause are {@code null}.
     */
    public Cause(final Evaluation evaluation, final DirectCause direct) {
        this.evaluation = requireNonNull(evaluation);
        this.direct = requireNonNull(direct);
    }

    /**
     * Obtains the evaluation associated with this cause.
     *
     * @return The evaluation associated with this cause.
     */
    public Evaluation evaluation() {
        return evaluation;
    }

    /**
     * Obtains the direct cause of the evaluation.
     *
     * @return The direct cause of the evaluation.
     */
    public DirectCause direct() {
        return direct;
    }

    /**
     * The traces from the original evaluation, through the chain of causation,
     * to the root cause of the evaluation. For example, if evaluation A is
     * caused by B and B is caused by C, the trace would be A -> B -> C.
     * <p>
     * A new trace is created for each path through the causation tree. For
     * example, if the causation tree is [A -> B, B -> C, B -> D], two traces
     * will be included:
     * <ol>
     *     <li>A -> B -> C</li>
     *     <li>A -> B -> D</li>
     * </ol>
     * Likewise, an evaluation with a {@link Self} direct cause will have a
     * single trace with the evaluation itself as the only evaluation in the
     * trace.
     *
     * @return The traces associated with the cause.
     */
    public List<Trace> traces() {
        return traces.get();
    }

    private List<Trace> findTraces() {

        final List<Trace> found = new ArrayList<>();

        addTraces(found, new ArrayList<>(), evaluation, direct);

        return List.copyOf(found);
    }

    /**
     * Follows the causes of the supplied evaluation, adding a trace for each
     * root cause that is reached. The path from the original evaluation is
     * shared by the whole search, so that only complete traces are copied.
     */
    private static void addTraces(
            final List<Trace> found,
            final List<Evaluation> path,
            final Evaluation evaluation,
            final DirectCause direct
    ) {

        path.add(evaluation);

        switch (direct) {
            case Self() -> found.add(new Trace(path));
            case Delegated(final List<Evaluation> delegates) -> {
                for (final Evaluation delegate : delegates) {
                    addTraces(found, path, delegate, delegate.cause().direct());
                }
            }
        }

        path.removeLast();
    }

    /**
     * The root cause of the evaluation. For {@link Self} direct causes, the
     * root cause is the evaluation itself. For {@link Delegated} direct causes,
     * the root cause is determined by following the delegated cause to its
     * terminal cause. For example, if the causation tree looks like A -> B ->
     * C, then C is the root cause.
     * <p>
     * Note that more than one evaluation can be a root cause. For example, if
     * the causation tree is [A -> B, B -> C, B -> D], then the root causes will
     * be [C, D].
     *
     * @return The evaluations that represent the root causes of the evaluation.
     */
    public List<Evaluation> rootCauses() {
        return traces().stream().map(Trace::rootCause).toList();
    }

    @Override
    public boolean equals(final Object o) {
        return this == o || (o instanceof final Cause other
                && evaluation.equals(other.evaluation)
                && direct.equals(other.direct));
    }

    @Override
    public int hashCode() {
        return Objects.hash(evaluation, direct);
    }

    @Override
    public String toString() {
        return "Cause[evaluation=" + evaluation + ", direct=" + direct + "]";
    }

    /**
     * A trace is a single path through the causation tree. For example, if
     * evaluation A is caused by B and B is caused by C, the trace would be A ->
     * B -> C.
     * <p>
     * A new trace is created for each path through the causation tree. For
     * example, if the causation tree is [A -> B, B -> C, B -> D], two traces
     * will be included:
     * <ol>
     *     <li>A -> B -> C</li>
     *     <li>A -> B -> D</li>
     * </ol>
     *
     * @param evaluations
     *         The ordered list of evaluations that make up the trace. For
     *         example, if the evaluations [A, B, C] are supplied, the trace
     *         will be A -> B -> C.
     *
     * @author Justin Albano
     * @since 0.5.0
     */
    public record Trace(List<Evaluation> evaluations) {

        /**
         * Creates a new trace.
         *
         * @param evaluations
         *         The ordered list of evaluations that make up the trace.
         *
         * @throws NullPointerException
         *         The list of evaluations is {@code null} or any of the
         *         evaluations in the list are {@code null}.
         * @throws IllegalArgumentException
         *         The supplied evaluation list is empty.
         */
        public Trace {

            if (evaluations.isEmpty()) {
                throw new IllegalArgumentException("A cause trace requires at least one evaluation");
            }

            evaluations = List.copyOf(evaluations);
        }

        /**
         * Obtains the evaluation that is the origin of this trace (the first
         * evaluation in the trace).
         *
         * @return The origin of the trace.
         */
        public Evaluation evaluation() {
            return evaluations.getFirst();
        }

        /**
         * Obtains the root cause of the trace (the last evaluation in the
         * trace).
         *
         * @return The root cause of the trace.
         */
        public Evaluation rootCause() {
            return evaluations.getLast();
        }

        /**
         * Checks if the trace is negated. A trace is negated when it passes
         * through an odd number of negations (such as NOT, NOR, and NAND). This
         * flips the result of the root cause relative to the evaluation it
         * caused. An even number of negations cancel out (i.e.,
         * {@code NOT(NOT(evaluation))} is not negated).
         *
         * @return True if the trace is negated; false otherwise.
         */
        public boolean isNegated() {
            return rootCause().isTrue() != evaluation().isTrue();
        }

        /**
         * Obtains the expected value that explains the result of this trace.
         * This is the expected value of the root cause, or its negated expected
         * value if this trace is negated. For example, if
         * {@code NOT(isEqualTo[5])} fails because the value is {@code 5}, the
         * expected value is {@code not[5]} rather than {@code 5}.
         *
         * @return The expected value that explains the result of this trace.
         *
         * @see #isNegated()
         * @see Rationale#negatedExpected()
         */
        public Description expected() {

            final Rationale rationale = rootCause().rationale();

            return isNegated() ? rationale.negatedExpected() : rationale.expected();
        }

        /**
         * Obtains the actual value of the root cause, which is the same whether
         * this trace is negated or not.
         *
         * @return The actual value of the root cause.
         */
        public Description actual() {
            return rootCause().rationale().actual();
        }

        /**
         * Obtains the hint that explains the result of this trace. This is the
         * hint of the root cause, or its negated hint if this trace is
         * negated.
         *
         * @return An {@link Optional} populated with the hint if it exists; an
         * empty {@link Optional} otherwise.
         *
         * @see #isNegated()
         * @see Rationale#negatedHint()
         */
        public Optional<Description> hint() {

            final Rationale rationale = rootCause().rationale();

            return isNegated() ? rationale.negatedHint() : rationale.hint();
        }

        @Override
        public String toString() {
            return evaluations.stream()
                    .map(evaluation -> evaluation.name().toString())
                    .collect(Collectors.joining(" -> "));
        }
    }
}
