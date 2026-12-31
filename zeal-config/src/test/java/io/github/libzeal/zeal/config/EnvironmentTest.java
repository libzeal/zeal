package io.github.libzeal.zeal.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class EnvironmentTest {

    private static final Environment SYSTEM = Environment.system();

    // -------------------------------------------------------------------------
    // system
    // -------------------------------------------------------------------------

    @Test
    void whenSystem_thenPropertiesAndVariablesOfProcess() {

        final String variable = System.getenv().keySet().iterator().next();

        assertEquals(System.getProperty("java.version"), SYSTEM.property("java.version"));
        assertEquals(System.getenv(variable), SYSTEM.variable(variable));
        assertNull(SYSTEM.property("zeal.test.not.set"));
        assertNull(SYSTEM.variable("ZEAL_TEST_NOT_SET"));
    }

    // -------------------------------------------------------------------------
    // warn
    // -------------------------------------------------------------------------

    @Test
    void givenSystem_whenWarn_thenNoExceptionThrown() {
        assertDoesNotThrow(() -> SYSTEM.warn("Not all those who wander are lost (logged by a test)"));
    }
}
