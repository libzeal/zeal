package io.github.libzeal.zeal.logic.describe;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MapDescriberTest {

    @Test
    void givenKeyAndValue_whenInlineEntry_thenEntryShown() {
        assertEquals("entry[a=1]", MapDescriber.inlineEntry("a", 1));
    }

    @Test
    void givenNullKeyAndValue_whenInlineEntry_thenNullPlaceholdersShown() {
        assertEquals("entry[(null)=(null)]", MapDescriber.inlineEntry(null, null));
    }

    @Test
    void givenLongValue_whenInlineEntry_thenValueDescribedInFull() {
        assertEquals("entry[a=" + "x".repeat(80) + "]", MapDescriber.inlineEntry("a", "x".repeat(80)));
    }
}
