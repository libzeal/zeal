package io.github.libzeal.zeal.logic.format.text.layout;

import java.util.Set;

// TODO Review generated documentation
/**
 * Colors that leave text as it is. It is a separate type so that lines without
 * color can be joined without splitting them by role.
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
