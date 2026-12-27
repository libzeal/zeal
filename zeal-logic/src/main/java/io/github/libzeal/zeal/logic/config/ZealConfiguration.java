package io.github.libzeal.zeal.logic.config;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.format.EvaluationFormatter;
import io.github.libzeal.zeal.logic.format.text.DetailedTextEvaluationFormatter;

import java.util.function.UnaryOperator;

// TODO - Updated documentation: Added NO_COLOR to the order of precedence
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
 *     {@code ZEAL_TEXT_FORMATTER_MAXIMUM_LINE_WIDTH=100}</li>
 *     <li>JVM properties, such as
 *     {@code -Dzeal.text-formatter.maximum-line-width=100}</li>
 * </ol>
 * See {@link ConfigurationKeys} for every environment variable and JVM
 * property. For example, an application can change the implicit configuration
 * when it starts:
 * <pre>{@code
 * ZealConfiguration.update(c -> c
 *         .withEvaluation(e -> e.withTimingOn())
 *         .withEvaluationFormatter(new DetailedTextEvaluationFormatter(
 *                 TextConfiguration.defaults().withMaximumLineWidth(100)
 *         )));
 * }</pre>
 * <p>
 * <strong>An explicit configuration</strong> can be created from
 * {@link #defaults()} and passed to the assertions or to
 * {@link Expression#evaluate(ZealConfiguration)}. It is used exactly as
 * supplied: Environment variables and JVM properties only change the implicit
 * configuration, so the order above does not apply to it. A copy of
 * {@link #current()} includes the environment variables and JVM properties that
 * were set, but any changes made to the copy replace them.
 *
 * @author Justin Albano
 */
public sealed interface ZealConfiguration permits ImmutableZealConfiguration {

    /**
     * Obtains the default configuration, which does not time evaluations and
     * formats them using a {@link DetailedTextEvaluationFormatter} with its
     * default settings. Environment variables and JVM properties do not affect
     * it.
     *
     * @return The default configuration.
     */
    static ZealConfiguration defaults() {
        return ImmutableZealConfiguration.DEFAULTS;
    }

    /**
     * Obtains the implicit configuration, including any environment variables
     * and JVM properties. They are read once, the first time that the implicit
     * configuration is used, so later changes to them are ignored. An invalid
     * value is also ignored, and a warning is logged.
     *
     * @return The implicit configuration.
     */
    static ZealConfiguration current() {
        return ImplicitZealConfiguration.INSTANCE.current();
    }

    // TODO - Updated documentation: The formatter examples receive the output settings
    /**
     * Changes the implicit configuration. For example:
     * <pre>{@code
     * ZealConfiguration.update(c ->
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
     * ZealConfiguration.update(c -> ZealConfiguration.defaults());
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
     * ZealConfiguration.update(c -> {
     *
     *     // Lost, since c was created before this change
     *     ZealConfiguration.update(
     *             inner -> inner.withEvaluation(e -> e.withTimingOn())
     *     );
     *
     *     return c.withEvaluationFormatter(
     *             (evaluation, output) -> evaluation.name().text()
     *     );
     * });
     * }</pre>
     * Instead, both changes should be made in a single update:
     * <pre>{@code
     * ZealConfiguration.update(c -> c
     *         .withEvaluation(e -> e.withTimingOn())
     *         .withEvaluationFormatter(
     *                 (evaluation, output) -> evaluation.name().text()
     *         )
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
    static void update(final UnaryOperator<ZealConfiguration> change) {
        ImplicitZealConfiguration.INSTANCE.update(change);
    }

    /**
     * Obtains the settings for evaluating expressions.
     *
     * @return The settings for evaluating expressions.
     */
    EvaluationConfiguration evaluation();

    // TODO Review generated documentation
    /**
     * Obtains the settings for everything that is written, such as the report
     * of a failed assertion.
     *
     * @return The settings for everything that is written.
     */
    OutputConfiguration output();

    /**
     * Obtains the formatter that creates the report of a failed assertion.
     *
     * @return The formatter that creates the report of a failed assertion.
     */
    EvaluationFormatter evaluationFormatter();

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
    ZealConfiguration withEvaluation(UnaryOperator<EvaluationConfiguration> change);

    // TODO Review generated documentation
    /**
     * Creates a copy of this configuration with changed settings for everything
     * that is written. For example:
     * <pre>{@code
     * configuration.withOutput(o -> o.withColorOn());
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
    ZealConfiguration withOutput(UnaryOperator<OutputConfiguration> change);

    /**
     * Creates a copy of this configuration with the supplied formatter.
     * <p>
     * Environment variables and JVM properties for text settings only apply to
     * a {@link DetailedTextEvaluationFormatter}. If the supplied formatter
     * throws an exception or returns {@code null}, a failed assertion uses the
     * default formatter instead and includes the exception as a suppressed
     * exception.
     *
     * @param evaluationFormatter
     *         The formatter that creates the report of a failed assertion.
     *
     * @return The changed copy.
     *
     * @throws NullPointerException
     *         The supplied formatter is {@code null}.
     */
    ZealConfiguration withEvaluationFormatter(EvaluationFormatter evaluationFormatter);
}
