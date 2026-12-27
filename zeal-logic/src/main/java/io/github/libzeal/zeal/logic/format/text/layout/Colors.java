package io.github.libzeal.zeal.logic.format.text.layout;

import java.util.Set;

// TODO Review generated documentation
/**
 * The colors of text, chosen by its {@link Role roles}. Colors are added after
 * the text is fitted to its width, so they must not change what is shown.
 *
 * @author Justin Albano
 */
@FunctionalInterface
public interface Colors {

    // TODO Review generated documentation
    /**
     * Colors a piece of text, which is always on a single line.
     *
     * @param roles
     *         The roles of the text, in the order that they are declared. Text
     *         without any roles is never colored.
     * @param text
     *         The text.
     *
     * @return The text, including any color codes.
     */
    String color(Set<Role> roles, String text);

    // TODO Review generated documentation
    /**
     * Obtains colors that leave text as it is.
     *
     * @return The colors.
     */
    static Colors none() {
        return NoColors.INSTANCE;
    }
}
