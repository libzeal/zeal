package io.github.libzeal.zeal.report.json;

final class JsonWriter {

    private final StringBuilder json = new StringBuilder();

    JsonWriter beginObject() {
        return begin('{');
    }

    JsonWriter endObject() {
        return end('}');
    }

    JsonWriter beginArray() {
        return begin('[');
    }

    JsonWriter endArray() {
        return end(']');
    }

    JsonWriter name(final String name) {

        appendQuoted(name);
        json.append(':');

        return this;
    }

    JsonWriter value(final String text) {

        appendQuoted(text);

        return this;
    }

    JsonWriter value(final long number) {

        separate();
        json.append(number);

        return this;
    }

    JsonWriter value(final boolean value) {

        separate();
        json.append(value);

        return this;
    }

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

    private void separate() {

        if (json.isEmpty()) {
            return;
        }

        // A string always ends with a quote, so its text is never mistaken for
        // one of these characters
        switch (json.charAt(json.length() - 1)) {
            case '{', '[', ':' -> { }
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
