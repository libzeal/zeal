package io.github.libzeal.zeal.logic.format.text;

// TODO Review generated documentation
/**
 * The limits that keep the output of the
 * {@link DetailedTextEvaluationFormatter} readable. The limits only take effect
 * for very large or abnormally long content, so that typical output is shown
 * in full. Every limit follows the same rules:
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
final class TextLimits {

    // ---- Every line ---------------------------------------------------------

    static final int MAX_LINE_WIDTH = 120;

    // ---- Root causes --------------------------------------------------------

    static final int MAX_LISTED_ROOT_CAUSES = 9;
    static final int VALUE_COLUMN_WIDTH = 100;
    static final int MAX_VALUE_LINES = 5;
    static final int MAX_TRACE_NAMES = 10;
    static final int CAUSE_TRACE_ENDS = 2;

    // ---- Evaluation tree ----------------------------------------------------

    static final int MAX_TREE_CHILDREN = 10;
    static final int MAX_TREE_LINES = 200;
    static final int MAX_INDENT_DEPTH = 10;
    static final int MIN_TREE_NAME_WIDTH = 10;

    private TextLimits() {
    }
}
