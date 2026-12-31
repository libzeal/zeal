package io.github.libzeal.zeal.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SettingValuesTest {

    // -------------------------------------------------------------------------
    // parseBoolean
    // -------------------------------------------------------------------------

    @Test
    void givenTrueOrFalse_whenParseBoolean_thenParsed() {
        assertTrue(SettingValues.parseBoolean("true"));
        assertFalse(SettingValues.parseBoolean("false"));
    }

    @ParameterizedTest
    @ValueSource(strings = { "", "yes", "TRUE", "1", " true" })
    void givenOtherText_whenParseBoolean_thenExceptionThrown(final String value) {

        final IllegalArgumentException thrown =
                assertThrows(IllegalArgumentException.class, () -> SettingValues.parseBoolean(value));

        assertEquals("Expected true or false, but was '" + value + "'", thrown.getMessage());
    }

    // -------------------------------------------------------------------------
    // parsePositiveNumber
    // -------------------------------------------------------------------------

    @Test
    void givenPositiveNumber_whenParsePositiveNumber_thenParsed() {
        assertEquals(1, SettingValues.parsePositiveNumber("1"));
        assertEquals(Integer.MAX_VALUE, SettingValues.parsePositiveNumber("2147483647"));
    }

    @ParameterizedTest
    @ValueSource(strings = { "", "0", "-1", "ten", "1.5", " 1", "2147483648" })
    void givenOtherText_whenParsePositiveNumber_thenExceptionThrown(final String value) {

        final IllegalArgumentException thrown =
                assertThrows(IllegalArgumentException.class, () -> SettingValues.parsePositiveNumber(value));

        assertEquals("Expected a whole number that is at least 1, but was '" + value + "'", thrown.getMessage());
    }
}
