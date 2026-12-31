package io.github.libzeal.zeal.assertion.config;

import io.github.libzeal.zeal.report.ReportConfiguration;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FailureListenerConfigurationTest {

    @Test
    void givenNullListener_whenConstruct_thenExceptionThrown() {

        final ReportConfiguration report = ReportConfiguration.defaults();

        assertThrows(NullPointerException.class, () -> new FailureListenerConfiguration(null, report));
    }

    @Test
    void givenNullReport_whenConstruct_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> new FailureListenerConfiguration(failure -> { }, null));
    }

    @Test
    void givenListenerAndReport_whenConstruct_thenBothKept() {

        final FailureListener listener = failure -> { };
        final ReportConfiguration report = ReportConfiguration.defaults();
        final FailureListenerConfiguration configuration = new FailureListenerConfiguration(listener, report);

        assertSame(listener, configuration.listener());
        assertSame(report, configuration.report());
    }
}
