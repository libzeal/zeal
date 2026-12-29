package io.github.libzeal.zeal.report.formatter.text.theme;

import io.github.libzeal.zeal.report.formatter.FormatConfiguration;

/**
 * An interface responsible for how a report looks, both with and without color.
 * The format configuration decides if color is on, and the theme decides what
 * the report looks like in each case:
 * <ul>
 *     <li>Without color, only the {@link #plainSymbols()} are used, so the
 *     report can never have color codes</li>
 *     <li>With color, the {@link #colors()} are used, along with the
 *     {@link #colorSymbols()}</li>
 * </ul>
 * <p>
 * Symbols are text, such as the markers around a change, so they are added to
 * text before it is fitted to its width. Colors have no width, so they are
 * added last.
 * <p>
 * Both are chosen by the {@link Role} of the text. The blocks of a report only
 * give their text roles and never decide how it looks. Each method uses the
 * default look unless it is overridden, so a theme only contains what it
 * changes. For example, this theme shows failures in yellow and keeps the
 * other colors, and the report looks the same as usual when color is off:
 * <pre>{@code
 * final class MordorTheme implements Theme {
 *
 *     @Override
 *     public Colors colors() {
 *         return Palette.defaults().with(Role.FAILED, Style.color("33"));
 *     }
 * }
 * }</pre>
 * The theme of a report is chosen by its formatter:
 * <pre>{@code
 * new TextFormatter(new MordorTheme());
 * }</pre>
 *
 * @author Justin Albano
 */
public interface Theme {

    /**
     * Obtains the symbols that are added around text when color is off.
     *
     * @return The symbols.
     */
    default Symbols plainSymbols() {
        return defaults().plainSymbols();
    }

    /**
     * Obtains the symbols that are added around text when color is on. By
     * default, there are none, since color replaces them.
     *
     * @return The symbols.
     */
    default Symbols colorSymbols() {
        return defaults().colorSymbols();
    }

    /**
     * Obtains the colors of text when color is on, including the color of the
     * symbols, which have the role {@link Role#SYMBOL}.
     *
     * @return The colors.
     */
    default Colors colors() {
        return defaults().colors();
    }

    /**
     * Obtains the default theme.
     *
     * @return The default theme.
     */
    static Theme defaults() {
        return DefaultTheme.INSTANCE;
    }

    /**
     * Obtains the symbols to use with the supplied settings.
     *
     * @param configuration
     *         The settings, which decide if color is on.
     *
     * @return The {@link #colorSymbols()} if color is on, or the
     * {@link #plainSymbols()} otherwise.
     */
    default Symbols symbolsFor(final FormatConfiguration configuration) {
        return configuration.isColorOn() ? colorSymbols() : plainSymbols();
    }

    /**
     * Obtains the colors to use with the supplied settings.
     *
     * @param configuration
     *         The settings, which decide if color is on.
     *
     * @return The {@link #colors()} if color is on, or {@link Colors#none()}
     * otherwise.
     */
    default Colors colorsFor(final FormatConfiguration configuration) {
        return configuration.isColorOn() ? colors() : Colors.none();
    }
}
