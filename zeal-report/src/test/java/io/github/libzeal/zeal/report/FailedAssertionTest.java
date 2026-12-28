package io.github.libzeal.zeal.report;

import io.github.libzeal.zeal.logic.Expressions;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FailedAssertionTest {

    private static final Evaluation EVALUATION = Expressions.contradiction().evaluate(EvaluationConfiguration.defaults());
    private static final StackTraceElement FRAME = new StackTraceElement("Moria", "enter", "Moria.java", 1);

    @Test
    void whenOf_thenPartsObtained() {

        final FailedAssertion failure = FailedAssertion.of(EVALUATION, "Mellon", () -> List.of(FRAME));

        assertSame(EVALUATION, failure.evaluation());
        assertEquals(Optional.of("Mellon"), failure.message());
        assertEquals(List.of(FRAME), failure.stackTrace());
    }

    @Test
    void givenNullMessage_whenMessage_thenEmpty() {
        assertEquals(Optional.empty(), FailedAssertion.of(EVALUATION, null, List::of).message());
    }

    @Test
    void whenStackTrace_thenCapturedOnceOnFirstRequest() {

        final AtomicInteger captured = new AtomicInteger();
        final FailedAssertion failure = FailedAssertion.of(EVALUATION, null, () -> {
            captured.incrementAndGet();
            return List.of(FRAME);
        });

        assertEquals(0, captured.get());
        assertSame(failure.stackTrace(), failure.stackTrace());
        assertEquals(1, captured.get());
    }

    @Test
    void givenListChangedLater_whenStackTrace_thenNotChanged() {

        final List<StackTraceElement> frames = new ArrayList<>(List.of(FRAME));
        final FailedAssertion failure = FailedAssertion.of(EVALUATION, null, () -> frames);

        assertEquals(1, failure.stackTrace().size());

        frames.clear();

        assertEquals(1, failure.stackTrace().size());
    }

    @Test
    void givenNullEvaluationOrStackTrace_whenOf_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> FailedAssertion.of(null, "Mellon", List::of));
        assertThrows(NullPointerException.class, () -> FailedAssertion.of(EVALUATION, "Mellon", null));
    }
}
