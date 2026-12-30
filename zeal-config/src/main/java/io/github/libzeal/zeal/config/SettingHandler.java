package io.github.libzeal.zeal.config;

/**
 * Applies the text of an external setting to a configuration. For example, the
 * following turns the text into a number and uses it to change a
 * configuration:
 * <pre>{@code
 * SettingHandler<JourneyConfiguration> handler =
 *         (journey, value) -> journey.withCompanions(parsePositiveNumber(value));
 * }</pre>
 *
 * @param <C>
 *         The type of the configuration.
 *
 * @author Justin Albano
 * @see SettingValues
 */
@FunctionalInterface
public interface SettingHandler<C> {

    /**
     * Applies a value to the supplied configuration.
     * <p>
     * The value is rejected by throwing an {@link IllegalArgumentException},
     * whose message is included in the warning that is logged. Any other
     * exception is treated as a bug in the handler and is not caught.
     * <p>
     * A setting that does not apply to the supplied configuration should return
     * it unchanged, without checking the value.
     *
     * @param configuration
     *         The configuration to change. If the configuration is immutable, a
     *         changed copy is returned.
     * @param value
     *         The text of the setting, exactly as it was set. It can be empty.
     *
     * @return The changed configuration, which must not be {@code null}.
     *
     * @throws IllegalArgumentException
     *         The value is invalid.
     */
    C apply(C configuration, String value);
}
