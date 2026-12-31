package io.github.libzeal.zeal.assertion.config;

import io.github.libzeal.zeal.config.Environment;
import io.github.libzeal.zeal.config.ExternalSetting;
import io.github.libzeal.zeal.config.ExternalSettings;
import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EvaluationSettingsTest {

    private static EvaluationConfiguration withTiming(final String value) {

        final ExternalSetting<EvaluationConfiguration> timing = EvaluationSettings.all().getFirst();
        final Map<String, String> properties = Map.of("zeal.evaluation.timing", value);
        final Environment environment = new TestEnvironment(properties, Map.of(), List.of());

        return ExternalSettings.read(List.of(timing), environment)
                .applyTo(EvaluationConfiguration.defaults().withTimingOn());
    }

    @Test
    void whenAll_thenOnlyTiming() {
        assertEquals(1, EvaluationSettings.all().size());
    }

    @Test
    void givenTrue_whenAll_thenTimingOn() {
        assertTrue(withTiming("true").isTimingOn());
    }

    @Test
    void givenFalse_whenAll_thenTimingOff() {
        assertFalse(withTiming("false").isTimingOn());
    }
}
