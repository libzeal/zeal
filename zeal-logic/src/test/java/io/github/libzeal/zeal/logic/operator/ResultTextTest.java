package io.github.libzeal.zeal.logic.operator;

import io.github.libzeal.zeal.logic.test.TestExpressions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ResultTextTest {

    // -------------------------------------------------------------------------
    // passed
    // -------------------------------------------------------------------------

    @Test
    void whenPassed_thenPassed() {
        assertEquals("passed", ResultText.passed());
    }

    // -------------------------------------------------------------------------
    // failed
    // -------------------------------------------------------------------------

    @Test
    void whenFailed_thenFailed() {
        assertEquals("failed", ResultText.failed());
    }

    // -------------------------------------------------------------------------
    // skipped
    // -------------------------------------------------------------------------

    @Test
    void whenSkipped_thenSkipped() {
        assertEquals("skipped", ResultText.skipped());
    }

    // -------------------------------------------------------------------------
    // of
    // -------------------------------------------------------------------------

    @Test
    void givenPassingEvaluation_whenOf_thenPassed() {
        assertEquals("passed", ResultText.of(TestExpressions.evaluation("a", true)));
    }

    @Test
    void givenFailingEvaluation_whenOf_thenFailed() {
        assertEquals("failed", ResultText.of(TestExpressions.evaluation("a", false)));
    }
}
