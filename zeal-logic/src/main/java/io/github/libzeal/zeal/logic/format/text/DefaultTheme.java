package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.format.text.layout.Colors;
import io.github.libzeal.zeal.logic.format.text.layout.Palette;
import io.github.libzeal.zeal.logic.format.text.layout.Role;
import io.github.libzeal.zeal.logic.format.text.layout.Symbols;
import io.github.libzeal.zeal.logic.format.text.layout.Symbols.Pair;

/**
 * The default theme. Without color, text is marked using only symbols, so that
 * it reads the same anywhere, such as in a log file. With color, text is marked
 * using only the colors of the default {@link Palette}.
 *
 * @author Justin Albano
 */
final class DefaultTheme implements Theme {

    static final Theme INSTANCE = new DefaultTheme();

    private static final Pair REMOVED = new Pair("[-", "-]");
    private static final Pair ADDED = new Pair("{+", "+}");
    private static final Pair HEADING = new Pair("", ":");

    @Override
    public Symbols plainSymbols() {
        return DefaultTheme::plainSymbolsOf;
    }

    @Override
    public Symbols colorSymbols() {
        return Symbols.none();
    }

    @Override
    public Colors colors() {
        return Palette.defaults();
    }

    private static Pair plainSymbolsOf(final Role role) {
        return switch (role) {
            case REMOVED -> REMOVED;
            case ADDED -> ADDED;
            case HEADING -> HEADING;
            case LABEL, CAPTION, PASSED, FAILED, DECISIVE, NONCONTRIBUTOR,
                 SYMBOL -> Pair.NONE;
        };
    }
}
