package io.github.libzeal.zeal.assertion.config;

import io.github.libzeal.zeal.config.Environment;
import io.github.libzeal.zeal.config.ExternalSettings;
import io.github.libzeal.zeal.config.ImplicitConfiguration;
import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;
import io.github.libzeal.zeal.report.ReportConfiguration;

/**
 * Creates the implicit configuration of the assertions, which is available as
 * {@link AssertionConfiguration#current()}. It combines the external settings
 * of each part of an {@link AssertionConfiguration}.
 *
 * @author Justin Albano
 * @see ImplicitConfiguration
 */
final class ImplicitAssertionConfiguration {

    /**
     * The configuration that is shared by every assertion in the application
     * that is not given an explicit configuration. It is created on first use,
     * which is when the external settings are read.
     */
    static final ImplicitConfiguration<AssertionConfiguration> INSTANCE = readFrom(Environment.system());

    private ImplicitAssertionConfiguration() {
    }

    /**
     * Creates an implicit configuration that starts from the defaults.
     *
     * @param environment
     *         The environment to read the external settings from.
     *
     * @return The implicit configuration.
     */
    static ImplicitConfiguration<AssertionConfiguration> readFrom(final Environment environment) {

        final ExternalSettings<EvaluationConfiguration> evaluation =
                ExternalSettings.read(EvaluationSettings.all(), environment);
        final ExternalSettings<ReportConfiguration> exceptionReport =
                ExternalSettings.read(ExceptionReportSettings.all(), environment);

        return new ImplicitConfiguration<>(
                AssertionConfiguration.defaults(),
                code -> code.withEvaluation(evaluation::applyTo).withExceptionReport(exceptionReport::applyTo)
        );
    }
}
