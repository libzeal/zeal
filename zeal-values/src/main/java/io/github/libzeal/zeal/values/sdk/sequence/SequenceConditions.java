package io.github.libzeal.zeal.values.sdk.sequence;

import io.github.libzeal.zeal.logic.describe.SequenceDescriber;
import io.github.libzeal.zeal.logic.unary.*;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

import static io.github.libzeal.zeal.logic.describe.ValueDescriber.inline;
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
        return ConditionBuilder.of((S s) -> ops.includes(s, desired))
                .name(Names.of("includes", desired))
                .expected(Names.of("includes", desired))
                .negatedExpected(Names.of("excludes", desired))
                .actual(context -> Names.of(context.passed() ? "includes" : "excludes", desired))
                .build();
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
            return Conditions.pass(Names.of("includesAll"), NULL_DESIRED_HINT);
        }

        final String allFound = "All desired elements in subject";
        final String someMissing = "At least one desired element missing in subject";

        return ConditionBuilder.observing((S s) -> ops.findAllIn(s, desired))
                .passesIf(found -> found.size() == desired.size())
                .name(Names.of("includesAll"))
                .expected(allFound)
                .negatedExpected(someMissing)
                .actual(context -> context.passed() ? allFound : someMissing)
                .hint(context -> "The following desired elements were not found: " + missing(desired, context.observed()))
                .explanation("All desired elements found in subject")
                .negatedHint("All desired elements found in subject")
                .negatedExplanation(context -> "The following desired elements were not found: " + missing(desired, context.observed()))
                .build();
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
            return Conditions.pass(Names.of("includesAny"), NULL_DESIRED_HINT);
        }

        final String someFound = "At least one desired element found in subject";
        final String allMissing = "All desired elements missing in subject";

        return ConditionBuilder.observing((S s) -> ops.findAllIn(s, desired))
                .passesIf(found -> !found.isEmpty())
                .name(Names.of("includesAny"))
                .expected("Any desired elements in subject")
                .negatedExpected(allMissing)
                .actual(context -> context.passed() ? someFound : allMissing)
                .hint("All of the desired elements are missing in subject")
                .explanation(context -> "At least one desired element found in subject: " + SequenceDescriber.inline(context.observed()))
                .negatedHint(context -> "At least one desired element found in subject: " + SequenceDescriber.inline(context.observed()))
                .negatedExplanation("All of the desired elements are missing in subject")
                .build();
    }

    private static <T extends @Nullable Object> String missing(final Collection<? extends @Nullable T> desired, final List<? extends @Nullable T> found) {

        final List<? extends @Nullable T> missing = desired.stream()
                .filter(d -> !found.contains(d))
                .toList();

        return SequenceDescriber.inline(missing);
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
        return includes(undesired, ops).negated(Names.of("excludes", undesired));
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
        return includesAny(undesired, ops).negated(Names.of("excludesAll"));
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
        return includesAll(undesired, ops).negated(Names.of("excludesAny"));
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

        return ConditionBuilder.observing((S s) -> ops.findFirstSatisfying(s, e -> !predicate.test(e)))
                .passesIf(Observed::isMissing)
                .name(Names.of("allSatisfy"))
                .expected(expected)
                .actual(context -> context.passed() ? expected : "At least one element does not satisfy " + CONDITION)
                .hint(context -> "The first element that does not satisfy " + CONDITION + ": " + inline(context.observed().orElse(null)))
                .explanation(expected)
                .build();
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
                .name(Names.of("anySatisfies"))
                .expected(someSatisfy)
                .negatedExpected(noneSatisfy)
                .actual(context -> context.passed() ? someSatisfy : noneSatisfy)
                .hint(noneSatisfy)
                .explanation(context -> "The first element that satisfies " + CONDITION + ": " + inline(context.observed().orElse(null)))
                .negatedHint(context -> "The first element that satisfies " + CONDITION + ": " + inline(context.observed().orElse(null)))
                .negatedExplanation(noneSatisfy)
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
        return anySatisfies(predicate, ops).negated(Names.of("noneSatisfies"));
    }
}
