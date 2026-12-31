package io.github.libzeal.zeal.values.core;

import io.github.libzeal.zeal.values.ObjectValueTest;
import org.junit.jupiter.api.Test;

@SuppressWarnings("java:S2187")
abstract class EnumValueTest<T extends Enum<T>> extends ObjectValueTest<T, SimpleEnumValue<T>> {

    // -------------------------------------------------------------------------
    // ordinalIs
    // -------------------------------------------------------------------------

    @Test
    void givenSameOrdinal_whenOrdinalIs_thenTrue() {
        final T a = nonNullValueA();
        newTestCase()
            .subject(a)
            .expression(value -> value.ordinalIs(a.ordinal()))
            .result(true)
            .name("ordinalIs[" + a.ordinal() + "]")
            .expected(String.valueOf(a.ordinal()))
            .actual(String.valueOf(a.ordinal()))
            .run();
    }

    @Test
    void givenDifferentOrdinal_whenOrdinalIs_thenFalse() {
        final T a = nonNullValueA();
        final T b = nonNullValueB();
        newTestCase()
            .subject(b)
            .expression(value -> value.ordinalIs(a.ordinal()))
            .result(false)
            .name("ordinalIs[" + a.ordinal() + "]")
            .expected(String.valueOf(a.ordinal()))
            .actual(String.valueOf(b.ordinal()))
            .run();
    }

    // -------------------------------------------------------------------------
    // ordinalIsNot
    // -------------------------------------------------------------------------

    @Test
    void givenSameOrdinal_whenOrdinalIsNot_thenFalse() {
        final T a = nonNullValueA();
        newTestCase()
            .subject(a)
            .expression(value -> value.ordinalIsNot(a.ordinal()))
            .result(false)
            .name("ordinalIsNot[" + a.ordinal() + "]")
            .expected("not[" + a.ordinal() + "]")
            .actual(String.valueOf(a.ordinal()))
            .run();
    }

    @Test
    void givenDifferentOrdinal_whenOrdinalIsNot_thenTrue() {
        final T a = nonNullValueA();
        final T b = nonNullValueB();
        newTestCase()
            .subject(b)
            .expression(value -> value.ordinalIsNot(a.ordinal()))
            .result(true)
            .name("ordinalIsNot[" + a.ordinal() + "]")
            .expected("not[" + a.ordinal() + "]")
            .actual(String.valueOf(b.ordinal()))
            .run();
    }

    // -------------------------------------------------------------------------
    // nameIs
    // -------------------------------------------------------------------------

    @Test
    void givenSameName_whenNameIs_thenTrue() {
        final T a = nonNullValueA();
        newTestCase()
            .subject(a)
            .expression(value -> value.nameIs(a.name()))
            .result(true)
            .name("nameIs[" + a.name() + "]")
            .expected(a.name())
            .actual(a.name())
            .run();
    }

    @Test
    void givenDifferentName_whenNameIs_thenFalse() {
        final T a = nonNullValueA();
        final T b = nonNullValueB();
        newTestCase()
            .subject(b)
            .expression(value -> value.nameIs(a.name()))
            .result(false)
            .name("nameIs[" + a.name() + "]")
            .expected(a.name())
            .actual(b.name())
            .run();
    }

    // -------------------------------------------------------------------------
    // nameIsNot
    // -------------------------------------------------------------------------

    @Test
    void givenSameName_whenNameIsNot_thenFalse() {
        final T a = nonNullValueA();
        newTestCase()
            .subject(a)
            .expression(value -> value.nameIsNot(a.name()))
            .result(false)
            .name("nameIsNot[" + a.name() + "]")
            .expected("not[" + a.name() + "]")
            .actual(a.name())
            .run();
    }

    @Test
    void givenDifferentName_whenNameIsNot_thenTrue() {
        final T a = nonNullValueA();
        final T b = nonNullValueB();
        newTestCase()
            .subject(b)
            .expression(value -> value.nameIsNot(a.name()))
            .result(true)
            .name("nameIsNot[" + a.name() + "]")
            .expected("not[" + a.name() + "]")
            .actual(b.name())
            .run();
    }

    // -------------------------------------------------------------------------
    // caseInsensitiveNameIs
    // -------------------------------------------------------------------------

    @Test
    void givenSameName_whenCaseInsensitiveNameIs_thenTrue() {
        final T a = nonNullValueA();
        newTestCase()
            .subject(a)
            .expression(value -> value.caseInsensitiveNameIs(a.name()))
            .result(true)
            .name("caseInsensitiveNameIs[" + a.name() + "]")
            .expected("caseInsensitive[" + a.name() + "]")
            .actual(a.name())
            .run();
    }

    @Test
    void givenLowerCaseName_whenCaseInsensitiveNameIs_thenTrue() {
        final T a = nonNullValueA();
        newTestCase()
            .subject(a)
            .expression(value -> value.caseInsensitiveNameIs(a.name().toLowerCase()))
            .result(true)
            .name("caseInsensitiveNameIs[" + a.name().toLowerCase() + "]")
            .expected("caseInsensitive[" + a.name().toLowerCase() + "]")
            .actual(a.name())
            .run();
    }

    @Test
    void givenDifferentName_whenCaseInsensitiveNameIs_thenFalse() {
        final T a = nonNullValueA();
        final T b = nonNullValueB();
        newTestCase()
            .subject(b)
            .expression(value -> value.caseInsensitiveNameIs(a.name()))
            .result(false)
            .name("caseInsensitiveNameIs[" + a.name() + "]")
            .expected("caseInsensitive[" + a.name() + "]")
            .actual(b.name())
            .run();
    }

    // -------------------------------------------------------------------------
    // caseInsensitiveNameIsNot
    // -------------------------------------------------------------------------

    @Test
    void givenSameName_whenCaseInsensitiveNameIsNot_thenFalse() {
        final T a = nonNullValueA();
        newTestCase()
            .subject(a)
            .expression(value -> value.caseInsensitiveNameIsNot(a.name()))
            .result(false)
            .name("caseInsensitiveNameIsNot[" + a.name() + "]")
            .expected("not[caseInsensitive[" + a.name() + "]]")
            .actual(a.name())
            .run();
    }

    @Test
    void givenLowerCaseName_whenCaseInsensitiveNameIsNot_thenFalse() {
        final T a = nonNullValueA();
        newTestCase()
            .subject(a)
            .expression(value -> value.caseInsensitiveNameIsNot(a.name().toLowerCase()))
            .result(false)
            .name("caseInsensitiveNameIsNot[" + a.name().toLowerCase() + "]")
            .expected("not[caseInsensitive[" + a.name().toLowerCase() + "]]")
            .actual(a.name())
            .run();
    }

    @Test
    void givenDifferentName_whenCaseInsensitiveNameIsNot_thenTrue() {
        final T a = nonNullValueA();
        final T b = nonNullValueB();
        newTestCase()
            .subject(b)
            .expression(value -> value.caseInsensitiveNameIsNot(a.name()))
            .result(true)
            .name("caseInsensitiveNameIsNot[" + a.name() + "]")
            .expected("not[caseInsensitive[" + a.name() + "]]")
            .actual(b.name())
            .run();
    }
}
