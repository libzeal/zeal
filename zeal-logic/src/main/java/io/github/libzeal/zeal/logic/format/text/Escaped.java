package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.util.Escaper;

import static java.util.Objects.requireNonNull;

/**
 * Text that is known to be escaped, so that it can be shown as a line without
 * escaping it again (see {@link Lines#of(Escaped)}). Text becomes escaped in
 * one of three ways:
 * <ul>
 *     <li>
 *         It is escaped by {@link #of(String)}.
 *     </li>
 *     <li>
 *         It is joined from other escaped text (see
 *         {@link #join(Escaped...)}).
 *     </li>
 *     <li>
 *         It is laid out by this package from text that this package escaped,
 *         such as a piece of a wrapped line (see {@link #trusted(String)}).
 *     </li>
 * </ul>
 *
 * @author Justin Albano
 */
final class Escaped {

    private static final Escaped EMPTY = new Escaped("");

    private final String text;

    private Escaped(final String text) {
        this.text = text;
    }

    /**
     * Escapes the supplied text.
     *
     * @param text
     *         The text to escape.
     *
     * @return The escaped text.
     *
     * @throws NullPointerException
     *         The supplied text is {@code null}.
     */
    static Escaped of(final String text) {
        return new Escaped(Escaper.escape(text));
    }

    /**
     * Obtains empty escaped text.
     *
     * @return Empty escaped text.
     */
    static Escaped empty() {
        return EMPTY;
    }

    /**
     * Marks the supplied text as escaped without escaping it. This is only for
     * the layout code of this package, for text that it built from text that
     * was already escaped, such as a piece of a line that was wrapped, or the
     * lines of a {@link Lines} placed side by side. The text is checked when
     * assertions are enabled, as they are for every test.
     *
     * @param text
     *         The text, which must already be escaped.
     *
     * @return The escaped text.
     *
     * @throws NullPointerException
     *         The supplied text is {@code null}.
     */
    static Escaped trusted(final String text) {

        assert Escaper.escape(text).equals(text) : "Text is not escaped: " + text;

        return new Escaped(requireNonNull(text));
    }

    /**
     * Joins the supplied escaped texts, which stays escaped without escaping it
     * again.
     *
     * @param texts
     *         The escaped texts, in order.
     *
     * @return The joined text.
     */
    static Escaped join(final Escaped... texts) {

        final StringBuilder joined = new StringBuilder();

        for (final Escaped text : texts) {
            joined.append(text.text);
        }

        return new Escaped(joined.toString());
    }

    /**
     * Obtains the width of this text.
     *
     * @return The number of characters in this text.
     */
    int length() {
        return text.length();
    }

    @Override
    public boolean equals(final Object o) {
        return o instanceof final Escaped other && text.equals(other.text);
    }

    @Override
    public int hashCode() {
        return text.hashCode();
    }

    /**
     * Obtains the escaped text.
     *
     * @return The escaped text.
     */
    @Override
    public String toString() {
        return text;
    }
}
