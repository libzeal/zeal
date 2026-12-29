package io.github.libzeal.zeal.logic.describe;

import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import io.github.libzeal.zeal.logic.describe.Description.Secret;
import io.github.libzeal.zeal.logic.describe.Description.Sequence;
import io.github.libzeal.zeal.logic.describe.Description.Text;
import org.junit.jupiter.api.Test;

import java.util.AbstractCollection;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class DescriptionTest {

    // ------------------------------------------------------------------------
    // Description.Text
    // ------------------------------------------------------------------------

    @Test
    void givenText_whenOf_thenWholeTextWithNothingOmitted() {
        assertEquals(new Text("OPEN", 0, String.class), Text.of("OPEN"));
    }

    @Test
    void givenTextAtMaximumLength_whenOf_thenWholeTextWithNothingOmitted() {

        final String text = "a".repeat(CaptureLimits.MAX_LENGTH);

        assertEquals(new Text(text, 0, String.class), Text.of(text));
    }

    @Test
    void givenTextOverMaximumLength_whenOf_thenCappedAndOmittedCharactersCounted() {

        final Text description = Text.of("a".repeat(20_000));

        assertEquals(CaptureLimits.MAX_LENGTH + 3, description.toString().length());
        assertTrue(description.toString().endsWith("a..."));
        assertEquals(20_000 - CaptureLimits.MAX_LENGTH, description.omitted());
        assertTrue(description.isTruncated());
    }


    @Test
    void givenNegativeOmitted_whenConstructed_thenExceptionThrown() {
        assertThrows(IllegalArgumentException.class, () -> new Text("a", -1, String.class));
    }

    // ------------------------------------------------------------------------
    // Description.Sequence
    // ------------------------------------------------------------------------

    @Test
    void givenCollection_whenSequenceOf_thenEachElementDescribed() {
        assertEquals(
                new Sequence(List.of(Text.of("a"), Text.of("b")), 0, List.of("a", "b").getClass()),
                Sequence.of(List.of("a", "b"))
        );
    }

    @Test
    void givenNullElement_whenSequenceOf_thenNullPlaceholderDescribed() {
        assertEquals("[a, (null)]", Sequence.of(Arrays.asList("a", null)).toString());
    }

    @Test
    void givenEmptyCollection_whenToString_thenEmptyBrackets() {
        assertEquals("[]", Sequence.of(List.of()).toString());
    }

    @Test
    void givenNestedCollection_whenSequenceOf_thenNestedSequenceDescribed() {

        final Sequence sequence = Sequence.of(List.of(List.of(1, 2), List.of(3)));

        assertInstanceOf(Sequence.class, sequence.elements().getFirst());
        assertEquals("[[1, 2], [3]]", sequence.toString());
    }

    @Test
    void givenOmittedElements_whenToString_thenEllipsisAppended() {
        assertEquals("[a, b, ...]", new Sequence(List.of(Text.of("a"), Text.of("b")), 3, List.class).toString());
    }

    @Test
    void givenOmittedElements_whenIsTruncated_thenTrue() {
        assertTrue(new Sequence(List.of(Text.of("a")), 1, List.class).isTruncated());
        assertFalse(new Sequence(List.of(Text.of("a")), 0, List.class).isTruncated());
    }

    @Test
    void givenNegativeOmittedElements_whenSequenceConstructed_thenExceptionThrown() {
        assertThrows(IllegalArgumentException.class, () -> new Sequence(List.of(), -1, List.class));
    }

    @Test
    void givenNullCollection_whenSequenceOf_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Sequence.of(null));
    }

    // ------------------------------------------------------------------------
    // Description.Map
    // ------------------------------------------------------------------------

    @Test
    void givenMap_whenMapOf_thenEachEntryDescribed() {

        final java.util.Map<String, Integer> map = new LinkedHashMap<>();
        map.put("a", 1);
        map.put("b", 2);

        assertEquals(
                new Description.Map(
                        List.of(
                                new Description.Map.Entry(Text.of("a"), Text.of(1)),
                                new Description.Map.Entry(Text.of("b"), Text.of(2))
                        ),
                        0,
                        LinkedHashMap.class
                ),
                Description.Map.of(map)
        );
    }

    @Test
    void givenMap_whenToString_thenEntriesInBraces() {

        final java.util.Map<String, List<Integer>> map = new LinkedHashMap<>();
        map.put("a", List.of(1, 2));
        map.put("b", List.of());

        assertEquals("{a=[1, 2], b=[]}", Description.Map.of(map).toString());
    }

    @Test
    void givenOmittedEntries_whenToString_thenEllipsisAppended() {

        final Description.Map map = new Description.Map(
                List.of(new Description.Map.Entry(Text.of("a"), Text.of(1))),
                4,
                Map.class
        );

        assertEquals("{a=1, ...}", map.toString());
        assertTrue(map.isTruncated());
    }

    @Test
    void givenNegativeOmittedEntries_whenMapConstructed_thenExceptionThrown() {
        assertThrows(IllegalArgumentException.class, () -> new Description.Map(List.of(), -1, Map.class));
    }

    @Test
    void givenNullKey_whenEntryConstructed_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> new Description.Map.Entry(null, Text.of(1)));
    }

    // ------------------------------------------------------------------------
    // Description.Text#of
    // ------------------------------------------------------------------------

    @Test
    void givenNull_whenTextOf_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Text.of(null));
    }

    // ------------------------------------------------------------------------
    // Description.Null
    // ------------------------------------------------------------------------

    @Test
    void givenNull_whenOf_thenNullReturned() {
        assertEquals(new Description.Null(), Description.of(null));
    }

    @Test
    void givenNull_whenToString_thenNullPlaceholderReturned() {
        assertEquals("(null)", new Description.Null().toString());
    }

    @Test
    void givenNullElement_whenOf_thenElementIsNull() {
        assertEquals(
                new Sequence(List.of(Text.of("Frodo"), new Description.Null()), 0, Arrays.asList("Frodo", null).getClass()),
                Description.of(Arrays.asList("Frodo", null))
        );
    }

    @Test
    void givenNullKeyAndValue_whenOf_thenKeyAndValueAreNull() {

        final Map<String, String> map = new LinkedHashMap<>();
        map.put(null, null);

        assertEquals(
                new Description.Map(
                        List.of(new Description.Map.Entry(new Description.Null(), new Description.Null())),
                        0,
                        LinkedHashMap.class
                ),
                Description.of(map)
        );
    }

    @Test
    void givenNullAtMaximumDepth_whenOf_thenNullReturned() {

        final List<List<List<Object>>> nested = List.of(List.of(Arrays.asList((Object) null)));

        assertEquals("[[[(null)]]]", Description.of(nested).toString());
    }

    // ------------------------------------------------------------------------
    // Types
    // ------------------------------------------------------------------------

    @Test
    void givenValue_whenOf_thenTypeRecorded() {

        final Object unprintable = new Object() {
            @Override
            public String toString() {
                throw new IllegalStateException();
            }
        };

        assertEquals(Integer.class, ((Text) Description.of(1)).type());
        assertEquals(unprintable.getClass(), ((Text) Description.of(unprintable)).type());
        assertEquals(ArrayList.class, ((Sequence) Description.of(new ArrayList<>())).type());
        assertEquals(int[].class, ((Sequence) Description.of(new int[]{1})).type());
        assertEquals(String[].class, ((Sequence) Description.of(new String[]{"Frodo"})).type());
        assertEquals(LinkedHashMap.class, ((Description.Map) Description.of(new LinkedHashMap<>())).type());
    }

    @Test
    void givenNullType_whenConstructed_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> new Text("Frodo", 0, null));
        assertThrows(NullPointerException.class, () -> new Sequence(List.of(), 0, null));
        assertThrows(NullPointerException.class, () -> new Description.Map(List.of(), 0, null));
    }

    // ------------------------------------------------------------------------
    // Description.Negated
    // ------------------------------------------------------------------------

    @Test
    void givenNegatedText_whenToString_thenWrappedInNot() {
        assertEquals("not[Mordor]", new Description.Negated(Text.of("Mordor")).toString());
    }

    @Test
    void givenNegatedTextWithOmittedCharacters_whenToString_thenEllipsisInsideNot() {
        assertEquals("not[Mor...]", new Description.Negated(new Text("Mor", 3, String.class)).toString());
    }

    @Test
    void givenNegatedSequence_whenToString_thenSequenceWrappedInNot() {
        assertEquals("not[[Frodo, Sam]]", new Description.Negated(Description.of(List.of("Frodo", "Sam"))).toString());
    }

    @Test
    void givenNullNegatedDescription_whenNegated_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> new Description.Negated(null));
    }

    @Test
    void givenObject_whenTextOf_thenToStringReturned() {
        assertEquals("foo", Text.of("foo").toString());
    }

    @Test
    void givenObjectArray_whenTextOf_thenElementsReturned() {
        assertEquals("[foo, null]", Text.of(new String[]{"foo", null}).toString());
    }

    @Test
    void givenEmptyArray_whenTextOf_thenEmptyBracketsReturned() {
        assertEquals("[]", Text.of(new String[0]).toString());
    }

    @Test
    void givenPrimitiveArray_whenTextOf_thenElementsReturned() {
        assertEquals("[1, 2]", Text.of(new int[]{1, 2}).toString());
        assertEquals("[true, false]", Text.of(new boolean[]{true, false}).toString());
        assertEquals("[a, b]", Text.of(new char[]{'a', 'b'}).toString());
    }

    @Test
    void givenNestedArray_whenTextOf_thenNestedElementsReturned() {
        assertEquals("[[1], [2, 3]]", Text.of(new int[][]{{1}, {2, 3}}).toString());
        assertEquals("[[a], [b]]", Text.of(new Object[]{new String[]{"a"}, new String[]{"b"}}).toString());
    }

    @Test
    void givenVeryLongValue_whenTextOf_thenCappedWithEllipsis() {

        final String result = Text.of("a".repeat(20_000)).toString();

        assertEquals(10_003, result.length());
        assertTrue(result.endsWith("a..."));
    }

    @Test
    void givenValueWithNewline_whenTextOf_thenNewlineKept() {
        assertEquals("a\nb", Text.of("a\nb").toString());
    }

    // ------------------------------------------------------------------------
    // Description#of
    // ------------------------------------------------------------------------

    @Test
    void givenValue_whenOf_thenWholeTextWithNothingOmitted() {
        assertEquals(new Text("OPEN", 0, String.class), Description.of("OPEN"));
    }

    @Test
    void givenCollection_whenOf_thenSequenceReturned() {
        assertEquals(Description.Sequence.of(List.of(1, 2)), Description.of(List.of(1, 2)));
    }

    @Test
    void givenPrimitiveArray_whenOf_thenSequenceReturned() {
        assertEquals(new Sequence(List.of(Text.of(1), Text.of(2)), 0, int[].class), Description.of(new int[]{1, 2}));
    }

    @Test
    void givenObjectArray_whenOf_thenSequenceReturned() {
        assertEquals(new Sequence(List.of(Text.of("a"), Text.of("b")), 0, String[].class), Description.of(new String[]{"a", "b"}));
    }

    @Test
    void givenMap_whenOf_thenMapReturned() {
        assertEquals(Description.Map.of(java.util.Map.of("a", 1)), Description.of(java.util.Map.of("a", 1)));
    }

    @Test
    void givenNestingBeyondMaximumDepth_whenOf_thenDeepestOnlyCounted() {

        final Object nested = List.of(List.of(List.of(List.of(1))));

        final Description.Sequence first = (Description.Sequence) Description.of(nested);
        final Description.Sequence second = (Description.Sequence) first.elements().getFirst();
        final Description.Sequence third = (Description.Sequence) second.elements().getFirst();

        assertEquals(new Sequence(List.of(), 1, List.of(1).getClass()), third.elements().getFirst());
    }

    @Test
    void givenMoreElementsThanMaximum_whenOf_thenRemainingElementsCounted() {

        final List<Integer> elements = IntStream.range(0, 2_500).boxed().toList();

        final Description.Sequence sequence = (Description.Sequence) Description.of(elements);

        assertEquals(CaptureLimits.MAX_SEQUENCE_ELEMENTS, sequence.elements().size());
        assertEquals(2_500 - CaptureLimits.MAX_SEQUENCE_ELEMENTS, sequence.omitted());
    }

    @Test
    void givenElementsReachingMaximumLength_whenOf_thenRemainingElementsCounted() {

        final List<String> elements = IntStream.range(0, 30).mapToObj(i -> "x".repeat(1_000)).toList();

        final Description.Sequence sequence = (Description.Sequence) Description.of(elements);

        assertEquals(CaptureLimits.MAX_LENGTH / 1_000, sequence.elements().size());
        assertEquals(30 - CaptureLimits.MAX_LENGTH / 1_000, sequence.omitted());
    }

    @Test
    void givenLargeValues_whenSummaryOf_thenOmittedCounted() {

        final Sequence list = (Sequence) Description.summaryOf(Collections.nCopies(50, 1));
        final Sequence array = (Sequence) Description.summaryOf(new int[100]);
        final Description.Map map = (Description.Map) Description.summaryOf(
                IntStream.range(0, 30).boxed().collect(Collectors.toMap(i -> i, i -> i))
        );

        assertEquals(25, list.elements().size());
        assertEquals(25, list.omitted());
        assertEquals(25, array.elements().size());
        assertEquals(75, array.omitted());
        assertEquals(25, map.entries().size());
        assertEquals(5, map.omitted());
    }

    @Test
    void givenSingleElementOverMaximumLength_whenOf_thenElementStillDescribed() {

        final Description.Sequence sequence = (Description.Sequence) Description.of(List.of("x".repeat(20_000), "y"));

        assertEquals(1, sequence.elements().size());
        assertTrue(((Text) sequence.elements().getFirst()).isTruncated());
        assertEquals(1, sequence.omitted());
    }

    @Test
    void givenCollection_whenTextOf_thenOwnStringRepresentationUsed() {
        assertEquals("[a, null]", Text.of(java.util.Arrays.asList("a", null)).toString());
    }

    @Test
    void givenVeryLongValue_whenOf_thenCappedAndOmittedCharactersCounted() {

        final Text description = (Text) Description.of("a".repeat(20_000));

        assertEquals(10_003, description.toString().length());
        assertTrue(description.toString().endsWith("a..."));
        assertEquals(20_000 - 10_000, description.omitted());
    }

    @Test
    void givenLongText_whenOf_thenOnlyStartCapturedAndPlainTextEndsWithEllipsis() {

        final Text description = Text.of("a".repeat(20_000));

        assertEquals("a".repeat(CaptureLimits.MAX_LENGTH), description.captured());
        assertEquals(20_000 - CaptureLimits.MAX_LENGTH, description.omitted());
        assertEquals(description.captured() + "...", description.toString());
    }

    @Test
    void givenHugeCollectionsMapsAndArraysAtMaximumDepth_whenOf_thenOnlyCounted() {

        final Object nested = List.of(List.of(List.of(new HugeCollection(), Map.of(1, 2), new int[3], List.of())));

        final Sequence first = (Sequence) Description.of(nested);
        final Sequence second = (Sequence) first.elements().getFirst();
        final Sequence third = (Sequence) second.elements().getFirst();

        assertEquals("[[[[...], {...}, [...], []]]]", first.toString());
        assertEquals(new Sequence(List.of(), Integer.MAX_VALUE, HugeCollection.class), third.elements().getFirst());
    }

    /**
     * A collection that reports holding as many elements as possible, without
     * holding any, and fails if its string representation is used.
     */
    static final class HugeCollection extends AbstractCollection<Object> {

        @Override
        public Iterator<Object> iterator() {
            return Collections.emptyIterator();
        }

        @Override
        public int size() {
            return Integer.MAX_VALUE;
        }

        @Override
        public String toString() {
            throw new AssertionError("The string representation was used");
        }
    }

    @Test
    void givenPrimitiveArraysOfEveryType_whenTextOf_thenEachDescribedAsArray() {
        assertEquals("[1, 2]", Text.of(new long[]{1, 2}).toString());
        assertEquals("[1.5]", Text.of(new double[]{1.5}).toString());
        assertEquals("[2.5]", Text.of(new float[]{2.5f}).toString());
        assertEquals("[3]", Text.of(new short[]{3}).toString());
        assertEquals("[4]", Text.of(new byte[]{4}).toString());
        assertEquals("[5]", Text.of(new int[]{5}).toString());
        assertEquals("[a]", Text.of(new char[]{'a'}).toString());
        assertEquals("[true]", Text.of(new boolean[]{true}).toString());
        assertEquals("[Frodo]", Text.of(new Object[]{"Frodo"}).toString());
    }

    @Test
    void givenWholeText_whenIsTruncated_thenFalse() {
        assertFalse(Text.of("Frodo").isTruncated());
    }

    @Test
    void givenCutText_whenIsTruncated_thenTrue() {
        assertTrue(new Text("Frodo", 1, String.class).isTruncated());
    }

    @Test
    void givenWholeMap_whenIsTruncated_thenFalse() {
        assertFalse(((Description.Map) Description.of(Map.of("Frodo", 1))).isTruncated());
    }

    @Test
    void givenCutMap_whenIsTruncated_thenTrue() {
        assertTrue(new Description.Map(List.of(), 1, Map.class).isTruncated());
    }

    // ------------------------------------------------------------------------
    // Values that cannot be read
    // ------------------------------------------------------------------------

    private static Object withToString(final Supplier<String> toString) {
        return new Object() {
            @Override
            public String toString() {
                return toString.get();
            }
        };
    }

    private static Object failing() {
        return withToString(() -> {
            throw new IllegalStateException("lazy load failed");
        });
    }

    @Test
    void givenToStringThrows_whenOf_thenFailureDescribed() {
        assertEquals("(toString() failed: IllegalStateException)", Description.of(failing()).toString());
        assertEquals("(toString() failed: IllegalStateException)", Text.of(failing()).toString());
    }

    @Test
    void givenToStringOverflowsStack_whenOf_thenFailureDescribed() {

        final Object[] self = new Object[1];
        self[0] = withToString(() -> self[0].toString() + "!");

        assertEquals("(toString() failed: StackOverflowError)", Description.of(self[0]).toString());
    }

    @Test
    void givenToStringReturnsNull_whenOf_thenNullStringDescribed() {
        assertEquals("(toString() returned null)", Description.of(withToString(() -> null)).toString());
    }

    @Test
    void givenElementToStringThrows_whenOf_thenOtherElementsStillDescribed() {
        assertEquals(
                "[Frodo, (toString() failed: IllegalStateException), Sam]",
                Description.of(List.of("Frodo", failing(), "Sam")).toString()
        );
    }

    @Test
    void givenIteratorThrows_whenOf_thenFailureDescribed() {

        final Object unreadable = new AbstractCollection<>() {
            @Override
            public Iterator<Object> iterator() {
                throw new IllegalStateException("session closed");
            }

            @Override
            public int size() {
                return 1;
            }
        };

        assertEquals("(reading elements failed: IllegalStateException)", Description.of(unreadable).toString());
        assertEquals("[(reading elements failed: IllegalStateException)]", Description.of(List.of(unreadable)).toString());
    }

    // ------------------------------------------------------------------------
    // Description#summaryOf
    // ------------------------------------------------------------------------

    @Test
    void givenManyElements_whenSummaryOf_thenOnlyFirstElementsDescribed() {

        final Sequence summary = (Sequence) Description.summaryOf(IntStream.range(0, 100).boxed().toList());

        assertEquals(CaptureLimits.MAX_SUMMARY_ELEMENTS, summary.elements().size());
        assertEquals(100 - CaptureLimits.MAX_SUMMARY_ELEMENTS, summary.omitted());
    }

    @Test
    void givenFewElements_whenSummaryOf_thenSameAsOf() {
        assertEquals(Description.of(List.of(1, 2)), Description.summaryOf(List.of(1, 2)));
        assertEquals(Description.of(null), Description.summaryOf(null));
    }

    // ------------------------------------------------------------------------
    // Description#masked
    // ------------------------------------------------------------------------

    @Test
    void givenNull_whenMasked_thenUnchanged() {
        assertEquals(new Description.Null(), new Description.Null().masked());
    }

    @Test
    void givenSecret_whenMasked_thenUnchanged() {
        assertEquals(new Secret(), new Secret().masked());
        assertEquals("(secret)", new Secret().toString());
    }

    @Test
    void givenValue_whenMasked_thenSecret() {
        assertEquals(new Secret(), Description.of("mellon").masked());
        assertEquals(new Secret(), new Text("mel", 3, String.class).masked());
        assertEquals(new Secret(), Description.of(List.of("mellon", "friend")).masked());
        assertEquals(new Secret(), Description.of(Map.of("password", "mellon")).masked());
        assertEquals(new Secret(), Description.Diff.between("mellon", "melon").expected().masked());
    }

    @Test
    void givenPhrase_whenMasked_thenOnlyLiteralsKept() {
        assertEquals(
                "'(secret)' is not (secret) or (null)",
                Phrase.of("'")
                        .value("mellon")
                        .literal("' is not ")
                        .value(List.of("friend"))
                        .literal(" or ")
                        .value(null)
                        .masked()
                        .toString()
        );
    }

    @Test
    void givenPhraseWithAdjacentValues_whenMasked_thenCombined() {
        assertEquals(Phrase.of("is ").append(new Secret()), Phrase.of("is ").value("mel").value("lon").masked());
    }

    @Test
    void givenNegated_whenMasked_thenNegatedDescriptionMasked() {
        assertEquals("not[(secret)]", new Description.Negated(Text.of("mellon")).masked().toString());
        assertEquals("not[= (secret)]", new Description.Negated(Phrase.of("= ").value("mellon")).masked().toString());
        assertEquals("not[(null)]", new Description.Negated(new Description.Null()).masked().toString());
    }
}
