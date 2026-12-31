package io.github.libzeal.zeal.logic.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class LazyConstantTest {

    // -------------------------------------------------------------------------
    // of
    // -------------------------------------------------------------------------

    @Test
    void givenNullFunction_whenOf_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> LazyConstant.of(null));
    }

    @Test
    void givenNotRequested_whenOf_thenNotComputed() {

        final AtomicInteger computations = new AtomicInteger();

        LazyConstant.of(computations::incrementAndGet);

        assertEquals(0, computations.get());
    }

    // -------------------------------------------------------------------------
    // get
    // -------------------------------------------------------------------------

    @Test
    void givenRequestedTwice_whenGet_thenComputedOnce() {

        final AtomicInteger computations = new AtomicInteger();
        final LazyConstant<Object> constant = LazyConstant.of(() -> {
            computations.incrementAndGet();
            return new Object();
        });

        assertSame(constant.get(), constant.get());
        assertEquals(1, computations.get());
    }

    @Test
    void givenNullComputed_whenGet_thenExceptionThrown() {

        final LazyConstant<Object> constant = LazyConstant.of(() -> null);

        assertThrows(NullPointerException.class, constant::get);
    }

    @Test
    void givenComputationFails_whenGetAgain_thenComputedAgain() {

        final AtomicInteger computations = new AtomicInteger();
        final LazyConstant<String> constant = LazyConstant.of(() -> {

            if (computations.incrementAndGet() == 1) {
                throw new IllegalStateException("first");
            }

            return "second";
        });

        assertThrows(IllegalStateException.class, constant::get);
        assertEquals("second", constant.get());
    }

    @Test
    @Timeout(30)
    void givenManyThreads_whenGet_thenComputedOnceAndSharedByAll() throws Exception {

        final int threads = 8;
        final AtomicInteger computations = new AtomicInteger();
        final CountDownLatch requesting = new CountDownLatch(threads);
        final LazyConstant<Object> constant = LazyConstant.of(() -> {

            computations.incrementAndGet();

            // Hold the computation until every thread is requesting the value
            try {
                requesting.await();
            }
            catch (final InterruptedException e) {
                throw new IllegalStateException(e);
            }

            return new Object();
        });

        try (ExecutorService executor = Executors.newFixedThreadPool(threads)) {

            final List<Future<Object>> results = new ArrayList<>();

            for (int i = 0; i < threads; i++) {
                results.add(executor.submit(() -> {
                    requesting.countDown();
                    return constant.get();
                }));
            }

            for (final Future<Object> result : results) {
                assertSame(constant.get(), result.get());
            }
        }

        assertEquals(1, computations.get());
    }
}
