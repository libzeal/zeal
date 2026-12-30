package io.github.libzeal.zeal.assertion.config;

import io.github.libzeal.zeal.config.ExternalSetting;
import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;

import java.util.List;

import static io.github.libzeal.zeal.config.SettingValues.parseBoolean;

/**
 * The external settings for evaluating expressions. They are listed in
 * {@link AssertionConfiguration}.
 *
 * @author Justin Albano
 */
final class EvaluationSettings {

    private EvaluationSettings() {
    }

    /**
     * Creates the settings in the order that they are applied.
     *
     * @return Every setting.
     */
    static List<ExternalSetting<EvaluationConfiguration>> all() {
        return List.of(
                ExternalSetting.of("zeal.evaluation.timing", EvaluationSettings::withTiming)
        );
    }

    private static EvaluationConfiguration withTiming(final EvaluationConfiguration evaluation, final String value) {
        return parseBoolean(value) ? evaluation.withTimingOn() : evaluation.withTimingOff();
    }
}
