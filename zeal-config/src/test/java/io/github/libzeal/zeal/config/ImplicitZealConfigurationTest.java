package io.github.libzeal.zeal.config;

import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.report.EvaluationFormatter;
import io.github.libzeal.zeal.report.ReportConfiguration;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static io.github.libzeal.zeal.config.ConfigurationKeys.Evaluation.TIMING;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ImplicitZealConfigurationTest {

    private static final EvaluationFormatter FORMATTER = (evaluation, configuration) -> "Mellon";

    private static ImplicitZealConfiguration implicit(final Map<String, String> properties) {
        return new ImplicitZealConfiguration(
                new ExternalZealConfiguration(new TestEnvironment(properties, Map.of(), new ArrayList<>()))
        );
    }

    @Test
    void givenNoUpdate_whenCurrent_thenDefaults() {
        assertSame(ZealConfiguration.defaults(), implicit(Map.of()).current());
    }

    @Test
    void givenUpdates_whenCurrent_thenEveryChangeKept() {

        final ImplicitZealConfiguration implicit = implicit(Map.of());

        implicit.update(c -> c.withEvaluation(e -> e.withTimingOn()));
        implicit.update(c -> c.withEvaluationFormatter(FORMATTER));

        assertTrue(implicit.current().evaluation().isTimingOn());
        assertSame(FORMATTER, implicit.current().evaluationFormatter());
    }

    @Test
    void givenUpdateToDefaults_whenCurrent_thenDefaults() {

        final ImplicitZealConfiguration implicit = implicit(Map.of());

        implicit.update(c -> c.withEvaluationFormatter(FORMATTER));
        implicit.update(c -> ZealConfiguration.defaults());

        assertSame(ZealConfiguration.defaults(), implicit.current());
    }

    @Test
    void givenExternalSetting_whenUpdate_thenExternalSettingWins() {

        final ImplicitZealConfiguration implicit = implicit(Map.of(TIMING.property(), "true"));

        assertTrue(implicit.current().evaluation().isTimingOn());

        implicit.update(c -> c.withEvaluation(e -> e.withTimingOff()));

        assertTrue(implicit.current().evaluation().isTimingOn());
    }

    @Test
    void givenExternalSetting_whenUpdate_thenChangeReceivesOnlyCodeSettings() {

        final ImplicitZealConfiguration implicit = implicit(Map.of(TIMING.property(), "true"));

        implicit.update(c -> {

            assertFalse(c.evaluation().isTimingOn());

            return c;
        });
    }

    @Test
    void givenChangeThatFails_whenUpdate_thenNothingChanged() {

        final ImplicitZealConfiguration implicit = implicit(Map.of());

        implicit.update(c -> c.withEvaluationFormatter(FORMATTER));

        final ZealConfiguration before = implicit.current();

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
        final ImplicitZealConfiguration implicit = implicit(Map.of());
        final CountDownLatch start = new CountDownLatch(1);

        implicit.update(c -> c.withEvaluationFormatter(new CountingFormatter(0)));

        try (ExecutorService executor = Executors.newFixedThreadPool(threads)) {

            final List<Future<?>> futures = new ArrayList<>();

            for (int i = 0; i < threads; i++) {
                futures.add(executor.submit(() -> {

                    start.await();

                    for (int j = 0; j < updates; j++) {
                        implicit.update(c -> c.withEvaluationFormatter(
                                ((CountingFormatter) c.evaluationFormatter()).next()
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

        assertEquals(new CountingFormatter(threads * updates), implicit.current().evaluationFormatter());
    }

    private record CountingFormatter(int count) implements EvaluationFormatter {

        private CountingFormatter next() {
            return new CountingFormatter(count + 1);
        }

        @Override
        public String format(final Evaluation evaluation, final ReportConfiguration configuration) {
            return "";
        }
    }
}
