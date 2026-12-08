package io.github.libzeal.zeal.values.collection;

import io.github.libzeal.zeal.logic.describe.SequenceDescriber;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder;
import io.github.libzeal.zeal.logic.unary.Conditions;
import io.github.libzeal.zeal.logic.unary.Names;
import io.github.libzeal.zeal.logic.unary.Observed;
import io.github.libzeal.zeal.values.sdk.sequence.Occurrences;
import org.jspecify.annotations.Nullable;

import java.util.AbstractMap.SimpleImmutableEntry;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Predicate;

import static io.github.libzeal.zeal.logic.describe.MapDescriber.inlineEntry;
import static io.github.libzeal.zeal.logic.describe.ValueDescriber.inline;
import static io.github.libzeal.zeal.logic.describe.ValueDescriber.quote;

final class MapConditions {

    private static final String CONDITION = "condition";

    private MapConditions() {
    }

    record Noun(String singular, String plural) {

        static final Noun KEY = new Noun("key", "keys");
        static final Noun VALUE = new Noun("value", "values");
        static final Noun ENTRY = new Noun("entry", "entries");
    }

    // -------------------------------------------------------------------------
    // Membership
    // -------------------------------------------------------------------------

    static boolean containsKey(final Map<?, ?> map, final @Nullable Object key) {

        try {
            return map.containsKey(key);
        }
        catch (final NullPointerException e) {
            // Some maps do not permit null keys and throw when queried with
            // one, in which case the null key is considered "not found"
            if (key == null) {
                return false;
            }

            throw e;
        }
    }

    static boolean containsValue(final Map<?, ?> map, final @Nullable Object value) {

        try {
            return map.containsValue(value);
        }
        catch (final NullPointerException e) {
            // Some maps do not permit null values and throw when queried with
            // one, in which case the null value is considered "not found"
            if (value == null) {
                return false;
            }

            throw e;
        }
    }

    // Map#get is declared to return null for absent keys, but the key is present here, so the value is a V (which is
    // only null if V is nullable)
    @SuppressWarnings("NullAway")
    static <K extends @Nullable Object, V extends @Nullable Object> Observed<V> lookup(final Map<K, V> map, final K key) {

        if (!containsKey(map, key)) {
            return Observed.missing();
        }

        return Observed.found(map.get(key));
    }

    static <K extends @Nullable Object, V extends @Nullable Object> boolean containsEntry(
            final Map<K, V> map,
            final Map.Entry<? extends K, ? extends V> entry
    ) {
        return lookup(map, entry.getKey()).matches(entry.getValue());
    }

    // -------------------------------------------------------------------------
    // Single elements
    // -------------------------------------------------------------------------

    static <M, X extends @Nullable Object> Condition<M> includes(
            final Noun noun,
            final X desired,
            final BiPredicate<M, X> contains
    ) {

        final String includes = Names.of("includes" + capitalize(noun.singular()), desired);
        final String excludes = Names.of("excludes" + capitalize(noun.singular()), desired);

        return ConditionBuilder.of((M m) -> contains.test(m, desired))
                .name(includes)
                .expected(includes)
                .negatedExpected(excludes)
                .actual(context -> context.passed() ? includes : excludes)
                .build();
    }

    static <M, X extends @Nullable Object> Condition<M> excludes(
            final Noun noun,
            final X undesired,
            final BiPredicate<M, X> contains
    ) {
        return includes(noun, undesired, contains)
                .negated(Names.of("excludes" + capitalize(noun.singular()), undesired));
    }

    private static String capitalize(final String s) {
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    // -------------------------------------------------------------------------
    // Multiple elements
    // -------------------------------------------------------------------------

    static <M, X extends @Nullable Object> Condition<M> includesAll(
            final Noun noun,
            final @Nullable Collection<? extends X> desired,
            final BiPredicate<M, X> contains
    ) {

        final String name = Names.of("includesAll" + capitalize(noun.plural()));

        if (desired == null) {
            return Conditions.pass(name, nullDesired(noun));
        }

        final String allFound = "All desired " + noun.plural() + " in subject";
        final String someMissing = "At least one desired " + noun.singular() + " missing in subject";
        final String notFound = "The following desired " + noun.plural() + " were not found: ";

        return ConditionBuilder.observing((M m) -> filter(desired, d -> !contains.test(m, d)))
                .passesIf(List::isEmpty)
                .name(name)
                .expected(allFound)
                .negatedExpected(someMissing)
                .actual(context -> context.passed() ? allFound : someMissing)
                .hint(context -> notFound + SequenceDescriber.inline(context.observed()))
                .explanation("All desired " + noun.plural() + " found in subject")
                .negatedHint("All desired " + noun.plural() + " found in subject")
                .negatedExplanation(context -> notFound + SequenceDescriber.inline(context.observed()))
                .build();
    }

    static <M, X extends @Nullable Object> Condition<M> includesAny(
            final Noun noun,
            final @Nullable Collection<? extends X> desired,
            final BiPredicate<M, X> contains
    ) {

        final String name = Names.of("includesAny" + capitalize(noun.plural()));

        if (desired == null) {
            return Conditions.pass(name, nullDesired(noun));
        }

        final String someFound = "At least one desired " + noun.singular() + " found in subject";
        final String allMissing = "All desired " + noun.plural() + " missing in subject";
        final String found = "The following desired " + noun.plural() + " were found: ";

        return ConditionBuilder.observing((M m) -> filter(desired, d -> contains.test(m, d)))
                .passesIf(matching -> !matching.isEmpty())
                .name(name)
                .expected("Any desired " + noun.plural() + " in subject")
                .negatedExpected(allMissing)
                .actual(context -> context.passed() ? someFound : allMissing)
                .hint("All of the desired " + noun.plural() + " are missing in subject")
                .explanation(context -> found + SequenceDescriber.inline(context.observed()))
                .negatedHint(context -> found + SequenceDescriber.inline(context.observed()))
                .negatedExplanation("All of the desired " + noun.plural() + " are missing in subject")
                .build();
    }

    static <M, X extends @Nullable Object> Condition<M> excludesAll(
            final Noun noun,
            final @Nullable Collection<? extends X> undesired,
            final BiPredicate<M, X> contains
    ) {
        return includesAny(noun, undesired, contains)
                .negated(Names.of("excludesAll" + capitalize(noun.plural())));
    }

    static <M, X extends @Nullable Object> Condition<M> excludesAny(
            final Noun noun,
            final @Nullable Collection<? extends X> undesired,
            final BiPredicate<M, X> contains
    ) {
        return includesAll(noun, undesired, contains)
                .negated(Names.of("excludesAny" + capitalize(noun.plural())));
    }

    private static String nullDesired(final Noun noun) {
        return "Desired " + noun.plural() + " is (null), which passes by default";
    }

    private static <X extends @Nullable Object> List<X> filter(
            final Collection<? extends X> elements,
            final Predicate<X> test
    ) {

        final List<X> matching = new ArrayList<>();

        for (final X element : elements) {
            if (test.test(element)) {
                matching.add(element);
            }
        }

        return matching;
    }

    // -------------------------------------------------------------------------
    // Entries
    // -------------------------------------------------------------------------

    static <K extends @Nullable Object, V extends @Nullable Object> Condition<Map<K, V>> includesEntry(
            final K key,
            final V value
    ) {

        final String entry = inlineEntry(key, value);

        return ConditionBuilder.observing((Map<K, V> m) -> lookup(m, key))
                .passesIf(observed -> observed.matches(value))
                .name(Names.of("includesEntry", key, value))
                .expected(entry)
                .actual(context -> lookupDisplay(key, context.observed()))
                .hint(context -> lookupHint(key, context.observed()))
                .explanation("Subject includes " + entry)
                .negatedHint("Subject includes " + entry)
                .negatedExplanation(context -> lookupHint(key, context.observed()))
                .build();
    }

    static <K extends @Nullable Object, V extends @Nullable Object> Condition<Map<K, V>> excludesEntry(
            final K key,
            final V value
    ) {
        return MapConditions.<K, V>includesEntry(key, value).negated(Names.of("excludesEntry", key, value));
    }

    static <K extends @Nullable Object, V extends @Nullable Object> Condition<Map<K, V>> hasValueMatching(
            final K key,
            final Predicate<? super V> predicate
    ) {

        Objects.requireNonNull(predicate);

        final String satisfied = "value for key " + quote(key) + " satisfies " + CONDITION;
        final String unsatisfied = "value for key " + quote(key) + " does not satisfy " + CONDITION;

        return ConditionBuilder.observing((Map<K, V> m) -> lookup(m, key))
                .passesIf(observed -> observed.ifPresentOrElseGet(predicate::test, () -> false))
                .name(Names.of("hasValueMatching", key))
                .expected(satisfied)
                .actual(context -> context.observed().isPresent() ?
                        (context.passed() ? satisfied : unsatisfied) :
                        missingKey(key)
                )
                .hint(context -> lookupHint(key, context.observed()))
                .explanation(context -> lookupHint(key, context.observed()))
                .build();
    }

    private static <V extends @Nullable Object> String lookupDisplay(final @Nullable Object key, final Observed<V> observed) {
        return observed.ifPresentOrElseGet(v -> inlineEntry(key, v), () -> missingKey(key));
    }

    private static <V extends @Nullable Object> String lookupHint(final @Nullable Object key, final Observed<V> observed) {
        return observed.ifPresentOrElseGet(
                v -> "Key " + quote(key) + " maps to " + quote(v),
                () -> "Key " + quote(key) + " not found in subject"
        );
    }

    private static String missingKey(final @Nullable Object key) {
        return "no entry for key " + quote(key);
    }

    static <K extends @Nullable Object, V extends @Nullable Object> Condition<Map<K, V>> hasKeysExactly(
            final @Nullable Collection<? extends K> desired
    ) {

        if (desired == null) {
            return Conditions.fail(Names.of("hasKeysExactly"), "Cannot compare to (null) keys");
        }

        final LinkedHashSet<? extends K> distinct = new LinkedHashSet<>(desired);

        return ConditionBuilder.observing((Map<K, V> m) -> KeyDifference.of(m, distinct))
                .passesIf(KeyDifference::isEmpty)
                .name(Names.of("hasKeysExactly"))
                .expected("keys = " + SequenceDescriber.inline(distinct))
                .actual(context -> "keys = " + SequenceDescriber.inline(context.observed().actual()))
                .hint(context -> "Missing keys: " + SequenceDescriber.inline(context.observed().missing())
                        + ", unexpected keys: " + SequenceDescriber.inline(context.observed().unexpected()))
                .explanation("Subject has exactly the desired keys")
                .build();
    }

    private record KeyDifference(List<?> actual, List<?> missing, List<?> unexpected, boolean sizeMatches) {

        static <K extends @Nullable Object> KeyDifference of(final Map<K, ?> map, final Collection<? extends K> desired) {

            final List<K> actual = new ArrayList<>(map.keySet());
            final List<K> missing = filter(desired, d -> !containsKey(map, d));
            final List<K> unexpected = filter(actual, k -> !desired.contains(k));

            return new KeyDifference(actual, missing, unexpected, map.size() == desired.size());
        }

        // Membership uses the map's own lookup (such as the comparator of a
        // sorted map), so all desired keys being present with matching sizes is
        // sufficient for an exact match
        boolean isEmpty() {
            return missing.isEmpty() && sizeMatches;
        }
    }

    // -------------------------------------------------------------------------
    // Value occurrences
    // -------------------------------------------------------------------------

    static <K extends @Nullable Object, V extends @Nullable Object> Occurrences<V, Map<K, V>> valueOccurrences() {
        return Occurrences.counting("includesValue", MapConditions::occurrences);
    }

    private static long occurrences(final Map<?, ?> map, final @Nullable Object desired) {
        return map.values()
                .stream()
                .filter(v -> Objects.equals(v, desired))
                .count();
    }

    // -------------------------------------------------------------------------
    // Predicates over all elements
    // -------------------------------------------------------------------------

    static <M, X extends @Nullable Object> Condition<M> allSatisfy(
            final Noun noun,
            final Function<M, Collection<X>> elements,
            final Predicate<? super X> predicate
    ) {

        Objects.requireNonNull(predicate);

        final String expected = "All " + noun.plural() + " satisfy " + CONDITION;

        return ConditionBuilder.observing((M m) -> CollectionOperations.findFirstMatchIn(elements.apply(m), x -> !predicate.test(x)))
                .passesIf(Observed::isMissing)
                .name(Names.of("all" + capitalize(noun.plural()) + "Satisfy"))
                .expected(expected)
                .actual(context -> context.passed() ?
                        expected :
                        "At least one " + noun.singular() + " does not satisfy " + CONDITION
                )
                .hint(context -> "The first " + noun.singular() + " that does not satisfy " + CONDITION + ": "
                        + display(context.observed().orElse(null)))
                .explanation(expected)
                .build();
    }

    static <M, X extends @Nullable Object> Condition<M> anySatisfies(
            final Noun noun,
            final Function<M, Collection<X>> elements,
            final Predicate<? super X> predicate
    ) {

        Objects.requireNonNull(predicate);

        final String someSatisfy = "At least one " + noun.singular() + " satisfies " + CONDITION;
        final String noneSatisfy = "No " + noun.plural() + " satisfy " + CONDITION;
        final String firstSatisfying = "The first " + noun.singular() + " that satisfies " + CONDITION + ": ";

        return ConditionBuilder.observing((M m) -> CollectionOperations.findFirstMatchIn(elements.apply(m), predicate))
                .passesIf(Observed::isPresent)
                .name(Names.of("any" + capitalize(noun.singular()) + "Satisfies"))
                .expected(someSatisfy)
                .negatedExpected(noneSatisfy)
                .actual(context -> context.passed() ? someSatisfy : noneSatisfy)
                .hint(noneSatisfy)
                .explanation(context -> firstSatisfying + display(context.observed().orElse(null)))
                .negatedHint(context -> firstSatisfying + display(context.observed().orElse(null)))
                .negatedExplanation(noneSatisfy)
                .build();
    }

    static <M, X extends @Nullable Object> Condition<M> noneSatisfy(
            final Noun noun,
            final Function<M, Collection<X>> elements,
            final Predicate<? super X> predicate
    ) {
        return anySatisfies(noun, elements, predicate)
                .negated(Names.of("no" + capitalize(noun.singular()) + "Satisfies"));
    }

    private static String display(final @Nullable Object element) {

        if (element instanceof final Map.Entry<?, ?> entry) {
            return inlineEntry(entry.getKey(), entry.getValue());
        }

        return inline(element);
    }

    static <K extends @Nullable Object, V extends @Nullable Object> Collection<Map.Entry<K, V>> entriesOf(final Map<K, V> map) {

        // Entries are copied, since some maps reuse or mutate entry objects
        // during iteration
        final List<Map.Entry<K, V>> entries = new ArrayList<>(map.size());

        for (final Map.Entry<K, V> entry : map.entrySet()) {
            entries.add(new SimpleImmutableEntry<>(entry));
        }

        return entries;
    }
}
