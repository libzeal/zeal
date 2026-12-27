package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.format.text.layout.Block;
import io.github.libzeal.zeal.logic.format.text.layout.Colors;
import io.github.libzeal.zeal.logic.format.text.layout.Role;
import io.github.libzeal.zeal.logic.format.text.layout.Space;
import io.github.libzeal.zeal.logic.format.text.layout.Symbols;

// TODO Review generated documentation
/**
 * How a report looks. A theme has two parts, which are used at different stages
 * of displaying a report (see {@link #display(Block, int)}):
 * <ul>
 *     <li><strong>Symbols</strong> are text, such as the markers around a
 *     change, so they are added to text before it is fitted to its
 *     width</li>
 *     <li><strong>Colors</strong> have no width, so they are added last</li>
 * </ul>
 * <p>
 * Both are chosen by the {@link Role} of the text. The blocks of a report only
 * give their text roles and never decide how it looks. For example, this theme
 * encloses headings in stars and has no colors:
 * <pre>{@code
 * final class StarTheme implements Theme {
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
 *         return Colors.none();
 *     }
 * }
 * }</pre>
 * The theme of a report is chosen in its configuration. There is one for output
 * without color and one for output with color, so that turning color on or off
 * also works with custom themes:
 * <pre>{@code
 * TextConfiguration.defaults().withPlainTheme(new StarTheme());
 * }</pre>
 *
 * @author Justin Albano
 */
public interface Theme {

    // TODO Review generated documentation
    /**
     * Obtains the symbols that are added around text.
     *
     * @return The symbols.
     */
    Symbols symbols();

    // TODO Review generated documentation
    /**
     * Obtains the colors of text, including the color of the symbols, which
     * have the role {@link Role#SYMBOL}.
     *
     * @return The colors.
     */
    Colors colors();

    // TODO Review generated documentation
    /**
     * Obtains the theme for output without color. Changes are enclosed in
     * {@code [-} and {@code -]} or <code>&#123;+</code> and
     * <code>+&#125;</code>, and headings end with a colon.
     *
     * @return The plain theme.
     */
    static Theme plain() {
        return PlainTheme.INSTANCE;
    }

    // TODO Review generated documentation
    /**
     * Obtains the theme for output with color, which uses ANSI color codes. It
     * has no symbols, since color replaces them.
     *
     * @return The color theme.
     */
    static Theme color() {
        return ColorTheme.INSTANCE;
    }

    // TODO Review generated documentation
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
