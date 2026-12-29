package io.github.libzeal.zeal.report.notation;

public final class Notation {

    public static final String ELLIPSIS = "...";
    public static final String SEPARATOR = ", ";
    public static final String KEY_VALUE = "=";
    public static final String MORE = "more";

    public static final Enclosure SEQUENCE = new Enclosure("[", "]");
    public static final Enclosure MAP = new Enclosure("{", "}");
    public static final Enclosure NEGATED = new Enclosure("not[", "]");

    private Notation() {
    }

    public static String count(final long count) {
        return "(+" + count + ")";
    }

    public static String count(final long count, final String label) {
        return "(+" + count + " " + label + ")";
    }

    public record Enclosure(String open, String close) {

        public static final Enclosure NONE = new Enclosure("", "");

        public String around(final String text) {
            return open + text + close;
        }

        public Enclosure around(final Enclosure inner) {
            return new Enclosure(open + inner.open, inner.close + close);
        }
    }
}
