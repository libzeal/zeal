package io.github.libzeal.zeal.values.collection;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CollectionOperationsTest {

    private static final CollectionOperations<String, List<String>> OPERATIONS = new CollectionOperations<>();
    private static final List<String> HOBBITS = List.of("Frodo", "Sam", "Frodo");

    // -------------------------------------------------------------------------
    // size
    // -------------------------------------------------------------------------

    @Test
    void whenSize_thenNumberOfElements() {
        assertEquals(3, OPERATIONS.size(HOBBITS));
    }

    // -------------------------------------------------------------------------
    // includes
    // -------------------------------------------------------------------------

    @Test
    void givenElement_whenIncludes_thenTrue() {
        assertTrue(OPERATIONS.includes(HOBBITS, "Sam"));
    }

    @Test
    void givenMissingElement_whenIncludes_thenFalse() {
        assertFalse(OPERATIONS.includes(HOBBITS, "Gollum"));
    }

    @Test
    void givenNullAndCollectionThatRejectsNull_whenIncludes_thenFalse() {
        assertFalse(OPERATIONS.includes(HOBBITS, null));
    }

    @Test
    void givenElementAndCollectionThatThrows_whenIncludes_thenExceptionThrown() {

        final List<String> throwing = new ThrowingList();

        assertThrows(NullPointerException.class, () -> OPERATIONS.includes(throwing, "Frodo"));
    }

    // -------------------------------------------------------------------------
    // occurrences
    // -------------------------------------------------------------------------

    @Test
    void whenOccurrences_thenNumberOfEqualElements() {
        assertEquals(2, OPERATIONS.occurrences(HOBBITS, "Frodo"));
    }

    // -------------------------------------------------------------------------
    // findFirstSatisfying
    // -------------------------------------------------------------------------

    @Test
    void givenMatch_whenFindFirstSatisfying_thenFirstMatchFound() {
        assertTrue(OPERATIONS.findFirstSatisfying(HOBBITS, name -> name.length() == 3).matches("Sam"));
    }

    @Test
    void givenNoMatch_whenFindFirstSatisfying_thenMissing() {
        assertTrue(OPERATIONS.findFirstSatisfying(HOBBITS, String::isEmpty).isMissing());
    }

    // -------------------------------------------------------------------------
    // findFirstMatchIn
    // -------------------------------------------------------------------------

    @Test
    void givenIterable_whenFindFirstMatchIn_thenFirstMatchFound() {

        final Iterable<String> iterable = HOBBITS::iterator;

        assertTrue(CollectionOperations.findFirstMatchIn(iterable, name -> name.startsWith("S")).matches("Sam"));
    }
}
