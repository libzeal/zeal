package io.github.libzeal.zeal.config;

import java.util.function.UnaryOperator;

import static java.util.Objects.requireNonNull;

/**
 * A configuration that is shared by everything that is not given one
 * explicitly, and that can be changed while the application runs.
 * <p>
 * It is made of two configurations:
 * <ul>
 *     <li><strong>Code</strong>: The defaults, plus every change made by
 *     code</li>
 *     <li><strong>Current</strong>: The result of applying the external
 *     settings to the code configuration, which is the one to use</li>
 * </ul>
 * <p>
 * Each update changes the code configuration and then creates the current
 * configuration again. This is what gives the external settings priority over
 * the code, regardless of when the code makes its changes. Keeping the code
 * configuration separate also means that an update never sees an external
 * setting and mistakes it for one made by code.
 * <p>
 * For example, if the maximum number of companions is 8 by default and an
 * external setting changes it to 3:
 * <pre>{@code
 * Call                 Code   External   Current
 * (first use)          8      3          3
 * update to 5          5      3          3
 * update to defaults   8      3          3
 * }</pre>
 * If there is no external setting, there is nothing to replace the code
 * configuration, so the changes made by code take effect:
 * <pre>{@code
 * Call                 Code   External   Current
 * (first use)          8      (not set)  8
 * update to 5          5      (not set)  5
 * update to defaults   8      (not set)  8
 * }</pre>
 * <p>
 * An implicit configuration is usually stored in a constant:
 * <pre>{@code
 * static final ExternalSettings<JourneyConfiguration> EXTERNAL =
 *         ExternalSettings.read(JourneyConfiguration.SETTINGS);
 *
 * static final ImplicitConfiguration<JourneyConfiguration> IMPLICIT =
 *         new ImplicitConfiguration<>(
 *                 JourneyConfiguration.DEFAULTS,
 *                 EXTERNAL::applyTo
 *         );
 * }</pre>
 * <p>
 * Updates are made one at a time, so that two threads cannot lose each other's
 * changes. Reading the current configuration never waits for an update: It
 * returns either the previous or the new configuration. The configurations
 * should be immutable, so that a change is only ever made by an update.
 *
 * @param <C>
 *         The type of the configuration.
 *
 * @author Justin Albano
 */
public final class ImplicitConfiguration<C> {

    private final UnaryOperator<C> external;
    private C code;
    private volatile C current;

    /**
     * Creates an implicit configuration that starts from the defaults.
     *
     * @param defaults
     *         The configuration to use before any changes are made by code.
     * @param external
     *         Applies the external settings to the code configuration. It is
     *         called immediately and after every change made by code (see
     *         {@link ExternalSettings#applyTo(Object)}).
     *
     * @throws NullPointerException
     *         The defaults, the supplied function, or its result is
     *         {@code null}.
     */
    public ImplicitConfiguration(final C defaults, final UnaryOperator<C> external) {
        this.external = requireNonNull(external);
        this.code = requireNonNull(defaults);
        this.current = requireNonNull(external.apply(defaults));
    }

    /**
     * Obtains the configuration to use at this moment, which includes the
     * external settings.
     *
     * @return The current configuration.
     */
    public C current() {
        return current;
    }

    /**
     * Changes the code configuration and applies the external settings to the
     * result, which becomes the current configuration.
     * <p>
     * The new code configuration and the new current configuration are both
     * created before either one replaces the previous one. If the supplied
     * function throws an exception or returns {@code null}, the update stops
     * before anything is replaced, so both previous configurations are kept.
     * <p>
     * The supplied function must not call this method, since the change made by
     * the inner call would be lost.
     *
     * @param change
     *         Creates the new code configuration from the previous one, which
     *         does not include any external settings.
     *
     * @throws NullPointerException
     *         The supplied function or its result is {@code null}.
     */
    public synchronized void update(final UnaryOperator<C> change) {

        final C changed = requireNonNull(change.apply(code));
        final C result = requireNonNull(external.apply(changed));

        code = changed;
        current = result;
    }
}
