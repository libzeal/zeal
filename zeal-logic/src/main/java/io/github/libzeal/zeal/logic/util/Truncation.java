package io.github.libzeal.zeal.logic.util;

// TODO Review generated documentation
/**
 * A utility class containing the primitives used to mark text that has been
 * cut short, shared by the describers (which cut abnormally large values when
 * they are captured) and the formatters (which cut text to fit their layout).
 * This package is not exported, so these primitives are internal to zeal.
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

    // TODO Review generated documentation
    /**
     * Cuts the supplied text to its first {@code end} characters, without
     * splitting a surrogate pair (the two {@code char}s that represent a single
     * character, such as an emoji). If the last {@code char} kept would be the
     * first half of a surrogate pair, the text is cut one {@code char} earlier.
     * At least one {@code char} is always kept.
     *
     * @param text
     *         The text to cut.
     * @param end
     *         The number of {@code char}s to keep, if no surrogate pair would be
     *         split.
     *
     * @return The start of the supplied text, with {@code end} or
     * {@code end - 1} {@code char}s.
     */
    public static String cut(final String text, final int end) {

        if (end > 1 && Character.isHighSurrogate(text.charAt(end - 1))) {
            return text.substring(0, end - 1);
        }

        return text.substring(0, end);
    }

    // TODO Review generated documentation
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
