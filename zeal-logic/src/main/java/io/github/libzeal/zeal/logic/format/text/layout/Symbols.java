package io.github.libzeal.zeal.logic.format.text.layout;

import static java.util.Objects.requireNonNull;

@FunctionalInterface
public interface Symbols {

    Pair around(Role role);

    static Symbols none() {
        return role -> Pair.NONE;
    }

    record Pair(String opening, String closing) {

        public static final Pair NONE = new Pair("", "");

        public Pair {
            requireNonNull(opening);
            requireNonNull(closing);
        }
    }
}
