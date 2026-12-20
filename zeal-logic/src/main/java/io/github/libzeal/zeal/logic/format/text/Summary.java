package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import org.jspecify.annotations.Nullable;

import java.util.List;

import static java.util.Objects.requireNonNull;

/**
 * A section that summarizes an evaluation on a single line. A passing
 * evaluation is summarized as passed, while a failing evaluation is summarized
 * by its first root cause, preceded by the number of root causes if there is
 * more than one. The expected and actual values of the root cause are included
 * only if the whole line fits within the maximum line width, so that they are
 * never cut short.
 * <p>
 * For example:
 * <pre>{@code
 * 3 root causes; first: isEqualTo[2] failed: expected 2, actual 1
 * }</pre>
 * Or:
 * <pre>{@code
 * isEqualTo[Order[id=2, status=OPEN, customer=Customer[name=Carol White]]] failed
 * }</pre>
 * A name that does not fit within the maximum line width is cut at the end.
 *
 * @param name
 *         The name of the evaluation.
 * @param passed
 *         Flag denoting if the evaluation passed.
 * @param firstRootCause
 *         The first root cause of a failing evaluation, or {@code null} if the
 *         evaluation passed or has no root causes.
 * @param rootCauseCount
 *         The total number of root causes of the evaluation.
 * @param maxLineWidth
 *         The maximum width of the summary line.
 *
 * @author Justin Albano
 */
record Summary(
        String name,
        boolean passed,
        RootCauses.@Nullable RootCause firstRootCause,
        int rootCauseCount,
        int maxLineWidth
) implements TextSection {

    private static final String EXPECTED = ": expected ";
    private static final String ACTUAL = ", actual ";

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
     * @param maxLineWidth
     *         The maximum width of the summary line.
     *
     * @throws NullPointerException
     *         The supplied name is {@code null}.
     */
    Summary {
        requireNonNull(name);
    }

    /**
     * Creates a summary of a passing evaluation.
     *
     * @param evaluation
     *         The passing evaluation.
     * @param configuration
     *         The configuration of the output.
     *
     * @return A summary stating that the supplied evaluation passed.
     */
    static Summary passed(final Evaluation evaluation, final TextConfiguration configuration) {
        return new Summary(evaluation.name(), true, null, 0, configuration.maximumLineWidth());
    }

    /**
     * Creates a summary of a failing evaluation, based on its root causes. The
     * root causes are supplied, rather than computed from the evaluation, so
     * that the same root causes can be shared with the root causes section.
     *
     * @param evaluation
     *         The failing evaluation.
     * @param rootCauses
     *         The root causes of the failing evaluation.
     * @param configuration
     *         The configuration of the output.
     *
     * @return A summary of the failing evaluation, naming its first root cause
     * if it has any.
     */
    static Summary failed(
            final Evaluation evaluation,
            final RootCauses rootCauses,
            final TextConfiguration configuration
    ) {

        final int maxLineWidth = configuration.maximumLineWidth();

        if (rootCauses.listed().isEmpty()) {
            return new Summary(evaluation.name(), false, null, 0, maxLineWidth);
        }

        return new Summary(
                evaluation.name(), false, rootCauses.listed().getFirst(), rootCauses.total(), maxLineWidth
        );
    }

    /**
     * {@inheritDoc}
     * <p>
     * The summary is always a single line, which fits within the maximum line
     * width.
     */
    @Override
    public List<String> lines() {
        return List.of(line());
    }

    private String line() {

        if (passed) {
            return TextLayout.fit(name + " passed", maxLineWidth);
        }
        else if (firstRootCause == null) {
            return TextLayout.fit(name + " failed", maxLineWidth);
        }

        final String prefix = rootCauseCount > 1 ? rootCauseCount + " root causes; first: " : "";
        final String failed = prefix + firstRootCause.expression() + " failed";
        final String withValues = failed +
                EXPECTED + firstRootCause.expected().text() +
                ACTUAL + firstRootCause.actual().text();

        // The expected and actual values are only included if they fit whole,
        // since the root causes section shows them in full anyway
        final String line = TextLayout.escape(withValues).length() <= maxLineWidth ?
                withValues :
                failed;

        return TextLayout.fit(line, maxLineWidth);
    }
}
