package io.github.libzeal.zeal.values.sdk.sequence;

import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder;
import io.github.libzeal.zeal.logic.unary.Names;
import io.github.libzeal.zeal.logic.unary.Observed;
import org.jspecify.annotations.Nullable;

import java.util.function.Function;

import static io.github.libzeal.zeal.logic.describe.ValueDescriber.inline;
import static io.github.libzeal.zeal.logic.describe.ValueDescriber.quote;

/**
 * A set of common conditions for ordered sequences. These condition are used by
 * the supported first-party ordered sequence values and is also intended for
 * use by third-party ordered sequence values.
 *
 * @author Justin Albano
 */
public final class OrderedSequenceConditions {

    private OrderedSequenceConditions() {
    }

    /**
     * Creates a condition that checks if the last index of the supplied desired
     * element is the supplied index.
     *
     * @param desired
     *         The desired element.
     * @param index
     *         The desired last index of the desired element.
     * @param ops
     *         The ordered sequence operations to use.
     * @param <T>
     *         The type of the elements in the sequence.
     * @param <S>
     *         The type of the sequence.
     *
     * @return A condition that checks if the last index of the supplied desired
     * element is the supplied index.
     */
    public static <T extends @Nullable Object, S> Condition<S> lastIndexOfIs(final @Nullable T desired, final int index, final OrderedSequenceOperations<T, S> ops) {
        return ConditionBuilder.observing((S s) -> ops.lastIndexOf(s, desired))
                .passesIf(lastIndex -> lastIndex == index)
                .name(Names.of("lastIndexOfIs", desired, index))
                .expectedValue(index)
                .build();
    }

    /**
     * Creates a condition that checks if the last index of the supplied desired
     * element is not the supplied index.
     *
     * @param desired
     *         The desired element.
     * @param index
     *         The last index that the desired element should not be.
     * @param ops
     *         The ordered sequence operations to use.
     * @param <T>
     *         The type of the elements in the sequence.
     * @param <S>
     *         The type of the sequence.
     *
     * @return A condition that checks if the last index of the supplied desired
     * element is not the supplied index.
     */
    public static <T extends @Nullable Object, S> Condition<S> lastIndexOfIsNot(final @Nullable T desired, final int index, final OrderedSequenceOperations<T, S> ops) {
        return lastIndexOfIs(desired, index, ops).negated(Names.of("lastIndexOfIsNot", desired, index));
    }

    /**
     * Creates a condition that checks if the index of the supplied desired
     * element is the supplied index.
     *
     * @param desired
     *         The desired element.
     * @param index
     *         The desired index of the desired element.
     * @param ops
     *         The ordered sequence operations to use.
     * @param <T>
     *         The type of the elements in the sequence.
     * @param <S>
     *         The type of the sequence.
     *
     * @return A condition that checks if the index of the supplied desired
     * element is the supplied index.
     */
    public static <T extends @Nullable Object, S> Condition<S> hasAtIndex(final @Nullable T desired, final int index, final OrderedSequenceOperations<T, S> ops) {

        final String outOfBounds = "Index " + index + " is out of bounds";

        return ConditionBuilder.observing((S s) -> ops.atIndex(s, index, desired))
                .passesIf(found -> found.matches(desired))
                .name(Names.of("hasAtIndex", desired, index))
                .expectedValue(desired)
                .actualValue(context -> context.observed().orElse(outOfBounds))
                .hint(context -> context.observed().isPresentOrElse(
                        "Index " + index + " is within bounds, but the desired element was not found there",
                        outOfBounds
                ))
                .explanation("Desired element found at index " + index)
                .negatedHint("Undesired element found at index " + index)
                .build();
    }

    /**
     * Creates a condition that checks if the index of the supplied desired
     * element is not the supplied index.
     *
     * @param desired
     *         The desired element.
     * @param index
     *         The index that the desired element should not be.
     * @param ops
     *         The ordered sequence operations to use.
     * @param <T>
     *         The type of the elements in the sequence.
     * @param <S>
     *         The type of the sequence.
     *
     * @return A condition that checks if the index of the supplied desired
     * element is not the supplied index.
     */
    public static <T extends @Nullable Object, S> Condition<S> doesNotHaveAtIndex(final @Nullable T desired, final int index, final OrderedSequenceOperations<T, S> ops) {
        return hasAtIndex(desired, index, ops).negated(Names.of("doesNotHaveAtIndex", desired, index));
    }

    /**
     * Creates a condition that checks if a sequence starts with the supplied
     * desired element.
     *
     * @param desired
     *         The desired element.
     * @param ops
     *         The ordered sequence operations to use.
     * @param <T>
     *         The type of the elements in the sequence.
     * @param <S>
     *         The type of the sequence.
     *
     * @return A condition that checks if a sequence starts with the supplied
     * desired element.
     */
    public static <T extends @Nullable Object, S> Condition<S> startsWith(final @Nullable T desired, final OrderedSequenceOperations<T, S> ops) {
        return boundaryElement("startsWith", "first", desired, s -> ops.firstElement(s, desired));
    }

    /**
     * Creates a condition that checks if a sequence does not start with the
     * supplied desired element.
     *
     * @param desired
     *         The desired element.
     * @param ops
     *         The ordered sequence operations to use.
     * @param <T>
     *         The type of the elements in the sequence.
     * @param <S>
     *         The type of the sequence.
     *
     * @return A condition that checks if a sequence does not start with the
     * supplied desired element.
     */
    public static <T extends @Nullable Object, S> Condition<S> doesNotStartWith(final @Nullable T desired, final OrderedSequenceOperations<T, S> ops) {
        return startsWith(desired, ops).negated(Names.of("doesNotStartWith", desired));
    }

    /**
     * Creates a condition that checks if a sequence ends with the supplied
     * desired element.
     *
     * @param desired
     *         The desired element.
     * @param ops
     *         The ordered sequence operations to use.
     * @param <T>
     *         The type of the elements in the sequence.
     * @param <S>
     *         The type of the sequence.
     *
     * @return A condition that checks if a sequence ends with the supplied
     * desired element.
     */
    public static <T extends @Nullable Object, S> Condition<S> endsWith(final @Nullable T desired, final OrderedSequenceOperations<T, S> ops) {
        return boundaryElement("endsWith", "last", desired, s -> ops.lastElement(s, desired));
    }

    /**
     * Creates a condition that checks if a sequence does not end with the
     * supplied desired element.
     *
     * @param desired
     *         The desired element.
     * @param ops
     *         The ordered sequence operations to use.
     * @param <T>
     *         The type of the elements in the sequence.
     * @param <S>
     *         The type of the sequence.
     *
     * @return A condition that checks if a sequence does not end with the
     * supplied desired element.
     */
    public static <T extends @Nullable Object, S> Condition<S> doesNotEndWith(final @Nullable T desired, final OrderedSequenceOperations<T, S> ops) {
        return endsWith(desired, ops).negated(Names.of("doesNotEndWith", desired));
    }

    private static <T extends @Nullable Object, S> Condition<S> boundaryElement(
            final String method,
            final String position,
            final @Nullable T desired,
            final Function<S, Observed<T>> find
    ) {

        final String isDesired = "The " + position + " element is " + inline(desired);
        final String isNotDesired = "The " + position + " element is not " + inline(desired);
        final String notDesired = "Value has at least one element, but the " + position + " element is not "
                + inline(desired);
        final String empty = "Value is empty";

        return ConditionBuilder.observing(find)
                .passesIf(found -> found.matches(desired))
                .name(Names.of(method, desired))
                .expectedValue(desired)
                .actualValue(context -> context.observed().orElse(empty))
                .hint(context -> context.observed().isPresentOrElse(notDesired, empty))
                .explanation(isDesired)
                .negatedHint(isDesired)
                .negatedExplanation(context -> context.observed().isPresentOrElse(isNotDesired, empty))
                .build();
    }

    /**
     * Creates a condition that checks if a sequence includes the supplied
     * desired element.
     *
     * @param desired
     *         The desired element.
     * @param ops
     *         The ordered sequence operations to use.
     * @param <T>
     *         The type of the elements in the sequence.
     * @param <S>
     *         The type of the sequence.
     *
     * @return A condition that checks if a sequence includes the supplied
     * desired element.
     */
    public static <T extends @Nullable Object, S> Condition<S> includes(final @Nullable T desired, final OrderedSequenceOperations<T, S> ops) {

        final String excluded = "Value does not include " + quote(desired);

        return ConditionBuilder.observing((S s) -> ops.indexOf(s, desired))
                .passesIf(index -> index > -1)
                .name(Names.of("includes", desired))
                .expected(Names.of("includes", desired))
                .negatedExpected(Names.of("excludes", desired))
                .actual(context -> Names.of(context.passed() ? "includes" : "excludes", desired))
                .hint(excluded)
                .explanation(context -> quote(desired) + " found at index " + context.observed())
                .negatedHint(context -> quote(desired) + " found at index " + context.observed())
                .negatedExplanation(excluded)
                .build();
    }

    /**
     * Creates a condition that checks if a sequence excludes the supplied
     * undesired element.
     *
     * @param undesired
     *         The undesired element.
     * @param ops
     *         The ordered sequence operations to use.
     * @param <T>
     *         The type of the elements in the sequence.
     * @param <S>
     *         The type of the sequence.
     *
     * @return A condition that checks if a sequence excludes the supplied
     * undesired element.
     */
    public static <T extends @Nullable Object, S> Condition<S> excludes(final @Nullable T undesired, final OrderedSequenceOperations<T, S> ops) {
        return includes(undesired, ops).negated(Names.of("excludes", undesired));
    }
}
