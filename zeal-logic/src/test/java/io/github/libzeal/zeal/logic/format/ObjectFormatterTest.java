package io.github.libzeal.zeal.logic.format;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class ObjectFormatterTest {

    @Test
    void givenNull_whenStringify_thenNullPlaceholderReturned() {
        assertEquals("(null)", ObjectFormatter.stringify(null));
    }

    @Test
    void givenObject_whenStringify_thenToStringReturned() {
        assertEquals("foo", ObjectFormatter.stringify("foo"));
    }

    @Test
    void givenObjectArray_whenStringify_thenElementsReturned() {
        assertEquals("[foo, null]", ObjectFormatter.stringify(new String[]{"foo", null}));
    }

    @Test
    void givenEmptyArray_whenStringify_thenEmptyBracketsReturned() {
        assertEquals("[]", ObjectFormatter.stringify(new String[0]));
    }

    @Test
    void givenPrimitiveArray_whenStringify_thenElementsReturned() {
        assertEquals("[1, 2]", ObjectFormatter.stringify(new int[]{1, 2}));
        assertEquals("[true, false]", ObjectFormatter.stringify(new boolean[]{true, false}));
        assertEquals("[a, b]", ObjectFormatter.stringify(new char[]{'a', 'b'}));
    }

    @Test
    void givenNestedArray_whenStringify_thenNestedElementsReturned() {
        assertEquals("[[1], [2, 3]]", ObjectFormatter.stringify(new int[][]{{1}, {2, 3}}));
        assertEquals("[[a], [b]]", ObjectFormatter.stringify(new Object[]{new String[]{"a"}, new String[]{"b"}}));
    }

    @Test
    void givenVeryLongValue_whenStringify_thenCappedWithEllipsis() {

        final String result = ObjectFormatter.stringify("a".repeat(20_000));

        assertEquals(10_000, result.length());
        assertTrue(result.endsWith("a..."));
    }

    @Test
    void givenValueWithNewline_whenStringify_thenNewlineKept() {
        assertEquals("a\nb", ObjectFormatter.stringify("a\nb"));
    }

    // ------------------------------------------------------------------------
    // ObjectFormatter#abbreviate
    // ------------------------------------------------------------------------

    @Test
    void givenNull_whenAbbreviate_thenNullPlaceholderReturned() {
        assertEquals("(null)", ObjectFormatter.abbreviate(null));
    }

    @Test
    void givenShortValue_whenAbbreviate_thenUnchanged() {
        assertEquals("OPEN", ObjectFormatter.abbreviate("OPEN"));
    }

    @Test
    void givenNewlinesAndTabs_whenAbbreviate_thenEscaped() {
        assertEquals("a\\nb\\r\\nc\\td", ObjectFormatter.abbreviate("a\nb\r\nc\td"));
    }

    @Test
    void givenFiftyCharacters_whenAbbreviate_thenUnchanged() {

        final String value = "a".repeat(50);

        assertEquals(value, ObjectFormatter.abbreviate(value));
    }

    @Test
    void givenLongRecordLikeValue_whenAbbreviate_thenCutAfterLastWholeFieldAndClosed() {

        final String value = "Order[id=2, status=OPEN, customer=Customer[name=Alice Smith, email=alice@example.com]]";

        assertEquals("Order[id=2, status=OPEN, ...]", ObjectFormatter.abbreviate(value));
    }

    @Test
    void givenLongValueWithoutFields_whenAbbreviate_thenCutAtLimitAndClosed() {

        final String value = "Order[description=" + "x".repeat(60) + "]";
        final String result = ObjectFormatter.abbreviate(value);

        assertEquals(50, result.length());
        assertTrue(result.startsWith("Order[description=xxx"));
        assertTrue(result.endsWith("x...]"));
    }

    @Test
    void givenLongPlainText_whenAbbreviate_thenCutAtLimit() {

        final String result = ObjectFormatter.abbreviate("y".repeat(80));

        assertEquals("y".repeat(47) + "...", result);
    }

    @Test
    void givenEscapeSequenceAtCut_whenAbbreviate_thenSequenceNotSplit() {

        // The escaped newline (\n) would be split at the cut, leaving a lone
        // backslash before the ellipsis
        final String result = ObjectFormatter.abbreviate("y".repeat(46) + "\n" + "y".repeat(10));

        assertEquals("y".repeat(46) + "...", result);
    }

    @Test
    void givenCollection_whenAbbreviate_thenOwnStringShortenedWithoutIterating() {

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

        assertEquals("[1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, ...]", ObjectFormatter.abbreviate(list));
    }

    // ------------------------------------------------------------------------
    // ObjectFormatter#abbreviateElements
    // ------------------------------------------------------------------------

    @Test
    void givenShortList_whenAbbreviateElements_thenAllElementsShown() {
        assertEquals("[OPEN, (null)]", ObjectFormatter.abbreviateElements(Arrays.asList("OPEN", null)));
    }

    @Test
    void givenTenElements_whenAbbreviateElements_thenAllElementsShown() {
        assertEquals(
                "[1, 2, 3, 4, 5, 6, 7, 8, 9, 10]",
                ObjectFormatter.abbreviateElements(IntStream.rangeClosed(1, 10).boxed().toList())
        );
    }

    @Test
    void givenMoreThanTenElements_whenAbbreviateElements_thenRemainderCounted() {
        assertEquals(
                "[1, 2, 3, 4, 5, 6, 7, 8, 9, 10, ...] (+40 more)",
                ObjectFormatter.abbreviateElements(IntStream.rangeClosed(1, 50).boxed().toList())
        );
    }

    @Test
    void givenLongElements_whenAbbreviateElements_thenEachElementShortened() {
        assertEquals(
                "[" + "z".repeat(47) + "..., b]",
                ObjectFormatter.abbreviateElements(List.of("z".repeat(80), "b"))
        );
    }

    @Test
    void givenLargePrimitiveArray_whenAbbreviate_thenRemainderCounted() {
        assertEquals(
                "[0, 0, 0, 0, 0, 0, 0, 0, 0, 0, ...] (+90 more)",
                ObjectFormatter.abbreviate(new int[100])
        );
    }

    @Test
    void givenNestedArray_whenAbbreviate_thenNestedElementsShown() {
        assertEquals("[[1], [2, 3]]", ObjectFormatter.abbreviate(new int[][]{{1}, {2, 3}}));
    }

    @Test
    void givenLongArrayElements_whenAbbreviate_thenEachElementShortened() {
        assertEquals(
                "[" + "z".repeat(47) + "..., b]",
                ObjectFormatter.abbreviate(new String[]{"z".repeat(80), "b"})
        );
    }

    @Test
    void givenArrayContainingItself_whenAbbreviate_thenDoesNotRecurseIndefinitely() {

        final Object[] array = new Object[1];
        array[0] = array;

        assertDoesNotThrow(() -> ObjectFormatter.abbreviate(array));
    }

    // ------------------------------------------------------------------------
    // ObjectFormatter#shorten
    // ------------------------------------------------------------------------

    @Test
    void givenNestedOpenBrackets_whenShorten_thenAllClosedInnermostFirst() {
        assertEquals("a[b{c(d...)}]", ObjectFormatter.shorten("a[b{c(defghijklmnop)}]", 13));
    }

    @Test
    void givenClosedBracketsBeforeCut_whenShorten_thenOnlyOpenBracketsClosed() {
        assertEquals("[a] [b, ...]", ObjectFormatter.shorten("[a] [b, c, d, e, f, g]", 12));
    }
}
