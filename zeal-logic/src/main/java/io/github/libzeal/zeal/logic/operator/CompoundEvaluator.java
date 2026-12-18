package io.github.libzeal.zeal.logic.operator;

import io.github.libzeal.zeal.logic.CompoundExpression;
import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.describe.Description.Text;
import io.github.libzeal.zeal.logic.evaluation.*;
import io.github.libzeal.zeal.logic.evaluation.DirectCause.Delegated;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Evaluated;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Skipped;
import io.github.libzeal.zeal.logic.operator.StopRule.Progress;
import io.github.libzeal.zeal.logic.util.StopWatch;
import org.jspecify.annotations.Nullable;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;

/**
 * A common evaluator used to evaluate {@link CompoundExpression}s.
 *
 * @author Justin Albano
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

    /**
     * Formats the supplied count of passing children such that the verb agrees
     * with the count, such as {@code "1 passes"} and {@code "2 pass"}.
     *
     * @param count
     *         The count of passing children.
     *
     * @return The count and its agreeing verb.
     */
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

        public boolean hasTruesBetween(final int minimum, final int maximum) {
            return trueCount >= minimum && trueCount <= maximum;
        }

        /**
         * Determines if the tally satisfies an implication. An implication is
         * false only if its antecedent passed and its consequent failed. A
         * failed antecedent skips the consequent, so this is the only case with
         * exactly one pass and one fail.
         *
         * @return True if the tally satisfies an implication; false otherwise.
         */
        public boolean isImplied() {
            return !(trueCount == 1 && falseCount == 1);
        }

        private int total() {
            return trueCount + falseCount + skippedCount;
        }
    }
}
