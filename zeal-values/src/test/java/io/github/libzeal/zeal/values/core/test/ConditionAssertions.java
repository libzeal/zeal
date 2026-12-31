package io.github.libzeal.zeal.values.core.test;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.unary.Condition;
import org.jspecify.annotations.Nullable;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static org.junit.jupiter.api.Assertions.assertEquals;

public final class ConditionAssertions {

    private ConditionAssertions() {
    }

    public static <S> void assertPasses(
            final Condition<S> condition,
            final @Nullable S subject,
            final String name,
            final @Nullable String hint
    ) {
        assertOutcome(true, condition, subject, name, hint);
    }

    public static <S> void assertFails(
            final Condition<S> condition,
            final @Nullable S subject,
            final String name,
            final @Nullable String hint
    ) {
        assertOutcome(false, condition, subject, name, hint);
    }

    private static <S> void assertOutcome(
            final boolean expected,
            final Condition<S> condition,
            final @Nullable S subject,
            final String name,
            final @Nullable String hint
    ) {

        final Evaluation evaluation = condition.bind(subject).evaluate(defaults());

        assertEquals(expected, evaluation.isTrue());
        assertEquals(name, evaluation.name().toString());
        assertEquals(hint, evaluation.rationale().hint().map(Description::toString).orElse(null));
    }
}
