package io.github.libzeal.zeal.values.collection;

import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.describe.LookAlike;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder;
import io.github.libzeal.zeal.logic.unary.Conditions;
import io.github.libzeal.zeal.logic.unary.Statement;
import io.github.libzeal.zeal.values.sdk.Observed;
import io.github.libzeal.zeal.values.sdk.Occurrences;
import org.jspecify.annotations.Nullable;

import java.util.AbstractMap.SimpleImmutableEntry;
import java.util.*;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Predicate;

final class MapConditions {

    private static final String NULL_KEYS = "Cannot compare to (null) keys";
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
            final BiPredicate<M, X> contains,
            final Function<M, Collection<X>> elements
    ) {
        return inclusion(noun, desired, contains)
                .hint(context -> lookAlikeHint(noun, Collections.singletonList(desired), context.subject(), elements)
                        .orElseGet(Statement::empty))
                .build();
    }

    private static <M, X extends @Nullable Object> ConditionBuilder<M, M> inclusion(
            final Noun noun,
            final X desired,
            final BiPredicate<M, X> contains
    ) {

        final ConditionName name = ConditionName.of("includes" + capitalize(noun.singular()), desired);
        final Statement includes = Statement.of(name);
        final Statement excludes = Statement.of(ConditionName.of("excludes" + capitalize(noun.singular()), desired));

        return ConditionBuilder.of((M m) -> contains.test(m, desired))
                .name(name)
                .expected(includes)
                .negatedExpected(excludes)
                .actual(context -> context.passed() ? includes : excludes);
    }

    /**
     * Creates a hint that names the types of a missing key or value and the one
     * in the subject that looks the same.
     *
     * @param noun
     *         The kind of element, such as a key.
     * @param missing
     *         The elements that the subject does not include.
     * @param subject
     *         The map.
     * @param elements
     *         The function that obtains the elements to compare to, such as the
     *         keys of the map.
     * @param <M>
     *         The type of the map.
     * @param <X>
     *         The type of the elements.
     *
     * @return The hint, or an empty {@link Optional} if no element looks the
     * same.
     */
    private static <M, X extends @Nullable Object> Optional<Statement> lookAlikeHint(
            final Noun noun,
            final Collection<? extends X> missing,
            final @Nullable M subject,
            final Function<M, Collection<X>> elements
    ) {

        if (subject == null) {
            return Optional.empty();
        }

        // The elements are read by the look-alike, which ignores any exceptions,
        // so that a subject that cannot be read does not hide the failure
        final Iterable<X> candidates = () -> elements.apply(subject).iterator();

        return LookAlike.find(missing, candidates)
                .map(lookAlike -> Statement.of("Subject does not include " + noun.singular() + " ")
                        .append(Statement.of(lookAlike.desired()))
                        .literal(", but it includes " + noun.singular() + " ")
                        .append(Statement.of(lookAlike.found())));
    }

    static <M, X extends @Nullable Object> Condition<M> excludes(
            final Noun noun,
            final X undesired,
            final BiPredicate<M, X> contains
    ) {
        return inclusion(noun, undesired, contains)
                .build()
                .negated(ConditionName.of("excludes" + capitalize(noun.singular()), undesired));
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
            final BiPredicate<M, X> contains,
            final Function<M, Collection<X>> elements
    ) {

        if (desired == null) {
            return Conditions.pass(ConditionName.of("includesAll" + capitalize(noun.plural())), nullDesired(noun));
        }

        return inclusionOfAll(noun, desired, contains)
                .hint(context -> {

                    final Statement hint = notFoundHint(noun, context.observed());

                    return lookAlikeHint(noun, context.observed(), context.subject(), elements)
                            .map(lookAlike -> hint.literal(". ").append(lookAlike))
                            .orElse(hint);
                })
                .build();
    }

    private static <M, X extends @Nullable Object> ConditionBuilder<M, List<X>> inclusionOfAll(
            final Noun noun,
            final Collection<? extends X> desired,
            final BiPredicate<M, X> contains
    ) {

        final String allFound = "All desired " + noun.plural() + " found in subject";
        final String someNotFound = "At least one desired " + noun.singular() + " not found in subject";

        return ConditionBuilder.<M, List<X>>observing(m -> filter(desired, d -> !contains.test(m, d)))
                .passesIf(List::isEmpty)
                .name(ConditionName.of("includesAll" + capitalize(noun.plural())))
                .expected(allFound)
                .negatedExpected(someNotFound)
                .actual(context -> Statement.of(context.passed() ? allFound : someNotFound))
                .hint(context -> notFoundHint(noun, context.observed()))
                .explanation(allFound);
    }

    private static Statement notFoundHint(final Noun noun, final List<?> notFound) {
        return Statement.of("The following desired " + noun.plural() + " were not found: ").value(notFound);
    }

    static <M, X extends @Nullable Object> Condition<M> includesAny(
            final Noun noun,
            final @Nullable Collection<? extends X> desired,
            final BiPredicate<M, X> contains
    ) {

        final ConditionName name = ConditionName.of("includesAny" + capitalize(noun.plural()));

        if (desired == null) {
            return Conditions.pass(name, nullDesired(noun));
        }

        final String someFound = "At least one desired " + noun.singular() + " found in subject";
        final String noneFound = "No desired " + noun.plural() + " found in subject";
        final String found = "The following desired " + noun.plural() + " were found: ";

        return ConditionBuilder.observing((M m) -> filter(desired, d -> contains.test(m, d)))
                .passesIf(matching -> !matching.isEmpty())
                .name(name)
                .expected(someFound)
                .negatedExpected(noneFound)
                .actual(context -> Statement.of(context.passed() ? someFound : noneFound))
                .hint(noneFound)
                .explanation(context -> Statement.of(found).value(context.observed()))
                .build();
    }

    static <M, X extends @Nullable Object> Condition<M> excludesAll(
            final Noun noun,
            final @Nullable Collection<? extends X> undesired,
            final BiPredicate<M, X> contains
    ) {

        final ConditionName name = ConditionName.of("excludesAll" + capitalize(noun.plural()));

        return undesired == null ?
                Conditions.pass(name, nullDesired(noun)) :
                includesAny(noun, undesired, contains).negated(name);
    }

    static <M, X extends @Nullable Object> Condition<M> excludesAny(
            final Noun noun,
            final @Nullable Collection<? extends X> undesired,
            final BiPredicate<M, X> contains
    ) {

        final ConditionName name = ConditionName.of("excludesAny" + capitalize(noun.plural()));

        return undesired == null ?
                Conditions.pass(name, nullDesired(noun)) :
                inclusionOfAll(noun, undesired, contains).build().negated(name);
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

        final Statement entry = entry(key, value);

        return ConditionBuilder.observing((Map<K, V> m) -> lookup(m, key))
                .passesIf(observed -> observed.matches(value))
                .name(ConditionName.of("includesEntry", key, value))
                .expected(entry)
                .actual(context -> lookupDisplay(key, context.observed()))
                .hint(context -> lookupHint(key, context.observed()))
                .explanation(Statement.of("Subject includes ").append(entry))
                .build();
    }

    static <K extends @Nullable Object, V extends @Nullable Object> Condition<Map<K, V>> excludesEntry(
            final K key,
            final V value
    ) {
        return MapConditions.<K, V>includesEntry(key, value).negated(ConditionName.of("excludesEntry", key, value));
    }

    static <K extends @Nullable Object, V extends @Nullable Object> Condition<Map<K, V>> hasValueMatching(
            final K key,
            final Predicate<? super V> predicate
    ) {

        Objects.requireNonNull(predicate);

        final Statement satisfied = Statement.of("value for key '").value(key).literal("' satisfies " + CONDITION);
        final Statement unsatisfied = Statement.of("value for key '")
                .value(key)
                .literal("' does not satisfy " + CONDITION);

        return ConditionBuilder.observing((Map<K, V> m) -> lookup(m, key))
                .passesIf(observed -> observed.ifPresentOrElseGet(predicate::test, () -> false))
                .name(ConditionName.of("hasValueMatching", key))
                .expected(satisfied)
                .actual(context -> context.observed().isPresent() ?
                        (context.passed() ? satisfied : unsatisfied) :
                        missingKey(key)
                )
                .hint(context -> lookupHint(key, context.observed()))
                .explanation(context -> lookupHint(key, context.observed()))
                .build();
    }

    static <K extends @Nullable Object, V extends @Nullable Object> Condition<Map<K, V>> doesNotHaveValueMatching(
            final K key,
            final Predicate<? super V> predicate
    ) {
        return MapConditions.<K, V>hasValueMatching(key, predicate)
                .negated(ConditionName.of("doesNotHaveValueMatching", key));
    }

    private static <V extends @Nullable Object> Statement lookupDisplay(final @Nullable Object key, final Observed<V> observed) {
        return observed.ifPresentOrElseGet(v -> entry(key, v), () -> missingKey(key));
    }

    private static <V extends @Nullable Object> Statement lookupHint(final @Nullable Object key, final Observed<V> observed) {
        return observed.ifPresentOrElseGet(
                v -> Statement.of("Key '").value(key).literal("' maps to '").value(v).literal("'"),
                () -> Statement.of("Key '").value(key).literal("' not found in subject")
        );
    }

    private static Statement missingKey(final @Nullable Object key) {
        return Statement.of("no entry for key '").value(key).literal("'");
    }

    /**
     * Describes an entry of a map, such as {@code entry[Frodo=Sam]}.
     *
     * @param key
     *         The key of the entry.
     * @param value
     *         The value of the entry.
     *
     * @return The description of the entry.
     */
    private static Statement entry(final @Nullable Object key, final @Nullable Object value) {
        return Statement.of("entry[").value(key).literal("=").value(value).literal("]");
    }

    static <K extends @Nullable Object, V extends @Nullable Object> Condition<Map<K, V>> hasKeysExactly(
            final @Nullable Collection<? extends K> desired
    ) {

        if (desired == null) {
            return Conditions.fail(ConditionName.of("hasKeysExactly"), NULL_KEYS);
        }

        final LinkedHashSet<? extends K> distinct = new LinkedHashSet<>(desired);

        return ConditionBuilder.observing((Map<K, V> m) -> KeyDifference.of(m, distinct))
                .passesIf(KeyDifference::isEmpty)
                .name(ConditionName.of("hasKeysExactly"))
                .expected(Statement.of("keys = ").value(new ArrayList<>(distinct)))
                .actual(context -> Statement.of("keys = ").value(context.observed().actual()))
                .hint(context -> Statement.of("Desired keys not found: ")
                        .value(context.observed().notFound())
                        .literal(", unexpected keys: ")
                        .value(context.observed().unexpected()))
                .explanation("Subject has exactly the desired keys")
                .build();
    }

    static <K extends @Nullable Object, V extends @Nullable Object> Condition<Map<K, V>> doesNotHaveKeysExactly(
            final @Nullable Collection<? extends K> desired
    ) {

        final ConditionName name = ConditionName.of("doesNotHaveKeysExactly");

        return desired == null ?
                Conditions.fail(name, NULL_KEYS) :
                MapConditions.<K, V>hasKeysExactly(desired).negated(name);
    }

    static <K extends @Nullable Object, V extends @Nullable Object> Condition<Map<K, V>> includesOnlyKeys(
            final @Nullable Collection<? extends K> desired
    ) {

        final ConditionName name = ConditionName.of("includesOnlyKeys");

        if (desired == null) {
            return Conditions.pass(name, nullDesired(Noun.KEY));
        }

        return ConditionBuilder.observing((Map<K, V> m) -> UnexpectedKeys.of(m, desired))
                .passesIf(keys -> keys.unexpected().isEmpty())
                .name(name)
                .expected(Statement.of("only keys ").value(desired))
                .negatedExpected(Statement.of("not only keys ").value(desired))
                .actual(context -> Statement.of("keys = ").value(context.observed().actual()))
                .hint(context -> Statement.of("Unexpected keys: ").value(context.observed().unexpected()))
                .explanation("Subject includes only the desired keys")
                .build();
    }

    private record UnexpectedKeys(List<?> actual, List<?> unexpected) {

        private static <K extends @Nullable Object> UnexpectedKeys of(
                final Map<K, ?> map,
                final Collection<? extends K> desired
        ) {

            // A sorted map finds its keys using its comparator, such as one that
            // ignores case
            final Comparator<? super K> comparator = map instanceof final SortedMap<K, ?> sorted ?
                    sorted.comparator() :
                    null;

            final Set<K> distinct = new HashSet<>(desired);
            final List<K> actual = new ArrayList<>(map.keySet());
            final Predicate<K> isDesired = comparator == null ?
                    distinct::contains :
                    key -> distinct.contains(key) || isAnySame(key, distinct, comparator);

            return new UnexpectedKeys(actual, filter(actual, isDesired.negate()));
        }

        private static <K extends @Nullable Object> boolean isAnySame(
                final K key,
                final Collection<K> desired,
                final Comparator<? super K> comparator
        ) {
            // Some comparators do not permit null, which is then only the same
            // as null
            return key != null && desired.stream().anyMatch(d -> d != null && comparator.compare(key, d) == 0);
        }
    }

    static <K extends @Nullable Object, V extends @Nullable Object> Condition<Map<K, V>> doesNotIncludeOnlyKeys(
            final @Nullable Collection<? extends K> undesired
    ) {

        final ConditionName name = ConditionName.of("doesNotIncludeOnlyKeys");

        return undesired == null ?
                Conditions.pass(name, nullDesired(Noun.KEY)) :
                MapConditions.<K, V>includesOnlyKeys(undesired).negated(name);
    }

    private record KeyDifference(
            List<?> actual, List<?> notFound, List<?> unexpected,
            boolean sizeMatches
    ) {

        static <K extends @Nullable Object> KeyDifference of(final Map<K, ?> map, final Collection<? extends K> desired) {

            final List<K> actual = new ArrayList<>(map.keySet());
            final List<K> notFound = filter(desired, d -> !containsKey(map, d));
            final List<K> unexpected = filter(actual, k -> !desired.contains(k));

            return new KeyDifference(actual, notFound, unexpected, map.size() == desired.size());
        }

        // Membership uses the map's own lookup (such as the comparator of a
        // sorted map), so all desired keys being present with matching sizes is
        // sufficient for an exact match
        boolean isEmpty() {
            return notFound.isEmpty() && sizeMatches;
        }
    }

    // -------------------------------------------------------------------------
    // Value occurrences
    // -------------------------------------------------------------------------

    static <K extends @Nullable Object, V extends @Nullable Object> Occurrences<V, Map<K, V>> valueOccurrences() {
        return Occurrences.counting("includesValue", MapConditions::occurrences);
    }

    static <K extends @Nullable Object, V extends @Nullable Object> Condition<Map<K, V>> doesNotIncludeValueExactly(
            final V desired,
            final long times
    ) {
        return MapConditions.<K, V>valueOccurrences()
                .of(desired)
                .exactly(times)
                .negated(ConditionName.of("doesNotIncludeValueExactly", desired, times));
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
        final String notAllSatisfy = "At least one " + noun.singular() + " does not satisfy " + CONDITION;

        return ConditionBuilder.observing((M m) -> CollectionOperations.findFirstMatchIn(elements.apply(m), x -> !predicate.test(x)))
                .passesIf(Observed::isMissing)
                .name(ConditionName.of("all" + capitalize(noun.plural()) + "Satisfy"))
                .expected(expected)
                .negatedExpected(notAllSatisfy)
                .actual(context -> Statement.of(context.passed() ? expected : notAllSatisfy))
                .hint(context -> Statement.of("The first " + noun.singular() + " that does not satisfy " + CONDITION + ": ")
                        .append(display(context.observed().orElse(null))))
                .explanation(expected)
                .build();
    }

    static <M, X extends @Nullable Object> Condition<M> notAllSatisfy(
            final Noun noun,
            final Function<M, Collection<X>> elements,
            final Predicate<? super X> predicate
    ) {
        return allSatisfy(noun, elements, predicate)
                .negated(ConditionName.of("notAll" + capitalize(noun.plural()) + "Satisfy"));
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
                .name(ConditionName.of("any" + capitalize(noun.singular()) + "Satisfies"))
                .expected(someSatisfy)
                .negatedExpected(noneSatisfy)
                .actual(context -> Statement.of(context.passed() ? someSatisfy : noneSatisfy))
                .hint(noneSatisfy)
                .explanation(context -> Statement.of(firstSatisfying).append(display(context.observed().orElse(null))))
                .build();
    }

    static <M, X extends @Nullable Object> Condition<M> noneSatisfy(
            final Noun noun,
            final Function<M, Collection<X>> elements,
            final Predicate<? super X> predicate
    ) {
        return anySatisfies(noun, elements, predicate)
                .negated(ConditionName.of("no" + capitalize(noun.singular()) + "Satisfies"));
    }

    private static Statement display(final @Nullable Object element) {

        if (element instanceof final Map.Entry<?, ?> entry) {
            return entry(entry.getKey(), entry.getValue());
        }

        return Statement.ofValue(element);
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
