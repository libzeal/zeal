package io.github.libzeal.zeal.assertion.config;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;
import io.github.libzeal.zeal.report.ReportConfiguration;
import io.github.libzeal.zeal.report.formatter.json.JsonFormatter;
import io.github.libzeal.zeal.report.formatter.text.CompactFormatter;
import io.github.libzeal.zeal.report.formatter.text.MessageFormatter;
import io.github.libzeal.zeal.report.formatter.text.TextFormatter;

import java.util.List;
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
 *     {@code ZEAL_EVALUATION_TIMING=true}</li>
 *     <li>JVM properties, such as
 *     {@code -Dzeal.evaluation.timing=true}</li>
 * </ol>
 * Each of the following settings can be made using a JVM property or an
 * environment variable:
 * <ul>
 *     <li>{@code zeal.evaluation.timing} or {@code ZEAL_EVALUATION_TIMING}:
 *     Whether evaluations are timed ({@code true} or {@code false}). If
 *     {@code true}, reports show how long each evaluation took, which makes
 *     each evaluation slightly slower (see
 *     {@link EvaluationConfiguration#withTimingOn()})</li>
 *     <li>{@code zeal.report.exception.format} or
 *     {@code ZEAL_REPORT_EXCEPTION_FORMAT}: The format of the report in the
 *     message of an exception:
 *     <ul>
 *         <li>{@code text}: The full report, which is the default (see
 *         {@link TextFormatter})</li>
 *         <li>{@code compact}: The message and a single line of text (see
 *         {@link CompactFormatter})</li>
 *         <li>{@code json}: JSON (see {@link JsonFormatter})</li>
 *         <li>{@code none}: Only the message supplied to the assertion (see
 *         {@link MessageFormatter})</li>
 *     </ul>
 *     If code already uses a formatter of the same kind, that formatter is
 *     kept, along with its settings. Otherwise, it is replaced by the default
 *     formatter of that kind</li>
 *     <li>{@code zeal.report.exception.color} or
 *     {@code ZEAL_REPORT_EXCEPTION_COLOR}: Whether that report is colored
 *     ({@code true} or {@code false}). Formats that do not support color ignore
 *     it (see {@link ReportConfiguration#withColorOn()})</li>
 *     <li>{@code zeal.report.exception.text.maximum-line-width} or
 *     {@code ZEAL_REPORT_EXCEPTION_TEXT_MAXIMUM_LINE_WIDTH}: The maximum width
 *     of a line in that report, which is at least 1. It is only used, and its
 *     value is only checked, if the report is created by a
 *     {@link TextFormatter} (see
 *     {@link TextFormatter#withMaximumLineWidth(int)})</li>
 * </ul>
 * None of these settings affect the reports of failure listeners.
 * <p>
 * An application can change the implicit configuration when it starts:
 * <pre>{@code
 * AssertionConfiguration.update(c -> c
 *         .withEvaluation(e -> e.withTimingOn())
 *         .withExceptionReport(r -> r.withFormatter(new JsonFormatter())));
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
     * Obtains the default configuration, which does not time evaluations,
     * creates reports using a {@link TextFormatter} with its default layout and
     * theme, and has no failure listeners. Environment variables and JVM
     * properties do not affect it.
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
     *     return c.withExceptionReport(r -> r.withColorOn());
     * });
     * }</pre>
     * Instead, both changes should be made in a single update:
     * <pre>{@code
     * AssertionConfiguration.update(c -> c
     *         .withEvaluation(e -> e.withTimingOn())
     *         .withExceptionReport(r -> r.withColorOn())
     * );
     * }</pre>
     * <p>
     * <strong>Note</strong>: This changes the settings of the whole
     * application, not only those of the code that calls it. Every assertion
     * that is not given an explicit configuration is affected, including those
     * in the libraries that the application uses. For this reason, if a library
     * does not want to delegate to a user's configuration, it should not call
     * this method. It should use an explicit configuration instead, which only
     * affects the assertions that are created with it:
     * <pre>{@code
     * private static final ConfiguredAssertions ASSERTIONS = Assertions.using(
     *         AssertionConfiguration.defaults()
     *                 .withEvaluation(e -> e.withTimingOn())
     * );
     * }</pre>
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
     * Obtains the settings for the report in the message of the exception that
     * a failed assertion throws.
     *
     * @return The settings for the report of the exception.
     */
    ReportConfiguration exceptionReport();

    /**
     * Obtains the listeners that are called when an assertion fails, along with
     * the settings for their reports.
     *
     * @return An unmodifiable list of the listeners and the settings for their
     * reports, in the order in which the listeners are called. The list is
     * empty if there are no listeners.
     */
    List<FailureListenerConfiguration> failureListeners();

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
     * Creates a copy of this configuration with changed settings for the report
     * in the message of the exception that a failed assertion throws. For
     * example:
     * <pre>{@code
     * final DetailedLayout layout = DetailedLayout.defaults()
     *         .withTree(t -> t.withMaximumChildren(20));
     *
     * configuration.withExceptionReport(r -> r
     *         .withFormatter(new TextFormatter(layout))
     *         .withColorOn()
     * );
     * }</pre>
     * If the formatter throws an exception or returns {@code null}, a failed
     * assertion uses the default formatter instead and includes the exception
     * as a suppressed exception. These settings do not affect the report of a
     * failure listener.
     *
     * @param change
     *         Creates the new settings from the current ones.
     *
     * @return The changed copy.
     *
     * @throws NullPointerException
     *         The supplied function or its result is {@code null}.
     */
    AssertionConfiguration withExceptionReport(UnaryOperator<ReportConfiguration> change);

    /**
     * Creates a copy of this configuration that also calls the supplied failure
     * listener, which receives a report that is created using the default
     * settings (see
     * {@link #withFailureListener(FailureListener, UnaryOperator)}).
     *
     * @param listener
     *         The listener to call when an assertion fails.
     *
     * @return The changed copy.
     *
     * @throws NullPointerException
     *         The supplied listener is {@code null}.
     */
    AssertionConfiguration withFailureListener(FailureListener listener);

    /**
     * Creates a copy of this configuration that also calls the supplied failure
     * listener. For example, this listener logs each failure as JSON, while the
     * message of the exception stays the same:
     * <pre>{@code
     * configuration.withFailureListener(
     *         failure -> LOGGER.error(failure.report().text()),
     *         report -> report.withFormatter(new JsonFormatter())
     * );
     * }</pre>
     * The listeners are called in the order in which they were added, and each
     * one has its own settings for its report. If a listener fails, the rest
     * are still called. A listener that is added twice is called twice for each
     * failure.
     * <p>
     * The settings for the report start from
     * {@link ReportConfiguration#defaults()}. They are not affected by the
     * settings for the report of the exception, environment variables
     * (including {@code NO_COLOR}), or JVM properties. If the formatter fails,
     * the default formatter is used instead, as it is for the exception.
     *
     * @param listener
     *         The listener to call when an assertion fails.
     * @param change
     *         Creates the settings for the report that the listener receives
     *         from the default ones.
     *
     * @return The changed copy.
     *
     * @throws NullPointerException
     *         The supplied listener, function, or the result of the function is
     *         {@code null}.
     */
    AssertionConfiguration withFailureListener(FailureListener listener, UnaryOperator<ReportConfiguration> change);

    /**
     * Creates a copy of this configuration without any failure listeners (which
     * is the default).
     *
     * @return The changed copy.
     */
    AssertionConfiguration withoutFailureListeners();
}
