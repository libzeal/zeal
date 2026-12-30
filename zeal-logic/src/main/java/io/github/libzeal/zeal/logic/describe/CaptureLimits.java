package io.github.libzeal.zeal.logic.describe;

/**
 * The limits on how much of a value is captured when it is described. These
 * limits only protect against abnormally long values, such as values with
 * enormous string representations or arrays that contain themselves, so they
 * are generous: typical values are always captured in full. How much of a
 * captured value is shown is decided separately, by each evaluation formatter.
 *
 * @author Justin Albano
 */
final class CaptureLimits {

    /**
     * The maximum length of a described value. Longer values are cut, ending
     * with an ellipsis.
     */
    static final int MAX_LENGTH = 10_000;

    /**
     * The maximum number of elements described for each array, collection, or
     * map in a summary, such as in a name (see {@link ConditionName}). The remaining
     * elements are counted, such as {@code (+40 more)}.
     */
    static final int MAX_SUMMARY_ELEMENTS = 25;

    /**
     * The maximum number of elements (or entries) described for each sequence
     * described if their text reaches the maximum length first. The remaining
     * elements are counted, such as {@code (+40 more)}.
     */
    static final int MAX_SEQUENCE_ELEMENTS = 1_000;

    /**
     * The maximum depth of nested arrays that are described element by element.
     * Arrays nested more deeply are described using their own string
     * representations.
     */
    static final int MAX_DEPTH = 3;

    /**
     * The limits on how much of a {@link Description.Diff} is captured.
     */
    static final class Diff {

        /**
         * The maximum number of character insertions and deletions that a
         * {@link Description.Diff} tracks individually. Values that differ by
         * more are marked as a single change, since that many scattered changes
         * cannot be easily read.
         */
        static final int MAX_EDITS = 1_000;

        /**
         * The maximum number of character comparisons made when finding the
         * differences between two values. Values whose differences take more
         * comparisons to find are marked as a single change, so that the time
         * taken stays small even for very long values whose characters repeat
         * (such as {@code abcabcabc...}), where many alignments match for long
         * stretches.
         */
        static final int MAX_COMPARISONS = 20_000_000;

        private Diff() {
        }
    }

    private CaptureLimits() {
    }
}
