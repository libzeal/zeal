package io.github.libzeal.zeal.report.formatter.text.theme;

import io.github.libzeal.zeal.report.formatter.text.block.Lines;

import java.util.Set;

/**
 * Colors that leave text as it is.
 * <p>
 * To color a line, it is split into the parts that have roles, each part is
 * colored, and the parts are put back together. Without colors, that work would
 * only recreate the same line, so {@link Lines#toText(Colors)} skips it and
 * uses the text of each line as it is.
 * <p>
 * To know when it can do so, it checks if the colors are this instance. This is
 * an enum, rather than a lambda in {@link Colors#none()}, because Java does not
 * guarantee that a lambda is the same instance each time it is evaluated.
 *
 * @author Justin Albano
 */
enum NoColors implements Colors {

    INSTANCE;

    @Override
    public String color(final Set<Role> roles, final String text) {
        return text;
    }
}
