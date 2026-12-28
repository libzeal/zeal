package io.github.libzeal.zeal.report;

import static java.util.Objects.requireNonNull;

public final class Report {

    private final String text;

    private Report(final String text) {
        this.text = requireNonNull(text);
    }

    public static Report of(final String text) {
        return new Report(text);
    }

    public String text() {
        return text;
    }

    @Override
    public String toString() {
        return text;
    }
}
