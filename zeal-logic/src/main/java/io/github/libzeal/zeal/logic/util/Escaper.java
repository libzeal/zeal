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

        final int length = text.length();
        int first = 0;

        while (first < length && !isEscaped(text.charAt(first))) {
            first++;
        }

        // Most text has nothing to escape, so it is returned as is
        if (first == length) {
            return text;
        }

        final StringBuilder escaped = new StringBuilder(length + 8).append(text, 0, first);

        for (int i = first; i < length; i++) {

            final char character = text.charAt(i);

            switch (character) {
                case '\r' -> escaped.append("\\r");
                case '\n' -> escaped.append("\\n");
                case '\t' -> escaped.append("\\t");
                default -> escaped.append(character);
            }
        }

        return escaped.toString();
    }

    private static boolean isEscaped(final char character) {
        return character == '\r' || character == '\n' || character == '\t';
    }
}
