package io.github.libzeal.zeal.logic.describe;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MapDescriberTest {

    @Test
    void givenKeyAndValue_whenStringifyEntry_thenEntryShown() {
        assertEquals("entry[a=1]", MapDescriber.stringifyEntry("a", 1));
    }

    @Test
    void givenNullKeyAndValue_whenStringifyEntry_thenNullPlaceholdersShown() {
        assertEquals("entry[(null)=(null)]", MapDescriber.stringifyEntry(null, null));
    }

    @Test
    void givenLongValue_whenStringifyEntry_thenValueKept() {
        assertEquals("entry[a=" + "x".repeat(80) + "]", MapDescriber.stringifyEntry("a", "x".repeat(80)));
    }

    @Test
    void givenLongValue_whenAbbreviateEntry_thenValueDescribedInFull() {
        assertEquals("entry[a=" + "x".repeat(80) + "]", MapDescriber.abbreviateEntry("a", "x".repeat(80)));
    }
}
