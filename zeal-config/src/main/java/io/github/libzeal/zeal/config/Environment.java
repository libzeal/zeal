package io.github.libzeal.zeal.config;

import org.jspecify.annotations.Nullable;

/**
 * The source of external settings, which are the JVM properties and environment
 * variables. Settings are normally read from the current process (see
 * {@link #system()}), but a test can supply its own.
 *
 * @author Justin Albano
 */
public interface Environment {

    /**
     * Creates the environment of the current process. Warnings are logged using
     * a {@link System.Logger} with the name {@code io.github.libzeal.zeal}.
     *
     * @return The environment of the current process.
     */
    static Environment system() {
        return new SystemEnvironment();
    }

    /**
     * Obtains the value of a JVM property.
     *
     * @param name
     *         The name of the property.
     *
     * @return The value, or {@code null} if it is not set.
     */
    @Nullable String property(String name);

    /**
     * Obtains the value of an environment variable.
     *
     * @param name
     *         The name of the variable.
     *
     * @return The value, or {@code null} if it is not set.
     */
    @Nullable String variable(String name);

    /**
     * Reports a problem with a setting, such as a value that is invalid.
     *
     * @param warning
     *         The warning to report.
     */
    void warn(String warning);
}
