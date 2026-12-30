package io.github.libzeal.zeal.logic.operator;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.Expressions;
import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GroupResultTest {

    private static String actualOf(final int passing, final int failing) {

        final List<Expression> children = new ArrayList<>();

        for (int i = 0; i < passing; i++) {
            children.add(Expressions.of("passes", () -> true));
        }

        for (int i = 0; i < failing; i++) {
            children.add(Expressions.of("fails", () -> false));
        }

        return AndExpression.named("group", children)
                .evaluate(EvaluationConfiguration.defaults())
                .rationale()
                .actual()
                .toString();
    }

    @Test
    void givenAnySize_whenAllPass_thenCountShown() {
        for (int count = 0; count <= 40; count++) {
            assertEquals(count + " passed, 0 failed", actualOf(count, 0));
        }
    }

    @Test
    void givenFailingOrSkipped_whenEvaluate_thenEachCountShown() {
        assertEquals("0 passed, 1 failed", actualOf(0, 1));
        assertEquals("3 passed, 1 failed", actualOf(3, 1));
        assertEquals("3 passed, 1 failed, 2 skipped", actualOf(3, 3));
    }
}
