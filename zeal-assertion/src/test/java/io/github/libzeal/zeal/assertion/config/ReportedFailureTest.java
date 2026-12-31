package io.github.libzeal.zeal.assertion.config;

import io.github.libzeal.zeal.report.Report;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ReportedFailureTest {

    private static final Report REPORT = new Report("Mellon");

    @Test
    void givenNullReport_whenConstruct_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> new ReportedFailure(null, "name", List.of()));
    }

    @Test
    void givenNullExceptionName_whenConstruct_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> new ReportedFailure(REPORT, null, List.of()));
    }

    @Test
    void givenStackTraceChangedAfterwards_whenConstruct_thenCopyKept() {

        final StackTraceElement element = new StackTraceElement("Moria", "enter", "Moria.java", 1);
        final List<StackTraceElement> stackTrace = new ArrayList<>(List.of(element));
        final ReportedFailure failure = new ReportedFailure(REPORT, "name", stackTrace);

        stackTrace.clear();

        assertEquals(List.of(element), failure.stackTrace());
    }
}
