package io.github.libzeal.zeal.report.formatter;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;

class FormatConfigurationTest {

    @Test
    void whenDefaults_thenColorOff() {
        assertFalse(FormatConfiguration.defaults().isColorOn());
    }
}
