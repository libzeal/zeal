package io.github.libzeal.zeal.values.sdk;

import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder;
import io.github.libzeal.zeal.logic.unary.Statement;
import org.jspecify.annotations.Nullable;

import java.util.Collections;
import java.util.function.Function;

/**
 * A set of common conditions for ordered sequences. These condition are used by
 * the supported first-party ordered sequence values and is also intended for
 * use by third-party ordered sequence values.
 *
 * @author Justin Albano
 */
public final class OrderedSequenceConditions {

    private static final String NOT_FOUND = "not found";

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
                .name(ConditionName.of("lastIndexOfIs", desired, index))
                .expectedValue(index)
                .actualValue(context -> context.observed() == -1 ? NOT_FOUND : context.observed())
                .hint(context -> lastFoundAt(context.observed()))
                .explanation(context -> lastFoundAt(context.observed()))
                .build();
    }

    private static Statement lastFoundAt(final int index) {
        return index == -1 ?
                Statement.of("Desired element not found in subject") :
                Statement.of("Desired element last found at index ").value(index);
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
        return lastIndexOfIs(desired, index, ops).negated(ConditionName.of("lastIndexOfIsNot", desired, index));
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
                .name(ConditionName.of("hasAtIndex", desired, index))
                .expectedValue(desired)
                .actualValue(context -> context.observed().orElse(outOfBounds))
                .hint(context -> context.observed().isPresent() ?
                        Statement.of("Index ")
                                .value(index)
                                .literal(" is within bounds, but the desired element was not found there") :
                        Statement.of(outOfBounds)
                )
                .explanation(Statement.of("Desired element found at index ").value(index))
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
        return hasAtIndex(desired, index, ops).negated(ConditionName.of("doesNotHaveAtIndex", desired, index));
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
        return startsWith(desired, ops).negated(ConditionName.of("doesNotStartWith", desired));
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
        return endsWith(desired, ops).negated(ConditionName.of("doesNotEndWith", desired));
    }

    private static <T extends @Nullable Object, S> Condition<S> boundaryElement(
            final String method,
            final String position,
            final @Nullable T desired,
            final Function<S, Observed<T>> find
    ) {

        final String empty = "Subject is empty";

        return ConditionBuilder.observing(find)
                .passesIf(found -> found.matches(desired))
                .name(ConditionName.of(method, desired))
                .expectedValue(desired)
                .actualValue(context -> context.observed().orElse(empty))
                .hint(context -> context.observed().isPresent() ?
                        Statement.of("Subject has at least one element, but the " + position + " element is not '")
                                .value(desired)
                                .literal("'") :
                        Statement.of(empty)
                )
                .explanation(context -> Statement.of("The " + position + " element is '")
                        .value(desired)
                        .literal("'"))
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
        return inclusion(desired, ops)
                .hint(context -> LookAlikeHint.of(Collections.singletonList(desired), context.subject(), ops)
                        .orElseGet(() -> notIncluded(desired)))
                .build();
    }

    private static <T extends @Nullable Object, S> ConditionBuilder<S, Integer> inclusion(
            final @Nullable T desired,
            final OrderedSequenceOperations<T, S> ops
    ) {

        final ConditionName name = ConditionName.of("includes", desired);
        final Statement includes = Statement.of(name);
        final Statement excludes = Statement.of(ConditionName.of("excludes", desired));

        return ConditionBuilder.observing((S s) -> ops.indexOf(s, desired))
                .passesIf(index -> index > -1)
                .name(name)
                .expected(includes)
                .negatedExpected(excludes)
                .actual(context -> context.passed() ? includes : excludes)
                .hint(notIncluded(desired))
                .explanation(context -> Statement.of("'").value(desired).literal("' found at index ").value(context.observed()));
    }

    private static Statement notIncluded(final @Nullable Object desired) {
        return Statement.of("Subject does not include '").value(desired).literal("'");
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
        return inclusion(undesired, ops)
                .build()
                .negated(ConditionName.of("excludes", undesired));
    }
}
