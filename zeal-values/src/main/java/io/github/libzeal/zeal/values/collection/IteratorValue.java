package io.github.libzeal.zeal.values.collection;

import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder;
import io.github.libzeal.zeal.logic.unary.Statement;
import io.github.libzeal.zeal.values.ObjectValue;
import org.jspecify.annotations.Nullable;

import java.util.Iterator;

/**
 * A value used to evaluate {@link Iterator}s.
 *
 * @param <T>
 *         The type of the elements in the {@link Iterator}.
 *
 * @author Justin Albano
 */
public final class IteratorValue<T extends @Nullable Object> extends ObjectValue<Iterator<T>, IteratorValue<T>> {

    // These conditions have no arguments, so every value shares them
    private static final Condition<Iterator<?>> HAS_NEXT = ConditionBuilder.observing((Iterator<?> i) -> i.hasNext())
            .passesIf(hasNext -> hasNext)
            .name(ConditionName.of("hasNext"))
            .expected("hasNext")
            .actual(context -> Statement.of(context.passed() ? "hasNext" : "not[hasNext]"))
            .build();
    private static final Condition<Iterator<?>> DOES_NOT_HAVE_NEXT = HAS_NEXT.negated(ConditionName.of("doesNotHaveNext"));

    /**
     * Creates a new iterator value.
     *
     * @param subject
     *         The desired subject.
     */
    public IteratorValue(final @Nullable Iterator<T> subject) {
        super(subject, "Iterator value");
    }

    /**
     * Checks if the iterator has a next element (equivalent to
     * {@link Iterator#hasNext()}.
     *
     * @return This value (fluent interface).
     */
    public IteratorValue<T> hasNext() {
        return append(HAS_NEXT);
    }

    /**
     * Checks if the iterator does not have a next element (equivalent to not
     * {@link Iterator#hasNext()}).
     *
     * @return This value (fluent interface).
     */
    public IteratorValue<T> doesNotHaveNext() {
        return append(DOES_NOT_HAVE_NEXT);
    }
}
