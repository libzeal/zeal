package io.github.libzeal.zeal.values.sdk;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ObservedTest {

    // -------------------------------------------------------------------------
    // isMissing
    // -------------------------------------------------------------------------

    @Test
    void givenMissing_whenIsMissing_thenTrue() {

        final Observed<String> observed = Observed.missing();

        assertTrue(observed.isMissing());
        assertFalse(observed.isPresent());
    }

    // -------------------------------------------------------------------------
    // isPresent
    // -------------------------------------------------------------------------

    @Test
    void givenFound_whenIsPresent_thenTrue() {

        final Observed<String> observed = Observed.found("foo");

        assertTrue(observed.isPresent());
        assertFalse(observed.isMissing());
    }

    @Test
    void givenFoundNull_whenIsPresent_thenTrue() {

        final Observed<String> observed = Observed.found(null);

        assertTrue(observed.isPresent());
        assertFalse(observed.isMissing());
    }

    // -------------------------------------------------------------------------
    // matches
    // -------------------------------------------------------------------------

    @Test
    void givenFound_whenMatchesSameValue_thenTrue() {
        assertTrue(Observed.found("foo").matches("foo"));
    }

    @Test
    void givenFound_whenMatchesDifferentValue_thenFalse() {
        assertFalse(Observed.found("foo").matches("bar"));
    }

    @Test
    void givenFoundNull_whenMatchesNull_thenTrue() {
        assertTrue(Observed.<String>found(null).matches(null));
    }

    @Test
    void givenMissing_whenMatchesNull_thenFalse() {
        assertFalse(Observed.<String>missing().matches(null));
    }

    // -------------------------------------------------------------------------
    // orElse
    // -------------------------------------------------------------------------

    @Test
    void givenFound_whenOrElse_thenValueReturned() {
        assertEquals("foo", Observed.found("foo").orElse("other"));
    }

    @Test
    void givenFoundNull_whenOrElse_thenNullReturned() {
        assertNull(Observed.found(null).orElse("other"));
    }

    @Test
    void givenMissing_whenOrElse_thenOtherReturned() {
        assertEquals("other", Observed.missing().orElse("other"));
    }

    @Test
    void givenMissing_whenOrElseNull_thenNullReturned() {
        assertNull(Observed.missing().orElse(null));
    }

    // -------------------------------------------------------------------------
    // ifPresentOrElseGet
    // -------------------------------------------------------------------------

    @Test
    void givenFound_whenIfPresentOrElseGet_thenValueTransformed() {
        assertEquals(3, Observed.found("foo").ifPresentOrElseGet(String::length, () -> -1));
    }

    @Test
    void givenFoundNull_whenIfPresentOrElseGet_thenNullTransformed() {
        assertEquals("null", Observed.<String>found(null).ifPresentOrElseGet(String::valueOf, () -> "missing"));
    }

    @Test
    void givenMissing_whenIfPresentOrElseGet_thenElseSupplied() {
        assertEquals(-1, Observed.<String>missing().ifPresentOrElseGet(String::length, () -> -1));
    }
}
