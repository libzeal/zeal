package io.github.libzeal.zeal.report;

/**
 * An immutable representation of the values of a
 * {@link TextReportConfiguration}.
 *
 * @param isColorOn
 *         True if reports are colored; false otherwise.
 * @param maximumLineWidth
 *         The maximum width of a line.
 *
 * @author Justin Albano
 */
record ImmutableTextReportConfiguration(
        boolean isColorOn,
        int maximumLineWidth
) implements TextReportConfiguration {

    static final TextReportConfiguration DEFAULTS = new ImmutableTextReportConfiguration(false, 120);

    ImmutableTextReportConfiguration {
        if (maximumLineWidth < 1) {
            throw new IllegalArgumentException(
                    "The maximum line width must be at least 1, but was " + maximumLineWidth
            );
        }
    }

    @Override
    public TextReportConfiguration withColorOn() {
        return new ImmutableTextReportConfiguration(true, maximumLineWidth);
    }

    @Override
    public TextReportConfiguration withColorOff() {
        return new ImmutableTextReportConfiguration(false, maximumLineWidth);
    }

    @Override
    public TextReportConfiguration withMaximumLineWidth(final int maximumLineWidth) {
        return new ImmutableTextReportConfiguration(isColorOn, maximumLineWidth);
    }
}
