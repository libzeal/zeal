package io.github.libzeal.zeal.logic.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OutputConfigurationTest {

    @Test
    void whenDefaults_thenColorOff() {
        assertFalse(OutputConfiguration.defaults().isColorOn());
    }

    @Test
    void whenWithColorOn_thenOnlyCopyIsChanged() {

        final OutputConfiguration defaults = OutputConfiguration.defaults();

        assertTrue(defaults.withColorOn().isColorOn());
        assertFalse(defaults.isColorOn());
    }

    @Test
    void givenColorOn_whenWithColorOff_thenColorOff() {

        final OutputConfiguration colored = OutputConfiguration.defaults().withColorOn();

        assertEquals(OutputConfiguration.defaults(), colored.withColorOff());
    }
}
