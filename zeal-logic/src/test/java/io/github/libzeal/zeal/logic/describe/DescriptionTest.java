package io.github.libzeal.zeal.logic.describe;

import io.github.libzeal.zeal.logic.describe.Description.Text;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DescriptionTest {

    @Test
    void givenText_whenOf_thenWholeTextWithNothingOmitted() {
        assertEquals(new Text("OPEN", 0), Text.of("OPEN"));
    }

    @Test
    void givenTextAtMaximumLength_whenOf_thenWholeTextWithNothingOmitted() {

        final String text = "a".repeat(CaptureLimits.MAX_LENGTH);

        assertEquals(new Text(text, 0), Text.of(text));
    }

    @Test
    void givenTextOverMaximumLength_whenOf_thenCappedAndOmittedCharactersCounted() {

        final Text description = Text.of("a".repeat(20_000));

        assertEquals(CaptureLimits.MAX_LENGTH, description.text().length());
        assertTrue(description.text().endsWith("a..."));
        assertEquals(20_000 - 9_997, description.omitted());
        assertTrue(description.isTruncated());
    }

    @Test
    void givenNullText_whenOf_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Text.of(null));
    }

    @Test
    void givenNegativeOmitted_whenConstructed_thenExceptionThrown() {
        assertThrows(IllegalArgumentException.class, () -> new Text("a", -1));
    }
}
