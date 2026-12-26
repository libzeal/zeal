package io.github.libzeal.zeal.logic.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Arrays;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConfigurationKeyTest {

    @ParameterizedTest
    @EnumSource
    void whenPropertyAndVariable_thenBothMatchKey(final ConfigurationKey key) {

        final String variable = key.property()
                .replace('.', '_')
                .replace('-', '_')
                .toUpperCase(Locale.ROOT);

        assertEquals(variable, key.variable());
        assertEquals("ZEAL_" + key.name(), key.variable());
    }

    @Test
    void whenValues_thenPropertiesAreUnique() {

        final ConfigurationKey[] keys = ConfigurationKey.values();

        assertEquals(keys.length, Arrays.stream(keys).map(ConfigurationKey::property).distinct().count());
    }
}
