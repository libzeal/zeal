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

        final int safeEnd = Cuts.of(text).atOrBefore(0, end);

        return text.substring(0, safeEnd);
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
    public static String caption(final int count, final String label) {
        return "(+" + count + " " + label + ")";
    }
}
