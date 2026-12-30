package io.github.libzeal.zeal.config.thirdparty;

import io.github.libzeal.zeal.config.Environment;
import io.github.libzeal.zeal.config.ExternalSetting;
import io.github.libzeal.zeal.config.ExternalSettings;
import io.github.libzeal.zeal.config.ImplicitConfiguration;
import io.github.libzeal.zeal.config.SettingValues;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Configures something the way a third party would, using only the public SDK
 * and no other part of Zeal, to check that the SDK is enough to do so.
 */
class ThirdPartyConfigurationTest {

    private record JourneyConfiguration(int companions, boolean isSecret) {

        private static final JourneyConfiguration DEFAULTS = new JourneyConfiguration(8, false);

        private static final List<ExternalSetting<JourneyConfiguration>> SETTINGS = List.of(
                ExternalSetting.of("journey.maximum-companions", (configuration, value) ->
                        configuration.withCompanions(SettingValues.parsePositiveNumber(value))),
                ExternalSetting.of("journey.secret", (configuration, value) ->
                        configuration.withSecret(SettingValues.parseBoolean(value)))
        );

        private JourneyConfiguration withCompanions(final int companions) {
            return new JourneyConfiguration(companions, isSecret);
        }

        private JourneyConfiguration withSecret(final boolean isSecret) {
            return new JourneyConfiguration(companions, isSecret);
        }
    }

    private record JourneyEnvironment(
            Map<String, String> properties, Map<String, String> variables, List<String> warnings
    ) implements Environment {

        @Override
        public String property(final String name) {
            return properties.get(name);
        }

        @Override
        public String variable(final String name) {
            return variables.get(name);
        }

        @Override
        public void warn(final String warning) {
            warnings.add(warning);
        }
    }

    @Test
    void givenThirdPartySettings_whenUpdate_thenExternalSettingsReplaceCode() {

        final JourneyEnvironment environment = new JourneyEnvironment(
                Map.of("journey.maximum-companions", "all"),
                Map.of("JOURNEY_MAXIMUM_COMPANIONS", "3"),
                new ArrayList<>()
        );
        final ExternalSettings<JourneyConfiguration> external =
                ExternalSettings.read(JourneyConfiguration.SETTINGS, environment);
        final ImplicitConfiguration<JourneyConfiguration> implicit =
                new ImplicitConfiguration<>(JourneyConfiguration.DEFAULTS, external::applyTo);

        assertEquals(new JourneyConfiguration(3, false), implicit.current());

        implicit.update(configuration -> configuration.withCompanions(1).withSecret(true));

        assertEquals(new JourneyConfiguration(3, true), implicit.current());
        assertEquals(
                List.of("Ignoring journey.maximum-companions: "
                        + "Expected a whole number that is at least 1, but was 'all'"),
                environment.warnings()
        );
    }
}
