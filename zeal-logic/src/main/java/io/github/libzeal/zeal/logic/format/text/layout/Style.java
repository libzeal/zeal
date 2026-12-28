package io.github.libzeal.zeal.logic.format.text.layout;

import static java.util.Objects.requireNonNull;

// TODO Review generated documentation
/**
 * The appearance of text in a {@link Palette}: its color, if it is bold, and if
 * it is muted. A style can set any of these and leave out the others, since the
 * styles of all the roles of a text are combined. For example, this is bold
 * yellow:
 * <pre>{@code
 * Style.color("33").with(Style.bold());
 * }</pre>
 *
 * @author Justin Albano
 */
public final class Style {

    private static final String BOLD_CODE = "1";

    private static final Style NONE = new Style(Color.NONE, false, false);
    private static final Style BOLD = new Style(Color.NONE, true, false);
    private static final Style MUTED = new Style(Color.NONE, false, true);

    private final Color color;
    private final boolean isBold;
    private final boolean isMuted;

    private Style(final Color color, final boolean isBold, final boolean isMuted) {
        this.color = color;
        this.isBold = isBold;
        this.isMuted = isMuted;
    }

    // TODO Review generated documentation
    /**
     * Obtains a style that changes nothing.
     *
     * @return The style.
     */
    public static Style none() {
        return NONE;
    }

    // TODO Review generated documentation
    /**
     * Obtains a style that makes text bold.
     *
     * @return The style.
     */
    public static Style bold() {
        return BOLD;
    }

    // TODO Review generated documentation
    /**
     * Obtains a style that makes text stand out less. Text that has a color is
     * shown in the muted version of it (see {@link #withMuted(String)}), and
     * other text is gray.
     *
     * @return The style.
     */
    public static Style muted() {
        return MUTED;
    }

    // TODO Review generated documentation
    /**
     * Creates a style that sets the color of text. The color is the same when it
     * is muted, unless {@link #withMuted(String)} is used.
     *
     * @param code
     *         The ANSI code of the color, without the characters around it. For
     *         example, {@code 33} is yellow, and {@code 38;5;217;48;5;52} is
     *         light red on a dark red background.
     *
     * @return The style.
     *
     * @throws NullPointerException
     *         The supplied code is {@code null}.
     * @throws IllegalArgumentException
     *         The supplied code is not made up of numbers separated by
     *         semicolons.
     */
    public static Style color(final String code) {

        requireCode(code);

        return new Style(new Color(code, code), false, false);
    }

    // TODO Review generated documentation
    /**
     * Creates a copy of this style with the supplied muted version of its color.
     * For example, this is yellow, or a softer yellow when it is muted:
     * <pre>{@code
     * Style.color("33").withMuted("38;5;136");
     * }</pre>
     *
     * @param code
     *         The ANSI code of the muted color (see {@link #color(String)}).
     *
     * @return The copy of this style.
     *
     * @throws NullPointerException
     *         The supplied code is {@code null}.
     * @throws IllegalArgumentException
     *         The supplied code is not made up of numbers separated by
     *         semicolons.
     * @throws IllegalStateException
     *         This style does not have a color.
     */
    public Style withMuted(final String code) {

        requireCode(code);

        if (color == Color.NONE) {
            throw new IllegalStateException("Cannot set the muted color of a style without a color");
        }

        return new Style(new Color(color.normal(), code), isBold, isMuted);
    }

    // TODO Review generated documentation
    /**
     * Combines this style with another. The color of the other style replaces
     * the color of this one, unless it has none. The text is bold or muted if
     * either style is.
     *
     * @param other
     *         The other style.
     *
     * @return The combined style.
     *
     * @throws NullPointerException
     *         The supplied style is {@code null}.
     */
    public Style with(final Style other) {
        return new Style(
                other.color == Color.NONE ? color : other.color,
                isBold || other.isBold,
                isMuted || other.isMuted
        );
    }

    // TODO Review generated documentation
    /**
     * Obtains the ANSI code of this style.
     *
     * @return The code, or an empty string if this style changes nothing.
     */
    String code() {

        final String shade = isMuted ? color.muted() : color.normal();

        if (!isBold) {
            return shade;
        }

        return shade.isEmpty() ? BOLD_CODE : BOLD_CODE + ";" + shade;
    }

    private static void requireCode(final String code) {

        requireNonNull(code);

        if (!code.matches("[0-9]+(;[0-9]+)*")) {
            throw new IllegalArgumentException(
                    "A color code must be numbers separated by semicolons, such as 33 or 38;5;136");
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
    }
}
