package io.github.libzeal.zeal.logic.format;

import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import org.jspecify.annotations.Nullable;

import java.util.List;

import static java.util.Objects.requireNonNull;

/**
 * A section that summarizes an evaluation on a single line. A passing
 * evaluation is summarized as passed, while a failing evaluation is summarized
 * by its first root cause (with its expected and actual values), preceded by
 * the number of root causes if there is more than one. For example:
 * <pre>{@code
 * 3 root causes; first: isEqualTo[2] failed: expected 2, actual 1
 * }</pre>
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
 *
 * @author Justin Albano
 */
record Summary(
        String name,
        boolean passed,
        @Nullable RootCause firstRootCause,
        int rootCauseCount
) implements Section {

    private static final String FAILED_EXPECTED = " failed: expected ";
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
     *
     * @return A summary stating that the supplied evaluation passed.
     */
    static Summary passed(final Evaluation evaluation) {
        return new Summary(evaluation.name(), true, null, 0);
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
     *
     * @return A summary of the failing evaluation, naming its first root cause
     * if it has any.
     */
    static Summary failed(final Evaluation evaluation, final RootCauses rootCauses) {

        if (rootCauses.listed().isEmpty()) {
            return new Summary(evaluation.name(), false, null, 0);
        }

        return new Summary(evaluation.name(), false, rootCauses.listed().getFirst(), rootCauses.total());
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
            return TextLayout.fit(name + " passed", FormatLimits.MAX_LINE_WIDTH);
        }
        else if (firstRootCause == null) {
            return TextLayout.fit(name + " failed", FormatLimits.MAX_LINE_WIDTH);
        }

        final String prefix = rootCauseCount > 1 ? rootCauseCount + " root causes; first: " : "";
        final String rootCauseName = TextLayout.fit(firstRootCause.expression(), FormatLimits.MAX_SUMMARY_NAME_WIDTH);

        // The expected and actual values share the width left over after the
        // rest of the line, so that the whole summary fits on one line
        final int remaining = FormatLimits.MAX_LINE_WIDTH - prefix.length() - rootCauseName.length() -
                FAILED_EXPECTED.length() - ACTUAL.length();
        final int valueWidth = Math.max(FormatLimits.MIN_SUMMARY_VALUE_WIDTH, remaining / 2);

        final String line = prefix + rootCauseName +
                FAILED_EXPECTED + TextLayout.fitValue(firstRootCause.expected(), valueWidth) +
                ACTUAL + TextLayout.fitValue(firstRootCause.actual(), valueWidth);

        return TextLayout.fit(line, FormatLimits.MAX_LINE_WIDTH);
    }
}
