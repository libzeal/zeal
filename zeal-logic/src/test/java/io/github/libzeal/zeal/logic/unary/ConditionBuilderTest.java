package io.github.libzeal.zeal.logic.unary;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import io.github.libzeal.zeal.logic.describe.Description.Text;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.Rationale;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class ConditionBuilderTest {

    private static final List<Integer> MANY = IntStream.range(0, 100).boxed().toList();

    // -------------------------------------------------------------------------
    // of
    // -------------------------------------------------------------------------

    @Test
    void givenNullCondition_whenOf_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> ConditionBuilder.of(null));
    }

    @Test
    void givenPredicateOfSupertype_whenOf_thenBuilderOfSubtypeCreated() {

        final Predicate<Object> nonNull = Objects::nonNull;

        final Evaluation evaluation = ConditionBuilder.<String>of(nonNull)
                .build()
                .bind("foo")
                .evaluate(defaults());

        assertTrue(evaluation.isTrue());
    }

    // -------------------------------------------------------------------------
    // observing
    // -------------------------------------------------------------------------

    @Test
    void givenNullObservation_whenObserving_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> ConditionBuilder.observing(null));
    }

    @Test
    void givenObserving_whenEvaluate_thenConditionTestsObservedValueAndActualDefaultsToIt() {

        final Evaluation evaluation = ConditionBuilder.observing(String::length)
                .passesIf(length -> length == 3)
                .build()
                .bind("abc")
                .evaluate(defaults());

        assertTrue(evaluation.isTrue());
        assertEquals("3", evaluation.rationale().actual().toString());
    }

    @Test
    void givenFunctionAndPredicateOfSupertypes_whenObservingAndPassesIf_thenBuilderCreated() {

        final Function<Object, String> describe = Object::toString;
        final Predicate<CharSequence> notEmpty = s -> !s.isEmpty();

        final Evaluation evaluation = ConditionBuilder.<Integer, CharSequence>observing(describe)
                .passesIf(notEmpty)
                .build()
                .bind(1)
                .evaluate(defaults());

        assertTrue(evaluation.isTrue());
    }

    // -------------------------------------------------------------------------
    // passesIf
    // -------------------------------------------------------------------------

    @Test
    void givenNullCondition_whenPassesIf_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> ConditionBuilder.observing(Object::hashCode).passesIf(null));
    }

    // -------------------------------------------------------------------------
    // name
    // -------------------------------------------------------------------------

    @Test
    void givenNullName_whenName_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> ConditionBuilder.of(o -> true).name((String) null));
        assertThrows(NullPointerException.class, () -> ConditionBuilder.of(o -> true).name((Description) null));
    }

    // -------------------------------------------------------------------------
    // build
    // -------------------------------------------------------------------------

    @Test
    void givenNoFieldsSet_whenEvaluate_thenDefaultsUsed() {

        final Evaluation evaluation = ConditionBuilder.of((String s) -> true)
                .build()
                .bind("foo")
                .evaluate(defaults());

        assertTrue(evaluation.isTrue());
        assertEquals(Expression.DEFAULT_NAME, evaluation.name());
        assertEquals("<not set>", evaluation.rationale().expected().toString());
        assertEquals("foo", evaluation.rationale().actual().toString());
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
                .evaluate(defaults());

        assertFalse(evaluation.isTrue());
        assertEquals("someName", evaluation.name().toString());
        assertEquals("foo", evaluation.rationale().expected().toString());
        assertEquals("bar", evaluation.rationale().actual().toString());
        assertEquals("baz", evaluation.rationale().hint().map(Description::toString).orElse(null));
    }

    @Test
    void givenBuilderChangedAfterBuild_whenEvaluate_thenBuiltExpressionUnchanged() {

        final ConditionBuilder<String, String> builder = ConditionBuilder.of((String s) -> true)
                .name("before");
        final Condition<String> expression = builder.build();

        builder.name("after");

        assertEquals("before", expression.bind("foo").evaluate(defaults()).name().toString());
    }

    private static Condition<List<Integer>> manyIsExpected(final boolean passes) {
        return ConditionBuilder.of((List<Integer> list) -> passes)
                .expectedValue(MANY)
                .build();
    }

    @Test
    void givenManyElements_whenEvaluationIsFalse_thenValuesCapturedInFull() {
        assertCaptured(Description.of(MANY), manyIsExpected(false).bind(MANY).evaluate(defaults()));
    }

    @Test
    void givenManyElements_whenEvaluationIsTrue_thenValuesSummarized() {
        assertCaptured(Description.summaryOf(MANY), manyIsExpected(true).bind(MANY).evaluate(defaults()));
    }

    @Test
    void givenManyElements_whenNegationIsFalse_thenValuesCapturedInFull() {

        final Evaluation evaluation = manyIsExpected(true).negated(Phrase.of("negated")).bind(MANY).evaluate(defaults());

        assertTrue(evaluation.isFalse());
        assertEquals(Description.of(MANY), evaluation.rationale().negatedExpected());
        assertEquals(Description.of(MANY), evaluation.rationale().actual());
    }

    @Test
    void givenManyElements_whenNegationIsTrue_thenValuesSummarized() {

        final Evaluation evaluation = manyIsExpected(false).negated(Phrase.of("negated")).bind(MANY).evaluate(defaults());

        assertTrue(evaluation.isTrue());
        assertEquals(Description.summaryOf(MANY), evaluation.rationale().negatedExpected());
        assertEquals(Description.summaryOf(MANY), evaluation.rationale().actual());
    }

    private static void assertAllDescribedAs(final Description expected, final Rationale rationale) {
        assertEquals(expected, rationale.expected());
        assertEquals(expected, rationale.negatedExpected());
        assertEquals(expected, rationale.actual());
        assertEquals(expected, rationale.hint().orElseThrow());
        assertEquals(expected, rationale.negatedHint().orElseThrow());
    }

    private static Stream<Arguments> resultsAndNegations() {
        return Stream.of(
                arguments(true, false),
                arguments(false, false),
                arguments(true, true),
                arguments(false, true)
        );
    }

    @ParameterizedTest(name = "passes: {0}, negated: {1}")
    @MethodSource("resultsAndNegations")
    void givenStatementsWithManyElements_whenEvaluate_thenCapturedBasedOnResult(final boolean passes, final boolean negated) {

        final Condition<List<Integer>> condition = manyInStatements(passes).build();
        final Evaluation evaluation = (negated ? condition.negated("negated") : condition).bind(MANY).evaluate(defaults());
        final Description captured = evaluation.isTrue() ? Description.summaryOf(MANY) : Description.of(MANY);

        assertEquals(passes != negated, evaluation.isTrue());
        assertAllDescribedAs(Phrase.of("values = ").append(captured), evaluation.rationale());
    }

    // -------------------------------------------------------------------------
    // expectedValue
    // -------------------------------------------------------------------------

    @Test
    void givenExpectedValue_whenEvaluate_thenExpectedIsDescribed() {

        final Evaluation evaluation = ConditionBuilder.of((String s) -> true)
                .expectedValue(new int[]{1, 2})
                .build()
                .bind("foo")
                .evaluate(defaults());

        assertEquals("[1, 2]", evaluation.rationale().expected().toString());
    }

    @Test
    void givenAbnormallyLargeExpectedValue_whenEvaluate_thenOmittedCharactersRecorded() {

        final String large = "a".repeat(20_000);

        final Evaluation evaluation = ConditionBuilder.of((String s) -> true)
                .expectedValue(large)
                .build()
                .bind("foo")
                .evaluate(defaults());

        assertTrue(((Text) evaluation.rationale().expected()).isTruncated());
    }

    // -------------------------------------------------------------------------
    // actual
    // -------------------------------------------------------------------------

    @Test
    void givenAbnormallyLongComputedActual_whenEvaluate_thenOmittedCharactersRecorded() {

        final Evaluation evaluation = ConditionBuilder.of((String s) -> true)
                .actual(context -> Statement.ofValue("a".repeat(20_000)))
                .build()
                .bind("foo")
                .evaluate(defaults());

        assertTrue(((Text) evaluation.rationale().actual()).isTruncated());
    }

    @Test
    void givenComputedActualReturningNull_whenEvaluate_thenExceptionThrown() {

        final Expression expression = ConditionBuilder.of((String s) -> true)
                .actual(context -> null)
                .build()
                .bind("foo");

        assertThrows(NullPointerException.class, () -> expression.evaluate(defaults()));
    }

    @Test
    void givenActualUsingPassed_whenNegated_thenActualReflectsCheckOutcome() {

        final Evaluation evaluation = ConditionBuilder.<String>of(s -> true)
                .actual(context -> Statement.of(context.passed() ? "satisfied" : "unsatisfied"))
                .build()
                .negated("negated")
                .bind("foo")
                .evaluate(defaults());

        assertFalse(evaluation.isTrue());
        assertEquals("satisfied", evaluation.rationale().actual().toString());
    }

    @Test
    void givenActualDescription_whenEvaluate_thenActualComputedFromContext() {

        final Evaluation evaluation = ConditionBuilder.<String>of(s -> true)
                .actual(context -> Statement.of(Description.of(List.of(context.subject(), "Sam"))))
                .build()
                .bind("Frodo")
                .evaluate(defaults());

        assertEquals(Description.of(List.of("Frodo", "Sam")), evaluation.rationale().actual());
    }

    // -------------------------------------------------------------------------
    // actualValue
    // -------------------------------------------------------------------------

    @Test
    void givenActualValue_whenEvaluate_thenActualIsDescribed() {

        final Evaluation evaluation = ConditionBuilder.of((String s) -> true)
                .actualValue(context -> context.subject() == null ? null : context.subject().length())
                .build()
                .bind("foo")
                .evaluate(defaults());

        assertEquals("3", evaluation.rationale().actual().toString());
    }

    @Test
    void givenActualValueWithManyElements_whenEvaluationIsTrue_thenSummarized() {

        final Evaluation evaluation = ConditionBuilder.of((String s) -> true)
                .actualValue(context -> MANY)
                .build()
                .bind("foo")
                .evaluate(defaults());

        assertEquals(Description.summaryOf(MANY), evaluation.rationale().actual());
    }

    // -------------------------------------------------------------------------
    // hint and explanation
    // -------------------------------------------------------------------------

    @Test
    void givenAllHints_whenConditionPasses_thenExplanationAndNegatedHintUsed() {

        final Evaluation evaluation = allHints(true).bind("foo").evaluate(defaults());

        assertEquals("explanation", evaluation.rationale().hint().orElseThrow().toString());
        assertEquals("negatedHint", evaluation.rationale().negatedHint().orElseThrow().toString());
    }

    @Test
    void givenAllHints_whenConditionFails_thenHintAndNegatedExplanationUsed() {

        final Evaluation evaluation = allHints(false).bind("foo").evaluate(defaults());

        assertEquals("hint", evaluation.rationale().hint().orElseThrow().toString());
        assertEquals("negatedExplanation", evaluation.rationale().negatedHint().orElseThrow().toString());
    }

    @Test
    void givenAllHints_whenNegatedConditionFails_thenNegatedHintAndExpectedUsed() {

        final Evaluation evaluation = allHints(true).negated("negated").bind("foo").evaluate(defaults());

        assertFalse(evaluation.isTrue());
        assertEquals("negated", evaluation.name().toString());
        assertEquals("notFoo", evaluation.rationale().expected().toString());
        assertEquals("foo", evaluation.rationale().negatedExpected().toString());
        assertEquals("negatedHint", evaluation.rationale().hint().orElseThrow().toString());
        assertEquals("explanation", evaluation.rationale().negatedHint().orElseThrow().toString());
    }

    @Test
    void givenAllHints_whenNegatedConditionPasses_thenNegatedExplanationUsed() {

        final Evaluation evaluation = allHints(false).negated("negated").bind("foo").evaluate(defaults());

        assertTrue(evaluation.isTrue());
        assertEquals("negatedExplanation", evaluation.rationale().hint().orElseThrow().toString());
        assertEquals("hint", evaluation.rationale().negatedHint().orElseThrow().toString());
    }

    @Test
    void givenNullNegatedHintField_whenNegatedHint_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> ConditionBuilder.of(s -> true).negatedHint((ConditionBuilder.Message<Object, Object>) null)
        );
    }

    @Test
    void givenNullNegatedHintString_whenNegatedHint_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> ConditionBuilder.of(s -> true).negatedHint((String) null));
    }

    @Test
    void givenHintDescriptions_whenEvaluate_thenHintsKeptAsDescriptions() {

        final Description hint = Phrase.of("hint ").value(1);
        final Description explanation = Phrase.of("explanation ").value(2);
        final Description negatedHint = Phrase.of("negated hint ").value(3);
        final Description negatedExplanation = Phrase.of("negated explanation ").value(4);
        final Condition<String> condition = ConditionBuilder.<String>of("Frodo"::equals)
                .hint(Statement.of(hint))
                .explanation(Statement.of(explanation))
                .negatedHint(Statement.of(negatedHint))
                .negatedExplanation(Statement.of(negatedExplanation))
                .build();
        final Rationale passed = condition.bind("Frodo").evaluate(defaults()).rationale();
        final Rationale failed = condition.bind("Sam").evaluate(defaults()).rationale();

        assertEquals(explanation, passed.hint().orElseThrow());
        assertEquals(negatedHint, passed.negatedHint().orElseThrow());
        assertEquals(hint, failed.hint().orElseThrow());
        assertEquals(negatedExplanation, failed.negatedHint().orElseThrow());
    }

    @Test
    void givenEmptyStatement_whenEvaluate_thenNoHint() {

        final Condition<Integer> condition = ConditionBuilder.of((Integer i) -> i > 0)
                .name("isPositive")
                .hint(context -> context.subject() == 0 ? Statement.of("Subject is zero") : Statement.empty())
                .build();

        assertEquals(
                "Subject is zero",
                condition.bind(0).evaluate(defaults()).rationale().hint().orElseThrow().toString()
        );
        assertFalse(condition.bind(-1).evaluate(defaults()).rationale().hint().isPresent());
    }

    // -------------------------------------------------------------------------
    // nullable
    // -------------------------------------------------------------------------

    @Test
    void givenNullSubjectAndNotNullable_whenNegatedEvaluated_thenStillFails() {

        final Evaluation evaluation = allHints(false).negated("negated").bind(null).evaluate(defaults());

        assertFalse(evaluation.isTrue());
    }

    @Test
    void givenNullSubjectAndNotNullable_whenEvaluate_thenFalseAndActualIsNull() {

        final Evaluation evaluation = ConditionBuilder.observing(String::length)
                .passesIf(length -> true)
                .build()
                .bind(null)
                .evaluate(defaults());

        assertFalse(evaluation.isTrue());
        assertEquals("(null)", evaluation.rationale().actual().toString());
    }

    @Test
    void givenNullSubjectAndNullable_whenEvaluate_thenConditionTestsNull() {

        final Evaluation evaluation = ConditionBuilder.of((String s) -> s == null)
                .nullable()
                .build()
                .bind(null)
                .evaluate(defaults());

        assertTrue(evaluation.isTrue());
    }

    @Test
    void givenNullSubjectAndNotNullable_whenEvaluate_thenStatementsCapturedInFull() {

        final Rationale rationale = manyInStatements(true).build().bind(null).evaluate(defaults()).rationale();
        final Description expected = Phrase.of("values = ").append(Description.of(MANY));

        assertEquals(expected, rationale.expected());
        assertEquals(expected, rationale.negatedExpected());
    }

    // -------------------------------------------------------------------------
    // negatedExpected
    // -------------------------------------------------------------------------

    @Test
    void givenNullNegatedExpectedString_whenNegatedExpected_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> ConditionBuilder.of(s -> true).negatedExpected((String) null));
    }

    @Test
    void givenNegatedExpectedDescription_whenEvaluate_thenNegatedExpectedUsed() {

        final Description negatedExpected = Description.of(List.of("Merry", "Pippin"));
        final Evaluation evaluation = ConditionBuilder.<String>of(s -> true)
                .expected("Frodo")
                .negatedExpected(Statement.of(negatedExpected))
                .build()
                .bind("Frodo")
                .evaluate(defaults());

        assertEquals(negatedExpected, evaluation.rationale().negatedExpected());
    }

    @Test
    void givenNullSubjectAndNotNullable_whenEvaluate_thenNegatedExpectedComputed() {

        final Evaluation evaluation = ConditionBuilder.<String>of(s -> true)
                .expected("foo")
                .negatedExpected("notFoo")
                .build()
                .bind(null)
                .evaluate(defaults());

        assertFalse(evaluation.isTrue());
        assertEquals("notFoo", evaluation.rationale().negatedExpected().toString());
    }

    // -------------------------------------------------------------------------
    // expected
    // -------------------------------------------------------------------------

    @Test
    void givenExpectedDescription_whenEvaluate_thenExpectedUsed() {

        final Description expected = Description.of(List.of("Frodo", "Sam"));
        final Evaluation evaluation = ConditionBuilder.<String>of(s -> true)
                .expected(Statement.of(expected))
                .build()
                .bind("Frodo")
                .evaluate(defaults());

        assertEquals(expected, evaluation.rationale().expected());
        assertEquals(new Description.Negated(expected), evaluation.rationale().negatedExpected());
    }

    // -------------------------------------------------------------------------
    // negatedHint and negatedExplanation
    // -------------------------------------------------------------------------

    @Test
    void givenNoNegatedHint_whenEvaluate_thenExplanationComputedOnce() {

        final AtomicInteger computed = new AtomicInteger();
        final Rationale rationale = ConditionBuilder.<String>of(s -> true)
                .explanation(context -> Statement.of("computed ").value(computed.incrementAndGet()))
                .build()
                .bind("Frodo")
                .evaluate(defaults())
                .rationale();

        assertEquals(1, computed.get());
        assertEquals(rationale.hint(), rationale.negatedHint());
    }

    @Test
    void givenNoNegatedFields_whenEvaluate_thenNegatedHintDefaultsToExplanation() {

        final Evaluation evaluation = ConditionBuilder.<String>of(s -> true)
                .expected("foo")
                .explanation("bar")
                .build()
                .bind("baz")
                .evaluate(defaults());

        assertEquals("not[foo]", evaluation.rationale().negatedExpected().toString());
        assertEquals("bar", evaluation.rationale().negatedHint().orElseThrow().toString());
    }

    @Test
    void givenHintOnly_whenEvaluateFailing_thenNegatedExplanationDefaultsToHint() {

        final Evaluation evaluation = ConditionBuilder.<String>of(s -> false)
                .hint("foo")
                .build()
                .bind("baz")
                .evaluate(defaults());

        assertEquals("foo", evaluation.rationale().hint().orElseThrow().toString());
        assertEquals("foo", evaluation.rationale().negatedHint().orElseThrow().toString());
    }

    @Test
    void givenNoHints_whenEvaluate_thenNoNegatedHint() {

        final Evaluation evaluation = ConditionBuilder.<String>of(s -> true)
                .build()
                .bind("baz")
                .evaluate(defaults());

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

        assertEquals("negatedHint", condition.bind("pass").evaluate(defaults()).rationale().negatedHint().orElseThrow().toString());
        assertEquals("negatedExplanation", condition.bind("fail").evaluate(defaults()).rationale().negatedHint().orElseThrow().toString());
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
                .evaluate(defaults());

        assertEquals("notFoo", evaluation.rationale().negatedExpected().toString());
        assertEquals("notBar", evaluation.rationale().negatedHint().orElseThrow().toString());
    }

    @Test
    void givenNegatedHint_whenEvaluate_thenHintComputedFromContext() {

        final Evaluation evaluation = ConditionBuilder.<String, Integer>observing(String::length)
                .passesIf(length -> length == 3)
                .negatedHint(context -> Statement.of("Subject ").value(context.subject()).literal(" passed: ").value(context.passed()))
                .build()
                .bind("baz")
                .evaluate(defaults());

        assertEquals("Subject baz passed: true", evaluation.rationale().negatedHint().orElseThrow().toString());
    }

    // -------------------------------------------------------------------------
    // Null arguments
    // -------------------------------------------------------------------------

    @Test
    void givenNullDescriptions_whenSet_thenExceptionThrown() {

        final ConditionBuilder<Object, Object> builder = ConditionBuilder.of(s -> true);

        assertThrows(NullPointerException.class, () -> builder.expected((Statement) null));
        assertThrows(NullPointerException.class, () -> builder.negatedExpected((Statement) null));
        assertThrows(NullPointerException.class, () -> builder.hint((Statement) null));
        assertThrows(NullPointerException.class, () -> builder.explanation((Statement) null));
        assertThrows(NullPointerException.class, () -> builder.negatedHint((Statement) null));
        assertThrows(NullPointerException.class, () -> builder.negatedExplanation((Statement) null));
        assertThrows(NullPointerException.class, () -> builder.actual((ConditionBuilder.Message<Object, Object>) null));
    }

    // -------------------------------------------------------------------------
    // rationale
    // -------------------------------------------------------------------------

    @Test
    void givenValuesChangedAfterEvaluation_whenRationale_thenValuesAreThoseEvaluated() {

        final List<Integer> values = new ArrayList<>(List.of(1, 2));
        final Evaluation evaluation = ConditionBuilder.of((List<Integer> list) -> true)
                .expectedValue(values)
                .build()
                .bind(values)
                .evaluate(defaults());

        values.add(3);

        assertCaptured(Description.of(new ArrayList<>(List.of(1, 2))), evaluation);
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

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

    private static void assertCaptured(final Description expected, final Evaluation evaluation) {
        assertEquals(expected, evaluation.rationale().expected());
        assertEquals(expected, evaluation.rationale().actual());
    }

    private static ConditionBuilder<List<Integer>, List<Integer>> manyInStatements(final boolean passes) {

        final Statement statement = Statement.of("values = ").value(MANY);

        return ConditionBuilder.of((List<Integer> list) -> passes)
                .expected(statement)
                .negatedExpected(statement)
                .actual(context -> statement)
                .hint(statement)
                .explanation(statement);
    }
}
