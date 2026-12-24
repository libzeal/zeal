package io.github.libzeal.zeal.values.collection;

import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import io.github.libzeal.zeal.logic.describe.Names;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.values.sdk.BaseValue;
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
public final class IteratorValue<T extends @Nullable Object> extends BaseValue<Iterator<T>, IteratorValue<T>> {

    private static final String HAS_NEXT = "hasNext";
    private static final String NOT_HAS_NEXT = "not[hasNext]";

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
        return append(hasNextCondition());
    }

    /**
     * Checks if the iterator does not have a next element (equivalent to not
     * {@link Iterator#hasNext()}).
     *
     * @return This value (fluent interface).
     */
    public IteratorValue<T> doesNotHaveNext() {
        return append(hasNextCondition().negated(Names.of("doesNotHaveNext")));
    }

    private Condition<Iterator<T>> hasNextCondition() {
        return observing(Iterator::hasNext)
                .passesIf(hasNext -> hasNext)
                .name(Names.of("hasNext"))
                .expected(HAS_NEXT)
                .actual(context -> Phrase.of(context.passed() ? HAS_NEXT : NOT_HAS_NEXT))
                .build();
    }
}
