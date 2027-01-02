package io.github.libzeal.zeal.values.collection;

import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.values.collection.MapConditions.Noun;
import org.junit.jupiter.api.Test;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.BiPredicate;
import java.util.function.Predicate;

import static io.github.libzeal.zeal.values.core.test.ConditionAssertions.assertFails;
import static io.github.libzeal.zeal.values.core.test.ConditionAssertions.assertPasses;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MapConditionsTest {

    private static final Map<String, Object> BEARERS = new TreeMap<>(Map.of("Narya", "Gandalf", "Nenya", "Galadriel"));
    private static final BiPredicate<Map<String, Object>, String> CONTAINS_KEY = MapConditions::containsKey;

    // -------------------------------------------------------------------------
    // containsKey
    // -------------------------------------------------------------------------

    @Test
    void givenKey_whenContainsKey_thenTrue() {
        assertTrue(MapConditions.containsKey(BEARERS, "Narya"));
    }

    @Test
    void givenNullAndMapThatRejectsNull_whenContainsKey_thenFalse() {
        assertFalse(MapConditions.containsKey(Map.of(), null));
    }

    @Test
    void givenKeyAndMapThatThrows_whenContainsKey_thenExceptionThrown() {

        final Map<String, Object> throwing = new ThrowingMap();

        assertThrows(NullPointerException.class, () -> MapConditions.containsKey(throwing, "Narya"));
    }

    // -------------------------------------------------------------------------
    // containsValue
    // -------------------------------------------------------------------------

    @Test
    void givenValue_whenContainsValue_thenTrue() {
        assertTrue(MapConditions.containsValue(BEARERS, "Gandalf"));
    }

    @Test
    void givenNullAndMapThatRejectsNull_whenContainsValue_thenFalse() {
        assertFalse(MapConditions.containsValue(Map.of("Narya", "Gandalf"), null));
    }

    @Test
    void givenValueAndMapThatThrows_whenContainsValue_thenExceptionThrown() {

        final Map<String, Object> throwing = new ThrowingMap();

        assertThrows(NullPointerException.class, () -> MapConditions.containsValue(throwing, "Gandalf"));
    }

    // -------------------------------------------------------------------------
    // lookup
    // -------------------------------------------------------------------------

    @Test
    void givenKey_whenLookup_thenItsValueFound() {
        assertTrue(MapConditions.lookup(BEARERS, "Narya").matches("Gandalf"));
    }

    @Test
    void givenMissingKey_whenLookup_thenMissing() {
        assertTrue(MapConditions.lookup(BEARERS, "Vilya").isMissing());
    }

    // -------------------------------------------------------------------------
    // containsEntry
    // -------------------------------------------------------------------------

    @Test
    void givenEntry_whenContainsEntry_thenTrue() {
        assertTrue(MapConditions.containsEntry(BEARERS, Map.entry("Narya", "Gandalf")));
    }

    @Test
    void givenOtherValueForKey_whenContainsEntry_thenFalse() {
        assertFalse(MapConditions.containsEntry(BEARERS, Map.entry("Narya", "Galadriel")));
    }

    // -------------------------------------------------------------------------
    // includes
    // -------------------------------------------------------------------------

    private static Condition<Map<String, Object>> includesKey(final String key) {
        return MapConditions.includes(Noun.KEY, key, CONTAINS_KEY, Map::keySet);
    }

    @Test
    void givenIncluded_whenIncludes_thenPasses() {
        assertPasses(includesKey("Narya"), BEARERS, "includesKey[Narya]", null);
    }

    @Test
    void givenMissing_whenIncludes_thenFails() {
        assertFails(includesKey("Vilya"), BEARERS, "includesKey[Vilya]", null);
    }

    @Test
    void givenLookAlike_whenIncludes_thenHintShowsTypes() {
        assertFails(
                MapConditions.<Map<String, Object>, Object>includes(
                        Noun.VALUE, 1L, MapConditions::containsValue, Map::values
                ),
                Map.of("ring", 1),
                "includesValue[1]",
                "Subject does not include value 1 (Long), but it includes value 1 (Integer)"
        );
    }

    @Test
    void givenNullSubject_whenIncludes_thenFails() {
        assertFails(includesKey("Narya"), null, "includesKey[Narya]", null);
    }

    // -------------------------------------------------------------------------
    // excludes
    // -------------------------------------------------------------------------

    @Test
    void givenIncluded_whenExcludes_thenFails() {
        assertFails(MapConditions.excludes(Noun.KEY, "Narya", CONTAINS_KEY), BEARERS, "excludesKey[Narya]", null);
    }

    @Test
    void givenMissing_whenExcludes_thenPasses() {
        assertPasses(MapConditions.excludes(Noun.KEY, "Vilya", CONTAINS_KEY), BEARERS, "excludesKey[Vilya]", null);
    }

    // -------------------------------------------------------------------------
    // includesAll
    // -------------------------------------------------------------------------

    private static Condition<Map<String, Object>> includesAllKeys(final List<String> keys) {
        return MapConditions.includesAll(Noun.KEY, keys, CONTAINS_KEY, Map::keySet);
    }

    @Test
    void givenAllIncluded_whenIncludesAll_thenPasses() {
        assertPasses(
                includesAllKeys(List.of("Narya", "Nenya")),
                BEARERS,
                "includesAllKeys",
                "All desired keys found in subject"
        );
    }

    @Test
    void givenOneMissing_whenIncludesAll_thenFailsWithMissing() {
        assertFails(
                includesAllKeys(List.of("Narya", "Vilya")),
                BEARERS,
                "includesAllKeys",
                "The following desired keys were not found: [Vilya]"
        );
    }

    @Test
    void givenLookAlike_whenIncludesAll_thenHintShowsTypes() {
        assertFails(
                MapConditions.<Map<String, Object>, Object>includesAll(
                        Noun.VALUE, List.of(1L), MapConditions::containsValue, Map::values
                ),
                Map.of("ring", 1),
                "includesAllValues",
                "The following desired values were not found: [1]. "
                        + "Subject does not include value 1 (Long), but it includes value 1 (Integer)"
        );
    }

    @Test
    void givenNullKeys_whenIncludesAll_thenPasses() {
        assertPasses(
                includesAllKeys(null), BEARERS, "includesAllKeys", "Desired keys is (null), which passes by default"
        );
    }

    // -------------------------------------------------------------------------
    // includesAny
    // -------------------------------------------------------------------------

    private static Condition<Map<String, Object>> includesAnyKeys(final List<String> keys) {
        return MapConditions.includesAny(Noun.KEY, keys, CONTAINS_KEY);
    }

    @Test
    void givenOneIncluded_whenIncludesAny_thenPassesWithFound() {
        assertPasses(
                includesAnyKeys(List.of("Narya", "Vilya")),
                BEARERS,
                "includesAnyKeys",
                "The following desired keys were found: [Narya]"
        );
    }

    @Test
    void givenNoneIncluded_whenIncludesAny_thenFails() {
        assertFails(
                includesAnyKeys(List.of("Vilya")), BEARERS, "includesAnyKeys", "No desired keys found in subject"
        );
    }

    @Test
    void givenNullKeys_whenIncludesAny_thenPasses() {
        assertPasses(
                includesAnyKeys(null), BEARERS, "includesAnyKeys", "Desired keys is (null), which passes by default"
        );
    }

    // -------------------------------------------------------------------------
    // excludesAll
    // -------------------------------------------------------------------------

    private static Condition<Map<String, Object>> excludesAllKeys(final List<String> keys) {
        return MapConditions.excludesAll(Noun.KEY, keys, CONTAINS_KEY);
    }

    @Test
    void givenNoneIncluded_whenExcludesAll_thenPasses() {
        assertPasses(
                excludesAllKeys(List.of("Vilya")), BEARERS, "excludesAllKeys", "No desired keys found in subject"
        );
    }

    @Test
    void givenOneIncluded_whenExcludesAll_thenFailsWithFound() {
        assertFails(
                excludesAllKeys(List.of("Narya", "Vilya")),
                BEARERS,
                "excludesAllKeys",
                "The following desired keys were found: [Narya]"
        );
    }

    @Test
    void givenNullKeys_whenExcludesAll_thenPasses() {
        assertPasses(
                excludesAllKeys(null), BEARERS, "excludesAllKeys", "Desired keys is (null), which passes by default"
        );
    }

    // -------------------------------------------------------------------------
    // excludesAny
    // -------------------------------------------------------------------------

    private static Condition<Map<String, Object>> excludesAnyKeys(final List<String> keys) {
        return MapConditions.excludesAny(Noun.KEY, keys, CONTAINS_KEY);
    }

    @Test
    void givenOneMissing_whenExcludesAny_thenPassesWithMissing() {
        assertPasses(
                excludesAnyKeys(List.of("Narya", "Vilya")),
                BEARERS,
                "excludesAnyKeys",
                "The following desired keys were not found: [Vilya]"
        );
    }

    @Test
    void givenAllIncluded_whenExcludesAny_thenFails() {
        assertFails(
                excludesAnyKeys(List.of("Narya")), BEARERS, "excludesAnyKeys", "All desired keys found in subject"
        );
    }

    @Test
    void givenNullKeys_whenExcludesAny_thenPasses() {
        assertPasses(
                excludesAnyKeys(null), BEARERS, "excludesAnyKeys", "Desired keys is (null), which passes by default"
        );
    }

    // -------------------------------------------------------------------------
    // includesEntry
    // -------------------------------------------------------------------------

    @Test
    void givenEntry_whenIncludesEntry_thenPasses() {
        assertPasses(
                MapConditions.<String, Object>includesEntry("Narya", "Gandalf"),
                BEARERS,
                "includesEntry[Narya, Gandalf]",
                "Subject includes entry[Narya=Gandalf]"
        );
    }

    @Test
    void givenOtherValue_whenIncludesEntry_thenFailsWithValueOfKey() {
        assertFails(
                MapConditions.<String, Object>includesEntry("Narya", "Sauron"),
                BEARERS,
                "includesEntry[Narya, Sauron]",
                "Key 'Narya' maps to 'Gandalf'"
        );
    }

    @Test
    void givenMissingKey_whenIncludesEntry_thenFails() {
        assertFails(
                MapConditions.<String, Object>includesEntry("Vilya", "Elrond"),
                BEARERS,
                "includesEntry[Vilya, Elrond]",
                "Key 'Vilya' not found in subject"
        );
    }

    // -------------------------------------------------------------------------
    // excludesEntry
    // -------------------------------------------------------------------------

    @Test
    void givenEntry_whenExcludesEntry_thenFails() {
        assertFails(
                MapConditions.<String, Object>excludesEntry("Narya", "Gandalf"),
                BEARERS,
                "excludesEntry[Narya, Gandalf]",
                "Subject includes entry[Narya=Gandalf]"
        );
    }

    // -------------------------------------------------------------------------
    // hasValueMatching
    // -------------------------------------------------------------------------

    private static Condition<Map<String, Object>> hasGandalf(final String key) {
        return MapConditions.hasValueMatching(key, "Gandalf"::equals);
    }

    @Test
    void givenMatchingValue_whenHasValueMatching_thenPasses() {
        assertPasses(hasGandalf("Narya"), BEARERS, "hasValueMatching[Narya]", "Key 'Narya' maps to 'Gandalf'");
    }

    @Test
    void givenOtherValue_whenHasValueMatching_thenFails() {
        assertFails(hasGandalf("Nenya"), BEARERS, "hasValueMatching[Nenya]", "Key 'Nenya' maps to 'Galadriel'");
    }

    @Test
    void givenMissingKey_whenHasValueMatching_thenFails() {
        assertFails(hasGandalf("Vilya"), BEARERS, "hasValueMatching[Vilya]", "Key 'Vilya' not found in subject");
    }

    // -------------------------------------------------------------------------
    // hasKeysExactly
    // -------------------------------------------------------------------------

    private static Condition<Map<String, Object>> hasKeysExactly(final List<String> keys) {
        return MapConditions.hasKeysExactly(keys);
    }

    @Test
    void givenSameKeys_whenHasKeysExactly_thenPasses() {
        assertPasses(
                hasKeysExactly(List.of("Nenya", "Narya", "Narya")),
                BEARERS,
                "hasKeysExactly",
                "Subject has exactly the desired keys"
        );
    }

    @Test
    void givenMissingKey_whenHasKeysExactly_thenFailsWithDifference() {
        assertFails(
                hasKeysExactly(List.of("Narya", "Vilya")),
                BEARERS,
                "hasKeysExactly",
                "Desired keys not found: [Vilya], unexpected keys: [Nenya]"
        );
    }

    @Test
    void givenUnexpectedKey_whenHasKeysExactly_thenFailsWithDifference() {
        assertFails(
                hasKeysExactly(List.of("Narya")),
                BEARERS,
                "hasKeysExactly",
                "Desired keys not found: [], unexpected keys: [Nenya]"
        );
    }

    @Test
    void givenNullKeys_whenHasKeysExactly_thenFails() {
        assertFails(hasKeysExactly(null), BEARERS, "hasKeysExactly", "Cannot compare to (null) keys");
    }

    // -------------------------------------------------------------------------
    // valueOccurrences
    // -------------------------------------------------------------------------

    @Test
    void givenRepeatedValue_whenValueOccurrences_thenCounted() {
        assertPasses(
                MapConditions.<String, Object>valueOccurrences().of("Frodo").exactly(2),
                Map.of("ring", "Frodo", "Sting", "Frodo", "staff", "Gandalf"),
                "includesValueExactly[Frodo, 2]",
                null
        );
    }

    // -------------------------------------------------------------------------
    // allSatisfy
    // -------------------------------------------------------------------------

    private static Condition<Map<String, Object>> allKeysSatisfy(final Predicate<String> predicate) {
        return MapConditions.allSatisfy(Noun.KEY, Map::keySet, predicate);
    }

    @Test
    void givenAllMatch_whenAllSatisfy_thenPasses() {
        assertPasses(
                allKeysSatisfy(key -> key.startsWith("N")),
                BEARERS,
                "allKeysSatisfy",
                "All keys satisfy condition"
        );
    }

    @Test
    void givenOneDoesNotMatch_whenAllSatisfy_thenFailsWithFirst() {
        assertFails(
                allKeysSatisfy("Narya"::equals),
                BEARERS,
                "allKeysSatisfy",
                "The first key that does not satisfy condition: Nenya"
        );
    }

    // -------------------------------------------------------------------------
    // anySatisfies
    // -------------------------------------------------------------------------

    private static Condition<Map<String, Object>> anyEntrySatisfies(
            final Predicate<Map.Entry<String, Object>> predicate
    ) {
        return MapConditions.anySatisfies(Noun.ENTRY, MapConditions::entriesOf, predicate);
    }

    @Test
    void givenOneMatches_whenAnySatisfies_thenPassesWithFirst() {
        assertPasses(
                anyEntrySatisfies(entry -> entry.getValue().equals("Galadriel")),
                BEARERS,
                "anyEntrySatisfies",
                "The first entry that satisfies condition: entry[Nenya=Galadriel]"
        );
    }

    @Test
    void givenNoneMatches_whenAnySatisfies_thenFails() {
        assertFails(
                anyEntrySatisfies(entry -> entry.getKey().isEmpty()),
                BEARERS,
                "anyEntrySatisfies",
                "No entries satisfy condition"
        );
    }

    // -------------------------------------------------------------------------
    // noneSatisfy
    // -------------------------------------------------------------------------

    @Test
    void givenNoneMatches_whenNoneSatisfy_thenPasses() {
        assertPasses(
                MapConditions.<Map<String, Object>, String>noneSatisfy(Noun.KEY, Map::keySet, String::isEmpty),
                BEARERS,
                "noKeySatisfies",
                "No keys satisfy condition"
        );
    }

    // -------------------------------------------------------------------------
    // entriesOf
    // -------------------------------------------------------------------------

    @Test
    void givenEntriesOfMapChangedAfterwards_whenEntriesOf_thenCopiesKept() {

        final Map<String, String> bearers = new HashMap<>(Map.of("ring", "Frodo"));
        final Collection<Map.Entry<String, String>> entries = MapConditions.entriesOf(bearers);

        bearers.put("ring", "Sam");

        assertEquals(List.of(Map.entry("ring", "Frodo")), entries);
    }

    // -------------------------------------------------------------------------
    // doesNotHaveValueMatching
    // -------------------------------------------------------------------------

    @Test
    void whenDoesNotHaveValueMatching_thenOnlyOtherValueOrMissingKeyPasses() {

        final Predicate<Object> isGandalf = "Gandalf"::equals;

        assertFails(
                MapConditions.doesNotHaveValueMatching("Narya", isGandalf),
                BEARERS,
                "doesNotHaveValueMatching[Narya]",
                "Key 'Narya' maps to 'Gandalf'"
        );
        assertPasses(
                MapConditions.doesNotHaveValueMatching("Nenya", isGandalf),
                BEARERS,
                "doesNotHaveValueMatching[Nenya]",
                "Key 'Nenya' maps to 'Galadriel'"
        );
        assertPasses(
                MapConditions.doesNotHaveValueMatching("Vilya", isGandalf),
                BEARERS,
                "doesNotHaveValueMatching[Vilya]",
                "Key 'Vilya' not found in subject"
        );
    }

    // -------------------------------------------------------------------------
    // doesNotHaveKeysExactly
    // -------------------------------------------------------------------------

    private static Condition<Map<String, Object>> doesNotHaveKeysExactly(final List<String> keys) {
        return MapConditions.doesNotHaveKeysExactly(keys);
    }

    @Test
    void givenSameKeys_whenDoesNotHaveKeysExactly_thenFails() {
        assertFails(
                doesNotHaveKeysExactly(List.of("Nenya", "Narya")),
                BEARERS,
                "doesNotHaveKeysExactly",
                "Subject has exactly the desired keys"
        );
    }

    @Test
    void givenOtherKeys_whenDoesNotHaveKeysExactly_thenPassesWithDifference() {
        assertPasses(
                doesNotHaveKeysExactly(List.of("Narya", "Vilya")),
                BEARERS,
                "doesNotHaveKeysExactly",
                "Desired keys not found: [Vilya], unexpected keys: [Nenya]"
        );
    }

    @Test
    void givenNullKeys_whenDoesNotHaveKeysExactly_thenFails() {
        assertFails(doesNotHaveKeysExactly(null), BEARERS, "doesNotHaveKeysExactly", "Cannot compare to (null) keys");
    }

    // -------------------------------------------------------------------------
    // doesNotIncludeValueExactly
    // -------------------------------------------------------------------------

    @Test
    void whenDoesNotIncludeValueExactly_thenOnlyOtherCountPasses() {
        assertFails(
                MapConditions.doesNotIncludeValueExactly("Gandalf", 1),
                BEARERS,
                "doesNotIncludeValueExactly[Gandalf, 1]",
                null
        );
        assertPasses(
                MapConditions.doesNotIncludeValueExactly("Gandalf", 2),
                BEARERS,
                "doesNotIncludeValueExactly[Gandalf, 2]",
                null
        );
    }

    // -------------------------------------------------------------------------
    // notAllSatisfy
    // -------------------------------------------------------------------------

    private static Condition<Map<String, Object>> notAllKeysSatisfy(final Predicate<String> predicate) {
        return MapConditions.notAllSatisfy(Noun.KEY, Map::keySet, predicate);
    }

    @Test
    void givenAllMatch_whenNotAllSatisfy_thenFails() {
        assertFails(
                notAllKeysSatisfy(key -> key.startsWith("N")),
                BEARERS,
                "notAllKeysSatisfy",
                "All keys satisfy condition"
        );
    }

    @Test
    void givenOneDoesNotMatch_whenNotAllSatisfy_thenPassesWithFirst() {
        assertPasses(
                notAllKeysSatisfy("Narya"::equals),
                BEARERS,
                "notAllKeysSatisfy",
                "The first key that does not satisfy condition: Nenya"
        );
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    // Fails to look for any key or value
    private static final class ThrowingMap extends HashMap<String, Object> {

        @Override
        public boolean containsKey(final Object key) {
            throw new NullPointerException();
        }

        @Override
        public boolean containsValue(final Object value) {
            throw new NullPointerException();
        }
    }
}
