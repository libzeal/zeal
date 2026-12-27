package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.evaluation.Cause;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.format.text.layout.Block;
import io.github.libzeal.zeal.logic.format.text.layout.Line;
import io.github.libzeal.zeal.logic.format.text.layout.Lines;
import io.github.libzeal.zeal.logic.format.text.layout.Role;
import io.github.libzeal.zeal.logic.format.text.layout.Run;
import io.github.libzeal.zeal.logic.format.text.layout.Symbols;
import org.jspecify.annotations.Nullable;

import java.util.List;

import static java.util.Objects.requireNonNull;

/**
 * A block that summarizes an evaluation on a single line. A passing evaluation
 * is summarized as passed, while a failing evaluation is summarized by its
 * first root cause, preceded by the number of root causes if there is more than
 * one. The expected and actual values of the root cause are included only if
 * the whole line fits within the width, so that they are never cut short.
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
public final class Summary implements Block {

    private static final String EXPECTED = ": expected ";
    private static final String ACTUAL = ", actual ";
    private static final Run SPACE = Run.text(" ");
    private static final Run PASSED = Run.text("passed").as(Role.PASSED, Role.DECISIVE);
    private static final Run FAILED = Run.text("failed").as(Role.FAILED, Role.DECISIVE);

    private final Description name;
    private final boolean passed;
    private final RootCauses.@Nullable RootCause firstRootCause;
    private final int rootCauseCount;

    /**
     * Creates a summary.
     *
     * @param name
     *         The name of the evaluation.
     * @param passed
     *         Flag denoting if the evaluation passed.
     * @param firstRootCause
     *         The first root cause of a failing evaluation, or {@code null} if
     *         the evaluation passed or has no root causes.
     * @param rootCauseCount
     *         The total number of root causes of the evaluation.
     *
     * @throws NullPointerException
     *         The supplied name is {@code null}.
     */
    Summary(
            final Description name,
            final boolean passed,
            final RootCauses.@Nullable RootCause firstRootCause,
            final int rootCauseCount
    ) {
        this.name = requireNonNull(name);
        this.passed = passed;
        this.firstRootCause = firstRootCause;
        this.rootCauseCount = rootCauseCount;
    }

    /**
     * Creates a summary of the supplied evaluation.
     *
     * @param evaluation
     *         The evaluation.
     *
     * @return A summary of the supplied evaluation, naming its first root cause
     * if it failed and has any.
     *
     * @throws NullPointerException
     *         The supplied evaluation is {@code null}.
     */
    public static Summary of(final Evaluation evaluation) {

        if (evaluation.isTrue()) {
            return new Summary(evaluation.name(), true, null, 0);
        }

        // A failed evaluation always has at least one trace
        final List<Cause.Trace> traces = evaluation.cause().traces();

        return new Summary(evaluation.name(), false, RootCauses.RootCause.of(traces.getFirst()), traces.size());
    }

    /**
     * {@inheritDoc}
     * <p>
     * The summary is always a single line, which fits within the supplied
     * width.
     */
    @Override
    public Lines render(final int width) {
        return line().render(width);
    }

    @Override
    public Block mark(final Symbols symbols) {
        return line().mark(symbols);
    }

    private Block line() {

        if (firstRootCause == null) {
            return Line.of(name(name), SPACE, passed ? PASSED : FAILED);
        }

        final Run prefix = Run.text(rootCauseCount > 1 ? rootCauseCount + " root causes; first: " : "");
        final Run rootCause = name(firstRootCause.expression());
        final DiffContext.Texts texts = DiffContext.texts(firstRootCause.expected(), firstRootCause.actual());
        final Run values = Run.text(EXPECTED + texts.expected() + ACTUAL + texts.actual());

        // The expected and actual values are only included if they fit whole,
        // since the root causes section shows them in full anyway
        return Line.of(prefix, rootCause, SPACE, FAILED, values)
                .orElse(Line.of(prefix, rootCause, SPACE, FAILED));
    }

    private static Run name(final Description name) {
        return Run.text(name.text()).as(Role.DECISIVE);
    }
}
