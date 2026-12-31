package io.github.libzeal.zeal.logic.operator;

import io.github.libzeal.zeal.logic.CompoundExpression;
import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import io.github.libzeal.zeal.logic.evaluation.*;
import io.github.libzeal.zeal.logic.evaluation.DirectCause.Delegated;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Evaluated;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Skipped;
import io.github.libzeal.zeal.logic.operator.StopRule.Progress;
import io.github.libzeal.zeal.logic.util.Lists;
import io.github.libzeal.zeal.logic.util.StopWatch;
import org.jspecify.annotations.Nullable;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.IntStream;

/**
 * A common evaluator used to evaluate {@link CompoundExpression}s.
 *
 * @author Justin Albano
 */
final class CompoundEvaluator {

    private static final String SEPARATOR = ", ";

    // Most groups are small and pass, so they share the text of their result
    private static final Phrase[] ALL_PASSED = IntStream.rangeClosed(0, 16)
            .mapToObj(count -> Phrase.of(formatActual(new Tally(count, 0, 0))))
            .toArray(Phrase[]::new);

    private CompoundEvaluator() {
    }

    /**
     * Evaluates the children of the supplied expression in order and combines
     * their results into a single evaluation.
     * <p>
     * After each child is evaluated, the stop rule of the supplied criterion
     * decides whether the result is already certain. Once it is, the remaining
     * children are skipped, with the children that decided the result as the
     * cause of each skip. The evaluation is true if the tally of passed,
     * failed, and skipped children meets the criterion.
     * <p>
     * The direct cause of the evaluation is the children that stopped it early,
     * if any. Otherwise, it is the only evaluated child if there is exactly
     * one, or the evaluation itself.
     *
     * @param expression
     *         The expression to evaluate.
     * @param configuration
     *         The configuration of the evaluation.
     * @param criterion
     *         The criterion that the children must meet.
     *
     * @return The evaluation of the supplied expression.
     *
     * @throws InvalidEvaluationException
     *         The evaluation would be larger than
     *         {@link Evaluation#MAXIMUM_SIZE}, or would be nested more deeply
     *         than {@link Evaluation#MAXIMUM_DEPTH}.
     */
    static CompoundEvaluation evaluate(
            final CompoundExpression expression,
            final EvaluationConfiguration configuration,
            final Criterion criterion
    ) {

        final StopWatch stopWatch = StopWatch.started(configuration);
        final List<Expression> expressions = expression.children();
        final SkippableEvaluation[] results = new SkippableEvaluation[expressions.size()];
        final List<Evaluation> evaluated = Lists.sizedFor(expressions.size());
        final List<Evaluation> trues = new ArrayList<>();
        final List<Evaluation> falses = new ArrayList<>();
        final List<Evaluation> trueView = Collections.unmodifiableList(trues);
        final List<Evaluation> falseView = Collections.unmodifiableList(falses);
        Delegated decidingCause = null;
        int size = 1;

        for (int index = 0; index < expressions.size(); index++) {

            final Expression child = expressions.get(index);

            if (decidingCause != null) {
                results[index] = Skipped.of(child, SkipCause.of(decidingCause.evaluations()));
                continue;
            }

            final Evaluation evaluation = child.evaluate(configuration);
            size = requireWithinMaximumSize(expression, size + evaluation.size());
            results[index] = new Evaluated(evaluation);
            evaluated.add(evaluation);
            (evaluation.isTrue() ? trues : falses).add(evaluation);

            final int remaining = expressions.size() - index - 1;
            final Progress progress = new Progress(evaluation, trueView, falseView, remaining);

            decidingCause = criterion.stopRule().decide(progress).orElse(null);
        }

        final Duration elapsedTime = stopWatch.stop().orElse(null);
        final List<SkippableEvaluation> children = List.of(results);
        final Tally tally = Tally.of(children);
        final Rationale rationale = new SimpleRationale(
                criterion.expected(),
                criterion.negatedExpected(),
                actualOf(tally),
                null,
                null
        );
        final DirectCauseFinder directCauseFinder = new DirectCauseFinder(decidingCause, evaluated);

        return CompoundEvaluation.of(
                expression,
                criterion.isMet().test(tally),
                rationale,
                elapsedTime,
                directCauseFinder.find(),
                children
        );
    }

    /**
     * Checks the size of the evaluation so far, after each child is evaluated,
     * so that an evaluation that grows beyond {@link Evaluation#MAXIMUM_SIZE}
     * stops as soon as the child that crosses the maximum returns, rather than
     * after every child has been evaluated. Each child is itself at most the
     * maximum size, so at most about twice the maximum number of evaluations
     * are performed before the evaluation stops. The size cannot overflow,
     * since it is at most twice the maximum size.
     *
     * @param expression
     *         The expression being evaluated.
     * @param size
     *         The size of the evaluation so far.
     *
     * @return The supplied size.
     *
     * @throws InvalidEvaluationException
     *         The supplied size is greater than
     *         {@link Evaluation#MAXIMUM_SIZE}.
     */
    private static int requireWithinMaximumSize(final CompoundExpression expression, final int size) {

        if (size > Evaluation.MAXIMUM_SIZE) {
            throw new InvalidEvaluationException("Evaluation '" + expression.name()
                    + "' exceeds the maximum size of " + Evaluation.MAXIMUM_SIZE);
        }

        return size;
    }

    private static Phrase actualOf(final Tally tally) {

        final boolean allPassed = tally.falseCount() == 0 && tally.skippedCount() == 0;

        if (allPassed && tally.trueCount() < ALL_PASSED.length) {
            return ALL_PASSED[tally.trueCount()];
        }

        return Phrase.of(formatActual(tally));
    }

    static String formatActual(final Tally tally) {
        // Every group creates this text, even if it passes, so it is a single
        // expression to avoid creating temporary strings

        final String actual = tally.trueCount() + " " + ResultText.passed() + SEPARATOR
                + tally.falseCount() + " " + ResultText.failed();

        if (tally.skippedCount() > 0) {
            return actual + SEPARATOR + tally.skippedCount() + " " + ResultText.skipped();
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

        public boolean isUnanimous() {
            return trueCount == 0 || falseCount == 0;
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
    }
}
