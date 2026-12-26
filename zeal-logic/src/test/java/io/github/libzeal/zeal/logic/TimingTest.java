package io.github.libzeal.zeal.logic;

import io.github.libzeal.zeal.logic.config.ZealConfiguration;
import io.github.libzeal.zeal.logic.evaluation.CompoundEvaluation;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder;
import io.github.libzeal.zeal.logic.unary.Conditions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Objects;
import java.util.stream.Stream;

import static io.github.libzeal.zeal.logic.config.ZealConfiguration.defaults;
import static io.github.libzeal.zeal.logic.operator.Operators.and;
import static io.github.libzeal.zeal.logic.operator.Operators.ifThenElse;
import static io.github.libzeal.zeal.logic.operator.Operators.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TimingTest {

    private static final ZealConfiguration TIMED = defaults().withEvaluation(evaluation -> evaluation.withTimingOn());

    static Stream<Expression> expressions() {

        final Expression passing = Expressions.of("isHobbit", () -> true);
        final Condition<Object> condition = ConditionBuilder.of(Objects::nonNull).build();

        return Stream.of(
                passing,
                Expressions.tautology(),
                Expressions.contradiction(),
                condition.bind("Frodo"),
                condition.bind(null),
                Conditions.<Object>pass("pass", "always").bind("Frodo"),
                Condition.tautology().bind("Frodo"),
                Conditions.allOf(condition, condition).bind("Frodo"),
                and(passing, passing),
                not(passing),
                ifThenElse(passing, passing, passing)
        );
    }

    @ParameterizedTest
    @MethodSource("expressions")
    void givenTimingOff_whenEvaluate_thenNothingTimed(final Expression expression) {
        assertTimed(false, expression.evaluate(defaults()));
    }

    @ParameterizedTest
    @MethodSource("expressions")
    void givenTimingOn_whenEvaluate_thenEverythingTimed(final Expression expression) {
        assertTimed(true, expression.evaluate(TIMED));
    }

    @ParameterizedTest
    @MethodSource("expressions")
    void givenNullConfiguration_whenEvaluate_thenExceptionThrown(final Expression expression) {
        assertThrows(NullPointerException.class, () -> expression.evaluate(null));
    }

    private static void assertTimed(final boolean timed, final Evaluation evaluation) {

        assertEquals(timed, evaluation.duration().isPresent());

        if (evaluation instanceof final CompoundEvaluation compound) {
            compound.evaluated().forEach(child -> assertTimed(timed, child));
        }
    }
}
