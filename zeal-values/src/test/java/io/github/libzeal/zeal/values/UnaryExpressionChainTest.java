package io.github.libzeal.zeal.values;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UnaryExpressionChainTest {

    private static final Condition<String> IS_FRODO = condition("Frodo");
    private static final Condition<String> IS_SAM = condition("Sam");

    private static Condition<String> condition(final String name) {
        return ConditionBuilder.<String>of(name::equals).name(ConditionName.of("is", name)).build();
    }

    private static List<String> namesOf(final UnaryExpressionChain<String> chain) {
        return chain.bind("Frodo")
                .stream()
                .map(expression -> expression.name().toString())
                .toList();
    }

    // -------------------------------------------------------------------------
    // append
    // -------------------------------------------------------------------------

    @Test
    void givenConditions_whenAppend_thenInOrderAdded() {
        assertEquals(
                List.of("is[Frodo]", "is[Sam]"),
                namesOf(new UnaryExpressionChain<String>().append(IS_FRODO).append(IS_SAM))
        );
    }

    // -------------------------------------------------------------------------
    // prepend
    // -------------------------------------------------------------------------

    @Test
    void givenCondition_whenPrepend_thenBeforeOthers() {
        assertEquals(
                List.of("is[Sam]", "is[Frodo]"),
                namesOf(new UnaryExpressionChain<String>().append(IS_FRODO).prepend(IS_SAM))
        );
    }

    // -------------------------------------------------------------------------
    // isEmpty
    // -------------------------------------------------------------------------

    @Test
    void givenNoConditions_whenIsEmpty_thenTrue() {
        assertTrue(new UnaryExpressionChain<String>().isEmpty());
    }

    @Test
    void givenCondition_whenIsEmpty_thenFalse() {
        assertFalse(new UnaryExpressionChain<String>().append(IS_FRODO).isEmpty());
    }

    // -------------------------------------------------------------------------
    // masked
    // -------------------------------------------------------------------------

    @Test
    void givenConditions_whenMasked_thenValuesHiddenInCopyOnly() {

        final UnaryExpressionChain<String> chain = new UnaryExpressionChain<String>().append(IS_FRODO);

        assertEquals(List.of("is[(secret)]"), namesOf(chain.masked()));
        assertEquals(List.of("is[Frodo]"), namesOf(chain));
    }

    // -------------------------------------------------------------------------
    // bind
    // -------------------------------------------------------------------------

    @Test
    void givenSubject_whenBind_thenEachConditionChecksIt() {

        final List<Expression> bound = new UnaryExpressionChain<String>().append(IS_FRODO).append(IS_SAM).bind("Sam");

        assertEquals(
                List.of(false, true),
                bound.stream().map(expression -> expression.evaluate(defaults()).isTrue()).toList()
        );
    }
}
