package io.github.libzeal.zeal.logic.format.text;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MarkedTextTest {

    private static final DiffContext.Markers MARKERS = new DiffContext.Markers("[-", "-]");

    // "Frodo [-of the-] Shire", with the change from position 7 to 17
    private static MarkedText frodo() {

        final MarkedText.Builder builder = new MarkedText.Builder(MARKERS, "\"", 1_000);

        builder.text("Frodo ", 0, 6);
        builder.open();
        builder.text("of the", 0, 6);
        builder.close();
        builder.text(" Shire", 0, 6);

        return builder.build();
    }

    @Test
    void givenParts_whenBuild_thenEscapedTextJoinsThem() {
        assertEquals("\"Frodo [-of the-] Shire\"", frodo().escaped());
        assertFalse(frodo().isCut());
    }

    @Test
    void givenPositionsAroundChange_whenBreakAtOrBefore_thenStartOfChangeForPositionsInsideIt() {

        final MarkedText text = frodo();

        assertEquals(6, text.breakAtOrBefore(6));
        assertEquals(7, text.breakAtOrBefore(7));
        assertEquals(7, text.breakAtOrBefore(8));
        assertEquals(7, text.breakAtOrBefore(11));
        assertEquals(7, text.breakAtOrBefore(16));
        assertEquals(17, text.breakAtOrBefore(17));
        assertEquals(0, text.breakAtOrBefore(0));
    }

    @Test
    void givenSeveralChanges_whenBreakAtOrBefore_thenEachChangeChecked() {

        final MarkedText.Builder builder = new MarkedText.Builder(MARKERS, "", 1_000);

        for (int i = 0; i < 10; i++) {
            builder.text("a b", 0, 3);
            builder.open();
            builder.text("c d", 0, 3);
            builder.close();
        }

        final MarkedText text = builder.build();

        // Each repetition is 10 characters long, with its change from 3 to 10
        for (int i = 0; i < 10; i++) {
            assertEquals(10 * i + 1, text.breakAtOrBefore(10 * i + 1));
            assertEquals(10 * i + 3, text.breakAtOrBefore(10 * i + 6));
        }
    }

    @Test
    void givenPosition_whenCharactersAfter_thenOnlyCharactersOfStringCounted() {

        final MarkedText text = frodo();

        assertEquals(18, text.charactersAfter(0));
        assertEquals(12, text.charactersAfter(7));
        assertEquals(9, text.charactersAfter(12));
        assertEquals(6, text.charactersAfter(16));
        assertEquals(0, text.charactersAfter(text.escaped().length()));
    }

    @Test
    void givenEscapedCharacterNotShown_whenCharactersAfter_thenCountedAsOneCharacter() {

        final MarkedText.Builder builder = new MarkedText.Builder(MARKERS, "", 1_000);

        builder.text("a\tb", 0, 3);

        final MarkedText text = builder.build();

        assertEquals("a\\tb", text.escaped());
        assertEquals(2, text.charactersAfter(1));
        assertEquals(1, text.charactersAfter(3));
    }

    @Test
    void givenEllipsis_whenCharactersAfter_thenEllipsisCountsCharactersLeftOutUnlessShownWhole() {

        final MarkedText.Builder builder = new MarkedText.Builder(MARKERS, "", 1_000);

        builder.text("ab", 0, 2);
        builder.omitted(100, true);
        builder.omitted(50, false);
        builder.text("cd", 0, 2);

        final MarkedText text = builder.build();

        assertEquals("ab...cd", text.escaped());
        assertEquals(152, text.charactersAfter(2));
        assertEquals(152, text.charactersAfter(4));
        assertEquals(2, text.charactersAfter(5));
    }

    @Test
    void givenEmptyPart_whenText_thenNothingWritten() {

        final MarkedText.Builder builder = new MarkedText.Builder(MARKERS, "", 1_000);

        builder.text("Frodo", 2, 2);

        assertEquals("", builder.build().escaped());
        assertEquals(0, builder.build().charactersAfter(0));
    }

    @Test
    void givenTextPastReach_whenBuild_thenTextCutAtReachAndRestCounted() {

        final MarkedText.Builder builder = new MarkedText.Builder(MARKERS, "\"", 10);

        builder.text("Frodo ", 0, 6);
        builder.open();
        builder.text("Baggins of the Shire", 0, 20);
        builder.close();
        builder.omitted(100, true);
        builder.text("went", 0, 4);

        final MarkedText text = builder.build();

        // The quote and the marker take 3 characters of the reach, so only 1
        // character of the change is escaped, and the closing quote is left out
        assertEquals("\"Frodo [-B", text.escaped());
        assertTrue(text.isCut());
        assertEquals(19 + 100 + 4, text.charactersAfter(text.escaped().length()));
        assertEquals(1 + 19 + 100 + 4, text.charactersAfter(9));
    }

    @Test
    void givenChangeCutAtReach_whenBreakAtOrBefore_thenChangeEndsAtEndOfText() {

        final MarkedText.Builder builder = new MarkedText.Builder(MARKERS, "", 10);

        builder.text("ab", 0, 2);
        builder.open();
        builder.text("c d e f g h i j", 0, 15);
        builder.close();

        final MarkedText text = builder.build();

        assertEquals("ab[-c d e ", text.escaped());
        assertEquals(2, text.breakAtOrBefore(2));
        assertEquals(2, text.breakAtOrBefore(6));
        assertEquals(2, text.breakAtOrBefore(9));
    }

    @Test
    void givenCharacterAcrossReach_whenBuild_thenCharacterNotSplit() {

        final MarkedText.Builder builder = new MarkedText.Builder(MARKERS, "", 3);

        builder.text("ab\uD83D\uDE00c", 0, 5);

        final MarkedText text = builder.build();

        assertEquals("ab", text.escaped());
        assertEquals(3, text.charactersAfter(2));
    }

    @Test
    void givenNoRoomLeft_whenText_thenNothingWrittenAndAllCounted() {

        final MarkedText.Builder builder = new MarkedText.Builder(MARKERS, "\"", 1);

        builder.text("Frodo", 0, 5);

        assertEquals("\"", builder.build().escaped());
        assertEquals(5, builder.build().charactersAfter(1));
    }
}
