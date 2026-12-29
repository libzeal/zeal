package io.github.libzeal.zeal.report;

import io.github.libzeal.zeal.report.formatter.Formatter;

import static java.util.Objects.requireNonNull;

/**
 * A report of an evaluation or a failed assertion, which is created by a
 * {@link Formatter}.
 *
 * @param text
 *         The text of the report, which is shown exactly as it is.
 *
 * @author Justin Albano
 */
public record Report(String text) {

    /**
     * Creates a report.
     *
     * @param text
     *         The text of the report, which is shown exactly as it is.
     *
     * @throws NullPointerException
     *         The supplied text is {@code null}.
     */
    public Report {
        requireNonNull(text);
    }

    @Override
    public String toString() {
        return text;
    }
}
