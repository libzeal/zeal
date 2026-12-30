package io.github.libzeal.zeal.config;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static java.util.Objects.requireNonNull;

/**
 * A setting that can be made from outside the code, using a JVM property or an
 * environment variable. For example, the following setting is made using either
 * {@code -Djourney.maximum-companions=8} or
 * {@code JOURNEY_MAXIMUM_COMPANIONS=8}:
 * <pre>{@code
 * ExternalSetting.of(
 *         "journey.maximum-companions",
 *         (journey, value) -> journey.withCompanions(parsePositiveNumber(value))
 * );
 * }</pre>
 * If both are set, the JVM property is used. The environment variable is only
 * used if the JVM property is not set or is invalid.
 *
 * @param <C>
 *         The type of the configuration that the setting changes.
 *
 * @author Justin Albano
 * @see ExternalSettings
 */
public final class ExternalSetting<C> {

    private final @Nullable String property;
    private final String variable;
    private final SettingHandler<C> handler;

    private ExternalSetting(
            final @Nullable String property,
            final String variable,
            final SettingHandler<C> handler
    ) {
        this.property = property;
        this.variable = requireNonNull(variable);
        this.handler = requireNonNull(handler);
    }

    /**
     * Creates a setting that is made using a JVM property or an environment
     * variable. The name of the variable is the name of the property in
     * uppercase, with each period and hyphen replaced by an underscore.
     *
     * @param property
     *         The name of the JVM property, such as
     *         {@code journey.maximum-companions}.
     * @param handler
     *         Applies the value of the setting.
     * @param <C>
     *         The type of the configuration that the setting changes.
     *
     * @return The setting.
     *
     * @throws NullPointerException
     *         The property or handler is {@code null}.
     */
    public static <C> ExternalSetting<C> of(final String property, final SettingHandler<C> handler) {

        final String variable = property.toUpperCase(Locale.ROOT)
                .replace('.', '_')
                .replace('-', '_');

        return new ExternalSetting<>(property, variable, handler);
    }

    /**
     * Creates a setting that is only made using an environment variable, such
     * as the standard {@code NO_COLOR} variable.
     *
     * @param variable
     *         The name of the environment variable.
     * @param handler
     *         Applies the value of the setting.
     * @param <C>
     *         The type of the configuration that the setting changes.
     *
     * @return The setting.
     *
     * @throws NullPointerException
     *         The variable or handler is {@code null}.
     */
    public static <C> ExternalSetting<C> ofVariable(final String variable, final SettingHandler<C> handler) {
        return new ExternalSetting<>(null, variable, handler);
    }

    /**
     * Reads the values of this setting.
     *
     * @param environment
     *         The environment to read the values from.
     *
     * @return The values that are set, with the JVM property first.
     */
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
