package io.github.libzeal.zeal.assertion.error;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PostconditionFailedExceptionTest {

    @Test
    void givenMessage_whenConstruct_thenMessageKept() {
        assertEquals("Mellon", new PostconditionFailedException("Mellon").getMessage());
    }
}
