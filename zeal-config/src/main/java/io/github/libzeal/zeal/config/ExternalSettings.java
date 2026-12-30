package io.github.libzeal.zeal.config;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import static java.util.Objects.requireNonNull;

/**
 * The settings that were made outside the code, using JVM properties and
 * environment variables.
 * <p>
 * <strong>Reading</strong>: The values are read once, when this object is
 * created, so later changes to them are ignored.
 * <p>
 * <strong>Applying</strong>: The values are applied to a configuration made by
 * code (see {@link #applyTo(Object)}), which gives them priority over the code.
 * Settings that were not made are left as they are. For example:
 * <pre>{@code
 *                        Companions   Secret
 * Code                   8            true
 * Environment variable   5            false
 * JVM property           3
 * Result                 3            false
 * }</pre>
 * <p>
 * <strong>Invalid values</strong>: A value is checked by its
 * {@link SettingHandler} each time it is applied. If the value of a JVM
 * property is invalid, the environment variable is tried. If neither one is
 * valid, the setting is left as it is. Each invalid value results in a single
 * warning, regardless of how often it is applied.
 * <p>
 * This class is safe to share between threads if its handlers and
 * {@link Environment} are thread-safe.
 *
 * @param <C>
 *         The type of the configuration that the settings change.
 *
 * @author Justin Albano
 */
public final class ExternalSettings<C> {

    private final Environment environment;
    private final List<FoundSetting<C>> found = new ArrayList<>();
    private final Set<String> namesWarnedAbout = ConcurrentHashMap.newKeySet();

    private ExternalSettings(final List<ExternalSetting<C>> settings, final Environment environment) {

        this.environment = requireNonNull(environment);

        for (final ExternalSetting<C> setting : settings) {

            final FoundSetting<C> foundSetting = setting.findIn(environment);

            if (!foundSetting.values().isEmpty()) {
                found.add(foundSetting);
            }
        }
    }

    /**
     * Reads the settings from the JVM properties and environment variables of
     * the current process.
     *
     * @param settings
     *         The settings to read, in the order that they are applied.
     * @param <C>
     *         The type of the configuration that the settings change.
     *
     * @return The settings that were found.
     *
     * @throws NullPointerException
     *         The supplied list is {@code null}.
     */
    public static <C> ExternalSettings<C> read(final List<ExternalSetting<C>> settings) {
        return read(settings, Environment.system());
    }

    /**
     * Reads the settings from the supplied environment, such as one created by
     * a test.
     *
     * @param settings
     *         The settings to read, in the order that they are applied.
     * @param environment
     *         The environment to read the settings from.
     * @param <C>
     *         The type of the configuration that the settings change.
     *
     * @return The settings that were found.
     *
     * @throws NullPointerException
     *         The supplied list or environment is {@code null}.
     */
    public static <C> ExternalSettings<C> read(
            final List<ExternalSetting<C>> settings,
            final Environment environment
    ) {
        return new ExternalSettings<>(settings, environment);
    }

    /**
     * Applies the settings that were found to the supplied configuration. Each
     * setting is applied to the result of the previous one, so a later setting
     * replaces an earlier one if both change the same value.
     *
     * @param code
     *         The configuration made by code.
     *
     * @return The changed configuration, or the supplied configuration if no
     * settings were found.
     *
     * @throws NullPointerException
     *         The supplied configuration or the result of a handler is
     *         {@code null}.
     */
    public C applyTo(final C code) {

        C configuration = requireNonNull(code);

        for (final FoundSetting<C> setting : found) {
            configuration = apply(setting, configuration);
        }

        return configuration;
    }

    private C apply(final FoundSetting<C> setting, final C configuration) {

        for (final FoundSetting.Value value : setting.values()) {
            try {
                return requireNonNull(setting.handler().apply(configuration, value.text()));
            }
            catch (final IllegalArgumentException e) {
                warn(value.name(), e);
            }
        }

        return configuration;
    }

    private void warn(final String name, final IllegalArgumentException cause) {
        // The settings are applied after every change to the configuration, but
        // the values never change, so one warning is enough
        if (namesWarnedAbout.add(name)) {
            environment.warn("Ignoring " + name + ": " + cause.getMessage());
        }
    }
}
