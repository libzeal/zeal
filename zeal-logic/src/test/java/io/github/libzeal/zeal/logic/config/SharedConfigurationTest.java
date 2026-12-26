package io.github.libzeal.zeal.logic.config;

import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.format.EvaluationFormatter;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static io.github.libzeal.zeal.logic.config.ConfigurationKey.EVALUATION_TIMING;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SharedConfigurationTest {

    private static final EvaluationFormatter FORMATTER = evaluation -> "Mellon";

    private static SharedConfiguration shared(final Map<String, String> properties) {
        return new SharedConfiguration(
                new ExternalZealConfiguration(new TestEnvironment(properties, Map.of(), new ArrayList<>()))
        );
    }

    @Test
    void givenNoUpdate_whenCurrent_thenDefaults() {
        assertSame(ZealConfiguration.defaults(), shared(Map.of()).current());
    }

    @Test
    void givenUpdates_whenCurrent_thenEveryChangeKept() {

        final SharedConfiguration shared = shared(Map.of());

        shared.update(c -> c.withEvaluation(e -> e.withTimingOn()));
        shared.update(c -> c.withEvaluationFormatter(FORMATTER));

        assertTrue(shared.current().evaluation().isTimingOn());
        assertSame(FORMATTER, shared.current().evaluationFormatter());
    }

    @Test
    void givenUpdateToDefaults_whenCurrent_thenDefaults() {

        final SharedConfiguration shared = shared(Map.of());

        shared.update(c -> c.withEvaluationFormatter(FORMATTER));
        shared.update(c -> ZealConfiguration.defaults());

        assertSame(ZealConfiguration.defaults(), shared.current());
    }

    @Test
    void givenExternalSetting_whenUpdate_thenExternalSettingWins() {

        final SharedConfiguration shared = shared(Map.of(EVALUATION_TIMING.property(), "true"));

        assertTrue(shared.current().evaluation().isTimingOn());

        shared.update(c -> c.withEvaluation(e -> e.withTimingOff()));

        assertTrue(shared.current().evaluation().isTimingOn());
    }

    @Test
    void givenExternalSetting_whenUpdate_thenChangeReceivesOnlyCodeSettings() {

        final SharedConfiguration shared = shared(Map.of(EVALUATION_TIMING.property(), "true"));

        shared.update(c -> {

            assertFalse(c.evaluation().isTimingOn());

            return c;
        });
    }

    @Test
    void givenChangeThatFails_whenUpdate_thenNothingChanged() {

        final SharedConfiguration shared = shared(Map.of());

        shared.update(c -> c.withEvaluationFormatter(FORMATTER));

        final ZealConfiguration before = shared.current();

        assertThrows(NullPointerException.class, () -> shared.update(c -> null));
        assertThrows(IllegalStateException.class, () -> shared.update(c -> {
            throw new IllegalStateException();
        }));
        assertSame(before, shared.current());
    }

    @Test
    void givenUpdatesFromSeveralThreads_whenUpdate_thenNoneLost() throws Exception {

        final int threads = 8;
        final int updates = 500;
        final SharedConfiguration shared = shared(Map.of());
        final CountDownLatch start = new CountDownLatch(1);

        shared.update(c -> c.withEvaluationFormatter(new CountingFormatter(0)));

        try (ExecutorService executor = Executors.newFixedThreadPool(threads)) {

            final List<Future<?>> futures = new ArrayList<>();

            for (int i = 0; i < threads; i++) {
                futures.add(executor.submit(() -> {

                    start.await();

                    for (int j = 0; j < updates; j++) {
                        shared.update(c -> c.withEvaluationFormatter(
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

        assertEquals(new CountingFormatter(threads * updates), shared.current().evaluationFormatter());
    }

    private record CountingFormatter(int count) implements EvaluationFormatter {

        private CountingFormatter next() {
            return new CountingFormatter(count + 1);
        }

        @Override
        public String format(final Evaluation evaluation) {
            return "";
        }
    }
}
