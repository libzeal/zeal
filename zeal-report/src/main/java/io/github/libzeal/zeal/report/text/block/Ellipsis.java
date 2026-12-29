package io.github.libzeal.zeal.report.text.block;

import io.github.libzeal.zeal.report.notation.Notation;

// TODO Review generated documentation
/**
 * A utility class for the ellipsis that ends text that is cut because it does
 * not fit.
 *
 * @author Justin Albano
 */
final class Ellipsis {

    private Ellipsis() {
    }

    // TODO Review generated documentation
    /**
     * Obtains the start of text that is too long, which leaves room for an
     * ellipsis after it. The spaces before the ellipsis are dropped. For
     * example, the start of {@code Frodo Baggins} that is kept in a width of 9
     * is {@code Frodo}.
     *
     * @param escaped
     *         The escaped text.
     * @param width
     *         The width of the text and the ellipsis together.
     *
     * @return The start of the text, which is empty if nothing fits before the
     * ellipsis.
     */
    static String keptBefore(final String escaped, final int width) {
        return TextBreaks.cut(escaped, width - Notation.ellipsis().length()).stripTrailing();
    }
}
