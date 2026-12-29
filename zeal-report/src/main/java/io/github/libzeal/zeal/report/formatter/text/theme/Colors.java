package io.github.libzeal.zeal.report.formatter.text.theme;

import java.util.Set;

/**
 * The colors of text, chosen by its {@link Role roles}.
 * <p>
 * Colors are added last, after lines are wrapped and columns are lined up, so
 * they may only add codes that are invisible, such as ANSI color codes. The
 * visible text must stay the same, since adding, removing, or replacing a
 * character could make a line too wide or move the columns after it. For
 * example, a failure can be shown in red:
 * <pre>{@code
 * final Colors colors = (roles, text) -> roles.contains(Role.FAILED)
 *         ? "\033[31m" + text + "\033[0m"
 *         : text;
 * }</pre>
 * To add visible characters, such as brackets, use {@link Symbols}, which are
 * added before the text is fitted to its width. To change only some of the
 * default colors, use a {@link Palette}.
 *
 * @author Justin Albano
 */
@FunctionalInterface
public interface Colors {

    /**
     * Colors a piece of text, which is always on a single line.
     *
     * @param roles
     *         The roles of the text, in the order that they are declared. Text
     *         without any roles is never colored.
     * @param text
     *         The text.
     *
     * @return The same text, with any color codes around it.
     */
    String color(Set<Role> roles, String text);

    /**
     * Obtains colors that leave text as it is.
     *
     * @return The colors.
     */
    static Colors none() {
        return NoColors.INSTANCE;
    }
}
