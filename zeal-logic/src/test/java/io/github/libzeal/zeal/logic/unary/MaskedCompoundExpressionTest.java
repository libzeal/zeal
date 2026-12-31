package io.github.libzeal.zeal.logic.unary;

import io.github.libzeal.zeal.logic.CompoundExpression;
import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.Expressions;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.evaluation.CompoundEvaluation;
import io.github.libzeal.zeal.logic.evaluation.SecretEvaluationException;
import io.github.libzeal.zeal.logic.operator.AndExpression;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.Supplier;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MaskedCompoundExpressionTest {

    private static final Expression CHILD = Expressions.of(ConditionName.of("is", "mellon"), () -> true);
    private static final CompoundExpression DELEGATE =
            AndExpression.named(ConditionName.of("all", "mellon"), List.of(CHILD));
    private static final MaskedCompoundExpression<String> EXPRESSION =
            new MaskedCompoundExpression<>("mellon", DELEGATE);

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    @Test
    void givenNullDelegate_whenConstruct_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> new MaskedCompoundExpression<>("mellon", null));
    }

    // -------------------------------------------------------------------------
    // name
    // -------------------------------------------------------------------------

    @Test
    void whenName_thenValuesHidden() {
        assertEquals("all[(secret)]", EXPRESSION.name().toString());
    }

    @Test
    void givenDelegateThatThrows_whenName_thenMessageHidden() {
        assertMessageHidden(new MaskedCompoundExpression<>("mellon", new ThrowingExpression())::name);
    }

    // -------------------------------------------------------------------------
    // children
    // -------------------------------------------------------------------------

    @Test
    void whenChildren_thenEachMasked() {
        assertEquals(
                List.of("is[(secret)]"),
                EXPRESSION.children().stream().map(child -> child.name().toString()).toList()
        );
    }

    @Test
    void givenDelegateThatThrows_whenChildren_thenMessageHidden() {
        assertMessageHidden(new MaskedCompoundExpression<>("mellon", new NamedThrowingExpression())::children);
    }

    // -------------------------------------------------------------------------
    // evaluate
    // -------------------------------------------------------------------------

    @Test
    void whenEvaluate_thenResultKeptAndValuesHidden() {

        final CompoundEvaluation evaluation = EXPRESSION.evaluate(defaults());

        assertTrue(evaluation.isTrue());
        assertEquals("all[(secret)]", evaluation.name().toString());
        assertEquals("is[(secret)]", evaluation.children().getFirst().name().toString());
    }

    @Test
    void givenDelegateThatThrows_whenEvaluate_thenMessageHidden() {

        final Expression expression = new MaskedCompoundExpression<>("mellon", new NamedThrowingExpression());

        assertMessageHidden(() -> expression.evaluate(defaults()));
    }

    // -------------------------------------------------------------------------
    // toString
    // -------------------------------------------------------------------------

    @Test
    void whenToString_thenSubjectLeftOut() {
        assertEquals("MaskedCompoundExpression[name=all[(secret)]]", EXPRESSION.toString());
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private static void assertMessageHidden(final Supplier<?> action) {

        final SecretEvaluationException thrown = assertThrows(SecretEvaluationException.class, action::get);

        assertFalse(thrown.getMessage().contains("mellon"));
    }

    private static class NamedThrowingExpression extends UnaryAndExpression<String> {

        @Override
        public Description name() {
            return ConditionName.of("throws");
        }

        @Override
        public String subject() {
            return "mellon";
        }

        @Override
        public List<Expression> children() {
            throw new IllegalStateException("mellon");
        }
    }

    private static final class ThrowingExpression extends NamedThrowingExpression {

        @Override
        public Description name() {
            throw new IllegalStateException("mellon");
        }
    }
}
