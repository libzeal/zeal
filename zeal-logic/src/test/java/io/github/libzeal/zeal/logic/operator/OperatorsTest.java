package io.github.libzeal.zeal.logic.operator;

import io.github.libzeal.zeal.logic.BooleanExpression;
import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.InvalidExpressionException;
import io.github.libzeal.zeal.logic.test.TestExpressions;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OperatorsTest {

    @Test
    void givenNullWrappedExpression_whenNot_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> Operators.not(null)
        );
    }

    @Test
    void givenValidWrappedExpression_whenNot_thenCorrectExpressionReturned() {

        final Expression wrappedExpression = TestExpressions.tautology();
        final NotExpression expression = Operators.not(wrappedExpression);

        assertNotNull(expression);
        assertInstanceOf(NotExpression.class, expression);
    }

    @Test
    void givenNullExpression_whenAnd_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> Operators.and((Expression[]) null)
        );
    }

    @Test
    void givenValidWrappedExpressions_whenAnd_thenCorrectExpressionReturned() {

        final Expression wrappedExpression = TestExpressions.expression(true);
        final AndExpression expression = Operators.and(wrappedExpression);

        assertNotNull(expression);
        assertInstanceOf(AndExpression.class, expression);
    }

    @Test
    void givenNullExpression_whenOr_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> Operators.or((Expression[]) null)
        );
    }

    @Test
    void givenValidWrappedExpressions_whenOr_thenCorrectExpressionReturned() {

        final Expression wrappedExpression = TestExpressions.tautology();
        final OrExpression expression = Operators.or(wrappedExpression);

        assertNotNull(expression);
        assertInstanceOf(OrExpression.class, expression);
    }

    @Test
    void givenNullExpression_whenNand_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> Operators.nand((Expression[]) null)
        );
    }

    @Test
    void givenValidWrappedExpressions_whenNand_thenCorrectExpressionReturned() {

        final Expression wrappedExpression = TestExpressions.tautology();
        final Expression expression = Operators.nand(wrappedExpression);

        assertNotNull(expression);
        assertInstanceOf(NandExpression.class, expression);
    }

    @Test
    void givenNullExpression_whenNor_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> Operators.nor((Expression[]) null)
        );
    }

    @Test
    void givenValidWrappedExpressions_whenNor_thenCorrectExpressionReturned() {

        final Expression wrappedExpression = TestExpressions.tautology();
        final Expression expression = Operators.nor(wrappedExpression);

        assertNotNull(expression);
        assertInstanceOf(NorExpression.class, expression);
    }

    @Test
    void givenNullExpression_whenXor_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> Operators.xor((Expression[]) null)
        );
    }

    @Test
    void givenValidWrappedExpressions_whenXor_thenCorrectExpressionReturned() {

        final Expression wrappedExpression = TestExpressions.tautology();
        final Expression expression = Operators.xor(wrappedExpression);

        assertNotNull(expression);
        assertInstanceOf(XorExpression.class, expression);
    }

    @Test
    void givenListOfExpressionSubtype_whenAnd_thenUnnamedExpressionWithChildrenReturned() {

        final BooleanExpression first = new BooleanExpression(() -> true);
        final BooleanExpression second = new BooleanExpression(() -> false);
        final List<BooleanExpression> children = List.of(first, second);

        final AndExpression expression = Operators.and(children);

        assertEquals(AndExpression.DEFAULT_NAME, expression.name());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullList_whenAnd_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Operators.and((List<Expression>) null));
    }

    @Test
    void givenListOfExpressionSubtype_whenOr_thenUnnamedExpressionWithChildrenReturned() {

        final BooleanExpression first = new BooleanExpression(() -> true);
        final BooleanExpression second = new BooleanExpression(() -> false);
        final List<BooleanExpression> children = List.of(first, second);

        final OrExpression expression = Operators.or(children);

        assertEquals(OrExpression.DEFAULT_NAME, expression.name());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullList_whenOr_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Operators.or((List<Expression>) null));
    }

    @Test
    void givenListOfExpressionSubtype_whenNand_thenUnnamedExpressionWithChildrenReturned() {

        final BooleanExpression first = new BooleanExpression(() -> true);
        final BooleanExpression second = new BooleanExpression(() -> false);
        final List<BooleanExpression> children = List.of(first, second);

        final NandExpression expression = Operators.nand(children);

        assertEquals(NandExpression.DEFAULT_NAME, expression.name());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullList_whenNand_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Operators.nand((List<Expression>) null));
    }

    @Test
    void givenListOfExpressionSubtype_whenNor_thenUnnamedExpressionWithChildrenReturned() {

        final BooleanExpression first = new BooleanExpression(() -> true);
        final BooleanExpression second = new BooleanExpression(() -> false);
        final List<BooleanExpression> children = List.of(first, second);

        final NorExpression expression = Operators.nor(children);

        assertEquals(NorExpression.DEFAULT_NAME, expression.name());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullList_whenNor_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Operators.nor((List<Expression>) null));
    }

    @Test
    void givenListOfExpressionSubtype_whenXor_thenUnnamedExpressionWithChildrenReturned() {

        final BooleanExpression first = new BooleanExpression(() -> true);
        final BooleanExpression second = new BooleanExpression(() -> false);
        final List<BooleanExpression> children = List.of(first, second);

        final XorExpression expression = Operators.xor(children);

        assertEquals(XorExpression.DEFAULT_NAME, expression.name());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullList_whenXor_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Operators.xor((List<Expression>) null));
    }

    @Test
    void givenNullExpression_whenXnor_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> Operators.xnor((Expression[]) null)
        );
    }

    @Test
    void givenValidWrappedExpressions_whenXnor_thenCorrectExpressionReturned() {

        final Expression wrappedExpression = TestExpressions.tautology();
        final Expression expression = Operators.xnor(wrappedExpression);

        assertNotNull(expression);
        assertInstanceOf(XnorExpression.class, expression);
    }

    @Test
    void givenListOfExpressionSubtype_whenXnor_thenUnnamedExpressionWithChildrenReturned() {

        final BooleanExpression first = new BooleanExpression(() -> true);
        final BooleanExpression second = new BooleanExpression(() -> false);
        final List<BooleanExpression> children = List.of(first, second);

        final XnorExpression expression = Operators.xnor(children);

        assertEquals(XnorExpression.DEFAULT_NAME, expression.name());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullList_whenXnor_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Operators.xnor((List<Expression>) null));
    }

    @Test
    void givenVarargs_whenMajority_thenUnnamedExpressionWithChildrenReturned() {

        final BooleanExpression first = new BooleanExpression(() -> true);
        final BooleanExpression second = new BooleanExpression(() -> false);

        final MajorityExpression expression = Operators.majority(first, second);

        assertEquals("MAJORITY", expression.name());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenList_whenMajority_thenUnnamedExpressionWithChildrenReturned() {

        final BooleanExpression first = new BooleanExpression(() -> true);
        final BooleanExpression second = new BooleanExpression(() -> false);
        final List<BooleanExpression> children = List.of(first, second);

        final MajorityExpression expression = Operators.majority(children);

        assertEquals("MAJORITY", expression.name());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullList_whenMajority_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Operators.majority((List<Expression>) null));
    }

    @Test
    void givenVarargs_whenMinority_thenUnnamedExpressionWithChildrenReturned() {

        final BooleanExpression first = new BooleanExpression(() -> true);
        final BooleanExpression second = new BooleanExpression(() -> false);

        final MinorityExpression expression = Operators.minority(first, second);

        assertEquals("MINORITY", expression.name());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenList_whenMinority_thenUnnamedExpressionWithChildrenReturned() {

        final BooleanExpression first = new BooleanExpression(() -> true);
        final BooleanExpression second = new BooleanExpression(() -> false);
        final List<BooleanExpression> children = List.of(first, second);

        final MinorityExpression expression = Operators.minority(children);

        assertEquals("MINORITY", expression.name());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullList_whenMinority_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Operators.minority((List<Expression>) null));
    }

    @Test
    void givenVarargs_whenExactly_thenUnnamedExpressionWithChildrenReturned() {

        final BooleanExpression first = new BooleanExpression(() -> true);
        final BooleanExpression second = new BooleanExpression(() -> false);

        final ExactlyExpression expression = Operators.exactly(2, first, second);

        assertEquals("EXACTLY 2", expression.name());
        assertEquals(2, expression.count());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenList_whenExactly_thenUnnamedExpressionWithChildrenReturned() {

        final BooleanExpression first = new BooleanExpression(() -> true);
        final BooleanExpression second = new BooleanExpression(() -> false);
        final List<BooleanExpression> children = List.of(first, second);

        final ExactlyExpression expression = Operators.exactly(2, children);

        assertEquals("EXACTLY 2", expression.name());
        assertEquals(2, expression.count());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullList_whenExactly_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Operators.exactly(2, (List<Expression>) null));
    }

    @Test
    void givenVarargs_whenExactlyOne_thenUnnamedExpressionWithChildrenReturned() {

        final BooleanExpression first = new BooleanExpression(() -> true);
        final BooleanExpression second = new BooleanExpression(() -> false);

        final ExactlyExpression expression = Operators.exactlyOne(first, second);

        assertEquals("EXACTLY 1", expression.name());
        assertEquals(1, expression.count());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenList_whenExactlyOne_thenUnnamedExpressionWithChildrenReturned() {

        final BooleanExpression first = new BooleanExpression(() -> true);
        final BooleanExpression second = new BooleanExpression(() -> false);
        final List<BooleanExpression> children = List.of(first, second);

        final ExactlyExpression expression = Operators.exactlyOne(children);

        assertEquals("EXACTLY 1", expression.name());
        assertEquals(1, expression.count());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullList_whenExactlyOne_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Operators.exactlyOne((List<Expression>) null));
    }

    @Test
    void givenVarargs_whenUnanimous_thenUnnamedExpressionWithChildrenReturned() {

        final BooleanExpression first = new BooleanExpression(() -> true);
        final BooleanExpression second = new BooleanExpression(() -> false);

        final UnanimityExpression expression = Operators.unanimous(first, second);

        assertEquals("UNANIMOUS", expression.name());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenList_whenUnanimous_thenUnnamedExpressionWithChildrenReturned() {

        final BooleanExpression first = new BooleanExpression(() -> true);
        final BooleanExpression second = new BooleanExpression(() -> false);
        final List<BooleanExpression> children = List.of(first, second);

        final UnanimityExpression expression = Operators.unanimous(children);

        assertEquals("UNANIMOUS", expression.name());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullList_whenUnanimous_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Operators.unanimous((List<Expression>) null));
    }

    @Test
    void givenNegativeCount_whenCountingExpression_thenExceptionThrown() {
        assertThrows(InvalidExpressionException.class, () -> Operators.threshold(-1));
        assertThrows(InvalidExpressionException.class, () -> Operators.limit(-1));
        assertThrows(InvalidExpressionException.class, () -> Operators.exactly(-1));
    }
    @Test
    void givenVarargs_whenAtLeast_thenUnnamedExpressionWithChildrenReturned() {

        final BooleanExpression first = new BooleanExpression(() -> true);
        final BooleanExpression second = new BooleanExpression(() -> false);

        final ThresholdExpression expression = Operators.threshold(2, first, second);

        assertEquals("AT LEAST 2", expression.name());
        assertEquals(2, expression.threshold());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenList_whenAtLeast_thenUnnamedExpressionWithChildrenReturned() {

        final BooleanExpression first = new BooleanExpression(() -> true);
        final BooleanExpression second = new BooleanExpression(() -> false);
        final List<BooleanExpression> children = List.of(first, second);

        final ThresholdExpression expression = Operators.threshold(2, children);

        assertEquals("AT LEAST 2", expression.name());
        assertEquals(2, expression.threshold());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullList_whenAtLeast_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Operators.threshold(2, (List<Expression>) null));
    }

    @Test
    void givenVarargs_whenAtMost_thenUnnamedExpressionWithChildrenReturned() {

        final BooleanExpression first = new BooleanExpression(() -> true);
        final BooleanExpression second = new BooleanExpression(() -> false);

        final LimitExpression expression = Operators.limit(2, first, second);

        assertEquals("AT MOST 2", expression.name());
        assertEquals(2, expression.limit());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenList_whenAtMost_thenUnnamedExpressionWithChildrenReturned() {

        final BooleanExpression first = new BooleanExpression(() -> true);
        final BooleanExpression second = new BooleanExpression(() -> false);
        final List<BooleanExpression> children = List.of(first, second);

        final LimitExpression expression = Operators.limit(2, children);

        assertEquals("AT MOST 2", expression.name());
        assertEquals(2, expression.limit());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullList_whenAtMost_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Operators.limit(2, (List<Expression>) null));
    }
}
