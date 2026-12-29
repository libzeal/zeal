package io.github.libzeal.zeal.report.formatter;

/**
 * An immutable representation of the values of a {@link FormatConfiguration}.
 *
 * @param isColorOn
 *         True if reports are colored; false otherwise.
 *
 * @author Justin Albano
 */
record ImmutableFormatConfiguration(
        boolean isColorOn
) implements FormatConfiguration {

    static final FormatConfiguration DEFAULTS = new ImmutableFormatConfiguration(false);

    @Override
    public FormatConfiguration withColorOn() {
        return new ImmutableFormatConfiguration(true);
    }

    @Override
    public FormatConfiguration withColorOff() {
        return new ImmutableFormatConfiguration(false);
    }
}
