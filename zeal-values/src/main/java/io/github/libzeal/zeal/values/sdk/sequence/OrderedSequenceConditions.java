package io.github.libzeal.zeal.values.sdk.sequence;

import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import io.github.libzeal.zeal.logic.describe.Names;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder;
import io.github.libzeal.zeal.logic.unary.Statement;
import io.github.libzeal.zeal.values.sdk.Observed;
import org.jspecify.annotations.Nullable;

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
                .name(Names.of("lastIndexOfIs", desired, index))
                .expectedValue(index)
                .actualValue(context -> context.observed() == -1 ? NOT_FOUND : context.observed())
                .hint(context -> context.observed() == -1 ?
                        Statement.of("Desired element not found in subject") :
                        Statement.of("Desired element last found at index ").value(context.observed()))
                .explanation(Statement.of("Desired element last found at index ").value(index))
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

        final String empty = "Subject is empty";

        return ConditionBuilder.observing(find)
                .passesIf(found -> found.matches(desired))
                .name(Names.of(method, desired))
                .expectedValue(desired)
                .actualValue(context -> context.observed().orElse(empty))
                .hint(context -> context.observed().isPresent() ?
                        Statement.of("Subject has at least one element, but the " + position + " element is not ")
                                .value(desired) :
                        Statement.of(empty)
                )
                .explanation(context -> Statement.of("The " + position + " element is ").value(desired))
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

        final Phrase name = Names.of("includes", desired);
        final Statement includes = Statement.of(name);
        final Statement excludes = Statement.of(Names.of("excludes", desired));

        return ConditionBuilder.observing((S s) -> ops.indexOf(s, desired))
                .passesIf(index -> index > -1)
                .name(name)
                .expected(includes)
                .negatedExpected(excludes)
                .actual(context -> context.passed() ? includes : excludes)
                .hint(context -> Statement.of("Subject does not include '").value(desired).literal("'"))
                .explanation(context -> Statement.of("'").value(desired).literal("' found at index ").value(context.observed()))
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
