package io.github.libzeal.zeal.logic;

import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.format.text.DetailedTextEvaluationFormatter;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;
import java.util.function.UnaryOperator;
import java.util.stream.IntStream;

import static io.github.libzeal.zeal.logic.Expression.MAXIMUM_DEPTH;
import static org.junit.jupiter.api.Assertions.*;

class CompoundLogicalExpressionTest {

    private static final Expression LEAF = new Contradiction();

    // ------------------------------------------------------------------------
    // Depth
    // ------------------------------------------------------------------------

    @Test
    void givenTerminalChildren_whenDepth_thenOne() {
        assertEquals(1, Expressions.and(new Tautology(), new Contradiction()).depth());
    }

    @Test
    void givenNoChildren_whenDepth_thenOne() {
        assertEquals(1, Expressions.and(List.of()).depth());
    }

    @Test
    void givenNestedChildren_whenDepth_thenOneMoreThanDeepestChild() {
        assertEquals(3, Expressions.and(LEAF, Expressions.or(LEAF, Expressions.not(LEAF)), LEAF).depth());
    }

    @Test
    void givenManyChildren_whenDepth_thenOne() {

        final List<Expression> children = IntStream.range(0, 10_000)
                .mapToObj(i -> (Expression) new Tautology())
                .toList();

        assertEquals(1, Expressions.and(children).depth());
    }

    @Test
    void givenSharedChildren_whenConstructed_thenCompletesQuickly() {

        assertTimeoutPreemptively(
                Duration.ofSeconds(5), () -> {

                    Expression expression = LEAF;

                    for (int i = 0; i < MAXIMUM_DEPTH; i++) {
                        expression = Expressions.and(expression, expression);
                    }

                    assertEquals(MAXIMUM_DEPTH, expression.depth());
                }
        );
    }

    // ------------------------------------------------------------------------
    // Maximum depth
    // ------------------------------------------------------------------------

    @Test
    void givenChainAtMaximumDepth_whenEvaluatedAndFormatted_thenSucceeds() {

        final Expression expression = chain(MAXIMUM_DEPTH, Expressions::not);

        final Evaluation evaluation = expression.evaluate();

        assertEquals(MAXIMUM_DEPTH, expression.depth());
        assertEquals(MAXIMUM_DEPTH, evaluation.depth());
        assertDoesNotThrow(() -> new DetailedTextEvaluationFormatter().format(evaluation));
    }

    @Test
    void givenNotBeyondMaximumDepth_whenConstructed_thenExceptionThrown() {
        assertBeyondMaximumDepthThrows(e -> Expressions.not(e), "NOT");
    }

    @Test
    void givenAndBeyondMaximumDepth_whenConstructed_thenExceptionThrown() {
        assertBeyondMaximumDepthThrows(e -> Expressions.and(LEAF, e), "AND");
    }

    @Test
    void givenOrBeyondMaximumDepth_whenConstructed_thenExceptionThrown() {
        assertBeyondMaximumDepthThrows(e -> Expressions.or(LEAF, e), "OR");
    }

    @Test
    void givenNandBeyondMaximumDepth_whenConstructed_thenExceptionThrown() {
        assertBeyondMaximumDepthThrows(e -> Expressions.nand(LEAF, e), "NAND");
    }

    @Test
    void givenNorBeyondMaximumDepth_whenConstructed_thenExceptionThrown() {
        assertBeyondMaximumDepthThrows(e -> Expressions.nor(LEAF, e), "NOR");
    }

    @Test
    void givenXorBeyondMaximumDepth_whenConstructed_thenExceptionThrown() {
        assertBeyondMaximumDepthThrows(e -> Expressions.xor(LEAF, e), "XOR");
    }

    @Test
    void givenXnorBeyondMaximumDepth_whenConstructed_thenExceptionThrown() {
        assertBeyondMaximumDepthThrows(e -> Expressions.xnor(LEAF, e), "XNOR");
    }

    @Test
    void givenMajorityBeyondMaximumDepth_whenConstructed_thenExceptionThrown() {
        assertBeyondMaximumDepthThrows(e -> Expressions.majority(LEAF, e), "MAJORITY");
    }

    @Test
    void givenMinorityBeyondMaximumDepth_whenConstructed_thenExceptionThrown() {
        assertBeyondMaximumDepthThrows(e -> Expressions.minority(LEAF, e), "MINORITY");
    }

    @Test
    void givenThresholdBeyondMaximumDepth_whenConstructed_thenExceptionThrown() {
        assertBeyondMaximumDepthThrows(e -> Expressions.threshold(1, LEAF, e), "AT LEAST 1");
    }

    @Test
    void givenLimitBeyondMaximumDepth_whenConstructed_thenExceptionThrown() {
        assertBeyondMaximumDepthThrows(e -> Expressions.limit(1, LEAF, e), "AT MOST 1");
    }

    @Test
    void givenExactlyBeyondMaximumDepth_whenConstructed_thenExceptionThrown() {
        assertBeyondMaximumDepthThrows(e -> Expressions.exactly(1, LEAF, e), "EXACTLY 1");
    }

    @Test
    void givenUnanimityBeyondMaximumDepth_whenConstructed_thenExceptionThrown() {
        assertBeyondMaximumDepthThrows(e -> Expressions.unanimous(LEAF, e), "UNANIMOUS");
    }

    // ------------------------------------------------------------------------
    // Equality and string representation
    // ------------------------------------------------------------------------

    @Test
    void givenSameTypeNameAndChildren_whenEquals_thenEqualWithSameHashCode() {

        final Expression a = new AndExpression("foo", List.of(LEAF));
        final Expression b = new AndExpression("foo", List.of(LEAF));

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void givenDifferentType_whenEquals_thenNotEqual() {
        assertNotEquals(new AndExpression("foo", List.of(LEAF)), new OrExpression("foo", List.of(LEAF)));
    }

    @Test
    void givenDifferentName_whenEquals_thenNotEqual() {
        assertNotEquals(new AndExpression("foo", List.of(LEAF)), new AndExpression("bar", List.of(LEAF)));
    }

    @Test
    void givenDifferentChildren_whenEquals_thenNotEqual() {
        assertNotEquals(new AndExpression("foo", List.of(LEAF)), new AndExpression("foo", List.of()));
    }

    @Test
    void givenCompound_whenToString_thenNameAndChildrenIncluded() {
        assertEquals(
                "AndExpression[name=foo, children=[" + LEAF + "]]",
                new AndExpression("foo", List.of(LEAF)).toString()
        );
    }

    @Test
    void givenNot_whenToString_thenNameAndWrappedIncluded() {
        assertEquals("NotExpression[name=foo, wrapped=" + LEAF + "]", new NotExpression("foo", LEAF).toString());
    }

    private static void assertBeyondMaximumDepthThrows(final UnaryOperator<Expression> wrap, final String name) {

        final Expression atMaximum = chain(MAXIMUM_DEPTH, wrap);

        final InvalidExpressionException exception = assertThrows(
                InvalidExpressionException.class,
                () -> wrap.apply(atMaximum)
        );

        assertEquals("Expression '" + name + "' exceeds the maximum depth of " + MAXIMUM_DEPTH, exception.getMessage());
    }

    private static Expression chain(final int depth, final UnaryOperator<Expression> wrap) {

        Expression expression = LEAF;

        for (int i = 0; i < depth; i++) {
            expression = wrap.apply(expression);
        }

        return expression;
    }
}
