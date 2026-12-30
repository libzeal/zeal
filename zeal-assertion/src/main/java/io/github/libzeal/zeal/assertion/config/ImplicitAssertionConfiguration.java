package io.github.libzeal.zeal.assertion.config;

import io.github.libzeal.zeal.config.Environment;
import io.github.libzeal.zeal.config.ExternalSettings;
import io.github.libzeal.zeal.config.ImplicitConfiguration;
import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;
import io.github.libzeal.zeal.report.ReportConfiguration;

final class ImplicitAssertionConfiguration {

    static final ImplicitConfiguration<AssertionConfiguration> INSTANCE = readFrom(Environment.system());

    private ImplicitAssertionConfiguration() {
    }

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
