package io.github.libzeal.zeal.assertion.error;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PreconditionFailedExceptionTest {

    @Test
    void givenMessage_whenConstruct_thenMessageKept() {
        assertEquals("Mellon", new PreconditionFailedException("Mellon").getMessage());
    }
}
