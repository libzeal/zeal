package io.github.libzeal.zeal.logic.describe;

import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LookAlikeTest {

    private static void assertFound(
            final String desired,
            final String found,
            final Iterable<?> desiredValues,
            final Iterable<?> candidates
    ) {

        final LookAlike lookAlike = LookAlike.find(desiredValues, candidates).orElseThrow();

        assertEquals(desired, lookAlike.desired().toString());
        assertEquals(found, lookAlike.found().toString());
    }

    private static void assertNotFound(final Iterable<?> desired, final Iterable<?> candidates) {
        assertEquals(Optional.empty(), LookAlike.find(desired, candidates));
    }

    // -------------------------------------------------------------------------
    // find
    // -------------------------------------------------------------------------

    @Test
    void givenSameTextAndDifferentTypes_whenFind_thenBothTypesNamed() {
        assertFound("1 (Integer)", "1 (Long)", List.of(1), List.of(2L, 1L));
        assertFound("1 (String)", "1 (Integer)", List.of("1"), List.of(1));
        assertFound("[1] (List)", "[1] (Set)", List.of(List.of(1)), List.of(Set.of(1)));
    }

    @Test
    void givenSeveralDesired_whenFind_thenFirstWithLookAlikeFound() {
        assertFound("2 (Integer)", "2 (Long)", List.of(9, 2, 1), List.of(1L, 2L));
    }

    @Test
    void givenTypesWithSameSimpleName_whenFind_thenFullNamesShown() {
        assertFound(
                "One Ring (" + Shire.Ring.class.getName() + ")",
                "One Ring (" + Mordor.Ring.class.getName() + ")",
                List.of(new Shire.Ring()),
                List.of(new Mordor.Ring())
        );
    }

    @Test
    void givenSameType_whenFind_thenNotFound() {
        assertNotFound(List.of(new Shire.Ring()), List.of(new Shire.Ring()));
    }

    @Test
    void givenDifferentText_whenFind_thenNotFound() {
        assertNotFound(List.of(1), List.of(2L, "Frodo"));
        assertNotFound(List.of(), List.of(1L));
        assertNotFound(List.of(1), List.of());
    }

    @Test
    void givenListsImplementedDifferently_whenFind_thenNotFound() {
        assertNotFound(List.of(List.of(1)), List.of(new LinkedList<>(List.of(1L))));
    }

    @Test
    void givenNulls_whenFind_thenIgnored() {
        assertNotFound(Arrays.asList((Object) null), List.of("(null)"));
        assertNotFound(List.of("(null)"), Arrays.asList((Object) null));
        assertFound("1 (Integer)", "1 (Long)", Arrays.asList(null, 1), Arrays.asList(null, 1L));
    }

    @Test
    void givenManyCandidates_whenFind_thenOnlyFirstAreCompared() {

        final List<Long> candidates = IntStream.rangeClosed(1, 1_001).mapToObj(i -> (long) i).toList();

        assertFound("1000 (Integer)", "1000 (Long)", List.of(1_000), candidates);
        assertNotFound(List.of(1_001), candidates);
    }

    @Test
    void givenManyDesired_whenFind_thenOnlyFirstAreCompared() {

        final List<Integer> desired = IntStream.rangeClosed(1, 26).boxed().toList();

        assertFound("25 (Integer)", "25 (Long)", desired, List.of(25L));
        assertNotFound(desired, List.of(26L));
    }

    @Test
    void givenCandidatesCannotBeRead_whenFind_thenNotFound() {

        final Iterable<Object> unreadable = () -> {
            throw new IllegalStateException("Already read");
        };

        assertNotFound(List.of(1), unreadable);
    }

    @Test
    void givenEndlessCandidates_whenFind_thenStops() {

        final Iterable<Long> endless = () -> new Iterator<>() {
            @Override
            public boolean hasNext() {
                return true;
            }

            @Override
            public Long next() {
                return 1L;
            }
        };

        assertNotFound(List.of(2), endless);
    }

    @Test
    void givenMapsImplementedDifferently_whenFind_thenNotFound() {
        assertNotFound(List.of(Map.of(1, "Frodo")), List.of(new TreeMap<>(Map.of(1L, "Frodo"))));
    }

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    @Test
    void givenNullPart_whenCreate_thenExceptionThrown() {

        final Phrase phrase = Phrase.of("Frodo");

        assertThrows(NullPointerException.class, () -> new LookAlike(null, phrase));
        assertThrows(NullPointerException.class, () -> new LookAlike(phrase, null));
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private static final class Shire {
        private static final class Ring {
            @Override
            public String toString() {
                return "One Ring";
            }
        }
    }

    private static final class Mordor {
        private static final class Ring {
            @Override
            public String toString() {
                return "One Ring";
            }
        }
    }
}
