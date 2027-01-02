package io.github.libzeal.zeal.values.sdk;

import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder;
import io.github.libzeal.zeal.logic.unary.Conditions;
import io.github.libzeal.zeal.logic.unary.Statement;
import org.jspecify.annotations.Nullable;

import java.util.*;
import java.util.function.Predicate;

import static java.util.Objects.requireNonNull;

/**
 * A set of common conditions for sequences. These conditions are used by the
 * supported first-party sequence values and is also intended for use by
 * third-party sequence values.
 *
 * @author Justin Albano
 */
public final class SequenceConditions {

    private static final String CONDITION = "condition";
    private static final String NULL_ELEMENTS = "Cannot compare to (null) elements";
    private static final String ELEMENTS = "elements = ";
    private static final String NULL_DESIRED_HINT = "Desired elements is (null), which passes by default";

    private SequenceConditions() {
    }

    /**
     * Creates a condition that checks if a sequence includes the supplied
     * element.
     *
     * @param ops
     *         The sequence operations to use.
     * @param desired
     *         The desired element.
     * @param <S>
     *         The type of the sequence.
     * @param <T>
     *         The type of the elements in the sequence.
     *
     * @return A condition that checks if a sequence includes the supplied
     * element.
     */
    public static <T extends @Nullable Object, S> Condition<S> includes(final @Nullable T desired, final SequenceOperations<T, S> ops) {
        return inclusion(desired, ops)
                .hint(context -> LookAlikeHint.of(Collections.singletonList(desired), context.subject(), ops)
                        .orElseGet(() -> notIncluded(desired)))
                .build();
    }

    private static <T extends @Nullable Object, S> ConditionBuilder<S, S> inclusion(
            final @Nullable T desired,
            final SequenceOperations<T, S> ops
    ) {

        final ConditionName name = ConditionName.of("includes", desired);
        final Statement includes = Statement.of(name);
        final Statement excludes = Statement.of(ConditionName.of("excludes", desired));

        return ConditionBuilder.of((S s) -> ops.includes(s, desired))
                .name(name)
                .expected(includes)
                .negatedExpected(excludes)
                .actual(context -> context.passed() ? includes : excludes)
                .hint(context -> notIncluded(desired))
                .explanation(context -> Statement.of("Subject includes '").value(desired).literal("'"));
    }

    static Statement notIncluded(final @Nullable Object desired) {
        return Statement.of("Subject does not include '").value(desired).literal("'");
    }

    /**
     * Creates a condition that checks if a sequence includes the supplied
     * elements.
     *
     * @param ops
     *         The sequence operations to use.
     * @param desired
     *         The desired elements.
     * @param <S>
     *         The type of the sequence.
     * @param <T>
     *         The type of the elements in the sequence.
     *
     * @return A condition that checks if a sequence includes the supplied
     * elements.
     */
    public static <T extends @Nullable Object, S> Condition<S> includesAll(
            final @Nullable Collection<? extends @Nullable T> desired,
            final SequenceOperations<T, S> ops
    ) {

        if (desired == null) {
            return Conditions.pass(ConditionName.of("includesAll"), NULL_DESIRED_HINT);
        }

        return inclusionOfAll(desired, ops)
                .hint(context -> {

                    final List<? extends @Nullable T> notFound = notFound(desired, context.observed());
                    final Statement hint = notFoundHint(notFound);

                    return LookAlikeHint.of(notFound, context.subject(), ops)
                            .map(lookAlike -> hint.literal(". ").append(lookAlike))
                            .orElse(hint);
                })
                .build();
    }

    private static <T extends @Nullable Object, S> ConditionBuilder<S, List<@Nullable T>> inclusionOfAll(
            final Collection<? extends @Nullable T> desired,
            final SequenceOperations<T, S> ops
    ) {

        final String allFound = "All desired elements found in subject";
        final String someNotFound = "At least one desired element not found in subject";

        return ConditionBuilder.<S, List<@Nullable T>>observing(s -> ops.findAllIn(s, desired))
                .passesIf(found -> found.size() == desired.size())
                .name(ConditionName.of("includesAll"))
                .expected(allFound)
                .negatedExpected(someNotFound)
                .actual(context -> Statement.of(context.passed() ? allFound : someNotFound))
                .hint(context -> notFoundHint(notFound(desired, context.observed())))
                .explanation(allFound);
    }

    private static Statement notFoundHint(final List<? extends @Nullable Object> notFound) {
        return Statement.of("The following desired elements were not found: ").value(notFound);
    }

    /**
     * Creates a condition that checks if a sequence includes any of the
     * supplied elements.
     *
     * @param ops
     *         The sequence operations to use.
     * @param desired
     *         The desired elements.
     * @param <S>
     *         The type of the sequence.
     * @param <T>
     *         The type of the elements in the sequence.
     *
     * @return A condition that checks if a sequence includes any of the
     * supplied elements.
     */
    public static <T extends @Nullable Object, S> Condition<S> includesAny(final @Nullable Collection<? extends @Nullable T> desired, final SequenceOperations<T, S> ops) {

        if (desired == null) {
            return Conditions.pass(ConditionName.of("includesAny"), NULL_DESIRED_HINT);
        }

        final String someFound = "At least one desired element found in subject";
        final String noneFound = "No desired elements found in subject";

        return ConditionBuilder.observing((S s) -> ops.findAllIn(s, desired))
                .passesIf(found -> !found.isEmpty())
                .name(ConditionName.of("includesAny"))
                .expected(someFound)
                .negatedExpected(noneFound)
                .actual(context -> Statement.of(context.passed() ? someFound : noneFound))
                .hint(noneFound)
                .explanation(context -> Statement.of(someFound + ": ").value(context.observed()))
                .build();
    }

    private static <T extends @Nullable Object> List<? extends @Nullable T> notFound(final Collection<? extends @Nullable T> desired, final List<? extends @Nullable T> found) {

        return desired.stream()
                .filter(d -> !found.contains(d))
                .toList();
    }

    /**
     * Creates a condition that checks if a sequence excludes the supplied
     * element.
     *
     * @param ops
     *         The sequence operations to use.
     * @param undesired
     *         The undesired element.
     * @param <S>
     *         The type of the sequence.
     * @param <T>
     *         The type of the elements in the sequence.
     *
     * @return A condition that checks if a sequence excludes the supplied
     * element.
     */
    public static <T extends @Nullable Object, S> Condition<S> excludes(final @Nullable T undesired, final SequenceOperations<T, S> ops) {
        return inclusion(undesired, ops)
                .build()
                .negated(ConditionName.of("excludes", undesired));
    }

    /**
     * Creates a condition that checks if a sequence excludes the supplied
     * elements.
     *
     * @param ops
     *         The sequence operations to use.
     * @param undesired
     *         The undesired elements.
     * @param <S>
     *         The type of the sequence.
     * @param <T>
     *         The type of the elements in the sequence.
     *
     * @return A condition that checks if a sequence excludes the supplied
     * elements.
     */
    public static <T extends @Nullable Object, S> Condition<S> excludesAll(final @Nullable Collection<? extends @Nullable T> undesired, final SequenceOperations<T, S> ops) {

        final ConditionName name = ConditionName.of("excludesAll");

        return undesired == null ?
                Conditions.pass(name, NULL_DESIRED_HINT) :
                includesAny(undesired, ops).negated(name);
    }

    /**
     * Creates a condition that checks if a sequence excludes any of the
     * supplied elements.
     *
     * @param ops
     *         The sequence operations to use.
     * @param undesired
     *         The undesired elements.
     * @param <S>
     *         The type of the sequence.
     * @param <T>
     *         The type of the elements in the sequence.
     *
     * @return A condition that checks if a sequence excludes any of the
     * supplied elements.
     */
    public static <T extends @Nullable Object, S> Condition<S> excludesAny(
            final @Nullable Collection<? extends @Nullable T> undesired,
            final SequenceOperations<T, S> ops
    ) {

        final ConditionName name = ConditionName.of("excludesAny");

        return undesired == null ?
                Conditions.pass(name, NULL_DESIRED_HINT) :
                inclusionOfAll(undesired, ops).build().negated(name);
    }

    /**
     * Creates a condition that checks if a sequence includes the supplied
     * elements the supplied number of times.
     *
     * @param ops
     *         The sequence operations to use.
     * @param desired
     *         The desired elements.
     * @param times
     *         The desired number of occurrences.
     * @param <S>
     *         The type of the sequence.
     * @param <T>
     *         The type of the elements in the sequence.
     *
     * @return A condition that checks if a sequence includes the supplied
     * elements the supplied number of times.
     */
    public static <T extends @Nullable Object, S> Condition<S> includesExactly(final @Nullable T desired, final long times, final SequenceOperations<T, S> ops) {
        return occurrences(ops).of(desired).exactly(times);
    }

    /**
     * Creates a condition that checks that the supplied element does not occur
     * the supplied number of times. It may occur more or fewer times, or not at
     * all.
     *
     * @param desired
     *         The element to search for.
     * @param times
     *         The number of times it should not occur.
     * @param ops
     *         The operations used to read the sequence.
     * @param <T>
     *         The type of the elements in the sequence.
     * @param <S>
     *         The type of the sequence.
     *
     * @return The condition.
     */
    public static <T extends @Nullable Object, S> Condition<S> doesNotIncludeExactly(
            final @Nullable T desired,
            final long times,
            final SequenceOperations<T, S> ops
    ) {
        return includesExactly(desired, times, ops)
                .negated(ConditionName.of("doesNotIncludeExactly", desired, times));
    }

    /**
     * Starts a condition that counts the occurrences of an element in a
     * sequence:
     * <pre>{@code
     * occurrences(ops).of(desired).moreThan(2)
     * }</pre>
     *
     * @param ops
     *         The operations used to count the occurrences.
     * @param <T>
     *         The type of the elements of the sequence.
     * @param <S>
     *         The type of the sequence.
     *
     * @return The builder (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied operations are {@code null}.
     */
    public static <T extends @Nullable Object, S> Occurrences<T, S> occurrences(final SequenceOperations<T, S> ops) {

        requireNonNull(ops);

        return Occurrences.counting("includes", ops::occurrences);
    }

    /**
     * Creates a condition that checks if a sequence includes the supplied
     * elements more than the supplied number of times.
     *
     * @param ops
     *         The sequence operations to use.
     * @param desired
     *         The desired elements.
     * @param times
     *         The lower bound of occurrences.
     * @param <S>
     *         The type of the sequence.
     * @param <T>
     *         The type of the elements in the sequence.
     *
     * @return A condition that checks if a sequence includes the supplied
     * elements more than the supplied number of times.
     */
    public static <T extends @Nullable Object, S> Condition<S> includesMoreThan(final @Nullable T desired, final long times, final SequenceOperations<T, S> ops) {
        return occurrences(ops).of(desired).moreThan(times);
    }

    /**
     * Creates a condition that checks if a sequence includes the supplied
     * elements more than or equal to the supplied number of times.
     *
     * @param ops
     *         The sequence operations to use.
     * @param desired
     *         The desired elements.
     * @param times
     *         The lower bound of occurrences.
     * @param <S>
     *         The type of the sequence.
     * @param <T>
     *         The type of the elements in the sequence.
     *
     * @return A condition that checks if a sequence includes the supplied
     * elements more than or equal to the supplied number of times.
     */
    public static <T extends @Nullable Object, S> Condition<S> includesMoreThanOrEqualTo(final @Nullable T desired, final long times, final SequenceOperations<T, S> ops) {
        return occurrences(ops).of(desired).moreThanOrEqualTo(times);
    }

    /**
     * Creates a condition that checks if a sequence includes the supplied
     * elements less than the supplied number of times.
     *
     * @param ops
     *         The sequence operations to use.
     * @param desired
     *         The desired elements.
     * @param times
     *         The lower upper of occurrences.
     * @param <S>
     *         The type of the sequence.
     * @param <T>
     *         The type of the elements in the sequence.
     *
     * @return A condition that checks if a sequence includes the supplied
     * elements less than the supplied number of times.
     */
    public static <T extends @Nullable Object, S> Condition<S> includesLessThan(final @Nullable T desired, final long times, final SequenceOperations<T, S> ops) {
        return occurrences(ops).of(desired).lessThan(times);
    }

    /**
     * Creates a condition that checks if a sequence includes the supplied
     * elements less than or equal to the supplied number of times.
     *
     * @param ops
     *         The sequence operations to use.
     * @param desired
     *         The desired elements.
     * @param times
     *         The lower upper of occurrences.
     * @param <S>
     *         The type of the sequence.
     * @param <T>
     *         The type of the elements in the sequence.
     *
     * @return A condition that checks if a sequence includes the supplied
     * elements less than or equal to the supplied number of times.
     */
    public static <T extends @Nullable Object, S> Condition<S> includesLessThanOrEqualTo(final @Nullable T desired, final long times, final SequenceOperations<T, S> ops) {
        return occurrences(ops).of(desired).lessThanOrEqualTo(times);
    }

    /**
     * Creates a condition that checks if all elements of a sequence satisfy the
     * supplied predicate. If the sequence is empty, the condition passes.
     *
     * @param predicate
     *         The predicate to test the elements of the sequence against.
     * @param ops
     *         The sequence operations to use.
     * @param <S>
     *         The type of the sequence.
     * @param <T>
     *         The type of the elements in the sequence.
     *
     * @return A condition that checks if all elements of a sequence satisfy the
     * supplied predicate.
     *
     * @throws NullPointerException
     *         The supplied predicate is {@code null}.
     */
    public static <T extends @Nullable Object, S> Condition<S> allSatisfy(
            final Predicate<? super T> predicate,
            final SequenceOperations<T, S> ops
    ) {

        Objects.requireNonNull(predicate);

        final String expected = "All elements satisfy " + CONDITION;
        final String notAllSatisfy = "At least one element does not satisfy " + CONDITION;

        return ConditionBuilder.observing((S s) -> ops.findFirstSatisfying(s, e -> !predicate.test(e)))
                .passesIf(Observed::isMissing)
                .name(ConditionName.of("allSatisfy"))
                .expected(expected)
                .negatedExpected(notAllSatisfy)
                .actual(context -> Statement.of(context.passed() ? expected : notAllSatisfy))
                .hint(context -> Statement.of("The first element that does not satisfy " + CONDITION + ": ")
                        .value(context.observed().orElse(null)))
                .explanation(expected)
                .build();
    }

    /**
     * Creates a condition that checks that at least one element does not
     * satisfy the supplied predicate. If the sequence is empty, the condition
     * fails.
     *
     * @param predicate
     *         The predicate that at least one element should not satisfy.
     * @param ops
     *         The operations used to read the sequence.
     * @param <T>
     *         The type of the elements in the sequence.
     * @param <S>
     *         The type of the sequence.
     *
     * @return The condition.
     *
     * @throws NullPointerException
     *         The supplied predicate is {@code null}.
     */
    public static <T extends @Nullable Object, S> Condition<S> notAllSatisfy(
            final Predicate<? super T> predicate,
            final SequenceOperations<T, S> ops
    ) {
        return allSatisfy(predicate, ops).negated(ConditionName.of("notAllSatisfy"));
    }

    /**
     * Creates a condition that checks if at least one element of a sequence
     * satisfies the supplied predicate. If the sequence is empty, the condition
     * fails.
     *
     * @param predicate
     *         The predicate to test the elements of the sequence against.
     * @param ops
     *         The sequence operations to use.
     * @param <S>
     *         The type of the sequence.
     * @param <T>
     *         The type of the elements in the sequence.
     *
     * @return A condition that checks if at least one element of a sequence
     * satisfies the supplied predicate.
     *
     * @throws NullPointerException
     *         The supplied predicate is {@code null}.
     */
    public static <T extends @Nullable Object, S> Condition<S> anySatisfies(
            final Predicate<? super T> predicate,
            final SequenceOperations<T, S> ops
    ) {

        Objects.requireNonNull(predicate);

        final String someSatisfy = "At least one element satisfies " + CONDITION;
        final String noneSatisfy = "No elements satisfy " + CONDITION;

        return ConditionBuilder.observing((S s) -> ops.findFirstSatisfying(s, predicate))
                .passesIf(Observed::isPresent)
                .name(ConditionName.of("anySatisfies"))
                .expected(someSatisfy)
                .negatedExpected(noneSatisfy)
                .actual(context -> Statement.of(context.passed() ? someSatisfy : noneSatisfy))
                .hint(noneSatisfy)
                .explanation(context -> Statement.of("The first element that satisfies " + CONDITION + ": ")
                        .value(context.observed().orElse(null)))
                .build();
    }

    /**
     * Creates a condition that checks if no element of a sequence satisfies the
     * supplied predicate. If the sequence is empty, the condition passes.
     *
     * @param predicate
     *         The predicate to test the elements of the sequence against.
     * @param ops
     *         The sequence operations to use.
     * @param <S>
     *         The type of the sequence.
     * @param <T>
     *         The type of the elements in the sequence.
     *
     * @return A condition that checks if no element of a sequence satisfies the
     * supplied predicate.
     *
     * @throws NullPointerException
     *         The supplied predicate is {@code null}.
     */
    public static <T extends @Nullable Object, S> Condition<S> noneSatisfies(
            final Predicate<? super T> predicate,
            final SequenceOperations<T, S> ops
    ) {
        return anySatisfies(predicate, ops).negated(ConditionName.of("noneSatisfies"));
    }

    /**
     * Creates a condition that checks if exactly the supplied number of
     * elements satisfy the supplied predicate.
     *
     * @param count
     *         The desired number of elements.
     * @param predicate
     *         The predicate used to test each element.
     * @param ops
     *         The operations used to read the sequence.
     * @param <T>
     *         The type of the elements in the sequence.
     * @param <S>
     *         The type of the sequence.
     *
     * @return The condition.
     *
     * @throws NullPointerException
     *         The supplied predicate is {@code null}.
     */
    public static <T extends @Nullable Object, S> Condition<S> exactlySatisfy(
            final long count,
            final Predicate<? super T> predicate,
            final SequenceOperations<T, S> ops
    ) {

        requireNonNull(predicate);

        final String satisfying = "number of elements that satisfy " + CONDITION + " = ";
        final String found = "Elements that satisfy " + CONDITION + ": ";

        return ConditionBuilder.observing((S s) -> elementsOf(s, ops).stream().filter(predicate).toList())
                .passesIf(elements -> elements.size() == count)
                .name(ConditionName.of("exactlySatisfy", count))
                .expected(Statement.of(satisfying).value(count))
                .actual(context -> Statement.of(satisfying).value(context.observed().size()))
                .hint(context -> Statement.of(found).value(context.observed()))
                .explanation(context -> Statement.of(found).value(context.observed()))
                .build();
    }

    static <T extends @Nullable Object, S> List<T> elementsOf(final S subject, final SequenceOperations<T, S> ops) {

        final List<T> elements = new ArrayList<>();

        // No element satisfies this predicate, so all of them are visited
        ops.findFirstSatisfying(
                subject, element -> {
                    elements.add(element);
                    return false;
                }
        );

        return elements;
    }

    /**
     * Creates a condition that checks if the number of elements that satisfy
     * the supplied predicate differs from the supplied number.
     *
     * @param count
     *         The undesired number of elements.
     * @param predicate
     *         The predicate used to test each element.
     * @param ops
     *         The operations used to read the sequence.
     * @param <T>
     *         The type of the elements in the sequence.
     * @param <S>
     *         The type of the sequence.
     *
     * @return The condition.
     *
     * @throws NullPointerException
     *         The supplied predicate is {@code null}.
     */
    public static <T extends @Nullable Object, S> Condition<S> doesNotExactlySatisfy(
            final long count,
            final Predicate<? super T> predicate,
            final SequenceOperations<T, S> ops
    ) {
        return exactlySatisfy(count, predicate, ops).negated(ConditionName.of("doesNotExactlySatisfy", count));
    }

    /**
     * Creates a condition that checks if the value has exactly the supplied
     * elements, in any order. An element that is supplied twice must also occur
     * twice in the value. For example, {@code [Sam, Frodo]} has exactly the
     * elements {@code Frodo} and {@code Sam}, but {@code [Sam, Frodo, Frodo]}
     * does not.
     * <p>
     * Elements are only compared using {@link Object#equals(Object)}, so they
     * do not need a hash code or an order. Each element can be compared to all
     * of the others, so this condition is slow for very large values, such as
     * those with more than 100,000 elements.
     *
     * @param desired
     *         The desired elements. The condition fails if this collection is
     *         {@code null}.
     * @param ops
     *         The operations used to read the sequence.
     * @param <T>
     *         The type of the elements in the sequence.
     * @param <S>
     *         The type of the sequence.
     *
     * @return The condition.
     */
    public static <T extends @Nullable Object, S> Condition<S> hasElementsExactly(
            final @Nullable Collection<? extends @Nullable T> desired,
            final SequenceOperations<T, S> ops
    ) {

        final ConditionName name = ConditionName.of("hasElementsExactly");

        if (desired == null) {
            return Conditions.fail(name, NULL_ELEMENTS);
        }

        return ConditionBuilder.observing((S s) -> Difference.of(elementsOf(s, ops), desired))
                .passesIf(Difference::isEmpty)
                .name(name)
                .expected(Statement.of(ELEMENTS).value(desired))
                .actual(context -> Statement.of(ELEMENTS).value(context.observed().elements()))
                .hint(context -> context.observed().describe())
                .explanation("Subject has exactly the desired elements")
                .build();
    }

    /**
     * Creates a condition that checks if the value does not have exactly the
     * supplied elements, in any order. This condition passes if an element is
     * missing, is not one of the supplied elements, or occurs a different
     * number of times.
     * <p>
     * Elements are only compared using {@link Object#equals(Object)}, so they
     * do not need a hash code or an order. Each element can be compared to all
     * of the others, so this condition is slow for very large values, such as
     * those with more than 100,000 elements.
     *
     * @param undesired
     *         The undesired elements. The condition fails if this collection is
     *         {@code null}.
     * @param ops
     *         The operations used to read the sequence.
     * @param <T>
     *         The type of the elements in the sequence.
     * @param <S>
     *         The type of the sequence.
     *
     * @return The condition.
     */
    public static <T extends @Nullable Object, S> Condition<S> doesNotHaveElementsExactly(
            final @Nullable Collection<? extends @Nullable T> undesired,
            final SequenceOperations<T, S> ops
    ) {

        final ConditionName name = ConditionName.of("doesNotHaveElementsExactly");

        return undesired == null ?
                Conditions.fail(name, NULL_ELEMENTS) :
                hasElementsExactly(undesired, ops).negated(name);
    }

    private record Difference(
            List<? extends @Nullable Object> elements,
            List<? extends @Nullable Object> notFound,
            List<? extends @Nullable Object> unexpected
    ) {

        private static Difference of(
                final List<? extends @Nullable Object> elements,
                final Collection<? extends @Nullable Object> desired
        ) {

            // Each element is paired with one that is desired, so an element that
            // occurs twice must also be desired twice
            final List<@Nullable Object> notFound = new ArrayList<>(desired);
            final List<@Nullable Object> unexpected = new ArrayList<>();

            for (final @Nullable Object element : elements) {
                if (!notFound.remove(element)) {
                    unexpected.add(element);
                }
            }

            return new Difference(elements, notFound, unexpected);
        }

        private boolean isEmpty() {
            return notFound.isEmpty() && unexpected.isEmpty();
        }

        private Statement describe() {

            final Statement difference = Statement.of("Desired elements not found: ")
                    .value(notFound)
                    .literal(", unexpected elements: ")
                    .value(unexpected);

            return withLookAlike(difference, notFound, unexpected);
        }
    }

    private static Statement withLookAlike(
            final Statement hint,
            final Collection<? extends @Nullable Object> missing,
            final Collection<? extends @Nullable Object> included
    ) {
        return LookAlikeHint.among(missing, included)
                .map(lookAlike -> hint.literal(". ").append(lookAlike))
                .orElse(hint);
    }

    /**
     * Creates a condition that checks if every element of the value is one of
     * the supplied elements. The value does not need to include all of the
     * supplied elements, and it can include the same element more than once. If
     * the value is empty, the condition passes.
     * <p>
     * For example, {@code [Frodo, Frodo]} includes only {@code Frodo} and
     * {@code Sam}, but {@code [Frodo, Gollum]} does not.
     *
     * @param desired
     *         The elements that the value can include. The condition passes if
     *         this collection is {@code null}.
     * @param ops
     *         The operations used to read the sequence.
     * @param <T>
     *         The type of the elements in the sequence.
     * @param <S>
     *         The type of the sequence.
     *
     * @return The condition.
     */
    public static <T extends @Nullable Object, S> Condition<S> includesOnly(
            final @Nullable Collection<? extends @Nullable T> desired,
            final SequenceOperations<T, S> ops
    ) {

        final ConditionName name = ConditionName.of("includesOnly");

        if (desired == null) {
            return Conditions.pass(name, NULL_DESIRED_HINT);
        }

        return ConditionBuilder.observing((S s) -> Others.of(elementsOf(s, ops), desired))
                .passesIf(others -> others.unexpected().isEmpty())
                .name(name)
                .expected(Statement.of("only elements ").value(desired))
                .negatedExpected(Statement.of("not only elements ").value(desired))
                .actual(context -> Statement.of(ELEMENTS).value(context.observed().elements()))
                .hint(context -> context.observed().describe(desired))
                .explanation("Subject includes only the desired elements")
                .build();
    }

    private record Others(
            List<? extends @Nullable Object> elements,
            List<? extends @Nullable Object> unexpected
    ) {

        private static Others of(
                final List<? extends @Nullable Object> elements,
                final Collection<? extends @Nullable Object> desired
        ) {

            // A list compares using equals and permits null, unlike some
            // collections
            final List<@Nullable Object> allowed = new ArrayList<>(desired);

            return new Others(elements, without(elements, allowed));
        }

        private static List<? extends @Nullable Object> without(
                final Collection<? extends @Nullable Object> elements,
                final List<? extends @Nullable Object> removed
        ) {
            return elements.stream()
                    .filter(element -> !removed.contains(element))
                    .toList();
        }

        private Statement describe(final Collection<? extends @Nullable Object> desired) {
            return withLookAlike(
                    Statement.of("Unexpected elements: ").value(unexpected),
                    without(desired, elements),
                    unexpected
            );
        }
    }

    /**
     * Creates a condition that checks if at least one element of the value is
     * not one of the supplied elements. If the value is empty, the condition
     * fails.
     *
     * @param undesired
     *         The elements to compare. The condition passes if this collection
     *         is {@code null}.
     * @param ops
     *         The operations used to read the sequence.
     * @param <T>
     *         The type of the elements in the sequence.
     * @param <S>
     *         The type of the sequence.
     *
     * @return The condition.
     */
    public static <T extends @Nullable Object, S> Condition<S> doesNotIncludeOnly(
            final @Nullable Collection<? extends @Nullable T> undesired,
            final SequenceOperations<T, S> ops
    ) {

        final ConditionName name = ConditionName.of("doesNotIncludeOnly");

        return undesired == null ?
                Conditions.pass(name, NULL_DESIRED_HINT) :
                includesOnly(undesired, ops).negated(name);
    }

    /**
     * Creates a condition that checks if at least one element occurs more than
     * once in the value.
     * <p>
     * Elements are only compared using {@link Object#equals(Object)}, so they
     * do not need a hash code or an order. Each element can be compared to all
     * of the others, so this condition is slow for very large values, such as
     * those with more than 100,000 elements.
     *
     * @param ops
     *         The operations used to read the sequence.
     * @param <T>
     *         The type of the elements in the sequence.
     * @param <S>
     *         The type of the sequence.
     *
     * @return The condition.
     */
    public static <T extends @Nullable Object, S> Condition<S> hasDuplicates(final SequenceOperations<T, S> ops) {

        final String duplicates = "duplicate elements";
        final String noDuplicates = "no duplicate elements";

        return ConditionBuilder.observing((S s) -> duplicatesIn(elementsOf(s, ops)))
                .passesIf(found -> !found.isEmpty())
                .name(ConditionName.of("hasDuplicates"))
                .expected(duplicates)
                .negatedExpected(noDuplicates)
                .actual(context -> Statement.of(context.passed() ? duplicates : noDuplicates))
                .hint("No element occurs more than once")
                .explanation(context -> Statement.of("Elements that occur more than once: ").value(context.observed()))
                .build();
    }

    private static List<? extends @Nullable Object> duplicatesIn(final List<? extends @Nullable Object> elements) {

        final List<@Nullable Object> distinct = new ArrayList<>();
        final List<@Nullable Object> duplicates = new ArrayList<>();

        for (final @Nullable Object element : elements) {
            if (!distinct.contains(element)) {
                distinct.add(element);
            }
            else if (!duplicates.contains(element)) {
                duplicates.add(element);
            }
        }

        return duplicates;
    }

    /**
     * Creates a condition that checks if every element occurs only once in the
     * value. If the value is empty, the condition passes.
     * <p>
     * Elements are only compared using {@link Object#equals(Object)}, so they
     * do not need a hash code or an order. Each element can be compared to all
     * of the others, so this condition is slow for very large values, such as
     * those with more than 100,000 elements.
     *
     * @param ops
     *         The operations used to read the sequence.
     * @param <T>
     *         The type of the elements in the sequence.
     * @param <S>
     *         The type of the sequence.
     *
     * @return The condition.
     */
    public static <T extends @Nullable Object, S> Condition<S> doesNotHaveDuplicates(final SequenceOperations<T, S> ops) {
        return hasDuplicates(ops).negated(ConditionName.of("doesNotHaveDuplicates"));
    }
}
