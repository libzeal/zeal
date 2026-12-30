package io.github.libzeal.zeal.assertion.config;

import io.github.libzeal.zeal.config.ExternalSetting;
import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;

import java.util.List;

import static io.github.libzeal.zeal.config.SettingValues.parseBoolean;

final class EvaluationSettings {

    private EvaluationSettings() {
    }

    static List<ExternalSetting<EvaluationConfiguration>> all() {
        return List.of(
                ExternalSetting.of("zeal.evaluation.timing", EvaluationSettings::withTiming)
        );
    }

    private static EvaluationConfiguration withTiming(final EvaluationConfiguration evaluation, final String value) {
        return parseBoolean(value) ? evaluation.withTimingOn() : evaluation.withTimingOff();
    }
}
