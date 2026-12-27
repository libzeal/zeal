package io.github.libzeal.zeal.logic.config;

record ImmutableOutputConfiguration(
        boolean isColorOn
) implements OutputConfiguration {

    static final OutputConfiguration DEFAULTS = new ImmutableOutputConfiguration(false);

    @Override
    public OutputConfiguration withColorOn() {
        return new ImmutableOutputConfiguration(true);
    }

    @Override
    public OutputConfiguration withColorOff() {
        return new ImmutableOutputConfiguration(false);
    }
}
