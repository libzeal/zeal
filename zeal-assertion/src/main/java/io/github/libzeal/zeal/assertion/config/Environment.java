package io.github.libzeal.zeal.assertion.config;

import org.jspecify.annotations.Nullable;

/**
 * The source of the configuration, which allows tests to supply their own.
 *
 * @author Justin Albano
 */
interface Environment {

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
     * Logs a warning message.
     *
     * @param warning
     *         The message to log.
     */
    void warn(String warning);
}
