package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.format.text.layout.Colors;
import io.github.libzeal.zeal.logic.format.text.layout.Role;
import io.github.libzeal.zeal.logic.format.text.layout.Symbols;

import java.util.Set;

final class ColorTheme implements Theme {

    static final Theme INSTANCE = new ColorTheme();

    private static final String START = "\u001B[";
    private static final String RESET = START + "0m";

    @Override
    public Symbols symbols() {
        return Symbols.none();
    }

    @Override
    public Colors colors() {
        return ColorTheme::color;
    }

    private static String color(final Set<Role> roles, final String text) {

        Style style = Style.NONE;

        // The roles are ordered as they are in the enumeration, and a later
        // role replaces what an earlier one sets
        for (final Role role : roles) {
            style = style.with(styleOf(role));
        }

        final String code = style.code();

        return code.isEmpty() ? text : START + code + "m" + text + RESET;
    }

    private static Style styleOf(final Role role) {
        return switch (role) {
            case PASSED -> Style.GREEN;
            case FAILED -> Style.RED;
            case HEADING, DECISIVE -> Style.BOLD;
            case LABEL, CAPTION, UNRELATED -> Style.MUTED;
            case REMOVED -> Style.REMOVED;
            case ADDED -> Style.ADDED;
            case SYMBOL -> Style.NONE;
        };
    }

    private record Style(Color color, boolean isBold, boolean isMuted) {

        private static final Style NONE = new Style(Color.NONE, false, false);
        private static final Style GREEN = new Style(new Color("32", "38;5;65"), false, false);
        private static final Style RED = new Style(new Color("31", "38;5;131"), false, false);
        private static final Style REMOVED = new Style(Color.of("38;5;217;48;5;52"), false, false);
        private static final Style ADDED = new Style(Color.of("38;5;157;48;5;22"), false, false);
        private static final Style BOLD = new Style(Color.NONE, true, false);
        private static final Style MUTED = new Style(Color.NONE, false, true);

        private Style with(final Style other) {
            return new Style(
                    other.color == Color.NONE ? color : other.color,
                    isBold || other.isBold,
                    isMuted || other.isMuted
            );
        }

        private String code() {

            final String shade = isMuted ? color.muted() : color.normal();

            if (!isBold) {
                return shade;
            }

            return shade.isEmpty() ? "1" : "1;" + shade;
        }
    }

    private record Color(String normal, String muted) {

        // Text without a color is gray when it is muted
        private static final Color NONE = new Color("", "38;5;244");

        private static Color of(final String code) {
            return new Color(code, code);
        }
    }
}
