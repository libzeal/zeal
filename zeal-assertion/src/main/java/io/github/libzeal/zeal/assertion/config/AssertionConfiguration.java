package io.github.libzeal.zeal.assertion.config;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;
import io.github.libzeal.zeal.report.Formatter;
import io.github.libzeal.zeal.report.ReportConfiguration;
import io.github.libzeal.zeal.report.text.TextFormatter;

import java.util.function.UnaryOperator;

/**
 * The settings that Zeal uses to evaluate expressions and to report failed
 * assertions. This is the starting point for all of Zeal's configuration.
 * <p>
 * Each configuration is immutable; each {@code with} method returns a changed
 * copy, so ignoring its result has no effect.
 * <p>
 * <strong>The implicit configuration</strong> ({@link #current()}) is shared
 * by every assertion in the application, such as {@code require(...)}, that is
 * not given an explicit configuration. It is made of the following layers,
 * where each layer replaces only the settings that it includes:
 * <ol>
 *     <li>The defaults (see {@link #defaults()})</li>
 *     <li>The changes made by code (see {@link #update(UnaryOperator)})</li>
 *     <li>The {@code NO_COLOR} environment variable, which turns color off if
 *     it has any value except an empty one (see
 *     <a href="https://no-color.org">no-color.org</a>)</li>
 *     <li>Environment variables, such as
 *     {@code ZEAL_REPORT_TEXT_MAXIMUM_LINE_WIDTH=100}</li>
 *     <li>JVM properties, such as
 *     {@code -Dzeal.report.text.maximum-line-width=100}</li>
 * </ol>
 * See {@link ConfigurationKeys} for every environment variable and JVM
 * property. For example, an application can change the implicit configuration
 * when it starts:
 * <pre>{@code
 * AssertionConfiguration.update(c -> c
 *         .withEvaluation(e -> e.withTimingOn())
 *         .withReport(r -> r.withText(t -> t.withMaximumLineWidth(100))));
 * }</pre>
 * <p>
 * <strong>An explicit configuration</strong> can be created from
 * {@link #defaults()} and passed to the assertions. Its
 * {@link #evaluation() evaluation settings} can also be passed to
 * {@link Expression#evaluate(EvaluationConfiguration)}. It is used exactly as
 * supplied: Environment variables and JVM properties only change the implicit
 * configuration, so the order above does not apply to it. A copy of
 * {@link #current()} includes the environment variables and JVM properties that
 * were set, but any changes made to the copy replace them.
 *
 * @author Justin Albano
 */
public sealed interface AssertionConfiguration permits ImmutableAssertionConfiguration {

    /**
     * Obtains the default configuration, which does not time evaluations and
     * creates reports using a {@link TextFormatter} with its default layout and
     * theme. Environment variables and JVM properties do not affect it.
     *
     * @return The default configuration.
     */
    static AssertionConfiguration defaults() {
        return ImmutableAssertionConfiguration.DEFAULTS;
    }

    /**
     * Obtains the implicit configuration, including any environment variables
     * and JVM properties. They are read once, the first time that the implicit
     * configuration is used, so later changes to them are ignored. An invalid
     * value is also ignored, and a warning is logged.
     *
     * @return The implicit configuration.
     */
    static AssertionConfiguration current() {
        return ImplicitAssertionConfiguration.INSTANCE.current();
    }

    /**
     * Changes the implicit configuration. For example:
     * <pre>{@code
     * AssertionConfiguration.update(c ->
     *         c.withEvaluation(
     *                 e -> e.withTimingOn()
     *         )
     * );
     * }</pre>
     * <p>
     * The supplied function receives the settings made by code so far, without
     * any environment variables or JVM properties. Environment variables and
     * JVM properties are then applied to its result, so they always replace the
     * settings made by code. The changes made by code are removed by returning
     * the defaults:
     * <pre>{@code
     * AssertionConfiguration.update(c -> AssertionConfiguration.defaults());
     * }</pre>
     * <p>
     * This method can be called by several threads at once: The updates are
     * made one at a time, so none are lost. An assertion that has already
     * started keeps using the previous configuration.
     * <p>
     * The supplied function must not call this method. The function receives
     * the settings from before the inner call, so the configuration that it
     * returns does not include the inner change and overwrites it. For example,
     * timing is still off after the following update:
     * <pre>{@code
     * AssertionConfiguration.update(c -> {
     *
     *     // Lost, since c was created before this change
     *     AssertionConfiguration.update(
     *             inner -> inner.withEvaluation(e -> e.withTimingOn())
     *     );
     *
     *     return c.withReport(r -> r.withText(t -> t.withColorOn()));
     * });
     * }</pre>
     * Instead, both changes should be made in a single update:
     * <pre>{@code
     * AssertionConfiguration.update(c -> c
     *         .withEvaluation(e -> e.withTimingOn())
     *         .withReport(r -> r.withText(t -> t.withColorOn()))
     * );
     * }</pre>
     * <p>
     * <strong>Note</strong>: This affects every assertion in the application
     * that is not given an explicit configuration, so a library should use an
     * explicit configuration instead when a constrained configuration update is
     * needed.
     *
     * @param change
     *         Creates the new configuration from the previous one. If it throws
     *         an exception, the implicit configuration is not changed.
     *
     * @throws NullPointerException
     *         The supplied function or its result is {@code null}.
     */
    static void update(final UnaryOperator<AssertionConfiguration> change) {
        ImplicitAssertionConfiguration.INSTANCE.update(change);
    }

    /**
     * Obtains the settings for evaluating expressions.
     *
     * @return The settings for evaluating expressions.
     */
    EvaluationConfiguration evaluation();

    /**
     * Obtains the settings for all reports, such as the report of a failed
     * assertion.
     *
     * @return The settings for all reports.
     */
    ReportConfiguration report();

    /**
     * Obtains the formatter that creates the report of a failed assertion.
     *
     * @return The formatter that creates the report of a failed assertion.
     */
    Formatter formatter();

    /**
     * Creates a copy of this configuration with changed settings for evaluating
     * expressions. For example:
     * <pre>{@code
     * configuration.withEvaluation(e -> e.withTimingOn());
     * }</pre>
     *
     * @param change
     *         Creates the new settings from the current ones.
     *
     * @return The changed copy.
     *
     * @throws NullPointerException
     *         The supplied function or its result is {@code null}.
     */
    AssertionConfiguration withEvaluation(UnaryOperator<EvaluationConfiguration> change);

    /**
     * Creates a copy of this configuration with changed settings for all
     * reports. For example:
     * <pre>{@code
     * configuration.withReport(r -> r.withText(t -> t.withColorOn()));
     * }</pre>
     *
     * @param change
     *         Creates the new settings from the current ones.
     *
     * @return The changed copy.
     *
     * @throws NullPointerException
     *         The supplied function or its result is {@code null}.
     */
    AssertionConfiguration withReport(UnaryOperator<ReportConfiguration> change);

    /**
     * Creates a copy of this configuration with the supplied formatter. For
     * example:
     * <pre>{@code
     * final DetailedLayout layout = DetailedLayout.defaults()
     *         .withTree(t -> t.withMaximumChildren(20));
     *
     * configuration.withFormatter(new TextFormatter(layout));
     * }</pre>
     * If the supplied formatter throws an exception or returns {@code null}, a
     * failed assertion uses the default formatter instead and includes the
     * exception as a suppressed exception.
     *
     * @param formatter
     *         The formatter that creates the report of a failed assertion.
     *
     * @return The changed copy.
     *
     * @throws NullPointerException
     *         The supplied formatter is {@code null}.
     */
    AssertionConfiguration withFormatter(Formatter formatter);
}
