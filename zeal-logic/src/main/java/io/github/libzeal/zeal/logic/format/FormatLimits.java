package io.github.libzeal.zeal.logic.format;

/**
 * A collection of limits on various text-based formatting of an evaluation.
 * <p>
 * The limits that keep formatted output readable. Every limit follows the same
 * rules:
 * <ol>
 *     <li>No line is longer than MAX_LINE_WIDTH characters. Anything cut short
 *     ends with {@code ...}.</li>
 *     <li>Every part of the output has a size limit. When it is reached, the
 *     rest is replaced by a count, such as "(+40 more)".</li>
 *     <li>Root causes, and the path to them, are never hidden.</li>
 *     <li>Each value stays on one line of text. Newlines and tabs are shown as
 *     \n and \t, and long values wrap rather than break.</li>
 * </ol>
 *
 * @author Justin Albano
 */
final class FormatLimits {

    // ---- Every line ---------------------------------------------------------

    static final int MAX_LINE_WIDTH = 120;

    // ---- Values -------------------------------------------------------------

    static final int MAX_STRINGIFIED_LENGTH = 10_000;
    static final int MAX_ABBREVIATED_LENGTH = 50;
    static final int MAX_ABBREVIATED_ELEMENTS = 10;

    // ---- Summary ------------------------------------------------------------

    static final int MAX_SUMMARY_NAME_WIDTH = 40;
    static final int MIN_SUMMARY_VALUE_WIDTH = 10;

    // ---- Root causes --------------------------------------------------------

    static final int MAX_LISTED_ROOT_CAUSES = 9;
    static final int VALUE_COLUMN_WIDTH = 100;
    static final int MAX_VALUE_LINES = 5;
    static final int CAUSE_TRACE_ENDS = 2;
    static final int MIN_TRACE_NAME_WIDTH = 10;

    // ---- Evaluation tree ----------------------------------------------------

    static final int MAX_TREE_CHILDREN = 10;
    static final int MAX_TREE_LINES = 200;
    static final int MAX_INDENT_DEPTH = 10;
    static final int MIN_TREE_NAME_WIDTH = 10;

    private FormatLimits() {
    }
}
