package io.github.libzeal.zeal.values.core;

import io.github.libzeal.zeal.logic.unary.Condition;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Stream;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StringConditionsTest {

    // Half of a surrogate pair, which is not a whole character
    private static final String HALF = "\uD83D";

    // -------------------------------------------------------------------------
    // isUpperCase
    // -------------------------------------------------------------------------

    @Test
    void givenOtherLetters_whenIsUpperCase_thenOnlyLettersWithCaseChecked() {
        assertEquals(
                List.of("R\u05D0", "\uD801\uDC00"),
                passing(StringConditions.isUpperCase(), "R\u05D0", "\u05D0", "\uD801\uDC00", "\uD801\uDC28", HALF)
        );
    }

    // -------------------------------------------------------------------------
    // isLowerCase
    // -------------------------------------------------------------------------

    @Test
    void givenOtherLetters_whenIsLowerCase_thenOnlyLettersWithCaseChecked() {
        assertEquals(
                List.of("r\u05D0", "\uD801\uDC28"),
                passing(StringConditions.isLowerCase(), "r\u05D0", "\u05D0", "\uD801\uDC00", "\uD801\uDC28", HALF)
        );
    }

    // -------------------------------------------------------------------------
    // isAscii
    // -------------------------------------------------------------------------

    @Test
    void givenLimits_whenIsAscii_thenOnlyAsciiPasses() {
        assertEquals(
                List.of("\0", "\177"),
                passing(StringConditions.isAscii(), "\0", "\177", "\u0080", HALF)
        );
    }

    // -------------------------------------------------------------------------
    // includesOnlyDigits
    // -------------------------------------------------------------------------

    @Test
    void givenDigitsOfOtherScripts_whenIncludesOnlyDigits_thenPass() {
        assertEquals(
                List.of("\u0663"),
                passing(StringConditions.includesOnlyDigits(), "\u0663", "\u00BD", HALF)
        );
    }

    // -------------------------------------------------------------------------
    // isHexadecimal
    // -------------------------------------------------------------------------

    @Test
    void givenDigitsOfOtherScripts_whenIsHexadecimal_thenFail() {
        assertEquals(
                List.of("fF"),
                passing(StringConditions.isHexadecimal(), "\u0663", "g", "G", "fF")
        );
    }

    // -------------------------------------------------------------------------
    // hasLineCountOf
    // -------------------------------------------------------------------------

    @Test
    void givenNegativeCount_whenHasLineCountOf_thenNothingPasses() {
        assertEquals(
                List.of(),
                passing(StringConditions.hasLineCountOf(-1), "", "a")
        );
    }

    // -------------------------------------------------------------------------
    // includesMatchOf
    // -------------------------------------------------------------------------

    @Test
    void givenEmptyMatch_whenIncludesMatchOf_thenPasses() {
        assertEquals(
                List.of("", "a"),
                passing(StringConditions.includesMatchOf("x*"), "", "a")
        );
    }

    @Test
    void givenInvalidRegex_whenIncludesMatchOf_thenOnlyCheckFails() {

        final Condition<String> condition = StringConditions.includesMatchOf("[");

        assertThrows(PatternSyntaxException.class, () -> passing(condition, "a"));
    }

    // -------------------------------------------------------------------------
    // endsWithIgnoringCase
    // -------------------------------------------------------------------------

    @Test
    void givenLongerDesired_whenEndsWithIgnoringCase_thenFails() {
        assertEquals(
                List.of("RING"),
                passing(StringConditions.endsWithIgnoringCase("ring"), "ing", "RING")
        );
    }

    // -------------------------------------------------------------------------
    // matches
    // -------------------------------------------------------------------------

    @Test
    void givenInvalidRegex_whenMatches_thenOnlyCheckFails() {

        final Condition<String> condition = StringConditions.matches("[");

        assertThrows(PatternSyntaxException.class, () -> passing(condition, "a"));
    }

    @Test
    void givenPatternWithFlags_whenMatches_thenFlagsUsed() {

        final Pattern pattern = Pattern.compile("a.b", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);

        assertEquals(List.of("A\nB"), passing(StringConditions.matches(pattern), "A\nB", "AB"));
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private static List<String> passing(final Condition<String> condition, final String... subjects) {
        return Stream.of(subjects)
                .filter(subject -> condition.bind(subject).evaluate(defaults()).isTrue())
                .toList();
    }
}
