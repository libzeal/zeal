package io.github.libzeal.zeal.report.json;

/**
 * Writes JSON on a single line. This class only handles the syntax: it adds the
 * commas and escapes text, but it does not check that each part is written in a
 * valid place. For example:
 * <pre>{@code
 * new JsonWriter()
 *         .beginObject()
 *         .name("bearers").beginArray().value("Frodo").value("Sam").endArray()
 *         .endObject();
 * }</pre>
 * This creates:
 * <pre>{@code
 * {"bearers":["Frodo","Sam"]}
 * }</pre>
 *
 * @author Justin Albano
 */
final class JsonWriter {

    private final StringBuilder json = new StringBuilder();

    /**
     * Starts an object.
     *
     * @return This writer.
     */
    JsonWriter beginObject() {
        return begin('{');
    }

    /**
     * Ends the current object.
     *
     * @return This writer.
     */
    JsonWriter endObject() {
        return end('}');
    }

    /**
     * Starts an array.
     *
     * @return This writer.
     */
    JsonWriter beginArray() {
        return begin('[');
    }

    /**
     * Ends the current array.
     *
     * @return This writer.
     */
    JsonWriter endArray() {
        return end(']');
    }

    /**
     * Writes the name of the next value of an object.
     *
     * @param name
     *         The name.
     *
     * @return This writer.
     */
    JsonWriter name(final String name) {

        appendQuoted(name);
        json.append(':');

        return this;
    }

    /**
     * Writes a string.
     *
     * @param text
     *         The text of the string, which is escaped.
     *
     * @return This writer.
     */
    JsonWriter value(final String text) {

        appendQuoted(text);

        return this;
    }

    /**
     * Writes a number.
     *
     * @param number
     *         The number.
     *
     * @return This writer.
     */
    JsonWriter value(final long number) {

        separate();
        json.append(number);

        return this;
    }

    /**
     * Writes true or false.
     *
     * @param value
     *         The value.
     *
     * @return This writer.
     */
    JsonWriter value(final boolean value) {

        separate();
        json.append(value);

        return this;
    }

    /**
     * Writes {@code null}.
     *
     * @return This writer.
     */
    JsonWriter nullValue() {

        separate();
        json.append("null");

        return this;
    }

    private JsonWriter begin(final char bracket) {

        separate();
        json.append(bracket);

        return this;
    }

    private JsonWriter end(final char bracket) {

        json.append(bracket);

        return this;
    }

    /**
     * Adds a comma, unless the next part is the first one in its object or
     * array or is the value of a name.
     */
    private void separate() {

        if (json.isEmpty()) {
            return;
        }

        // A string always ends with a quote, so its text is never mistaken for
        // one of these characters
        switch (json.charAt(json.length() - 1)) {
            case '{', '[', ':' -> {
            }
            default -> json.append(',');
        }
    }

    private void appendQuoted(final String text) {

        separate();
        json.append('"');

        for (int i = 0; i < text.length(); i++) {

            final char character = text.charAt(i);

            if (Character.isHighSurrogate(character)
                    && i + 1 < text.length()
                    && Character.isLowSurrogate(text.charAt(i + 1))) {
                json.append(character).append(text.charAt(i + 1));
                i++;
            }
            else {
                appendEscaped(character);
            }
        }

        json.append('"');
    }

    private void appendEscaped(final char character) {
        switch (character) {
            case '"' -> json.append("\\\"");
            case '\\' -> json.append("\\\\");
            case '\n' -> json.append("\\n");
            case '\r' -> json.append("\\r");
            case '\t' -> json.append("\\t");
            default -> {
                if (isEscaped(character)) {
                    json.append(String.format("\\u%04x", (int) character));
                }
                else {
                    json.append(character);
                }
            }
        }
    }

    private static boolean isEscaped(final char character) {

        // JSON only requires the first 32 characters to be escaped. The others
        // would end the line, control a terminal, or be lost when the text is
        // encoded (a surrogate without its other half).
        return Character.isISOControl(character)
                || character == '\u2028'
                || character == '\u2029'
                || Character.isSurrogate(character);
    }

    @Override
    public String toString() {
        return json.toString();
    }
}
