package io.github.libzeal.zeal.values.core.boxed;

import io.github.libzeal.zeal.values.ObjectValueTest;
import org.junit.jupiter.api.Test;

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

    @Test
    void givenDigit_whenIsLetterOrDigit_thenTrue() {
        newTestCase()
            .subject('1')
            .expression(BoxedCharacterValue::isLetterOrDigit)
            .result(true)
            .name("isLetterOrDigit")
            .expected("a letter or digit")
            .actual("1")
            .run();
    }

    @Test
    void givenLetter_whenIsLetterOrDigit_thenTrue() {
        newTestCase()
            .subject('C')
            .expression(BoxedCharacterValue::isLetterOrDigit)
            .result(true)
            .name("isLetterOrDigit")
            .expected("a letter or digit")
            .actual("C")
            .run();
    }

    @Test
    void givenSymbol_whenIsLetterOrDigit_thenFalse() {
        newTestCase()
            .subject('-')
            .expression(BoxedCharacterValue::isLetterOrDigit)
            .result(false)
            .name("isLetterOrDigit")
            .expected("a letter or digit")
            .actual("-")
            .run();
    }

    // -------------------------------------------------------------------------
    // isNotLetterOrDigit
    // -------------------------------------------------------------------------

    @Test
    void givenDigit_whenIsNotLetterOrDigit_thenFalse() {
        newTestCase()
            .subject('1')
            .expression(BoxedCharacterValue::isNotLetterOrDigit)
            .result(false)
            .name("isNotLetterOrDigit")
            .expected("not a letter or digit")
            .actual("1")
            .run();
    }

    @Test
    void givenLetter_whenIsNotLetterOrDigit_thenFalse() {
        newTestCase()
            .subject('C')
            .expression(BoxedCharacterValue::isNotLetterOrDigit)
            .result(false)
            .name("isNotLetterOrDigit")
            .expected("not a letter or digit")
            .actual("C")
            .run();
    }

    @Test
    void givenSymbol_whenIsNotLetterOrDigit_thenTrue() {
        newTestCase()
            .subject('-')
            .expression(BoxedCharacterValue::isNotLetterOrDigit)
            .result(true)
            .name("isNotLetterOrDigit")
            .expected("not a letter or digit")
            .actual("-")
            .run();
    }

    // -------------------------------------------------------------------------
    // isWhitespace
    // -------------------------------------------------------------------------

    @Test
    void givenDigit_whenIsWhitespace_thenFalse() {
        newTestCase()
            .subject('1')
            .expression(BoxedCharacterValue::isWhitespace)
            .result(false)
            .name("isWhitespace")
            .expected("whitespace")
            .actual("1")
            .run();
    }

    @Test
    void givenLetter_whenIsWhitespace_thenFalse() {
        newTestCase()
            .subject('C')
            .expression(BoxedCharacterValue::isWhitespace)
            .result(false)
            .name("isWhitespace")
            .expected("whitespace")
            .actual("C")
            .run();
    }

    @Test
    void givenWhitespace_whenIsWhitespace_thenTrue() {
        newTestCase()
            .subject(' ')
            .expression(BoxedCharacterValue::isWhitespace)
            .result(true)
            .name("isWhitespace")
            .expected("whitespace")
            .actual(" ")
            .run();
    }

    // -------------------------------------------------------------------------
    // isNotWhitespace
    // -------------------------------------------------------------------------

    @Test
    void givenDigit_whenIsNotWhitespace_thenTrue() {
        newTestCase()
            .subject('1')
            .expression(BoxedCharacterValue::isNotWhitespace)
            .result(true)
            .name("isNotWhitespace")
            .expected("not whitespace")
            .actual("1")
            .run();
    }

    @Test
    void givenLetter_whenIsNotWhitespace_thenTrue() {
        newTestCase()
            .subject('C')
            .expression(BoxedCharacterValue::isNotWhitespace)
            .result(true)
            .name("isNotWhitespace")
            .expected("not whitespace")
            .actual("C")
            .run();
    }

    @Test
    void givenWhitespace_whenIsNotWhitespace_thenFalse() {
        newTestCase()
            .subject(' ')
            .expression(BoxedCharacterValue::isNotWhitespace)
            .result(false)
            .name("isNotWhitespace")
            .expected("not whitespace")
            .actual(" ")
            .run();
    }
}
