package io.github.libzeal.zeal.values;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.evaluation.CompoundEvaluation;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Evaluated;
import io.github.libzeal.zeal.logic.unary.Conditions;
import io.github.libzeal.zeal.logic.unary.UnaryExpression;
import io.github.libzeal.zeal.values.collection.ListValue;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collection;
import java.util.ConcurrentModificationException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

import static io.github.libzeal.zeal.values.Secrets.secret;
import static io.github.libzeal.zeal.values.Values.value;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LookAlikeHintIT {

    private static final String INCLUDES_LONG = "Subject does not include 1 (Integer), but it includes 1 (Long)";

    // The types of these elements only differ if generics were bypassed or the
    // elements are objects
    private static List<Object> longs() {
        return List.of(2L, 1L);
    }

    private static Map<Object, Object> members() {

        final Map<Object, Object> members = new LinkedHashMap<>();

        members.put(1L, "Frodo");
        members.put("Sam", 2L);

        return members;
    }

    private static String hintOfFailed(final UnaryExpression<?> expression) {

        final Evaluation condition = conditionOf(expression);

        assertTrue(condition.isFalse());

        return hintOf(condition);
    }

    private static String hintOf(final Evaluation evaluation) {
        return evaluation.rationale().hint().map(Description::toString).orElse(null);
    }

    private static Evaluation conditionOf(final UnaryExpression<?> expression) {

        final CompoundEvaluation evaluation =
                (CompoundEvaluation) expression.evaluate(EvaluationConfiguration.defaults());

        return ((Evaluated) evaluation.children().getFirst()).evaluation();
    }

    @Test
    void givenSequenceWithLookAlike_whenIncludes_thenTypesInHint() {
        assertEquals(INCLUDES_LONG, hintOfFailed(value(longs()).includes(1)));
        assertEquals(INCLUDES_LONG, hintOfFailed(value(new Object[]{1L}).includes(1)));
        assertEquals(INCLUDES_LONG, hintOfFailed(value(Set.<Object>of(1L)).includes(1)));
        assertEquals(INCLUDES_LONG, hintOfFailed(value((Collection<Object>) longs()).includes(1)));
    }

    @Test
    void givenSequenceWithoutLookAlike_whenIncludes_thenHintUnchanged() {
        assertEquals("Subject does not include '3'", hintOfFailed(value(longs()).includes(3)));
        assertEquals("Subject does not include '3'", hintOfFailed(value(Set.<Object>of(1L)).includes(3)));
    }

    @Test
    void givenSequenceWithLookAlike_whenIncludesAll_thenTypesOfFirstInHint() {

        final String notFound = "The following desired elements were not found: ";

        assertEquals(
                notFound + "[3, 1]. " + INCLUDES_LONG,
                hintOfFailed(value(longs()).includesAll(List.of(2L, 3, 1)))
        );
        assertEquals(notFound + "[3]", hintOfFailed(value(longs()).includesAll(List.of(2L, 3))));
    }

    @Test
    void givenMapWithLookAlike_whenIncludesKeyOrValue_thenTypesInHint() {
        assertEquals(
                "Subject does not include key 1 (Integer), but it includes key 1 (Long)",
                hintOfFailed(value(members()).includesKey(1))
        );
        assertEquals(
                "Subject does not include value 2 (Integer), but it includes value 2 (Long)",
                hintOfFailed(value(members()).includesValue(2))
        );
        assertEquals(
                "The following desired keys were not found: [1]. "
                        + "Subject does not include key 1 (Integer), but it includes key 1 (Long)",
                hintOfFailed(value(members()).includesAllKeys(List.of("Sam", 1)))
        );
        assertEquals(
                "The following desired values were not found: [2]. "
                        + "Subject does not include value 2 (Integer), but it includes value 2 (Long)",
                hintOfFailed(value(members()).includesAllValues(List.of("Frodo", 2)))
        );
    }

    @Test
    void givenMapWithoutLookAlike_whenIncludes_thenHintUnchanged() {
        assertEquals(null, hintOfFailed(value(members()).includesKey(3)));
        assertEquals(null, hintOfFailed(value(members()).includesValue(3)));
        assertEquals(
                "The following desired keys were not found: [3]",
                hintOfFailed(value(members()).includesAllKeys(List.of(3)))
        );
    }

    @Test
    void givenEntryWithSameText_whenIncludesAllEntries_thenTypesOfEntriesNotCompared() {
        assertEquals(
                "The following desired entries were not found: [1=Frodo]",
                hintOfFailed(value(members()).includesAllEntries(Map.of(1, "Frodo")))
        );
    }

    @Test
    void givenIterableThatCanBeReadOnce_whenIncludes_thenReadOnlyOnce() {

        final Stream<Object> elements = Stream.of(1L);

        assertEquals(
                "Subject does not include '1'",
                hintOfFailed(value((Iterable<Object>) elements::iterator).includes(1))
        );
    }

    @Test
    void givenSubjectThatCannotBeRead_whenConditionFails_thenHintUnchanged() {

        final List<Object> list = new ArrayList<>(longs()) {
            @Override
            public Iterator<Object> iterator() {
                throw new ConcurrentModificationException();
            }
        };
        final Set<Object> set = new HashSet<>(longs()) {
            @Override
            public Iterator<Object> iterator() {
                throw new ConcurrentModificationException();
            }
        };
        final Map<Object, Object> map = new HashMap<>(members()) {
            @Override
            public Set<Object> keySet() {
                throw new ConcurrentModificationException();
            }

            @Override
            public Collection<Object> values() {
                throw new ConcurrentModificationException();
            }
        };

        assertEquals("Subject does not include '1'", hintOfFailed(value(list).includes(1)));
        assertEquals(
                "The following desired elements were not found: [1]",
                hintOfFailed(value(list).includesAll(List.of(1)))
        );
        assertEquals("Subject does not include '1'", hintOfFailed(value(set).includes(1)));
        assertEquals(null, hintOfFailed(value(map).includesKey(1)));
        assertEquals(null, hintOfFailed(value(map).includesValue(2)));
        assertEquals(
                "The following desired keys were not found: [1]",
                hintOfFailed(value(map).includesAllKeys(List.of(1)))
        );
    }

    @Test
    void givenLookAlike_whenExcludesPasses_thenHintUnchanged() {
        assertEquals("Subject does not include '1'", hintOf(conditionOf(value(longs()).excludes(1))));
        assertEquals("Subject does not include '1'", hintOf(conditionOf(value(Set.<Object>of(1L)).excludes(1))));
        assertEquals(null, hintOf(conditionOf(value(members()).excludesKey(1))));
        assertEquals(
                "The following desired elements were not found: [1]",
                hintOf(conditionOf(value(longs()).excludesAny(List.of(1))))
        );
    }

    @Test
    void givenLookAlike_whenExcludesPasses_thenLookAlikeNotSearchedFor() {
        // The list is read once more by the hint of the condition that fails
        assertEquals(readsOf(value -> value.includes(1)) - 1, readsOf(value -> value.excludes(1)));
    }

    @Test
    void givenSecretWithLookAlike_whenConditionFails_thenNoHint() {
        assertHintOnlyWithoutSecret(() -> value(longs()), value -> value.includes(1));
        assertHintOnlyWithoutSecret(() -> value(longs()), value -> value.includesAll(List.of(1)));
        assertHintOnlyWithoutSecret(() -> value(Set.<Object>of(1L)), value -> value.includes(1));
        assertHintOnlyWithoutSecret(() -> value(members()), value -> value.includesKey(1));
        assertHintOnlyWithoutSecret(() -> value(members()), value -> value.includesValue(2));
        assertHintOnlyWithoutSecret(() -> value(members()), value -> value.includesAllKeys(List.of(1)));
        assertHintOnlyWithoutSecret(() -> value(members()), value -> value.includesAllValues(List.of(2)));
        assertHintOnlyWithoutSecret(() -> value((Object) 1), value -> value.is(Conditions.oneOf(1L)));
    }

    private static <V extends ObjectValue<?, V>> void assertHintOnlyWithoutSecret(
            final Supplier<V> value,
            final UnaryOperator<V> check
    ) {
        assertTrue(hintOfFailed(check.apply(value.get())).contains("(Long)"));
        assertEquals(null, hintOfFailed(check.apply(secret(value.get()))));
    }

    private static int readsOf(final UnaryOperator<ListValue<Object>> check) {

        final CountingList elements = new CountingList();

        conditionOf(check.apply(value(elements)));

        return elements.reads;
    }

    private static final class CountingList extends ArrayList<Object> {

        private int reads = 0;

        private CountingList() {
            super(longs());
        }

        @Override
        public Iterator<Object> iterator() {
            reads++;
            return super.iterator();
        }
    }
}
