package io.github.libzeal.zeal.values.sdk;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static io.github.libzeal.zeal.values.core.test.ConditionAssertions.assertFails;
import static io.github.libzeal.zeal.values.core.test.ConditionAssertions.assertPasses;

class OrderedSequenceConditionsTest {

    private static final ObjectListOperations OPERATIONS = new ObjectListOperations();
    private static final List<Object> HOBBITS = List.of("Frodo", "Sam", "Frodo");
    private static final List<Object> EMPTY = List.of();

    // -------------------------------------------------------------------------
    // lastIndexOfIs
    // -------------------------------------------------------------------------

    @Test
    void givenLastIndex_whenLastIndexOfIs_thenPasses() {
        assertPasses(
                OrderedSequenceConditions.lastIndexOfIs("Frodo", 2, OPERATIONS),
                HOBBITS,
                "lastIndexOfIs[Frodo, 2]",
                "Desired element last found at index 2"
        );
    }

    @Test
    void givenOtherIndex_whenLastIndexOfIs_thenFails() {
        assertFails(
                OrderedSequenceConditions.lastIndexOfIs("Frodo", 0, OPERATIONS),
                HOBBITS,
                "lastIndexOfIs[Frodo, 0]",
                "Desired element last found at index 2"
        );
    }

    @Test
    void givenMissingElement_whenLastIndexOfIs_thenFails() {
        assertFails(
                OrderedSequenceConditions.lastIndexOfIs("Gollum", 0, OPERATIONS),
                HOBBITS,
                "lastIndexOfIs[Gollum, 0]",
                "Desired element not found in subject"
        );
    }

    // -------------------------------------------------------------------------
    // lastIndexOfIsNot
    // -------------------------------------------------------------------------

    @Test
    void givenLastIndex_whenLastIndexOfIsNot_thenFails() {
        assertFails(
                OrderedSequenceConditions.lastIndexOfIsNot("Frodo", 2, OPERATIONS),
                HOBBITS,
                "lastIndexOfIsNot[Frodo, 2]",
                "Desired element last found at index 2"
        );
    }

    @Test
    void givenOtherIndex_whenLastIndexOfIsNot_thenPasses() {
        assertPasses(
                OrderedSequenceConditions.lastIndexOfIsNot("Frodo", 0, OPERATIONS),
                HOBBITS,
                "lastIndexOfIsNot[Frodo, 0]",
                "Desired element last found at index 2"
        );
    }

    // -------------------------------------------------------------------------
    // hasAtIndex
    // -------------------------------------------------------------------------

    @Test
    void givenElementAtIndex_whenHasAtIndex_thenPasses() {
        assertPasses(
                OrderedSequenceConditions.hasAtIndex("Sam", 1, OPERATIONS),
                HOBBITS,
                "hasAtIndex[Sam, 1]",
                "Desired element found at index 1"
        );
    }

    @Test
    void givenOtherElementAtIndex_whenHasAtIndex_thenFails() {
        assertFails(
                OrderedSequenceConditions.hasAtIndex("Sam", 0, OPERATIONS),
                HOBBITS,
                "hasAtIndex[Sam, 0]",
                "Index 0 is within bounds, but the desired element was not found there"
        );
    }

    @Test
    void givenIndexOutOfBounds_whenHasAtIndex_thenFails() {
        assertFails(
                OrderedSequenceConditions.hasAtIndex("Sam", 9, OPERATIONS),
                HOBBITS,
                "hasAtIndex[Sam, 9]",
                "Index 9 is out of bounds"
        );
    }

    // -------------------------------------------------------------------------
    // doesNotHaveAtIndex
    // -------------------------------------------------------------------------

    @Test
    void givenElementAtIndex_whenDoesNotHaveAtIndex_thenFails() {
        assertFails(
                OrderedSequenceConditions.doesNotHaveAtIndex("Sam", 1, OPERATIONS),
                HOBBITS,
                "doesNotHaveAtIndex[Sam, 1]",
                "Desired element found at index 1"
        );
    }

    @Test
    void givenIndexOutOfBounds_whenDoesNotHaveAtIndex_thenPasses() {
        assertPasses(
                OrderedSequenceConditions.doesNotHaveAtIndex("Sam", 9, OPERATIONS),
                HOBBITS,
                "doesNotHaveAtIndex[Sam, 9]",
                "Index 9 is out of bounds"
        );
    }

    // -------------------------------------------------------------------------
    // startsWith
    // -------------------------------------------------------------------------

    @Test
    void givenFirstElement_whenStartsWith_thenPasses() {
        assertPasses(
                OrderedSequenceConditions.startsWith("Frodo", OPERATIONS),
                HOBBITS,
                "startsWith[Frodo]",
                "The first element is 'Frodo'"
        );
    }

    @Test
    void givenOtherElement_whenStartsWith_thenFails() {
        assertFails(
                OrderedSequenceConditions.startsWith("Sam", OPERATIONS),
                HOBBITS,
                "startsWith[Sam]",
                "Subject has at least one element, but the first element is not 'Sam'"
        );
    }

    @Test
    void givenEmpty_whenStartsWith_thenFails() {
        assertFails(
                OrderedSequenceConditions.startsWith("Sam", OPERATIONS), EMPTY, "startsWith[Sam]", "Subject is empty"
        );
    }

    // -------------------------------------------------------------------------
    // doesNotStartWith
    // -------------------------------------------------------------------------

    @Test
    void givenFirstElement_whenDoesNotStartWith_thenFails() {
        assertFails(
                OrderedSequenceConditions.doesNotStartWith("Frodo", OPERATIONS),
                HOBBITS,
                "doesNotStartWith[Frodo]",
                "The first element is 'Frodo'"
        );
    }

    // -------------------------------------------------------------------------
    // endsWith
    // -------------------------------------------------------------------------

    @Test
    void givenLastElement_whenEndsWith_thenPasses() {
        assertPasses(
                OrderedSequenceConditions.endsWith("Frodo", OPERATIONS),
                HOBBITS,
                "endsWith[Frodo]",
                "The last element is 'Frodo'"
        );
    }

    @Test
    void givenOtherElement_whenEndsWith_thenFails() {
        assertFails(
                OrderedSequenceConditions.endsWith("Sam", OPERATIONS),
                HOBBITS,
                "endsWith[Sam]",
                "Subject has at least one element, but the last element is not 'Sam'"
        );
    }

    // -------------------------------------------------------------------------
    // doesNotEndWith
    // -------------------------------------------------------------------------

    @Test
    void givenLastElement_whenDoesNotEndWith_thenFails() {
        assertFails(
                OrderedSequenceConditions.doesNotEndWith("Frodo", OPERATIONS),
                HOBBITS,
                "doesNotEndWith[Frodo]",
                "The last element is 'Frodo'"
        );
    }

    // -------------------------------------------------------------------------
    // includes
    // -------------------------------------------------------------------------

    @Test
    void givenElement_whenIncludes_thenPassesWithIndex() {
        assertPasses(
                OrderedSequenceConditions.includes("Sam", OPERATIONS),
                HOBBITS,
                "includes[Sam]",
                "'Sam' found at index 1"
        );
    }

    @Test
    void givenMissingElement_whenIncludes_thenFails() {
        assertFails(
                OrderedSequenceConditions.includes("Gollum", OPERATIONS),
                HOBBITS,
                "includes[Gollum]",
                "Subject does not include 'Gollum'"
        );
    }

    @Test
    void givenLookAlike_whenIncludes_thenHintShowsTypes() {
        assertFails(
                OrderedSequenceConditions.includes(1L, OPERATIONS),
                List.of(1),
                "includes[1]",
                "Subject does not include 1 (Long), but it includes 1 (Integer)"
        );
    }

    // -------------------------------------------------------------------------
    // excludes
    // -------------------------------------------------------------------------

    @Test
    void givenElement_whenExcludes_thenFailsWithIndex() {
        assertFails(
                OrderedSequenceConditions.excludes("Sam", OPERATIONS),
                HOBBITS,
                "excludes[Sam]",
                "'Sam' found at index 1"
        );
    }

    @Test
    void givenMissingElement_whenExcludes_thenPasses() {
        assertPasses(
                OrderedSequenceConditions.excludes("Gollum", OPERATIONS),
                HOBBITS,
                "excludes[Gollum]",
                "Subject does not include 'Gollum'"
        );
    }

    // -------------------------------------------------------------------------
    // firstIndexOfIs
    // -------------------------------------------------------------------------

    @Test
    void givenMissingElement_whenFirstIndexOfIsNegativeOne_thenPasses() {
        assertPasses(
                OrderedSequenceConditions.firstIndexOfIs("Gollum", -1, OPERATIONS),
                List.of("Sam"),
                "firstIndexOfIs[Gollum, -1]",
                "Desired element not found in subject"
        );
    }

    // -------------------------------------------------------------------------
    // includesInOrder
    // -------------------------------------------------------------------------

    @Test
    void givenDuplicateDesired_whenIncludesInOrder_thenEachFoundOnce() {
        assertFails(
                OrderedSequenceConditions.includesInOrder(List.of("Sam", "Sam"), OPERATIONS),
                List.of("Sam", "Frodo"),
                "includesInOrder",
                "'Sam' not found after 'Sam' at index 0"
        );
    }

    @Test
    void givenNoDesired_whenIncludesInOrder_thenPasses() {
        assertPasses(
                OrderedSequenceConditions.includesInOrder(List.of(), OPERATIONS),
                List.of(),
                "includesInOrder",
                "Subject includes [] in order"
        );
    }

    @Test
    void givenNullElements_whenIncludesInOrder_thenPasses() {
        assertPasses(
                OrderedSequenceConditions.includesInOrder(Arrays.asList(null, "Sam"), OPERATIONS),
                Arrays.asList("Frodo", null, "Sam"),
                "includesInOrder",
                "Subject includes [(null), Sam] in order"
        );
    }

    // -------------------------------------------------------------------------
    // startsWithAll
    // -------------------------------------------------------------------------

    @Test
    void givenNoDesired_whenStartsWithAll_thenPasses() {
        assertPasses(
                OrderedSequenceConditions.startsWithAll(List.of(), OPERATIONS),
                List.of(),
                "startsWithAll",
                "Subject starts with []"
        );
    }

    @Test
    void givenNullElement_whenStartsWithAll_thenPasses() {
        assertPasses(
                OrderedSequenceConditions.startsWithAll(Arrays.asList(null, null), OPERATIONS),
                Arrays.asList(null, null),
                "startsWithAll",
                "Subject starts with [(null), (null)]"
        );
    }

    // -------------------------------------------------------------------------
    // endsWithAll
    // -------------------------------------------------------------------------

    @Test
    void givenNoDesired_whenEndsWithAll_thenPasses() {
        assertPasses(
                OrderedSequenceConditions.endsWithAll(List.of(), OPERATIONS),
                List.of(),
                "endsWithAll",
                "Subject ends with []"
        );
    }

    @Test
    void givenNullElement_whenEndsWithAll_thenPasses() {
        assertPasses(
                OrderedSequenceConditions.endsWithAll(Arrays.asList(null, null), OPERATIONS),
                Arrays.asList(null, null),
                "endsWithAll",
                "Subject ends with [(null), (null)]"
        );
    }

    // -------------------------------------------------------------------------
    // isSortedBy
    // -------------------------------------------------------------------------

    @Test
    void givenEqualElements_whenIsSortedBy_thenPasses() {
        assertPasses(
                OrderedSequenceConditions.isSortedBy((a, b) -> 0, OPERATIONS),
                List.of("Sam", "Frodo"),
                "isSortedBy",
                "All elements are in order (using comparator)"
        );
    }
}
