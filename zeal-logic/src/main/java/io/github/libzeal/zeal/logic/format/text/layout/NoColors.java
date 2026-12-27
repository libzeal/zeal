package io.github.libzeal.zeal.logic.format.text.layout;

import java.util.Set;

enum NoColors implements Colors {

    INSTANCE;

    @Override
    public String color(final Set<Role> roles, final String text) {
        return text;
    }
}
