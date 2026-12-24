package io.github.libzeal.zeal.logic.util;

/**
 * A utility class containing the primitives used to mark text that has been cut
 * short, shared by the describers and the formatters.
 *
 * @author Justin Albano
 */
public final class Truncation {

    /**
     * The marker that ends text that has been cut short.
     */
    public static final String ELLIPSIS = "...";

    private Truncation() {
    }

    /**
     * Cuts the supplied text to at most its first {@code end} {@code char}s,
     * without splitting a character (see {@link Cuts}). If the {@code char} at
     * the end belongs to the same character as the one before it, such as the
     * second half of a surrogate pair (an emoji) or a combining accent, the
     * text is cut before that whole character. For example, cutting
     * {@code "ab"} followed by an emoji at {@code 3} gives {@code "ab"}, rather
     * than {@code "ab"} followed by half of the emoji.
     *
     * @param text
     *         The text to cut.
     * @param end
     *         The most {@code char}s to keep. This argument represents the
     *         index where to cut the supplied text and is exclusive.
     *
     * @return The start of the supplied text, with at most {@code end}
     * {@code char}s, which is empty if the first character is longer than
     * {@code end}.
     */
    public static String cut(final String text, final int end) {

        return text.substring(0, Cuts.atOrBefore(text, 0, end));
    }

    /**
     * Creates a caption counting what was left out, without a label, such as
     * {@code (+6)}.
     *
     * @param count
     *         The number of items left out.
     *
     * @return The caption.
     */
    public static String caption(final long count) {
        return "(+" + count + ")";
    }

    /**
     * Creates a caption counting what was left out, with the supplied label,
     * such as {@code (+40 more)}.
     *
     * @param count
     *         The number of items left out.
     * @param label
     *         The label that follows the count.
     *
     * @return The caption.
     */
    public static String caption(final long count, final String label) {
        return "(+" + count + " " + label + ")";
    }

    /**
     * Creates a caption counting what was left out, with a singular or plural
     * label depending on the count, such as {@code (+1 character)} or
     * {@code (+240 characters)}.
     *
     * @param count
     *         The number of items left out.
     * @param singular
     *         The label used when the count is one.
     * @param plural
     *         The label used for any other count.
     *
     * @return The caption.
     */
    public static String caption(final long count, final String singular, final String plural) {
        return caption(count, count == 1 ? singular : plural);
    }
}
