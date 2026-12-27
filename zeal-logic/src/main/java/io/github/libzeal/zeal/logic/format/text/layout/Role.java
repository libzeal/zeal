package io.github.libzeal.zeal.logic.format.text.layout;

// TODO Review generated documentation
/**
 * What a piece of text is for. Blocks give their text roles, and the
 * {@link Symbols} and {@link Colors} of a theme decide how each role looks.
 * <p>
 * Text can have several roles. For example, the name of a root cause is
 * {@link #DECISIVE}, while its tag is both {@link #FAILED} and
 * {@link #DECISIVE}. The roles are ordered: If two roles of the same text
 * conflict, such as two that both set its color, the role that is declared
 * later is used.
 *
 * @author Justin Albano
 */
public enum Role {

    // TODO Review generated documentation
    /**
     * The title of a section.
     */
    HEADING,

    // TODO Review generated documentation
    /**
     * The name of a value, such as {@code Expected}, and the divider after it.
     */
    LABEL,

    // TODO Review generated documentation
    /**
     * A count of what was left out, such as {@code (+240 characters)}.
     */
    CAPTION,

    // TODO Review generated documentation
    /**
     * The result of an evaluation that passed.
     */
    PASSED,

    // TODO Review generated documentation
    /**
     * The result of an evaluation that failed.
     */
    FAILED,

    // TODO Review generated documentation
    /**
     * A change in the expected value: text that the actual value does not have.
     */
    REMOVED,

    // TODO Review generated documentation
    /**
     * A change in the actual value: text that the expected value does not have.
     */
    ADDED,

    // TODO Review generated documentation
    /**
     * Text about the evaluation that decided the result, which is the root
     * cause of a failure.
     */
    DECISIVE,

    // TODO Review generated documentation
    /**
     * Text about an evaluation that did not contribute to the result, such as
     * one that was skipped.
     */
    UNRELATED,

    // TODO Review generated documentation
    /**
     * A symbol that was added around text (see {@link Symbols}). It also has
     * the roles of that text.
     */
    SYMBOL
}
