package io.github.libzeal.zeal.logic.evaluation;

import io.github.libzeal.zeal.logic.describe.Description;

import java.util.Optional;

/**
 * The rationale for why an {@link Evaluation} evaluated to the result that it
 * did. A rationale is made up of at least three parts:
 * <ol>
 *     <li><strong>Expected Value</strong>: The value that the expression should
 *      have evaluated to</li>
 *     <li><strong>Actual Value</strong>: The value that the expression actually
 *      evaluated to</li>
 *     <li><strong>Hint</strong>: An optional hint that provides additional
 *      information about why the actual value does not match the expected value
 *      or what can be done to ensure that the two values match in future
 *      evaluations</li>
 * </ol>
 * <p>
 * Hints are provided for evaluations that fail for a common reason or are very
 * particular about the expected value.
 * <p>
 * Rationales also handle negations. A <strong>negation</strong> occurs when an
 * evaluation is wrapped in a compound evaluation that negates the result of an
 * evaluation (such as NOT, NOR, and NAND). Negations can also be canceled out
 * if an evaluation is wrapped by an even number of negations (such as
 * {@code NOT(NOT(evaluation))}). The {@link #negatedExpected()} and
 * {@link #negatedHint()} methods are available to provide fine-grained control
 * over the expected value and hint, respectively, when the evaluation is
 * negated.
 *
 * @author Justin Albano
 */
public interface Rationale {

    /**
     * Obtains a description of the expected value for the evaluation.
     *
     * @return A description of the expected value for the evaluation.
     */
    Description expected();

    /**
     * Obtains a description of the expected value for the evaluation when the
     * evaluation is negated, such as when it is wrapped by a NOT, NOR, or NAND
     * expression.
     * <p>
     * By default, the text of the expected value is wrapped as
     * {@code not[expected]}, keeping the number of characters left out of the
     * expected value (if any). A sequence, map, or diff is wrapped using its
     * plain-text form.
     *
     * @return A description of the expected value for the evaluation when the
     * evaluation is negated.
     */
    default Description negatedExpected() {
        return switch (expected()) {
            case Description.Text(final String captured, final int omitted) ->
                    new Description.Text("not[" + captured + "]", omitted);
            case Description.Sequence sequence -> Description.Text.of("not[" + sequence.text() + "]");
            case Description.Map map -> Description.Text.of("not[" + map.text() + "]");
            case Description.Diff diff -> Description.Text.of("not[" + diff.text() + "]");
        };
    }

    /**
     * Obtains a description of the actual value for the evaluation.
     *
     * @return A description of the actual value for the evaluation.
     */
    Description actual();

    /**
     * Obtains the optional hint for the evaluation, which explains the result
     * of the evaluation: why it failed if it failed, or why it passed if it
     * passed.
     *
     * @return An {@link Optional} populated with the hint if a hint is
     * available; an empty {@link Optional} otherwise.
     */
    Optional<String> hint();

    /**
     * Obtains the optional hint for the evaluation when the evaluation is
     * negated, such as when it is wrapped by a NOT, NOR, or NAND expression.
     * This hint explains the result of the negation: why the negation failed if
     * this evaluation passed, or why the negation passed if this evaluation
     * failed.
     * <p>
     * By default, there is no negated hint.
     *
     * @return An {@link Optional} populated with the negated hint if a hint is
     * available; an empty {@link Optional} otherwise.
     */
    default Optional<String> negatedHint() {
        return Optional.empty();
    }
}
