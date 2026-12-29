package io.github.libzeal.zeal.report.formatter.text.theme;

import io.github.libzeal.zeal.report.formatter.text.block.Run;

import static java.util.Objects.requireNonNull;

/**
 * The symbols that are added around text because of its {@link Role}, such as
 * the brackets around a change. Symbols are added before the text is fitted to
 * its width, so they count toward the width and are wrapped with the text that
 * they belong to.
 * <p>
 * A symbol has the roles of its text, as well as {@link Role#SYMBOL}, so it can
 * be colored differently than its text.
 *
 * @author Justin Albano
 */
@FunctionalInterface
public interface Symbols {

    /**
     * Obtains the symbols around text with the supplied role. If text has
     * several roles, the symbols of the role that is declared first are the
     * outermost.
     *
     * @param role
     *         The role.
     *
     * @return The symbols, or {@link Pair#NONE} if the role has none.
     */
    Pair around(Role role);

    /**
     * Obtains symbols that add nothing.
     *
     * @return The symbols.
     */
    static Symbols none() {
        return role -> Pair.NONE;
    }

    /**
     * The symbols before and after a piece of text.
     *
     * @param opening
     *         The symbol before the text, or an empty string if there is none.
     *         It must not hold a character that is escaped (see
     *         {@link Run#text(String)}).
     * @param closing
     *         The symbol after the text, or an empty string if there is none.
     *         It must not hold a character that is escaped either.
     */
    record Pair(String opening, String closing) {

        /**
         * No symbols.
         */
        public static final Pair NONE = new Pair("", "");

        /**
         * Creates a pair of symbols.
         *
         * @param opening
         *         The symbol before the text.
         * @param closing
         *         The symbol after the text.
         *
         * @throws NullPointerException
         *         Either of the supplied symbols is {@code null}.
         */
        public Pair {
            requireNonNull(opening);
            requireNonNull(closing);
        }
    }
}
