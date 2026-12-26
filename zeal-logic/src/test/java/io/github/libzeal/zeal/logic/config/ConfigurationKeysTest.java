package io.github.libzeal.zeal.logic.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Locale;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConfigurationKeysTest {

    static Stream<ConfigurationKey> keys() {
        return Stream.concat(
                Stream.of(ConfigurationKeys.Evaluation.values()),
                Stream.of(ConfigurationKeys.TextFormatter.values())
        );
    }

    private static String nameOf(final ConfigurationKey key) {
        return switch (key) {
            case final ConfigurationKeys.Evaluation evaluation -> "EVALUATION_" + evaluation.name();
            case final ConfigurationKeys.TextFormatter textFormatter -> "TEXT_FORMATTER_" + textFormatter.name();
        };
    }

    @ParameterizedTest
    @MethodSource("keys")
    void whenPropertyAndVariable_thenBothMatchKey(final ConfigurationKey key) {

        final String variable = key.property()
                .replace('.', '_')
                .replace('-', '_')
                .toUpperCase(Locale.ROOT);

        assertEquals(variable, key.variable());
        assertEquals("ZEAL_" + nameOf(key), key.variable());
    }

    @Test
    void whenKeys_thenPropertiesAreUnique() {
        assertEquals(keys().count(), keys().map(ConfigurationKey::property).distinct().count());
    }
}
