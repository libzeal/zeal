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
     * Cuts the supplied text to its first {@code end} characters, without
     * splitting a surrogate pair (the two {@code char}s that represent a single
     * character, such as an emoji). If the last {@code char} kept would be the
     * first half of a surrogate pair, the text is cut one {@code char} earlier
     * (the entire surrogate pair is cut). At least one {@code char} is always
     * kept.
     *
     * @param text
     *         The text to cut.
     * @param end
     *         The number of {@code char}s to keep, if no surrogate pair would
     *         be split. This argument represents the index where to cut the
     *         supplied text and is exclusive.
     *
     * @return The start of the supplied text, with {@code end} or
     * {@code end - 1} {@code char}s.
     */
    public static String cut(final String text, final int end) {

        final char lastCharacter = text.charAt(end - 1);

        if (end > 1 && Character.isHighSurrogate(lastCharacter)) {
            return text.substring(0, end - 1);
        }

        return text.substring(0, end);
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
