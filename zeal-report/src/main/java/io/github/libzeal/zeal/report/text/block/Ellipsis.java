package io.github.libzeal.zeal.report.text.block;

final class Ellipsis {

    static final String TEXT = "...";

    private Ellipsis() {
    }

    static String keptBefore(final String escaped, final int width) {
        return TextBreaks.cut(escaped, width - TEXT.length()).stripTrailing();
    }
}
