package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.format.text.layout.Colors;
import io.github.libzeal.zeal.logic.format.text.layout.Role;
import io.github.libzeal.zeal.logic.format.text.layout.Symbols;
import io.github.libzeal.zeal.logic.format.text.layout.Symbols.Pair;

/**
 * A theme that marks text using only symbols, so that it reads the same
 * anywhere, such as in a log file.
 *
 * @param symbols
 *         The symbols.
 *
 * @author Justin Albano
 */
record PlainTheme(Symbols symbols) implements Theme {

    static final Theme DEFAULT = new PlainTheme(PlainTheme::around);

    private static final Pair REMOVED = new Pair("[-", "-]");
    private static final Pair ADDED = new Pair("{+", "+}");
    private static final Pair HEADING = new Pair("", ":");

    private static Pair around(final Role role) {
        return switch (role) {
            case REMOVED -> REMOVED;
            case ADDED -> ADDED;
            case HEADING -> HEADING;
            case LABEL, CAPTION, PASSED, FAILED, DECISIVE, NONCONTRIBUTOR,
                 SYMBOL -> Pair.NONE;
        };
    }

    @Override
    public Colors colors() {
        return Colors.none();
    }
}
