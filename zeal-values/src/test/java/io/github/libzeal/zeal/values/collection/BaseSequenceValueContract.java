package io.github.libzeal.zeal.values.collection;

import io.github.libzeal.zeal.values.core.test.ValueTestCaseBuilder;
import io.github.libzeal.zeal.values.sequence.BaseSequenceValue;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

import static io.github.libzeal.zeal.values.core.test.Described.described;
import static org.junit.jupiter.api.Assertions.assertEquals;

interface BaseSequenceValueContract<S, E extends BaseSequenceValue<S, String, E>> {

    String NULL_DESIRED_HINT = "Desired elements is (null), which passes by default";

    ValueTestCaseBuilder<S, E> newTestCase();

    S subjectOf(String... elements);

    default String includedHint() {
        return "Subject includes 'a'";
    }

    default String excludedHint() {
        return "Subject does not include 'a'";
    }

    // -------------------------------------------------------------------------
    // isEmpty
    // -------------------------------------------------------------------------

    @Test
    default void givenEmpty_whenIsEmpty_thenTrue() {
        newTestCase()
            .subject(subjectOf())
            .expression(value -> value.isEmpty())
            .result(true)
            .name("isEmpty")
            .expected("size = 0")
            .actual("size = 0")
            .run();
    }

    @Test
    default void givenNonEmpty_whenIsEmpty_thenFalse() {
        newTestCase()
            .subject(subjectOf("a"))
            .expression(value -> value.isEmpty())
            .result(false)
            .name("isEmpty")
            .expected("size = 0")
            .actual("size = 1")
            .run();
    }

    // -------------------------------------------------------------------------
    // isNotEmpty
    // -------------------------------------------------------------------------

    @Test
    default void givenEmpty_whenIsNotEmpty_thenFalse() {
        newTestCase()
            .subject(subjectOf())
            .expression(value -> value.isNotEmpty())
            .result(false)
            .name("isNotEmpty")
            .expected("size > 0")
            .actual("size = 0")
            .run();
    }

    @Test
    default void givenNonEmpty_whenIsNotEmpty_thenTrue() {
        newTestCase()
            .subject(subjectOf("a"))
            .expression(value -> value.isNotEmpty())
            .result(true)
            .name("isNotEmpty")
            .expected("size > 0")
            .actual("size = 1")
            .run();
    }

    // -------------------------------------------------------------------------
    // hasSizeOf
    // -------------------------------------------------------------------------

    @Test
    default void givenShorter_whenHasSizeOf_thenFalse() {
        newTestCase()
            .subject(subjectOf())
            .expression(value -> value.hasSizeOf(1))
            .result(false)
            .name("hasSizeOf[1]")
            .expected("size = 1")
            .actual("size = 0")
            .run();
    }

    @Test
    default void givenSameLength_whenHasSizeOf_thenTrue() {
        newTestCase()
            .subject(subjectOf("a"))
            .expression(value -> value.hasSizeOf(1))
            .result(true)
            .name("hasSizeOf[1]")
            .expected("size = 1")
            .actual("size = 1")
            .run();
    }

    @Test
    default void givenLonger_whenHasSizeOf_thenFalse() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.hasSizeOf(1))
            .result(false)
            .name("hasSizeOf[1]")
            .expected("size = 1")
            .actual("size = 2")
            .run();
    }

    // -------------------------------------------------------------------------
    // doesNotHaveSizeOf
    // -------------------------------------------------------------------------

    @Test
    default void givenShorter_whenDoesNotHaveSizeOf_thenTrue() {
        newTestCase()
            .subject(subjectOf())
            .expression(value -> value.doesNotHaveSizeOf(1))
            .result(true)
            .name("doesNotHaveSizeOf[1]")
            .expected("size != 1")
            .actual("size = 0")
            .run();
    }

    @Test
    default void givenSameLength_whenDoesNotHaveSizeOf_thenFalse() {
        newTestCase()
            .subject(subjectOf("a"))
            .expression(value -> value.doesNotHaveSizeOf(1))
            .result(false)
            .name("doesNotHaveSizeOf[1]")
            .expected("size != 1")
            .actual("size = 1")
            .run();
    }

    @Test
    default void givenLonger_whenDoesNotHaveSizeOf_thenTrue() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.doesNotHaveSizeOf(1))
            .result(true)
            .name("doesNotHaveSizeOf[1]")
            .expected("size != 1")
            .actual("size = 2")
            .run();
    }

    // -------------------------------------------------------------------------
    // isShorterThan
    // -------------------------------------------------------------------------

    @Test
    default void givenShorter_whenIsShorterThan_thenTrue() {
        newTestCase()
            .subject(subjectOf())
            .expression(value -> value.isShorterThan(1))
            .result(true)
            .name("isShorterThan[1]")
            .expected("size < 1")
            .actual("size = 0")
            .run();
    }

    @Test
    default void givenSameLength_whenIsShorterThan_thenFalse() {
        newTestCase()
            .subject(subjectOf("a"))
            .expression(value -> value.isShorterThan(1))
            .result(false)
            .name("isShorterThan[1]")
            .expected("size < 1")
            .actual("size = 1")
            .run();
    }

    @Test
    default void givenLonger_whenIsShorterThan_thenFalse() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.isShorterThan(1))
            .result(false)
            .name("isShorterThan[1]")
            .expected("size < 1")
            .actual("size = 2")
            .run();
    }

    // -------------------------------------------------------------------------
    // isShorterThanOrEqualTo
    // -------------------------------------------------------------------------

    @Test
    default void givenShorter_whenIsShorterThanOrEqualTo_thenTrue() {
        newTestCase()
            .subject(subjectOf())
            .expression(value -> value.isShorterThanOrEqualTo(1))
            .result(true)
            .name("isShorterThanOrEqualTo[1]")
            .expected("size <= 1")
            .actual("size = 0")
            .run();
    }

    @Test
    default void givenSameLength_whenIsShorterThanOrEqualTo_thenTrue() {
        newTestCase()
            .subject(subjectOf("a"))
            .expression(value -> value.isShorterThanOrEqualTo(1))
            .result(true)
            .name("isShorterThanOrEqualTo[1]")
            .expected("size <= 1")
            .actual("size = 1")
            .run();
    }

    @Test
    default void givenLonger_whenIsShorterThanOrEqualTo_thenFalse() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.isShorterThanOrEqualTo(1))
            .result(false)
            .name("isShorterThanOrEqualTo[1]")
            .expected("size <= 1")
            .actual("size = 2")
            .run();
    }

    // -------------------------------------------------------------------------
    // isLongerThan
    // -------------------------------------------------------------------------

    @Test
    default void givenShorter_whenIsLongerThan_thenFalse() {
        newTestCase()
            .subject(subjectOf())
            .expression(value -> value.isLongerThan(1))
            .result(false)
            .name("isLongerThan[1]")
            .expected("size > 1")
            .actual("size = 0")
            .run();
    }

    @Test
    default void givenSameLength_whenIsLongerThan_thenFalse() {
        newTestCase()
            .subject(subjectOf("a"))
            .expression(value -> value.isLongerThan(1))
            .result(false)
            .name("isLongerThan[1]")
            .expected("size > 1")
            .actual("size = 1")
            .run();
    }

    @Test
    default void givenLonger_whenIsLongerThan_thenTrue() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.isLongerThan(1))
            .result(true)
            .name("isLongerThan[1]")
            .expected("size > 1")
            .actual("size = 2")
            .run();
    }

    // -------------------------------------------------------------------------
    // isLongerThanOrEqualTo
    // -------------------------------------------------------------------------

    @Test
    default void givenShorter_whenIsLongerThanOrEqualTo_thenFalse() {
        newTestCase()
            .subject(subjectOf())
            .expression(value -> value.isLongerThanOrEqualTo(1))
            .result(false)
            .name("isLongerThanOrEqualTo[1]")
            .expected("size >= 1")
            .actual("size = 0")
            .run();
    }

    @Test
    default void givenSameLength_whenIsLongerThanOrEqualTo_thenTrue() {
        newTestCase()
            .subject(subjectOf("a"))
            .expression(value -> value.isLongerThanOrEqualTo(1))
            .result(true)
            .name("isLongerThanOrEqualTo[1]")
            .expected("size >= 1")
            .actual("size = 1")
            .run();
    }

    @Test
    default void givenLonger_whenIsLongerThanOrEqualTo_thenTrue() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.isLongerThanOrEqualTo(1))
            .result(true)
            .name("isLongerThanOrEqualTo[1]")
            .expected("size >= 1")
            .actual("size = 2")
            .run();
    }

    // -------------------------------------------------------------------------
    // includes
    // -------------------------------------------------------------------------

    @Test
    default void givenIncluded_whenIncludes_thenTrue() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.includes("a"))
            .result(true)
            .name("includes[a]")
            .expected("includes[a]")
            .actual("includes[a]")
            .hint(includedHint())
            .run();
    }

    @Test
    default void givenExcluded_whenIncludes_thenFalse() {
        newTestCase()
            .subject(subjectOf("b"))
            .expression(value -> value.includes("a"))
            .result(false)
            .name("includes[a]")
            .expected("includes[a]")
            .actual("excludes[a]")
            .hint(excludedHint())
            .run();
    }

    // -------------------------------------------------------------------------
    // excludes
    // -------------------------------------------------------------------------

    @Test
    default void givenIncluded_whenExcludes_thenFalse() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.excludes("a"))
            .result(false)
            .name("excludes[a]")
            .expected("excludes[a]")
            .actual("includes[a]")
            .hint(includedHint())
            .run();
    }

    @Test
    default void givenExcluded_whenExcludes_thenTrue() {
        newTestCase()
            .subject(subjectOf("b"))
            .expression(value -> value.excludes("a"))
            .result(true)
            .name("excludes[a]")
            .expected("excludes[a]")
            .actual("excludes[a]")
            .hint(excludedHint())
            .run();
    }

    // -------------------------------------------------------------------------
    // includesAll
    // -------------------------------------------------------------------------

    @Test
    default void givenNullDesired_whenIncludesAll_thenTrue() {

        final S subject = subjectOf("a");

        newTestCase()
            .subject(subject)
            .expression(value -> value.includesAll(null))
            .result(true)
            .name("includesAll")
            .expected("(always passes)")
            .actual(described(subject))
            .hint(NULL_DESIRED_HINT)
            .run();
    }

    @Test
    default void givenAllDesiredPresent_whenIncludesAll_thenTrue() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.includesAll(List.of("a", "b")))
            .result(true)
            .name("includesAll")
            .expected("All desired elements found in subject")
            .actual("All desired elements found in subject")
            .hint("All desired elements found in subject")
            .run();
    }

    @Test
    default void givenOneDesiredMissing_whenIncludesAll_thenFalse() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.includesAll(List.of("a", "c")))
            .result(false)
            .name("includesAll")
            .expected("All desired elements found in subject")
            .actual("At least one desired element not found in subject")
            .hint("The following desired elements were not found: [c]")
            .run();
    }

    // -------------------------------------------------------------------------
    // includesAllOf
    // -------------------------------------------------------------------------

    @Test
    default void givenAllDesiredPresent_whenIncludesAllOf_thenTrue() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.includesAllOf("a", "b"))
            .result(true)
            .name("includesAll")
            .expected("All desired elements found in subject")
            .actual("All desired elements found in subject")
            .hint("All desired elements found in subject")
            .run();
    }

    // -------------------------------------------------------------------------
    // includesAny
    // -------------------------------------------------------------------------

    @Test
    default void givenNullDesired_whenIncludesAny_thenTrue() {

        final S subject = subjectOf("a");

        newTestCase()
            .subject(subject)
            .expression(value -> value.includesAny(null))
            .result(true)
            .name("includesAny")
            .expected("(always passes)")
            .actual(described(subject))
            .hint(NULL_DESIRED_HINT)
            .run();
    }

    @Test
    default void givenOneDesiredPresent_whenIncludesAny_thenTrue() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.includesAny(List.of("b", "c")))
            .result(true)
            .name("includesAny")
            .expected("At least one desired element found in subject")
            .actual("At least one desired element found in subject")
            .hint("At least one desired element found in subject: [b]")
            .run();
    }

    @Test
    default void givenNoDesiredPresent_whenIncludesAny_thenFalse() {
        newTestCase()
            .subject(subjectOf("a"))
            .expression(value -> value.includesAny(List.of("c")))
            .result(false)
            .name("includesAny")
            .expected("At least one desired element found in subject")
            .actual("No desired elements found in subject")
            .hint("No desired elements found in subject")
            .run();
    }

    // -------------------------------------------------------------------------
    // includesAnyOf
    // -------------------------------------------------------------------------

    @Test
    default void givenOneDesiredPresent_whenIncludesAnyOf_thenTrue() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.includesAnyOf("b", "c"))
            .result(true)
            .name("includesAny")
            .expected("At least one desired element found in subject")
            .actual("At least one desired element found in subject")
            .hint("At least one desired element found in subject: [b]")
            .run();
    }

    // -------------------------------------------------------------------------
    // excludesAll
    // -------------------------------------------------------------------------

    @Test
    default void givenNullDesired_whenExcludesAll_thenTrue() {

        final S subject = subjectOf("a");

        newTestCase()
            .subject(subject)
            .expression(value -> value.excludesAll(null))
            .result(true)
            .name("excludesAll")
            .expected("(always passes)")
            .actual(described(subject))
            .hint(NULL_DESIRED_HINT)
            .run();
    }

    @Test
    default void givenNoDesiredPresent_whenExcludesAll_thenTrue() {
        newTestCase()
            .subject(subjectOf("a"))
            .expression(value -> value.excludesAll(List.of("c")))
            .result(true)
            .name("excludesAll")
            .expected("No desired elements found in subject")
            .actual("No desired elements found in subject")
            .hint("No desired elements found in subject")
            .run();
    }

    @Test
    default void givenOneDesiredPresent_whenExcludesAll_thenFalse() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.excludesAll(List.of("b", "c")))
            .result(false)
            .name("excludesAll")
            .expected("No desired elements found in subject")
            .actual("At least one desired element found in subject")
            .hint("At least one desired element found in subject: [b]")
            .run();
    }

    // -------------------------------------------------------------------------
    // excludesAllOf
    // -------------------------------------------------------------------------

    @Test
    default void givenNoDesiredPresent_whenExcludesAllOf_thenTrue() {
        newTestCase()
            .subject(subjectOf("a"))
            .expression(value -> value.excludesAllOf("c"))
            .result(true)
            .name("excludesAll")
            .expected("No desired elements found in subject")
            .actual("No desired elements found in subject")
            .hint("No desired elements found in subject")
            .run();
    }

    // -------------------------------------------------------------------------
    // excludesAny
    // -------------------------------------------------------------------------

    @Test
    default void givenNullDesired_whenExcludesAny_thenTrue() {

        final S subject = subjectOf("a");

        newTestCase()
            .subject(subject)
            .expression(value -> value.excludesAny(null))
            .result(true)
            .name("excludesAny")
            .expected("(always passes)")
            .actual(described(subject))
            .hint(NULL_DESIRED_HINT)
            .run();
    }

    @Test
    default void givenOneDesiredMissing_whenExcludesAny_thenTrue() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.excludesAny(List.of("a", "c")))
            .result(true)
            .name("excludesAny")
            .expected("At least one desired element not found in subject")
            .actual("At least one desired element not found in subject")
            .hint("The following desired elements were not found: [c]")
            .run();
    }

    @Test
    default void givenAllDesiredPresent_whenExcludesAny_thenFalse() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.excludesAny(List.of("a", "b")))
            .result(false)
            .name("excludesAny")
            .expected("At least one desired element not found in subject")
            .actual("All desired elements found in subject")
            .hint("All desired elements found in subject")
            .run();
    }

    // -------------------------------------------------------------------------
    // excludesAnyOf
    // -------------------------------------------------------------------------

    @Test
    default void givenOneDesiredMissing_whenExcludesAnyOf_thenTrue() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.excludesAnyOf("a", "c"))
            .result(true)
            .name("excludesAny")
            .expected("At least one desired element not found in subject")
            .actual("At least one desired element not found in subject")
            .hint("The following desired elements were not found: [c]")
            .run();
    }

    // -------------------------------------------------------------------------
    // includesExactly
    // -------------------------------------------------------------------------

    @Test
    default void givenOneOccurrence_whenIncludesExactly_thenTrue() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.includesExactly("a", 1))
            .result(true)
            .name("includesExactly[a, 1]")
            .expected("found 'a' 1 time")
            .actual("found 'a' 1 time")
            .run();
    }

    @Test
    default void givenNoOccurrences_whenIncludesExactly_thenFalse() {
        newTestCase()
            .subject(subjectOf("b"))
            .expression(value -> value.includesExactly("a", 1))
            .result(false)
            .name("includesExactly[a, 1]")
            .expected("found 'a' 1 time")
            .actual("found 'a' 0 times")
            .run();
    }

    // -------------------------------------------------------------------------
    // includesOnce
    // -------------------------------------------------------------------------

    @Test
    default void givenOneOccurrence_whenIncludesOnce_thenTrue() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.includesOnce("a"))
            .result(true)
            .name("includesExactly[a, 1]")
            .expected("found 'a' 1 time")
            .actual("found 'a' 1 time")
            .run();
    }

    // -------------------------------------------------------------------------
    // includesMoreThan
    // -------------------------------------------------------------------------

    @Test
    default void givenOneOccurrence_whenIncludesMoreThanZero_thenTrue() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.includesMoreThan("a", 0))
            .result(true)
            .name("includesMoreThan[a, 0]")
            .expected("found 'a' more than 0 times")
            .actual("found 'a' 1 time")
            .run();
    }

    @Test
    default void givenNoOccurrences_whenIncludesMoreThanZero_thenFalse() {
        newTestCase()
            .subject(subjectOf("b"))
            .expression(value -> value.includesMoreThan("a", 0))
            .result(false)
            .name("includesMoreThan[a, 0]")
            .expected("found 'a' more than 0 times")
            .actual("found 'a' 0 times")
            .run();
    }

    @Test
    default void givenOneOccurrence_whenIncludesMoreThanOne_thenFalse() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.includesMoreThan("a", 1))
            .result(false)
            .name("includesMoreThan[a, 1]")
            .expected("found 'a' more than 1 time")
            .actual("found 'a' 1 time")
            .run();
    }

    // -------------------------------------------------------------------------
    // includesMoreThanOrEqualTo
    // -------------------------------------------------------------------------

    @Test
    default void givenOneOccurrence_whenIncludesMoreThanOrEqualTo_thenTrue() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.includesMoreThanOrEqualTo("a", 1))
            .result(true)
            .name("includesMoreThanOrEqualTo[a, 1]")
            .expected("found 'a' more than or equal to 1 time")
            .actual("found 'a' 1 time")
            .run();
    }

    @Test
    default void givenNoOccurrences_whenIncludesMoreThanOrEqualTo_thenFalse() {
        newTestCase()
            .subject(subjectOf("b"))
            .expression(value -> value.includesMoreThanOrEqualTo("a", 1))
            .result(false)
            .name("includesMoreThanOrEqualTo[a, 1]")
            .expected("found 'a' more than or equal to 1 time")
            .actual("found 'a' 0 times")
            .run();
    }

    // -------------------------------------------------------------------------
    // includesLessThan
    // -------------------------------------------------------------------------

    @Test
    default void givenNoOccurrences_whenIncludesLessThan_thenTrue() {
        newTestCase()
            .subject(subjectOf("b"))
            .expression(value -> value.includesLessThan("a", 1))
            .result(true)
            .name("includesLessThan[a, 1]")
            .expected("found 'a' less than 1 time")
            .actual("found 'a' 0 times")
            .run();
    }

    @Test
    default void givenOneOccurrence_whenIncludesLessThan_thenFalse() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.includesLessThan("a", 1))
            .result(false)
            .name("includesLessThan[a, 1]")
            .expected("found 'a' less than 1 time")
            .actual("found 'a' 1 time")
            .run();
    }

    // -------------------------------------------------------------------------
    // includesLessThanOrEqualTo
    // -------------------------------------------------------------------------

    @Test
    default void givenOneOccurrence_whenIncludesLessThanOrEqualTo_thenTrue() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.includesLessThanOrEqualTo("a", 1))
            .result(true)
            .name("includesLessThanOrEqualTo[a, 1]")
            .expected("found 'a' less than or equal to 1 time")
            .actual("found 'a' 1 time")
            .run();
    }

    @Test
    default void givenOneOccurrence_whenIncludesLessThanOrEqualToZero_thenFalse() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.includesLessThanOrEqualTo("a", 0))
            .result(false)
            .name("includesLessThanOrEqualTo[a, 0]")
            .expected("found 'a' less than or equal to 0 times")
            .actual("found 'a' 1 time")
            .run();
    }

    // -------------------------------------------------------------------------
    // allSatisfy
    // -------------------------------------------------------------------------

    @Test
    default void givenAllElementsSatisfy_whenAllSatisfy_thenTrue() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.allSatisfy(e -> e.length() == 1))
            .result(true)
            .name("allSatisfy")
            .expected("All elements satisfy condition")
            .actual("All elements satisfy condition")
            .hint("All elements satisfy condition")
            .run();
    }

    @Test
    default void givenOneElementDoesNotSatisfy_whenAllSatisfy_thenFalse() {
        newTestCase()
            .subject(subjectOf("a", "bb"))
            .expression(value -> value.allSatisfy(e -> e.length() == 1))
            .result(false)
            .name("allSatisfy")
            .expected("All elements satisfy condition")
            .actual("At least one element does not satisfy condition")
            .hint("The first element that does not satisfy condition: bb")
            .run();
    }

    @Test
    default void givenEmpty_whenAllSatisfy_thenTrue() {
        newTestCase()
            .subject(subjectOf())
            .expression(value -> value.allSatisfy(e -> false))
            .result(true)
            .name("allSatisfy")
            .expected("All elements satisfy condition")
            .actual("All elements satisfy condition")
            .hint("All elements satisfy condition")
            .run();
    }

    @Test
    default void givenManyElementsDoNotSatisfy_whenAllSatisfy_thenSearchStopsEarly() {

        final AtomicInteger tests = new AtomicInteger();
        final String[] elements = IntStream.range(0, 100)
            .mapToObj(String::valueOf)
            .toArray(String[]::new);

        newTestCase()
            .subject(subjectOf(elements))
            .expression(value -> value.allSatisfy(e -> tests.incrementAndGet() < 0))
            .result(false)
            .name("allSatisfy")
            .expected("All elements satisfy condition")
            .actual("At least one element does not satisfy condition")
            .hint("The first element that does not satisfy condition: 0")
            .run();

        // The search stops at the first element that does not satisfy the
        // condition
        assertEquals(1, tests.get());
    }

    // -------------------------------------------------------------------------
    // anySatisfies
    // -------------------------------------------------------------------------

    @Test
    default void givenOneElementSatisfies_whenAnySatisfies_thenTrue() {
        newTestCase()
            .subject(subjectOf("a", "bb"))
            .expression(value -> value.anySatisfies(e -> e.length() == 2))
            .result(true)
            .name("anySatisfies")
            .expected("At least one element satisfies condition")
            .actual("At least one element satisfies condition")
            .hint("The first element that satisfies condition: bb")
            .run();
    }

    @Test
    default void givenNoElementSatisfies_whenAnySatisfies_thenFalse() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.anySatisfies(e -> e.length() == 2))
            .result(false)
            .name("anySatisfies")
            .expected("At least one element satisfies condition")
            .actual("No elements satisfy condition")
            .hint("No elements satisfy condition")
            .run();
    }

    @Test
    default void givenEmpty_whenAnySatisfies_thenFalse() {
        newTestCase()
            .subject(subjectOf())
            .expression(value -> value.anySatisfies(e -> true))
            .result(false)
            .name("anySatisfies")
            .expected("At least one element satisfies condition")
            .actual("No elements satisfy condition")
            .hint("No elements satisfy condition")
            .run();
    }

    // -------------------------------------------------------------------------
    // noneSatisfies
    // -------------------------------------------------------------------------

    @Test
    default void givenNoElementSatisfies_whenNoneSatisfies_thenTrue() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.noneSatisfies(e -> e.length() == 2))
            .result(true)
            .name("noneSatisfies")
            .expected("No elements satisfy condition")
            .actual("No elements satisfy condition")
            .hint("No elements satisfy condition")
            .run();
    }

    @Test
    default void givenOneElementSatisfies_whenNoneSatisfies_thenFalse() {
        newTestCase()
            .subject(subjectOf("a", "bb"))
            .expression(value -> value.noneSatisfies(e -> e.length() == 2))
            .result(false)
            .name("noneSatisfies")
            .expected("No elements satisfy condition")
            .actual("At least one element satisfies condition")
            .hint("The first element that satisfies condition: bb")
            .run();
    }

    @Test
    default void givenEmpty_whenNoneSatisfies_thenTrue() {
        newTestCase()
            .subject(subjectOf())
            .expression(value -> value.noneSatisfies(e -> true))
            .result(true)
            .name("noneSatisfies")
            .expected("No elements satisfy condition")
            .actual("No elements satisfy condition")
            .hint("No elements satisfy condition")
            .run();
    }

    // -------------------------------------------------------------------------
    // hasSizeBetween
    // -------------------------------------------------------------------------

    @Test
    default void givenShorter_whenHasSizeBetween_thenFalse() {
        newTestCase()
            .subject(subjectOf("a"))
            .expression(value -> value.hasSizeBetween(2, 3))
            .result(false)
            .name("hasSizeBetween[2, 3]")
            .expected("size 2 to 3")
            .actual("size = 1")
            .hint("Size 1 is less than the lower bound of 2")
            .run();
    }

    @Test
    default void givenSizeWithinBounds_whenHasSizeBetween_thenTrue() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.hasSizeBetween(2, 3))
            .result(true)
            .name("hasSizeBetween[2, 3]")
            .expected("size 2 to 3")
            .actual("size = 2")
            .hint("Size 2 is between the lower bound of 2 and the upper bound of 3")
            .run();
    }

    @Test
    default void givenLonger_whenHasSizeBetween_thenFalse() {
        newTestCase()
            .subject(subjectOf("a", "b", "c", "d"))
            .expression(value -> value.hasSizeBetween(2, 3))
            .result(false)
            .name("hasSizeBetween[2, 3]")
            .expected("size 2 to 3")
            .actual("size = 4")
            .hint("Size 4 is greater than the upper bound of 3")
            .run();
    }

    // -------------------------------------------------------------------------
    // doesNotHaveSizeBetween
    // -------------------------------------------------------------------------

    @Test
    default void givenShorter_whenDoesNotHaveSizeBetween_thenTrue() {
        newTestCase()
            .subject(subjectOf("a"))
            .expression(value -> value.doesNotHaveSizeBetween(2, 3))
            .result(true)
            .name("doesNotHaveSizeBetween[2, 3]")
            .expected("not[size 2 to 3]")
            .actual("size = 1")
            .hint("Size 1 is less than the lower bound of 2")
            .run();
    }

    @Test
    default void givenSizeWithinBounds_whenDoesNotHaveSizeBetween_thenFalse() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.doesNotHaveSizeBetween(2, 3))
            .result(false)
            .name("doesNotHaveSizeBetween[2, 3]")
            .expected("not[size 2 to 3]")
            .actual("size = 2")
            .hint("Size 2 is between the lower bound of 2 and the upper bound of 3")
            .run();
    }

    @Test
    default void givenLonger_whenDoesNotHaveSizeBetween_thenTrue() {
        newTestCase()
            .subject(subjectOf("a", "b", "c", "d"))
            .expression(value -> value.doesNotHaveSizeBetween(2, 3))
            .result(true)
            .name("doesNotHaveSizeBetween[2, 3]")
            .expected("not[size 2 to 3]")
            .actual("size = 4")
            .hint("Size 4 is greater than the upper bound of 3")
            .run();
    }

    // -------------------------------------------------------------------------
    // hasElementsExactly
    // -------------------------------------------------------------------------

    @Test
    default void givenSameElementsInSameOrder_whenHasElementsExactly_thenTrue() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.hasElementsExactly(List.of("a", "b")))
            .result(true)
            .name("hasElementsExactly")
            .expected("elements = [a, b]")
            .actual("elements = [a, b]")
            .hint("Subject has exactly the desired elements")
            .run();
    }

    @Test
    default void givenMissingAndUnexpected_whenHasElementsExactly_thenFalse() {
        newTestCase()
            .subject(subjectOf("a", "c"))
            .expression(value -> value.hasElementsExactly(List.of("a", "b")))
            .result(false)
            .name("hasElementsExactly")
            .expected("elements = [a, b]")
            .actual("elements = [a, c]")
            .hint("Desired elements not found: [b], unexpected elements: [c]")
            .run();
    }

    @Test
    default void givenNullDesired_whenHasElementsExactly_thenFalse() {

        final S subject = subjectOf("a");

        newTestCase()
            .subject(subject)
            .expression(value -> value.hasElementsExactly(null))
            .result(false)
            .name("hasElementsExactly")
            .expected("(always fails)")
            .actual(described(subject))
            .hint("Cannot compare to (null) elements")
            .run();
    }

    // -------------------------------------------------------------------------
    // hasElementsExactlyOf
    // -------------------------------------------------------------------------

    @Test
    default void givenSameElements_whenHasElementsExactlyOf_thenTrue() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.hasElementsExactlyOf("a", "b"))
            .result(true)
            .name("hasElementsExactly")
            .expected("elements = [a, b]")
            .actual("elements = [a, b]")
            .hint("Subject has exactly the desired elements")
            .run();
    }

    // -------------------------------------------------------------------------
    // doesNotHaveElementsExactly
    // -------------------------------------------------------------------------

    @Test
    default void givenSameElementsInSameOrder_whenDoesNotHaveElementsExactly_thenFalse() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.doesNotHaveElementsExactly(List.of("a", "b")))
            .result(false)
            .name("doesNotHaveElementsExactly")
            .expected("not[elements = [a, b]]")
            .actual("elements = [a, b]")
            .hint("Subject has exactly the desired elements")
            .run();
    }

    @Test
    default void givenMissingAndUnexpected_whenDoesNotHaveElementsExactly_thenTrue() {
        newTestCase()
            .subject(subjectOf("a", "c"))
            .expression(value -> value.doesNotHaveElementsExactly(List.of("a", "b")))
            .result(true)
            .name("doesNotHaveElementsExactly")
            .expected("not[elements = [a, b]]")
            .actual("elements = [a, c]")
            .hint("Desired elements not found: [b], unexpected elements: [c]")
            .run();
    }

    @Test
    default void givenNullDesired_whenDoesNotHaveElementsExactly_thenFalse() {

        final S subject = subjectOf("a");

        newTestCase()
            .subject(subject)
            .expression(value -> value.doesNotHaveElementsExactly(null))
            .result(false)
            .name("doesNotHaveElementsExactly")
            .expected("(always fails)")
            .actual(described(subject))
            .hint("Cannot compare to (null) elements")
            .run();
    }

    // -------------------------------------------------------------------------
    // doesNotHaveElementsExactlyOf
    // -------------------------------------------------------------------------

    @Test
    default void givenSameElements_whenDoesNotHaveElementsExactlyOf_thenFalse() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.doesNotHaveElementsExactlyOf("a", "b"))
            .result(false)
            .name("doesNotHaveElementsExactly")
            .expected("not[elements = [a, b]]")
            .actual("elements = [a, b]")
            .hint("Subject has exactly the desired elements")
            .run();
    }

    // -------------------------------------------------------------------------
    // includesOnly
    // -------------------------------------------------------------------------

    @Test
    default void givenSomeOfDesired_whenIncludesOnly_thenTrue() {
        newTestCase()
            .subject(subjectOf("a"))
            .expression(value -> value.includesOnly(List.of("a", "b")))
            .result(true)
            .name("includesOnly")
            .expected("only elements [a, b]")
            .actual("elements = [a]")
            .hint("Subject includes only the desired elements")
            .run();
    }

    @Test
    default void givenUnexpectedElement_whenIncludesOnly_thenFalse() {
        newTestCase()
            .subject(subjectOf("a", "c"))
            .expression(value -> value.includesOnly(List.of("a", "b")))
            .result(false)
            .name("includesOnly")
            .expected("only elements [a, b]")
            .actual("elements = [a, c]")
            .hint("Unexpected elements: [c]")
            .run();
    }

    @Test
    default void givenEmpty_whenIncludesOnly_thenTrue() {
        newTestCase()
            .subject(subjectOf())
            .expression(value -> value.includesOnly(List.of("a", "b")))
            .result(true)
            .name("includesOnly")
            .expected("only elements [a, b]")
            .actual("elements = []")
            .hint("Subject includes only the desired elements")
            .run();
    }

    @Test
    default void givenNullDesired_whenIncludesOnly_thenTrue() {

        final S subject = subjectOf("a");

        newTestCase()
            .subject(subject)
            .expression(value -> value.includesOnly(null))
            .result(true)
            .name("includesOnly")
            .expected("(always passes)")
            .actual(described(subject))
            .hint("Desired elements is (null), which passes by default")
            .run();
    }

    // -------------------------------------------------------------------------
    // includesOnlyOf
    // -------------------------------------------------------------------------

    @Test
    default void givenSameElements_whenIncludesOnlyOf_thenTrue() {
        newTestCase()
            .subject(subjectOf("b"))
            .expression(value -> value.includesOnlyOf("a", "b"))
            .result(true)
            .name("includesOnly")
            .expected("only elements [a, b]")
            .actual("elements = [b]")
            .hint("Subject includes only the desired elements")
            .run();
    }

    // -------------------------------------------------------------------------
    // doesNotIncludeOnly
    // -------------------------------------------------------------------------

    @Test
    default void givenSomeOfDesired_whenDoesNotIncludeOnly_thenFalse() {
        newTestCase()
            .subject(subjectOf("a"))
            .expression(value -> value.doesNotIncludeOnly(List.of("a", "b")))
            .result(false)
            .name("doesNotIncludeOnly")
            .expected("not only elements [a, b]")
            .actual("elements = [a]")
            .hint("Subject includes only the desired elements")
            .run();
    }

    @Test
    default void givenUnexpectedElement_whenDoesNotIncludeOnly_thenTrue() {
        newTestCase()
            .subject(subjectOf("a", "c"))
            .expression(value -> value.doesNotIncludeOnly(List.of("a", "b")))
            .result(true)
            .name("doesNotIncludeOnly")
            .expected("not only elements [a, b]")
            .actual("elements = [a, c]")
            .hint("Unexpected elements: [c]")
            .run();
    }

    @Test
    default void givenEmpty_whenDoesNotIncludeOnly_thenFalse() {
        newTestCase()
            .subject(subjectOf())
            .expression(value -> value.doesNotIncludeOnly(List.of("a", "b")))
            .result(false)
            .name("doesNotIncludeOnly")
            .expected("not only elements [a, b]")
            .actual("elements = []")
            .hint("Subject includes only the desired elements")
            .run();
    }

    @Test
    default void givenNullDesired_whenDoesNotIncludeOnly_thenTrue() {

        final S subject = subjectOf("a");

        newTestCase()
            .subject(subject)
            .expression(value -> value.doesNotIncludeOnly(null))
            .result(true)
            .name("doesNotIncludeOnly")
            .expected("(always passes)")
            .actual(described(subject))
            .hint("Desired elements is (null), which passes by default")
            .run();
    }

    // -------------------------------------------------------------------------
    // doesNotIncludeOnlyOf
    // -------------------------------------------------------------------------

    @Test
    default void givenSameElements_whenDoesNotIncludeOnlyOf_thenFalse() {
        newTestCase()
            .subject(subjectOf("b"))
            .expression(value -> value.doesNotIncludeOnlyOf("a", "b"))
            .result(false)
            .name("doesNotIncludeOnly")
            .expected("not only elements [a, b]")
            .actual("elements = [b]")
            .hint("Subject includes only the desired elements")
            .run();
    }

    // -------------------------------------------------------------------------
    // exactlySatisfy
    // -------------------------------------------------------------------------

    @Test
    default void givenSameCount_whenExactlySatisfy_thenTrue() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.exactlySatisfy(1, e -> e.equals("b")))
            .result(true)
            .name("exactlySatisfy[1]")
            .expected("number of elements that satisfy condition = 1")
            .actual("number of elements that satisfy condition = 1")
            .hint("Elements that satisfy condition: [b]")
            .run();
    }

    @Test
    default void givenNoElementSatisfies_whenExactlySatisfy_thenFalse() {
        newTestCase()
            .subject(subjectOf("a"))
            .expression(value -> value.exactlySatisfy(1, e -> e.equals("b")))
            .result(false)
            .name("exactlySatisfy[1]")
            .expected("number of elements that satisfy condition = 1")
            .actual("number of elements that satisfy condition = 0")
            .hint("Elements that satisfy condition: []")
            .run();
    }

    // -------------------------------------------------------------------------
    // doesNotExactlySatisfy
    // -------------------------------------------------------------------------

    @Test
    default void givenSameCount_whenDoesNotExactlySatisfy_thenFalse() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.doesNotExactlySatisfy(1, e -> e.equals("b")))
            .result(false)
            .name("doesNotExactlySatisfy[1]")
            .expected("not[number of elements that satisfy condition = 1]")
            .actual("number of elements that satisfy condition = 1")
            .hint("Elements that satisfy condition: [b]")
            .run();
    }

    @Test
    default void givenNoElementSatisfies_whenDoesNotExactlySatisfy_thenTrue() {
        newTestCase()
            .subject(subjectOf("a"))
            .expression(value -> value.doesNotExactlySatisfy(1, e -> e.equals("b")))
            .result(true)
            .name("doesNotExactlySatisfy[1]")
            .expected("not[number of elements that satisfy condition = 1]")
            .actual("number of elements that satisfy condition = 0")
            .hint("Elements that satisfy condition: []")
            .run();
    }

    // -------------------------------------------------------------------------
    // hasDuplicates
    // -------------------------------------------------------------------------

    @Test
    default void givenEmpty_whenHasDuplicates_thenFalse() {
        newTestCase()
            .subject(subjectOf())
            .expression(value -> value.hasDuplicates())
            .result(false)
            .name("hasDuplicates")
            .expected("duplicate elements")
            .actual("no duplicate elements")
            .hint("No element occurs more than once")
            .run();
    }

    @Test
    default void givenDifferentElements_whenHasDuplicates_thenFalse() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.hasDuplicates())
            .result(false)
            .name("hasDuplicates")
            .expected("duplicate elements")
            .actual("no duplicate elements")
            .hint("No element occurs more than once")
            .run();
    }

    // -------------------------------------------------------------------------
    // doesNotHaveDuplicates
    // -------------------------------------------------------------------------

    @Test
    default void givenEmpty_whenDoesNotHaveDuplicates_thenTrue() {
        newTestCase()
            .subject(subjectOf())
            .expression(value -> value.doesNotHaveDuplicates())
            .result(true)
            .name("doesNotHaveDuplicates")
            .expected("no duplicate elements")
            .actual("no duplicate elements")
            .hint("No element occurs more than once")
            .run();
    }

    @Test
    default void givenDifferentElements_whenDoesNotHaveDuplicates_thenTrue() {
        newTestCase()
            .subject(subjectOf("a", "b"))
            .expression(value -> value.doesNotHaveDuplicates())
            .result(true)
            .name("doesNotHaveDuplicates")
            .expected("no duplicate elements")
            .actual("no duplicate elements")
            .hint("No element occurs more than once")
            .run();
    }
}
