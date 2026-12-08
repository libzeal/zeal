package io.github.libzeal.zeal.values.sdk.sequence;

import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.unary.Condition;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Collections;
import java.util.List;
import java.util.function.LongFunction;

import static org.junit.jupiter.api.Assertions.*;

class OccurrencesTest {

    private static final List<String> SUBJECT = List.of("a", "b", "a", "c", "a");

    private static Occurrences<String, List<String>> occurrences() {
        return Occurrences.counting("includes", Collections::frequency);
    }

    private static Evaluation evaluate(final Condition<List<String>> condition) {
        return condition.bind(SUBJECT).evaluate();
    }

    @Test
    void givenNullMethod_whenCounting_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> Occurrences.<String, List<String>>counting(null, Collections::frequency)
        );
    }

    @Test
    void givenNullCount_whenCounting_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> Occurrences.counting("includes", null));
    }

    @ParameterizedTest
    @CsvSource({
            "exactly, 3, true",
            "exactly, 2, false",
            "moreThan, 2, true",
            "moreThan, 3, false",
            "moreThanOrEqualTo, 3, true",
            "moreThanOrEqualTo, 4, false",
            "lessThan, 4, true",
            "lessThan, 3, false",
            "lessThanOrEqualTo, 3, true",
            "lessThanOrEqualTo, 2, false"
    })
    void givenComparison_whenEvaluate_thenResultIsCorrect(final String comparison, final long times, final boolean expected) {

        final Occurrences.Of<String, List<String>> of = occurrences().of("a");
        final LongFunction<Condition<List<String>>> condition = switch (comparison) {
            case "exactly" -> of::exactly;
            case "moreThan" -> of::moreThan;
            case "moreThanOrEqualTo" -> of::moreThanOrEqualTo;
            case "lessThan" -> of::lessThan;
            case "lessThanOrEqualTo" -> of::lessThanOrEqualTo;
            default -> throw new IllegalArgumentException(comparison);
        };

        assertEquals(expected, evaluate(condition.apply(times)).isTrue());
    }

    @Test
    void givenExactly_whenEvaluate_thenNameAndExpectedAreCorrect() {

        final Evaluation evaluation = evaluate(occurrences().of("a").exactly(2));

        assertEquals("includesExactly[a, 2]", evaluation.name());
        assertEquals("found 'a' 2 times", evaluation.rationale().expected().text());
        assertEquals("found 'a' 3 times", evaluation.rationale().actual().text());
    }

    @Test
    void givenComparisons_whenEvaluate_thenNamesAndExpectedIncludeComparison() {

        final Occurrences.Of<String, List<String>> of = occurrences().of("a");

        assertNameAndExpected(of.moreThan(2), "includesMoreThan[a, 2]", "found 'a' more than 2 times");
        assertNameAndExpected(
                of.moreThanOrEqualTo(2),
                "includesMoreThanOrEqualTo[a, 2]",
                "found 'a' more than or equal to 2 times"
        );
        assertNameAndExpected(of.lessThan(2), "includesLessThan[a, 2]", "found 'a' less than 2 times");
        assertNameAndExpected(
                of.lessThanOrEqualTo(2),
                "includesLessThanOrEqualTo[a, 2]",
                "found 'a' less than or equal to 2 times"
        );
    }

    private static void assertNameAndExpected(
            final Condition<List<String>> condition,
            final String name,
            final String expected
    ) {

        final Evaluation evaluation = evaluate(condition);

        assertEquals(name, evaluation.name());
        assertEquals(expected, evaluation.rationale().expected().text());
    }

    @Test
    void givenOneTime_whenEvaluate_thenSingularUsed() {

        final Evaluation evaluation = evaluate(occurrences().of("b").exactly(1));

        assertEquals("found 'b' 1 time", evaluation.rationale().expected().text());
        assertEquals("found 'b' 1 time", evaluation.rationale().actual().text());
    }

    @Test
    void givenFoundButFailed_whenEvaluate_thenHintIncludesCount() {

        final Evaluation evaluation = evaluate(occurrences().of("a").exactly(2));

        assertFalse(evaluation.isTrue());
        assertEquals("Desired value was found, but 3 times", evaluation.rationale().hint().orElseThrow());
    }

    @Test
    void givenNotFoundAndFailed_whenEvaluate_thenHintSaysNotFound() {

        final Evaluation evaluation = evaluate(occurrences().of("z").exactly(2));

        assertFalse(evaluation.isTrue());
        assertEquals("found 'z' 0 times", evaluation.rationale().actual().text());
        assertEquals("Desired value not found in subject", evaluation.rationale().hint().orElseThrow());
    }

    @Test
    void givenFoundAndPassed_whenEvaluate_thenExplanationIncludesCount() {

        final Evaluation evaluation = evaluate(occurrences().of("a").exactly(3));

        assertTrue(evaluation.isTrue());
        assertEquals("Desired value was found 3 times", evaluation.rationale().hint().orElseThrow());
    }

    @Test
    void givenNotFoundAndPassed_whenEvaluate_thenExplanationSaysNotFound() {

        final Evaluation evaluation = evaluate(occurrences().of("z").lessThan(1));

        assertTrue(evaluation.isTrue());
        assertEquals("Desired value not found in subject", evaluation.rationale().hint().orElseThrow());
    }

    @Test
    void givenNullDesired_whenEvaluate_thenNullCountedAndDescribed() {

        final List<String> subject = Collections.singletonList(null);
        final Evaluation evaluation = occurrences().of(null).exactly(1).bind(subject).evaluate();

        assertTrue(evaluation.isTrue());
        assertEquals("includesExactly[(null), 1]", evaluation.name());
        assertEquals("found '(null)' 1 time", evaluation.rationale().expected().text());
    }

    @Test
    void givenCustomPrefix_whenEvaluate_thenNameUsesPrefix() {

        final Occurrences<String, List<String>> occurrences = Occurrences.counting("includesValue", Collections::frequency);

        assertEquals("includesValueMoreThan[a, 1]", evaluate(occurrences.of("a").moreThan(1)).name());
    }

    @Test
    void givenNegated_whenEvaluate_thenResultInverted() {

        final Evaluation evaluation = occurrences().of("a").exactly(3)
                .negated("notIncludesExactly[a, 3]")
                .bind(SUBJECT)
                .evaluate();

        assertFalse(evaluation.isTrue());
        assertEquals("notIncludesExactly[a, 3]", evaluation.name());
        assertEquals("not[found 'a' 3 times]", evaluation.rationale().expected().text());
    }
}
