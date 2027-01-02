package io.github.libzeal.zeal.values.sdk;

import io.github.libzeal.zeal.logic.unary.Condition;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static io.github.libzeal.zeal.values.core.test.ConditionAssertions.assertFails;
import static io.github.libzeal.zeal.values.core.test.ConditionAssertions.assertPasses;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SequenceConditionsTest {

    private static final ObjectListOperations OPERATIONS = new ObjectListOperations();
    private static final List<Object> HOBBITS = List.of("Frodo", "Sam", "Frodo");
    private static final String NULL_PASSES = "Desired elements is (null), which passes by default";

    private static boolean passes(final Condition<List<Object>> condition) {
        return condition.bind(HOBBITS).evaluate(defaults()).isTrue();
    }

    // -------------------------------------------------------------------------
    // includes
    // -------------------------------------------------------------------------

    @Test
    void givenElement_whenIncludes_thenPasses() {
        assertPasses(SequenceConditions.includes("Sam", OPERATIONS), HOBBITS, "includes[Sam]", "Subject includes 'Sam'");
    }

    @Test
    void givenMissingElement_whenIncludes_thenFails() {
        assertFails(
                SequenceConditions.includes("Gollum", OPERATIONS),
                HOBBITS,
                "includes[Gollum]",
                "Subject does not include 'Gollum'"
        );
    }

    @Test
    void givenLookAlike_whenIncludes_thenHintShowsTypes() {
        assertFails(
                SequenceConditions.includes(1L, OPERATIONS),
                List.of(1),
                "includes[1]",
                "Subject does not include 1 (Long), but it includes 1 (Integer)"
        );
    }

    // -------------------------------------------------------------------------
    // excludes
    // -------------------------------------------------------------------------

    @Test
    void givenElement_whenExcludes_thenFails() {
        assertFails(SequenceConditions.excludes("Sam", OPERATIONS), HOBBITS, "excludes[Sam]", "Subject includes 'Sam'");
    }

    @Test
    void givenMissingElement_whenExcludes_thenPasses() {
        assertPasses(
                SequenceConditions.excludes("Gollum", OPERATIONS),
                HOBBITS,
                "excludes[Gollum]",
                "Subject does not include 'Gollum'"
        );
    }

    // -------------------------------------------------------------------------
    // includesAll
    // -------------------------------------------------------------------------

    @Test
    void givenAllElements_whenIncludesAll_thenPasses() {
        assertPasses(
                SequenceConditions.includesAll(List.of("Frodo", "Sam"), OPERATIONS),
                HOBBITS,
                "includesAll",
                "All desired elements found in subject"
        );
    }

    @Test
    void givenOneMissing_whenIncludesAll_thenFailsWithMissing() {
        assertFails(
                SequenceConditions.includesAll(List.of("Frodo", "Gollum"), OPERATIONS),
                HOBBITS,
                "includesAll",
                "The following desired elements were not found: [Gollum]"
        );
    }

    @Test
    void givenLookAlike_whenIncludesAll_thenHintShowsTypes() {
        assertFails(
                SequenceConditions.includesAll(List.of(1L), OPERATIONS),
                List.of(1),
                "includesAll",
                "The following desired elements were not found: [1]. "
                        + "Subject does not include 1 (Long), but it includes 1 (Integer)"
        );
    }

    @Test
    void givenNullElements_whenIncludesAll_thenPasses() {
        assertPasses(SequenceConditions.includesAll(null, OPERATIONS), HOBBITS, "includesAll", NULL_PASSES);
    }

    // -------------------------------------------------------------------------
    // includesAny
    // -------------------------------------------------------------------------

    @Test
    void givenOneElement_whenIncludesAny_thenPassesWithFound() {
        assertPasses(
                SequenceConditions.includesAny(List.of("Sam", "Gollum"), OPERATIONS),
                HOBBITS,
                "includesAny",
                "At least one desired element found in subject: [Sam]"
        );
    }

    @Test
    void givenNoElements_whenIncludesAny_thenFails() {
        assertFails(
                SequenceConditions.includesAny(List.of("Gollum"), OPERATIONS),
                HOBBITS,
                "includesAny",
                "No desired elements found in subject"
        );
    }

    @Test
    void givenNullElements_whenIncludesAny_thenPasses() {
        assertPasses(SequenceConditions.includesAny(null, OPERATIONS), HOBBITS, "includesAny", NULL_PASSES);
    }

    // -------------------------------------------------------------------------
    // excludesAll
    // -------------------------------------------------------------------------

    @Test
    void givenNoElements_whenExcludesAll_thenPasses() {
        assertPasses(
                SequenceConditions.excludesAll(List.of("Gollum"), OPERATIONS),
                HOBBITS,
                "excludesAll",
                "No desired elements found in subject"
        );
    }

    @Test
    void givenOneElement_whenExcludesAll_thenFailsWithFound() {
        assertFails(
                SequenceConditions.excludesAll(List.of("Sam", "Gollum"), OPERATIONS),
                HOBBITS,
                "excludesAll",
                "At least one desired element found in subject: [Sam]"
        );
    }

    @Test
    void givenNullElements_whenExcludesAll_thenPasses() {
        assertPasses(SequenceConditions.excludesAll(null, OPERATIONS), HOBBITS, "excludesAll", NULL_PASSES);
    }

    // -------------------------------------------------------------------------
    // excludesAny
    // -------------------------------------------------------------------------

    @Test
    void givenOneMissing_whenExcludesAny_thenPassesWithMissing() {
        assertPasses(
                SequenceConditions.excludesAny(List.of("Sam", "Gollum"), OPERATIONS),
                HOBBITS,
                "excludesAny",
                "The following desired elements were not found: [Gollum]"
        );
    }

    @Test
    void givenAllElements_whenExcludesAny_thenFails() {
        assertFails(
                SequenceConditions.excludesAny(List.of("Sam"), OPERATIONS),
                HOBBITS,
                "excludesAny",
                "All desired elements found in subject"
        );
    }

    @Test
    void givenNullElements_whenExcludesAny_thenPasses() {
        assertPasses(SequenceConditions.excludesAny(null, OPERATIONS), HOBBITS, "excludesAny", NULL_PASSES);
    }

    // -------------------------------------------------------------------------
    // occurrences
    // -------------------------------------------------------------------------

    @Test
    void givenNullOperations_whenOccurrences_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> SequenceConditions.occurrences(null));
    }

    @Test
    void givenElement_whenOccurrences_thenCounted() {
        assertPasses(
                SequenceConditions.occurrences(OPERATIONS).of("Frodo").exactly(2),
                HOBBITS,
                "includesExactly[Frodo, 2]",
                null
        );
    }

    // -------------------------------------------------------------------------
    // includesExactly
    // -------------------------------------------------------------------------

    @Test
    void whenIncludesExactly_thenOnlySameCountPasses() {
        assertFalse(passes(SequenceConditions.includesExactly("Frodo", 1, OPERATIONS)));
        assertTrue(passes(SequenceConditions.includesExactly("Frodo", 2, OPERATIONS)));
    }

    // -------------------------------------------------------------------------
    // includesMoreThan
    // -------------------------------------------------------------------------

    @Test
    void whenIncludesMoreThan_thenOnlyLowerCountPasses() {
        assertTrue(passes(SequenceConditions.includesMoreThan("Frodo", 1, OPERATIONS)));
        assertFalse(passes(SequenceConditions.includesMoreThan("Frodo", 2, OPERATIONS)));
    }

    // -------------------------------------------------------------------------
    // includesMoreThanOrEqualTo
    // -------------------------------------------------------------------------

    @Test
    void whenIncludesMoreThanOrEqualTo_thenSameOrLowerCountPasses() {
        assertTrue(passes(SequenceConditions.includesMoreThanOrEqualTo("Frodo", 2, OPERATIONS)));
        assertFalse(passes(SequenceConditions.includesMoreThanOrEqualTo("Frodo", 3, OPERATIONS)));
    }

    // -------------------------------------------------------------------------
    // includesLessThan
    // -------------------------------------------------------------------------

    @Test
    void whenIncludesLessThan_thenOnlyHigherCountPasses() {
        assertFalse(passes(SequenceConditions.includesLessThan("Frodo", 2, OPERATIONS)));
        assertTrue(passes(SequenceConditions.includesLessThan("Frodo", 3, OPERATIONS)));
    }

    // -------------------------------------------------------------------------
    // includesLessThanOrEqualTo
    // -------------------------------------------------------------------------

    @Test
    void whenIncludesLessThanOrEqualTo_thenSameOrHigherCountPasses() {
        assertFalse(passes(SequenceConditions.includesLessThanOrEqualTo("Frodo", 1, OPERATIONS)));
        assertTrue(passes(SequenceConditions.includesLessThanOrEqualTo("Frodo", 2, OPERATIONS)));
    }

    // -------------------------------------------------------------------------
    // allSatisfy
    // -------------------------------------------------------------------------

    @Test
    void givenNullPredicate_whenAllSatisfy_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> SequenceConditions.allSatisfy(null, OPERATIONS));
    }

    @Test
    void givenAllMatch_whenAllSatisfy_thenPasses() {
        assertPasses(
                SequenceConditions.allSatisfy(element -> element instanceof String, OPERATIONS),
                HOBBITS,
                "allSatisfy",
                "All elements satisfy condition"
        );
    }

    @Test
    void givenOneDoesNotMatch_whenAllSatisfy_thenFailsWithFirst() {
        assertFails(
                SequenceConditions.allSatisfy("Frodo"::equals, OPERATIONS),
                HOBBITS,
                "allSatisfy",
                "The first element that does not satisfy condition: Sam"
        );
    }

    // -------------------------------------------------------------------------
    // anySatisfies
    // -------------------------------------------------------------------------

    @Test
    void givenNullPredicate_whenAnySatisfies_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> SequenceConditions.anySatisfies(null, OPERATIONS));
    }

    @Test
    void givenOneMatches_whenAnySatisfies_thenPassesWithFirst() {
        assertPasses(
                SequenceConditions.anySatisfies("Sam"::equals, OPERATIONS),
                HOBBITS,
                "anySatisfies",
                "The first element that satisfies condition: Sam"
        );
    }

    @Test
    void givenNoneMatches_whenAnySatisfies_thenFails() {
        assertFails(
                SequenceConditions.anySatisfies("Gollum"::equals, OPERATIONS),
                HOBBITS,
                "anySatisfies",
                "No elements satisfy condition"
        );
    }

    // -------------------------------------------------------------------------
    // noneSatisfies
    // -------------------------------------------------------------------------

    @Test
    void givenNoneMatches_whenNoneSatisfies_thenPasses() {
        assertPasses(
                SequenceConditions.noneSatisfies("Gollum"::equals, OPERATIONS),
                HOBBITS,
                "noneSatisfies",
                "No elements satisfy condition"
        );
    }

    // -------------------------------------------------------------------------
    // doesNotIncludeExactly
    // -------------------------------------------------------------------------

    @Test
    void whenDoesNotIncludeExactly_thenOnlyOtherCountPasses() {
        assertTrue(passes(SequenceConditions.doesNotIncludeExactly("Frodo", 1, OPERATIONS)));
        assertFalse(passes(SequenceConditions.doesNotIncludeExactly("Frodo", 2, OPERATIONS)));
    }

    // -------------------------------------------------------------------------
    // notAllSatisfy
    // -------------------------------------------------------------------------

    @Test
    void givenNullPredicate_whenNotAllSatisfy_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> SequenceConditions.notAllSatisfy(null, OPERATIONS));
    }

    @Test
    void givenAllMatch_whenNotAllSatisfy_thenFails() {
        assertFails(
                SequenceConditions.notAllSatisfy(element -> element instanceof String, OPERATIONS),
                HOBBITS,
                "notAllSatisfy",
                "All elements satisfy condition"
        );
    }

    @Test
    void givenOneDoesNotMatch_whenNotAllSatisfy_thenPassesWithFirst() {
        assertPasses(
                SequenceConditions.notAllSatisfy("Frodo"::equals, OPERATIONS),
                HOBBITS,
                "notAllSatisfy",
                "The first element that does not satisfy condition: Sam"
        );
    }
}
