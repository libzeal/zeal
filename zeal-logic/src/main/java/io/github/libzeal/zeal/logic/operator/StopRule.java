package io.github.libzeal.zeal.logic.operator;

import io.github.libzeal.zeal.logic.CompoundExpression;
import io.github.libzeal.zeal.logic.evaluation.DirectCause;
import io.github.libzeal.zeal.logic.evaluation.DirectCause.Delegated;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * A rule defining when the evaluation of a {@link CompoundExpression}'s
 * children should short circuit (stop early).
 *
 * @author Justin Albano
 */
@FunctionalInterface
interface StopRule {

    /**
     * Decides if the ongoing evaluation should be stopped. The evaluation is
     * considered decided (and further evaluation is stopped) if this method
     * returns a populated {@link Optional}.
     *
     * @param progress
     *         The progress of the evaluation so far.
     *
     * @return An {@link Optional} populated with the deciding evaluation if the
     * evaluation should be stopped (short-circuited); an empty {@link Optional}
     * if the evaluation should continue (i.e., nothing has decided the
     * evaluation yet).
     */
    Optional<Delegated> decide(Progress progress);

    /**
     * The current progress of the evaluation. The trues and falses are
     * read-only views of the current list and should therefore not be
     * retained.
     *
     * @param latest
     *         The last evaluation was evaluated (the current evaluation).
     * @param trues
     *         The evaluations that have resulted in true so far. This is a
     *         read-only view of the true evaluations.
     * @param falses
     *         The evaluations that have resulted in false so far. This is a
     *         read-only view of the false evaluations.
     * @param remaining
     *         The remaining number of evaluations.
     */
    record Progress(
            Evaluation latest,
            List<Evaluation> trues,
            List<Evaluation> falses,
            int remaining
    ) {
    }

    /**
     * A stop rule denoting that evaluation should be stopped once the latest
     * evaluation has met a certain condition.
     *
     * @param condition
     *         The condition that the latest evaluation is expected to meet in
     *         order to stop.
     *
     * @return The stop rule corresponding to the evaluation stopping when the
     * latest predicate meeting the supplied condition.
     */
    static StopRule when(final Predicate<Evaluation> condition) {
        return progress -> {

            if (condition.test(progress.latest())) {
                final var cause = DirectCause.of(progress.latest());

                return Optional.of(cause);
            }
            else {
                return Optional.empty();
            }
        };
    }

    /**
     * Creates a stop rule that never stops.
     *
     * @return A stop rule that never stops.
     */
    static StopRule never() {
        return progress -> Optional.empty();
    }

    /**
     * Creates a stop rule that stops once it is certain whether at least the
     * supplied count of children evaluate to true.
     * <p>
     * Each counting rule (this, {@link #atMost(int)}, {@link #exactly(int)},
     * and {@link #between(int, int)}) stops on the child that makes the result
     * certain, and the cause is the group of children that made it certain.
     * Matching exact counts (rather than inequalities) means that a result that
     * was certain before any child was evaluated (such as at least 3 of 2)
     * never stops early, so every child is evaluated and the evaluation itself
     * is the cause.
     *
     * @param count
     *         The minimum number of children that must evaluate to true.
     *
     * @return A stop rule for at least the supplied count of true children.
     */
    static StopRule atLeast(final int count) {
        return between(count, Integer.MAX_VALUE);
    }

    /**
     * Creates a stop rule that stops once it is certain whether at most the
     * supplied count of children evaluate to true. See {@link #atLeast(int)}
     * for how counting rules stop.
     *
     * @param count
     *         The maximum number of children that may evaluate to true.
     *
     * @return A stop rule for at most the supplied count of true children.
     */
    static StopRule atMost(final int count) {
        return between(0, count);
    }

    /**
     * Creates a stop rule that stops once it is certain that the supplied count
     * of children do not evaluate to true. A true result can never stop early,
     * since any remaining child could still evaluate to true. See
     * {@link #atLeast(int)} for how counting rules stop.
     *
     * @param count
     *         The exact number of children that must evaluate to true.
     *
     * @return A stop rule for exactly the supplied count of true children.
     */
    static StopRule exactly(final int count) {
        return progress -> outside(progress, count, count);
    }

    /**
     * Creates a stop rule that stops on the first child that disagrees with the
     * children before it. The cause is the first child and the disagreeing
     * child, since a disagreement needs both sides (see
     * {@link UnanimityExpression}).
     *
     * @return A stop rule for unanimous children.
     */
    static StopRule unanimous() {
        return progress -> {

            final boolean latestIsTrue = progress.latest().isTrue();
            final List<Evaluation> agreeing = latestIsTrue ? progress.falses() : progress.trues();
            final List<Evaluation> disagreeing = latestIsTrue ? progress.trues() : progress.falses();

            if (!agreeing.isEmpty() && disagreeing.size() == 1) {
                return Optional.of(DirectCause.of(List.of(agreeing.getFirst(), progress.latest())));
            }
            else {
                return Optional.empty();
            }
        };
    }

    /**
     * Creates a stop rule that stops once the number of true children is
     * certain to be outside the range (as with {@link #atLeast(int)} and
     * {@link #atMost(int)}), or certain to be inside it. Inside is certain once
     * enough children are true to reach the minimum and enough are false that
     * the maximum can no longer be exceeded. The cause is the true children (if
     * the minimum mattered) and the false children (if the maximum mattered). A
     * result that was certain before any child was evaluated never stops
     * early.
     *
     * @param minimum
     *         The minimum number of children that must evaluate to true
     *         (inclusive).
     * @param maximum
     *         The maximum number of children that may evaluate to true
     *         (inclusive).
     *
     * @return A stop rule for a range of true children.
     */
    static StopRule between(final int minimum, final int maximum) {
        return progress -> outside(progress, minimum, maximum)
                .or(() -> inside(progress, minimum, maximum));
    }

    /**
     * Finds the children that made it certain that the result is outside the
     * range.
     *
     * @param progress
     *         The progress of the evaluation.
     * @param minimum
     *         The minimum number of children that must evaluate to true
     *         (inclusive).
     * @param maximum
     *         The maximum number of children that may evaluate to true
     *         (inclusive).
     *
     * @return The children, or an empty {@link Optional} if the latest child
     * did not make this certain.
     */
    private static Optional<Delegated> outside(final Progress progress, final int minimum, final int maximum) {

        if (progress.latest().isTrue() && progress.trues().size() == maximum + 1) {
            return Optional.of(DirectCause.of(progress.trues()));
        }
        else if (progress.latest().isFalse() && reachable(progress) == minimum - 1) {
            return Optional.of(DirectCause.of(progress.falses()));
        }
        else {
            return Optional.empty();
        }
    }

    /**
     * Finds the children that made it certain that the result is inside the
     * range.
     *
     * @param progress
     *         The progress of the evaluation.
     * @param minimum
     *         The minimum number of children that must evaluate to true
     *         (inclusive).
     * @param maximum
     *         The maximum number of children that may evaluate to true
     *         (inclusive).
     *
     * @return The children, or an empty {@link Optional} if the latest child
     * did not make this certain.
     */
    private static Optional<Delegated> inside(final Progress progress, final int minimum, final int maximum) {

        if (!isWithin(progress, minimum, maximum) || wasWithin(progress, minimum, maximum)) {
            return Optional.empty();
        }

        final List<Evaluation> cause = new ArrayList<>();
        final int total = progress.trues().size() + progress.falses().size() + progress.remaining();

        if (minimum > 0) {
            cause.addAll(progress.trues());
        }

        if (maximum < total) {
            cause.addAll(progress.falses());
        }

        return Optional.of(DirectCause.of(cause));
    }

    /**
     * Determines if the result is certainly inside the range after the latest
     * child was evaluated.
     *
     * @param progress
     *         The progress of the evaluation.
     * @param minimum
     *         The minimum number of children that must evaluate to true
     *         (inclusive).
     * @param maximum
     *         The maximum number of children that may evaluate to true
     *         (inclusive).
     *
     * @return True if the result is certainly inside the range; false
     * otherwise.
     */
    private static boolean isWithin(final Progress progress, final int minimum, final int maximum) {
        return progress.trues().size() >= minimum && reachable(progress) <= maximum;
    }

    /**
     * Determines if the result was already certainly inside the range before
     * the latest child was evaluated.
     *
     * @param progress
     *         The progress of the evaluation.
     * @param minimum
     *         The minimum number of children that must evaluate to true
     *         (inclusive).
     * @param maximum
     *         The maximum number of children that may evaluate to true
     *         (inclusive).
     *
     * @return True if the result was already certainly inside the range; false
     * otherwise.
     */
    private static boolean wasWithin(final Progress progress, final int minimum, final int maximum) {

        final boolean latestIsTrue = progress.latest().isTrue();
        final int trues = progress.trues().size() - (latestIsTrue ? 1 : 0);
        final int reachable = reachable(progress) + (latestIsTrue ? 0 : 1);

        return trues >= minimum && reachable <= maximum;
    }

    /**
     * Creates a stop rule for an implication, where the antecedent is the first
     * child and the consequent is the second. A failed antecedent decides the
     * result (vacuously true) and skips the consequent. Otherwise, a passed
     * consequent decides the result alone, while a failed consequent decides it
     * together with the passed antecedent.
     *
     * @return A stop rule for an implication.
     */
    static StopRule implication() {
        return progress -> {

            final Evaluation latest = progress.latest();
            final boolean isAntecedent = progress.trues().size()
                    + progress.falses().size() == 1;

            if (isAntecedent) {
                return latest.isFalse() ?
                        Optional.of(DirectCause.of(latest)) :
                        Optional.empty();
            }
            else if (latest.isTrue()) {
                return Optional.of(DirectCause.of(latest));
            }
            else {
                final List<Evaluation> bothEvaluations = List.of(progress.trues().getFirst(), latest);
                final Delegated cause = DirectCause.of(bothEvaluations);

                return Optional.of(cause);
            }
        };
    }

    /**
     * Obtains the largest number of true children that the evaluation can still
     * reach.
     *
     * @param progress
     *         The progress of the evaluation.
     *
     * @return The largest number of true children that can still be reached.
     */
    private static int reachable(final Progress progress) {
        return progress.trues().size() + progress.remaining();
    }
}
