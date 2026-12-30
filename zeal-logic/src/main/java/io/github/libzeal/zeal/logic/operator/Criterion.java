package io.github.libzeal.zeal.logic.operator;

import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.operator.CompoundEvaluator.Tally;

import java.util.function.Predicate;

/**
 * The rule that the children of a compound expression must meet for it to best
 * true, such as at least two of them passing. A criterion keeps the text that
 * describes it, the rule that stops the evaluation early, and the check of the
 * result together, so that they always agree.
 *
 * @param expected
 *         The expected value of the evaluation, such as {@code "all pass"}.
 * @param negatedExpected
 *         The expected value of the evaluation when it is negated, such as
 *         {@code "at least one fails"}.
 * @param stopRule
 *         The rule that decides, after each child is evaluated, whether the
 *         remaining children should be skipped.
 * @param isMet
 *         The predicate that checks if the tally of the children meets the
 *         criterion.
 *
 * @author Justin Albano
 */
record Criterion(
        Phrase expected,
        Phrase negatedExpected,
        StopRule stopRule,
        Predicate<Tally> isMet
) {

    private static final Criterion ALL = new Criterion(
            "all pass",
            "at least one fails",
            StopRule.when(Evaluation::isFalse),
            Tally::hasNoFalse
    );
    private static final Criterion NOT_ALL = new Criterion(
            "at least one fails",
            "all pass",
            StopRule.when(Evaluation::isFalse),
            Tally::hasAtLeastOneFalse
    );
    private static final Criterion ANY = new Criterion(
            "at least one passes",
            "none pass",
            StopRule.when(Evaluation::isTrue),
            Tally::hasAtLeastOneTrue
    );
    private static final Criterion NONE = new Criterion(
            "none pass",
            "at least one passes",
            StopRule.when(Evaluation::isTrue),
            Tally::hasNoTrue
    );
    private static final Criterion ODD = new Criterion(
            "an odd number pass",
            "an even number pass",
            StopRule.never(),
            Tally::hasOddTrues
    );
    private static final Criterion EVEN = new Criterion(
            "an even number pass",
            "an odd number pass",
            StopRule.never(),
            Tally::hasEvenTrues
    );
    private static final Criterion UNANIMOUS = new Criterion(
            "all pass or all fail",
            "some pass and some fail",
            StopRule.unanimous(),
            Tally::isUnanimous
    );
    private static final Criterion EQUIVALENT = new Criterion(
            "both pass or both fail",
            "one passes and the other fails",
            StopRule.unanimous(),
            Tally::isUnanimous
    );
    private static final Criterion IMPLIED = new Criterion(
            "if the first passes, the second passes",
            "the first passes and the second fails",
            StopRule.implication(),
            Tally::isImplied
    );

    private Criterion(
            final String expected,
            final String negatedExpected,
            final StopRule stopRule,
            final Predicate<Tally> isMet
    ) {
        this(Phrase.of(expected), Phrase.of(negatedExpected), stopRule, isMet);
    }

    /**
     * Creates a criterion that is met if all of the children pass.
     *
     * @return The criterion.
     */
    static Criterion all() {
        return ALL;
    }

    /**
     * Creates a criterion that is met if at least one of the children fails.
     *
     * @return The criterion.
     */
    static Criterion notAll() {
        return NOT_ALL;
    }

    /**
     * Creates a criterion that is met if at least one of the children passes.
     *
     * @return The criterion.
     */
    static Criterion any() {
        return ANY;
    }

    /**
     * Creates a criterion that is met if none of the children pass.
     *
     * @return The criterion.
     */
    static Criterion none() {
        return NONE;
    }

    /**
     * Creates a criterion that is met if an odd number of children pass.
     *
     * @return The criterion.
     */
    static Criterion odd() {
        return ODD;
    }

    /**
     * Creates a criterion that is met if an even number of children pass.
     *
     * @return The criterion.
     */
    static Criterion even() {
        return EVEN;
    }

    /**
     * Creates a criterion that is met if all of the children pass or all of
     * them fail.
     *
     * @return The criterion.
     */
    static Criterion unanimous() {
        return UNANIMOUS;
    }

    /**
     * Creates a criterion that is met if both children pass or both of them
     * fail.
     *
     * @return The criterion.
     */
    static Criterion equivalent() {
        return EQUIVALENT;
    }

    /**
     * Creates a criterion that is met unless the first child passes and the
     * second child fails.
     *
     * @return The criterion.
     */
    static Criterion implied() {
        return IMPLIED;
    }

    /**
     * Creates a criterion that is met if at least the supplied number of
     * children pass.
     *
     * @param count
     *         The minimum number of children that must pass.
     *
     * @return The criterion.
     */
    static Criterion atLeast(final int count) {
        return atLeast(
                count,
                "at least " + pass(count),
                count == 1 ? "none pass" : "fewer than " + pass(count)
        );
    }

    /**
     * Creates a criterion that is met if more than half of the children pass.
     *
     * @param total
     *         The number of children.
     *
     * @return The criterion.
     */
    static Criterion moreThanHalf(final int total) {
        return atLeast(total / 2 + 1, "more than half pass", "at most half pass");
    }

    private static Criterion atLeast(final int count, final String expected, final String negatedExpected) {
        return new Criterion(
                expected,
                negatedExpected,
                StopRule.atLeast(count),
                tally -> tally.trueCount() >= count
        );
    }

    /**
     * Creates a criterion that is met if at most the supplied number of
     * children pass.
     *
     * @param count
     *         The maximum number of children that may pass.
     *
     * @return The criterion.
     */
    static Criterion atMost(final int count) {
        return atMost(count, "at most " + pass(count), "more than " + count + " pass");
    }

    /**
     * Creates a criterion that is met if fewer than half of the children pass.
     *
     * @param total
     *         The number of children.
     *
     * @return The criterion.
     */
    static Criterion fewerThanHalf(final int total) {

        // With no children, rounding down gives -1, which is never met, since 0
        // is not fewer than half of 0
        final int count = Math.floorDiv(total - 1, 2);

        return atMost(count, "fewer than half pass", "at least half pass");
    }

    private static Criterion atMost(final int count, final String expected, final String negatedExpected) {
        return new Criterion(
                expected,
                negatedExpected,
                StopRule.atMost(count),
                tally -> tally.trueCount() <= count
        );
    }

    /**
     * Creates a criterion that is met if exactly the supplied number of
     * children pass.
     *
     * @param count
     *         The number of children that must pass.
     *
     * @return The criterion.
     */
    static Criterion exactly(final int count) {

        final String negatedExpected = switch (count) {
            case 0 -> "at least one passes";
            case 1 -> "none or more than 1 pass";
            default ->
                    "fewer than " + count + " or more than " + count + " pass";
        };

        return new Criterion(
                "exactly " + pass(count),
                negatedExpected,
                StopRule.exactly(count),
                tally -> tally.trueCount() == count
        );
    }

    /**
     * Creates a criterion that is met if the number of children that pass is
     * within the supplied range.
     *
     * @param minimum
     *         The minimum number of children that must pass (inclusive).
     * @param maximum
     *         The maximum number of children that may pass (inclusive).
     *
     * @return The criterion.
     */
    static Criterion between(final int minimum, final int maximum) {

        final String above = "more than " + maximum + " pass";
        final String negatedExpected = switch (minimum) {
            case 0 -> above;
            case 1 -> "none or " + above;
            default -> "fewer than " + minimum + " or " + above;
        };

        return new Criterion(
                "between " + minimum + " and " + maximum + " pass (inclusive)",
                negatedExpected,
                StopRule.between(minimum, maximum),
                tally -> tally.trueCount() >= minimum && tally.trueCount() <= maximum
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
    private static String pass(final int count) {
        return count + (count == 1 ? " passes" : " pass");
    }
}
