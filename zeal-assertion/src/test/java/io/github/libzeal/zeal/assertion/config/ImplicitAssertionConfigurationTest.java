package io.github.libzeal.zeal.assertion.config;

import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.report.FailedAssertion;
import io.github.libzeal.zeal.report.formatter.Formatter;
import io.github.libzeal.zeal.report.Report;
import io.github.libzeal.zeal.report.formatter.FormatConfiguration;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static io.github.libzeal.zeal.assertion.config.ConfigurationKeys.Evaluation.TIMING;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ImplicitAssertionConfigurationTest {

    private static final Formatter FORMATTER = new FixedFormatter("Mellon");

    private static ImplicitAssertionConfiguration implicit(final Map<String, String> properties) {
        return new ImplicitAssertionConfiguration(
                new ExternalAssertionConfiguration(new TestEnvironment(properties, Map.of(), new ArrayList<>()))
        );
    }

    @Test
    void givenNoUpdate_whenCurrent_thenDefaults() {
        assertSame(AssertionConfiguration.defaults(), implicit(Map.of()).current());
    }

    @Test
    void givenUpdates_whenCurrent_thenEveryChangeKept() {

        final ImplicitAssertionConfiguration implicit = implicit(Map.of());

        implicit.update(c -> c.withEvaluation(e -> e.withTimingOn()));
        implicit.update(c -> c.withExceptionReport(r -> r.withFormatter(FORMATTER)));

        assertTrue(implicit.current().evaluation().isTimingOn());
        assertSame(FORMATTER, implicit.current().exceptionReport().formatter());
    }

    @Test
    void givenUpdateToDefaults_whenCurrent_thenDefaults() {

        final ImplicitAssertionConfiguration implicit = implicit(Map.of());

        implicit.update(c -> c.withExceptionReport(r -> r.withFormatter(FORMATTER)));
        implicit.update(c -> AssertionConfiguration.defaults());

        assertSame(AssertionConfiguration.defaults(), implicit.current());
    }

    @Test
    void givenExternalSetting_whenUpdate_thenExternalSettingWins() {

        final ImplicitAssertionConfiguration implicit = implicit(Map.of(TIMING.property(), "true"));

        assertTrue(implicit.current().evaluation().isTimingOn());

        implicit.update(c -> c.withEvaluation(e -> e.withTimingOff()));

        assertTrue(implicit.current().evaluation().isTimingOn());
    }

    @Test
    void givenExternalSetting_whenUpdate_thenChangeReceivesOnlyCodeSettings() {

        final ImplicitAssertionConfiguration implicit = implicit(Map.of(TIMING.property(), "true"));

        implicit.update(c -> {

            assertFalse(c.evaluation().isTimingOn());

            return c;
        });
    }

    @Test
    void givenChangeThatFails_whenUpdate_thenNothingChanged() {

        final ImplicitAssertionConfiguration implicit = implicit(Map.of());

        implicit.update(c -> c.withExceptionReport(r -> r.withFormatter(FORMATTER)));

        final AssertionConfiguration before = implicit.current();

        assertThrows(NullPointerException.class, () -> implicit.update(c -> null));
        assertThrows(IllegalStateException.class, () -> implicit.update(c -> {
            throw new IllegalStateException();
        }));
        assertSame(before, implicit.current());
    }

    @Test
    void givenUpdatesFromSeveralThreads_whenUpdate_thenNoneLost() throws Exception {

        final int threads = 8;
        final int updates = 500;
        final ImplicitAssertionConfiguration implicit = implicit(Map.of());
        final CountDownLatch start = new CountDownLatch(1);

        implicit.update(c -> c.withExceptionReport(r -> r.withFormatter(new CountingFormatter(0))));

        try (ExecutorService executor = Executors.newFixedThreadPool(threads)) {

            final List<Future<?>> futures = new ArrayList<>();

            for (int i = 0; i < threads; i++) {
                futures.add(executor.submit(() -> {

                    start.await();

                    for (int j = 0; j < updates; j++) {
                        implicit.update(c -> c.withExceptionReport(
                                r -> r.withFormatter(((CountingFormatter) r.formatter()).next())
                        ));
                    }

                    return null;
                }));
            }

            start.countDown();

            for (final Future<?> future : futures) {
                future.get();
            }
        }

        assertEquals(new CountingFormatter(threads * updates), implicit.current().exceptionReport().formatter());
    }

    private record CountingFormatter(int count) implements Formatter {

        private CountingFormatter next() {
            return new CountingFormatter(count + 1);
        }

        @Override
        public Report format(final Evaluation evaluation, final FormatConfiguration configuration) {
            return new Report("");
        }

        @Override
        public Report formatFailure(final FailedAssertion failure, final FormatConfiguration configuration) {
            return new Report("");
        }
    }
}
