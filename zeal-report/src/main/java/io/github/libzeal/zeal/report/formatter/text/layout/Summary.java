package io.github.libzeal.zeal.report.formatter.text.layout;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.evaluation.Cause;
import io.github.libzeal.zeal.logic.evaluation.Cause.Trace;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.report.describe.DescriptionText;
import io.github.libzeal.zeal.report.describe.Outcome;
import io.github.libzeal.zeal.report.formatter.text.block.Block;
import io.github.libzeal.zeal.report.formatter.text.block.Line;
import io.github.libzeal.zeal.report.formatter.text.block.Run;
import io.github.libzeal.zeal.report.formatter.text.theme.Role;

import java.util.List;

/**
 * Summarizes an evaluation on a single line. A passing evaluation is summarized
 * as passed, while a failing evaluation is summarized by its first root cause,
 * preceded by the number of root causes if there is more than one. The expected
 * and actual values of the root cause are included only if the whole line fits
 * within the width, so that they are never cut short.
 * <p>
 * For example:
 * <pre>{@code
 * 3 root causes; first: isEqualTo[2] failed: expected 2, actual 1
 * }</pre>
 * Or:
 * <pre>{@code
 * isEqualTo[Order[id=2, status=OPEN, customer=Customer[name=Carol White]]] failed
 * }</pre>
 * A name that does not fit within the width is cut at the end.
 *
 * @author Justin Albano
 */
public final class Summary {

    private static final String EXPECTED = ": expected ";
    private static final String ACTUAL = ", actual ";
    private static final Run SPACE = Run.text(" ");
    private static final Run PASSED = Run.text(Outcome.PASSED.text()).as(Role.PASSED, Role.DECISIVE);
    private static final Run FAILED = Run.text(Outcome.FAILED.text()).as(Role.FAILED, Role.DECISIVE);

    private Summary() {
    }

    /**
     * Creates a summary of the supplied evaluation.
     *
     * @param evaluation
     *         The evaluation.
     *
     * @return A single line that summarizes the supplied evaluation, naming its
     * first root cause if it failed.
     *
     * @throws NullPointerException
     *         The supplied evaluation is {@code null}.
     */
    public static Block of(final Evaluation evaluation) {

        if (evaluation.isTrue()) {
            return Line.of(name(evaluation.name()), SPACE, PASSED);
        }

        // A failed evaluation always has at least one trace
        final List<Cause.Trace> traces = evaluation.cause().traces();
        final Trace firstTrace = traces.getFirst();
        final RootCause firstRootCause = RootCause.of(firstTrace);

        return of(firstRootCause, traces.size());
    }

    /**
     * Creates a summary of a failed evaluation.
     *
     * @param firstRootCause
     *         The first root cause of the evaluation.
     * @param rootCauseCount
     *         The total number of root causes of the evaluation.
     *
     * @return A single line that summarizes the evaluation.
     */
    static Block of(final RootCause firstRootCause, final int rootCauseCount) {

        final Run prefix = Run.text(rootCauseCount > 1 ? rootCauseCount + " root causes; first: " : "");
        final Run rootCause = name(firstRootCause.expression());

        final Description expected = firstRootCause.expected();
        final Description actual = firstRootCause.actual();
        final DescribedPair texts = DescribedPair.of(expected, actual);

        final Run values = Run.text(EXPECTED + texts.expected() + ACTUAL + texts.actual());

        // The expected and actual values are only included if they fit whole,
        // since the root causes section shows them in full anyway
        return Line.of(prefix, rootCause, SPACE, FAILED, values)
                .orElse(Line.of(prefix, rootCause, SPACE, FAILED));
    }

    private static Run name(final Description name) {
        return Run.text(DescriptionText.of(name)).as(Role.DECISIVE);
    }
}
