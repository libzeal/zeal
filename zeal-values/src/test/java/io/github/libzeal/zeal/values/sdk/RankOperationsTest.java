package io.github.libzeal.zeal.values.sdk;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.BiPredicate;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RankOperationsTest {

    // -------------------------------------------------------------------------
    // natural
    // -------------------------------------------------------------------------

    @Test
    void whenNatural_thenOrderOfCompareToUsed() {

        final RankOperations<String> natural = RankOperations.natural();

        assertEquals(List.of(false, false, true), compareMerry(natural::lt));
    }

    // -------------------------------------------------------------------------
    // gt
    // -------------------------------------------------------------------------

    @Test
    void whenGt_thenTrueIfGreater() {
        assertEquals(List.of(true, false, false), compareMerry(new ByText()::gt));
    }

    // -------------------------------------------------------------------------
    // gte
    // -------------------------------------------------------------------------

    @Test
    void whenGte_thenTrueIfGreaterOrEqual() {
        assertEquals(List.of(true, true, false), compareMerry(new ByText()::gte));
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    // Results for Merry compared to Frodo, Merry, and Pippin
    private static List<Boolean> compareMerry(final BiPredicate<String, String> operation) {
        return Stream.of("Frodo", "Merry", "Pippin")
                .map(other -> operation.test("Merry", other))
                .toList();
    }

    // Uses the default operations
    private record ByText() implements RankOperations<String> {

        @Override
        public boolean lt(final String a, final String b) {
            return a.compareTo(b) < 0;
        }

        @Override
        public boolean lte(final String a, final String b) {
            return a.compareTo(b) <= 0;
        }
    }
}
