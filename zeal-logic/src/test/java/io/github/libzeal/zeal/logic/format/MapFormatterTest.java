package io.github.libzeal.zeal.logic.format;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MapFormatterTest {

    @Test
    void givenKeyAndValue_whenStringifyEntry_thenEntryShown() {
        assertEquals("entry[a=1]", MapFormatter.stringifyEntry("a", 1));
    }

    @Test
    void givenNullKeyAndValue_whenStringifyEntry_thenNullPlaceholdersShown() {
        assertEquals("entry[(null)=(null)]", MapFormatter.stringifyEntry(null, null));
    }

    @Test
    void givenLongValue_whenStringifyEntry_thenValueKept() {
        assertEquals("entry[a=" + "x".repeat(80) + "]", MapFormatter.stringifyEntry("a", "x".repeat(80)));
    }

    @Test
    void givenLongValue_whenAbbreviateEntry_thenValueShortened() {
        assertEquals("entry[a=" + "x".repeat(47) + "...]", MapFormatter.abbreviateEntry("a", "x".repeat(80)));
    }
}
