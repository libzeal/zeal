package io.github.libzeal.zeal.logic.unary;

import io.github.libzeal.zeal.logic.describe.Description;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CaptureTest {

    private static final List<Integer> MANY = IntStream.range(0, 100).boxed().toList();

    // -------------------------------------------------------------------------
    // forResult
    // -------------------------------------------------------------------------

    @Test
    void givenPassed_whenForResult_thenSummary() {
        assertEquals(Capture.SUMMARY, Capture.forResult(true));
    }

    @Test
    void givenFailed_whenForResult_thenFull() {
        assertEquals(Capture.FULL, Capture.forResult(false));
    }

    // -------------------------------------------------------------------------
    // describe
    // -------------------------------------------------------------------------

    @Test
    void givenFull_whenDescribe_thenEveryElementDescribed() {
        assertEquals(Description.of(MANY), Capture.FULL.describe(MANY));
    }

    @Test
    void givenSummary_whenDescribe_thenOnlyFirstElementsDescribed() {
        assertEquals(Description.summaryOf(MANY), Capture.SUMMARY.describe(MANY));
    }
}
