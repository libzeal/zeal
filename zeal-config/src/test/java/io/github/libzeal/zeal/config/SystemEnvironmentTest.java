package io.github.libzeal.zeal.config;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class SystemEnvironmentTest {

    private static final Environment ENVIRONMENT = new SystemEnvironment();

    // -------------------------------------------------------------------------
    // property
    // -------------------------------------------------------------------------

    @Test
    void givenPropertyOfJvm_whenProperty_thenItsValue() {
        assertEquals(System.getProperty("java.version"), ENVIRONMENT.property("java.version"));
    }

    @Test
    void givenPropertyNotSet_whenProperty_thenNull() {
        assertNull(ENVIRONMENT.property("zeal.test.not.set"));
    }

    // -------------------------------------------------------------------------
    // variable
    // -------------------------------------------------------------------------

    @Test
    void givenVariableOfProcess_whenVariable_thenItsValue() {

        final Map.Entry<String, String> variable = System.getenv().entrySet().iterator().next();

        assertEquals(variable.getValue(), ENVIRONMENT.variable(variable.getKey()));
    }

    @Test
    void givenVariableNotSet_whenVariable_thenNull() {
        assertNull(ENVIRONMENT.variable("ZEAL_TEST_NOT_SET"));
    }

    // -------------------------------------------------------------------------
    // warn
    // -------------------------------------------------------------------------

    @Test
    void givenWarning_whenWarn_thenNoExceptionThrown() {
        assertDoesNotThrow(() -> ENVIRONMENT.warn("Not all those who wander are lost (logged by a test)"));
    }
}
