package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.format.text.layout.Colors;
import io.github.libzeal.zeal.logic.format.text.layout.Role;
import io.github.libzeal.zeal.logic.format.text.layout.Symbols.Pair;
import io.github.libzeal.zeal.logic.format.text.layout.Symbols;

// TODO Review generated documentation
/**
 * A theme that marks text using only symbols, so that it reads the same
 * anywhere, such as in a log file.
 *
 * @author Justin Albano
 */
final class PlainTheme implements Theme {

    static final Theme INSTANCE = new PlainTheme();

    private static final Pair REMOVED = new Pair("[-", "-]");
    private static final Pair ADDED = new Pair("{+", "+}");
    private static final Pair HEADING = new Pair("", ":");

    @Override
    public Symbols symbols() {
        return PlainTheme::around;
    }

    private static Pair around(final Role role) {
        return switch (role) {
            case REMOVED -> REMOVED;
            case ADDED -> ADDED;
            case HEADING -> HEADING;
            case LABEL, CAPTION, PASSED, FAILED, DECISIVE, UNRELATED, SYMBOL -> Pair.NONE;
        };
    }

    @Override
    public Colors colors() {
        return Colors.none();
    }
}
