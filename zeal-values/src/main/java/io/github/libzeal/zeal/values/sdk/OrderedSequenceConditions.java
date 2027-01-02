package io.github.libzeal.zeal.values.sdk;

import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder.Context;
import io.github.libzeal.zeal.logic.unary.Conditions;
import io.github.libzeal.zeal.logic.unary.Statement;
import org.jspecify.annotations.Nullable;

import java.util.*;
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
    private static final String NULL_COMPARATOR = "Cannot compare using a (null) comparator";
    private static final String NULL_DESIRED_HINT = "Desired elements is (null), which passes by default";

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
                        .orElseGet(() -> SequenceConditions.notIncluded(desired)))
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
                .hint(SequenceConditions.notIncluded(desired))
                .explanation(context -> Statement.of("'").value(desired).literal("' found at index ").value(context.observed()));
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

    /**
     * Creates a condition that checks if the supplied element first occurs at
     * the supplied index. The index of an element that does not occur is
     * {@code -1}.
     *
     * @param desired
     *         The element to find.
     * @param index
     *         The desired first index.
     * @param ops
     *         The operations used to read the sequence.
     * @param <T>
     *         The type of the elements in the sequence.
     * @param <S>
     *         The type of the sequence.
     *
     * @return The condition.
     */
    public static <T extends @Nullable Object, S> Condition<S> firstIndexOfIs(
            final @Nullable T desired,
            final int index,
            final OrderedSequenceOperations<T, S> ops
    ) {
        return ConditionBuilder.observing((S s) -> ops.indexOf(s, desired))
                .passesIf(firstIndex -> firstIndex == index)
                .name(ConditionName.of("firstIndexOfIs", desired, index))
                .expectedValue(index)
                .actualValue(context -> context.observed() == -1 ? NOT_FOUND : context.observed())
                .hint(context -> firstFoundAt(context.observed()))
                .explanation(context -> firstFoundAt(context.observed()))
                .build();
    }

    private static Statement firstFoundAt(final int index) {
        return index == -1 ?
                Statement.of("Desired element not found in subject") :
                Statement.of("Desired element first found at index ").value(index);
    }

    /**
     * Creates a condition that checks if the supplied element's first
     * occurrence is not at the supplied index. The index of an element that
     * does not occur is {@code -1}.
     *
     * @param undesired
     *         The element to find.
     * @param index
     *         The undesired first index.
     * @param ops
     *         The operations used to read the sequence.
     * @param <T>
     *         The type of the elements in the sequence.
     * @param <S>
     *         The type of the sequence.
     *
     * @return The condition.
     */
    public static <T extends @Nullable Object, S> Condition<S> firstIndexOfIsNot(
            final @Nullable T undesired,
            final int index,
            final OrderedSequenceOperations<T, S> ops
    ) {
        return firstIndexOfIs(undesired, index, ops)
                .negated(ConditionName.of("firstIndexOfIsNot", undesired, index));
    }

    /**
     * Creates a condition that checks if the elements of the value are sorted
     * by the supplied comparator. Elements that are equal according to the
     * comparator can be in any order. If the value is empty or has one element,
     * the condition passes.
     *
     * @param comparator
     *         The comparator used to order the elements. The condition fails if
     *         this comparator is {@code null}.
     * @param ops
     *         The operations used to read the sequence.
     * @param <T>
     *         The type of the elements in the sequence.
     * @param <S>
     *         The type of the sequence.
     *
     * @return The condition.
     */
    public static <T extends @Nullable Object, S> Condition<S> isSortedBy(
            final @Nullable Comparator<? super T> comparator,
            final OrderedSequenceOperations<T, S> ops
    ) {

        final ConditionName name = ConditionName.of("isSortedBy");

        if (comparator == null) {
            return Conditions.fail(name, NULL_COMPARATOR);
        }

        return ConditionBuilder.observing((S s) -> firstOutOfOrder(SequenceConditions.elementsOf(s, ops), comparator))
                .passesIf(Optional::isEmpty)
                .name(name)
                .expected("sorted")
                .negatedExpected("not sorted")
                .actualValue(Context::subject)
                .hint(context -> context.observed().orElseGet(Statement::empty))
                .explanation("All elements are in order (using comparator)")
                .build();
    }

    private static <T extends @Nullable Object> Optional<Statement> firstOutOfOrder(
            final List<T> elements,
            final Comparator<? super T> comparator
    ) {

        for (int i = 0; i + 1 < elements.size(); i++) {

            final T current = elements.get(i);
            final T next = elements.get(i + 1);

            if (comparator.compare(current, next) > 0) {
                return Optional.of(
                        Statement.of("Element '")
                                .value(current)
                                .literal("' at index ")
                                .value(i)
                                .literal(" belongs after element '")
                                .value(next)
                                .literal("' at index ")
                                .value(i + 1)
                                .literal(" (using comparator)")
                );
            }
        }

        return Optional.empty();
    }

    /**
     * Creates a condition that checks if at least one element of the value is
     * out of order according to the supplied comparator. If the value is empty
     * or has one element, the condition fails.
     *
     * @param comparator
     *         The comparator used to order the elements. The condition fails if
     *         this comparator is {@code null}.
     * @param ops
     *         The operations used to read the sequence.
     * @param <T>
     *         The type of the elements in the sequence.
     * @param <S>
     *         The type of the sequence.
     *
     * @return The condition.
     */
    public static <T extends @Nullable Object, S> Condition<S> isNotSortedBy(
            final @Nullable Comparator<? super T> comparator,
            final OrderedSequenceOperations<T, S> ops
    ) {

        final ConditionName name = ConditionName.of("isNotSortedBy");

        return comparator == null ?
                Conditions.fail(name, NULL_COMPARATOR) :
                isSortedBy(comparator, ops).negated(name);
    }

    /**
     * Creates a condition that checks if the value includes all of the supplied
     * elements in the same order. Other elements can be between them. If no
     * elements are supplied, the condition passes.
     * <p>
     * For example, {@code [Frodo, Sam, Merry]} includes {@code Frodo} and
     * {@code Merry} in order, but does not include {@code Merry} and
     * {@code Frodo} in order. An element that is supplied twice must also occur
     * twice in the value.
     *
     * @param desired
     *         The desired elements. The condition passes if this collection is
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
    public static <T extends @Nullable Object, S> Condition<S> includesInOrder(
            final @Nullable Collection<? extends @Nullable T> desired,
            final OrderedSequenceOperations<T, S> ops
    ) {
        return elements(
                "includesInOrder",
                Statement.of("includes ").value(desired).literal(" in order"),
                Statement.of("does not include ").value(desired).literal(" in order"),
                desired,
                ops,
                OrderedSequenceConditions::firstNotInOrder
        );
    }

    private static <T extends @Nullable Object, S> Condition<S> elements(
            final String method,
            final Statement includes,
            final Statement excludes,
            final @Nullable Collection<? extends @Nullable T> desired,
            final OrderedSequenceOperations<T, S> ops,
            final FindProblem findProblem
    ) {

        final ConditionName name = ConditionName.of(method);

        if (desired == null) {
            return Conditions.pass(name, NULL_DESIRED_HINT);
        }

        return ConditionBuilder.observing((S s) -> findProblem.in(SequenceConditions.elementsOf(s, ops), desired))
                .passesIf(Optional::isEmpty)
                .name(name)
                .expected(includes)
                .negatedExpected(excludes)
                .actualValue(Context::subject)
                .hint(context -> context.observed().orElseGet(Statement::empty))
                .explanation(Statement.of("Subject ").append(includes))
                .build();
    }

    @FunctionalInterface
    private interface FindProblem {

        Optional<Statement> in(
                List<? extends @Nullable Object> elements,
                Collection<? extends @Nullable Object> desired
        );
    }

    private static Optional<Statement> firstNotInOrder(
            final List<? extends @Nullable Object> elements,
            final Collection<? extends @Nullable Object> desired
    ) {

        int next = 0;
        Statement after = Statement.empty();

        for (final @Nullable Object element : desired) {

            final int offset = elements.subList(next, elements.size()).indexOf(element);

            if (offset == -1) {
                return Optional.of(Statement.of("'").value(element).literal("' not found").append(after));
            }

            after = Statement.of(" after '").value(element).literal("' at index ").value(next + offset);
            next += offset + 1;
        }

        return Optional.empty();
    }

    /**
     * Creates a condition that checks if the value does not include all of the
     * supplied elements in the same order. This condition passes if an element
     * is missing or is in another order. If no elements are supplied, the
     * condition fails.
     *
     * @param undesired
     *         The undesired elements. The condition passes if this collection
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
    public static <T extends @Nullable Object, S> Condition<S> doesNotIncludeInOrder(
            final @Nullable Collection<? extends @Nullable T> undesired,
            final OrderedSequenceOperations<T, S> ops
    ) {
        return negated("doesNotIncludeInOrder", undesired, includesInOrder(undesired, ops));
    }

    private static <S> Condition<S> negated(
            final String method,
            final @Nullable Collection<?> undesired,
            final Condition<S> condition
    ) {

        final ConditionName name = ConditionName.of(method);

        // The negation also passes by default, as it does when excluding (null)
        // elements
        return undesired == null ? Conditions.pass(name, NULL_DESIRED_HINT) : condition.negated(name);
    }

    /**
     * Creates a condition that checks if the first elements of the value are
     * the supplied elements, in the same order. For example,
     * {@code [Frodo, Sam, Merry]} starts with all of {@code [Frodo, Sam]}. If
     * no elements are supplied, the condition passes.
     *
     * @param desired
     *         The desired first elements. The condition passes if this
     *         collection is {@code null}.
     * @param ops
     *         The operations used to read the sequence.
     * @param <T>
     *         The type of the elements in the sequence.
     * @param <S>
     *         The type of the sequence.
     *
     * @return The condition.
     */
    public static <T extends @Nullable Object, S> Condition<S> startsWithAll(
            final @Nullable Collection<? extends @Nullable T> desired,
            final OrderedSequenceOperations<T, S> ops
    ) {
        return elements(
                "startsWithAll",
                Statement.of("starts with ").value(desired),
                Statement.of("does not start with ").value(desired),
                desired,
                ops,
                (elements, expected) -> firstDifference(elements, expected, 0)
        );
    }

    private static Optional<Statement> firstDifference(
            final List<? extends @Nullable Object> elements,
            final Collection<? extends @Nullable Object> desired,
            final int start
    ) {

        if (elements.size() < desired.size()) {
            return Optional.of(
                    Statement.of("Size ")
                            .value(elements.size())
                            .literal(" is less than the number of desired elements, ")
                            .value(desired.size())
            );
        }

        int index = start;

        for (final @Nullable Object expected : desired) {

            final Object element = elements.get(index);

            if (!Objects.equals(element, expected)) {
                return Optional.of(
                        Statement.of("Element '")
                                .value(element)
                                .literal("' at index ")
                                .value(index)
                                .literal(" is not '")
                                .value(expected)
                                .literal("'")
                );
            }

            index++;
        }

        return Optional.empty();
    }

    /**
     * Creates a condition that checks if the first elements of the value are
     * not the supplied elements, in the same order. If no elements are
     * supplied, the condition fails.
     *
     * @param undesired
     *         The undesired first elements. The condition passes if this
     *         collection is {@code null}.
     * @param ops
     *         The operations used to read the sequence.
     * @param <T>
     *         The type of the elements in the sequence.
     * @param <S>
     *         The type of the sequence.
     *
     * @return The condition.
     */
    public static <T extends @Nullable Object, S> Condition<S> doesNotStartWithAll(
            final @Nullable Collection<? extends @Nullable T> undesired,
            final OrderedSequenceOperations<T, S> ops
    ) {
        return negated("doesNotStartWithAll", undesired, startsWithAll(undesired, ops));
    }

    /**
     * Creates a condition that checks if the last elements of the value are the
     * supplied elements, in the same order. For example,
     * {@code [Frodo, Sam, Merry]} ends with all of {@code [Sam, Merry]}. If no
     * elements are supplied, the condition passes.
     *
     * @param desired
     *         The desired last elements. The condition passes if this
     *         collection is {@code null}.
     * @param ops
     *         The operations used to read the sequence.
     * @param <T>
     *         The type of the elements in the sequence.
     * @param <S>
     *         The type of the sequence.
     *
     * @return The condition.
     */
    public static <T extends @Nullable Object, S> Condition<S> endsWithAll(
            final @Nullable Collection<? extends @Nullable T> desired,
            final OrderedSequenceOperations<T, S> ops
    ) {
        return elements(
                "endsWithAll",
                Statement.of("ends with ").value(desired),
                Statement.of("does not end with ").value(desired),
                desired,
                ops,
                (elements, expected) -> firstDifference(elements, expected, elements.size() - expected.size())
        );
    }

    /**
     * Creates a condition that checks if the last elements of the value are not
     * the supplied elements, in the same order. If no elements are supplied,
     * the condition fails.
     *
     * @param undesired
     *         The undesired last elements. The condition passes if this
     *         collection is {@code null}.
     * @param ops
     *         The operations used to read the sequence.
     * @param <T>
     *         The type of the elements in the sequence.
     * @param <S>
     *         The type of the sequence.
     *
     * @return The condition.
     */
    public static <T extends @Nullable Object, S> Condition<S> doesNotEndWithAll(
            final @Nullable Collection<? extends @Nullable T> undesired,
            final OrderedSequenceOperations<T, S> ops
    ) {
        return negated("doesNotEndWithAll", undesired, endsWithAll(undesired, ops));
    }
}
