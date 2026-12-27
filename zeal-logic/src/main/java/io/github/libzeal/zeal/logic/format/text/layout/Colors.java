package io.github.libzeal.zeal.logic.format.text.layout;

import java.util.Set;

@FunctionalInterface
public interface Colors {

    String color(Set<Role> roles, String text);

    static Colors none() {
        return NoColors.INSTANCE;
    }
}
