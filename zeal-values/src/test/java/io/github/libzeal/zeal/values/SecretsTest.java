package io.github.libzeal.zeal.values;

import io.github.libzeal.zeal.values.core.StringValue;
import org.junit.jupiter.api.Test;

import static io.github.libzeal.zeal.values.Secrets.secret;
import static io.github.libzeal.zeal.values.Values.value;
import static org.junit.jupiter.api.Assertions.*;

class SecretsTest {

    private static final String PASSWORD = "mellon";

    @Test
    void givenValue_whenSecret_thenSameValueObtained() {

        final StringValue value = value(PASSWORD);

        assertFalse(value.isSecret());
        assertSame(value, secret(value));
        assertTrue(value.isSecret());
        assertEquals(PASSWORD, value.subject());
    }

    @Test
    void givenNullValue_whenSecret_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> secret((StringValue) null));
    }

    @Test
    void givenSecret_whenSecret_thenStillSecret() {
        assertTrue(secret(secret(value(PASSWORD)).isNotBlank()).isSecret());
    }

    @Test
    void givenValueWithChecks_whenSecret_thenExceptionThrown() {

        final StringValue value = value(PASSWORD).isNotBlank();

        final PossibleSecretLeakException exception =
                assertThrows(PossibleSecretLeakException.class, () -> secret(value));

        assertTrue(exception.getMessage().contains("secret(value(password)).isNotBlank()"));
        assertFalse(exception.getMessage().contains(PASSWORD));
        assertFalse(value.isSecret());
    }
}
