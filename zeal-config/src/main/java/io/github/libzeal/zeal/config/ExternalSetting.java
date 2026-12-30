package io.github.libzeal.zeal.config;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static java.util.Objects.requireNonNull;

public final class ExternalSetting<C> {

    private final @Nullable String property;
    private final String variable;
    private final SettingsHandler<C> handler;

    private ExternalSetting(
            final @Nullable String property,
            final String variable,
            final SettingsHandler<C> handler
    ) {
        this.property = property;
        this.variable = requireNonNull(variable);
        this.handler = requireNonNull(handler);
    }

    public static <C> ExternalSetting<C> of(final String property, final SettingsHandler<C> handler) {

        final String variable = property.toUpperCase(Locale.ROOT)
                .replace('.', '_')
                .replace('-', '_');

        return new ExternalSetting<>(property, variable, handler);
    }

    public static <C> ExternalSetting<C> ofVariable(final String variable, final SettingsHandler<C> handler) {
        return new ExternalSetting<>(null, variable, handler);
    }

    FoundSetting<C> findIn(final Environment environment) {

        final List<FoundSetting.Value> values = new ArrayList<>(2);

        if (property != null) {
            addIfSet(values, property, environment.property(property));
        }

        addIfSet(values, variable, environment.variable(variable));

        return new FoundSetting<>(handler, values);
    }

    private static void addIfSet(
            final List<FoundSetting.Value> values,
            final String name,
            final @Nullable String text
    ) {
        if (text != null) {
            values.add(new FoundSetting.Value(name, text));
        }
    }
}
