package io.github.libzeal.zeal.logic.operator;

import io.github.libzeal.zeal.logic.Contradiction;
import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.Expressions;
import io.github.libzeal.zeal.logic.InvalidExpressionException;
import io.github.libzeal.zeal.logic.Tautology;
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
        assertEquals(1, Operators.and(new Tautology(), new Contradiction()).depth());
    }

    @Test
    void givenNoChildren_whenDepth_thenOne() {
        assertEquals(1, Operators.and(List.of()).depth());
    }

    @Test
    void givenNestedChildren_whenDepth_thenOneMoreThanDeepestChild() {
        assertEquals(3, Operators.and(LEAF, Operators.or(LEAF, Operators.not(LEAF)), LEAF).depth());
    }

    @Test
    void givenManyChildren_whenDepth_thenOne() {

        final List<Expression> children = IntStream.range(0, 10_000)
                .mapToObj(i -> (Expression) new Tautology())
                .toList();

        assertEquals(1, Operators.and(children).depth());
    }

    @Test
    void givenSharedChildren_whenConstructed_thenCompletesQuickly() {

        assertTimeoutPreemptively(
                Duration.ofSeconds(5), () -> {

                    Expression expression = LEAF;

                    for (int i = 0; i < MAXIMUM_DEPTH; i++) {
                        expression = Operators.and(expression, expression);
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

        final Expression expression = chain(MAXIMUM_DEPTH, Operators::not);

        final Evaluation evaluation = expression.evaluate();

        assertEquals(MAXIMUM_DEPTH, expression.depth());
        assertEquals(MAXIMUM_DEPTH, evaluation.depth());
        assertDoesNotThrow(() -> new DetailedTextEvaluationFormatter().format(evaluation));
    }

    @Test
    void givenNotBeyondMaximumDepth_whenConstructed_thenExceptionThrown() {
        assertBeyondMaximumDepthThrows(e -> Operators.not(e), "NOT");
    }

    @Test
    void givenAndBeyondMaximumDepth_whenConstructed_thenExceptionThrown() {
        assertBeyondMaximumDepthThrows(e -> Operators.and(LEAF, e), "AND");
    }

    @Test
    void givenOrBeyondMaximumDepth_whenConstructed_thenExceptionThrown() {
        assertBeyondMaximumDepthThrows(e -> Operators.or(LEAF, e), "OR");
    }

    @Test
    void givenNandBeyondMaximumDepth_whenConstructed_thenExceptionThrown() {
        assertBeyondMaximumDepthThrows(e -> Operators.nand(LEAF, e), "NAND");
    }

    @Test
    void givenNorBeyondMaximumDepth_whenConstructed_thenExceptionThrown() {
        assertBeyondMaximumDepthThrows(e -> Operators.nor(LEAF, e), "NOR");
    }

    @Test
    void givenXorBeyondMaximumDepth_whenConstructed_thenExceptionThrown() {
        assertBeyondMaximumDepthThrows(e -> Operators.xor(LEAF, e), "XOR");
    }

    @Test
    void givenXnorBeyondMaximumDepth_whenConstructed_thenExceptionThrown() {
        assertBeyondMaximumDepthThrows(e -> Operators.xnor(LEAF, e), "XNOR");
    }

    @Test
    void givenMajorityBeyondMaximumDepth_whenConstructed_thenExceptionThrown() {
        assertBeyondMaximumDepthThrows(e -> Operators.majority(LEAF, e), "Majority");
    }

    @Test
    void givenMinorityBeyondMaximumDepth_whenConstructed_thenExceptionThrown() {
        assertBeyondMaximumDepthThrows(e -> Operators.minority(LEAF, e), "Minority");
    }

    @Test
    void givenThresholdBeyondMaximumDepth_whenConstructed_thenExceptionThrown() {
        assertBeyondMaximumDepthThrows(e -> Operators.threshold(1, LEAF, e), "Threshold 1");
    }

    @Test
    void givenLimitBeyondMaximumDepth_whenConstructed_thenExceptionThrown() {
        assertBeyondMaximumDepthThrows(e -> Operators.limit(1, LEAF, e), "Limit 1");
    }

    @Test
    void givenExactlyBeyondMaximumDepth_whenConstructed_thenExceptionThrown() {
        assertBeyondMaximumDepthThrows(e -> Operators.exactly(1, LEAF, e), "Exactly 1");
    }

    @Test
    void givenUnanimityBeyondMaximumDepth_whenConstructed_thenExceptionThrown() {
        assertBeyondMaximumDepthThrows(e -> Operators.unanimous(LEAF, e), "Unanimous");
    }

    @Test
    void givenBetweenBeyondMaximumDepth_whenConstructed_thenExceptionThrown() {
        assertBeyondMaximumDepthThrows(e -> Operators.between(0, 1, LEAF, e), "Between 0 and 1");
    }

    @Test
    void givenImplicationBeyondMaximumDepth_whenConstructed_thenExceptionThrown() {
        assertBeyondMaximumDepthThrows(e -> Operators.implies(LEAF, e), "Implies");
    }

    @Test
    void givenEquivalenceBeyondMaximumDepth_whenConstructed_thenExceptionThrown() {
        assertBeyondMaximumDepthThrows(e -> Operators.iff(LEAF, e), "Iff");
    }

    @Test
    void givenIfThenElseBeyondMaximumDepth_whenConstructed_thenExceptionThrown() {
        assertBeyondMaximumDepthThrows(e -> Operators.ifThenElse(LEAF, e, LEAF), "If-Then-Else");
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
