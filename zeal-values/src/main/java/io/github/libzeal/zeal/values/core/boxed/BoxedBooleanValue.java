package io.github.libzeal.zeal.values.core.boxed;

import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder;
import io.github.libzeal.zeal.values.ObjectValue;
import org.jspecify.annotations.Nullable;

/**
 * A value used to evaluate {@link Boolean}s.
 *
 * @author Justin Albano
 */
public final class BoxedBooleanValue extends ObjectValue<Boolean, BoxedBooleanValue> {

    // These conditions have no arguments, so every value shares them
    private static final Condition<Boolean> IS_TRUE = ConditionBuilder.<Boolean>of(Boolean::booleanValue)
            .name(ConditionName.of("isTrue"))
            .expectedValue(true)
            .build();
    private static final Condition<Boolean> IS_FALSE = ConditionBuilder.<Boolean>of(b -> !b)
            .name(ConditionName.of("isFalse"))
            .expectedValue(false)
            .build();

    /**
     * Creates a new Boolean expression.
     *
     * @param subject
     *         The desired subject.
     */
    public BoxedBooleanValue(final @Nullable Boolean subject) {
        super(subject, "Boolean value");
    }

    /**
     * Creates a new Boolean value.
     *
     * @return This value (fluent interface).
     */
    public BoxedBooleanValue isTrue() {
        return append(IS_TRUE);
    }

    /**
     * Checks if the subject is false.
     *
     * @return This value (fluent interface).
     */
    public BoxedBooleanValue isFalse() {
        return append(IS_FALSE);
    }
}
