package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.config.OutputConfiguration;
import io.github.libzeal.zeal.logic.format.text.layout.*;

/**
 * An interface responsible for how a report looks, both with and without color.
 * The output configuration decides if color is on, and the theme decides what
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
 * changes. For example, this theme shows failures in red and leaves everything
 * else without a color, and the report looks the same as usual when color is
 * off:
 * <pre>{@code
 * final class MordorTheme implements Theme {
 *
 *     @Override
 *     public Colors colors() {
 *         return (roles, text) -> roles.contains(Role.FAILED)
 *                 ? "\033[31m" + text + "\033[0m"
 *                 : text;
 *     }
 * }
 * }</pre>
 * The theme of a report is chosen in its configuration:
 * <pre>{@code
 * TextConfiguration.defaults().withTheme(new MordorTheme());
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
     * Displays a report using this theme. The report is fitted to the supplied
     * width, including the symbols of its text, and the result is colored if
     * color is on.
     *
     * @param report
     *         The report.
     * @param width
     *         The width available to the report. Color codes do not count
     *         toward it.
     * @param output
     *         The output configuration, which decides if color is on.
     *
     * @return The text of the report.
     */
    default String display(final Block report, final int width, final OutputConfiguration output) {

        final boolean isColorOn = output.isColorOn();
        final Symbols symbols = isColorOn ? colorSymbols() : plainSymbols();
        final Colors colors = isColorOn ? colors() : Colors.none();

        return report
                .render(new Space(width, symbols))
                .toText(colors);
    }
}
