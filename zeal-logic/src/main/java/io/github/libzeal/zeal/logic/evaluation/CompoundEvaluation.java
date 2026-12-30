package io.github.libzeal.zeal.logic.evaluation;

import io.github.libzeal.zeal.logic.CompoundExpression;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Evaluated;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Skipped;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.SkippedCompound;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.SkippedTerminal;
import io.github.libzeal.zeal.logic.util.Lists;
import org.jspecify.annotations.Nullable;

import java.time.Duration;
import java.util.*;
import java.util.function.Function;

import static java.util.Objects.requireNonNull;

/**
 * An evaluation that results from evaluating a {@link CompoundExpression}. This
 * evaluation contains child evaluations that make up the evaluation.
 * <p>
 * Unlike {@link TerminalEvaluation}, this evaluation is a class rather than a
 * record, so that it can compute derived state (such as its depth and size)
 * once, when it is created, without exposing that state as a constructor
 * argument.
 */
public final class CompoundEvaluation implements Evaluation {

    private final boolean isTrue;
    private final Description name;
    private final Rationale rationale;
    private final @Nullable Duration duration;
    private final Cause cause;
    private final List<SkippableEvaluation> children;
    private final int depth;
    private final int size;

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
     *         The duration that the evaluation took to complete, or
     *         {@code null} if it is not known (timing is off) or must not be
     *         known, such as when evaluating a secret. The compound evaluation
     *         also has no duration if any of its evaluated children do not have
     *         a duration (see {@link #duration()}).
     * @param directCause
     *         The direct cause of the result of the evaluation.
     * @param children
     *         The sub-evaluations that this evaluation is composed of.
     *
     * @throws NullPointerException
     *         Any of the supplied arguments, except for the duration, are
     *         {@code null} or any of the children in the supplied list of
     *         children are {@code null}.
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
     *             <li>
     *                 The evaluation would be nested more deeply than
     *                 {@link Evaluation#MAXIMUM_DEPTH} (see {@link #depth()}).
     *             </li>
     *             <li>
     *                 The evaluation would be larger than
     *                 {@link Evaluation#MAXIMUM_SIZE} (see {@link #size()}).
     *             </li>
     *         </ol>
     */
    public CompoundEvaluation(
            final boolean isTrue,
            final Description name,
            final Rationale rationale,
            final @Nullable Duration duration,
            final DirectCause directCause,
            final List<SkippableEvaluation> children
    ) {
        this.isTrue = isTrue;
        this.name = requireNonNull(name);
        this.rationale = requireNonNull(rationale);
        this.cause = new Cause(this, directCause);
        this.children = List.copyOf(children);

        final EvaluatedChildren evaluated = EvaluatedChildren.of(this.children);

        this.duration = durationOf(duration, evaluated.evaluations());

        requireCausedByEvaluatedChild(
                directCause,
                evaluated,
                cause -> "Direct cause '" + cause.name() +
                        "' must be an evaluated child of '" + name + "'"
        );
        requireSkippedCausedByEvaluated(this.children, evaluated);

        this.depth = requireWithinMaximumDepth(name, depthOf(evaluated.evaluations()));
        this.size = requireWithinMaximumSize(name, sizeOf(evaluated.evaluations()));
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
    private static List<Evaluation> retainEvaluated(
            final List<SkippableEvaluation> children
    ) {

        final List<Evaluation> evaluated = new ArrayList<>(children.size());

        for (final SkippableEvaluation child : children) {
            if (child instanceof Evaluated(final Evaluation evaluation)) {
                evaluated.add(evaluation);
            }
        }

        return Collections.unmodifiableList(evaluated);
    }

    private static void requireSkippedCausedByEvaluated(
            final List<SkippableEvaluation> children,
            final EvaluatedChildren evaluated
    ) {
        for (final SkippableEvaluation child : children) {
            if (child instanceof final Skipped skipped) {
                requireCausedByEvaluatedSibling(skipped, evaluated);
            }
        }
    }

    private static void requireCausedByEvaluatedSibling(
            final Skipped skipped,
            final EvaluatedChildren evaluated
    ) {

        switch (skipped.directCause()) {
            case SkipCause.Decided(final List<Evaluation> evaluations) ->
                    requireAllEvaluated(
                            evaluations,
                            evaluated,
                            cause -> skippedPrefix(skipped) + "was caused by '" + cause.name() + "'"
                    );
            case SkipCause.Inherited(final Skipped parent) ->
                    throw new InvalidEvaluationException(
                            skippedPrefix(skipped) + "inherited its cause from '" + parent.name() + "'"
                    );
        }
    }

    private static String skippedPrefix(final Skipped skipped) {
        return "Skipped child '" + skipped.name() + "' must be caused by an evaluated sibling, but ";
    }

    private static void requireCausedByEvaluatedChild(
            final DirectCause cause,
            final EvaluatedChildren evaluated,
            final Function<Evaluation, String> message
    ) {
        if (cause instanceof DirectCause.Delegated(
                final List<Evaluation> evaluations
        )) {
            requireAllEvaluated(evaluations, evaluated, message);
        }
    }

    private static void requireAllEvaluated(
            final List<Evaluation> causes,
            final EvaluatedChildren evaluated,
            final Function<Evaluation, String> message
    ) {
        for (final Evaluation cause : causes) {
            if (!evaluated.contains(cause)) {
                throw new InvalidEvaluationException(message.apply(cause));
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
     *         The duration that the evaluation took to complete, or
     *         {@code null} if it is not known (timing is off) or must not be
     *         known, such as when evaluating a secret. The compound evaluation
     *         also has no duration if any of its evaluated children do not have
     *         a duration (see {@link #duration()}).
     * @param directCause
     *         The direct cause of the result of the evaluation.
     * @param children
     *         The sub-evaluations that this evaluation is composed of.
     *
     * @return A compound evaluation based on the supplied expression.
     *
     * @throws NullPointerException
     *         Any of the supplied arguments, except for the duration, are
     *         {@code null} or any of the children in the supplied list of
     *         children are {@code null}.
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
     *             <li>
     *                 The evaluation would be nested more deeply than
     *                 {@link Evaluation#MAXIMUM_DEPTH} (see {@link #depth()}).
     *             </li>
     *             <li>
     *                 The evaluation would be larger than
     *                 {@link Evaluation#MAXIMUM_SIZE} (see {@link #size()}).
     *             </li>
     *         </ol>
     */
    public static CompoundEvaluation of(
            final CompoundExpression expression,
            final boolean isTrue,
            final Rationale rationale,
            final @Nullable Duration duration,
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
            throw new InvalidEvaluationException("Expected " + children(expected)
                    + " from supplied expression"
                    + " but found " + children.size());
        }
    }

    private static String children(final int count) {
        return count + (count == 1 ? " child" : " children");
    }

    @Override
    public boolean isTrue() {
        return isTrue;
    }

    @Override
    public Description name() {
        return name;
    }

    @Override
    public Rationale rationale() {
        return rationale;
    }

    /**
     * {@inheritDoc}
     * <p>
     * The duration of a compound evaluation includes the durations of its
     * children. If any evaluated child has no duration, the compound evaluation
     * has none either, since its duration would reveal how long that child
     * took.
     */
    @Override
    public Optional<Duration> duration() {
        return Optional.ofNullable(duration);
    }

    /**
     * Obtains the direct cause of the result of the evaluation.
     *
     * @return The direct cause of the result of the evaluation.
     */
    public DirectCause directCause() {
        return cause.direct();
    }

    /**
     * Obtains the sub-evaluations that this evaluation is composed of.
     *
     * @return The sub-evaluations that this evaluation is composed of.
     */
    public List<SkippableEvaluation> children() {
        return children;
    }

    @Override
    public Cause cause() {
        return cause;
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

    /**
     * Obtains the children that contributed to the result of the evaluation. If
     * some children decided the result (see {@link DirectCause.Delegated}),
     * only those children contributed to it. Otherwise, all of the evaluated
     * children decided it together.
     *
     * @return The children that contributed to the result.
     */
    public List<Evaluation> contributors() {
        return switch (directCause()) {
            case DirectCause.Self() -> evaluated();
            case DirectCause.Delegated(final List<Evaluation> evaluations) ->
                    evaluations;
        };
    }

    @Override
    public int depth() {
        return depth;
    }

    @Override
    public int size() {
        return size;
    }

    private static @Nullable Duration durationOf(
            final @Nullable Duration duration,
            final Collection<Evaluation> evaluated
    ) {
        // A child without a duration withholds it, so the duration of the
        // compound evaluation, which includes the child, must not reveal it
        for (final Evaluation child : evaluated) {
            if (child.duration().isEmpty()) {
                return null;
            }
        }

        return duration;
    }

    private static int requireWithinMaximumDepth(final Description name, final int depth) {

        if (depth > MAXIMUM_DEPTH) {
            throw new InvalidEvaluationException("Evaluation '" + name
                    + "' exceeds the maximum depth of " + Evaluation.MAXIMUM_DEPTH);
        }

        return depth;
    }

    private static int requireWithinMaximumSize(final Description name, final long size) {

        if (size > MAXIMUM_SIZE) {
            throw new InvalidEvaluationException("Evaluation '" + name
                    + "' exceeds the maximum size of " + Evaluation.MAXIMUM_SIZE);
        }

        return (int) size;
    }

    /**
     * Computes the depth of a compound evaluation, which is one more than the
     * deepest evaluated child.
     *
     * @param evaluated
     *         The evaluated children of the compound evaluation.
     *
     * @return The depth of the compound evaluation.
     */
    private static int depthOf(final Collection<Evaluation> evaluated) {

        int deepest = 0;

        for (final Evaluation child : evaluated) {
            deepest = Math.max(deepest, child.depth());
        }

        return 1 + deepest;
    }

    /**
     * Computes the size of a compound evaluation, which is one more than the
     * sum of the sizes of its evaluated children. The sum is computed as a
     * {@code long}, so that it cannot overflow before it is compared to
     * {@link Evaluation#MAXIMUM_SIZE}, even with many children near the maximum
     * size.
     *
     * @param evaluated
     *         The evaluated children of the compound evaluation.
     *
     * @return The size of the compound evaluation.
     */
    private static long sizeOf(final Collection<Evaluation> evaluated) {

        long size = 1;

        for (final Evaluation child : evaluated) {
            size += child.size();
        }

        return size;
    }

    /**
     * {@inheritDoc}
     * <p>
     * The direct causes are compared by the positions of the children they
     * refer to, rather than by comparing the child evaluations again. This
     * reaches each child once (through the children), which keeps the
     * comparison linear in the size of the evaluation, rather than exponential
     * in its depth.
     */
    @Override
    public boolean equals(final Object o) {
        return o instanceof final CompoundEvaluation other
                && isTrue == other.isTrue
                && name.equals(other.name)
                && rationale.equals(other.rationale)
                && Objects.equals(duration, other.duration)
                && indexed().equals(other.indexed());
    }

    /**
     * {@inheritDoc}
     * <p>
     * The hash code is computed from the same parts as {@link #equals(Object)},
     * so that it is also linear corresponding to size of the evaluation.
     *
     * @see #equals(Object)
     */
    @Override
    public int hashCode() {
        return Objects.hash(isTrue, name, rationale, duration, indexed());
    }

    /**
     * {@inheritDoc}
     * <p>
     * The string includes the result and name of this evaluation and the string
     * of each evaluated child, while skipped children are shown by name. Other
     * fields, such as Direct causes, are not included to avoid non-linear
     * computation (i.e., showing the same evaluation multiple times per level,
     * such as direct cause and children, would make the string computation
     * non-linear).
     */
    @Override
    public String toString() {

        final List<String> childrenString = children.stream()
                .map(CompoundEvaluation::childName)
                .toList();

        return "CompoundEvaluation[isTrue=" + isTrue
                + ", name=" + name
                + ", children=" + childrenString + "]";
    }

    private static String childName(final SkippableEvaluation child) {
        return switch (child) {
            case Evaluated(final Evaluation evaluation) ->
                    evaluation.toString();
            case Skipped skipped -> "Skipped[name=" + skipped.name() + "]";
        };
    }

    /**
     * Creates the direct cause and children of this evaluation with every
     * direct cause replaced by the positions of the children it refers to, so
     * that each child evaluation is reached once when compared or hashed.
     */
    private Indexed indexed() {

        final Map<Evaluation, Integer> positions = new IdentityHashMap<>();

        for (int i = 0; i < children.size(); i++) {
            if (children.get(i) instanceof Evaluated(final Evaluation child)) {
                positions.put(child, i);
            }
        }

        return new Indexed(
                IndexedCause.of(directCause(), positions),
                children.stream()
                        .<Object>map(child -> switch (child) {
                            case Evaluated evaluated -> evaluated;
                            case SkippedTerminal skipped -> new IndexedSkipped(
                                    skipped.name(),
                                    IndexedCause.of(skipped.directCause().decidedBy(), positions)
                            );
                            case SkippedCompound skipped -> new IndexedSkipped(
                                    skipped.outline(),
                                    IndexedCause.of(skipped.directCause().decidedBy(), positions)
                            );
                        })
                        .toList()
        );
    }

    private record Indexed(IndexedCause directCause, List<Object> children) {
    }

    private record IndexedSkipped(
            Object snapshot, IndexedCause directCause
    ) {
    }

    /**
     * A direct cause as the positions of the children it refers to, where a
     * direct cause of {@link DirectCause.Self} has no positions.
     */
    private record IndexedCause(List<Integer> positions) {

        static IndexedCause of(
                final DirectCause cause,
                final Map<Evaluation, Integer> positions
        ) {

            return switch (cause) {
                case DirectCause.Self ignored -> new IndexedCause(List.of());
                case DirectCause.Delegated delegated ->
                        of(delegated.evaluations(), positions);
            };
        }

        static IndexedCause of(
                final List<Evaluation> causes,
                final Map<Evaluation, Integer> positions
        ) {
            return new IndexedCause(
                    causes.stream()
                            .map(evaluation -> requireNonNull(positions.get(evaluation)))
                            .toList()
            );
        }
    }

    /**
     * The evaluated children of an evaluation, which are compared by identity.
     * Most evaluations have only a few children, which are faster to search one
     * by one than to index, so the children are only indexed if there are
     * many.
     */
    private static final class EvaluatedChildren {

        private static final int MAX_UNINDEXED = 16;

        private final List<Evaluation> evaluations;
        private @Nullable Set<Evaluation> index = null;

        private EvaluatedChildren(final int count) {
            this.evaluations = Lists.sizedFor(count);
        }

        /**
         * Collects the evaluated children, dropping any skipped children.
         *
         * @param children
         *         The children to collect from.
         *
         * @return The evaluated children.
         *
         * @throws InvalidEvaluationException
         *         The same evaluation appears more than once.
         */
        private static EvaluatedChildren of(final List<SkippableEvaluation> children) {

            final EvaluatedChildren evaluated = new EvaluatedChildren(children.size());

            for (final SkippableEvaluation child : children) {
                if (child instanceof Evaluated(final Evaluation evaluation)) {
                    evaluated.add(evaluation);
                }
            }

            return evaluated;
        }

        private void add(final Evaluation evaluation) {

            if (contains(evaluation)) {
                throw new InvalidEvaluationException("Evaluated child '" + evaluation.name() +
                        "' must not appear more than once");
            }

            evaluations.add(evaluation);

            if (index != null) {
                index.add(evaluation);
            }
            else if (evaluations.size() > MAX_UNINDEXED) {
                index = Collections.newSetFromMap(new IdentityHashMap<>());
                index.addAll(evaluations);
            }
        }

        private boolean contains(final Evaluation evaluation) {

            if (index != null) {
                return index.contains(evaluation);
            }

            for (final Evaluation other : evaluations) {
                if (other == evaluation) {
                    return true;
                }
            }

            return false;
        }

        private List<Evaluation> evaluations() {
            return evaluations;
        }
    }
}
