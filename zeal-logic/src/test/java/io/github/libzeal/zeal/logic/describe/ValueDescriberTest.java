package io.github.libzeal.zeal.logic.describe;

import io.github.libzeal.zeal.logic.evaluation.Description;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class ValueDescriberTest {

    @Test
    void givenNull_whenStringify_thenNullPlaceholderReturned() {
        assertEquals("(null)", ValueDescriber.stringify(null));
    }

    @Test
    void givenObject_whenStringify_thenToStringReturned() {
        assertEquals("foo", ValueDescriber.stringify("foo"));
    }

    @Test
    void givenObjectArray_whenStringify_thenElementsReturned() {
        assertEquals("[foo, null]", ValueDescriber.stringify(new String[]{"foo", null}));
    }

    @Test
    void givenEmptyArray_whenStringify_thenEmptyBracketsReturned() {
        assertEquals("[]", ValueDescriber.stringify(new String[0]));
    }

    @Test
    void givenPrimitiveArray_whenStringify_thenElementsReturned() {
        assertEquals("[1, 2]", ValueDescriber.stringify(new int[]{1, 2}));
        assertEquals("[true, false]", ValueDescriber.stringify(new boolean[]{true, false}));
        assertEquals("[a, b]", ValueDescriber.stringify(new char[]{'a', 'b'}));
    }

    @Test
    void givenNestedArray_whenStringify_thenNestedElementsReturned() {
        assertEquals("[[1], [2, 3]]", ValueDescriber.stringify(new int[][]{{1}, {2, 3}}));
        assertEquals("[[a], [b]]", ValueDescriber.stringify(new Object[]{new String[]{"a"}, new String[]{"b"}}));
    }

    @Test
    void givenVeryLongValue_whenStringify_thenCappedWithEllipsis() {

        final String result = ValueDescriber.stringify("a".repeat(20_000));

        assertEquals(10_000, result.length());
        assertTrue(result.endsWith("a..."));
    }

    @Test
    void givenValueWithNewline_whenStringify_thenNewlineKept() {
        assertEquals("a\nb", ValueDescriber.stringify("a\nb"));
    }

    // ------------------------------------------------------------------------
    // ValueDescriber#describe
    // ------------------------------------------------------------------------

    @Test
    void givenValue_whenDescribe_thenWholeTextWithNothingOmitted() {
        assertEquals(new Description.Text("OPEN", 0), ValueDescriber.describe("OPEN"));
    }

    @Test
    void givenVeryLongValue_whenDescribe_thenCappedAndOmittedCharactersCounted() {

        final Description.Text description = ValueDescriber.describe("a".repeat(20_000));

        assertEquals(10_000, description.text().length());
        assertTrue(description.text().endsWith("a..."));
        assertEquals(20_000 - 9_997, description.omitted());
    }

    // ------------------------------------------------------------------------
    // ValueDescriber#abbreviate and ValueDescriber#quote
    // ------------------------------------------------------------------------

    @Test
    void givenValue_whenQuote_thenDescribedInQuotes() {
        assertEquals("'OPEN'", ValueDescriber.quote("OPEN"));
    }

    @Test
    void givenNull_whenAbbreviate_thenNullPlaceholderReturned() {
        assertEquals("(null)", ValueDescriber.abbreviate(null));
    }

    @Test
    void givenShortValue_whenAbbreviate_thenUnchanged() {
        assertEquals("OPEN", ValueDescriber.abbreviate("OPEN"));
    }

    @Test
    void givenNewlinesAndTabs_whenAbbreviate_thenKeptForFormattersToEscape() {
        assertEquals("a\nb\r\nc\td", ValueDescriber.abbreviate("a\nb\r\nc\td"));
    }

    @Test
    void givenLongRecordLikeValue_whenAbbreviate_thenDescribedInFull() {

        final String value = "Order[id=2, status=OPEN, customer=Customer[name=Alice Smith, email=alice@example.com]]";

        assertEquals(value, ValueDescriber.abbreviate(value));
    }

    @Test
    void givenVeryLongValue_whenAbbreviate_thenCappedWithEllipsis() {

        final String result = ValueDescriber.abbreviate("y".repeat(20_000));

        assertEquals(10_000, result.length());
        assertTrue(result.endsWith("y..."));
    }

    @Test
    void givenCollection_whenAbbreviate_thenOwnStringUsedWithoutIterating() {

        final List<Integer> list = new ArrayList<>(IntStream.rangeClosed(1, 50).boxed().toList()) {
            @Override
            public Iterator<Integer> iterator() {
                throw new UnsupportedOperationException("Collection should not be iterated");
            }

            @Override
            public String toString() {
                return "[1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18]";
            }
        };

        assertEquals("[1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18]", ValueDescriber.abbreviate(list));
    }

    @Test
    void givenLargePrimitiveArray_whenAbbreviate_thenRemainderCounted() {
        assertEquals(
                "[" + "0, ".repeat(25) + "...] (+75 more)",
                ValueDescriber.abbreviate(new int[100])
        );
    }

    @Test
    void givenNestedArray_whenAbbreviate_thenNestedElementsShown() {
        assertEquals("[[1], [2, 3]]", ValueDescriber.abbreviate(new int[][]{{1}, {2, 3}}));
    }

    @Test
    void givenLongArrayElements_whenAbbreviate_thenElementsDescribedInFull() {

        final String element = "z".repeat(80);

        assertEquals("[" + element + ", b]", ValueDescriber.abbreviate(new String[]{element, "b"}));
    }

    @Test
    void givenManyVeryLongArrayElements_whenAbbreviate_thenCappedWithEllipsis() {

        final String[] elements = IntStream.range(0, 25).mapToObj(i -> "x".repeat(1_000)).toArray(String[]::new);
        final String result = ValueDescriber.abbreviate(elements);

        assertEquals(10_000, result.length());
        assertTrue(result.endsWith("x..."));
    }

    @Test
    void givenArrayContainingItself_whenAbbreviate_thenDoesNotRecurseIndefinitely() {

        final Object[] array = new Object[1];
        array[0] = array;

        assertDoesNotThrow(() -> ValueDescriber.abbreviate(array));
    }
}
