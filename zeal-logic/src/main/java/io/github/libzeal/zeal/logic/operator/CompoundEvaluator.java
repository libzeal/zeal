package io.github.libzeal.zeal.logic.operator;

import io.github.libzeal.zeal.logic.CompoundExpression;
import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.describe.Description.Text;
import io.github.libzeal.zeal.logic.evaluation.*;
import io.github.libzeal.zeal.logic.evaluation.DirectCause.Delegated;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Evaluated;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Skipped;
import io.github.libzeal.zeal.logic.util.StopWatch;
import org.jspecify.annotations.Nullable;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * A common evaluator used to evaluate {@link CompoundExpression}s.
 *
 * @author Justin Albano
 * @since 0.5.0
 */
final class CompoundEvaluator {

    private static final String PASSED_SUFFIX = " passed";
    private static final String FAILED_SUFFIX = " failed";
    private static final String SKIPPED_SUFFIX = " skipped";
    private static final String SEPARATOR = ", ";

    private CompoundEvaluator() {
    }

    static CompoundEvaluation evaluate(
            final CompoundExpression expression,
            final String expected,
            final String negatedExpected,
            final StopRule stopRule,
            final Predicate<Tally> isTrue
    ) {

        final StopWatch stopWatch = StopWatch.started();
        final List<Expression> expressions = expression.children();
        final List<SkippableEvaluation> children = new ArrayList<>();
        final List<Evaluation> evaluated = new ArrayList<>();
        final List<Evaluation> trues = new ArrayList<>();
        final List<Evaluation> falses = new ArrayList<>();
        final List<Evaluation> trueView = Collections.unmodifiableList(trues);
        final List<Evaluation> falseView = Collections.unmodifiableList(falses);
        Delegated decidingCause = null;

        for (int index = 0; index < expressions.size(); index++) {

            final Expression child = expressions.get(index);

            if (decidingCause != null) {
                children.add(new Skipped(child, decidingCause));
                continue;
            }

            final Evaluation evaluation = child.evaluate();
            children.add(new Evaluated(evaluation));
            evaluated.add(evaluation);
            (evaluation.isTrue() ? trues : falses).add(evaluation);

            final int remaining = expressions.size() - index - 1;
            final Progress progress = new Progress(evaluation, trueView, falseView, remaining);

            decidingCause = stopRule.decide(progress).orElse(null);
        }

        final Duration elapsedTime = stopWatch.stop();
        final Tally tally = Tally.of(children);
        final Rationale rationale = new SimpleRationale(
                Text.of(expected),
                Text.of(negatedExpected),
                Text.of(formatActual(tally)),
                null,
                null
        );
        final DirectCauseFinder directCauseFinder = new DirectCauseFinder(decidingCause, evaluated);

        return CompoundEvaluation.of(
                expression,
                isTrue.test(tally),
                rationale,
                elapsedTime,
                directCauseFinder.find(),
                children
        );
    }

    // Agrees the verb with the count, such as "1 passes" and "2 pass"
    static String pass(final int count) {
        return count + (count == 1 ? " passes" : " pass");
    }

    static String formatActual(final Tally tally) {

        final String actual = tally.trueCount() + PASSED_SUFFIX + SEPARATOR + tally.falseCount() + FAILED_SUFFIX;

        if (tally.skippedCount() > 0) {
            return actual + SEPARATOR + tally.skippedCount() + SKIPPED_SUFFIX;
        }

        return actual;
    }

    private record DirectCauseFinder(
            @Nullable Delegated decidingCause,
            List<Evaluation> evaluated
    ) {

        /**
         * Finds the direct cause of a compound evaluation. The direct cause is
         * found using the following decision tree:
         * <ol>
         *     <li>If one or more children ended the evaluation early, those
         *     children are the direct cause.</li>
         *     <li>If a compound evaluation contains only one child, that child
         *     is implicitly the direct cause.</li>
         *     <li>Otherwise, the compound evaluation itself is the direct
         *     cause.</li>
         * </ol>
         *
         * @return The direct cause of the compound evaluation.
         */
        DirectCause find() {

            if (decidingCause != null) {
                // One or more children ended the evaluation early (such as the
                // first false child in an AND evaluation). Those children alone
                // decided the result of the evaluation.
                return decidingCause;
            }
            else if (evaluated.size() == 1) {
                // The compound evaluation only has one child, so that child
                // decided the result.
                return DirectCause.of(evaluated);
            }
            else {
                // The children of the compound evaluation decided the
                // evaluation together (such as all the false children of an OR
                // evaluation) or the compound evaluation has no children.
                // Therefore, the compound evaluation itself is the direct cause
                // of its result.
                return DirectCause.self();
            }
        }

    }

    record Tally(int trueCount, int falseCount, int skippedCount) {

        public static Tally of(final List<SkippableEvaluation> children) {

            int trueCount = 0;
            int falseCount = 0;
            int skippedCount = 0;

            for (final SkippableEvaluation child : children) {
                switch (child) {
                    case Evaluated(Evaluation evaluation)
                            when evaluation.isTrue() -> trueCount++;
                    case Evaluated ignored -> falseCount++;
                    case Skipped ignored -> skippedCount++;
                }
            }

            return new Tally(trueCount, falseCount, skippedCount);
        }

        public boolean hasAtLeastOneTrue() {
            return trueCount > 0;
        }

        public boolean hasAtLeastOneFalse() {
            return falseCount > 0;
        }

        public boolean hasNoTrue() {
            return trueCount == 0;
        }

        public boolean hasNoFalse() {
            return falseCount == 0;
        }

        public boolean hasEvenTrues() {
            return trueCount % 2 == 0;
        }

        public boolean hasOddTrues() {
            return trueCount % 2 == 1;
        }

        public boolean hasAtLeastTrues(final int count) {
            return trueCount >= count;
        }

        public boolean hasAtMostTrues(final int count) {
            return trueCount <= count;
        }

        public boolean hasExactlyTrues(final int count) {
            return trueCount == count;
        }

        public boolean hasMoreThanHalfTrue() {
            return 2 * trueCount > total();
        }

        public boolean hasFewerThanHalfTrue() {
            return 2 * trueCount < total();
        }

        public boolean isUnanimous() {
            return trueCount == 0 || falseCount == 0;
        }

        private int total() {
            return trueCount + falseCount + skippedCount;
        }
    }

    /**
     * A rule defining when the evaluation of a {@link CompoundExpression}'s
     * children should short circuit (stop early).
     */
    @FunctionalInterface
    interface StopRule {

        // Returns the children that decided the result (the cause of every
        // skipped child), or null to continue evaluating

        /**
         * Decides if the ongoing evaluation should be stopped. The evaluation
         * is considered decided (and further evaluation is stopped) if this
         * method returns a populated {@link Optional}.
         *
         * @param progress
         *         The progress of the evaluation so far.
         *
         * @return An {@link Optional} populated with the deciding evaluation if
         * the evaluation should be stopped (short-circuited); an empty
         * {@link Optional} if the evaluation should continue (i.e., nothing has
         * decided the evaluation yet).
         */
        Optional<Delegated> decide(Progress progress);
    }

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
     * A {@link StopRule} denoting that evaluation should be stopped once the
     * latest evaluation has met a certain condition.
     *
     * @param condition
     *         The condition that the latest evaluation is expected to meet in
     *         order to stop.
     *
     * @return The {@link StopRule} corresponding to the evaluation stopping
     * when the latest predicate meeting the supplied condition.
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
     * Creates a {@link StopRule} that never stops.
     *
     * @return A {@link StopRule} that never stops.
     */
    static StopRule never() {
        return progress -> Optional.empty();
    }

    // Each counting rule stops on the child that makes the result certain, and
    // the cause is the group of children that made it certain. Matching exact
    // counts (rather than inequalities) means that a result that was certain
    // before any child was evaluated (such as at least 3 of 2) never stops
    // early, so every child is evaluated and the evaluation itself is the cause.

    static StopRule atLeast(final int count) {
        return progress -> {

            if (progress.latest().isTrue() && progress.trues().size() == count) {
                return Optional.of(DirectCause.of(progress.trues()));
            }
            else if (progress.latest().isFalse() && reachable(progress) == count - 1) {
                return Optional.of(DirectCause.of(progress.falses()));
            }
            else {
                return Optional.empty();
            }
        };
    }

    static StopRule atMost(final int count) {
        return progress -> {

            if (progress.latest().isTrue() && progress.trues().size() == count + 1) {
                return Optional.of(DirectCause.of(progress.trues()));
            }
            else if (progress.latest().isFalse() && reachable(progress) == count) {
                return Optional.of(DirectCause.of(progress.falses()));
            }
            else {
                return Optional.empty();
            }
        };
    }

    static StopRule exactly(final int count) {
        return progress -> {

            if (progress.latest().isTrue() && progress.trues().size() == count + 1) {
                return Optional.of(DirectCause.of(progress.trues()));
            }
            else if (progress.latest().isFalse() && reachable(progress) == count - 1) {
                return Optional.of(DirectCause.of(progress.falses()));
            }
            else {
                return Optional.empty();
            }
        };
    }

    // Stops on the first child that disagrees with the children before it. The
    // cause is the first child and the disagreeing child, since a disagreement
    // needs both sides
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

    // The largest number of true children that the evaluation can still reach
    private static int reachable(final Progress progress) {
        return progress.trues().size() + progress.remaining();
    }
}
