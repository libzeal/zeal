package io.github.libzeal.zeal.values.sdk.sequence;

import io.github.libzeal.zeal.logic.describe.SequenceDescriber;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder;
import io.github.libzeal.zeal.logic.unary.Observed;
import io.github.libzeal.zeal.values.sdk.StandardRationales;
import org.jspecify.annotations.Nullable;

import java.util.*;
import java.util.function.Predicate;

import static io.github.libzeal.zeal.logic.describe.ValueDescriber.abbreviate;
import static io.github.libzeal.zeal.logic.describe.ValueDescriber.stringify;
import static io.github.libzeal.zeal.values.sdk.StandardRationales.Names.withPairs;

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
                .name(StandardRationales.includes(desired))
                .expected(StandardRationales.includes(desired))
                .actual(context -> context.passed() ? StandardRationales.includes(desired) : StandardRationales.excludes(desired))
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
            return passesForNullDesired(
                    "includesAll", "All desired elements in subject",
                    "All desired elements in subject"
            );
        }

        return ConditionBuilder.observing((S s) -> ops.findAllIn(s, desired))
                .passesIf(found -> found.size() == desired.size())
                .name("includesAll")
                .expected("All desired elements in subject")
                .actual(context ->
                        context.passed() ?
                                "All desired elements in subject" :
                                "At least one desired element missing in subject"
                )
                .hint(context ->
                        context.passed() ?
                                "All desired elements found in subject" :
                                "The following desired elements were not found: " + missing(desired, context.observed())
                )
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
            return passesForNullDesired(
                    "includesAny", "Any desired elements in subject",
                    "At least one desired element found in subject"
            );
        }

        return ConditionBuilder.observing((S s) -> ops.findAllIn(s, desired))
                .passesIf(found -> !found.isEmpty())
                .name("includesAny")
                .expected("Any desired elements in subject")
                .actual(context ->
                        context.passed() ?
                                "At least one desired element found in subject" :
                                "All desired elements missing in subject"
                )
                .hint(context ->
                        context.passed() ?
                                "At least one desired element found in subject: " + SequenceDescriber.abbreviate(context.observed()) :
                                "All of the desired elements are missing in subject"
                )
                .build();
    }

    private static <S> Condition<S> passesForNullDesired(
            final String name, final String expected,
            final String actual
    ) {
        return ConditionBuilder.of((S s) -> true)
                .nullable()
                .name(name)
                .expected(expected)
                .actual(actual)
                .hint(NULL_DESIRED_HINT)
                .build();
    }

    private static <T extends @Nullable Object> String missing(final Collection<? extends @Nullable T> desired, final List<? extends @Nullable T> found) {

        final List<? extends @Nullable T> missing = desired.stream()
                .filter(d -> !found.contains(d))
                .toList();

        return SequenceDescriber.abbreviate(missing);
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
        return ConditionBuilder.of((S s) -> !ops.includes(s, undesired))
                .name(StandardRationales.excludes(undesired))
                .expected(StandardRationales.excludes(undesired))
                .actual(context -> context.passed() ? StandardRationales.excludes(undesired) : StandardRationales.includes(undesired))
                .build();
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

        if (undesired == null) {
            return passesForNullDesired(
                    "excludesAll", "All desired elements missing in subject",
                    "All desired elements missing in subject"
            );
        }

        return ConditionBuilder.observing((S s) -> ops.findAllIn(s, undesired))
                .passesIf(List::isEmpty)
                .name("excludesAll")
                .expected("All desired elements missing in subject")
                .actual(context ->
                        context.passed() ?
                                "All desired elements missing in subject" :
                                "At least one desired element found in subject"
                )
                .hint(context ->
                        context.passed() ?
                                "All of the desired elements are missing in subject" :
                                "At least one desired element found in subject: " + SequenceDescriber.abbreviate(context.observed())
                )
                .build();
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

        if (undesired == null) {
            return passesForNullDesired(
                    "excludesAny", "At least one desired element missing in subject",
                    "At least one desired element missing in subject"
            );
        }

        return ConditionBuilder.observing((S s) -> ops.findAllIn(s, undesired))
                .passesIf(found -> found.size() < undesired.size())
                .name("excludesAny")
                .expected("At least one desired element missing in subject")
                .actual(context ->
                        context.passed() ?
                                "At least one desired element missing in subject" :
                                "All desired elements found in subject"
                )
                .hint(context ->
                        context.passed() ?
                                "The following desired elements were found: " + SequenceDescriber.abbreviate(context.observed()) :
                                "All desired elements found in subject"
                )
                .build();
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

        final String desiredAsString = stringify(desired);

        return ConditionBuilder.observing((S s) -> ops.occurrences(s, desired))
                .passesIf(count -> count == times)
                .name(withPairs("includesExactly", "desired", desiredAsString, "times", times))
                .expected("found '" + desiredAsString + "' " + times + " " + timesSuffix(times))
                .actual(context ->
                        "found '" + desiredAsString + "' " + context.observed() + " " + timesSuffix(context.observed())
                )
                .hint(context ->
                        context.observed() == 0 ?
                                "Desired value not found in subject" :
                                "Desired value was found, but " + context.observed() + " " + timesSuffix(context.observed())
                )
                .build();
    }

    private static String timesSuffix(final long times) {
        return times == 1 ? "time" : "times";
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

        final String desiredAsString = stringify(desired);

        return ConditionBuilder.observing((S s) -> ops.occurrences(s, desired))
                .passesIf(count -> count > times)
                .name(withPairs("includesMoreThan", "desired", desiredAsString, "times", times))
                .expected("found '" + desiredAsString + "' more than " + times + " " + timesSuffix(times))
                .actual(context ->
                        "found '" + desiredAsString + "' " + context.observed() + " " + timesSuffix(context.observed())
                )
                .hint(context ->
                        context.observed() == 0 ?
                                "Desired value not found in subject" :
                                "Desired value was found, but " + context.observed() + " " + timesSuffix(context.observed())
                )
                .build();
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

        final String desiredAsString = stringify(desired);

        return ConditionBuilder.observing((S s) -> ops.occurrences(s, desired))
                .passesIf(count -> count >= times)
                .name(withPairs("includesMoreThanOrEqualTo", "desired", desiredAsString, "times", times))
                .expected("found '" + desiredAsString + "' more than or equal to " + times + " " + timesSuffix(times))
                .actual(context ->
                        "found '" + desiredAsString + "' " + context.observed() + " " + timesSuffix(context.observed())
                )
                .hint(context ->
                        context.observed() == 0 ?
                                "Desired value not found in subject" :
                                "Desired value was found, but " + context.observed() + " " + timesSuffix(context.observed())
                )
                .build();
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

        final String desiredAsString = stringify(desired);

        return ConditionBuilder.observing((S s) -> ops.occurrences(s, desired))
                .passesIf(count -> count < times)
                .name(withPairs("includesLessThan", "desired", desiredAsString, "times", times))
                .expected("found '" + desiredAsString + "' less than " + times + " " + timesSuffix(times))
                .actual(context ->
                        "found '" + desiredAsString + "' " + context.observed() + " " + timesSuffix(context.observed())
                )
                .hint(context ->
                        context.observed() == 0 ?
                                "Desired value not found in subject" :
                                "Desired value was found, but " + context.observed() + " " + timesSuffix(context.observed())
                )
                .build();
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

        final String desiredAsString = stringify(desired);

        return ConditionBuilder.observing((S s) -> ops.occurrences(s, desired))
                .passesIf(count -> count <= times)
                .name(withPairs("includesLessThanOrEqualTo", "desired", desiredAsString, "times", times))
                .expected("found '" + desiredAsString + "' less than or equal to " + times + " " + timesSuffix(times))
                .actual(context ->
                        "found '" + desiredAsString + "' " + context.observed() + " " + timesSuffix(context.observed())
                )
                .hint(context ->
                        context.observed() == 0 ?
                                "Desired value not found in subject" :
                                "Desired value was found, but " + context.observed() + " " + timesSuffix(context.observed())
                )
                .build();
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
                .name("allSatisfy")
                .expected(expected)
                .actual(context -> context.ifPassedOrElse(
                        expected,
                        "At least one element does not satisfy " + CONDITION
                ))
                .hint(context -> context.observed().ifPresentOrElseGet(
                        e -> "The first element that does not satisfy " + CONDITION + ": " + abbreviate(e),
                        () -> expected
                ))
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

        final String expected = "At least one element satisfies " + CONDITION;

        return ConditionBuilder.observing((S s) -> ops.findFirstSatisfying(s, predicate))
                .passesIf(Observed::isPresent)
                .name("anySatisfies")
                .expected(expected)
                .actual(context -> context.ifPassedOrElse(
                        expected,
                        "No elements satisfy " + CONDITION
                ))
                .hint(context -> context.observed().ifPresentOrElseGet(
                        e -> "The first element that satisfies " + CONDITION + ": " + abbreviate(e),
                        () -> "No elements satisfy " + CONDITION
                ))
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

        Objects.requireNonNull(predicate);

        final String expected = "No elements satisfy " + CONDITION;

        return ConditionBuilder.observing((S s) -> ops.findFirstSatisfying(s, predicate))
                .passesIf(Observed::isMissing)
                .name("noneSatisfies")
                .expected(expected)
                .actual(context -> context.ifPassedOrElse(
                        expected,
                        "At least one element satisfies " + CONDITION
                ))
                .hint(context -> context.observed().ifPresentOrElseGet(
                        e -> "The first element that satisfies " + CONDITION + ": " + abbreviate(e),
                        () -> expected
                ))
                .build();
    }
}
