package io.github.libzeal.zeal.values.collection;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ListOperationsTest {

    private static final ListOperations<String> OPERATIONS = new ListOperations<>();
    private static final List<String> HOBBITS = List.of("Frodo", "Sam", "Frodo");

    // -------------------------------------------------------------------------
    // lastElement
    // -------------------------------------------------------------------------

    @Test
    void givenElements_whenLastElement_thenLastFound() {
        assertTrue(OPERATIONS.lastElement(List.of("Frodo", "Sam"), "Sam").matches("Sam"));
    }

    @Test
    void givenEmptyList_whenLastElement_thenMissing() {
        assertTrue(OPERATIONS.lastElement(List.of(), "Sam").isMissing());
    }

    // -------------------------------------------------------------------------
    // atIndex
    // -------------------------------------------------------------------------

    @Test
    void givenIndexWithinBounds_whenAtIndex_thenElementFound() {
        assertTrue(OPERATIONS.atIndex(HOBBITS, 1, "Sam").matches("Sam"));
    }

    @ParameterizedTest
    @ValueSource(ints = { -1, 3 })
    void givenIndexOutOfBounds_whenAtIndex_thenMissing(final int index) {
        assertTrue(OPERATIONS.atIndex(HOBBITS, index, "Sam").isMissing());
    }

    // -------------------------------------------------------------------------
    // indexOf
    // -------------------------------------------------------------------------

    @Test
    void givenRepeatedElement_whenIndexOf_thenFirstIndex() {
        assertEquals(0, OPERATIONS.indexOf(HOBBITS, "Frodo"));
    }

    @Test
    void givenNullAndListThatRejectsNull_whenIndexOf_thenNotFound() {
        assertEquals(-1, OPERATIONS.indexOf(HOBBITS, null));
    }

    @Test
    void givenElementAndListThatThrows_whenIndexOf_thenExceptionThrown() {

        final List<String> throwing = new ThrowingList();

        assertThrows(NullPointerException.class, () -> OPERATIONS.indexOf(throwing, "Frodo"));
    }

    // -------------------------------------------------------------------------
    // lastIndexOf
    // -------------------------------------------------------------------------

    @Test
    void givenRepeatedElement_whenLastIndexOf_thenLastIndex() {
        assertEquals(2, OPERATIONS.lastIndexOf(HOBBITS, "Frodo"));
    }

    @Test
    void givenNullAndListThatRejectsNull_whenLastIndexOf_thenNotFound() {
        assertEquals(-1, OPERATIONS.lastIndexOf(HOBBITS, null));
    }

    @Test
    void givenElementAndListThatThrows_whenLastIndexOf_thenExceptionThrown() {

        final List<String> throwing = new ThrowingList();

        assertThrows(NullPointerException.class, () -> OPERATIONS.lastIndexOf(throwing, "Frodo"));
    }
}
