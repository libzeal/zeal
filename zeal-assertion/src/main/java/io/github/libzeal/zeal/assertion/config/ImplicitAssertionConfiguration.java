package io.github.libzeal.zeal.assertion.config;

import java.util.function.UnaryOperator;

import static java.util.Objects.requireNonNull;

/**
 * The configuration used by assertions, such as static assertions, that are not
 * given one explicitly. It is available as
 * {@link AssertionConfiguration#current()}.
 * <p>
 * It is made of two configurations:
 * <ul>
 *     <li><strong>Code</strong>: The defaults, plus every change made by
 *     code</li>
 *     <li><strong>External</strong>: The JVM properties and environment
 *     variables, which are read once and never change</li>
 * </ul>
 * The <strong>current</strong> configuration, which assertions use at this
 * moment, is the result of applying the external configuration to the code
 * configuration.
 * <p>
 * Each update changes the code configuration and then creates the current
 * configuration again. This is what gives the external configuration priority
 * over the code, regardless of when the code makes its changes. Keeping the
 * code configuration separate also means that an update never sees an external
 * setting and mistakes it for one made by code.
 * <p>
 * For example, if the external configuration sets the line width to {@code 90}:
 * <pre>{@code
 * Call                 Code   External   Current
 * (first use)          120    90         90
 * update to 100        100    90         90
 * update to defaults   120    90         90
 * }</pre>
 * If the external configuration does not set the line width, there is nothing to
 * replace the code configuration, so the changes made by code take effect:
 * <pre>{@code
 * Call                 Code   External   Current
 * (first use)          120    (not set)  120
 * update to 100        100    (not set)  100
 * update to defaults   120    (not set)  120
 * }</pre>
 * <p>
 * Updates are made one at a time, so that two threads cannot lose each other's
 * changes. Reading the current configuration never waits for an update: It
 * returns either the previous or the new configuration, and never a mixture of
 * both, since configurations are immutable.
 *
 * @author Justin Albano
 */
final class ImplicitAssertionConfiguration {

    /**
     * The configuration that is shared by every assertion in the application
     * that is not given an explicit configuration. It is created on first use,
     * which is when the external configuration is read.
     */
    static final ImplicitAssertionConfiguration INSTANCE =
            new ImplicitAssertionConfiguration(ExternalAssertionConfiguration.read());

    private final ExternalAssertionConfiguration external;
    private AssertionConfiguration code = AssertionConfiguration.defaults();
    private volatile AssertionConfiguration current;

    /**
     * Creates an implicit configuration that starts from the defaults.
     *
     * @param external
     *         The external configuration to apply after every change made by
     *         code.
     */
    ImplicitAssertionConfiguration(final ExternalAssertionConfiguration external) {
        this.external = external;
        this.current = external.applyTo(code);
    }

    /**
     * Obtains the configuration that assertions use at this moment, which
     * includes the external configuration.
     *
     * @return The current configuration.
     */
    AssertionConfiguration current() {
        return current;
    }

    /**
     * Changes the code configuration and applies the external configuration to
     * the result, which becomes the current configuration.
     * <p>
     * The new code configuration and the new current configuration are both
     * created before either one replaces the previous one. If the supplied
     * function throws an exception or returns {@code null}, the update stops
     * before anything is replaced, so both previous configurations are kept.
     *
     * @param change
     *         Creates the new code configuration from the previous one.
     *
     * @throws NullPointerException
     *         The supplied function or its result is {@code null}.
     */
    synchronized void update(final UnaryOperator<AssertionConfiguration> change) {

        final AssertionConfiguration changed = requireNonNull(change.apply(code));
        final AssertionConfiguration result = external.applyTo(changed);

        code = changed;
        current = result;
    }
}
