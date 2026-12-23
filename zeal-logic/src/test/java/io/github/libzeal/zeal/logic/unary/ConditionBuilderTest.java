package io.github.libzeal.zeal.logic.unary;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.Text;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.*;

class ConditionBuilderTest {

    @Test
    void givenNullCondition_whenOf_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> ConditionBuilder.of(null));
    }

    @Test
    void givenNullObservation_whenObserving_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> ConditionBuilder.observing(null));
    }

    @Test
    void givenNullCondition_whenPassesIf_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> ConditionBuilder.observing(Object::hashCode).passesIf(null));
    }

    @Test
    void givenNullName_whenName_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> ConditionBuilder.of(o -> true).name(null));
    }

    @Test
    void givenNoFieldsSet_whenEvaluate_thenDefaultsUsed() {

        final Evaluation evaluation = ConditionBuilder.of((String s) -> true)
                .build()
                .bind("foo")
                .evaluate();

        assertTrue(evaluation.isTrue());
        assertEquals(Expression.DEFAULT_NAME, evaluation.name());
        assertEquals("<not set>", evaluation.rationale().expected().text());
        assertEquals("foo", evaluation.rationale().actual().text());
        assertFalse(evaluation.rationale().hint().isPresent());
    }

    @Test
    void givenFieldsAsStrings_whenEvaluate_thenFieldsUsed() {

        final Evaluation evaluation = ConditionBuilder.of((String s) -> false)
                .name("someName")
                .expected("foo")
                .actual("bar")
                .hint("baz")
                .build()
                .bind("subject")
                .evaluate();

        assertFalse(evaluation.isTrue());
        assertEquals("someName", evaluation.name());
        assertEquals("foo", evaluation.rationale().expected().text());
        assertEquals("bar", evaluation.rationale().actual().text());
        assertEquals("baz", evaluation.rationale().hint().orElse(null));
    }

    @Test
    void givenExpectedValue_whenEvaluate_thenExpectedIsDescribed() {

        final Evaluation evaluation = ConditionBuilder.of((String s) -> true)
                .expectedValue(new int[]{1, 2})
                .build()
                .bind("foo")
                .evaluate();

        assertEquals("[1, 2]", evaluation.rationale().expected().text());
    }

    @Test
    void givenAbnormallyLargeExpectedValue_whenEvaluate_thenOmittedCharactersRecorded() {

        final String large = "a".repeat(20_000);

        final Evaluation evaluation = ConditionBuilder.of((String s) -> true)
                .expectedValue(large)
                .build()
                .bind("foo")
                .evaluate();

        assertTrue(((Text) evaluation.rationale().expected()).isTruncated());
    }

    @Test
    void givenAbnormallyLongComputedActual_whenEvaluate_thenOmittedCharactersRecorded() {

        final Evaluation evaluation = ConditionBuilder.of((String s) -> true)
                .actual(context -> "a".repeat(20_000))
                .build()
                .bind("foo")
                .evaluate();

        assertTrue(((Text) evaluation.rationale().actual()).isTruncated());
    }

    @Test
    void givenComputedActualReturningNull_whenEvaluate_thenExceptionThrown() {

        final Expression expression = ConditionBuilder.of((String s) -> true)
                .actual(context -> null)
                .build()
                .bind("foo");

        assertThrows(NullPointerException.class, expression::evaluate);
    }

    @Test
    void givenActualValue_whenEvaluate_thenActualIsDescribed() {

        final Evaluation evaluation = ConditionBuilder.of((String s) -> true)
                .actualValue(context -> context.subject() == null ? null : context.subject().length())
                .build()
                .bind("foo")
                .evaluate();

        assertEquals("3", evaluation.rationale().actual().text());
    }

    @Test
    void givenAllHints_whenConditionPasses_thenExplanationAndNegatedHintUsed() {

        final Evaluation evaluation = allHints(true).bind("foo").evaluate();

        assertEquals("explanation", evaluation.rationale().hint().orElseThrow());
        assertEquals("negatedHint", evaluation.rationale().negatedHint().orElseThrow());
    }

    @Test
    void givenAllHints_whenConditionFails_thenHintAndNegatedExplanationUsed() {

        final Evaluation evaluation = allHints(false).bind("foo").evaluate();

        assertEquals("hint", evaluation.rationale().hint().orElseThrow());
        assertEquals("negatedExplanation", evaluation.rationale().negatedHint().orElseThrow());
    }

    @Test
    void givenAllHints_whenNegatedConditionFails_thenNegatedHintAndExpectedUsed() {

        final Evaluation evaluation = allHints(true).negated("negated").bind("foo").evaluate();

        assertFalse(evaluation.isTrue());
        assertEquals("negated", evaluation.name());
        assertEquals("notFoo", evaluation.rationale().expected().text());
        assertEquals("foo", evaluation.rationale().negatedExpected().text());
        assertEquals("negatedHint", evaluation.rationale().hint().orElseThrow());
        assertEquals("explanation", evaluation.rationale().negatedHint().orElseThrow());
    }

    @Test
    void givenAllHints_whenNegatedConditionPasses_thenNegatedExplanationUsed() {

        final Evaluation evaluation = allHints(false).negated("negated").bind("foo").evaluate();

        assertTrue(evaluation.isTrue());
        assertEquals("negatedExplanation", evaluation.rationale().hint().orElseThrow());
        assertEquals("hint", evaluation.rationale().negatedHint().orElseThrow());
    }

    @Test
    void givenNullSubjectAndNotNullable_whenNegatedEvaluated_thenStillFails() {

        final Evaluation evaluation = allHints(false).negated("negated").bind(null).evaluate();

        assertFalse(evaluation.isTrue());
    }

    @Test
    void givenActualUsingPassed_whenNegated_thenActualReflectsCheckOutcome() {

        final Evaluation evaluation = ConditionBuilder.<String>of(s -> true)
                .actual(context -> context.passed() ? "satisfied" : "unsatisfied")
                .build()
                .negated("negated")
                .bind("foo")
                .evaluate();

        assertFalse(evaluation.isTrue());
        assertEquals("satisfied", evaluation.rationale().actual().text());
    }

    private static Condition<String> allHints(final boolean passes) {
        return ConditionBuilder.<String>of(s -> passes)
                .expected("foo")
                .negatedExpected("notFoo")
                .hint("hint")
                .explanation("explanation")
                .negatedHint("negatedHint")
                .negatedExplanation("negatedExplanation")
                .build();
    }

    @Test
    void givenObserving_whenEvaluate_thenConditionTestsObservedValueAndActualDefaultsToIt() {

        final Evaluation evaluation = ConditionBuilder.observing(String::length)
                .passesIf(length -> length == 3)
                .build()
                .bind("abc")
                .evaluate();

        assertTrue(evaluation.isTrue());
        assertEquals("3", evaluation.rationale().actual().text());
    }

    @Test
    void givenNullSubjectAndNotNullable_whenEvaluate_thenFalseAndActualIsNull() {

        final Evaluation evaluation = ConditionBuilder.observing(String::length)
                .passesIf(length -> true)
                .build()
                .bind(null)
                .evaluate();

        assertFalse(evaluation.isTrue());
        assertEquals("(null)", evaluation.rationale().actual().text());
    }

    @Test
    void givenNullSubjectAndNullable_whenEvaluate_thenConditionTestsNull() {

        final Evaluation evaluation = ConditionBuilder.of((String s) -> s == null)
                .nullable()
                .build()
                .bind(null)
                .evaluate();

        assertTrue(evaluation.isTrue());
    }

    @Test
    void givenBuilderChangedAfterBuild_whenEvaluate_thenBuiltExpressionUnchanged() {

        final ConditionBuilder<String, String> builder = ConditionBuilder.of((String s) -> true)
                .name("before");
        final Condition<String> expression = builder.build();

        builder.name("after");

        assertEquals("before", expression.bind("foo").evaluate().name());
    }

    @Test
    void givenPredicateOfSupertype_whenOf_thenBuilderOfSubtypeCreated() {

        final Predicate<Object> nonNull = Objects::nonNull;

        final Evaluation evaluation = ConditionBuilder.<String>of(nonNull)
                .build()
                .bind("foo")
                .evaluate();

        assertTrue(evaluation.isTrue());
    }

    @Test
    void givenFunctionAndPredicateOfSupertypes_whenObservingAndPassesIf_thenBuilderCreated() {

        final Function<Object, String> describe = Object::toString;
        final Predicate<CharSequence> notEmpty = s -> !s.isEmpty();

        final Evaluation evaluation = ConditionBuilder.<Integer, CharSequence>observing(describe)
                .passesIf(notEmpty)
                .build()
                .bind(1)
                .evaluate();

        assertTrue(evaluation.isTrue());
    }

    @Test
    void givenNullNegatedExpectedString_whenNegatedExpected_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> ConditionBuilder.of(s -> true).negatedExpected((String) null));
    }

    @Test
    void givenNullNegatedHintField_whenNegatedHint_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> ConditionBuilder.of(s -> true).negatedHint((ObservableUnaryExpression.Message<Object, Object>) null)
        );
    }

    @Test
    void givenNullNegatedHintString_whenNegatedHint_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> ConditionBuilder.of(s -> true).negatedHint((String) null));
    }

    @Test
    void givenExpectedDescription_whenEvaluate_thenExpectedUsed() {

        final Description expected = Description.of(List.of("Frodo", "Sam"));
        final Evaluation evaluation = ConditionBuilder.<String>of(s -> true)
                .expected(expected)
                .build()
                .bind("Frodo")
                .evaluate();

        assertEquals(expected, evaluation.rationale().expected());
        assertEquals(new Description.Negated(expected), evaluation.rationale().negatedExpected());
    }

    @Test
    void givenNegatedExpectedDescription_whenEvaluate_thenNegatedExpectedUsed() {

        final Description negatedExpected = Description.of(List.of("Merry", "Pippin"));
        final Evaluation evaluation = ConditionBuilder.<String>of(s -> true)
                .expected("Frodo")
                .negatedExpected(negatedExpected)
                .build()
                .bind("Frodo")
                .evaluate();

        assertEquals(negatedExpected, evaluation.rationale().negatedExpected());
    }

    @Test
    void givenActualDescription_whenEvaluate_thenActualComputedFromContext() {

        final Evaluation evaluation = ConditionBuilder.<String>of(s -> true)
                .actualDescription(context -> Description.of(List.of(context.subject(), "Sam")))
                .build()
                .bind("Frodo")
                .evaluate();

        assertEquals(Description.of(List.of("Frodo", "Sam")), evaluation.rationale().actual());
    }

    @Test
    void givenNullDescriptions_whenSet_thenExceptionThrown() {

        final ConditionBuilder<Object, Object> builder = ConditionBuilder.of(s -> true);

        assertThrows(NullPointerException.class, () -> builder.expected((Description) null));
        assertThrows(NullPointerException.class, () -> builder.negatedExpected((Description) null));
        assertThrows(NullPointerException.class, () -> builder.actualDescription(null));
    }

    @Test
    void givenActualDescriptionReturningNull_whenEvaluate_thenExceptionThrown() {

        final Condition<String> condition = ConditionBuilder.<String>of(s -> false)
                .actualDescription(context -> null)
                .build();

        assertThrows(NullPointerException.class, () -> condition.bind("Frodo").evaluate().rationale().actual());
    }

    @Test
    void givenNoNegatedFields_whenEvaluate_thenNegatedHintDefaultsToExplanation() {

        final Evaluation evaluation = ConditionBuilder.<String>of(s -> true)
                .expected("foo")
                .explanation("bar")
                .build()
                .bind("baz")
                .evaluate();

        assertEquals("not[foo]", evaluation.rationale().negatedExpected().text());
        assertEquals("bar", evaluation.rationale().negatedHint().orElseThrow());
    }

    @Test
    void givenHintOnly_whenEvaluateFailing_thenNegatedExplanationDefaultsToHint() {

        final Evaluation evaluation = ConditionBuilder.<String>of(s -> false)
                .hint("foo")
                .build()
                .bind("baz")
                .evaluate();

        assertEquals("foo", evaluation.rationale().hint().orElseThrow());
        assertEquals("foo", evaluation.rationale().negatedHint().orElseThrow());
    }

    @Test
    void givenNoHints_whenEvaluate_thenNoNegatedHint() {

        final Evaluation evaluation = ConditionBuilder.<String>of(s -> true)
                .build()
                .bind("baz")
                .evaluate();

        assertFalse(evaluation.rationale().negatedHint().isPresent());
    }

    @Test
    void givenNegatedHints_whenEvaluate_thenDefaultsOverridden() {

        final Condition<String> condition = ConditionBuilder.<String>of(s -> s.equals("pass"))
                .hint("hint")
                .explanation("explanation")
                .negatedHint("negatedHint")
                .negatedExplanation("negatedExplanation")
                .build();

        assertEquals("negatedHint", condition.bind("pass").evaluate().rationale().negatedHint().orElseThrow());
        assertEquals("negatedExplanation", condition.bind("fail").evaluate().rationale().negatedHint().orElseThrow());
    }

    @Test
    void givenNegatedStrings_whenEvaluate_thenNegatedFieldsUsed() {

        final Evaluation evaluation = ConditionBuilder.<String>of(s -> true)
                .expected("foo")
                .explanation("bar")
                .negatedExpected("notFoo")
                .negatedHint("notBar")
                .build()
                .bind("baz")
                .evaluate();

        assertEquals("notFoo", evaluation.rationale().negatedExpected().text());
        assertEquals("notBar", evaluation.rationale().negatedHint().orElseThrow());
    }

    @Test
    void givenNegatedHint_whenEvaluate_thenHintComputedFromContext() {

        final Evaluation evaluation = ConditionBuilder.<String, Integer>observing(String::length)
                .passesIf(length -> length == 3)
                .negatedHint(context -> "Subject " + context.subject() + " passed: " + context.passed())
                .build()
                .bind("baz")
                .evaluate();

        assertEquals("Subject baz passed: true", evaluation.rationale().negatedHint().orElseThrow());
    }

    @Test
    void givenNullSubjectAndNotNullable_whenEvaluate_thenNegatedExpectedComputed() {

        final Evaluation evaluation = ConditionBuilder.<String>of(s -> true)
                .expected("foo")
                .negatedExpected("notFoo")
                .build()
                .bind(null)
                .evaluate();

        assertFalse(evaluation.isTrue());
        assertEquals("notFoo", evaluation.rationale().negatedExpected().text());
    }
}
