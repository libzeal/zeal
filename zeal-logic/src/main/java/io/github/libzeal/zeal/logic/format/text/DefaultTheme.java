package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.format.text.layout.Colors;
import io.github.libzeal.zeal.logic.format.text.layout.Role;
import io.github.libzeal.zeal.logic.format.text.layout.Symbols;
import io.github.libzeal.zeal.logic.format.text.layout.Symbols.Pair;

import java.util.Set;

// TODO Review generated documentation
/**
 * The default theme. Without color, text is marked using only symbols, so that
 * it reads the same anywhere, such as in a log file. With color, text is marked
 * using only ANSI color codes, which are readable on both light and dark
 * backgrounds.
 * <p>
 * Each role sets part of a style, and the styles of all the roles of the text
 * are combined. For example, {@link Role#FAILED} is red and
 * {@link Role#DECISIVE} is bold, so the root cause of a failure is bold and
 * red.
 *
 * @author Justin Albano
 */
final class DefaultTheme implements Theme {

    static final Theme INSTANCE = new DefaultTheme();

    private static final Pair REMOVED = new Pair("[-", "-]");
    private static final Pair ADDED = new Pair("{+", "+}");
    private static final Pair HEADING = new Pair("", ":");

    private static final String START = "\u001B[";
    private static final String RESET = START + "0m";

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
        return DefaultTheme::color;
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
            case LABEL, CAPTION, NONCONTRIBUTOR -> Style.MUTED;
            case REMOVED -> Style.REMOVED;
            case ADDED -> Style.ADDED;
            case SYMBOL -> Style.NONE;
        };
    }

    /**
     * The appearance of text.
     *
     * @param color
     *         The color of the text.
     * @param isBold
     *         True if the text is bold; false otherwise.
     * @param isMuted
     *         True if the muted version of the color is used; false otherwise.
     */
    private record Style(Color color, boolean isBold, boolean isMuted) {

        private static final Style NONE = new Style(Color.NONE, false, false);
        private static final Style GREEN = new Style(new Color("32", "38;5;65"), false, false);
        private static final Style RED = new Style(new Color("31", "38;5;131"), false, false);
        private static final Style REMOVED = new Style(Color.of("38;5;217;48;5;52"), false, false);
        private static final Style ADDED = new Style(Color.of("38;5;157;48;5;22"), false, false);
        private static final Style BOLD = new Style(Color.NONE, true, false);
        private static final Style MUTED = new Style(Color.NONE, false, true);

        /**
         * Combines this style with another. The color of the other style
         * replaces the color of this one, unless it has none.
         *
         * @param other
         *         The other style.
         *
         * @return The combined style.
         */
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

    /**
     * The codes of a color.
     *
     * @param normal
     *         The code of the color, or an empty string for the default color.
     * @param muted
     *         The code of the softer version of the color.
     */
    private record Color(String normal, String muted) {

        // Text without a color is gray when it is muted
        private static final Color NONE = new Color("", "38;5;244");

        private static Color of(final String code) {
            return new Color(code, code);
        }
    }
}
