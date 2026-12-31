package io.github.libzeal.zeal.logic.evaluation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InvalidEvaluationExceptionTest {

    @Test
    void givenMessage_whenConstruct_thenMessageKept() {
        assertEquals("Mellon", new InvalidEvaluationException("Mellon").getMessage());
    }
}
