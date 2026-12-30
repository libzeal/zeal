package io.github.libzeal.zeal.assertion.thirdparty;

import io.github.libzeal.zeal.assertion.Assertions;
import io.github.libzeal.zeal.assertion.ConfiguredAssertions;
import io.github.libzeal.zeal.assertion.config.AssertionConfiguration;
import io.github.libzeal.zeal.assertion.error.PreconditionFailedException;
import io.github.libzeal.zeal.config.Environment;
import io.github.libzeal.zeal.config.ExternalSetting;
import io.github.libzeal.zeal.config.ExternalSettings;
import io.github.libzeal.zeal.config.SettingValues;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.report.FailedAssertion;
import io.github.libzeal.zeal.report.Report;
import io.github.libzeal.zeal.report.formatter.FormatConfiguration;
import io.github.libzeal.zeal.report.formatter.Formatter;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static io.github.libzeal.zeal.assertion.test.Expressions.expression;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Gives a third-party formatter its own setting, using only the public SDK, to
 * check that a formatter outside Zeal can be configured in the same way as
 * Zeal's formatters.
 */
class ThirdPartySettingsTest {

    private record PalantirFormatter(int stones) implements Formatter {

        private static final List<ExternalSetting<PalantirFormatter>> SETTINGS = List.of(
                ExternalSetting.of("palantir.stones", (formatter, value) ->
                        new PalantirFormatter(SettingValues.parsePositiveNumber(value)))
        );

        @Override
        public Report format(final Evaluation evaluation, final FormatConfiguration configuration) {
            return new Report("Seen by " + stones + " stones");
        }

        @Override
        public Report formatFailure(final FailedAssertion failure, final FormatConfiguration configuration) {
            return format(failure.evaluation(), configuration);
        }
    }

    private record PalantirEnvironment(Map<String, String> variables) implements Environment {

        @Override
        public String property(final String name) {
            return null;
        }

        @Override
        public String variable(final String name) {
            return variables.get(name);
        }

        @Override
        public void warn(final String warning) {
            throw new AssertionError(warning);
        }
    }

    @Test
    void givenThirdPartySetting_whenAssertionFails_thenAppliedToThirdPartyFormatter() {

        final ExternalSettings<PalantirFormatter> settings = ExternalSettings.read(
                PalantirFormatter.SETTINGS,
                new PalantirEnvironment(Map.of("PALANTIR_STONES", "7"))
        );
        final AssertionConfiguration configuration = AssertionConfiguration.defaults().withExceptionReport(
                report -> report.withFormatter(settings.applyTo(new PalantirFormatter(1)))
        );
        final ConfiguredAssertions assertions = Assertions.using(configuration);

        final PreconditionFailedException thrown = assertThrows(
                PreconditionFailedException.class,
                () -> assertions.require(expression(false, "Saruman"))
        );

        assertEquals("Seen by 7 stones", thrown.getMessage());
    }
}
