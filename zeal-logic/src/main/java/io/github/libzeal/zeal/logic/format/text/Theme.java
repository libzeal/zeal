package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.format.text.layout.*;

/**
 * An interface responsible for how a report looks. A theme has two parts, which
 * are used at different stages of displaying a report (see
 * {@link #display(Block, int)}):
 * <ul>
 *     <li><strong>Symbols</strong> are text, such as the markers around a
 *     change, so they are added to text before it is fitted to its
 *     width</li>
 *     <li><strong>Colors</strong> have no width, so they are added last</li>
 * </ul>
 * <p>
 * Both are chosen by the {@link Role} of the text. The blocks of a report only
 * give their text roles and never decide how it looks. For example, this theme
 * encloses headings in stars and shows failures in red:
 * <pre>{@code
 * final class MordorTheme implements Theme {
 *
 *     @Override
 *     public Symbols symbols() {
 *         return role -> role == Role.HEADING
 *                 ? new Symbols.Pair("* ", " *")
 *                 : Symbols.Pair.NONE;
 *     }
 *
 *     @Override
 *     public Colors colors() {
 *         return (roles, text) -> roles.contains(Role.FAILED)
 *                 ? "\033[31m" + text + "\033[0m"
 *                 : text;
 *     }
 * }
 * }</pre>
 * The look of a report is chosen in its configuration. Output with color uses a
 * theme, but output without color only uses symbols, so it can never have
 * colors:
 * <pre>{@code
 * TextConfiguration.defaults()
 *         .withColorTheme(new MordorTheme())
 *         .withPlainSymbols(role -> role == Role.HEADING
 *                 ? new Symbols.Pair("* ", " *")
 *                 : Symbols.Pair.NONE);
 * }</pre>
 *
 * @author Justin Albano
 */
public interface Theme {

    /**
     * Obtains the symbols that are added around text.
     *
     * @return The symbols.
     */
    Symbols symbols();

    /**
     * Obtains the colors of text, including the color of the symbols, which
     * have the role {@link Role#SYMBOL}.
     *
     * @return The colors.
     */
    Colors colors();

    /**
     * Obtains the theme for output without color.
     *
     * @return The plain theme.
     */
    static Theme plain() {
        return PlainTheme.DEFAULT;
    }

    /**
     * Obtains the theme for output with color. It has no symbols, since color
     * replaces them.
     *
     * @return The color theme.
     */
    static Theme color() {
        return DefaultColorTheme.INSTANCE;
    }

    /**
     * Displays a report using this theme. The report is fitted to the supplied
     * width, including the symbols of its text, and the result is colored.
     *
     * @param report
     *         The report.
     * @param width
     *         The width available to the report. Color codes do not count
     *         toward it.
     *
     * @return The text of the report.
     */
    default String display(final Block report, final int width) {
        return report
                .render(new Space(width, symbols()))
                .toText(colors());
    }
}
