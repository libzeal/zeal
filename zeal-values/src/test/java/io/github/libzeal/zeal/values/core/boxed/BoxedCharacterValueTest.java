package io.github.libzeal.zeal.values.core.boxed;

import io.github.libzeal.zeal.values.ObjectValueTest;
import io.github.libzeal.zeal.values.core.test.Case;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static io.github.libzeal.zeal.values.core.test.Case.fails;
import static io.github.libzeal.zeal.values.core.test.Case.passes;

public class BoxedCharacterValueTest extends ObjectValueTest<Character,
        BoxedCharacterValue> {

    @Override
    protected BoxedCharacterValue expression(final Character value) {
        return new BoxedCharacterValue(value);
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
            .expression(BoxedCharacterValue::isLowerCase)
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
            .expression(BoxedCharacterValue::isLowerCase)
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
            .expression(BoxedCharacterValue::isUpperCase)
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
            .expression(BoxedCharacterValue::isUpperCase)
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
            .expression(BoxedCharacterValue::isLetter)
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
            .expression(BoxedCharacterValue::isLetter)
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
            .expression(BoxedCharacterValue::isNotLetter)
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
            .expression(BoxedCharacterValue::isNotLetter)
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
            .expression(BoxedCharacterValue::isDigit)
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
            .expression(BoxedCharacterValue::isDigit)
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
            .expression(BoxedCharacterValue::isNotDigit)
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
            .expression(BoxedCharacterValue::isNotDigit)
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
                .expression(BoxedCharacterValue::isLetterOrDigit)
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
                .expression(BoxedCharacterValue::isNotLetterOrDigit)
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
                .expression(BoxedCharacterValue::isWhitespace)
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
                .expression(BoxedCharacterValue::isNotWhitespace)
                .name("isNotWhitespace")
                .expected("not whitespace")
                .run();
    }
}
