package io.github.libzeal.zeal.logic.evaluation;

import io.github.libzeal.zeal.logic.CompoundExpression;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Evaluated;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Skipped;

import java.time.Duration;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

import static java.util.Objects.requireNonNull;

/**
 * An evaluation that results from evaluating a {@link CompoundExpression}. This
 * evaluation contains child evaluations that make up the evaluation.
 *
 * @param isTrue
 *         The result (true or false) of the evaluation.
 * @param name
 *         The name of the evaluation (often the name of the original
 *         expression).
 * @param rationale
 *         The rationale of the evaluation.
 * @param duration
 *         The duration that the evaluation took to complete.
 * @param directCause
 *         The direct cause of the result of the evaluation.
 * @param children
 *         The sub-evaluations that this evaluation is composed of.
 */
public record CompoundEvaluation(
        boolean isTrue,
        String name,
        Rationale rationale,
        Duration duration,
        DirectCause directCause,
        List<SkippableEvaluation> children
) implements Evaluation {

    /**
     * Creates a new compound evaluation.
     *
     * @param isTrue
     *         The result (true or false) of the evaluation.
     * @param name
     *         The name of the evaluation (often the name of the original
     *         expression).
     * @param rationale
     *         The rationale of the evaluation.
     * @param duration
     *         The duration that the evaluation took to complete.
     * @param directCause
     *         The direct cause of the result of the evaluation.
     * @param children
     *         The sub-evaluations that this evaluation is composed of.
     *
     * @throws NullPointerException
     *         Any of the supplied arguments are {@code null} or any of the
     *         children in the supplied list of children are {@code null}.
     * @throws InvalidEvaluationException
     *         At least one of the following conditions is true:
     *         <ol>
     *             <li>
     *                 Any of the supplied children are skipped evaluations
     *                 ({@link SkippableEvaluation.Skipped}) but do not point to
     *                 a sibling evaluation (another evaluation in the supplied
     *                 children) as a direct cause.
     *             </li>
     *             <li>
     *                 The direct cause delegates to an evaluation that is not
     *                 one of the evaluated children. A direct cause cannot be a
     *                 grandchild or an evaluation from a different lineage, and
     *                 cannot be a skipped child. This is enforced to ensure a
     *                 coherent, unbroken causal chain, where each compound
     *                 evaluation that delegates its direct cause points to one
     *                 of its evaluated children.
     *             </li>
     *             <li>
     *                 The same evaluation appears more than once among the
     *                 evaluated children. Each evaluated child must be a
     *                 separate object, so that an evaluation identifies exactly
     *                 one position in the tree.
     *             </li>
     *         </ol>
     */
    public CompoundEvaluation {
        requireNonNull(name);
        requireNonNull(rationale);
        requireNonNull(duration);
        requireNonNull(directCause);
        children = List.copyOf(children);

        final List<Evaluation> evaluatedChildren = retainEvaluated(children);

        requireSkippedCausedBySiblings(children, evaluatedChildren);
        requireDelegatedToChildren(directCause, evaluatedChildren, name);
        requireDistinctEvaluatedChildren(evaluatedChildren);
    }

    /**
     * Filters the supplied children, retaining only the evaluations that were
     * evaluated, dropping any skipped evaluations.
     *
     * @param children
     *         The children to filter.
     *
     * @return A new list consisting of only the evaluated children (with all of
     * the skipped children filtered out from the supplied list of children).
     */
    private static List<Evaluation> retainEvaluated(final List<SkippableEvaluation> children) {
        return children.stream()
                .filter(Evaluated.class::isInstance)
                .map(Evaluated.class::cast)
                .map(Evaluated::evaluation)
                .toList();
    }

    private static void requireSkippedCausedBySiblings(
            final List<SkippableEvaluation> children,
            final List<Evaluation> evaluated
    ) {
        for (final SkippableEvaluation child : children) {
            if (child instanceof final Skipped skipped) {
                for (final Evaluation cause : skipped.directCause().evaluations()) {
                    if (evaluated.stream().noneMatch(sibling -> sibling == cause)) {
                        throw new InvalidEvaluationException("Skipped child '" + skipped.name() +
                                "' must be caused by an evaluated sibling");
                    }
                }
            }
        }
    }

    private static void requireDelegatedToChildren(
            final DirectCause directCause,
            final List<Evaluation> evaluated,
            final String compoundEvaluationName
    ) {

        if (directCause instanceof DirectCause.Delegated(
                List<Evaluation> evaluations
        )) {

            for (final Evaluation cause : evaluations) {
                if (evaluated.stream().noneMatch(child -> child == cause)) {
                    throw new InvalidEvaluationException("Direct cause '" + cause.name() +
                            "' must be an evaluated child of '" + compoundEvaluationName + "'");
                }
            }
        }
    }

    private static void requireDistinctEvaluatedChildren(final List<Evaluation> evaluated) {

        final Set<Evaluation> seen = Collections.newSetFromMap(new IdentityHashMap<>());

        for (final Evaluation child : evaluated) {
            if (!seen.add(child)) {
                throw new InvalidEvaluationException("Evaluated child '" + child.name() +
                        "' must not appear more than once");
            }
        }
    }

    /**
     * Creates a new compound evaluation based on the supplied expression.
     *
     * @param expression
     *         The expression that was evaluated.
     * @param isTrue
     *         The result (true or false) of the evaluation.
     * @param rationale
     *         The rationale of the evaluation.
     * @param duration
     *         The duration that the evaluation took to complete.
     * @param directCause
     *         The direct cause of the result of the evaluation.
     * @param children
     *         The sub-evaluations that this evaluation is composed of.
     *
     * @return A compound evaluation based on the supplied expression.
     *
     * @throws NullPointerException
     *         Any of the supplied arguments are {@code null} or any of the
     *         children in the supplied list of children are {@code null}.
     * @throws InvalidEvaluationException
     *         At least one of the following conditions is true:
     *         <ol>
     *             <li>
     *                 The supplied children differ in size from the supplied
     *                 expression's children. The number of children and the
     *                 number of children of the supplied expression should
     *                 always match.
     *             </li>
     *             <li>
     *                 Any of the supplied children are skipped evaluations
     *                 ({@link SkippableEvaluation.Skipped}) but do not point to
     *                 a sibling evaluation (another evaluation in the supplied
     *                 children) as a direct cause.
     *             </li>
     *             <li>
     *                 The direct cause delegates to an evaluation that is not
     *                 one of the evaluated children. A direct cause cannot be a
     *                 grandchild or an evaluation from a different lineage, and
     *                 cannot be a skipped child. This is enforced to ensure a
     *                 coherent, unbroken causal chain, where each compound
     *                 evaluation that delegates its direct cause points to one
     *                 of its evaluated children.
     *             </li>
     *             <li>
     *                 The same evaluation appears more than once among the
     *                 evaluated children. Each evaluated child must be a
     *                 separate object, so that an evaluation identifies exactly
     *                 one position in the tree.
     *             </li>
     *         </ol>
     */
    public static CompoundEvaluation of(
            final CompoundExpression expression,
            final boolean isTrue,
            final Rationale rationale,
            final Duration duration,
            final DirectCause directCause,
            final List<SkippableEvaluation> children
    ) {
        requireChildPerExpression(expression, children);

        return new CompoundEvaluation(
                isTrue,
                expression.name(),
                rationale,
                duration,
                directCause,
                children
        );
    }

    private static void requireChildPerExpression(
            final CompoundExpression expression,
            final List<SkippableEvaluation> children
    ) {

        final int expected = expression.children().size();

        if (children.size() != expected) {
            throw new InvalidEvaluationException("Expected " + expected
                    + " children from supplied expression"
                    + " but found " + children.size());
        }
    }

    @Override
    public Cause cause() {
        return new Cause(this, directCause);
    }

    /**
     * Obtains the unskipped child evaluations. This list presents the child
     * evaluation list with all skipped evaluations removed.
     *
     * @return The unskipped child evaluations.
     */
    public List<Evaluation> evaluated() {
        return retainEvaluated(children);
    }
}
