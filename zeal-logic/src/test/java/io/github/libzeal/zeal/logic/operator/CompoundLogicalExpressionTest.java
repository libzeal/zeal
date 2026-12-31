package io.github.libzeal.zeal.logic.operator;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.Expressions;
import io.github.libzeal.zeal.logic.InvalidExpressionException;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.InvalidEvaluationException;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;
import java.util.function.UnaryOperator;
import java.util.stream.IntStream;

import static io.github.libzeal.zeal.logic.Expression.MAXIMUM_DEPTH;
import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static org.junit.jupiter.api.Assertions.*;

class CompoundLogicalExpressionTest {

    private static final Expression LEAF = Expressions.contradiction();

    // -------------------------------------------------------------------------
    // depth
    // -------------------------------------------------------------------------

    @Test
    void givenTerminalChildren_whenDepth_thenOne() {
        assertEquals(1, Operators.and(Expressions.tautology(), Expressions.contradiction()).depth());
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
                .mapToObj(i -> (Expression) Expressions.tautology())
                .toList();

        assertEquals(1, Operators.and(children).depth());
    }

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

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

    private static void assertBeyondMaximumDepthThrows(final UnaryOperator<Expression> wrap, final String name) {

        final Expression atMaximum = chain(MAXIMUM_DEPTH, wrap);

        final InvalidExpressionException exception = assertThrows(
                InvalidExpressionException.class,
                () -> wrap.apply(atMaximum)
        );

        assertEquals("Expression '" + name + "' exceeds the maximum depth of " + MAXIMUM_DEPTH, exception.getMessage());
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

    // -------------------------------------------------------------------------
    // evaluate
    // -------------------------------------------------------------------------

    @Test
    void givenChainAtMaximumDepth_whenEvaluated_thenSucceeds() {

        final Expression expression = chain(MAXIMUM_DEPTH, Operators::not);

        final Evaluation evaluation = expression.evaluate(defaults());

        assertEquals(MAXIMUM_DEPTH, expression.depth());
        assertEquals(MAXIMUM_DEPTH, evaluation.depth());
    }

    // An AND of the supplied operand with itself, nested to the supplied
    // depth, so that the fully expanded tree doubles in size at each level
    private static Expression doubling(final int depth, final Expression operand) {

        Expression expression = operand;

        for (int i = 0; i < depth; i++) {
            expression = Operators.and(expression, expression);
        }

        return expression;
    }

    @Test
    void givenSharedOperandsThatAllPass_whenEvaluated_thenStopsNearMaximumSize() {

        final int[] evaluations = {0};
        final Expression expression = doubling(20, Expressions.of(() -> {
            evaluations[0]++;
            return true;
        }));

        final InvalidEvaluationException exception = assertThrows(
                InvalidEvaluationException.class,
                () -> expression.evaluate(defaults())
        );

        assertEquals("Evaluation 'AND' exceeds the maximum size of " + Evaluation.MAXIMUM_SIZE, exception.getMessage());
        assertTrue(evaluations[0] <= 2 * Evaluation.MAXIMUM_SIZE);
    }

    @Test
    void givenSharedOperandsThatShortCircuit_whenEvaluated_thenEachLevelEvaluatesOneChild() {

        final Expression expression = doubling(MAXIMUM_DEPTH, Expressions.of(() -> false));

        assertEquals(MAXIMUM_DEPTH + 1, expression.evaluate(defaults()).size());
    }

    private static List<Expression> passing(final int count) {
        return IntStream.range(0, count)
                .<Expression>mapToObj(i -> Expressions.of(() -> true))
                .toList();
    }

    @Test
    void givenChildrenAtMaximumSize_whenEvaluated_thenEvaluated() {

        final Expression expression = Operators.and(passing(Evaluation.MAXIMUM_SIZE - 1));

        assertEquals(Evaluation.MAXIMUM_SIZE, expression.evaluate(defaults()).size());
    }

    @Test
    void givenChildrenBeyondMaximumSize_whenEvaluated_thenExceptionThrown() {

        final Expression expression = Operators.and(passing(Evaluation.MAXIMUM_SIZE));

        final InvalidEvaluationException exception = assertThrows(
                InvalidEvaluationException.class,
                () -> expression.evaluate(defaults())
        );

        assertEquals("Evaluation 'AND' exceeds the maximum size of " + Evaluation.MAXIMUM_SIZE, exception.getMessage());
    }

    // -------------------------------------------------------------------------
    // equals
    // -------------------------------------------------------------------------

    @Test
    void givenSameTypeNameAndChildren_whenEquals_thenEqualWithSameHashCode() {

        final Expression a = new AndExpression(ConditionName.of("foo"), List.of(LEAF));
        final Expression b = new AndExpression(ConditionName.of("foo"), List.of(LEAF));

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void givenDifferentType_whenEquals_thenNotEqual() {
        assertNotEquals(new AndExpression(ConditionName.of("foo"), List.of(LEAF)), new OrExpression(ConditionName.of("foo"), List.of(LEAF)));
    }

    @Test
    void givenDifferentName_whenEquals_thenNotEqual() {
        assertNotEquals(new AndExpression(ConditionName.of("foo"), List.of(LEAF)), new AndExpression(ConditionName.of("bar"), List.of(LEAF)));
    }

    @Test
    void givenDifferentChildren_whenEquals_thenNotEqual() {
        assertNotEquals(new AndExpression(ConditionName.of("foo"), List.of(LEAF)), new AndExpression(ConditionName.of("foo"), List.of()));
    }

    @Test
    void givenOtherObject_whenEquals_thenNotEqual() {
        assertNotEquals(new AndExpression(ConditionName.of("foo"), List.of(LEAF)), "foo");
    }

    // -------------------------------------------------------------------------
    // toString
    // -------------------------------------------------------------------------

    @Test
    void givenCompound_whenToString_thenNameAndChildrenIncluded() {
        assertEquals(
                "AndExpression[name=foo, children=[" + LEAF + "]]",
                new AndExpression(ConditionName.of("foo"), List.of(LEAF)).toString()
        );
    }

    @Test
    void givenNot_whenToString_thenNameAndWrappedIncluded() {
        assertEquals("NotExpression[name=foo, wrapped=" + LEAF + "]", new NotExpression(ConditionName.of("foo"), LEAF).toString());
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private static Expression chain(final int depth, final UnaryOperator<Expression> wrap) {

        Expression expression = LEAF;

        for (int i = 0; i < depth; i++) {
            expression = wrap.apply(expression);
        }

        return expression;
    }
}
