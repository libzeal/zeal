package io.github.libzeal.zeal.config;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.UnaryOperator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ImplicitConfigurationTest {

    private static final UnaryOperator<String> EXTERNAL = code -> code + " (external)";

    // -------------------------------------------------------------------------
    // current
    // -------------------------------------------------------------------------

    @Test
    void givenNoUpdate_whenCurrent_thenDefaultsWithExternal() {
        assertEquals("Frodo (external)", new ImplicitConfiguration<>("Frodo", EXTERNAL).current());
    }

    @Test
    void givenUpdates_whenCurrent_thenEveryChangeKeptAndExternalAppliedOnceAtTheEnd() {

        final ImplicitConfiguration<String> implicit = new ImplicitConfiguration<>("Frodo", EXTERNAL);

        implicit.update(code -> code + ", Sam");
        implicit.update(code -> code + ", Pippin");

        assertEquals("Frodo, Sam, Pippin (external)", implicit.current());
    }

    // -------------------------------------------------------------------------
    // update
    // -------------------------------------------------------------------------

    @Test
    void givenChangeThatFails_whenUpdate_thenNothingChanged() {

        final ImplicitConfiguration<String> implicit = new ImplicitConfiguration<>("Frodo", EXTERNAL);
        final String before = implicit.current();

        assertThrows(NullPointerException.class, () -> implicit.update(code -> null));
        assertThrows(IllegalStateException.class, () -> implicit.update(code -> {
            throw new IllegalStateException();
        }));
        assertSame(before, implicit.current());
    }

    @Test
    void givenExternalThatFails_whenUpdate_thenNothingChanged() {

        final ImplicitConfiguration<String> implicit = new ImplicitConfiguration<>(
                "Frodo",
                code -> code.equals("Sauron") ? null : code
        );

        assertThrows(NullPointerException.class, () -> implicit.update(code -> "Sauron"));

        implicit.update(code -> code + ", Sam");

        assertEquals("Frodo, Sam", implicit.current());
    }

    @Test
    void givenUpdatesFromSeveralThreads_whenUpdate_thenNoneLost() throws Exception {

        final int threads = 8;
        final int updates = 500;
        final ImplicitConfiguration<Integer> implicit = new ImplicitConfiguration<>(0, UnaryOperator.identity());
        final CountDownLatch start = new CountDownLatch(1);

        try (ExecutorService executor = Executors.newFixedThreadPool(threads)) {

            final List<Future<?>> futures = new ArrayList<>();

            for (int i = 0; i < threads; i++) {
                futures.add(executor.submit(() -> {

                    start.await();

                    for (int j = 0; j < updates; j++) {
                        implicit.update(count -> count + 1);
                    }

                    return null;
                }));
            }

            start.countDown();

            for (final Future<?> future : futures) {
                future.get();
            }
        }

        assertEquals(threads * updates, implicit.current());
    }

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    @Test
    void givenNull_whenCreate_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> new ImplicitConfiguration<>(null, EXTERNAL));
        assertThrows(NullPointerException.class, () -> new ImplicitConfiguration<>("Frodo", null));
        assertThrows(NullPointerException.class, () -> new ImplicitConfiguration<>("Frodo", code -> null));
    }
}
