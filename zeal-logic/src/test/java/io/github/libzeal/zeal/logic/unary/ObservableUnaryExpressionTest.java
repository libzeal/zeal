package io.github.libzeal.zeal.logic.unary;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import io.github.libzeal.zeal.logic.describe.Description.Text;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.Rationale;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder.Context;
import io.github.libzeal.zeal.logic.unary.ObservableUnaryExpression.Comparison;
import io.github.libzeal.zeal.logic.unary.ObservableUnaryExpression.Hints;
import io.github.libzeal.zeal.logic.unary.ObservableUnaryExpression.Observation;
import io.github.libzeal.zeal.logic.unary.ObservableUnaryExpression.RationaleTemplate;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static org.junit.jupiter.api.Assertions.*;

class ObservableUnaryExpressionTest {

    private static final String NAME = "someName";
    private static final Description EXPECTED = Text.of("foo");
    private static final BiFunction<Context<Object, Object>, Capture, Comparison> VALUES =
            (context, capture) -> new Comparison(EXPECTED, Text.of("bar"));
    private static final Hints<Object, Object> HINTS = new Hints<>(
            context -> Statement.of("hint"), context -> Statement.of("explanation"), null, null
    );

    private static final Observation<Object, Object> OBSERVATION = new Observation<>(false, Function.identity(), o -> true);
    private static final RationaleTemplate<Object, Object> RATIONALE = new RationaleTemplate<>(capture -> EXPECTED, null, VALUES, HINTS);

    private static ObservableUnaryExpression<Object, Object> expression(
            final Object subject,
            final boolean nullable,
            final Predicate<Object> condition,
            final Hints<Object, Object> hints
    ) {
        return new ObservableUnaryExpression<>(
                ConditionName.of(NAME),
                subject,
                new Observation<>(nullable, Function.identity(), condition),
                new RationaleTemplate<>(capture -> EXPECTED, null, VALUES, hints),
                false
        );
    }

    private static final Hints<Object, Object> ALL_HINTS = new Hints<>(
            context -> Statement.of("hint"), context -> Statement.of("explanation"), context -> Statement.of("negatedHint"), context -> Statement.of("negatedExplanation")
    );

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    @Test
    void givenNullName_whenConstruct_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> new ObservableUnaryExpression<>(null, new Object(), OBSERVATION, RATIONALE, false)
        );
    }

    @Test
    void givenNullObservation_whenConstruct_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> new ObservableUnaryExpression<>(ConditionName.of(NAME), new Object(), null, RATIONALE, false)
        );
    }

    @Test
    void givenNullRationale_whenConstruct_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> new ObservableUnaryExpression<>(ConditionName.of(NAME), new Object(), OBSERVATION, null, false)
        );
    }

    @Test
    void givenNullObserve_whenConstructObservation_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> new Observation<>(false, null, o -> true));
    }

    @Test
    void givenNullCondition_whenConstructObservation_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> new Observation<>(false, Function.identity(), null));
    }

    @Test
    void givenNullExpected_whenConstructRationaleTemplate_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> new RationaleTemplate<>(null, null, VALUES, HINTS));
    }

    @Test
    void givenNullValues_whenConstructRationaleTemplate_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> new RationaleTemplate<>(capture -> EXPECTED, null, null, HINTS));
    }

    @Test
    void givenNullHints_whenConstructRationaleTemplate_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> new RationaleTemplate<>(capture -> EXPECTED, null, VALUES, null));
    }

    // -------------------------------------------------------------------------
    // evaluate
    // -------------------------------------------------------------------------

    @Test
    void givenNoHints_whenEvaluate_thenNoHint() {

        final ObservableUnaryExpression<Object, Object> expression = expression(new Object(), false, o -> true, Hints.none());

        assertFalse(expression.evaluate(defaults()).rationale().hint().isPresent());
        assertFalse(expression.evaluate(defaults()).rationale().negatedHint().isPresent());
    }

    private static void assertRationaleIsCorrect(final Rationale rationale) {
        assertEquals("foo", rationale.expected().toString());
        assertEquals("bar", rationale.actual().toString());
    }

    @Test
    void givenTrueCondition_whenEvaluate_thenExplanationUsed() {

        final Evaluation evaluation = expression(new Object(), false, o -> true, HINTS).evaluate(defaults());

        assertTrue(evaluation.isTrue());
        assertEquals(NAME, evaluation.name().toString());
        assertRationaleIsCorrect(evaluation.rationale());
        assertEquals("explanation", evaluation.rationale().hint().map(Description::toString).orElse(null));
    }

    @Test
    void givenFalseCondition_whenEvaluate_thenHintUsed() {

        final Evaluation evaluation = expression(new Object(), false, o -> false, HINTS).evaluate(defaults());

        assertFalse(evaluation.isTrue());
        assertRationaleIsCorrect(evaluation.rationale());
        assertEquals("hint", evaluation.rationale().hint().map(Description::toString).orElse(null));
    }

    @Test
    void givenObservation_whenEvaluate_thenConditionAndMessagesSeeObservedValue() {

        final ObservableUnaryExpression<String, Integer> expression = new ObservableUnaryExpression<>(
                ConditionName.of(NAME),
                "abc",
                new Observation<>(false, String::length, length -> length == 3),
                new RationaleTemplate<>(
                        capture -> Text.of("length = 3"),
                        null,
                        (context, capture) -> new Comparison(
                                Text.of("length = 3"),
                                Text.of("length = " + context.observed() + ", subject = " + context.subject())
                        ),
                        new Hints<>(null, context -> Statement.of("passed: ").value(context.passed()), null, null)
                ),
                false
        );

        final Evaluation evaluation = expression.evaluate(defaults());

        assertTrue(evaluation.isTrue());
        assertEquals("length = 3, subject = abc", evaluation.rationale().actual().toString());
        assertEquals("passed: true", evaluation.rationale().hint().map(Description::toString).orElse(null));
    }

    @Test
    void givenObservation_whenEvaluate_thenObservedOnce() {

        final AtomicInteger observations = new AtomicInteger();
        final ObservableUnaryExpression<String, Integer> expression = new ObservableUnaryExpression<>(
                ConditionName.of(NAME),
                "abc",
                new Observation<>(
                        false,
                        s -> {
                            observations.incrementAndGet();
                            return s.length();
                        },
                        length -> length == 3
                ),
                new RationaleTemplate<>(
                        capture -> Text.of("3"),
                        null,
                        (context, capture) -> new Comparison(Text.of("3"), Text.of(String.valueOf(context.observed()))),
                        new Hints<>(null, context -> Statement.ofValue(context.observed()), null, null)
                ),
                false
        );

        expression.evaluate(defaults());

        assertEquals(1, observations.get());
    }

    @Test
    void givenNullSubjectAndNotNullable_whenEvaluate_thenFailsWithNullActualAndNoHint() {

        final AtomicInteger observations = new AtomicInteger();
        final ObservableUnaryExpression<Object, Object> expression = new ObservableUnaryExpression<>(
                ConditionName.of(NAME),
                null,
                new Observation<>(
                        false,
                        s -> {
                            observations.incrementAndGet();
                            return s;
                        },
                        o -> true
                ),
                RATIONALE,
                false
        );

        final Evaluation evaluation = expression.evaluate(defaults());

        assertFalse(evaluation.isTrue());
        assertEquals("(null)", evaluation.rationale().actual().toString());
        assertFalse(evaluation.rationale().hint().isPresent());
        assertEquals(0, observations.get());
    }

    @Test
    void givenNullSubjectAndNullable_whenEvaluate_thenNullIsObservedAndTested() {

        final Evaluation evaluation = expression(null, true, o -> o == null, HINTS).evaluate(defaults());

        assertTrue(evaluation.isTrue());
        assertRationaleIsCorrect(evaluation.rationale());
    }

    // -------------------------------------------------------------------------
    // name
    // -------------------------------------------------------------------------

    @Test
    void givenExpression_whenName_thenNameIsCorrect() {
        assertEquals(NAME, expression(new Object(), false, o -> true, HINTS).name().toString());
    }

    // -------------------------------------------------------------------------
    // negated
    // -------------------------------------------------------------------------

    @Test
    void givenNullSubjectAndNotNullable_whenNegatedAndEvaluated_thenStillFails() {

        final Evaluation evaluation = expression(null, false, o -> false, HINTS)
                .negated(ConditionName.of("negated"))
                .evaluate(defaults());

        assertFalse(evaluation.isTrue());
        assertEquals("not[foo]", evaluation.rationale().expected().toString());
    }

    @Test
    void givenExpression_whenNegated_thenResultInvertedAndRationaleSwapped() {

        final ObservableUnaryExpression<Object, Object> negated = expression(new Object(), false, o -> true, HINTS)
                .negated(ConditionName.of("negated"));

        final Evaluation evaluation = negated.evaluate(defaults());

        assertTrue(negated.negated());
        assertEquals("negated", evaluation.name().toString());
        assertFalse(evaluation.isTrue());
        assertEquals("not[foo]", evaluation.rationale().expected().toString());
        assertEquals("foo", evaluation.rationale().negatedExpected().toString());
        assertEquals("bar", evaluation.rationale().actual().toString());
        assertFalse(evaluation.rationale().hint().isPresent());
        assertEquals("explanation", evaluation.rationale().negatedHint().map(Description::toString).orElse(null));
    }

    @Test
    void givenNegatedExpression_whenNegated_thenOriginalResultRestored() {

        final Evaluation evaluation = expression(new Object(), false, o -> true, HINTS)
                .negated(ConditionName.of("negated"))
                .negated(ConditionName.of("original"))
                .evaluate(defaults());

        assertTrue(evaluation.isTrue());
        assertEquals("foo", evaluation.rationale().expected().toString());
        assertEquals("explanation", evaluation.rationale().hint().map(Description::toString).orElse(null));
    }

    @Test
    void givenHints_whenNegated_thenHintsSwappedWithNegatedHints() {

        final Hints<Object, Object> negated = ALL_HINTS.negated();
        final Context<Object, Object> failed = new Context<>("foo", "foo", false);
        final Context<Object, Object> passed = new Context<>("foo", "foo", true);

        assertEquals(Phrase.of("negatedHint"), negated.forOutcome(failed, Capture.FULL));
        assertEquals(Phrase.of("negatedExplanation"), negated.forOutcome(passed, Capture.FULL));
        assertEquals(Phrase.of("explanation"), negated.negatedForOutcome(failed, Capture.FULL));
        assertEquals(Phrase.of("hint"), negated.negatedForOutcome(passed, Capture.FULL));
    }

    @Test
    void givenHints_whenNegatedTwice_thenOriginalHintsRestored() {
        assertEquals(ALL_HINTS, ALL_HINTS.negated().negated());
    }

    // -------------------------------------------------------------------------
    // forOutcome
    // -------------------------------------------------------------------------

    @Test
    void givenFailedContext_whenForOutcome_thenHintUsed() {

        final Context<Object, Object> context = new Context<>("foo", "foo", false);

        assertEquals(Phrase.of("hint"), ALL_HINTS.forOutcome(context, Capture.FULL));
        assertEquals(Phrase.of("negatedExplanation"), ALL_HINTS.negatedForOutcome(context, Capture.FULL));
    }

    @Test
    void givenPassedContext_whenForOutcome_thenExplanationUsed() {

        final Context<Object, Object> context = new Context<>("foo", "foo", true);

        assertEquals(Phrase.of("explanation"), ALL_HINTS.forOutcome(context, Capture.FULL));
        assertEquals(Phrase.of("negatedHint"), ALL_HINTS.negatedForOutcome(context, Capture.FULL));
    }

    @Test
    void givenNoHints_whenForOutcome_thenNull() {

        final Context<Object, Object> context = new Context<>("foo", "foo", true);

        assertNull(Hints.none().forOutcome(context, Capture.FULL));
        assertNull(Hints.none().negatedForOutcome(context, Capture.FULL));
    }
}
