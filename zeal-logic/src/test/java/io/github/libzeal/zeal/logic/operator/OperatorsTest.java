package io.github.libzeal.zeal.logic.operator;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.Expressions;
import io.github.libzeal.zeal.logic.InvalidExpressionException;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.evaluation.Rationale;
import io.github.libzeal.zeal.logic.test.TestExpressions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static io.github.libzeal.zeal.logic.test.NamedExpressions.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class OperatorsTest {

    // -------------------------------------------------------------------------
    // not
    // -------------------------------------------------------------------------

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

    // -------------------------------------------------------------------------
    // and
    // -------------------------------------------------------------------------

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
    void givenListOfExpressionSubtype_whenAnd_thenUnnamedExpressionWithChildrenReturned() {

        final Expression first = Expressions.of(() -> true);
        final Expression second = Expressions.of(() -> false);
        final List<Expression> children = List.of(first, second);

        final AndExpression expression = Operators.and(children);

        assertEquals(AndExpression.DEFAULT_NAME, expression.name().toString());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullList_whenAnd_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Operators.and((List<Expression>) null));
    }

    // -------------------------------------------------------------------------
    // or
    // -------------------------------------------------------------------------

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
    void givenListOfExpressionSubtype_whenOr_thenUnnamedExpressionWithChildrenReturned() {

        final Expression first = Expressions.of(() -> true);
        final Expression second = Expressions.of(() -> false);
        final List<Expression> children = List.of(first, second);

        final OrExpression expression = Operators.or(children);

        assertEquals(OrExpression.DEFAULT_NAME, expression.name().toString());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullList_whenOr_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Operators.or((List<Expression>) null));
    }

    // -------------------------------------------------------------------------
    // nand
    // -------------------------------------------------------------------------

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
    void givenListOfExpressionSubtype_whenNand_thenUnnamedExpressionWithChildrenReturned() {

        final Expression first = Expressions.of(() -> true);
        final Expression second = Expressions.of(() -> false);
        final List<Expression> children = List.of(first, second);

        final NandExpression expression = Operators.nand(children);

        assertEquals(NandExpression.DEFAULT_NAME, expression.name().toString());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullList_whenNand_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Operators.nand((List<Expression>) null));
    }

    // -------------------------------------------------------------------------
    // nor
    // -------------------------------------------------------------------------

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
    void givenListOfExpressionSubtype_whenNor_thenUnnamedExpressionWithChildrenReturned() {

        final Expression first = Expressions.of(() -> true);
        final Expression second = Expressions.of(() -> false);
        final List<Expression> children = List.of(first, second);

        final NorExpression expression = Operators.nor(children);

        assertEquals(NorExpression.DEFAULT_NAME, expression.name().toString());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullList_whenNor_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Operators.nor((List<Expression>) null));
    }

    // -------------------------------------------------------------------------
    // xor
    // -------------------------------------------------------------------------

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
    void givenListOfExpressionSubtype_whenXor_thenUnnamedExpressionWithChildrenReturned() {

        final Expression first = Expressions.of(() -> true);
        final Expression second = Expressions.of(() -> false);
        final List<Expression> children = List.of(first, second);

        final XorExpression expression = Operators.xor(children);

        assertEquals(XorExpression.DEFAULT_NAME, expression.name().toString());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullList_whenXor_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Operators.xor((List<Expression>) null));
    }

    // -------------------------------------------------------------------------
    // xnor
    // -------------------------------------------------------------------------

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

        final Expression first = Expressions.of(() -> true);
        final Expression second = Expressions.of(() -> false);
        final List<Expression> children = List.of(first, second);

        final XnorExpression expression = Operators.xnor(children);

        assertEquals(XnorExpression.DEFAULT_NAME, expression.name().toString());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullList_whenXnor_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Operators.xnor((List<Expression>) null));
    }

    // -------------------------------------------------------------------------
    // majority
    // -------------------------------------------------------------------------

    @Test
    void givenVarargs_whenMajority_thenUnnamedExpressionWithChildrenReturned() {

        final Expression first = Expressions.of(() -> true);
        final Expression second = Expressions.of(() -> false);

        final MajorityExpression expression = Operators.majority(first, second);

        assertEquals("Majority", expression.name().toString());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenList_whenMajority_thenUnnamedExpressionWithChildrenReturned() {

        final Expression first = Expressions.of(() -> true);
        final Expression second = Expressions.of(() -> false);
        final List<Expression> children = List.of(first, second);

        final MajorityExpression expression = Operators.majority(children);

        assertEquals("Majority", expression.name().toString());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullList_whenMajority_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Operators.majority((List<Expression>) null));
    }

    // -------------------------------------------------------------------------
    // minority
    // -------------------------------------------------------------------------

    @Test
    void givenVarargs_whenMinority_thenUnnamedExpressionWithChildrenReturned() {

        final Expression first = Expressions.of(() -> true);
        final Expression second = Expressions.of(() -> false);

        final MinorityExpression expression = Operators.minority(first, second);

        assertEquals("Minority", expression.name().toString());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenList_whenMinority_thenUnnamedExpressionWithChildrenReturned() {

        final Expression first = Expressions.of(() -> true);
        final Expression second = Expressions.of(() -> false);
        final List<Expression> children = List.of(first, second);

        final MinorityExpression expression = Operators.minority(children);

        assertEquals("Minority", expression.name().toString());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullList_whenMinority_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Operators.minority((List<Expression>) null));
    }

    // -------------------------------------------------------------------------
    // exactly
    // -------------------------------------------------------------------------

    @Test
    void givenVarargs_whenExactly_thenUnnamedExpressionWithChildrenReturned() {

        final Expression first = Expressions.of(() -> true);
        final Expression second = Expressions.of(() -> false);

        final ExactlyExpression expression = Operators.exactly(2, first, second);

        assertEquals("Exactly 2", expression.name().toString());
        assertEquals(2, expression.count());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenList_whenExactly_thenUnnamedExpressionWithChildrenReturned() {

        final Expression first = Expressions.of(() -> true);
        final Expression second = Expressions.of(() -> false);
        final List<Expression> children = List.of(first, second);

        final ExactlyExpression expression = Operators.exactly(2, children);

        assertEquals("Exactly 2", expression.name().toString());
        assertEquals(2, expression.count());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullList_whenExactly_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Operators.exactly(2, (List<Expression>) null));
    }

    // -------------------------------------------------------------------------
    // exactlyOne
    // -------------------------------------------------------------------------

    @Test
    void givenVarargs_whenExactlyOne_thenUnnamedExpressionWithChildrenReturned() {

        final Expression first = Expressions.of(() -> true);
        final Expression second = Expressions.of(() -> false);

        final ExactlyExpression expression = Operators.exactlyOne(first, second);

        assertEquals("Exactly 1", expression.name().toString());
        assertEquals(1, expression.count());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenList_whenExactlyOne_thenUnnamedExpressionWithChildrenReturned() {

        final Expression first = Expressions.of(() -> true);
        final Expression second = Expressions.of(() -> false);
        final List<Expression> children = List.of(first, second);

        final ExactlyExpression expression = Operators.exactlyOne(children);

        assertEquals("Exactly 1", expression.name().toString());
        assertEquals(1, expression.count());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullList_whenExactlyOne_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Operators.exactlyOne((List<Expression>) null));
    }

    // -------------------------------------------------------------------------
    // unanimous
    // -------------------------------------------------------------------------

    @Test
    void givenVarargs_whenUnanimous_thenUnnamedExpressionWithChildrenReturned() {

        final Expression first = Expressions.of(() -> true);
        final Expression second = Expressions.of(() -> false);

        final UnanimityExpression expression = Operators.unanimous(first, second);

        assertEquals("Unanimous", expression.name().toString());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenList_whenUnanimous_thenUnnamedExpressionWithChildrenReturned() {

        final Expression first = Expressions.of(() -> true);
        final Expression second = Expressions.of(() -> false);
        final List<Expression> children = List.of(first, second);

        final UnanimityExpression expression = Operators.unanimous(children);

        assertEquals("Unanimous", expression.name().toString());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullList_whenUnanimous_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Operators.unanimous((List<Expression>) null));
    }

    // -------------------------------------------------------------------------
    // Several operators
    // -------------------------------------------------------------------------

    @Test
    void givenNegativeCount_whenCountingExpression_thenExceptionThrown() {
        assertThrows(InvalidExpressionException.class, () -> Operators.threshold(-1));
        assertThrows(InvalidExpressionException.class, () -> Operators.limit(-1));
        assertThrows(InvalidExpressionException.class, () -> Operators.exactly(-1));
    }

    @Test
    void givenNullOperand_whenPositionalOperator_thenExceptionThrown() {

        final Expression operand = Expressions.of(() -> true);

        assertThrows(NullPointerException.class, () -> Operators.implies(null, operand));
        assertThrows(NullPointerException.class, () -> Operators.iff(operand, null));
        assertThrows(NullPointerException.class, () -> Operators.ifThenElse(operand, operand, null));
    }

    private static Stream<Arguments> namedOperators() {

        final Description name = ConditionName.of("isMemberOf", List.of("Frodo", "Sam"));
        final Expression child = Expressions.tautology();
        final List<Expression> children = List.of(child);

        return Stream.of(
                arguments(name, AndExpression.named(name, children)),
                arguments(name, OrExpression.named(name, children)),
                arguments(name, NorExpression.named(name, children)),
                arguments(name, NotExpression.named(name, child)),
                arguments(name, NandExpression.named(name, children)),
                arguments(name, XorExpression.named(name, children)),
                arguments(name, XnorExpression.named(name, children)),
                arguments(name, MajorityExpression.named(name, children)),
                arguments(name, MinorityExpression.named(name, children)),
                arguments(name, UnanimityExpression.named(name, children)),
                arguments(name, ThresholdExpression.named(name, 1, children)),
                arguments(name, LimitExpression.named(name, 1, children)),
                arguments(name, ExactlyExpression.named(name, 1, children)),
                arguments(name, BetweenExpression.named(name, 0, 1, children)),
                arguments(name, ImplicationExpression.named(name, child, child)),
                arguments(name, EquivalenceExpression.named(name, child, child)),
                arguments(name, IfThenElseExpression.named(name, child, child, child))
        );
    }

    @ParameterizedTest
    @MethodSource("namedOperators")
    void givenDescriptionName_whenNamed_thenValuesInNameKept(final Description name, final Expression expression) {
        assertEquals(name, expression.evaluate(defaults()).name());
    }

    @Test
    void whenMaskRationale_thenWordingKept() {

        final List<Expression> expressions = List.of(
                Operators.not(t("a")),
                Operators.and(f("a"), t("b")),
                Operators.or(t("a"), f("b")),
                Operators.xor(t("a"), f("b")),
                Operators.ifThenElse(t("a"), t("b"), f("c"))
        );

        for (final Expression expression : expressions) {

            final Rationale rationale = expression.evaluate(defaults()).rationale();

            assertEquals(rationale.expected(), rationale.expected().masked());
            assertEquals(rationale.negatedExpected(), rationale.negatedExpected().masked());
            assertEquals(rationale.actual(), rationale.actual().masked());
        }
    }

    // -------------------------------------------------------------------------
    // threshold
    // -------------------------------------------------------------------------

    @Test
    void givenVarargs_whenAtLeast_thenUnnamedExpressionWithChildrenReturned() {

        final Expression first = Expressions.of(() -> true);
        final Expression second = Expressions.of(() -> false);

        final ThresholdExpression expression = Operators.threshold(2, first, second);

        assertEquals("Threshold 2", expression.name().toString());
        assertEquals(2, expression.threshold());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenList_whenAtLeast_thenUnnamedExpressionWithChildrenReturned() {

        final Expression first = Expressions.of(() -> true);
        final Expression second = Expressions.of(() -> false);
        final List<Expression> children = List.of(first, second);

        final ThresholdExpression expression = Operators.threshold(2, children);

        assertEquals("Threshold 2", expression.name().toString());
        assertEquals(2, expression.threshold());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullList_whenAtLeast_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Operators.threshold(2, (List<Expression>) null));
    }

    // -------------------------------------------------------------------------
    // limit
    // -------------------------------------------------------------------------

    @Test
    void givenVarargs_whenAtMost_thenUnnamedExpressionWithChildrenReturned() {

        final Expression first = Expressions.of(() -> true);
        final Expression second = Expressions.of(() -> false);

        final LimitExpression expression = Operators.limit(2, first, second);

        assertEquals("Limit 2", expression.name().toString());
        assertEquals(2, expression.limit());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenList_whenAtMost_thenUnnamedExpressionWithChildrenReturned() {

        final Expression first = Expressions.of(() -> true);
        final Expression second = Expressions.of(() -> false);
        final List<Expression> children = List.of(first, second);

        final LimitExpression expression = Operators.limit(2, children);

        assertEquals("Limit 2", expression.name().toString());
        assertEquals(2, expression.limit());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullList_whenAtMost_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Operators.limit(2, (List<Expression>) null));
    }

    // -------------------------------------------------------------------------
    // between
    // -------------------------------------------------------------------------

    @Test
    void givenVarargs_whenBetween_thenUnnamedExpressionWithRangeAndChildrenReturned() {

        final Expression first = Expressions.of(() -> true);
        final Expression second = Expressions.of(() -> false);

        final BetweenExpression expression = Operators.between(1, 2, first, second);

        assertEquals("Between 1 and 2", expression.name().toString());
        assertEquals(1, expression.minimum());
        assertEquals(2, expression.maximum());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenList_whenBetween_thenUnnamedExpressionWithRangeAndChildrenReturned() {

        final Expression first = Expressions.of(() -> true);
        final Expression second = Expressions.of(() -> false);
        final List<Expression> children = List.of(first, second);

        final BetweenExpression expression = Operators.between(1, 2, children);

        assertEquals("Between 1 and 2", expression.name().toString());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullList_whenBetween_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Operators.between(1, 2, (List<Expression>) null));
    }

    @Test
    void givenInvalidRange_whenBetween_thenExceptionThrown() {
        assertThrows(InvalidExpressionException.class, () -> Operators.between(-1, 2));
        assertThrows(InvalidExpressionException.class, () -> Operators.between(3, 2));
    }

    // -------------------------------------------------------------------------
    // implies
    // -------------------------------------------------------------------------

    @Test
    void givenOperands_whenImplies_thenUnnamedExpressionWithOperandsReturned() {

        final Expression antecedent = Expressions.of(() -> true);
        final Expression consequent = Expressions.of(() -> false);

        final ImplicationExpression expression = Operators.implies(antecedent, consequent);

        assertEquals("Implies", expression.name().toString());
        assertSame(antecedent, expression.antecedent());
        assertSame(consequent, expression.consequent());
    }

    // -------------------------------------------------------------------------
    // iff
    // -------------------------------------------------------------------------

    @Test
    void givenOperands_whenIff_thenUnnamedExpressionWithOperandsReturned() {

        final Expression left = Expressions.of(() -> true);
        final Expression right = Expressions.of(() -> false);

        final EquivalenceExpression expression = Operators.iff(left, right);

        assertEquals("Iff", expression.name().toString());
        assertSame(left, expression.left());
        assertSame(right, expression.right());
    }

    // -------------------------------------------------------------------------
    // ifThenElse
    // -------------------------------------------------------------------------

    @Test
    void givenOperands_whenIfThenElse_thenUnnamedExpressionWithOperandsReturned() {

        final Expression condition = Expressions.of(() -> true);
        final Expression then = Expressions.of(() -> false);
        final Expression otherwise = Expressions.of(() -> true);

        final IfThenElseExpression expression = Operators.ifThenElse(condition, then, otherwise);

        assertEquals("If-Then-Else", expression.name().toString());
        assertSame(condition, expression.condition());
        assertSame(then, expression.then());
        assertSame(otherwise, expression.otherwise());
    }
}
