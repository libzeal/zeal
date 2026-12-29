package io.github.libzeal.zeal.report.formatter.text.theme;

import io.github.libzeal.zeal.report.formatter.text.block.Blocks;

/**
 * The purpose of a piece of text. Blocks give their text roles, and the
 * {@link Symbols} and {@link Colors} of a theme decide how each role looks.
 * <p>
 * Text can have several roles. For example, the name of a root cause is
 * {@link #DECISIVE}, while its tag (i.e., {@code [F]}) is both {@link #FAILED}
 * and {@link #DECISIVE}. The roles are ordered: If two roles of the same text
 * conflict, such as two that both set its color, the role that is declared last
 * is used.
 *
 * @author Justin Albano
 */
public enum Role {

    /**
     * The title of a section.
     */
    HEADING,

    /**
     * The name of a value, such as {@code Expected}, and the divider after it.
     */
    LABEL,

    /**
     * A count of what was left out, such as {@code (+240 characters)}.
     */
    CAPTION,

    /**
     * The result of an evaluation that passed.
     */
    PASSED,

    /**
     * The result of an evaluation that failed.
     */
    FAILED,

    /**
     * A change in the expected value. This is common when a diff is included in
     * the output. In a diff, this represents text that the actual value does
     * not have.
     */
    REMOVED,

    /**
     * A change in the actual value. This is common when a diff is included in
     * the output. In a diff, this represents text that the expected value does
     * not have.
     */
    ADDED,

    /**
     * Text about the evaluation that decided the result, which is the root
     * cause of a failure.
     */
    DECISIVE,

    /**
     * Text about an evaluation that did not contribute to the result, such as
     * one that was skipped.
     */
    NONCONTRIBUTOR,

    /**
     * A symbol that was added around text (see {@link Symbols}). It also has
     * the roles of that text.
     */
    SYMBOL
}
