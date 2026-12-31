package io.github.libzeal.zeal.logic.unary;

import io.github.libzeal.zeal.logic.Expressions;
import io.github.libzeal.zeal.logic.TerminalExpression;
import org.junit.jupiter.api.Test;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class UnaryTerminalAdapterTest {

    private static final TerminalExpression DELEGATE = (TerminalExpression) Expressions.of("isFrodo", () -> true);
    private static final UnaryTerminalAdapter<String> ADAPTER = new UnaryTerminalAdapter<>("Frodo", DELEGATE);

    // -------------------------------------------------------------------------
    // name
    // -------------------------------------------------------------------------

    @Test
    void whenName_thenNameOfDelegate() {
        assertSame(DELEGATE.name(), ADAPTER.name());
    }

    // -------------------------------------------------------------------------
    // evaluate
    // -------------------------------------------------------------------------

    @Test
    void whenEvaluate_thenEvaluationOfDelegate() {
        assertEquals(DELEGATE.evaluate(defaults()), ADAPTER.evaluate(defaults()));
    }
}
