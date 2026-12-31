package io.github.libzeal.zeal.values;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class PossibleSecretLeakExceptionTest {

    @Test
    void whenConstruct_thenMessageShowsHowToMarkFirst() {

        final String message = new PossibleSecretLeakException().getMessage();

        assertTrue(message.endsWith("Mark the value first, such as secret(value(password)).isNotBlank()"), message);
    }
}
