package io.github.libzeal.zeal.report.util;

/**
 * A utility class containing the text that shows that something was left out.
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
