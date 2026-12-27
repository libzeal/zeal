package io.github.libzeal.zeal.logic.config;

public sealed interface OutputConfiguration permits ImmutableOutputConfiguration {

    static OutputConfiguration defaults() {
        return ImmutableOutputConfiguration.DEFAULTS;
    }

    boolean isColorOn();

    OutputConfiguration withColorOn();

    OutputConfiguration withColorOff();
}
