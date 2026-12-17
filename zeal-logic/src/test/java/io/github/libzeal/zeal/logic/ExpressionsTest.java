package io.github.libzeal.zeal.logic;

import io.github.libzeal.zeal.logic.evaluation.DirectCause;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.Rationale;
import io.github.libzeal.zeal.logic.test.TestExpressions;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.github.libzeal.zeal.logic.test.Assertions.assertDepthFirstTraversalIsTerminal;
import static io.github.libzeal.zeal.logic.test.Assertions.assertRationaleEquals;
import static org.junit.jupiter.api.Assertions.*;

class ExpressionsTest {

    private static final String TRUE = "true";
    private static final String FALSE = "false";

    @Test
    void givenTautology_whenName_thenNameIsCorrect() {
        assertEquals(Tautology.NAME, Expressions.tautology().name());
    }

    @Test
    void givenTautology_whenEvaluate_thenEvaluationIsCorrect() {

        final Expression expression = Expressions.tautology();
        final Evaluation evaluation = expression.evaluate();
        final Rationale rationale = evaluation.rationale();

        assertTrue(evaluation.isTrue());
        assertEquals(Tautology.NAME, evaluation.name());
        assertRationaleEquals(rationale, TRUE, TRUE);
        assertEquals(DirectCause.self(), evaluation.cause().direct());
        assertDepthFirstTraversalIsTerminal(evaluation);
    }

    @Test
    void givenContradiction_whenName_thenNameIsCorrect() {
        assertEquals(Contradiction.NAME, Expressions.contradiction().name());
    }

    @Test
    void givenContradiction_whenEvaluate_thenEvaluationIsCorrect() {

        final Expression expression = Expressions.contradiction();
        final Evaluation evaluation = expression.evaluate();
        final Rationale rationale = evaluation.rationale();

        assertFalse(evaluation.isTrue());
        assertEquals(Contradiction.NAME, evaluation.name());
        assertRationaleEquals(rationale, FALSE, FALSE);
        assertEquals(DirectCause.self(), evaluation.cause().direct());
        assertDepthFirstTraversalIsTerminal(evaluation);
    }

    @Test
    void givenNullSupplier_whenOf_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> Expressions.of(null)
        );
    }

    @Test
    void givenValidSupplier_whenOf_thenCorrectExpressionReturned() {

        final BooleanExpression expression = Expressions.of(() -> true);
        final Evaluation evaluation = expression.evaluate();

        assertEquals(Expression.DEFAULT_NAME, expression.name());
        assertTrue(evaluation.isTrue());
    }

    @Test
    void givenNullWrappedExpression_whenNot_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> Expressions.not(null)
        );
    }

    @Test
    void givenValidWrappedExpression_whenNot_thenCorrectExpressionReturned() {

        final Expression wrappedExpression = TestExpressions.tautology();
        final NotExpression expression = Expressions.not(wrappedExpression);

        assertNotNull(expression);
        assertInstanceOf(NotExpression.class, expression);
    }

    @Test
    void givenNullExpression_whenAnd_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> Expressions.and((Expression[]) null)
        );
    }

    @Test
    void givenValidWrappedExpressions_whenAnd_thenCorrectExpressionReturned() {

        final Expression wrappedExpression = TestExpressions.expression(true);
        final AndExpression expression = Expressions.and(wrappedExpression);

        assertNotNull(expression);
        assertInstanceOf(AndExpression.class, expression);
    }

    @Test
    void givenNullExpression_whenOr_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> Expressions.or((Expression[]) null)
        );
    }

    @Test
    void givenValidWrappedExpressions_whenOr_thenCorrectExpressionReturned() {

        final Expression wrappedExpression = TestExpressions.tautology();
        final OrExpression expression = Expressions.or(wrappedExpression);

        assertNotNull(expression);
        assertInstanceOf(OrExpression.class, expression);
    }

    @Test
    void givenNullExpression_whenNand_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> Expressions.nand((Expression[]) null)
        );
    }

    @Test
    void givenValidWrappedExpressions_whenNand_thenCorrectExpressionReturned() {

        final Expression wrappedExpression = TestExpressions.tautology();
        final Expression expression = Expressions.nand(wrappedExpression);

        assertNotNull(expression);
        assertInstanceOf(NandExpression.class, expression);
    }

    @Test
    void givenNullExpression_whenNor_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> Expressions.nor((Expression[]) null)
        );
    }

    @Test
    void givenValidWrappedExpressions_whenNor_thenCorrectExpressionReturned() {

        final Expression wrappedExpression = TestExpressions.tautology();
        final Expression expression = Expressions.nor(wrappedExpression);

        assertNotNull(expression);
        assertInstanceOf(NorExpression.class, expression);
    }

    @Test
    void givenNullExpression_whenXor_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> Expressions.xor((Expression[]) null)
        );
    }

    @Test
    void givenValidWrappedExpressions_whenXor_thenCorrectExpressionReturned() {

        final Expression wrappedExpression = TestExpressions.tautology();
        final Expression expression = Expressions.xor(wrappedExpression);

        assertNotNull(expression);
        assertInstanceOf(XorExpression.class, expression);
    }

    @Test
    void givenListOfExpressionSubtype_whenAnd_thenUnnamedExpressionWithChildrenReturned() {

        final BooleanExpression first = new BooleanExpression(() -> true);
        final BooleanExpression second = new BooleanExpression(() -> false);
        final List<BooleanExpression> children = List.of(first, second);

        final AndExpression expression = Expressions.and(children);

        assertEquals(AndExpression.DEFAULT_NAME, expression.name());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullList_whenAnd_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Expressions.and((List<Expression>) null));
    }

    @Test
    void givenListOfExpressionSubtype_whenOr_thenUnnamedExpressionWithChildrenReturned() {

        final BooleanExpression first = new BooleanExpression(() -> true);
        final BooleanExpression second = new BooleanExpression(() -> false);
        final List<BooleanExpression> children = List.of(first, second);

        final OrExpression expression = Expressions.or(children);

        assertEquals(OrExpression.DEFAULT_NAME, expression.name());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullList_whenOr_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Expressions.or((List<Expression>) null));
    }

    @Test
    void givenListOfExpressionSubtype_whenNand_thenUnnamedExpressionWithChildrenReturned() {

        final BooleanExpression first = new BooleanExpression(() -> true);
        final BooleanExpression second = new BooleanExpression(() -> false);
        final List<BooleanExpression> children = List.of(first, second);

        final NandExpression expression = Expressions.nand(children);

        assertEquals(NandExpression.DEFAULT_NAME, expression.name());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullList_whenNand_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Expressions.nand((List<Expression>) null));
    }

    @Test
    void givenListOfExpressionSubtype_whenNor_thenUnnamedExpressionWithChildrenReturned() {

        final BooleanExpression first = new BooleanExpression(() -> true);
        final BooleanExpression second = new BooleanExpression(() -> false);
        final List<BooleanExpression> children = List.of(first, second);

        final NorExpression expression = Expressions.nor(children);

        assertEquals(NorExpression.DEFAULT_NAME, expression.name());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullList_whenNor_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Expressions.nor((List<Expression>) null));
    }

    @Test
    void givenListOfExpressionSubtype_whenXor_thenUnnamedExpressionWithChildrenReturned() {

        final BooleanExpression first = new BooleanExpression(() -> true);
        final BooleanExpression second = new BooleanExpression(() -> false);
        final List<BooleanExpression> children = List.of(first, second);

        final XorExpression expression = Expressions.xor(children);

        assertEquals(XorExpression.DEFAULT_NAME, expression.name());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullList_whenXor_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Expressions.xor((List<Expression>) null));
    }

    @Test
    void givenNullExpression_whenXnor_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> Expressions.xnor((Expression[]) null)
        );
    }

    @Test
    void givenValidWrappedExpressions_whenXnor_thenCorrectExpressionReturned() {

        final Expression wrappedExpression = TestExpressions.tautology();
        final Expression expression = Expressions.xnor(wrappedExpression);

        assertNotNull(expression);
        assertInstanceOf(XnorExpression.class, expression);
    }

    @Test
    void givenListOfExpressionSubtype_whenXnor_thenUnnamedExpressionWithChildrenReturned() {

        final BooleanExpression first = new BooleanExpression(() -> true);
        final BooleanExpression second = new BooleanExpression(() -> false);
        final List<BooleanExpression> children = List.of(first, second);

        final XnorExpression expression = Expressions.xnor(children);

        assertEquals(XnorExpression.DEFAULT_NAME, expression.name());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullList_whenXnor_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Expressions.xnor((List<Expression>) null));
    }

    @Test
    void givenVarargs_whenMajority_thenUnnamedExpressionWithChildrenReturned() {

        final BooleanExpression first = new BooleanExpression(() -> true);
        final BooleanExpression second = new BooleanExpression(() -> false);

        final MajorityExpression expression = Expressions.majority(first, second);

        assertEquals("MAJORITY", expression.name());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenList_whenMajority_thenUnnamedExpressionWithChildrenReturned() {

        final BooleanExpression first = new BooleanExpression(() -> true);
        final BooleanExpression second = new BooleanExpression(() -> false);
        final List<BooleanExpression> children = List.of(first, second);

        final MajorityExpression expression = Expressions.majority(children);

        assertEquals("MAJORITY", expression.name());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullList_whenMajority_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Expressions.majority((List<Expression>) null));
    }

    @Test
    void givenVarargs_whenMinority_thenUnnamedExpressionWithChildrenReturned() {

        final BooleanExpression first = new BooleanExpression(() -> true);
        final BooleanExpression second = new BooleanExpression(() -> false);

        final MinorityExpression expression = Expressions.minority(first, second);

        assertEquals("MINORITY", expression.name());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenList_whenMinority_thenUnnamedExpressionWithChildrenReturned() {

        final BooleanExpression first = new BooleanExpression(() -> true);
        final BooleanExpression second = new BooleanExpression(() -> false);
        final List<BooleanExpression> children = List.of(first, second);

        final MinorityExpression expression = Expressions.minority(children);

        assertEquals("MINORITY", expression.name());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullList_whenMinority_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Expressions.minority((List<Expression>) null));
    }

    @Test
    void givenVarargs_whenAtLeast_thenUnnamedExpressionWithChildrenReturned() {

        final BooleanExpression first = new BooleanExpression(() -> true);
        final BooleanExpression second = new BooleanExpression(() -> false);

        final ThresholdExpression expression = Expressions.threshold(2, first, second);

        assertEquals("AT LEAST 2", expression.name());
        assertEquals(2, expression.threshold());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenList_whenAtLeast_thenUnnamedExpressionWithChildrenReturned() {

        final BooleanExpression first = new BooleanExpression(() -> true);
        final BooleanExpression second = new BooleanExpression(() -> false);
        final List<BooleanExpression> children = List.of(first, second);

        final ThresholdExpression expression = Expressions.threshold(2, children);

        assertEquals("AT LEAST 2", expression.name());
        assertEquals(2, expression.threshold());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullList_whenAtLeast_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Expressions.threshold(2, (List<Expression>) null));
    }

    @Test
    void givenVarargs_whenAtMost_thenUnnamedExpressionWithChildrenReturned() {

        final BooleanExpression first = new BooleanExpression(() -> true);
        final BooleanExpression second = new BooleanExpression(() -> false);

        final LimitExpression expression = Expressions.limit(2, first, second);

        assertEquals("AT MOST 2", expression.name());
        assertEquals(2, expression.limit());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenList_whenAtMost_thenUnnamedExpressionWithChildrenReturned() {

        final BooleanExpression first = new BooleanExpression(() -> true);
        final BooleanExpression second = new BooleanExpression(() -> false);
        final List<BooleanExpression> children = List.of(first, second);

        final LimitExpression expression = Expressions.limit(2, children);

        assertEquals("AT MOST 2", expression.name());
        assertEquals(2, expression.limit());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullList_whenAtMost_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Expressions.limit(2, (List<Expression>) null));
    }

    @Test
    void givenVarargs_whenExactly_thenUnnamedExpressionWithChildrenReturned() {

        final BooleanExpression first = new BooleanExpression(() -> true);
        final BooleanExpression second = new BooleanExpression(() -> false);

        final ExactlyExpression expression = Expressions.exactly(2, first, second);

        assertEquals("EXACTLY 2", expression.name());
        assertEquals(2, expression.count());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenList_whenExactly_thenUnnamedExpressionWithChildrenReturned() {

        final BooleanExpression first = new BooleanExpression(() -> true);
        final BooleanExpression second = new BooleanExpression(() -> false);
        final List<BooleanExpression> children = List.of(first, second);

        final ExactlyExpression expression = Expressions.exactly(2, children);

        assertEquals("EXACTLY 2", expression.name());
        assertEquals(2, expression.count());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullList_whenExactly_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Expressions.exactly(2, (List<Expression>) null));
    }

    @Test
    void givenVarargs_whenExactlyOne_thenUnnamedExpressionWithChildrenReturned() {

        final BooleanExpression first = new BooleanExpression(() -> true);
        final BooleanExpression second = new BooleanExpression(() -> false);

        final ExactlyExpression expression = Expressions.exactlyOne(first, second);

        assertEquals("EXACTLY 1", expression.name());
        assertEquals(1, expression.count());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenList_whenExactlyOne_thenUnnamedExpressionWithChildrenReturned() {

        final BooleanExpression first = new BooleanExpression(() -> true);
        final BooleanExpression second = new BooleanExpression(() -> false);
        final List<BooleanExpression> children = List.of(first, second);

        final ExactlyExpression expression = Expressions.exactlyOne(children);

        assertEquals("EXACTLY 1", expression.name());
        assertEquals(1, expression.count());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullList_whenExactlyOne_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Expressions.exactlyOne((List<Expression>) null));
    }

    @Test
    void givenVarargs_whenUnanimous_thenUnnamedExpressionWithChildrenReturned() {

        final BooleanExpression first = new BooleanExpression(() -> true);
        final BooleanExpression second = new BooleanExpression(() -> false);

        final UnanimityExpression expression = Expressions.unanimous(first, second);

        assertEquals("UNANIMOUS", expression.name());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenList_whenUnanimous_thenUnnamedExpressionWithChildrenReturned() {

        final BooleanExpression first = new BooleanExpression(() -> true);
        final BooleanExpression second = new BooleanExpression(() -> false);
        final List<BooleanExpression> children = List.of(first, second);

        final UnanimityExpression expression = Expressions.unanimous(children);

        assertEquals("UNANIMOUS", expression.name());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullList_whenUnanimous_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Expressions.unanimous((List<Expression>) null));
    }

    @Test
    void givenNegativeCount_whenCountingExpression_thenExceptionThrown() {
        assertThrows(InvalidExpressionException.class, () -> Expressions.threshold(-1));
        assertThrows(InvalidExpressionException.class, () -> Expressions.limit(-1));
        assertThrows(InvalidExpressionException.class, () -> Expressions.exactly(-1));
    }
}
