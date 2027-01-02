package io.github.libzeal.zeal.values.collection;

import io.github.libzeal.zeal.values.sequence.BaseOrderedSequenceValue;
import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.List;

import static io.github.libzeal.zeal.values.core.test.Described.described;

interface BaseOrderedSequenceValueContract<S, E extends BaseOrderedSequenceValue<S, String, E>>
    extends BaseSequenceValueContract<S, E> {

    @Override
    default String includedHint() {
        return "'a' found at index 0";
    }

    // -------------------------------------------------------------------------
    // includes
    // -------------------------------------------------------------------------

    @Test
    default void givenIncluded_whenIncludes_thenHintHasIndex() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.includes("b"))
            .result(true)
            .name("includes[b]")
            .expected("includes[b]")
            .actual("includes[b]")
            .hint("'b' found at index 1")
            .run();
    }

    @Test
    default void givenExcluded_whenIncludes_thenHintSaysNotIncluded() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.includes("c"))
            .result(false)
            .name("includes[c]")
            .expected("includes[c]")
            .actual("excludes[c]")
            .hint("Subject does not include 'c'")
            .run();
    }

    // -------------------------------------------------------------------------
    // excludes
    // -------------------------------------------------------------------------

    @Test
    default void givenExcluded_whenExcludes_thenHintSaysNotIncluded() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.excludes("c"))
            .result(true)
            .name("excludes[c]")
            .expected("excludes[c]")
            .actual("excludes[c]")
            .hint("Subject does not include 'c'")
            .run();
    }

    @Test
    default void givenIncluded_whenExcludes_thenHintHasIndex() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.excludes("b"))
            .result(false)
            .name("excludes[b]")
            .expected("excludes[b]")
            .actual("includes[b]")
            .hint("'b' found at index 1")
            .run();
    }

    // -------------------------------------------------------------------------
    // hasAtIndex
    // -------------------------------------------------------------------------

    @Test
    default void givenDesiredAtFirstIndex_whenHasAtIndex_thenTrue() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.hasAtIndex("a", 0))
            .result(true)
            .name("hasAtIndex[a, 0]")
            .expected("a")
            .actual("a")
            .hint("Desired element found at index 0")
            .run();
    }

    @Test
    default void givenDesiredAtLastIndex_whenHasAtIndex_thenTrue() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.hasAtIndex("b", 1))
            .result(true)
            .name("hasAtIndex[b, 1]")
            .expected("b")
            .actual("b")
            .hint("Desired element found at index 1")
            .run();
    }

    @Test
    default void givenOtherElementAtIndex_whenHasAtIndex_thenFalse() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.hasAtIndex("b", 0))
            .result(false)
            .name("hasAtIndex[b, 0]")
            .expected("b")
            .actual("a")
            .hint("Index 0 is within bounds, but the desired element was not found there")
            .run();
    }

    @Test
    default void givenIndexOutOfBounds_whenHasAtIndex_thenFalse() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.hasAtIndex("a", 2))
            .result(false)
            .name("hasAtIndex[a, 2]")
            .expected("a")
            .actual("Index 2 is out of bounds")
            .hint("Index 2 is out of bounds")
            .run();
    }

    @Test
    default void givenNegativeIndex_whenHasAtIndex_thenFalse() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.hasAtIndex("a", -1))
            .result(false)
            .name("hasAtIndex[a, -1]")
            .expected("a")
            .actual("Index -1 is out of bounds")
            .hint("Index -1 is out of bounds")
            .run();
    }

    // -------------------------------------------------------------------------
    // doesNotHaveAtIndex
    // -------------------------------------------------------------------------

    @Test
    default void givenOtherElementAtIndex_whenDoesNotHaveAtIndex_thenTrue() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.doesNotHaveAtIndex("b", 0))
            .result(true)
            .name("doesNotHaveAtIndex[b, 0]")
            .expected("not[b]")
            .actual("a")
            .hint("Index 0 is within bounds, but the desired element was not found there")
            .run();
    }

    @Test
    default void givenDesiredAtIndex_whenDoesNotHaveAtIndex_thenFalse() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.doesNotHaveAtIndex("a", 0))
            .result(false)
            .name("doesNotHaveAtIndex[a, 0]")
            .expected("not[a]")
            .actual("a")
            .hint("Desired element found at index 0")
            .run();
    }

    @Test
    default void givenIndexOutOfBounds_whenDoesNotHaveAtIndex_thenTrue() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.doesNotHaveAtIndex("a", 2))
            .result(true)
            .name("doesNotHaveAtIndex[a, 2]")
            .expected("not[a]")
            .actual("Index 2 is out of bounds")
            .hint("Index 2 is out of bounds")
            .run();
    }

    // -------------------------------------------------------------------------
    // startsWith
    // -------------------------------------------------------------------------

    @Test
    default void givenDesiredFirst_whenStartsWith_thenTrue() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.startsWith("a"))
            .result(true)
            .name("startsWith[a]")
            .expected("a")
            .actual("a")
            .hint("The first element is 'a'")
            .run();
    }

    @Test
    default void givenOtherElementFirst_whenStartsWith_thenFalse() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.startsWith("b"))
            .result(false)
            .name("startsWith[b]")
            .expected("b")
            .actual("a")
            .hint("Subject has at least one element, but the first element is not 'b'")
            .run();
    }

    @Test
    default void givenEmpty_whenStartsWith_thenFalse() {
        newTestCase()
            .subject(subjectOf())
            .expression(value -> value.startsWith("a"))
            .result(false)
            .name("startsWith[a]")
            .expected("a")
            .actual("Subject is empty")
            .hint("Subject is empty")
            .run();
    }

    // -------------------------------------------------------------------------
    // doesNotStartWith
    // -------------------------------------------------------------------------

    @Test
    default void givenOtherElementFirst_whenDoesNotStartWith_thenTrue() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.doesNotStartWith("b"))
            .result(true)
            .name("doesNotStartWith[b]")
            .expected("not[b]")
            .actual("a")
            .hint("Subject has at least one element, but the first element is not 'b'")
            .run();
    }

    @Test
    default void givenDesiredFirst_whenDoesNotStartWith_thenFalse() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.doesNotStartWith("a"))
            .result(false)
            .name("doesNotStartWith[a]")
            .expected("not[a]")
            .actual("a")
            .hint("The first element is 'a'")
            .run();
    }

    @Test
    default void givenEmpty_whenDoesNotStartWith_thenTrue() {
        newTestCase()
            .subject(subjectOf())
            .expression(value -> value.doesNotStartWith("a"))
            .result(true)
            .name("doesNotStartWith[a]")
            .expected("not[a]")
            .actual("Subject is empty")
            .hint("Subject is empty")
            .run();
    }

    // -------------------------------------------------------------------------
    // endsWith
    // -------------------------------------------------------------------------

    @Test
    default void givenDesiredLast_whenEndsWith_thenTrue() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.endsWith("b"))
            .result(true)
            .name("endsWith[b]")
            .expected("b")
            .actual("b")
            .hint("The last element is 'b'")
            .run();
    }

    @Test
    default void givenOtherElementLast_whenEndsWith_thenFalse() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.endsWith("a"))
            .result(false)
            .name("endsWith[a]")
            .expected("a")
            .actual("b")
            .hint("Subject has at least one element, but the last element is not 'a'")
            .run();
    }

    @Test
    default void givenEmpty_whenEndsWith_thenFalse() {
        newTestCase()
            .subject(subjectOf())
            .expression(value -> value.endsWith("a"))
            .result(false)
            .name("endsWith[a]")
            .expected("a")
            .actual("Subject is empty")
            .hint("Subject is empty")
            .run();
    }

    // -------------------------------------------------------------------------
    // doesNotEndWith
    // -------------------------------------------------------------------------

    @Test
    default void givenOtherElementLast_whenDoesNotEndWith_thenTrue() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.doesNotEndWith("a"))
            .result(true)
            .name("doesNotEndWith[a]")
            .expected("not[a]")
            .actual("b")
            .hint("Subject has at least one element, but the last element is not 'a'")
            .run();
    }

    @Test
    default void givenDesiredLast_whenDoesNotEndWith_thenFalse() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.doesNotEndWith("b"))
            .result(false)
            .name("doesNotEndWith[b]")
            .expected("not[b]")
            .actual("b")
            .hint("The last element is 'b'")
            .run();
    }

    @Test
    default void givenEmpty_whenDoesNotEndWith_thenTrue() {
        newTestCase()
            .subject(subjectOf())
            .expression(value -> value.doesNotEndWith("a"))
            .result(true)
            .name("doesNotEndWith[a]")
            .expected("not[a]")
            .actual("Subject is empty")
            .hint("Subject is empty")
            .run();
    }

    // -------------------------------------------------------------------------
    // lastIndexOfIs
    // -------------------------------------------------------------------------

    @Test
    default void givenSingleOccurrenceAtIndex_whenLastIndexOfIs_thenTrue() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.lastIndexOfIs("b", 1))
            .result(true)
            .name("lastIndexOfIs[b, 1]")
            .expected("1")
            .actual("1")
            .hint("Desired element last found at index 1")
            .run();
    }

    @Test
    default void givenLastOfDuplicatesAtIndex_whenLastIndexOfIs_thenTrue() {
        newTestCase()
            .subject(subjectOf("a", "b", "a"))
            .expression(value -> value.lastIndexOfIs("a", 2))
            .result(true)
            .name("lastIndexOfIs[a, 2]")
            .expected("2")
            .actual("2")
            .hint("Desired element last found at index 2")
            .run();
    }

    @Test
    default void givenOnlyEarlierOccurrenceAtIndex_whenLastIndexOfIs_thenFalse() {
        newTestCase()
            .subject(subjectOf("a", "b", "a"))
            .expression(value -> value.lastIndexOfIs("a", 0))
            .result(false)
            .name("lastIndexOfIs[a, 0]")
            .expected("0")
            .actual("2")
            .hint("Desired element last found at index 2")
            .run();
    }

    @Test
    default void givenMissingElement_whenLastIndexOfIs_thenFalse() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.lastIndexOfIs("c", 0))
            .result(false)
            .name("lastIndexOfIs[c, 0]")
            .expected("0")
            .actual("not found")
            .hint("Desired element not found in subject")
            .run();
    }

    @Test
    default void givenMissingElement_whenLastIndexOfIsMinusOne_thenTrue() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.lastIndexOfIs("c", -1))
            .result(true)
            .name("lastIndexOfIs[c, -1]")
            .expected("-1")
            .actual("not found")
            .hint("Desired element not found in subject")
            .run();
    }

    // -------------------------------------------------------------------------
    // lastIndexOfIsNot
    // -------------------------------------------------------------------------

    @Test
    default void givenOnlyEarlierOccurrenceAtIndex_whenLastIndexOfIsNot_thenTrue() {
        newTestCase()
            .subject(subjectOf("a", "b", "a"))
            .expression(value -> value.lastIndexOfIsNot("a", 0))
            .result(true)
            .name("lastIndexOfIsNot[a, 0]")
            .expected("not[0]")
            .actual("2")
            .hint("Desired element last found at index 2")
            .run();
    }

    @Test
    default void givenLastOfDuplicatesAtIndex_whenLastIndexOfIsNot_thenFalse() {
        newTestCase()
            .subject(subjectOf("a", "b", "a"))
            .expression(value -> value.lastIndexOfIsNot("a", 2))
            .result(false)
            .name("lastIndexOfIsNot[a, 2]")
            .expected("not[2]")
            .actual("2")
            .hint("Desired element last found at index 2")
            .run();
    }

    @Test
    default void givenMissingElement_whenLastIndexOfIsNot_thenTrue() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.lastIndexOfIsNot("c", 0))
            .result(true)
            .name("lastIndexOfIsNot[c, 0]")
            .expected("not[0]")
            .actual("not found")
            .hint("Desired element not found in subject")
            .run();
    }

    @Test
    default void givenMissingElement_whenLastIndexOfIsNotMinusOne_thenFalse() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.lastIndexOfIsNot("c", -1))
            .result(false)
            .name("lastIndexOfIsNot[c, -1]")
            .expected("not[-1]")
            .actual("not found")
            .hint("Desired element not found in subject")
            .run();
    }

    // -------------------------------------------------------------------------
    // firstIndexOfIs
    // -------------------------------------------------------------------------

    @Test
    default void givenFirstOfTwo_whenFirstIndexOfIs_thenTrue() {
        newTestCase()
            .subject(subjectOf("a", "b", "b"))
            .expression(value -> value.firstIndexOfIs("b", 1))
            .result(true)
            .name("firstIndexOfIs[b, 1]")
            .expected("1")
            .actual("1")
            .hint("Desired element first found at index 1")
            .run();
    }

    @Test
    default void givenOtherIndex_whenFirstIndexOfIs_thenFalse() {
        newTestCase()
            .subject(subjectOf("b", "a", "b"))
            .expression(value -> value.firstIndexOfIs("b", 1))
            .result(false)
            .name("firstIndexOfIs[b, 1]")
            .expected("1")
            .actual("0")
            .hint("Desired element first found at index 0")
            .run();
    }

    @Test
    default void givenMissing_whenFirstIndexOfIs_thenFalse() {
        newTestCase()
            .subject(subjectOf("a"))
            .expression(value -> value.firstIndexOfIs("b", 1))
            .result(false)
            .name("firstIndexOfIs[b, 1]")
            .expected("1")
            .actual("not found")
            .hint("Desired element not found in subject")
            .run();
    }

    // -------------------------------------------------------------------------
    // firstIndexOfIsNot
    // -------------------------------------------------------------------------

    @Test
    default void givenFirstOfTwo_whenFirstIndexOfIsNot_thenFalse() {
        newTestCase()
            .subject(subjectOf("a", "b", "b"))
            .expression(value -> value.firstIndexOfIsNot("b", 1))
            .result(false)
            .name("firstIndexOfIsNot[b, 1]")
            .expected("not[1]")
            .actual("1")
            .hint("Desired element first found at index 1")
            .run();
    }

    @Test
    default void givenOtherIndex_whenFirstIndexOfIsNot_thenTrue() {
        newTestCase()
            .subject(subjectOf("b", "a", "b"))
            .expression(value -> value.firstIndexOfIsNot("b", 1))
            .result(true)
            .name("firstIndexOfIsNot[b, 1]")
            .expected("not[1]")
            .actual("0")
            .hint("Desired element first found at index 0")
            .run();
    }

    @Test
    default void givenMissing_whenFirstIndexOfIsNot_thenTrue() {
        newTestCase()
            .subject(subjectOf("a"))
            .expression(value -> value.firstIndexOfIsNot("b", 1))
            .result(true)
            .name("firstIndexOfIsNot[b, 1]")
            .expected("not[1]")
            .actual("not found")
            .hint("Desired element not found in subject")
            .run();
    }

    // -------------------------------------------------------------------------
    // isSortedBy
    // -------------------------------------------------------------------------

    @Test
    default void givenSorted_whenIsSortedBy_thenTrue() {

        final S subject = subjectOf("a", "b", "b");

        newTestCase()
            .subject(subject)
            .expression(value -> value.isSortedBy(Comparator.naturalOrder()))
            .result(true)
            .name("isSortedBy")
            .expected("sorted")
            .actual(described(subject))
            .hint("All elements are in order (using comparator)")
            .run();
    }

    @Test
    default void givenEmpty_whenIsSortedBy_thenTrue() {

        final S subject = subjectOf();

        newTestCase()
            .subject(subject)
            .expression(value -> value.isSortedBy(Comparator.naturalOrder()))
            .result(true)
            .name("isSortedBy")
            .expected("sorted")
            .actual(described(subject))
            .hint("All elements are in order (using comparator)")
            .run();
    }

    @Test
    default void givenOutOfOrder_whenIsSortedBy_thenFalse() {

        final S subject = subjectOf("a", "c", "b");

        newTestCase()
            .subject(subject)
            .expression(value -> value.isSortedBy(Comparator.naturalOrder()))
            .result(false)
            .name("isSortedBy")
            .expected("sorted")
            .actual(described(subject))
            .hint("Element 'c' at index 1 belongs after element 'b' at index 2 (using comparator)")
            .run();
    }

    @Test
    default void givenNullComparator_whenIsSortedBy_thenFalse() {

        final S subject = subjectOf("a");

        newTestCase()
            .subject(subject)
            .expression(value -> value.isSortedBy(null))
            .result(false)
            .name("isSortedBy")
            .expected("(always fails)")
            .actual(described(subject))
            .hint("Cannot compare using a (null) comparator")
            .run();
    }

    // -------------------------------------------------------------------------
    // isNotSortedBy
    // -------------------------------------------------------------------------

    @Test
    default void givenSorted_whenIsNotSortedBy_thenFalse() {

        final S subject = subjectOf("a", "b", "b");

        newTestCase()
            .subject(subject)
            .expression(value -> value.isNotSortedBy(Comparator.naturalOrder()))
            .result(false)
            .name("isNotSortedBy")
            .expected("not sorted")
            .actual(described(subject))
            .hint("All elements are in order (using comparator)")
            .run();
    }

    @Test
    default void givenEmpty_whenIsNotSortedBy_thenFalse() {

        final S subject = subjectOf();

        newTestCase()
            .subject(subject)
            .expression(value -> value.isNotSortedBy(Comparator.naturalOrder()))
            .result(false)
            .name("isNotSortedBy")
            .expected("not sorted")
            .actual(described(subject))
            .hint("All elements are in order (using comparator)")
            .run();
    }

    @Test
    default void givenOutOfOrder_whenIsNotSortedBy_thenTrue() {

        final S subject = subjectOf("a", "c", "b");

        newTestCase()
            .subject(subject)
            .expression(value -> value.isNotSortedBy(Comparator.naturalOrder()))
            .result(true)
            .name("isNotSortedBy")
            .expected("not sorted")
            .actual(described(subject))
            .hint("Element 'c' at index 1 belongs after element 'b' at index 2 (using comparator)")
            .run();
    }

    @Test
    default void givenNullComparator_whenIsNotSortedBy_thenFalse() {

        final S subject = subjectOf("a");

        newTestCase()
            .subject(subject)
            .expression(value -> value.isNotSortedBy(null))
            .result(false)
            .name("isNotSortedBy")
            .expected("(always fails)")
            .actual(described(subject))
            .hint("Cannot compare using a (null) comparator")
            .run();
    }

    // -------------------------------------------------------------------------
    // includesInOrder
    // -------------------------------------------------------------------------

    @Test
    default void givenElementsBetween_whenIncludesInOrder_thenTrue() {

        final S subject = subjectOf("c", "a", "c", "b");

        newTestCase()
            .subject(subject)
            .expression(value -> value.includesInOrder(List.of("a", "b")))
            .result(true)
            .name("includesInOrder")
            .expected("includes [a, b] in order")
            .actual(described(subject))
            .hint("Subject includes [a, b] in order")
            .run();
    }

    @Test
    default void givenOtherOrder_whenIncludesInOrder_thenFalse() {

        final S subject = subjectOf("b", "a");

        newTestCase()
            .subject(subject)
            .expression(value -> value.includesInOrder(List.of("a", "b")))
            .result(false)
            .name("includesInOrder")
            .expected("includes [a, b] in order")
            .actual(described(subject))
            .hint("'b' not found after 'a' at index 1")
            .run();
    }

    @Test
    default void givenFirstMissing_whenIncludesInOrder_thenFalse() {

        final S subject = subjectOf("b");

        newTestCase()
            .subject(subject)
            .expression(value -> value.includesInOrder(List.of("a", "b")))
            .result(false)
            .name("includesInOrder")
            .expected("includes [a, b] in order")
            .actual(described(subject))
            .hint("'a' not found")
            .run();
    }

    @Test
    default void givenNullDesired_whenIncludesInOrder_thenTrue() {

        final S subject = subjectOf("a");

        newTestCase()
            .subject(subject)
            .expression(value -> value.includesInOrder(null))
            .result(true)
            .name("includesInOrder")
            .expected("(always passes)")
            .actual(described(subject))
            .hint("Desired elements is (null), which passes by default")
            .run();
    }

    // -------------------------------------------------------------------------
    // includesInOrderOf
    // -------------------------------------------------------------------------

    @Test
    default void givenAllDesired_whenIncludesInOrderOf_thenTrue() {

        final S subject = subjectOf("a", "b");

        newTestCase()
            .subject(subject)
            .expression(value -> value.includesInOrderOf("a", "b"))
            .result(true)
            .name("includesInOrder")
            .expected("includes [a, b] in order")
            .actual(described(subject))
            .hint("Subject includes [a, b] in order")
            .run();
    }

    // -------------------------------------------------------------------------
    // doesNotIncludeInOrder
    // -------------------------------------------------------------------------

    @Test
    default void givenElementsBetween_whenDoesNotIncludeInOrder_thenFalse() {

        final S subject = subjectOf("c", "a", "c", "b");

        newTestCase()
            .subject(subject)
            .expression(value -> value.doesNotIncludeInOrder(List.of("a", "b")))
            .result(false)
            .name("doesNotIncludeInOrder")
            .expected("does not include [a, b] in order")
            .actual(described(subject))
            .hint("Subject includes [a, b] in order")
            .run();
    }

    @Test
    default void givenOtherOrder_whenDoesNotIncludeInOrder_thenTrue() {

        final S subject = subjectOf("b", "a");

        newTestCase()
            .subject(subject)
            .expression(value -> value.doesNotIncludeInOrder(List.of("a", "b")))
            .result(true)
            .name("doesNotIncludeInOrder")
            .expected("does not include [a, b] in order")
            .actual(described(subject))
            .hint("'b' not found after 'a' at index 1")
            .run();
    }

    @Test
    default void givenFirstMissing_whenDoesNotIncludeInOrder_thenTrue() {

        final S subject = subjectOf("b");

        newTestCase()
            .subject(subject)
            .expression(value -> value.doesNotIncludeInOrder(List.of("a", "b")))
            .result(true)
            .name("doesNotIncludeInOrder")
            .expected("does not include [a, b] in order")
            .actual(described(subject))
            .hint("'a' not found")
            .run();
    }

    @Test
    default void givenNullDesired_whenDoesNotIncludeInOrder_thenTrue() {

        final S subject = subjectOf("a");

        newTestCase()
            .subject(subject)
            .expression(value -> value.doesNotIncludeInOrder(null))
            .result(true)
            .name("doesNotIncludeInOrder")
            .expected("(always passes)")
            .actual(described(subject))
            .hint("Desired elements is (null), which passes by default")
            .run();
    }

    // -------------------------------------------------------------------------
    // doesNotIncludeInOrderOf
    // -------------------------------------------------------------------------

    @Test
    default void givenAllDesired_whenDoesNotIncludeInOrderOf_thenFalse() {

        final S subject = subjectOf("a", "b");

        newTestCase()
            .subject(subject)
            .expression(value -> value.doesNotIncludeInOrderOf("a", "b"))
            .result(false)
            .name("doesNotIncludeInOrder")
            .expected("does not include [a, b] in order")
            .actual(described(subject))
            .hint("Subject includes [a, b] in order")
            .run();
    }

    // -------------------------------------------------------------------------
    // startsWithAll
    // -------------------------------------------------------------------------

    @Test
    default void givenMoreElements_whenStartsWithAll_thenTrue() {

        final S subject = subjectOf("a", "b", "c");

        newTestCase()
            .subject(subject)
            .expression(value -> value.startsWithAll(List.of("a", "b")))
            .result(true)
            .name("startsWithAll")
            .expected("starts with [a, b]")
            .actual(described(subject))
            .hint("Subject starts with [a, b]")
            .run();
    }

    @Test
    default void givenOtherElement_whenStartsWithAll_thenFalse() {

        final S subject = subjectOf("a", "c", "b");

        newTestCase()
            .subject(subject)
            .expression(value -> value.startsWithAll(List.of("a", "b")))
            .result(false)
            .name("startsWithAll")
            .expected("starts with [a, b]")
            .actual(described(subject))
            .hint("Element 'c' at index 1 is not 'b'")
            .run();
    }

    @Test
    default void givenTooShort_whenStartsWithAll_thenFalse() {

        final S subject = subjectOf("a");

        newTestCase()
            .subject(subject)
            .expression(value -> value.startsWithAll(List.of("a", "b")))
            .result(false)
            .name("startsWithAll")
            .expected("starts with [a, b]")
            .actual(described(subject))
            .hint("Size 1 is less than the number of desired elements, 2")
            .run();
    }

    @Test
    default void givenNullDesired_whenStartsWithAll_thenTrue() {

        final S subject = subjectOf("a");

        newTestCase()
            .subject(subject)
            .expression(value -> value.startsWithAll(null))
            .result(true)
            .name("startsWithAll")
            .expected("(always passes)")
            .actual(described(subject))
            .hint("Desired elements is (null), which passes by default")
            .run();
    }

    // -------------------------------------------------------------------------
    // startsWithAllOf
    // -------------------------------------------------------------------------

    @Test
    default void givenAllDesired_whenStartsWithAllOf_thenTrue() {

        final S subject = subjectOf("a", "b");

        newTestCase()
            .subject(subject)
            .expression(value -> value.startsWithAllOf("a", "b"))
            .result(true)
            .name("startsWithAll")
            .expected("starts with [a, b]")
            .actual(described(subject))
            .hint("Subject starts with [a, b]")
            .run();
    }

    // -------------------------------------------------------------------------
    // doesNotStartWithAll
    // -------------------------------------------------------------------------

    @Test
    default void givenMoreElements_whenDoesNotStartWithAll_thenFalse() {

        final S subject = subjectOf("a", "b", "c");

        newTestCase()
            .subject(subject)
            .expression(value -> value.doesNotStartWithAll(List.of("a", "b")))
            .result(false)
            .name("doesNotStartWithAll")
            .expected("does not start with [a, b]")
            .actual(described(subject))
            .hint("Subject starts with [a, b]")
            .run();
    }

    @Test
    default void givenOtherElement_whenDoesNotStartWithAll_thenTrue() {

        final S subject = subjectOf("a", "c", "b");

        newTestCase()
            .subject(subject)
            .expression(value -> value.doesNotStartWithAll(List.of("a", "b")))
            .result(true)
            .name("doesNotStartWithAll")
            .expected("does not start with [a, b]")
            .actual(described(subject))
            .hint("Element 'c' at index 1 is not 'b'")
            .run();
    }

    @Test
    default void givenTooShort_whenDoesNotStartWithAll_thenTrue() {

        final S subject = subjectOf("a");

        newTestCase()
            .subject(subject)
            .expression(value -> value.doesNotStartWithAll(List.of("a", "b")))
            .result(true)
            .name("doesNotStartWithAll")
            .expected("does not start with [a, b]")
            .actual(described(subject))
            .hint("Size 1 is less than the number of desired elements, 2")
            .run();
    }

    @Test
    default void givenNullDesired_whenDoesNotStartWithAll_thenTrue() {

        final S subject = subjectOf("a");

        newTestCase()
            .subject(subject)
            .expression(value -> value.doesNotStartWithAll(null))
            .result(true)
            .name("doesNotStartWithAll")
            .expected("(always passes)")
            .actual(described(subject))
            .hint("Desired elements is (null), which passes by default")
            .run();
    }

    // -------------------------------------------------------------------------
    // doesNotStartWithAllOf
    // -------------------------------------------------------------------------

    @Test
    default void givenAllDesired_whenDoesNotStartWithAllOf_thenFalse() {

        final S subject = subjectOf("a", "b");

        newTestCase()
            .subject(subject)
            .expression(value -> value.doesNotStartWithAllOf("a", "b"))
            .result(false)
            .name("doesNotStartWithAll")
            .expected("does not start with [a, b]")
            .actual(described(subject))
            .hint("Subject starts with [a, b]")
            .run();
    }

    // -------------------------------------------------------------------------
    // endsWithAll
    // -------------------------------------------------------------------------

    @Test
    default void givenMoreElements_whenEndsWithAll_thenTrue() {

        final S subject = subjectOf("c", "a", "b");

        newTestCase()
            .subject(subject)
            .expression(value -> value.endsWithAll(List.of("a", "b")))
            .result(true)
            .name("endsWithAll")
            .expected("ends with [a, b]")
            .actual(described(subject))
            .hint("Subject ends with [a, b]")
            .run();
    }

    @Test
    default void givenOtherElement_whenEndsWithAll_thenFalse() {

        final S subject = subjectOf("a", "b", "c");

        newTestCase()
            .subject(subject)
            .expression(value -> value.endsWithAll(List.of("a", "b")))
            .result(false)
            .name("endsWithAll")
            .expected("ends with [a, b]")
            .actual(described(subject))
            .hint("Element 'b' at index 1 is not 'a'")
            .run();
    }

    @Test
    default void givenTooShort_whenEndsWithAll_thenFalse() {

        final S subject = subjectOf("b");

        newTestCase()
            .subject(subject)
            .expression(value -> value.endsWithAll(List.of("a", "b")))
            .result(false)
            .name("endsWithAll")
            .expected("ends with [a, b]")
            .actual(described(subject))
            .hint("Size 1 is less than the number of desired elements, 2")
            .run();
    }

    @Test
    default void givenNullDesired_whenEndsWithAll_thenTrue() {

        final S subject = subjectOf("a");

        newTestCase()
            .subject(subject)
            .expression(value -> value.endsWithAll(null))
            .result(true)
            .name("endsWithAll")
            .expected("(always passes)")
            .actual(described(subject))
            .hint("Desired elements is (null), which passes by default")
            .run();
    }

    // -------------------------------------------------------------------------
    // endsWithAllOf
    // -------------------------------------------------------------------------

    @Test
    default void givenAllDesired_whenEndsWithAllOf_thenTrue() {

        final S subject = subjectOf("a", "b");

        newTestCase()
            .subject(subject)
            .expression(value -> value.endsWithAllOf("a", "b"))
            .result(true)
            .name("endsWithAll")
            .expected("ends with [a, b]")
            .actual(described(subject))
            .hint("Subject ends with [a, b]")
            .run();
    }

    // -------------------------------------------------------------------------
    // doesNotEndWithAll
    // -------------------------------------------------------------------------

    @Test
    default void givenMoreElements_whenDoesNotEndWithAll_thenFalse() {

        final S subject = subjectOf("c", "a", "b");

        newTestCase()
            .subject(subject)
            .expression(value -> value.doesNotEndWithAll(List.of("a", "b")))
            .result(false)
            .name("doesNotEndWithAll")
            .expected("does not end with [a, b]")
            .actual(described(subject))
            .hint("Subject ends with [a, b]")
            .run();
    }

    @Test
    default void givenOtherElement_whenDoesNotEndWithAll_thenTrue() {

        final S subject = subjectOf("a", "b", "c");

        newTestCase()
            .subject(subject)
            .expression(value -> value.doesNotEndWithAll(List.of("a", "b")))
            .result(true)
            .name("doesNotEndWithAll")
            .expected("does not end with [a, b]")
            .actual(described(subject))
            .hint("Element 'b' at index 1 is not 'a'")
            .run();
    }

    @Test
    default void givenTooShort_whenDoesNotEndWithAll_thenTrue() {

        final S subject = subjectOf("b");

        newTestCase()
            .subject(subject)
            .expression(value -> value.doesNotEndWithAll(List.of("a", "b")))
            .result(true)
            .name("doesNotEndWithAll")
            .expected("does not end with [a, b]")
            .actual(described(subject))
            .hint("Size 1 is less than the number of desired elements, 2")
            .run();
    }

    @Test
    default void givenNullDesired_whenDoesNotEndWithAll_thenTrue() {

        final S subject = subjectOf("a");

        newTestCase()
            .subject(subject)
            .expression(value -> value.doesNotEndWithAll(null))
            .result(true)
            .name("doesNotEndWithAll")
            .expected("(always passes)")
            .actual(described(subject))
            .hint("Desired elements is (null), which passes by default")
            .run();
    }

    // -------------------------------------------------------------------------
    // doesNotEndWithAllOf
    // -------------------------------------------------------------------------

    @Test
    default void givenAllDesired_whenDoesNotEndWithAllOf_thenFalse() {

        final S subject = subjectOf("a", "b");

        newTestCase()
            .subject(subject)
            .expression(value -> value.doesNotEndWithAllOf("a", "b"))
            .result(false)
            .name("doesNotEndWithAll")
            .expected("does not end with [a, b]")
            .actual(described(subject))
            .hint("Subject ends with [a, b]")
            .run();
    }
}
