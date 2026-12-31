package io.github.libzeal.zeal.logic;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InvalidExpressionExceptionTest {

    @Test
    void givenMessage_whenConstruct_thenMessageKept() {
        assertEquals("Mellon", new InvalidExpressionException("Mellon").getMessage());
    }
}
