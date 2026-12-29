package io.github.libzeal.zeal.report.notation;

public final class Notation {

    private static final String ELLIPSIS = "...";
    private static final String SEPARATOR = ", ";
    private static final String KEY_VALUE = "=";
    private static final String MORE = "more";

    private Notation() {
    }

    public static String ellipsis() {
        return ELLIPSIS;
    }

    public static String separator() {
        return SEPARATOR;
    }

    public static String keyValue() {
        return KEY_VALUE;
    }

    public static String more() {
        return MORE;
    }

    public static String count(final long count) {
        return "(+" + count + ")";
    }

    public static String count(final long count, final String label) {
        return "(+" + count + " " + label + ")";
    }

    public record Enclosure(String open, String close) {

        private static final Enclosure NONE = new Enclosure("", "");
        private static final Enclosure SEQUENCE = new Enclosure("[", "]");
        private static final Enclosure MAP = new Enclosure("{", "}");
        private static final Enclosure NEGATED = new Enclosure("not[", "]");

        public static Enclosure none() {
            return NONE;
        }

        public static Enclosure sequence() {
            return SEQUENCE;
        }

        public static Enclosure map() {
            return MAP;
        }

        public static Enclosure negated() {
            return NEGATED;
        }

        public String around(final String text) {
            return open + text + close;
        }

        public Enclosure around(final Enclosure inner) {
            return new Enclosure(open + inner.open, inner.close + close);
        }
    }
}
