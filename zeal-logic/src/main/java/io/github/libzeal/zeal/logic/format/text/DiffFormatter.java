package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.describe.Description.Diff;

import java.util.List;

/**
 * Formats the expected and actual descriptions of a diff together, so that the
 * reader can see where they differ.
 *
 * @author Justin Albano
 * @see Diff#between(String, String)
 */
interface DiffFormatter {

    /**
     * Formats the supplied pair of diffs as lines, whose types denote their
     * roles, so that the caller can add the field labels (such as
     * {@code Expected}) in front of them.
     *
     * @param expected
     *         The diff of the expected string.
     * @param actual
     *         The diffs of the actual string.
     * @param maximumWidth
     *         The maximum width of each line.
     * @param maximumLines
     *         The maximum number of lines for each string. Guidelines and
     *         captions are not counted.
     *
     * @return The formatted lines.
     *
     * @throws NullPointerException
     *         Either of the supplied diffs is {@code null}.
     * @throws IllegalArgumentException
     *         The supplied descriptions are not a pair (see
     *         {@link Diff#isPair(Diff, Diff)}).
     */
    List<DiffLine> format(
            Diff expected,
            Diff actual,
            int maximumWidth,
            int maximumLines
    );
}
