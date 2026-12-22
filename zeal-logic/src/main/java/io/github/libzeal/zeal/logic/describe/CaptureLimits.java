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
     * The maximum number of elements described inline (such as in names and
     * hints) for each array or collection. The remaining elements are counted,
     * such as {@code (+40 more)}.
     */
    static final int MAX_ELEMENTS = 25;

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
         * The number of unchanged characters kept on each side of a change in a
         * {@link Description.Diff}. Longer unchanged stretches are left out,
         * and the number of characters left out is recorded.
         */
        static final int CONTEXT = 20;

        /**
         * The smallest number of unchanged characters that is left out of a
         * {@link Description.Diff}. An unchanged stretch is cut to the
         * {@value #CONTEXT} characters next to each change only if at least
         * {@value} characters would be left out; otherwise, it is kept in full,
         * since an ellipsis would save almost nothing.
         * <p>
         * For example, an unchanged start of 26 characters would leave out only
         * 6, so it is kept:
         * <pre>
         * Expected: The quick brown fox jumps far
         *                                     ^^^
         * Actual:   The quick brown fox jumps low
         *                                     ^^^
         * </pre>
         * An unchanged start of 44 characters leaves out 24, so only its last
         * {@value #CONTEXT} characters are kept:
         * <pre>
         * Expected: ...s over the lazy dog far
         *                                  ^^^
         * Actual:   ...s over the lazy dog low
         *                                  ^^^
         * </pre>
         */
        static final int MIN_OMITTED = 10;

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
