package io.github.libzeal.zeal.logic.config;

// TODO Review generated documentation
/**
 * An immutable representation of the values of an {@link OutputConfiguration}.
 *
 * @param isColorOn
 *         True if output is colored; false otherwise. This value is toggled
 *         using the {@link #withColorOn()} and {@link #withColorOff()} methods.
 *
 * @author Justin Albano
 */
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
