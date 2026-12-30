package io.github.libzeal.zeal.config;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import static java.util.Objects.requireNonNull;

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

    public static <C> ExternalSettings<C> read(final List<ExternalSetting<C>> settings) {
        return read(settings, Environment.system());
    }

    public static <C> ExternalSettings<C> read(
            final List<ExternalSetting<C>> settings,
            final Environment environment
    ) {
        return new ExternalSettings<>(settings, environment);
    }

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
                return requireNonNull(setting.handler().handle(configuration, value.text()));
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
