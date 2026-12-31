package io.github.libzeal.zeal.values.sdk;

import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.unary.Condition;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class OccurrencesTest {

    private static final List<String> SUBJECT = List.of("a", "b", "a", "c", "a");

    private static Occurrences<String, List<String>> occurrences() {
        return Occurrences.counting("includes", Collections::frequency);
    }

    private static Evaluation evaluate(final Condition<List<String>> condition) {
        return condition.bind(SUBJECT).evaluate(defaults());
    }

    // -------------------------------------------------------------------------
    // counting
    // -------------------------------------------------------------------------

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

    @Test
    void givenCustomPrefix_whenEvaluate_thenNameUsesPrefix() {

        final Occurrences<String, List<String>> occurrences = Occurrences.counting("includesValue", Collections::frequency);

        assertEquals("includesValueMoreThan[a, 1]", evaluate(occurrences.of("a").moreThan(1)).name().toString());
    }

    // -------------------------------------------------------------------------
    // exactly
    // -------------------------------------------------------------------------

    private static Stream<Arguments> comparisons() {

        final Occurrences.Of<String, List<String>> of = occurrences().of("a");

        return Stream.of(
                arguments(of.exactly(3), true),
                arguments(of.exactly(2), false),
                arguments(of.moreThan(2), true),
                arguments(of.moreThan(3), false),
                arguments(of.moreThanOrEqualTo(3), true),
                arguments(of.moreThanOrEqualTo(4), false),
                arguments(of.lessThan(4), true),
                arguments(of.lessThan(3), false),
                arguments(of.lessThanOrEqualTo(3), true),
                arguments(of.lessThanOrEqualTo(2), false)
        );
    }

    @ParameterizedTest
    @MethodSource("comparisons")
    void givenComparison_whenEvaluate_thenResultIsCorrect(
            final Condition<List<String>> condition,
            final boolean expected
    ) {

        final Evaluation evaluation = evaluate(condition);

        assertEquals(expected, evaluation.isTrue(), evaluation.name().toString());
    }

    @Test
    void givenExactly_whenEvaluate_thenNameAndExpectedAreCorrect() {

        final Evaluation evaluation = evaluate(occurrences().of("a").exactly(2));

        assertEquals("includesExactly[a, 2]", evaluation.name().toString());
        assertEquals("found 'a' 2 times", evaluation.rationale().expected().toString());
        assertEquals("found 'a' 3 times", evaluation.rationale().actual().toString());
    }

    @Test
    void givenOneTime_whenEvaluate_thenSingularUsed() {

        final Evaluation evaluation = evaluate(occurrences().of("b").exactly(1));

        assertEquals("found 'b' 1 time", evaluation.rationale().expected().toString());
        assertEquals("found 'b' 1 time", evaluation.rationale().actual().toString());
    }

    @Test
    void givenFailed_whenEvaluate_thenNoHintSinceActualExplainsCount() {

        final Evaluation evaluation = evaluate(occurrences().of("z").exactly(2));

        assertFalse(evaluation.isTrue());
        assertEquals("found 'z' 0 times", evaluation.rationale().actual().toString());
        assertFalse(evaluation.rationale().hint().isPresent());
    }

    @Test
    void givenNullDesired_whenEvaluate_thenNullCountedAndDescribed() {

        final List<String> subject = Collections.singletonList(null);
        final Evaluation evaluation = occurrences().of(null).exactly(1).bind(subject).evaluate(defaults());

        assertTrue(evaluation.isTrue());
        assertEquals("includesExactly[(null), 1]", evaluation.name().toString());
        assertEquals("found '(null)' 1 time", evaluation.rationale().expected().toString());
    }

    @Test
    void givenNegated_whenEvaluate_thenResultInverted() {

        final Evaluation evaluation = occurrences().of("a").exactly(3)
                .negated("notIncludesExactly[a, 3]")
                .bind(SUBJECT)
                .evaluate(defaults());

        assertFalse(evaluation.isTrue());
        assertEquals("notIncludesExactly[a, 3]", evaluation.name().toString());
        assertEquals("not[found 'a' 3 times]", evaluation.rationale().expected().toString());
    }

    // -------------------------------------------------------------------------
    // Comparisons
    // -------------------------------------------------------------------------

    private static void assertNameAndExpected(
            final Condition<List<String>> condition,
            final String name,
            final String expected
    ) {

        final Evaluation evaluation = evaluate(condition);

        assertEquals(name, evaluation.name().toString());
        assertEquals(expected, evaluation.rationale().expected().toString());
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
}
