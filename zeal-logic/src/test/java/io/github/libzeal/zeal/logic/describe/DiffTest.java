package io.github.libzeal.zeal.logic.describe;

import io.github.libzeal.zeal.logic.describe.Description.Diff;
import io.github.libzeal.zeal.logic.describe.Description.Diff.Added;
import io.github.libzeal.zeal.logic.describe.Description.Diff.Omitted;
import io.github.libzeal.zeal.logic.describe.Description.Diff.Removed;
import io.github.libzeal.zeal.logic.describe.Description.Diff.Same;
import io.github.libzeal.zeal.logic.describe.Description.Diff.Segment;
import io.github.libzeal.zeal.logic.describe.Description.Diff.Updated;
import org.junit.jupiter.api.Test;

import java.text.BreakIterator;
import java.util.List;
import java.util.OptionalInt;
import java.util.Random;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class DiffTest {

    // -------------------------------------------------------------------------
    // between
    // -------------------------------------------------------------------------

    @Test
    void givenEqualStrings_whenBetween_thenSingleUnchangedSegmentOnEachSide() {

        final Diff.Pair pair = Diff.between("same", "same");

        assertEquals(List.of(new Same("same")), pair.expected().segments());
        assertEquals(List.of(new Same("same")), pair.actual().segments());
        assertFalse(pair.expected().hasChanges());
        assertFalse(pair.actual().hasChanges());
    }

    @Test
    void givenEmptyStrings_whenBetween_thenNoSegments() {

        final Diff.Pair pair = Diff.between("", "");

        assertEquals(List.of(), pair.expected().segments());
        assertEquals(List.of(), pair.actual().segments());
    }

    @Test
    void givenMissingAndChangedCharacters_whenBetween_thenEachChangeMarked() {

        final Diff.Pair pair = Diff.between(
                "Hello, world! Welcome to the zeal library.",
                "Hello, wrld! Welcome to the Zeal library."
        );

        assertEquals(
                List.of(
                        new Same("Hello, w"),
                        new Removed("o"),
                        new Same("rld! Welcome to the "),
                        new Updated("z"),
                        new Same("eal library.")
                ),
                pair.expected().segments()
        );
        assertEquals(
                List.of(
                        new Same("Hello, w"),
                        new Same("rld! Welcome to the "),
                        new Updated("Z"),
                        new Same("eal library.")
                ),
                pair.actual().segments()
        );
    }

    @Test
    void givenInsertedCharacter_whenBetween_thenInsertionMarkedOnActualSideOnly() {

        final Diff.Pair pair = Diff.between("The cat sat on the mat", "The cat xsat on the mat");

        assertEquals(List.of(new Same("The cat "), new Same("sat on the mat")), pair.expected().segments());
        assertEquals(
                List.of(new Same("The cat "), new Added("x"), new Same("sat on the mat")),
                pair.actual().segments()
        );
    }

    @Test
    void givenChangesFewerThanMergeGapApart_whenBetween_thenChangesMerged() {

        final Diff.Pair pair = Diff.between("---------- a.b ----------", "---------- c.d ----------");

        assertEquals(
                List.of(new Same("---------- "), new Updated("a.b"), new Same(" ----------")),
                pair.expected().segments()
        );
        assertEquals(
                List.of(new Same("---------- "), new Updated("c.d"), new Same(" ----------")),
                pair.actual().segments()
        );
    }

    @Test
    void givenChangesMergeGapApart_whenBetween_thenChangesKeptSeparate() {
        assertEquals(
                List.of(
                        new Same("---------- "),
                        new Updated("a"),
                        new Same("...."),
                        new Updated("b"),
                        new Same(" ----------")
                ),
                Diff.between("---------- a....b ----------", "---------- c....d ----------")
                        .expected()
                        .segments()
        );
    }

    @Test
    void givenMostOfWordChanged_whenBetween_thenWholeWordMarked() {

        final Diff.Pair pair = Diff.between("the quick editor was here today", "the quick viewer was here today");

        assertEquals(
                List.of(new Same("the quick "), new Updated("editor"), new Same(" was here today")),
                pair.expected().segments()
        );
        assertEquals(
                List.of(new Same("the quick "), new Updated("viewer"), new Same(" was here today")),
                pair.actual().segments()
        );
    }

    @Test
    void givenMostOfValueChanged_whenBetween_thenWholeValueMarked() {

        final Diff.Pair pair = Diff.between("true", "false");

        assertEquals(List.of(new Updated("true")), pair.expected().segments());
        assertEquals(List.of(new Updated("false")), pair.actual().segments());
    }

    @Test
    void givenEmptyExpected_whenBetween_thenWholeActualAdded() {

        final Diff.Pair pair = Diff.between("", "abc");

        assertEquals(List.of(), pair.expected().segments());
        assertEquals(List.of(new Added("abc")), pair.actual().segments());
    }

    @Test
    void givenEmptyActual_whenBetween_thenWholeExpectedRemoved() {

        final Diff.Pair pair = Diff.between("abc", "");

        assertEquals(List.of(new Removed("abc")), pair.expected().segments());
        assertEquals(List.of(), pair.actual().segments());
    }

    @Test
    void givenControlCharacters_whenBetween_thenSegmentTextKeptAsItIs() {

        final Diff.Pair pair = Diff.between("line one \nline two", "line one \tline two");

        assertEquals(
                List.of(new Same("line one "), new Updated("\n"), new Same("line two")),
                pair.expected().segments()
        );
        assertEquals(
                List.of(new Same("line one "), new Updated("\t"), new Same("line two")),
                pair.actual().segments()
        );
    }

    @Test
    void givenControlCharacterAndItsEscapedForm_whenBetween_thenStillMarkedAsChanged() {

        final Diff.Pair pair = Diff.between("a\nb", "a\\nb");

        assertEquals(List.of(new Same("a"), new Updated("\n"), new Same("b")), pair.expected().segments());
        assertEquals(List.of(new Same("a"), new Updated("\\n"), new Same("b")), pair.actual().segments());
        assertTrue(pair.expected().hasChanges());
    }

    @Test
    void givenDifferentEmojiSharingHighSurrogate_whenBetween_thenSurrogatePairsKeptWhole() {

        final Diff.Pair pair = Diff.between("smile 😀 please", "smile 😁 please");

        assertEquals(List.of(new Same("smile "), new Updated("😀"), new Same(" please")), pair.expected().segments());
        assertEquals(List.of(new Same("smile "), new Updated("😁"), new Same(" please")), pair.actual().segments());
    }

    @Test
    void givenLongUnchangedTextAroundChange_whenBetween_thenUnchangedTextKeptWhole() {

        final String start = "The quick brown fox jumps over the lazy dog ";

        assertEquals(
                List.of(new Same(start), new Updated("far"), new Same(" and away")),
                Diff.between(start + "far and away", start + "low and away").expected().segments()
        );
    }

    @Test
    void givenUnchangedStartLongerThanMaximumLength_whenBetween_thenOnlyMaximumLengthBeforeChangeKept() {

        final String start = "a".repeat(100) + "-".repeat(CaptureLimits.MAX_LENGTH);

        assertEquals(
                List.of(
                        new Omitted(100),
                        new Same("-".repeat(CaptureLimits.MAX_LENGTH)),
                        new Updated("X"),
                        new Same(" end of the value")
                ),
                Diff.between(start + "X end of the value", start + "Y end of the value").expected().segments()
        );
    }

    @Test
    void givenUnchangedEndLongerThanMaximumLength_whenBetween_thenOnlyMaximumLengthAfterChangeKept() {

        final String end = "-".repeat(CaptureLimits.MAX_LENGTH) + "a".repeat(100);

        assertEquals(
                List.of(
                        new Same("start of the value "),
                        new Updated("Y"),
                        new Same("-".repeat(CaptureLimits.MAX_LENGTH)),
                        new Omitted(100)
                ),
                Diff.between("start of the value X" + end, "start of the value Y" + end).actual().segments()
        );
    }

    @Test
    void givenUnchangedTextBetweenChangesLongerThanTwiceMaximumLength_whenBetween_thenMaximumLengthAroundEachChangeKept() {

        final String kept = "-".repeat(CaptureLimits.MAX_LENGTH);
        final String between = kept + "a".repeat(100) + kept;
        final String padding = " and so on";

        assertEquals(
                List.of(
                        new Same(padding),
                        new Updated("X"),
                        new Same(kept),
                        new Omitted(100),
                        new Same(kept),
                        new Updated("X"),
                        new Same(padding)
                ),
                Diff.between(padding + "X" + between + "X" + padding, padding + "Y" + between + "Y" + padding)
                        .expected()
                        .segments()
        );
    }

    @Test
    void givenUnchangedTextBetweenChangesJustOverTwiceMaximumLength_whenBetween_thenSingleCharacterLeftOut() {

        final String kept = "-".repeat(CaptureLimits.MAX_LENGTH);

        assertEquals(
                List.of(new Updated("X"), new Same(kept), new Omitted(1), new Same(kept), new Updated("X")),
                Diff.between("X" + kept + "a" + kept + "X", "Y" + kept + "a" + kept + "Y").expected().segments()
        );
    }

    private static String randomLetters(final long seed, final int length) {

        final Random random = new Random(seed);
        final StringBuilder text = new StringBuilder(length);

        for (int i = 0; i < length; i++) {
            text.append((char) ('a' + random.nextInt(26)));
        }

        return text.toString();
    }

    @Test
    void givenVeryDifferentLongStrings_whenBetween_thenSingleChangeCappedAtMaximumLength() {

        final Diff.Pair pair = Diff.between(randomLetters(1, 30_000), randomLetters(2, 25_000));

        assertEquals(
                List.of(new Updated(randomLetters(1, CaptureLimits.MAX_LENGTH)), new Omitted(20_000)),
                pair.expected().segments()
        );
        assertEquals(
                List.of(new Updated(randomLetters(2, CaptureLimits.MAX_LENGTH)), new Omitted(15_000)),
                pair.actual().segments()
        );
    }

    @Test
    void givenLongEqualStrings_whenBetween_thenCappedAtMaximumLength() {

        final String text = "a".repeat(CaptureLimits.MAX_LENGTH + 500);

        assertEquals(
                List.of(new Same("a".repeat(CaptureLimits.MAX_LENGTH)), new Omitted(500)),
                Diff.between(text, text).expected().segments()
        );
    }

    @Test
    void givenLongStringsWithOneChange_whenBetween_thenStoredTextStaysSmall() {

        final String base = randomLetters(3, 1_000_000);
        final String changed = base.substring(0, 500_000) + "#" + base.substring(500_001);

        final Diff.Pair pair = Diff.between(base, changed);
        final int stored = pair.expected().toString().length() + pair.actual().toString().length();

        assertTrue(stored <= 4 * CaptureLimits.MAX_LENGTH + 20, () -> "Stored: " + stored);
    }

    @Test
    void givenLongStringsWithChangesFarApart_whenBetween_thenOnlyChangesMarked() {

        final String base = "Frodo Baggins of the Shire ".repeat(2_000);
        final String changed = "Frodo Boggins" + base.substring(13, base.length() - 10) + "the Shirt ";

        final Diff.Pair pair = Diff.between(base, changed);

        assertEquals(2, changes(pair.expected()), pair.toString());
        assertEquals(2, changes(pair.actual()), pair.toString());
    }

    @Test
    void givenLongRepeatingStringsTakingTooManyComparisons_whenBetween_thenSingleChange() {

        // Many alignments of a repeating string match for long stretches, so
        // finding these scattered changes would take too many comparisons
        final String base = "abc".repeat(333_334);
        final StringBuilder changed = new StringBuilder(base);

        for (int i = 0; i < 400; i++) {
            changed.setCharAt(1_000 + i * 2_400, 'X');
        }

        final Diff.Pair pair = Diff.between(base, changed.toString());

        assertEquals(1, changes(pair.expected()), pair.toString());
        assertEquals(1, changes(pair.actual()), pair.toString());
    }

    @Test
    void givenEmojiBetweenChanges_whenBetween_thenSurrogatePairsKeptWhole() {

        final Diff.Pair pair = Diff.between("\uD83D\uDE01\uD83D\uDE00a ", "\uD83D\uDE00");

        assertEquals("\uD83D\uDE01\uD83D\uDE00a ", pair.expected().toString());
        assertEquals("\uD83D\uDE00", pair.actual().toString());
    }

    private static void assertPairsWhole(final Diff diff) {
        for (final Segment segment : diff.segments()) {

            final String text = assertInstanceOf(Diff.Captured.class, segment).text();

            assertFalse(Character.isLowSurrogate(text.charAt(0)), diff::toString);
            assertFalse(Character.isHighSurrogate(text.charAt(text.length() - 1)), diff::toString);
        }
    }

    private static String randomText(final Random random, final String[] characters) {

        final StringBuilder text = new StringBuilder();
        final int length = random.nextInt(12);

        for (int i = 0; i < length; i++) {
            text.append(characters[random.nextInt(characters.length)]);
        }

        return text.toString();
    }

    @Test
    void givenRandomEmoji_whenBetween_thenTextKeptAndSurrogatePairsNeverSplit() {

        final String[] characters = {"\uD83D\uDE00", "\uD83D\uDE01", "a", " "};
        final Random random = new Random(42);

        for (int i = 0; i < 50_000; i++) {

            final String expected = randomText(random, characters);
            final String actual = randomText(random, characters);
            final Diff.Pair pair = Diff.between(expected, actual);

            assertEquals(expected, pair.expected().toString());
            assertEquals(actual, pair.actual().toString());
            assertPairsWhole(pair.expected());
            assertPairsWhole(pair.actual());
        }
    }

    @Test
    void givenAccentAdded_whenBetween_thenWholeLetterMarked() {

        final Diff.Pair pair = Diff.between("go cafe now", "go cafe\u0301 now");

        assertEquals(List.of(new Same("go caf"), new Updated("e"), new Same(" now")), pair.expected().segments());
        assertEquals(List.of(new Same("go caf"), new Updated("e\u0301"), new Same(" now")), pair.actual().segments());
    }

    @Test
    void givenDifferentFlags_whenBetween_thenWholeFlagMarked() {

        final String france = "\uD83C\uDDEB\uD83C\uDDF7";
        final String finland = "\uD83C\uDDEB\uD83C\uDDEE";
        final Diff.Pair pair = Diff.between("go " + france + " now", "go " + finland + " now");

        assertEquals(List.of(new Same("go "), new Updated(france), new Same(" now")), pair.expected().segments());
        assertEquals(List.of(new Same("go "), new Updated(finland), new Same(" now")), pair.actual().segments());
    }

    @Test
    void givenMostOfWordWithAccentsChanged_whenBetween_thenWholeWordMarked() {

        final Diff.Pair pair = Diff.between("the Eowyn rides", "the E\u0301owi\u0301n rides");

        assertEquals(List.of(new Same("the "), new Updated("Eowyn"), new Same(" rides")), pair.expected().segments());
        assertEquals(
                List.of(new Same("the "), new Updated("E\u0301owi\u0301n"), new Same(" rides")),
                pair.actual().segments()
        );
    }

    @Test
    void givenKeptTextStartingInsideCharacter_whenBetween_thenWholeCharacterLeftOut() {

        // The text kept before the change would start with the accent, so the
        // accent is left out along with its letter
        final String start = "a".repeat(30) + "e\u0301" + "b".repeat(CaptureLimits.MAX_LENGTH - 1);
        final Diff.Pair pair = Diff.between(start + "X", start + "Y");

        assertEquals(
                List.of(new Omitted(32), new Same("b".repeat(CaptureLimits.MAX_LENGTH - 1)), new Updated("X")),
                pair.expected().segments()
        );
    }

    @Test
    void givenKeptTextEndingInsideCharacter_whenBetween_thenWholeCharacterLeftOut() {

        // The text kept after the change would end between the letter and its
        // accent, so the letter is left out along with its accent
        final String end = "b".repeat(CaptureLimits.MAX_LENGTH - 1) + "e\u0301" + "a".repeat(30);
        final Diff.Pair pair = Diff.between("X" + end, "Y" + end);

        assertEquals(
                List.of(new Updated("X"), new Same("b".repeat(CaptureLimits.MAX_LENGTH - 1)), new Omitted(32)),
                pair.expected().segments()
        );
    }

    @Test
    void givenChangeEndingInsideCharacterAtMaximumLength_whenBetween_thenWholeCharacterLeftOut() {

        final String expected = "b".repeat(CaptureLimits.MAX_LENGTH - 1) + "e\u0301" + "b".repeat(30);
        final Diff.Pair pair = Diff.between(expected, "Gandalf the Grey");

        assertEquals(
                List.of(new Updated("b".repeat(CaptureLimits.MAX_LENGTH - 1)), new Omitted(32)),
                pair.expected().segments()
        );
    }

    private static void assertSegmentsOnCharacters(final String text, final Diff diff) {

        final BreakIterator characters = BreakIterator.getCharacterInstance();
        int position = 0;

        characters.setText(text);

        for (final Segment segment : diff.segments()) {

            position += switch (segment) {
                case final Omitted omitted -> omitted.count();
                case final Diff.Captured captured -> captured.text().length();
            };

            assertTrue(characters.isBoundary(position), () -> text + " -> " + diff);
        }
    }

    @Test
    void givenRandomCharactersThatJoin_whenBetween_thenSegmentsNeverSplitCharacter() {

        final String[] characters = {"e", "\u0301", "\uD83C\uDDEB", "\uD83C\uDDF7", "\uD83D\uDE00", "\u200D", "a", " "};
        final Random random = new Random(7);

        for (int i = 0; i < 20_000; i++) {

            final String expected = randomText(random, characters);
            final String actual = randomText(random, characters);
            final Diff.Pair pair = Diff.between(expected, actual);

            assertEquals(expected, pair.expected().toString());
            assertEquals(actual, pair.actual().toString());
            assertSegmentsOnCharacters(expected, pair.expected());
            assertSegmentsOnCharacters(actual, pair.actual());
        }
    }

    @Test
    void givenOnlyActualLongerThanMaximumLength_whenBetween_thenRestOfActualLeftOut() {

        final Diff.Pair pair = Diff.between("Gandalf the Grey", "b".repeat(CaptureLimits.MAX_LENGTH + 30));

        assertEquals(List.of(new Updated("Gandalf the Grey")), pair.expected().segments());
        assertEquals(
                List.of(new Updated("b".repeat(CaptureLimits.MAX_LENGTH)), new Omitted(30)),
                pair.actual().segments()
        );
    }

    @Test
    void givenChangeNextToUnderscore_whenBetween_thenUnderscoreIsPartOfWord() {

        final Diff.Pair pair = Diff.between("the a_xy ring of Sauron", "the a_zw ring of Sauron");

        assertEquals(
                List.of(new Same("the a_"), new Updated("xy"), new Same(" ring of Sauron")),
                pair.expected().segments()
        );
    }

    @Test
    void givenEqualStringsWithCharacterLongerThanMaximumLength_whenBetween_thenWholeCharacterOmitted() {

        final String text = "e" + "\u0301".repeat(CaptureLimits.MAX_LENGTH);

        assertEquals(List.of(new Omitted(text.length())), Diff.between(text, text).expected().segments());
    }

    @Test
    void givenRandomStrings_whenBetween_thenChangeBetweenUnchangedSegments() {

        final String[] characters = {"a", "b", " ", "\n", "e", "\u0301", "\uD83D\uDE00", "\u200D"};
        final Random random = new Random(25);

        for (int i = 0; i < 20_000; i++) {

            final Diff.Pair pair = randomPair(random, characters);
            final List<Integer> expected = positionsOfUnchanged(pair.expected());
            final List<Integer> actual = positionsOfUnchanged(pair.actual());

            for (int j = 1; j < expected.size(); j++) {

                final boolean expectedHasChange = expected.get(j) - expected.get(j - 1) > 1;
                final boolean actualHasChange = actual.get(j) - actual.get(j - 1) > 1;

                assertTrue(expectedHasChange || actualHasChange, pair.toString());
            }
        }
    }

    @Test
    void givenRandomStrings_whenBetween_thenSameNumberOfUnchangedSegmentsOnBothSides() {

        final String[] characters = {"a", "b", " ", "\n", "e", "\u0301", "\uD83D\uDE00", "\u200D"};
        final Random random = new Random(26);

        for (int i = 0; i < 20_000; i++) {

            final Diff.Pair pair = randomPair(random, characters);

            assertEquals(
                    positionsOfUnchanged(pair.expected()).size(),
                    positionsOfUnchanged(pair.actual()).size(),
                    pair.toString()
            );
        }
    }

    // Strings that share text at their start and end, so that they have unchanged
    // segments around the changes
    private static Diff.Pair randomPair(final Random random, final String[] characters) {

        final String start = randomText(random, characters);
        final String middle = randomText(random, characters);
        final String end = randomText(random, characters);

        return Diff.between(
                start + randomText(random, characters) + middle + end,
                start + middle + randomText(random, characters) + end
        );
    }

    private static List<Integer> positionsOfUnchanged(final Diff diff) {
        return IntStream.range(0, diff.segments().size())
                .filter(i -> diff.segments().get(i) instanceof Same)
                .boxed()
                .toList();
    }

    // -------------------------------------------------------------------------
    // toString
    // -------------------------------------------------------------------------

    @Test
    void givenPair_whenToString_thenTextOfEachString() {

        final Diff.Pair pair = Diff.between("the cat sat on the mat", "the cat sat on the hat");

        assertEquals("the cat sat on the mat", pair.expected().toString());
        assertEquals("the cat sat on the hat", pair.actual().toString());
    }

    @Test
    void givenOmittedSegments_whenToString_thenEllipsisInPlaceOfOmittedText() {

        final String prefix = "a".repeat(100) + "-".repeat(CaptureLimits.MAX_LENGTH);

        assertEquals(
                "..." + "-".repeat(CaptureLimits.MAX_LENGTH) + "X end of the value",
                Diff.between(prefix + "X end of the value", prefix + "Y end of the value").expected().toString()
        );
    }

    // -------------------------------------------------------------------------
    // hasChanges
    // -------------------------------------------------------------------------

    @Test
    void givenInsertionOnly_whenHasChanges_thenOnlyActualHasChanges() {

        final Diff.Pair pair = Diff.between("The cat sat on the mat", "The cat xsat on the mat");

        assertFalse(pair.expected().hasChanges());
        assertTrue(pair.actual().hasChanges());
    }

    @Test
    void givenEqualStringsLeftOutInPart_whenHasChanges_thenFalse() {

        final String text = "a".repeat(CaptureLimits.MAX_LENGTH + 30);

        assertFalse(Diff.between(text, text).expected().hasChanges());
    }

    // -------------------------------------------------------------------------
    // firstDiffIndex
    // -------------------------------------------------------------------------

    @Test
    void givenDifferentStrings_whenFirstDiffIndex_thenIndexOfFirstDifferenceOnBothSides() {

        final Diff.Pair pair = Diff.between("the quick editor", "the quick viewer");

        // The whole word is marked, but the first difference is at the 'e'/'v'
        assertEquals(OptionalInt.of(10), pair.expected().firstDiffIndex());
        assertEquals(OptionalInt.of(10), pair.actual().firstDiffIndex());
    }

    @Test
    void givenControlCharactersBeforeDifference_whenFirstDiffIndex_thenIndexInUnescapedString() {
        assertEquals(OptionalInt.of(4), Diff.between("a\nb\tX", "a\nb\tY").expected().firstDiffIndex());
    }

    @Test
    void givenEqualStrings_whenFirstDiffIndex_thenEmpty() {
        assertEquals(OptionalInt.empty(), Diff.between("same", "same").expected().firstDiffIndex());
    }

    @Test
    void givenMostlyChangedValues_whenFirstDiffIndex_thenIndexOfFirstDifference() {
        assertEquals(OptionalInt.of(3), Diff.between("abcdefgh", "abcXYZWV").expected().firstDiffIndex());
    }

    // -------------------------------------------------------------------------
    // isPair
    // -------------------------------------------------------------------------

    @Test
    void givenDescriptionsOfSamePair_whenIsPair_thenTrue() {

        final Diff.Pair pair = Diff.between("abc def", "abc xyz");

        assertTrue(Diff.isPair(pair.expected(), pair.actual()));
    }

    @Test
    void givenSwappedDescriptions_whenIsPair_thenFalse() {

        final Diff.Pair pair = Diff.between("abc def", "abc xyz");

        assertFalse(Diff.isPair(pair.actual(), pair.expected()));
    }

    @Test
    void givenDescriptionsOfDifferentPairs_whenIsPair_thenFalse() {

        final Diff.Pair first = Diff.between("abc def", "abc xyz");
        final Diff.Pair second = Diff.between("abc def", "abc xyz");

        assertFalse(Diff.isPair(first.expected(), second.actual()));
    }

    @Test
    void givenSameDescriptionTwice_whenIsPair_thenFalse() {

        final Diff.Pair pair = Diff.between("abc def", "abc xyz");

        assertFalse(Diff.isPair(pair.expected(), pair.expected()));
        assertFalse(Diff.isPair(pair.actual(), pair.actual()));
    }

    // -------------------------------------------------------------------------
    // equals
    // -------------------------------------------------------------------------

    @Test
    void givenEqualComparisons_whenEquals_thenEqualDespiteDifferentPairs() {

        final Diff.Pair first = Diff.between("abc def", "abc xyz");
        final Diff.Pair second = Diff.between("abc def", "abc xyz");

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertEquals(first.expected(), second.expected());
        assertNotEquals(first.expected(), first.actual());
    }

    @Test
    void givenSameInstance_whenEquals_thenEqual() {

        final Diff diff = Diff.between("abc def", "abc xyz").expected();

        assertEquals(diff, diff);
    }

    @Test
    void givenOtherObject_whenEquals_thenNotEqual() {
        assertNotEquals(Diff.between("abc def", "abc xyz").expected(), "abc def");
    }

    @Test
    void givenSameSegmentsAndDifferentFirstDiffIndex_whenEquals_thenNotEqual() {

        final Diff second = Diff.between("bc abc", "bc axy").expected();
        final Diff first = Diff.between("bc abc", "bc xyz").expected();

        assertEquals(first.segments(), second.segments());
        assertNotEquals(first, second);
    }

    // -------------------------------------------------------------------------
    // Constructors of segments and changes
    // -------------------------------------------------------------------------

    @Test
    void givenEmptyText_whenSegmentConstructed_thenExceptionThrown() {
        assertThrows(IllegalArgumentException.class, () -> new Same(""));
        assertThrows(IllegalArgumentException.class, () -> new Removed(""));
        assertThrows(IllegalArgumentException.class, () -> new Added(""));
        assertThrows(IllegalArgumentException.class, () -> new Updated(""));
    }

    @Test
    void givenNonPositiveCount_whenOmittedConstructed_thenExceptionThrown() {
        assertThrows(IllegalArgumentException.class, () -> new Omitted(0));
        assertThrows(IllegalArgumentException.class, () -> new Omitted(-1));
    }

    @Test
    void givenNegativeCount_whenCreateChanges_thenExceptionThrown() {
        assertThrows(IllegalArgumentException.class, () -> new Diff.Changes(-1, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new Diff.Changes(0, -1, 0));
        assertThrows(IllegalArgumentException.class, () -> new Diff.Changes(0, 0, -1));
    }

    // -------------------------------------------------------------------------
    // changes
    // -------------------------------------------------------------------------

    @Test
    void givenChangeOfSameLength_whenChanges_thenCharactersCountedAsChanged() {
        assertEquals(new Diff.Changes(0, 0, 1), Diff.between("the cat sat", "the cat sit").changes());
    }

    @Test
    void givenChangeLongerInActual_whenChanges_thenExtraCharactersCountedAsAdded() {
        assertEquals(new Diff.Changes(1, 0, 4), Diff.between("down from the door where", "down from the hills where").changes());
    }

    @Test
    void givenChangeLongerInExpected_whenChanges_thenExtraCharactersCountedAsRemoved() {
        assertEquals(new Diff.Changes(0, 1, 4), Diff.between("down from the hills where", "down from the door where").changes());
    }

    @Test
    void givenInsertionOnly_whenChanges_thenCountedAsAdded() {
        assertEquals(new Diff.Changes(5, 0, 0), Diff.between("", "Frodo").changes());
    }

    @Test
    void givenRemovalOnly_whenChanges_thenCountedAsRemoved() {
        assertEquals(new Diff.Changes(0, 5, 0), Diff.between("Frodo", "").changes());
    }

    @Test
    void givenSeveralChanges_whenChanges_thenEachCountedAndAdded() {
        assertEquals(
                new Diff.Changes(3, 1, 3),
                Diff.between(
                        "{\"fellowship\":[\"Frodo\",\"Sam\"],\"ring\":[1]}",
                        "{\"fellowship\":[\"Frodo\",\"Gollum\"],\"ring\":[]}"
                ).changes()
        );
    }

    @Test
    void givenEqualStrings_whenChanges_thenNothingCounted() {
        assertEquals(new Diff.Changes(0, 0, 0), Diff.between("Frodo", "Frodo").changes());
    }

    @Test
    void givenUnchangedTextLeftOut_whenChanges_thenLeftOutTextNotCounted() {

        final String start = "a".repeat(100) + "-".repeat(CaptureLimits.MAX_LENGTH);

        assertEquals(new Diff.Changes(0, 0, 1), Diff.between(start + "X", start + "Y").changes());
    }

    @Test
    void givenChangeCutWhenCaptured_whenChanges_thenWholeChangeCounted() {
        assertEquals(new Diff.Changes(0, 0, 15_000), Diff.between("x".repeat(15_000), "y".repeat(15_000)).changes());
    }

    @Test
    void givenDescriptionsOfDifferentPairs_whenChanges_thenExceptionThrown() {

        final Diff expected = Diff.between("Frodo", "Sam").expected();
        final Diff actual = Diff.between("Bilbo", "Gollum").actual();

        assertThrows(IllegalArgumentException.class, () -> Diff.changes(expected, actual));
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    // The number of segments that mark a change
    private static long changes(final Diff diff) {
        return diff.segments()
                .stream()
                .filter(segment -> !(segment instanceof Same || segment instanceof Omitted))
                .count();
    }
}
