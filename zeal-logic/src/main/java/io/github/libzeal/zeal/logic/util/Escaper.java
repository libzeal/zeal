package io.github.libzeal.zeal.logic.util;

/**
 * Escapes control characters in text, so that the text stays on a single line
 * when it is shown.
 *
 * @author Justin Albano
 */
public final class Escaper {

    private Escaper() {
    }

    /**
     * Escapes the carriage returns, newlines, and tabs in the supplied text
     * (e.g., a newline becomes {@code \n}), so that the text stays on a single
     * line. Escaping is idempotent: escaping text that is already escaped
     * leaves it unchanged.
     *
     * @param text
     *         The text to escape.
     *
     * @return The escaped text.
     */
    public static String escape(final String text) {
        return text.replace("\r", "\\r")
                .replace("\n", "\\n")
                .replace("\t", "\\t");
    }
}
