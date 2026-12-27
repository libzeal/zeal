package io.github.libzeal.zeal.logic.config;

import io.github.libzeal.zeal.logic.format.EvaluationFormatter;

// TODO Review generated documentation
/**
 * The settings for everything that Zeal writes, such as the report of a failed
 * assertion. These settings are not specific to a formatter: Every
 * {@link EvaluationFormatter} receives them and is expected to follow them.
 * <p>
 * An output configuration is immutable. Each {@code with} method returns a
 * changed copy, so ignoring its result has no effect.
 *
 * @author Justin Albano
 */
public sealed interface OutputConfiguration permits ImmutableOutputConfiguration {

    // TODO Review generated documentation
    /**
     * Obtains the default settings, which do not use color.
     *
     * @return The default settings.
     */
    static OutputConfiguration defaults() {
        return ImmutableOutputConfiguration.DEFAULTS;
    }

    // TODO Review generated documentation
    /**
     * Checks if output is colored.
     *
     * @return True if output is colored; false otherwise.
     */
    boolean isColorOn();

    // TODO Review generated documentation
    /**
     * Creates a copy of these settings that colors output, using ANSI color
     * codes. Zeal does not check whether the output supports color, so color is
     * off by default. In a file or a log viewer that does not support them, the
     * codes are shown as text.
     *
     * @return The changed copy.
     */
    OutputConfiguration withColorOn();

    // TODO Review generated documentation
    /**
     * Creates a copy of these settings that does not color output (color is off
     * by default).
     *
     * @return The changed copy.
     */
    OutputConfiguration withColorOff();
}
