package io.github.libzeal.zeal.logic.unary;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.evaluation.CompoundEvaluation;
import io.github.libzeal.zeal.logic.test.TestExpressions;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UnaryAndExpressionTest {

    private static final Expression PASSING = TestExpressions.expression("passes", true);
    private static final Expression FAILING = TestExpressions.expression("fails", false);

    @Test
    void givenPassingChildren_whenEvaluate_thenPassesWithName() {

        final CompoundEvaluation evaluation = new Fellowship(List.of(PASSING, PASSING)).evaluate(defaults());

        assertTrue(evaluation.isTrue());
        assertEquals("fellowship", evaluation.name().toString());
    }

    @Test
    void givenFailingChild_whenEvaluate_thenFailsAndRestSkipped() {

        final CompoundEvaluation evaluation = new Fellowship(List.of(FAILING, PASSING)).evaluate(defaults());

        assertFalse(evaluation.isTrue());
        assertEquals(1, evaluation.evaluated().size());
        assertEquals(2, evaluation.children().size());
    }

    private static final class Fellowship extends UnaryAndExpression<String> {

        private final List<Expression> children;

        private Fellowship(final List<Expression> children) {
            this.children = children;
        }

        @Override
        public String subject() {
            return "Frodo";
        }

        @Override
        public Description name() {
            return ConditionName.of("fellowship");
        }

        @Override
        public List<Expression> children() {
            return children;
        }
    }
}
