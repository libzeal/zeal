package io.github.libzeal.zeal.report;

record ImmutableFormatConfiguration(boolean isColorOn) implements FormatConfiguration {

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
