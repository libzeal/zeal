package io.github.libzeal.zeal.values.core;

import io.github.libzeal.zeal.values.BaseValueTest;
import io.github.libzeal.zeal.values.core.test.Case;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static io.github.libzeal.zeal.values.core.test.Case.fails;
import static io.github.libzeal.zeal.values.core.test.Case.passes;

public class CharacterValueTest extends BaseValueTest<Character,
        CharacterValue> {

    @Override
    protected CharacterValue expression(final Character value) {
        return new CharacterValue(value);
    }

    @Override
    protected Character nonNullValueA() {
        return 'a';
    }

    @Override
    protected Character nonNullValueB() {
        return 'b';
    }

    // -------------------------------------------------------------------------
    // isLowerCase
    // -------------------------------------------------------------------------

    @Test
    void givenLowerCase_whenIsLowerCase_thenTrue() {
        newTestCase()
            .subject('c')
            .expression(CharacterValue::isLowerCase)
            .result(true)
            .name("isLowerCase")
            .expected("lower case")
            .actual("c")
            .run();
    }

    @Test
    void givenUpperCase_whenIsLowerCase_thenFalse() {
        newTestCase()
            .subject('C')
            .expression(CharacterValue::isLowerCase)
            .result(false)
            .name("isLowerCase")
            .expected("lower case")
            .actual("C")
            .run();
    }

    // -------------------------------------------------------------------------
    // isUpperCase
    // -------------------------------------------------------------------------

    @Test
    void givenLowerCase_whenIsUpperCase_thenFalse() {
        newTestCase()
            .subject('c')
            .expression(CharacterValue::isUpperCase)
            .result(false)
            .name("isUpperCase")
            .expected("upper case")
            .actual("c")
            .run();
    }

    @Test
    void givenUpperCase_whenIsUpperCase_thenTrue() {
        newTestCase()
            .subject('C')
            .expression(CharacterValue::isUpperCase)
            .result(true)
            .name("isUpperCase")
            .expected("upper case")
            .actual("C")
            .run();
    }

    // -------------------------------------------------------------------------
    // isLetter
    // -------------------------------------------------------------------------

    @Test
    void givenDigit_whenIsLetter_thenFalse() {
        newTestCase()
            .subject('1')
            .expression(CharacterValue::isLetter)
            .result(false)
            .name("isLetter")
            .expected("a letter")
            .actual("1")
            .run();
    }

    @Test
    void givenLetter_whenIsLetter_thenTrue() {
        newTestCase()
            .subject('C')
            .expression(CharacterValue::isLetter)
            .result(true)
            .name("isLetter")
            .expected("a letter")
            .actual("C")
            .run();
    }

    // -------------------------------------------------------------------------
    // isNotLetter
    // -------------------------------------------------------------------------

    @Test
    void givenDigit_whenIsNotLetter_thenTrue() {
        newTestCase()
            .subject('1')
            .expression(CharacterValue::isNotLetter)
            .result(true)
            .name("isNotLetter")
            .expected("not a letter")
            .actual("1")
            .run();
    }

    @Test
    void givenLetter_whenIsNotLetter_thenFalse() {
        newTestCase()
            .subject('C')
            .expression(CharacterValue::isNotLetter)
            .result(false)
            .name("isNotLetter")
            .expected("not a letter")
            .actual("C")
            .run();
    }

    // -------------------------------------------------------------------------
    // isDigit
    // -------------------------------------------------------------------------

    @Test
    void givenDigit_whenIsDigit_thenTrue() {
        newTestCase()
            .subject('1')
            .expression(CharacterValue::isDigit)
            .result(true)
            .name("isDigit")
            .expected("a digit")
            .actual("1")
            .run();
    }

    @Test
    void givenLetter_whenIsDigit_thenFalse() {
        newTestCase()
            .subject('C')
            .expression(CharacterValue::isDigit)
            .result(false)
            .name("isDigit")
            .expected("a digit")
            .actual("C")
            .run();
    }

    // -------------------------------------------------------------------------
    // isNotDigit
    // -------------------------------------------------------------------------

    @Test
    void givenDigit_whenIsNotDigit_thenFalse() {
        newTestCase()
            .subject('1')
            .expression(CharacterValue::isNotDigit)
            .result(false)
            .name("isNotDigit")
            .expected("not a digit")
            .actual("1")
            .run();
    }

    @Test
    void givenLetter_whenIsNotDigit_thenTrue() {
        newTestCase()
            .subject('C')
            .expression(CharacterValue::isNotDigit)
            .result(true)
            .name("isNotDigit")
            .expected("not a digit")
            .actual("C")
            .run();
    }

    // -------------------------------------------------------------------------
    // isLetterOrDigit
    // -------------------------------------------------------------------------

    private static Stream<Case<Character>> isLetterOrDigitCases() {
        return Stream.of(
                passes('1', "1"),
                passes('C', "C"),
                fails('-', "-")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isLetterOrDigitCases")
    void whenIsLetterOrDigit_thenOutcomeIsCorrect(final Case<Character> testCase) {
        newTestCase(testCase)
                .expression(CharacterValue::isLetterOrDigit)
                .name("isLetterOrDigit")
                .expected("a letter or digit")
                .run();
    }

    // -------------------------------------------------------------------------
    // isNotLetterOrDigit
    // -------------------------------------------------------------------------

    private static Stream<Case<Character>> isNotLetterOrDigitCases() {
        return Stream.of(
                fails('1', "1"),
                fails('C', "C"),
                passes('-', "-")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isNotLetterOrDigitCases")
    void whenIsNotLetterOrDigit_thenOutcomeIsCorrect(final Case<Character> testCase) {
        newTestCase(testCase)
                .expression(CharacterValue::isNotLetterOrDigit)
                .name("isNotLetterOrDigit")
                .expected("not a letter or digit")
                .run();
    }

    // -------------------------------------------------------------------------
    // isWhitespace
    // -------------------------------------------------------------------------

    private static Stream<Case<Character>> isWhitespaceCases() {
        return Stream.of(
                fails('1', "1"),
                fails('C', "C"),
                passes(' ', " ")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isWhitespaceCases")
    void whenIsWhitespace_thenOutcomeIsCorrect(final Case<Character> testCase) {
        newTestCase(testCase)
                .expression(CharacterValue::isWhitespace)
                .name("isWhitespace")
                .expected("whitespace")
                .run();
    }

    // -------------------------------------------------------------------------
    // isNotWhitespace
    // -------------------------------------------------------------------------

    private static Stream<Case<Character>> isNotWhitespaceCases() {
        return Stream.of(
                passes('1', "1"),
                passes('C', "C"),
                fails(' ', " ")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isNotWhitespaceCases")
    void whenIsNotWhitespace_thenOutcomeIsCorrect(final Case<Character> testCase) {
        newTestCase(testCase)
                .expression(CharacterValue::isNotWhitespace)
                .name("isNotWhitespace")
                .expected("not whitespace")
                .run();
    }

    // -------------------------------------------------------------------------
    // isLessThan
    // -------------------------------------------------------------------------

    private static Stream<Case<Character>> isLessThanCases() {
        return Stream.of(
                passes('F', "F"),
                fails('M', "M"),
                fails('P', "P"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isLessThanCases")
    void whenIsLessThan_thenOutcomeIsCorrect(final Case<Character> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isLessThan('M'))
                .name("isLessThan[M]")
                .expected("< M")
                .run();
    }

    // -------------------------------------------------------------------------
    // isLessThanOrEqualTo
    // -------------------------------------------------------------------------

    private static Stream<Case<Character>> isLessThanOrEqualToCases() {
        return Stream.of(
                passes('F', "F"),
                passes('M', "M"),
                fails('P', "P"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isLessThanOrEqualToCases")
    void whenIsLessThanOrEqualTo_thenOutcomeIsCorrect(final Case<Character> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isLessThanOrEqualTo('M'))
                .name("isLessThanOrEqualTo[M]")
                .expected("<= M")
                .run();
    }

    // -------------------------------------------------------------------------
    // isGreaterThan
    // -------------------------------------------------------------------------

    private static Stream<Case<Character>> isGreaterThanCases() {
        return Stream.of(
                fails('F', "F"),
                fails('M', "M"),
                passes('P', "P"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isGreaterThanCases")
    void whenIsGreaterThan_thenOutcomeIsCorrect(final Case<Character> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isGreaterThan('M'))
                .name("isGreaterThan[M]")
                .expected("> M")
                .run();
    }

    // -------------------------------------------------------------------------
    // isGreaterThanOrEqualTo
    // -------------------------------------------------------------------------

    private static Stream<Case<Character>> isGreaterThanOrEqualToCases() {
        return Stream.of(
                fails('F', "F"),
                passes('M', "M"),
                passes('P', "P"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isGreaterThanOrEqualToCases")
    void whenIsGreaterThanOrEqualTo_thenOutcomeIsCorrect(final Case<Character> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isGreaterThanOrEqualTo('M'))
                .name("isGreaterThanOrEqualTo[M]")
                .expected(">= M")
                .run();
    }

    // -------------------------------------------------------------------------
    // isBetween
    // -------------------------------------------------------------------------

    private static Stream<Case<Character>> isBetweenCases() {

        final String within = " is between the lower bound of F and the upper bound of P";

        return Stream.of(
                fails('A', "A", "A is less than the lower bound of F"),
                passes('F', "F", "F" + within),
                passes('M', "M", "M" + within),
                passes('P', "P", "P" + within),
                fails('S', "S", "S is greater than the upper bound of P"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isBetweenCases")
    void whenIsBetween_thenOutcomeIsCorrect(final Case<Character> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isBetween('F', 'P'))
                .name("isBetween[F, P]")
                .expected("F to P")
                .run();
    }

    // -------------------------------------------------------------------------
    // isNotBetween
    // -------------------------------------------------------------------------

    private static Stream<Case<Character>> isNotBetweenCases() {

        final String within = " is between the lower bound of F and the upper bound of P";

        return Stream.of(
                passes('A', "A", "A is less than the lower bound of F"),
                fails('F', "F", "F" + within),
                fails('M', "M", "M" + within),
                fails('P', "P", "P" + within),
                passes('S', "S", "S is greater than the upper bound of P"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isNotBetweenCases")
    void whenIsNotBetween_thenOutcomeIsCorrect(final Case<Character> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isNotBetween('F', 'P'))
                .name("isNotBetween[F, P]")
                .expected("not[F to P]")
                .run();
    }

    // -------------------------------------------------------------------------
    // isNotLowerCase
    // -------------------------------------------------------------------------

    private static Stream<Case<Character>> isNotLowerCaseCases() {
        return Stream.of(
                fails('c', "c"),
                passes('C', "C"),
                passes('1', "1"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isNotLowerCaseCases")
    void whenIsNotLowerCase_thenOutcomeIsCorrect(final Case<Character> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isNotLowerCase())
                .name("isNotLowerCase")
                .expected("not lower case")
                .run();
    }

    // -------------------------------------------------------------------------
    // isNotUpperCase
    // -------------------------------------------------------------------------

    private static Stream<Case<Character>> isNotUpperCaseCases() {
        return Stream.of(
                passes('c', "c"),
                fails('C', "C"),
                passes('1', "1"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isNotUpperCaseCases")
    void whenIsNotUpperCase_thenOutcomeIsCorrect(final Case<Character> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isNotUpperCase())
                .name("isNotUpperCase")
                .expected("not upper case")
                .run();
    }
}
