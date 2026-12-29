package io.github.libzeal.zeal.report.notation;

import io.github.libzeal.zeal.report.describe.DescriptionText;

/**
 * The symbols and counts that are used to write values as text, such as the
 * brackets around a sequence, so that every part of a report writes them in the
 * same way.
 * <p>
 * This class is internal to this module and may change at any time. Its package
 * is not exported. Use {@link DescriptionText} to obtain the text of a value.
 *
 * @author Justin Albano
 */
public final class Notation {

    private static final String ELLIPSIS = "...";
    private static final String SEPARATOR = ", ";
    private static final String KEY_VALUE = "=";
    private static final String MORE = "more";

    private Notation() {
    }

    /**
     * Obtains the symbol that stands for text or items that were left out.
     *
     * @return The symbol.
     */
    public static String ellipsis() {
        return ELLIPSIS;
    }

    /**
     * Obtains the separator between the items of a sequence or map.
     *
     * @return The separator.
     */
    public static String separator() {
        return SEPARATOR;
    }

    /**
     * Obtains the symbol between the key and the value of an entry of a map.
     *
     * @return The symbol.
     */
    public static String keyValue() {
        return KEY_VALUE;
    }

    /**
     * Obtains the label of the count of items that were left out (see
     * {@link #count(long, String)}).
     *
     * @return The label.
     */
    public static String more() {
        return MORE;
    }

    /**
     * Obtains the count of what was left out, such as {@code (+6)}.
     *
     * @param count
     *         The number of items left out.
     *
     * @return The count.
     */
    public static String count(final long count) {
        return "(+" + count + ")";
    }

    /**
     * Obtains the count of what was left out, followed by a label, such as
     * {@code (+40 more)}.
     *
     * @param count
     *         The number of items left out.
     * @param label
     *         The label that follows the count.
     *
     * @return The count.
     */
    public static String count(final long count, final String label) {
        return "(+" + count + " " + label + ")";
    }

    /**
     * What is shown around a value, such as the brackets of a sequence.
     *
     * @param open
     *         What is shown before the value, or an empty string if nothing
     *         is.
     * @param close
     *         What is shown after the value, or an empty string if nothing is.
     */
    public record Enclosure(String open, String close) {

        private static final Enclosure NONE = new Enclosure("", "");
        private static final Enclosure SEQUENCE = new Enclosure("[", "]");
        private static final Enclosure MAP = new Enclosure("{", "}");
        private static final Enclosure NEGATED = new Enclosure("not[", "]");

        /**
         * Obtains an enclosure that shows nothing around a value.
         *
         * @return The enclosure.
         */
        public static Enclosure none() {
            return NONE;
        }

        /**
         * Obtains the enclosure of a sequence, such as {@code [Frodo, Sam]}.
         *
         * @return The enclosure.
         */
        public static Enclosure sequence() {
            return SEQUENCE;
        }

        /**
         * Obtains the enclosure of a map, such as {@code {Frodo=Shire}}.
         *
         * @return The enclosure.
         */
        public static Enclosure map() {
            return MAP;
        }

        /**
         * Obtains the enclosure of a negated value, such as
         * {@code not[Mordor]}.
         *
         * @return The enclosure.
         */
        public static Enclosure negated() {
            return NEGATED;
        }

        /**
         * Encloses the supplied text.
         *
         * @param text
         *         The text.
         *
         * @return The enclosed text.
         */
        public String around(final String text) {
            return open + text + close;
        }

        /**
         * Combines this enclosure with one inside of it. For example,
         * {@link #negated()} around {@link #sequence()} is {@code not[[} and
         * {@code ]]}.
         *
         * @param inner
         *         The inner enclosure.
         *
         * @return The combined enclosure.
         */
        public Enclosure around(final Enclosure inner) {
            return new Enclosure(open + inner.open, inner.close + close);
        }
    }
}
