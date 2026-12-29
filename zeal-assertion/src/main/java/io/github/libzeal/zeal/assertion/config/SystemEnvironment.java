package io.github.libzeal.zeal.assertion.config;

import org.jspecify.annotations.Nullable;

import java.lang.System.Logger.Level;

/**
 * The environment of the current process. Warnings are sent to the
 * {@link System.Logger} of the application, which only needs {@code java.base}.
 * The logger is only created if there is a warning.
 *
 * @author Justin Albano
 */
final class SystemEnvironment implements Environment {

    private static final String LOGGER_NAME = "io.github.libzeal.zeal";

    @Override
    public @Nullable String property(final String name) {
        return System.getProperty(name);
    }

    @Override
    public @Nullable String variable(final String name) {
        return System.getenv(name);
    }

    @Override
    public void warn(final String warning) {
        System.getLogger(LOGGER_NAME).log(Level.WARNING, warning);
    }
}
