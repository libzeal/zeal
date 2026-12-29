package io.github.libzeal.zeal.report;

public sealed interface FormatConfiguration permits ImmutableFormatConfiguration {

    static FormatConfiguration defaults() {
        return ImmutableFormatConfiguration.DEFAULTS;
    }

    boolean isColorOn();

    FormatConfiguration withColorOn();

    FormatConfiguration withColorOff();
}
