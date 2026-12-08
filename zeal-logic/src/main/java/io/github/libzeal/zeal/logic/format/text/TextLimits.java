package io.github.libzeal.zeal.logic.format.text;

/**
 * The limits that keep the output of the
 * {@link DetailedTextEvaluationFormatter} readable. The limits only take effect
 * for very large or abnormally long content, so that typical output is shown in
 * full.
 *
 * @author Justin Albano
 */
final class TextLimits {

    // ---- Every line ---------------------------------------------------------

    static final int MAX_LINE_WIDTH = 120;

    private TextLimits() {
    }

    static final class RootCauses {

        static final int MAX_LISTED = 9;
        static final int VALUE_COLUMN_WIDTH = 100;
        static final int MAX_VALUE_LINES = 5;
        static final int MAX_TRACE_NAMES = 10;
        static final int CAUSE_TRACE_ENDS = 2;

        private RootCauses() {
        }

    }

    // ---- Evaluation tree ----------------------------------------------------

    static final class EvaluationTrees {

        static final int MAX_CHILDREN = 10;
        static final int MAX_LINES = 200;
        static final int MAX_INDENT_DEPTH = 10;
        static final int MIN_NAME_WIDTH = 10;

        private EvaluationTrees() {
        }
    }
}
