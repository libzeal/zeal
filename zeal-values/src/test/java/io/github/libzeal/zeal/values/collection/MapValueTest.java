package io.github.libzeal.zeal.values.collection;

import io.github.libzeal.zeal.logic.evaluation.Rationale;
import io.github.libzeal.zeal.values.BaseValueTest;
import io.github.libzeal.zeal.values.core.test.Case;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.AbstractMap.SimpleEntry;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static io.github.libzeal.zeal.values.core.test.Case.fails;
import static io.github.libzeal.zeal.values.core.test.Case.passes;
import static io.github.libzeal.zeal.values.core.test.Described.described;
import static java.util.Map.entry;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class MapValueTest extends BaseValueTest<Map<String, Integer>, MapValue<String, Integer>> {

    private static final String NULL_KEYS_HINT = "Desired keys is (null), which passes by default";
    private static final String NULL_VALUES_HINT = "Desired values is (null), which passes by default";
    private static final String NULL_ENTRIES_HINT = "Desired entries is (null), which passes by default";

    @Override
    protected MapValue<String, Integer> expression(final Map<String, Integer> value) {
        return new MapValue<>(value);
    }

    @Override
    protected Map<String, Integer> nonNullValueA() {
        return Map.of("a", 1);
    }

    @Override
    protected Map<String, Integer> nonNullValueB() {
        return Map.of("b", 3);
    }

    // Keeps insertion order (so messages are predictable) and permits nulls
    private static Map<String, Integer> mapOf(final Object... keysAndValues) {

        final Map<String, Integer> map = new LinkedHashMap<>();

        for (int i = 0; i < keysAndValues.length; i += 2) {
            map.put((String) keysAndValues[i], (Integer) keysAndValues[i + 1]);
        }

        return map;
    }

    private static Map<String, Integer> caseInsensitiveMapOf(final Object... keysAndValues) {

        final Map<String, Integer> map = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        map.putAll(mapOf(keysAndValues));

        return map;
    }

    // -------------------------------------------------------------------------
    // isEmpty
    // -------------------------------------------------------------------------

    private static Stream<Case<Map<String, Integer>>> isEmptyCases() {
        return Stream.of(
                passes(Map.of(), "size = 0"),
                fails(mapOf("a", 1), "size = 1"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isEmptyCases")
    void whenIsEmpty_thenOutcomeIsCorrect(final Case<Map<String, Integer>> testCase) {
        newTestCase(testCase)
                .expression(MapValue::isEmpty)
                .name("isEmpty")
                .expected("size = 0")
                .run();
    }

    // -------------------------------------------------------------------------
    // isNotEmpty
    // -------------------------------------------------------------------------

    @Test
    void givenNonEmptyMap_whenIsNotEmpty_thenTrue() {
        newTestCase()
            .subject(mapOf("a", 1))
            .expression(MapValue::isNotEmpty)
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
    void givenSameSize_whenHasSizeOf_thenTrue() {
        newTestCase()
            .subject(mapOf("a", 1, "b", 2))
            .expression(value -> value.hasSizeOf(2))
            .result(true)
            .name("hasSizeOf[2]")
            .expected("size = 2")
            .actual("size = 2")
            .run();
    }

    // -------------------------------------------------------------------------
    // doesNotHaveSizeOf
    // -------------------------------------------------------------------------

    @Test
    void givenSameSize_whenDoesNotHaveSizeOf_thenFalse() {
        newTestCase()
            .subject(mapOf("a", 1, "b", 2))
            .expression(value -> value.doesNotHaveSizeOf(2))
            .result(false)
            .name("doesNotHaveSizeOf[2]")
            .expected("size != 2")
            .actual("size = 2")
            .run();
    }

    // -------------------------------------------------------------------------
    // isLongerThan
    // -------------------------------------------------------------------------

    @Test
    void givenSameSize_whenIsLongerThan_thenFalse() {
        newTestCase()
            .subject(mapOf("a", 1, "b", 2))
            .expression(value -> value.isLongerThan(2))
            .result(false)
            .name("isLongerThan[2]")
            .expected("size > 2")
            .actual("size = 2")
            .run();
    }

    // -------------------------------------------------------------------------
    // isLongerThanOrEqualTo
    // -------------------------------------------------------------------------

    @Test
    void givenSameSize_whenIsLongerThanOrEqualTo_thenTrue() {
        newTestCase()
            .subject(mapOf("a", 1, "b", 2))
            .expression(value -> value.isLongerThanOrEqualTo(2))
            .result(true)
            .name("isLongerThanOrEqualTo[2]")
            .expected("size >= 2")
            .actual("size = 2")
            .run();
    }

    // -------------------------------------------------------------------------
    // isShorterThan
    // -------------------------------------------------------------------------

    @Test
    void givenSameSize_whenIsShorterThan_thenFalse() {
        newTestCase()
            .subject(mapOf("a", 1, "b", 2))
            .expression(value -> value.isShorterThan(2))
            .result(false)
            .name("isShorterThan[2]")
            .expected("size < 2")
            .actual("size = 2")
            .run();
    }

    // -------------------------------------------------------------------------
    // isShorterThanOrEqualTo
    // -------------------------------------------------------------------------

    @Test
    void givenSameSize_whenIsShorterThanOrEqualTo_thenTrue() {
        newTestCase()
            .subject(mapOf("a", 1, "b", 2))
            .expression(value -> value.isShorterThanOrEqualTo(2))
            .result(true)
            .name("isShorterThanOrEqualTo[2]")
            .expected("size <= 2")
            .actual("size = 2")
            .run();
    }

    // -------------------------------------------------------------------------
    // includesKey
    // -------------------------------------------------------------------------

    private static Stream<Arguments> includesKeyCases() {
        return Stream.of(
                arguments("a", passes(mapOf("a", 1), "includesKey[a]")),
                arguments("z", fails(mapOf("a", 1), "excludesKey[z]")),
                arguments("A", passes(caseInsensitiveMapOf("a", 1), "includesKey[A]")),
                arguments("a", fails(null, "(null)"))
        );
    }

    @ParameterizedTest(name = "{0}, {1}")
    @MethodSource("includesKeyCases")
    void whenIncludesKey_thenOutcomeIsCorrect(final String key, final Case<Map<String, Integer>> testCase) {
        newTestCase(testCase)
                .expression(value -> value.includesKey(key))
                .name("includesKey[" + key + "]")
                .expected("includesKey[" + key + "]")
                .run();
    }

    @Test
    void givenMapNotPermittingNullKeys_whenIncludesNullKey_thenFalse() {
        newTestCase()
            .subject(Map.of("a", 1))
            .expression(value -> value.includesKey(null))
            .result(false)
            .name("includesKey[(null)]")
            .expected("includesKey[(null)]")
            .actual("excludesKey[(null)]")
            .run();
    }

    @Test
    void givenMapWithNullKey_whenIncludesNullKey_thenTrue() {
        newTestCase()
            .subject(mapOf(null, 1))
            .expression(value -> value.includesKey(null))
            .result(true)
            .name("includesKey[(null)]")
            .expected("includesKey[(null)]")
            .actual("includesKey[(null)]")
            .run();
    }

    // -------------------------------------------------------------------------
    // excludesKey
    // -------------------------------------------------------------------------

    @Test
    void givenKeyPresent_whenExcludesKey_thenFalse() {
        newTestCase()
            .subject(mapOf("a", 1))
            .expression(value -> value.excludesKey("a"))
            .result(false)
            .name("excludesKey[a]")
            .expected("excludesKey[a]")
            .actual("includesKey[a]")
            .run();
    }

    @Test
    void givenMapNotPermittingNullKeys_whenExcludesNullKey_thenTrue() {
        newTestCase()
            .subject(Map.of("a", 1))
            .expression(value -> value.excludesKey(null))
            .result(true)
            .name("excludesKey[(null)]")
            .expected("excludesKey[(null)]")
            .actual("excludesKey[(null)]")
            .run();
    }

    // -------------------------------------------------------------------------
    // includesAllKeysOf
    // -------------------------------------------------------------------------

    @Test
    void givenAllKeysPresent_whenIncludesAllKeysOf_thenTrue() {
        newTestCase()
            .subject(mapOf("a", 1, "b", 2))
            .expression(value -> value.includesAllKeysOf("a", "b"))
            .result(true)
            .name("includesAllKeys")
            .expected("All desired keys found in subject")
            .actual("All desired keys found in subject")
            .hint("All desired keys found in subject")
            .run();
    }

    // -------------------------------------------------------------------------
    // includesAllKeys
    // -------------------------------------------------------------------------

    @Test
    void givenOneKeyMissing_whenIncludesAllKeys_thenFalse() {
        newTestCase()
            .subject(mapOf("a", 1, "b", 2))
            .expression(value -> value.includesAllKeys(List.of("a", "z")))
            .result(false)
            .name("includesAllKeys")
            .expected("All desired keys found in subject")
            .actual("At least one desired key not found in subject")
            .hint("The following desired keys were not found: [z]")
            .run();
    }

    @Test
    void givenNullDesired_whenIncludesAllKeys_thenTrue() {
        newTestCase()
            .subject(mapOf("a", 1))
            .expression(value -> value.includesAllKeys(null))
            .result(true)
            .name("includesAllKeys")
            .expected("(always passes)")
            .actual(described(mapOf("a", 1)))
            .hint(NULL_KEYS_HINT)
            .run();
    }

    @Test
    void givenManyKeysMissing_whenIncludesAllKeys_thenEveryMissingKeyListed() {

        final List<String> desired = IntStream.rangeClosed(1, 30).mapToObj(i -> "k" + i).toList();

        newTestCase()
            .subject(mapOf("a", 1))
            .expression(value -> value.includesAllKeys(desired))
            .result(false)
            .name("includesAllKeys")
            .expected("All desired keys found in subject")
            .actual("At least one desired key not found in subject")
            .hint("The following desired keys were not found: " + desired)
            .run();
    }

    // -------------------------------------------------------------------------
    // includesAnyKeysOf
    // -------------------------------------------------------------------------

    @Test
    void givenOneKeyPresent_whenIncludesAnyKeysOf_thenTrue() {
        newTestCase()
            .subject(mapOf("a", 1, "b", 2))
            .expression(value -> value.includesAnyKeysOf("z", "b"))
            .result(true)
            .name("includesAnyKeys")
            .expected("At least one desired key found in subject")
            .actual("At least one desired key found in subject")
            .hint("The following desired keys were found: [b]")
            .run();
    }

    // -------------------------------------------------------------------------
    // includesAnyKeys
    // -------------------------------------------------------------------------

    @Test
    void givenNoKeysPresent_whenIncludesAnyKeys_thenFalse() {
        newTestCase()
            .subject(mapOf("a", 1))
            .expression(value -> value.includesAnyKeys(List.of("y", "z")))
            .result(false)
            .name("includesAnyKeys")
            .expected("At least one desired key found in subject")
            .actual("No desired keys found in subject")
            .hint("No desired keys found in subject")
            .run();
    }

    // -------------------------------------------------------------------------
    // excludesAllKeysOf
    // -------------------------------------------------------------------------

    @Test
    void givenOneKeyPresent_whenExcludesAllKeysOf_thenFalse() {
        newTestCase()
            .subject(mapOf("a", 1))
            .expression(value -> value.excludesAllKeysOf("a", "z"))
            .result(false)
            .name("excludesAllKeys")
            .expected("No desired keys found in subject")
            .actual("At least one desired key found in subject")
            .hint("The following desired keys were found: [a]")
            .run();
    }

    // -------------------------------------------------------------------------
    // excludesAllKeys
    // -------------------------------------------------------------------------

    @Test
    void givenNoKeysPresent_whenExcludesAllKeys_thenTrue() {
        newTestCase()
            .subject(mapOf("a", 1))
            .expression(value -> value.excludesAllKeys(List.of("y", "z")))
            .result(true)
            .name("excludesAllKeys")
            .expected("No desired keys found in subject")
            .actual("No desired keys found in subject")
            .hint("No desired keys found in subject")
            .run();
    }

    @Test
    void givenNullUndesired_whenExcludesAllKeys_thenTrue() {
        newTestCase()
            .subject(mapOf("a", 1))
            .expression(value -> value.excludesAllKeys(null))
            .result(true)
            .name("excludesAllKeys")
            .expected("(always passes)")
            .actual(described(mapOf("a", 1)))
            .hint(NULL_KEYS_HINT)
            .run();
    }

    // -------------------------------------------------------------------------
    // excludesAnyKeysOf
    // -------------------------------------------------------------------------

    @Test
    void givenOneKeyMissing_whenExcludesAnyKeysOf_thenTrue() {
        newTestCase()
            .subject(mapOf("a", 1))
            .expression(value -> value.excludesAnyKeysOf("a", "z"))
            .result(true)
            .name("excludesAnyKeys")
            .expected("At least one desired key not found in subject")
            .actual("At least one desired key not found in subject")
            .hint("The following desired keys were not found: [z]")
            .run();
    }

    // -------------------------------------------------------------------------
    // excludesAnyKeys
    // -------------------------------------------------------------------------

    @Test
    void givenAllKeysPresent_whenExcludesAnyKeys_thenFalse() {
        newTestCase()
            .subject(mapOf("a", 1, "b", 2))
            .expression(value -> value.excludesAnyKeys(List.of("a", "b")))
            .result(false)
            .name("excludesAnyKeys")
            .expected("At least one desired key not found in subject")
            .actual("All desired keys found in subject")
            .hint("All desired keys found in subject")
            .run();
    }

    @Test
    void givenNullUndesired_whenExcludesAnyKeys_thenTrue() {
        newTestCase()
            .subject(mapOf("a", 1))
            .expression(value -> value.excludesAnyKeys(null))
            .result(true)
            .name("excludesAnyKeys")
            .expected("(always passes)")
            .actual(described(mapOf("a", 1)))
            .hint(NULL_KEYS_HINT)
            .run();
    }

    // -------------------------------------------------------------------------
    // hasKeysExactlyOf
    // -------------------------------------------------------------------------

    @Test
    void givenSameKeys_whenHasKeysExactlyOf_thenTrue() {
        newTestCase()
            .subject(mapOf("a", 1, "b", 2))
            .expression(value -> value.hasKeysExactlyOf("b", "a"))
            .result(true)
            .name("hasKeysExactly")
            .expected("keys = [b, a]")
            .actual("keys = [a, b]")
            .hint("Subject has exactly the desired keys")
            .run();
    }

    @Test
    void givenDuplicateDesiredKeys_whenHasKeysExactlyOf_thenDuplicatesIgnored() {
        newTestCase()
            .subject(mapOf("a", 1))
            .expression(value -> value.hasKeysExactlyOf("a", "a"))
            .result(true)
            .name("hasKeysExactly")
            .expected("keys = [a]")
            .actual("keys = [a]")
            .hint("Subject has exactly the desired keys")
            .run();
    }

    // -------------------------------------------------------------------------
    // hasKeysExactly
    // -------------------------------------------------------------------------

    @Test
    void givenUnexpectedKey_whenHasKeysExactly_thenFalse() {
        newTestCase()
            .subject(mapOf("a", 1, "b", 2))
            .expression(value -> value.hasKeysExactly(List.of("a")))
            .result(false)
            .name("hasKeysExactly")
            .expected("keys = [a]")
            .actual("keys = [a, b]")
            .hint("Desired keys not found: [], unexpected keys: [b]")
            .run();
    }

    @Test
    void givenMissingKey_whenHasKeysExactly_thenFalse() {
        newTestCase()
            .subject(mapOf("a", 1))
            .expression(value -> value.hasKeysExactly(List.of("a", "c")))
            .result(false)
            .name("hasKeysExactly")
            .expected("keys = [a, c]")
            .actual("keys = [a]")
            .hint("Desired keys not found: [c], unexpected keys: []")
            .run();
    }

    @Test
    void givenSortedMapWithCaseInsensitiveOrder_whenHasKeysExactlyWithDifferentCase_thenTrue() {
        newTestCase()
            .subject(caseInsensitiveMapOf("a", 1, "b", 2))
            .expression(value -> value.hasKeysExactlyOf("A", "B"))
            .result(true)
            .name("hasKeysExactly")
            .expected("keys = [A, B]")
            .actual("keys = [a, b]")
            .hint("Subject has exactly the desired keys")
            .run();
    }

    @Test
    void givenNullDesired_whenHasKeysExactly_thenFalse() {
        newTestCase()
            .subject(mapOf("a", 1))
            .expression(value -> value.hasKeysExactly(null))
            .result(false)
            .name("hasKeysExactly")
            .expected("(always fails)")
            .actual("{a=1}")
            .hint("Cannot compare to (null) keys")
            .run();
    }

    @Test
    void givenLongKeysThatDifferAtTheirEnds_whenHasKeysExactly_thenExpectedAndActualDiffer() {

        final List<Integer> actual = IntStream.rangeClosed(1, 30).boxed().toList();
        final List<Integer> expected = Stream.concat(actual.stream().limit(29), Stream.of(99)).toList();
        final Rationale rationale = new MapValue<>(Map.of(actual, 1)).hasKeysExactly(List.of(expected))
                .evaluate(defaults())
                .cause()
                .traces()
                .getFirst()
                .rootCause()
                .rationale();

        assertTrue(rationale.expected().toString().endsWith("29, 99]]"));
        assertTrue(rationale.actual().toString().endsWith("29, 30]]"));
    }

    // -------------------------------------------------------------------------
    // includesValue
    // -------------------------------------------------------------------------

    @Test
    void givenValuePresent_whenIncludesValue_thenTrue() {
        newTestCase()
            .subject(mapOf("a", 1))
            .expression(value -> value.includesValue(1))
            .result(true)
            .name("includesValue[1]")
            .expected("includesValue[1]")
            .actual("includesValue[1]")
            .run();
    }

    @Test
    void givenMapNotPermittingNullValues_whenIncludesNullValue_thenFalse() {
        newTestCase()
            .subject(Map.of("a", 1))
            .expression(value -> value.includesValue(null))
            .result(false)
            .name("includesValue[(null)]")
            .expected("includesValue[(null)]")
            .actual("excludesValue[(null)]")
            .run();
    }

    @Test
    void givenMapWithNullValue_whenIncludesNullValue_thenTrue() {
        newTestCase()
            .subject(mapOf("a", null))
            .expression(value -> value.includesValue(null))
            .result(true)
            .name("includesValue[(null)]")
            .expected("includesValue[(null)]")
            .actual("includesValue[(null)]")
            .run();
    }

    // -------------------------------------------------------------------------
    // excludesValue
    // -------------------------------------------------------------------------

    @Test
    void givenValuePresent_whenExcludesValue_thenFalse() {
        newTestCase()
            .subject(mapOf("a", 1))
            .expression(value -> value.excludesValue(1))
            .result(false)
            .name("excludesValue[1]")
            .expected("excludesValue[1]")
            .actual("includesValue[1]")
            .run();
    }

    // -------------------------------------------------------------------------
    // includesAllValuesOf
    // -------------------------------------------------------------------------

    @Test
    void givenOneValueMissing_whenIncludesAllValuesOf_thenFalse() {
        newTestCase()
            .subject(mapOf("a", 1, "b", 2))
            .expression(value -> value.includesAllValuesOf(1, 3))
            .result(false)
            .name("includesAllValues")
            .expected("All desired values found in subject")
            .actual("At least one desired value not found in subject")
            .hint("The following desired values were not found: [3]")
            .run();
    }

    // -------------------------------------------------------------------------
    // includesAllValues
    // -------------------------------------------------------------------------

    @Test
    void givenNullDesired_whenIncludesAllValues_thenTrue() {
        newTestCase()
            .subject(mapOf("a", 1))
            .expression(value -> value.includesAllValues(null))
            .result(true)
            .name("includesAllValues")
            .expected("(always passes)")
            .actual(described(mapOf("a", 1)))
            .hint(NULL_VALUES_HINT)
            .run();
    }

    // -------------------------------------------------------------------------
    // includesAnyValuesOf
    // -------------------------------------------------------------------------

    @Test
    void givenOneValuePresent_whenIncludesAnyValuesOf_thenTrue() {
        newTestCase()
            .subject(mapOf("a", 1))
            .expression(value -> value.includesAnyValuesOf(3, 1))
            .result(true)
            .name("includesAnyValues")
            .expected("At least one desired value found in subject")
            .actual("At least one desired value found in subject")
            .hint("The following desired values were found: [1]")
            .run();
    }

    // -------------------------------------------------------------------------
    // includesAnyValues
    // -------------------------------------------------------------------------

    @Test
    void givenNoValuesPresent_whenIncludesAnyValues_thenFalse() {
        newTestCase()
            .subject(mapOf("a", 1))
            .expression(value -> value.includesAnyValues(List.of(2, 3)))
            .result(false)
            .name("includesAnyValues")
            .expected("At least one desired value found in subject")
            .actual("No desired values found in subject")
            .hint("No desired values found in subject")
            .run();
    }

    // -------------------------------------------------------------------------
    // excludesAllValuesOf
    // -------------------------------------------------------------------------

    @Test
    void givenNoValuesPresent_whenExcludesAllValuesOf_thenTrue() {
        newTestCase()
            .subject(mapOf("a", 1))
            .expression(value -> value.excludesAllValuesOf(2, 3))
            .result(true)
            .name("excludesAllValues")
            .expected("No desired values found in subject")
            .actual("No desired values found in subject")
            .hint("No desired values found in subject")
            .run();
    }

    // -------------------------------------------------------------------------
    // excludesAllValues
    // -------------------------------------------------------------------------

    @Test
    void givenOneValuePresent_whenExcludesAllValues_thenFalse() {
        newTestCase()
            .subject(mapOf("a", 1))
            .expression(value -> value.excludesAllValues(List.of(1, 3)))
            .result(false)
            .name("excludesAllValues")
            .expected("No desired values found in subject")
            .actual("At least one desired value found in subject")
            .hint("The following desired values were found: [1]")
            .run();
    }

    @Test
    void givenNullUndesired_whenExcludesAllValues_thenTrue() {
        newTestCase()
            .subject(mapOf("a", 1))
            .expression(value -> value.excludesAllValues(null))
            .result(true)
            .name("excludesAllValues")
            .expected("(always passes)")
            .actual(described(mapOf("a", 1)))
            .hint(NULL_VALUES_HINT)
            .run();
    }

    // -------------------------------------------------------------------------
    // excludesAnyValuesOf
    // -------------------------------------------------------------------------

    @Test
    void givenAllValuesPresent_whenExcludesAnyValuesOf_thenFalse() {
        newTestCase()
            .subject(mapOf("a", 1, "b", 2))
            .expression(value -> value.excludesAnyValuesOf(1, 2))
            .result(false)
            .name("excludesAnyValues")
            .expected("At least one desired value not found in subject")
            .actual("All desired values found in subject")
            .hint("All desired values found in subject")
            .run();
    }

    // -------------------------------------------------------------------------
    // excludesAnyValues
    // -------------------------------------------------------------------------

    @Test
    void givenOneValueMissing_whenExcludesAnyValues_thenTrue() {
        newTestCase()
            .subject(mapOf("a", 1))
            .expression(value -> value.excludesAnyValues(List.of(1, 3)))
            .result(true)
            .name("excludesAnyValues")
            .expected("At least one desired value not found in subject")
            .actual("At least one desired value not found in subject")
            .hint("The following desired values were not found: [3]")
            .run();
    }

    @Test
    void givenNullUndesired_whenExcludesAnyValues_thenTrue() {
        newTestCase()
            .subject(mapOf("a", 1))
            .expression(value -> value.excludesAnyValues(null))
            .result(true)
            .name("excludesAnyValues")
            .expected("(always passes)")
            .actual(described(mapOf("a", 1)))
            .hint(NULL_VALUES_HINT)
            .run();
    }

    // -------------------------------------------------------------------------
    // includesValueExactly
    // -------------------------------------------------------------------------

    @Test
    void givenValueTwice_whenIncludesValueExactlyTwice_thenTrue() {
        newTestCase()
            .subject(mapOf("a", 1, "b", 1, "c", 2))
            .expression(value -> value.includesValueExactly(1, 2))
            .result(true)
            .name("includesValueExactly[1, 2]")
            .expected("found '1' 2 times")
            .actual("found '1' 2 times")
            .run();
    }

    // -------------------------------------------------------------------------
    // includesValueOnce
    // -------------------------------------------------------------------------

    @Test
    void givenValueTwice_whenIncludesValueOnce_thenFalse() {
        newTestCase()
            .subject(mapOf("a", 1, "b", 1))
            .expression(value -> value.includesValueOnce(1))
            .result(false)
            .name("includesValueExactly[1, 1]")
            .expected("found '1' 1 time")
            .actual("found '1' 2 times")
            .run();
    }

    @Test
    void givenNullValueOnce_whenIncludesNullValueOnce_thenTrue() {
        newTestCase()
            .subject(mapOf("a", null, "b", 1))
            .expression(value -> value.includesValueOnce(null))
            .result(true)
            .name("includesValueExactly[(null), 1]")
            .expected("found '(null)' 1 time")
            .actual("found '(null)' 1 time")
            .run();
    }

    // -------------------------------------------------------------------------
    // includesValueMoreThan
    // -------------------------------------------------------------------------

    @Test
    void givenValueTwice_whenIncludesValueMoreThanOnce_thenTrue() {
        newTestCase()
            .subject(mapOf("a", 1, "b", 1))
            .expression(value -> value.includesValueMoreThan(1, 1))
            .result(true)
            .name("includesValueMoreThan[1, 1]")
            .expected("found '1' more than 1 time")
            .actual("found '1' 2 times")
            .run();
    }

    // -------------------------------------------------------------------------
    // includesValueMoreThanOrEqualTo
    // -------------------------------------------------------------------------

    @Test
    void givenValueTwice_whenIncludesValueMoreThanOrEqualToTwice_thenTrue() {
        newTestCase()
            .subject(mapOf("a", 1, "b", 1))
            .expression(value -> value.includesValueMoreThanOrEqualTo(1, 2))
            .result(true)
            .name("includesValueMoreThanOrEqualTo[1, 2]")
            .expected("found '1' more than or equal to 2 times")
            .actual("found '1' 2 times")
            .run();
    }

    // -------------------------------------------------------------------------
    // includesValueLessThan
    // -------------------------------------------------------------------------

    @Test
    void givenValueMissing_whenIncludesValueLessThanOnce_thenTrue() {
        newTestCase()
            .subject(mapOf("a", 1))
            .expression(value -> value.includesValueLessThan(3, 1))
            .result(true)
            .name("includesValueLessThan[3, 1]")
            .expected("found '3' less than 1 time")
            .actual("found '3' 0 times")
            .run();
    }

    // -------------------------------------------------------------------------
    // includesValueLessThanOrEqualTo
    // -------------------------------------------------------------------------

    @Test
    void givenValueTwice_whenIncludesValueLessThanOrEqualToOnce_thenFalse() {
        newTestCase()
            .subject(mapOf("a", 1, "b", 1))
            .expression(value -> value.includesValueLessThanOrEqualTo(1, 1))
            .result(false)
            .name("includesValueLessThanOrEqualTo[1, 1]")
            .expected("found '1' less than or equal to 1 time")
            .actual("found '1' 2 times")
            .run();
    }

    // -------------------------------------------------------------------------
    // includesEntry
    // -------------------------------------------------------------------------

    private static Stream<Arguments> includesEntryCases() {
        return Stream.of(
                arguments("a", 1, passes(mapOf("a", 1, "b", 2), "entry[a=1]", "Subject includes entry[a=1]")),
                arguments("a", 2, fails(mapOf("a", 1), "entry[a=1]", "Key 'a' maps to '1'")),
                arguments("z", 1, fails(mapOf("a", 1), "no entry for key 'z'", "Key 'z' not found in subject"))
        );
    }

    @ParameterizedTest(name = "{0}, {1}, {2}")
    @MethodSource("includesEntryCases")
    void whenIncludesEntry_thenOutcomeIsCorrect(
            final String key,
            final int entryValue,
            final Case<Map<String, Integer>> testCase
    ) {

        newTestCase(testCase)
                .expression(value -> value.includesEntry(key, entryValue))
                .name("includesEntry[" + key + ", " + entryValue + "]")
                .expected("entry[" + key + "=" + entryValue + "]")
                .run();
    }

    @Test
    void givenKeyMappedToNull_whenIncludesEntryWithNullValue_thenTrue() {
        newTestCase()
            .subject(mapOf("a", null))
            .expression(value -> value.includesEntry("a", null))
            .result(true)
            .name("includesEntry[a, (null)]")
            .expected("entry[a=(null)]")
            .actual("entry[a=(null)]")
            .hint("Subject includes entry[a=(null)]")
            .run();
    }

    @Test
    void givenKeyMissing_whenIncludesEntryWithNullValue_thenFalse() {
        newTestCase()
            .subject(mapOf("a", 1))
            .expression(value -> value.includesEntry("z", null))
            .result(false)
            .name("includesEntry[z, (null)]")
            .expected("entry[z=(null)]")
            .actual("no entry for key 'z'")
            .hint("Key 'z' not found in subject")
            .run();
    }

    @Test
    void givenMapNotPermittingNullKeys_whenIncludesEntryWithNullKey_thenFalse() {
        newTestCase()
            .subject(Map.of("a", 1))
            .expression(value -> value.includesEntry(null, 1))
            .result(false)
            .name("includesEntry[(null), 1]")
            .expected("entry[(null)=1]")
            .actual("no entry for key '(null)'")
            .hint("Key '(null)' not found in subject")
            .run();
    }

    @Test
    void givenLongValuesThatDifferAtTheirEnds_whenIncludesEntry_thenExpectedAndActualDiffer() {

        final List<Integer> actual = IntStream.rangeClosed(1, 30).boxed().toList();
        final List<Integer> expected = Stream.concat(actual.stream().limit(29), Stream.of(99)).toList();
        final Rationale rationale = new MapValue<>(Map.of("k", actual)).includesEntry("k", expected)
                .evaluate(defaults())
                .cause()
                .traces()
                .getFirst()
                .rootCause()
                .rationale();

        assertTrue(rationale.expected().toString().endsWith("29, 99]]"));
        assertTrue(rationale.actual().toString().endsWith("29, 30]]"));
        assertTrue(rationale.hint().orElseThrow().toString().endsWith("29, 30]'"));
    }

    // -------------------------------------------------------------------------
    // excludesEntry
    // -------------------------------------------------------------------------

    @Test
    void givenEntryPresent_whenExcludesEntry_thenFalse() {
        newTestCase()
            .subject(mapOf("a", 1))
            .expression(value -> value.excludesEntry("a", 1))
            .result(false)
            .name("excludesEntry[a, 1]")
            .expected("not[entry[a=1]]")
            .actual("entry[a=1]")
            .hint("Subject includes entry[a=1]")
            .run();
    }

    @Test
    void givenKeyWithDifferentValue_whenExcludesEntry_thenTrue() {
        newTestCase()
            .subject(mapOf("a", 1))
            .expression(value -> value.excludesEntry("a", 2))
            .result(true)
            .name("excludesEntry[a, 2]")
            .expected("not[entry[a=2]]")
            .actual("entry[a=1]")
            .hint("Key 'a' maps to '1'")
            .run();
    }

    // -------------------------------------------------------------------------
    // hasValueMatching
    // -------------------------------------------------------------------------

    @Test
    void givenMatchingValue_whenHasValueMatching_thenTrue() {
        newTestCase()
            .subject(mapOf("a", 1))
            .expression(value -> value.hasValueMatching("a", v -> v > 0))
            .result(true)
            .name("hasValueMatching[a]")
            .expected("value for key 'a' satisfies condition")
            .actual("value for key 'a' satisfies condition")
            .hint("Key 'a' maps to '1'")
            .run();
    }

    @Test
    void givenNonMatchingValue_whenHasValueMatching_thenFalse() {
        newTestCase()
            .subject(mapOf("a", 1))
            .expression(value -> value.hasValueMatching("a", v -> v > 1))
            .result(false)
            .name("hasValueMatching[a]")
            .expected("value for key 'a' satisfies condition")
            .actual("value for key 'a' does not satisfy condition")
            .hint("Key 'a' maps to '1'")
            .run();
    }

    @Test
    void givenKeyMissing_whenHasValueMatching_thenFalse() {
        newTestCase()
            .subject(mapOf("a", 1))
            .expression(value -> value.hasValueMatching("z", v -> true))
            .result(false)
            .name("hasValueMatching[z]")
            .expected("value for key 'z' satisfies condition")
            .actual("no entry for key 'z'")
            .hint("Key 'z' not found in subject")
            .run();
    }

    @Test
    void givenKeyMappedToNull_whenHasValueMatchingNull_thenTrue() {
        newTestCase()
            .subject(mapOf("a", null))
            .expression(value -> value.hasValueMatching("a", Objects::isNull))
            .result(true)
            .name("hasValueMatching[a]")
            .expected("value for key 'a' satisfies condition")
            .actual("value for key 'a' satisfies condition")
            .hint("Key 'a' maps to '(null)'")
            .run();
    }

    @Test
    void givenNullPredicate_whenHasValueMatching_thenExceptionThrown() {

        final MapValue<String, Integer> value = expression(mapOf("a", 1));

        assertThrows(NullPointerException.class, () -> value.hasValueMatching("a", null));
    }

    // -------------------------------------------------------------------------
    // includesAllEntries
    // -------------------------------------------------------------------------

    @Test
    void givenAllEntriesPresent_whenIncludesAllEntries_thenTrue() {
        newTestCase()
            .subject(mapOf("a", 1, "b", 2))
            .expression(value -> value.includesAllEntries(Map.of("a", 1)))
            .result(true)
            .name("includesAllEntries")
            .expected("All desired entries found in subject")
            .actual("All desired entries found in subject")
            .hint("All desired entries found in subject")
            .run();
    }

    @Test
    void givenNullDesired_whenIncludesAllEntries_thenTrue() {
        newTestCase()
            .subject(mapOf("a", 1))
            .expression(value -> value.includesAllEntries(null))
            .result(true)
            .name("includesAllEntries")
            .expected("(always passes)")
            .actual(described(mapOf("a", 1)))
            .hint(NULL_ENTRIES_HINT)
            .run();
    }

    // -------------------------------------------------------------------------
    // includesAllEntriesOf
    // -------------------------------------------------------------------------

    @Test
    void givenOneEntryWithDifferentValue_whenIncludesAllEntriesOf_thenFalse() {
        newTestCase()
            .subject(mapOf("a", 1, "b", 2))
            .expression(value -> value.includesAllEntriesOf(entry("a", 1), entry("b", 3)))
            .result(false)
            .name("includesAllEntries")
            .expected("All desired entries found in subject")
            .actual("At least one desired entry not found in subject")
            .hint("The following desired entries were not found: [b=3]")
            .run();
    }

    @Test
    void givenEntryWithNullValue_whenIncludesAllEntriesOf_thenTrue() {
        newTestCase()
            .subject(mapOf("a", null))
            .expression(value -> value.includesAllEntriesOf(new SimpleEntry<>("a", null)))
            .result(true)
            .name("includesAllEntries")
            .expected("All desired entries found in subject")
            .actual("All desired entries found in subject")
            .hint("All desired entries found in subject")
            .run();
    }

    @Test
    void givenNullEntry_whenIncludesAllEntriesOf_thenExceptionThrown() {

        final MapValue<String, Integer> value = expression(mapOf("a", 1));

        assertThrows(NullPointerException.class, () -> value.includesAllEntriesOf(entry("a", 1), null));
    }

    // -------------------------------------------------------------------------
    // includesAnyEntriesOf
    // -------------------------------------------------------------------------

    @Test
    void givenOneEntryPresent_whenIncludesAnyEntriesOf_thenTrue() {
        newTestCase()
            .subject(mapOf("a", 1))
            .expression(value -> value.includesAnyEntriesOf(entry("a", 2), entry("a", 1)))
            .result(true)
            .name("includesAnyEntries")
            .expected("At least one desired entry found in subject")
            .actual("At least one desired entry found in subject")
            .hint("The following desired entries were found: [a=1]")
            .run();
    }

    @Test
    void givenNullEntry_whenIncludesAnyEntriesOf_thenExceptionThrown() {

        final MapValue<String, Integer> value = expression(mapOf("a", 1));

        assertThrows(NullPointerException.class, () -> value.includesAnyEntriesOf(entry("a", 1), null));
    }

    // -------------------------------------------------------------------------
    // includesAnyEntries
    // -------------------------------------------------------------------------

    @Test
    void givenNoEntriesPresent_whenIncludesAnyEntries_thenFalse() {
        newTestCase()
            .subject(mapOf("a", 1))
            .expression(value -> value.includesAnyEntries(Map.of("a", 2)))
            .result(false)
            .name("includesAnyEntries")
            .expected("At least one desired entry found in subject")
            .actual("No desired entries found in subject")
            .hint("No desired entries found in subject")
            .run();
    }

    // -------------------------------------------------------------------------
    // excludesAllEntries
    // -------------------------------------------------------------------------

    @Test
    void givenNoEntriesPresent_whenExcludesAllEntries_thenTrue() {
        newTestCase()
            .subject(mapOf("a", 1))
            .expression(value -> value.excludesAllEntries(Map.of("a", 2, "b", 1)))
            .result(true)
            .name("excludesAllEntries")
            .expected("No desired entries found in subject")
            .actual("No desired entries found in subject")
            .hint("No desired entries found in subject")
            .run();
    }

    @Test
    void givenNullUndesired_whenExcludesAllEntries_thenTrue() {
        newTestCase()
            .subject(mapOf("a", 1))
            .expression(value -> value.excludesAllEntries(null))
            .result(true)
            .name("excludesAllEntries")
            .expected("(always passes)")
            .actual(described(mapOf("a", 1)))
            .hint(NULL_ENTRIES_HINT)
            .run();
    }

    // -------------------------------------------------------------------------
    // excludesAllEntriesOf
    // -------------------------------------------------------------------------

    @Test
    void givenOneEntryPresent_whenExcludesAllEntriesOf_thenFalse() {
        newTestCase()
            .subject(mapOf("a", 1))
            .expression(value -> value.excludesAllEntriesOf(entry("a", 1), entry("b", 1)))
            .result(false)
            .name("excludesAllEntries")
            .expected("No desired entries found in subject")
            .actual("At least one desired entry found in subject")
            .hint("The following desired entries were found: [a=1]")
            .run();
    }

    @Test
    void givenNullEntry_whenExcludesAllEntriesOf_thenExceptionThrown() {

        final MapValue<String, Integer> value = expression(mapOf("a", 1));

        assertThrows(NullPointerException.class, () -> value.excludesAllEntriesOf(entry("a", 1), null));
    }

    // -------------------------------------------------------------------------
    // excludesAnyEntries
    // -------------------------------------------------------------------------

    @Test
    void givenOneEntryMissing_whenExcludesAnyEntries_thenTrue() {
        newTestCase()
            .subject(mapOf("a", 1))
            .expression(value -> value.excludesAnyEntries(mapOf("a", 1, "b", 2)))
            .result(true)
            .name("excludesAnyEntries")
            .expected("At least one desired entry not found in subject")
            .actual("At least one desired entry not found in subject")
            .hint("The following desired entries were not found: [b=2]")
            .run();
    }

    @Test
    void givenNullUndesired_whenExcludesAnyEntries_thenTrue() {
        newTestCase()
            .subject(mapOf("a", 1))
            .expression(value -> value.excludesAnyEntries(null))
            .result(true)
            .name("excludesAnyEntries")
            .expected("(always passes)")
            .actual(described(mapOf("a", 1)))
            .hint(NULL_ENTRIES_HINT)
            .run();
    }

    // -------------------------------------------------------------------------
    // excludesAnyEntriesOf
    // -------------------------------------------------------------------------

    @Test
    void givenAllEntriesPresent_whenExcludesAnyEntriesOf_thenFalse() {
        newTestCase()
            .subject(mapOf("a", 1, "b", 2))
            .expression(value -> value.excludesAnyEntriesOf(entry("a", 1), entry("b", 2)))
            .result(false)
            .name("excludesAnyEntries")
            .expected("At least one desired entry not found in subject")
            .actual("All desired entries found in subject")
            .hint("All desired entries found in subject")
            .run();
    }

    @Test
    void givenNullEntry_whenExcludesAnyEntriesOf_thenExceptionThrown() {

        final MapValue<String, Integer> value = expression(mapOf("a", 1));

        assertThrows(NullPointerException.class, () -> value.excludesAnyEntriesOf(entry("a", 1), null));
    }

    // -------------------------------------------------------------------------
    // allEntriesSatisfy
    // -------------------------------------------------------------------------

    @Test
    void givenAllEntriesMatch_whenAllEntriesSatisfy_thenTrue() {
        newTestCase()
            .subject(mapOf("a", 1, "b", 2))
            .expression(value -> value.allEntriesSatisfy((k, v) -> v > 0))
            .result(true)
            .name("allEntriesSatisfy")
            .expected("All entries satisfy condition")
            .actual("All entries satisfy condition")
            .hint("All entries satisfy condition")
            .run();
    }

    @Test
    void givenOneEntryDoesNotMatch_whenAllEntriesSatisfy_thenFalse() {
        newTestCase()
            .subject(mapOf("a", 1, "b", -1))
            .expression(value -> value.allEntriesSatisfy((k, v) -> v > 0))
            .result(false)
            .name("allEntriesSatisfy")
            .expected("All entries satisfy condition")
            .actual("At least one entry does not satisfy condition")
            .hint("The first entry that does not satisfy condition: entry[b=-1]")
            .run();
    }

    @Test
    void givenEmptyMap_whenAllEntriesSatisfy_thenTrue() {
        newTestCase()
            .subject(Map.of())
            .expression(value -> value.allEntriesSatisfy((k, v) -> false))
            .result(true)
            .name("allEntriesSatisfy")
            .expected("All entries satisfy condition")
            .actual("All entries satisfy condition")
            .hint("All entries satisfy condition")
            .run();
    }

    @Test
    void givenEntryWithNullValue_whenAllEntriesSatisfy_thenNullValuePassedToPredicate() {
        newTestCase()
            .subject(mapOf("a", null))
            .expression(value -> value.allEntriesSatisfy((k, v) -> v == null))
            .result(true)
            .name("allEntriesSatisfy")
            .expected("All entries satisfy condition")
            .actual("All entries satisfy condition")
            .hint("All entries satisfy condition")
            .run();
    }

    @Test
    void givenNullPredicate_whenAllEntriesSatisfy_thenExceptionThrown() {

        final MapValue<String, Integer> value = expression(mapOf("a", 1));

        assertThrows(NullPointerException.class, () -> value.allEntriesSatisfy(null));
    }

    // -------------------------------------------------------------------------
    // anyEntrySatisfies
    // -------------------------------------------------------------------------

    @Test
    void givenOneEntryMatches_whenAnyEntrySatisfies_thenTrue() {
        newTestCase()
            .subject(mapOf("a", 1, "b", -1))
            .expression(value -> value.anyEntrySatisfies((k, v) -> k.equals("a") && v == 1))
            .result(true)
            .name("anyEntrySatisfies")
            .expected("At least one entry satisfies condition")
            .actual("At least one entry satisfies condition")
            .hint("The first entry that satisfies condition: entry[a=1]")
            .run();
    }

    @Test
    void givenEmptyMap_whenAnyEntrySatisfies_thenFalse() {
        newTestCase()
            .subject(Map.of())
            .expression(value -> value.anyEntrySatisfies((k, v) -> true))
            .result(false)
            .name("anyEntrySatisfies")
            .expected("At least one entry satisfies condition")
            .actual("No entries satisfy condition")
            .hint("No entries satisfy condition")
            .run();
    }

    // -------------------------------------------------------------------------
    // noEntrySatisfies
    // -------------------------------------------------------------------------

    @Test
    void givenNoEntriesMatch_whenNoEntrySatisfies_thenTrue() {
        newTestCase()
            .subject(mapOf("a", 1))
            .expression(value -> value.noEntrySatisfies((k, v) -> v < 0))
            .result(true)
            .name("noEntrySatisfies")
            .expected("No entries satisfy condition")
            .actual("No entries satisfy condition")
            .hint("No entries satisfy condition")
            .run();
    }

    @Test
    void givenOneEntryMatches_whenNoEntrySatisfies_thenFalse() {
        newTestCase()
            .subject(mapOf("a", 1, "b", -1))
            .expression(value -> value.noEntrySatisfies((k, v) -> v < 0))
            .result(false)
            .name("noEntrySatisfies")
            .expected("No entries satisfy condition")
            .actual("At least one entry satisfies condition")
            .hint("The first entry that satisfies condition: entry[b=-1]")
            .run();
    }

    // -------------------------------------------------------------------------
    // allKeysSatisfy
    // -------------------------------------------------------------------------

    @Test
    void givenOneKeyDoesNotMatch_whenAllKeysSatisfy_thenFalse() {
        newTestCase()
            .subject(mapOf("a", 1, "bb", 2))
            .expression(value -> value.allKeysSatisfy(k -> k.length() == 1))
            .result(false)
            .name("allKeysSatisfy")
            .expected("All keys satisfy condition")
            .actual("At least one key does not satisfy condition")
            .hint("The first key that does not satisfy condition: bb")
            .run();
    }

    @Test
    void givenNullPredicate_whenAllKeysSatisfy_thenExceptionThrown() {

        final MapValue<String, Integer> value = expression(mapOf("a", 1));

        assertThrows(NullPointerException.class, () -> value.allKeysSatisfy(null));
    }

    // -------------------------------------------------------------------------
    // allValuesSatisfy
    // -------------------------------------------------------------------------

    @Test
    void givenAllValuesMatch_whenAllValuesSatisfy_thenTrue() {
        newTestCase()
            .subject(mapOf("a", 1, "b", 2))
            .expression(value -> value.allValuesSatisfy(v -> v > 0))
            .result(true)
            .name("allValuesSatisfy")
            .expected("All values satisfy condition")
            .actual("All values satisfy condition")
            .hint("All values satisfy condition")
            .run();
    }

    @Test
    void givenOneValueDoesNotMatch_whenAllValuesSatisfy_thenFalse() {
        newTestCase()
            .subject(mapOf("a", 1, "b", -1))
            .expression(value -> value.allValuesSatisfy(v -> v > 0))
            .result(false)
            .name("allValuesSatisfy")
            .expected("All values satisfy condition")
            .actual("At least one value does not satisfy condition")
            .hint("The first value that does not satisfy condition: -1")
            .run();
    }

    @Test
    void givenManyValuesDoNotMatch_whenAllValuesSatisfy_thenSearchStopsEarly() {

        final AtomicInteger tests = new AtomicInteger();
        final Map<String, Integer> subject = new LinkedHashMap<>();

        IntStream.range(0, 100).forEach(i -> subject.put("k" + i, i));

        newTestCase()
            .subject(subject)
            .expression(value -> value.allValuesSatisfy(v -> tests.incrementAndGet() < 0))
            .result(false)
            .name("allValuesSatisfy")
            .expected("All values satisfy condition")
            .actual("At least one value does not satisfy condition")
            .hint("The first value that does not satisfy condition: 0")
            .run();

        // The search stops at the first value that does not satisfy the
        // condition
        assertEquals(1, tests.get());
    }

    // -------------------------------------------------------------------------
    // anyKeySatisfies
    // -------------------------------------------------------------------------

    private static Stream<Arguments> anyKeySatisfiesCases() {
        return Stream.of(
                arguments(
                        2,
                        passes(
                                mapOf("a", 1, "bb", 2),
                                "At least one key satisfies condition",
                                "The first key that satisfies condition: bb"
                        )
                ),
                arguments(
                        1,
                        passes(
                                mapOf("a", 1, "b", 2),
                                "At least one key satisfies condition",
                                "The first key that satisfies condition: a"
                        )
                ),
                arguments(2, fails(mapOf("a", 1, "b", 2), "No keys satisfy condition", "No keys satisfy condition"))
        );
    }

    @ParameterizedTest(name = "{0}, {1}")
    @MethodSource("anyKeySatisfiesCases")
    void whenAnyKeySatisfies_thenOutcomeIsCorrect(final int length, final Case<Map<String, Integer>> testCase) {
        newTestCase(testCase)
                .expression(value -> value.anyKeySatisfies(key -> key.length() == length))
                .name("anyKeySatisfies")
                .expected("At least one key satisfies condition")
                .run();
    }

    @Test
    void givenEmptyMap_whenAnyKeySatisfies_thenFalse() {
        newTestCase()
            .subject(Map.of())
            .expression(value -> value.anyKeySatisfies(k -> true))
            .result(false)
            .name("anyKeySatisfies")
            .expected("At least one key satisfies condition")
            .actual("No keys satisfy condition")
            .hint("No keys satisfy condition")
            .run();
    }

    @Test
    void givenNullKey_whenAnyKeySatisfies_thenNullKeyPassedToPredicate() {
        newTestCase()
            .subject(mapOf(null, 1, "a", 2))
            .expression(value -> value.anyKeySatisfies(Objects::isNull))
            .result(true)
            .name("anyKeySatisfies")
            .expected("At least one key satisfies condition")
            .actual("At least one key satisfies condition")
            .hint("The first key that satisfies condition: (null)")
            .run();
    }

    @Test
    void givenSortedMapWithCaseInsensitiveOrder_whenAnyKeySatisfies_thenStoredKeysPassedToPredicate() {
        newTestCase()
            .subject(caseInsensitiveMapOf("a", 1))
            .expression(value -> value.anyKeySatisfies(k -> k.equals("A")))
            .result(false)
            .name("anyKeySatisfies")
            .expected("At least one key satisfies condition")
            .actual("No keys satisfy condition")
            .hint("No keys satisfy condition")
            .run();
    }

    @Test
    void givenNullMap_whenAnyKeySatisfies_thenFalse() {
        newTestCase()
            .subject(null)
            .expression(value -> value.anyKeySatisfies(k -> true))
            .result(false)
            .name("anyKeySatisfies")
            .expected("At least one key satisfies condition")
            .actual("(null)")
            .run();
    }

    @Test
    void givenNullPredicate_whenAnyKeySatisfies_thenExceptionThrown() {

        final MapValue<String, Integer> value = expression(mapOf("a", 1));

        assertThrows(NullPointerException.class, () -> value.anyKeySatisfies(null));
    }

    // -------------------------------------------------------------------------
    // noKeySatisfies
    // -------------------------------------------------------------------------

    @Test
    void givenNoKeysMatch_whenNoKeySatisfies_thenTrue() {
        newTestCase()
            .subject(mapOf("a", 1, "b", 2))
            .expression(value -> value.noKeySatisfies(k -> k.length() == 2))
            .result(true)
            .name("noKeySatisfies")
            .expected("No keys satisfy condition")
            .actual("No keys satisfy condition")
            .hint("No keys satisfy condition")
            .run();
    }

    @Test
    void givenOneKeyMatches_whenNoKeySatisfies_thenFalse() {
        newTestCase()
            .subject(mapOf("a", 1, "bb", 2))
            .expression(value -> value.noKeySatisfies(k -> k.length() == 2))
            .result(false)
            .name("noKeySatisfies")
            .expected("No keys satisfy condition")
            .actual("At least one key satisfies condition")
            .hint("The first key that satisfies condition: bb")
            .run();
    }

    @Test
    void givenEmptyMap_whenNoKeySatisfies_thenTrue() {
        newTestCase()
            .subject(Map.of())
            .expression(value -> value.noKeySatisfies(k -> true))
            .result(true)
            .name("noKeySatisfies")
            .expected("No keys satisfy condition")
            .actual("No keys satisfy condition")
            .hint("No keys satisfy condition")
            .run();
    }

    @Test
    void givenNullKey_whenNoKeySatisfiesIsNull_thenFalse() {
        newTestCase()
            .subject(mapOf(null, 1))
            .expression(value -> value.noKeySatisfies(Objects::isNull))
            .result(false)
            .name("noKeySatisfies")
            .expected("No keys satisfy condition")
            .actual("At least one key satisfies condition")
            .hint("The first key that satisfies condition: (null)")
            .run();
    }

    @Test
    void givenNullMap_whenNoKeySatisfies_thenFalse() {
        newTestCase()
            .subject(null)
            .expression(value -> value.noKeySatisfies(k -> false))
            .result(false)
            .name("noKeySatisfies")
            .expected("No keys satisfy condition")
            .actual("(null)")
            .run();
    }

    @Test
    void givenNullPredicate_whenNoKeySatisfies_thenExceptionThrown() {

        final MapValue<String, Integer> value = expression(mapOf("a", 1));

        assertThrows(NullPointerException.class, () -> value.noKeySatisfies(null));
    }

    // -------------------------------------------------------------------------
    // anyValueSatisfies
    // -------------------------------------------------------------------------

    @Test
    void givenOneValueMatches_whenAnyValueSatisfies_thenTrue() {
        newTestCase()
            .subject(mapOf("a", 1, "b", -1))
            .expression(value -> value.anyValueSatisfies(v -> v < 0))
            .result(true)
            .name("anyValueSatisfies")
            .expected("At least one value satisfies condition")
            .actual("At least one value satisfies condition")
            .hint("The first value that satisfies condition: -1")
            .run();
    }

    @Test
    void givenDuplicateMatchingValues_whenAnyValueSatisfies_thenFirstOccurrenceInHint() {
        newTestCase()
            .subject(mapOf("a", 1, "b", 1))
            .expression(value -> value.anyValueSatisfies(v -> v == 1))
            .result(true)
            .name("anyValueSatisfies")
            .expected("At least one value satisfies condition")
            .actual("At least one value satisfies condition")
            .hint("The first value that satisfies condition: 1")
            .run();
    }

    @Test
    void givenNoValuesMatch_whenAnyValueSatisfies_thenFalse() {
        newTestCase()
            .subject(mapOf("a", 1, "b", 2))
            .expression(value -> value.anyValueSatisfies(v -> v < 0))
            .result(false)
            .name("anyValueSatisfies")
            .expected("At least one value satisfies condition")
            .actual("No values satisfy condition")
            .hint("No values satisfy condition")
            .run();
    }

    @Test
    void givenEmptyMap_whenAnyValueSatisfies_thenFalse() {
        newTestCase()
            .subject(Map.of())
            .expression(value -> value.anyValueSatisfies(v -> true))
            .result(false)
            .name("anyValueSatisfies")
            .expected("At least one value satisfies condition")
            .actual("No values satisfy condition")
            .hint("No values satisfy condition")
            .run();
    }

    @Test
    void givenNullValue_whenAnyValueSatisfies_thenNullValuePassedToPredicate() {
        newTestCase()
            .subject(mapOf("a", null, "b", 1))
            .expression(value -> value.anyValueSatisfies(Objects::isNull))
            .result(true)
            .name("anyValueSatisfies")
            .expected("At least one value satisfies condition")
            .actual("At least one value satisfies condition")
            .hint("The first value that satisfies condition: (null)")
            .run();
    }

    @Test
    void givenNullMap_whenAnyValueSatisfies_thenFalse() {
        newTestCase()
            .subject(null)
            .expression(value -> value.anyValueSatisfies(v -> true))
            .result(false)
            .name("anyValueSatisfies")
            .expected("At least one value satisfies condition")
            .actual("(null)")
            .run();
    }

    @Test
    void givenNullPredicate_whenAnyValueSatisfies_thenExceptionThrown() {

        final MapValue<String, Integer> value = expression(mapOf("a", 1));

        assertThrows(NullPointerException.class, () -> value.anyValueSatisfies(null));
    }

    // -------------------------------------------------------------------------
    // noValueSatisfies
    // -------------------------------------------------------------------------

    @Test
    void givenNoValuesMatch_whenNoValueSatisfies_thenTrue() {
        newTestCase()
            .subject(mapOf("a", 1, "b", 2))
            .expression(value -> value.noValueSatisfies(v -> v < 0))
            .result(true)
            .name("noValueSatisfies")
            .expected("No values satisfy condition")
            .actual("No values satisfy condition")
            .hint("No values satisfy condition")
            .run();
    }

    @Test
    void givenOneValueMatches_whenNoValueSatisfies_thenFalse() {
        newTestCase()
            .subject(mapOf("a", 1, "b", -1))
            .expression(value -> value.noValueSatisfies(v -> v < 0))
            .result(false)
            .name("noValueSatisfies")
            .expected("No values satisfy condition")
            .actual("At least one value satisfies condition")
            .hint("The first value that satisfies condition: -1")
            .run();
    }

    @Test
    void givenEmptyMap_whenNoValueSatisfies_thenTrue() {
        newTestCase()
            .subject(Map.of())
            .expression(value -> value.noValueSatisfies(v -> true))
            .result(true)
            .name("noValueSatisfies")
            .expected("No values satisfy condition")
            .actual("No values satisfy condition")
            .hint("No values satisfy condition")
            .run();
    }

    @Test
    void givenNullValue_whenNoValueSatisfiesIsNull_thenFalse() {
        newTestCase()
            .subject(mapOf("a", null))
            .expression(value -> value.noValueSatisfies(Objects::isNull))
            .result(false)
            .name("noValueSatisfies")
            .expected("No values satisfy condition")
            .actual("At least one value satisfies condition")
            .hint("The first value that satisfies condition: (null)")
            .run();
    }

    @Test
    void givenNullMap_whenNoValueSatisfies_thenFalse() {
        newTestCase()
            .subject(null)
            .expression(value -> value.noValueSatisfies(v -> false))
            .result(false)
            .name("noValueSatisfies")
            .expected("No values satisfy condition")
            .actual("(null)")
            .run();
    }

    @Test
    void givenNullPredicate_whenNoValueSatisfies_thenExceptionThrown() {

        final MapValue<String, Integer> value = expression(mapOf("a", 1));

        assertThrows(NullPointerException.class, () -> value.noValueSatisfies(null));
    }

    // -------------------------------------------------------------------------
    // doesNotHaveKeysExactly
    // -------------------------------------------------------------------------

    private static Stream<Case<Map<String, Integer>>> doesNotHaveKeysExactlyCases() {
        return Stream.of(
                fails(mapOf("a", 1, "b", 1), "keys = [a, b]", "Subject has exactly the desired keys"),
                passes(mapOf("a", 1), "keys = [a]", "Desired keys not found: [b], unexpected keys: []"),
                passes(
                        mapOf("a", 1, "b", 2, "c", 3),
                        "keys = [a, b, c]",
                        "Desired keys not found: [], unexpected keys: [c]"
                ),
                passes(mapOf(), "keys = []", "Desired keys not found: [a, b], unexpected keys: []"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("doesNotHaveKeysExactlyCases")
    void whenDoesNotHaveKeysExactly_thenOutcomeIsCorrect(final Case<Map<String, Integer>> testCase) {
        newTestCase(testCase)
                .expression(value -> value.doesNotHaveKeysExactly(List.of("a", "b")))
                .name("doesNotHaveKeysExactly")
                .expected("not[keys = [a, b]]")
                .run();
    }

    @Test
    void givenNullKeys_whenDoesNotHaveKeysExactly_thenFalse() {
        newTestCase()
                .subject(mapOf("a", 1))
                .expression(value -> value.doesNotHaveKeysExactly(null))
                .result(false)
                .name("doesNotHaveKeysExactly")
                .expected("(always fails)")
                .actual(described(mapOf("a", 1)))
                .hint("Cannot compare to (null) keys")
                .run();
    }

    // -------------------------------------------------------------------------
    // doesNotHaveKeysExactlyOf
    // -------------------------------------------------------------------------

    private static Stream<Case<Map<String, Integer>>> doesNotHaveKeysExactlyOfCases() {
        return Stream.of(
                fails(mapOf("a", 1, "b", 1), "keys = [a, b]", "Subject has exactly the desired keys"),
                passes(mapOf("a", 1), "keys = [a]", "Desired keys not found: [b], unexpected keys: []"),
                passes(
                        mapOf("a", 1, "b", 2, "c", 3),
                        "keys = [a, b, c]",
                        "Desired keys not found: [], unexpected keys: [c]"
                ),
                passes(mapOf(), "keys = []", "Desired keys not found: [a, b], unexpected keys: []"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("doesNotHaveKeysExactlyOfCases")
    void whenDoesNotHaveKeysExactlyOf_thenOutcomeIsCorrect(final Case<Map<String, Integer>> testCase) {
        newTestCase(testCase)
                .expression(value -> value.doesNotHaveKeysExactlyOf("a", "b"))
                .name("doesNotHaveKeysExactly")
                .expected("not[keys = [a, b]]")
                .run();
    }

    // -------------------------------------------------------------------------
    // doesNotIncludeValueExactly
    // -------------------------------------------------------------------------

    private static Stream<Case<Map<String, Integer>>> doesNotIncludeValueExactlyCases() {
        return Stream.of(
                fails(mapOf("a", 1, "b", 1), "found '1' 2 times"),
                passes(mapOf("a", 1), "found '1' 1 time"),
                passes(mapOf(), "found '1' 0 times"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("doesNotIncludeValueExactlyCases")
    void whenDoesNotIncludeValueExactly_thenOutcomeIsCorrect(final Case<Map<String, Integer>> testCase) {
        newTestCase(testCase)
                .expression(value -> value.doesNotIncludeValueExactly(1, 2))
                .name("doesNotIncludeValueExactly[1, 2]")
                .expected("not[found '1' 2 times]")
                .run();
    }

    // -------------------------------------------------------------------------
    // doesNotIncludeValueOnce
    // -------------------------------------------------------------------------

    private static Stream<Case<Map<String, Integer>>> doesNotIncludeValueOnceCases() {
        return Stream.of(
                passes(mapOf("a", 1, "b", 1), "found '1' 2 times"),
                fails(mapOf("a", 1), "found '1' 1 time"),
                passes(mapOf(), "found '1' 0 times"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("doesNotIncludeValueOnceCases")
    void whenDoesNotIncludeValueOnce_thenOutcomeIsCorrect(final Case<Map<String, Integer>> testCase) {
        newTestCase(testCase)
                .expression(value -> value.doesNotIncludeValueOnce(1))
                .name("doesNotIncludeValueExactly[1, 1]")
                .expected("not[found '1' 1 time]")
                .run();
    }

    // -------------------------------------------------------------------------
    // doesNotHaveValueMatching
    // -------------------------------------------------------------------------

    private static Stream<Case<Map<String, Integer>>> doesNotHaveValueMatchingCases() {
        return Stream.of(
                fails(mapOf("a", 2), "value for key 'a' satisfies condition", "Key 'a' maps to '2'"),
                passes(mapOf("a", 1), "value for key 'a' does not satisfy condition", "Key 'a' maps to '1'"),
                passes(mapOf("b", 2), "no entry for key 'a'", "Key 'a' not found in subject"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("doesNotHaveValueMatchingCases")
    void whenDoesNotHaveValueMatching_thenOutcomeIsCorrect(final Case<Map<String, Integer>> testCase) {
        newTestCase(testCase)
                .expression(value -> value.doesNotHaveValueMatching("a", v -> v > 1))
                .name("doesNotHaveValueMatching[a]")
                .expected("not[value for key 'a' satisfies condition]")
                .run();
    }

    @Test
    void givenNullPredicate_whenDoesNotHaveValueMatching_thenExceptionThrown() {

        final MapValue<String, Integer> value = expression(Map.of("a", 1));

        assertThrows(NullPointerException.class, () -> value.doesNotHaveValueMatching("a", null));
    }

    // -------------------------------------------------------------------------
    // notAllEntriesSatisfy
    // -------------------------------------------------------------------------

    private static Stream<Case<Map<String, Integer>>> notAllEntriesSatisfyCases() {
        return Stream.of(
                passes(
                        mapOf("a", 2, "b", 1),
                        "At least one entry does not satisfy condition",
                        "The first entry that does not satisfy condition: entry[b=1]"
                ),
                fails(mapOf("a", 2), "All entries satisfy condition", "All entries satisfy condition"),
                fails(mapOf(), "All entries satisfy condition", "All entries satisfy condition"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("notAllEntriesSatisfyCases")
    void whenNotAllEntriesSatisfy_thenOutcomeIsCorrect(final Case<Map<String, Integer>> testCase) {
        newTestCase(testCase)
                .expression(value -> value.notAllEntriesSatisfy((k, v) -> v > 1))
                .name("notAllEntriesSatisfy")
                .expected("At least one entry does not satisfy condition")
                .run();
    }

    @Test
    void givenNullPredicate_whenNotAllEntriesSatisfy_thenExceptionThrown() {

        final MapValue<String, Integer> value = expression(Map.of("a", 1));

        assertThrows(NullPointerException.class, () -> value.notAllEntriesSatisfy(null));
    }

    // -------------------------------------------------------------------------
    // notAllKeysSatisfy
    // -------------------------------------------------------------------------

    private static Stream<Case<Map<String, Integer>>> notAllKeysSatisfyCases() {
        return Stream.of(
                passes(
                        mapOf("a", 2, "b", 1),
                        "At least one key does not satisfy condition",
                        "The first key that does not satisfy condition: b"
                ),
                fails(mapOf("a", 2), "All keys satisfy condition", "All keys satisfy condition"),
                fails(mapOf(), "All keys satisfy condition", "All keys satisfy condition"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("notAllKeysSatisfyCases")
    void whenNotAllKeysSatisfy_thenOutcomeIsCorrect(final Case<Map<String, Integer>> testCase) {
        newTestCase(testCase)
                .expression(value -> value.notAllKeysSatisfy(k -> k.equals("a")))
                .name("notAllKeysSatisfy")
                .expected("At least one key does not satisfy condition")
                .run();
    }

    @Test
    void givenNullPredicate_whenNotAllKeysSatisfy_thenExceptionThrown() {

        final MapValue<String, Integer> value = expression(Map.of("a", 1));

        assertThrows(NullPointerException.class, () -> value.notAllKeysSatisfy(null));
    }

    // -------------------------------------------------------------------------
    // notAllValuesSatisfy
    // -------------------------------------------------------------------------

    private static Stream<Case<Map<String, Integer>>> notAllValuesSatisfyCases() {
        return Stream.of(
                passes(
                        mapOf("a", 2, "b", 1),
                        "At least one value does not satisfy condition",
                        "The first value that does not satisfy condition: 1"
                ),
                fails(mapOf("a", 2), "All values satisfy condition", "All values satisfy condition"),
                fails(mapOf(), "All values satisfy condition", "All values satisfy condition"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("notAllValuesSatisfyCases")
    void whenNotAllValuesSatisfy_thenOutcomeIsCorrect(final Case<Map<String, Integer>> testCase) {
        newTestCase(testCase)
                .expression(value -> value.notAllValuesSatisfy(v -> v > 1))
                .name("notAllValuesSatisfy")
                .expected("At least one value does not satisfy condition")
                .run();
    }

    @Test
    void givenNullPredicate_whenNotAllValuesSatisfy_thenExceptionThrown() {

        final MapValue<String, Integer> value = expression(Map.of("a", 1));

        assertThrows(NullPointerException.class, () -> value.notAllValuesSatisfy(null));
    }

    // -------------------------------------------------------------------------
    // hasSizeBetween
    // -------------------------------------------------------------------------

    @Test
    void givenShorter_whenHasSizeBetween_thenFalse() {
        newTestCase()
            .subject(mapOf("a", 1))
            .expression(value -> value.hasSizeBetween(2, 3))
            .result(false)
            .name("hasSizeBetween[2, 3]")
            .expected("size 2 to 3")
            .actual("size = 1")
            .hint("Size 1 is less than the lower bound of 2")
            .run();
    }

    @Test
    void givenSizeWithinBounds_whenHasSizeBetween_thenTrue() {
        newTestCase()
            .subject(mapOf("a", 1, "b", 2))
            .expression(value -> value.hasSizeBetween(2, 3))
            .result(true)
            .name("hasSizeBetween[2, 3]")
            .expected("size 2 to 3")
            .actual("size = 2")
            .hint("Size 2 is between the lower bound of 2 and the upper bound of 3")
            .run();
    }

    // -------------------------------------------------------------------------
    // doesNotHaveSizeBetween
    // -------------------------------------------------------------------------

    @Test
    void givenShorter_whenDoesNotHaveSizeBetween_thenTrue() {
        newTestCase()
            .subject(mapOf("a", 1))
            .expression(value -> value.doesNotHaveSizeBetween(2, 3))
            .result(true)
            .name("doesNotHaveSizeBetween[2, 3]")
            .expected("not[size 2 to 3]")
            .actual("size = 1")
            .hint("Size 1 is less than the lower bound of 2")
            .run();
    }

    @Test
    void givenSizeWithinBounds_whenDoesNotHaveSizeBetween_thenFalse() {
        newTestCase()
            .subject(mapOf("a", 1, "b", 2))
            .expression(value -> value.doesNotHaveSizeBetween(2, 3))
            .result(false)
            .name("doesNotHaveSizeBetween[2, 3]")
            .expected("not[size 2 to 3]")
            .actual("size = 2")
            .hint("Size 2 is between the lower bound of 2 and the upper bound of 3")
            .run();
    }

    // -------------------------------------------------------------------------
    // includesOnlyKeys
    // -------------------------------------------------------------------------

    @Test
    void givenSomeOfDesired_whenIncludesOnlyKeys_thenTrue() {
        newTestCase()
            .subject(mapOf("a", 1))
            .expression(value -> value.includesOnlyKeys(List.of("a", "b")))
            .result(true)
            .name("includesOnlyKeys")
            .expected("only keys [a, b]")
            .actual("keys = [a]")
            .hint("Subject includes only the desired keys")
            .run();
    }

    @Test
    void givenUnexpectedKey_whenIncludesOnlyKeys_thenFalse() {
        newTestCase()
            .subject(mapOf("a", 1, "c", 2))
            .expression(value -> value.includesOnlyKeys(List.of("a", "b")))
            .result(false)
            .name("includesOnlyKeys")
            .expected("only keys [a, b]")
            .actual("keys = [a, c]")
            .hint("Unexpected keys: [c]")
            .run();
    }

    @Test
    void givenEmpty_whenIncludesOnlyKeys_thenTrue() {
        newTestCase()
            .subject(mapOf())
            .expression(value -> value.includesOnlyKeys(List.of("a", "b")))
            .result(true)
            .name("includesOnlyKeys")
            .expected("only keys [a, b]")
            .actual("keys = []")
            .hint("Subject includes only the desired keys")
            .run();
    }

    @Test
    void givenNullDesired_whenIncludesOnlyKeys_thenTrue() {
        newTestCase()
            .subject(mapOf("a", 1))
            .expression(value -> value.includesOnlyKeys(null))
            .result(true)
            .name("includesOnlyKeys")
            .expected("(always passes)")
            .actual("{a=1}")
            .hint("Desired keys is (null), which passes by default")
            .run();
    }

    @Test
    void givenSortedMapWithCaseInsensitiveOrder_whenIncludesOnlyKeysWithDifferentCase_thenTrue() {
        newTestCase()
            .subject(caseInsensitiveMapOf("a", 1, "b", 2))
            .expression(value -> value.includesOnlyKeysOf("A", "B", null))
            .result(true)
            .name("includesOnlyKeys")
            .expected("only keys [A, B, (null)]")
            .actual("keys = [a, b]")
            .hint("Subject includes only the desired keys")
            .run();
    }

    @Test
    void givenSortedMapWithUnexpectedKey_whenIncludesOnlyKeys_thenFalse() {
        newTestCase()
            .subject(caseInsensitiveMapOf("a", 1, "b", 2))
            .expression(value -> value.includesOnlyKeysOf("A"))
            .result(false)
            .name("includesOnlyKeys")
            .expected("only keys [A]")
            .actual("keys = [a, b]")
            .hint("Unexpected keys: [b]")
            .run();
    }

    @Test
    void givenNullKey_whenIncludesOnlyKeys_thenOnlyNullMatches() {

        final Map<String, Integer> hashed = new HashMap<>();
        final Map<String, Integer> sorted = new TreeMap<>(Comparator.nullsFirst(Comparator.<String>naturalOrder()));

        hashed.put(null, 1);
        sorted.put(null, 1);

        assertTrue(new MapValue<>(hashed).includesOnlyKeysOf("a", null).evaluate(defaults()).isTrue());
        assertTrue(new MapValue<>(sorted).includesOnlyKeysOf("a", null).evaluate(defaults()).isTrue());
        assertFalse(new MapValue<>(hashed).includesOnlyKeysOf("a").evaluate(defaults()).isTrue());
        assertFalse(new MapValue<>(sorted).includesOnlyKeysOf("a").evaluate(defaults()).isTrue());
    }

    // -------------------------------------------------------------------------
    // includesOnlyKeysOf
    // -------------------------------------------------------------------------

    @Test
    void givenSomeOfDesired_whenIncludesOnlyKeysOf_thenTrue() {
        newTestCase()
            .subject(mapOf("b", 1))
            .expression(value -> value.includesOnlyKeysOf("a", "b"))
            .result(true)
            .name("includesOnlyKeys")
            .expected("only keys [a, b]")
            .actual("keys = [b]")
            .hint("Subject includes only the desired keys")
            .run();
    }

    // -------------------------------------------------------------------------
    // doesNotIncludeOnlyKeys
    // -------------------------------------------------------------------------

    @Test
    void givenSomeOfDesired_whenDoesNotIncludeOnlyKeys_thenFalse() {
        newTestCase()
            .subject(mapOf("a", 1))
            .expression(value -> value.doesNotIncludeOnlyKeys(List.of("a", "b")))
            .result(false)
            .name("doesNotIncludeOnlyKeys")
            .expected("not only keys [a, b]")
            .actual("keys = [a]")
            .hint("Subject includes only the desired keys")
            .run();
    }

    @Test
    void givenUnexpectedKey_whenDoesNotIncludeOnlyKeys_thenTrue() {
        newTestCase()
            .subject(mapOf("a", 1, "c", 2))
            .expression(value -> value.doesNotIncludeOnlyKeys(List.of("a", "b")))
            .result(true)
            .name("doesNotIncludeOnlyKeys")
            .expected("not only keys [a, b]")
            .actual("keys = [a, c]")
            .hint("Unexpected keys: [c]")
            .run();
    }

    @Test
    void givenEmpty_whenDoesNotIncludeOnlyKeys_thenFalse() {
        newTestCase()
            .subject(mapOf())
            .expression(value -> value.doesNotIncludeOnlyKeys(List.of("a", "b")))
            .result(false)
            .name("doesNotIncludeOnlyKeys")
            .expected("not only keys [a, b]")
            .actual("keys = []")
            .hint("Subject includes only the desired keys")
            .run();
    }

    @Test
    void givenNullDesired_whenDoesNotIncludeOnlyKeys_thenTrue() {
        newTestCase()
            .subject(mapOf("a", 1))
            .expression(value -> value.doesNotIncludeOnlyKeys(null))
            .result(true)
            .name("doesNotIncludeOnlyKeys")
            .expected("(always passes)")
            .actual("{a=1}")
            .hint("Desired keys is (null), which passes by default")
            .run();
    }

    // -------------------------------------------------------------------------
    // doesNotIncludeOnlyKeysOf
    // -------------------------------------------------------------------------

    @Test
    void givenSomeOfDesired_whenDoesNotIncludeOnlyKeysOf_thenFalse() {
        newTestCase()
            .subject(mapOf("b", 1))
            .expression(value -> value.doesNotIncludeOnlyKeysOf("a", "b"))
            .result(false)
            .name("doesNotIncludeOnlyKeys")
            .expected("not only keys [a, b]")
            .actual("keys = [b]")
            .hint("Subject includes only the desired keys")
            .run();
    }
}
