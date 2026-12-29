package io.github.libzeal.zeal.report.formatter.text.layout;

import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.report.FailedAssertion;
import io.github.libzeal.zeal.report.formatter.text.block.Block;

/**
 * Decides what a text report contains and how it is arranged. A layout creates
 * a {@link Block} and gives the parts of its text roles. It does not decide how
 * wide the report is or how it looks. For example, this layout only shows the
 * result of an evaluation:
 * <pre>{@code
 * final class ResultLayout implements Layout {
 *
 *     @Override
 *     public Block arrange(Evaluation evaluation) {
 *         return Line.of(evaluation.isTrue() ? "You may pass" : "You shall not pass");
 *     }
 *
 *     @Override
 *     public Block arrangeFailure(FailedAssertion failure) {
 *         return Blocks.stacked()
 *                 .add(Line.of(failure.message().orElse("No message")))
 *                 .add(arrange(failure.evaluation()));
 *     }
 * }
 * }</pre>
 *
 * @author Justin Albano
 */
public interface Layout {

    /**
     * Arranges the report of an evaluation.
     *
     * @param evaluation
     *         The evaluation.
     *
     * @return A block that contains the whole report.
     */
    Block arrange(Evaluation evaluation);

    /**
     * Arranges the report of a failed assertion, which is used as the whole
     * message of the exception.
     *
     * @param failure
     *         The failed assertion.
     *
     * @return A block that contains the whole report.
     */
    Block arrangeFailure(FailedAssertion failure);
}
