package io.github.libzeal.zeal.logic.format.text.layout;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

import static java.util.Objects.requireNonNull;

// TODO Review generated documentation
/**
 * Colors that give each {@link Role} a {@link Style}, using ANSI color codes.
 * <p>
 * If text has several roles, their styles are combined. For example, by default,
 * {@link Role#FAILED} is red and {@link Role#DECISIVE} is bold, so the root
 * cause of a failure is bold and red.
 * <p>
 * A palette starts with the default styles, and each of them can be replaced
 * without changing the others. For example, this shows failures in yellow, so
 * the root cause of a failure is bold and yellow:
 * <pre>{@code
 * Palette.defaults().with(Role.FAILED, Style.color("33"));
 * }</pre>
 *
 * @author Justin Albano
 */
public final class Palette implements Colors {

    private static final String START = "\u001B[";
    private static final String RESET = START + "0m";

    private static final Palette DEFAULTS = createDefaults();

    private final Map<Role, Style> styles;

    private Palette(final Map<Role, Style> styles) {
        this.styles = styles;
    }

    // TODO Review generated documentation
    /**
     * Obtains the default palette, which is readable on both light and dark
     * backgrounds.
     *
     * @return The default palette.
     */
    public static Palette defaults() {
        return DEFAULTS;
    }

    private static Palette createDefaults() {

        final Map<Role, Style> styles = new EnumMap<>(Role.class);

        for (final Role role : Role.values()) {
            styles.put(role, defaultStyleOf(role));
        }

        return new Palette(styles);
    }

    private static Style defaultStyleOf(final Role role) {
        return switch (role) {
            case PASSED -> Style.color("32").withMuted("38;5;65");
            case FAILED -> Style.color("31").withMuted("38;5;131");
            case HEADING, DECISIVE -> Style.bold();
            case LABEL, CAPTION, NONCONTRIBUTOR -> Style.muted();
            case REMOVED -> Style.color("38;5;217;48;5;52");
            case ADDED -> Style.color("38;5;157;48;5;22");
            case SYMBOL -> Style.none();
        };
    }

    // TODO Review generated documentation
    /**
     * Creates a copy of this palette with the supplied style for a role, which
     * replaces the style that the role had. Use {@link Style#none()} to remove
     * the style of a role.
     *
     * @param role
     *         The role.
     * @param style
     *         The style.
     *
     * @return The copy of this palette.
     *
     * @throws NullPointerException
     *         The supplied role or style is {@code null}.
     */
    public Palette with(final Role role, final Style style) {

        requireNonNull(role);
        requireNonNull(style);

        final Map<Role, Style> changed = new EnumMap<>(styles);

        changed.put(role, style);

        return new Palette(changed);
    }

    @Override
    public String color(final Set<Role> roles, final String text) {

        Style style = Style.none();

        // The roles are ordered as they are in the enumeration, and a later
        // role replaces what an earlier one sets
        for (final Role role : roles) {
            style = style.with(styles.getOrDefault(role, Style.none()));
        }

        final String code = style.code();

        return code.isEmpty() ? text : START + code + "m" + text + RESET;
    }
}
