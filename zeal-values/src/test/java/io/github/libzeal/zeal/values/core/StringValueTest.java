package io.github.libzeal.zeal.values.core;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.Diff;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.Rationale;
import io.github.libzeal.zeal.values.sdk.BaseValueTest;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.Function;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class StringValueTest extends BaseValueTest<String, StringValue> {

    @Override
    protected StringValue expression(String value) {
        return new StringValue(value);
    }

    @Override
    protected String nonNullValueA() {
        return "foo";
    }

    @Override
    protected String nonNullValueB() {
        return "bar";
    }

    // ---- isEmpty ----

    @Test
    void givenNonEmpty_whenIsEmpty_thenFalse() {
        newTestCase()
            .subject("a")
            .expression(StringValue::isEmpty)
            .result(false)
            .name("isEmpty")
            .expected("size = 0")
            .actual("size = 1")
            .run();
    }

    @Test
    void givenEmpty_whenIsEmpty_thenTrue() {
        newTestCase()
            .subject("")
            .expression(StringValue::isEmpty)
            .result(true)
            .name("isEmpty")
            .expected("size = 0")
            .actual("size = 0")
            .run();
    }

    @Test
    void givenWhitespace_whenIsEmpty_thenFalse() {
        newTestCase()
            .subject(" ")
            .expression(StringValue::isEmpty)
            .result(false)
            .name("isEmpty")
            .expected("size = 0")
            .actual("size = 1")
            .run();
    }

    // ---- isNotEmpty ----

    @Test
    void givenNonEmpty_whenIsNotEmpty_thenTrue() {
        newTestCase()
            .subject("a")
            .expression(StringValue::isNotEmpty)
            .result(true)
            .name("isNotEmpty")
            .expected("size > 0")
            .actual("size = 1")
            .run();
    }

    @Test
    void givenEmpty_whenIsNotEmpty_thenFalse() {
        newTestCase()
            .subject("")
            .expression(StringValue::isNotEmpty)
            .result(false)
            .name("isNotEmpty")
            .expected("size > 0")
            .actual("size = 0")
            .run();
    }

    @Test
    void givenWhitespace_whenIsNotEmpty_thenTrue() {
        newTestCase()
            .subject(" ")
            .expression(StringValue::isNotEmpty)
            .result(true)
            .name("isNotEmpty")
            .expected("size > 0")
            .actual("size = 1")
            .run();
    }

    // ---- isBlank ----

    @Test
    void givenNonBlank_whenIsBlank_thenFalse() {
        newTestCase()
            .subject("a")
            .expression(StringValue::isBlank)
            .result(false)
            .name("isBlank")
            .expected("blank")
            .actual("not blank")
            .run();
    }

    @Test
    void givenEmpty_whenIsBlank_thenTrue() {
        newTestCase()
            .subject("")
            .expression(StringValue::isBlank)
            .result(true)
            .name("isBlank")
            .expected("blank")
            .actual("blank")
            .run();
    }

    @Test
    void givenWhitespace_whenIsBlank_thenTrue() {
        newTestCase()
            .subject(" ")
            .expression(StringValue::isBlank)
            .result(true)
            .name("isBlank")
            .expected("blank")
            .actual("blank")
            .run();
    }

    // ---- isNotBlank ----

    @Test
    void givenNonBlank_whenIsNotBlank_thenTrue() {
        newTestCase()
            .subject("a")
            .expression(StringValue::isNotBlank)
            .result(true)
            .name("isNotBlank")
            .expected("not blank")
            .actual("not blank")
            .run();
    }

    @Test
    void givenEmpty_whenIsNotBlank_thenFalse() {
        newTestCase()
            .subject("")
            .expression(StringValue::isNotBlank)
            .result(false)
            .name("isNotBlank")
            .expected("not blank")
            .actual("blank")
            .run();
    }

    @Test
    void givenWhitespace_whenIsNotBlank_thenFalse() {
        newTestCase()
            .subject(" ")
            .expression(StringValue::isNotBlank)
            .result(false)
            .name("isNotBlank")
            .expected("not blank")
            .actual("blank")
            .run();
    }

    // ---- hasSizeOf ----

    @Test
    void givenSameLength_whenHasSizeOf_thenTrue() {
        newTestCase()
            .subject("a")
            .expression(value -> value.hasSizeOf(1))
            .result(true)
            .name("hasSizeOf[1]")
            .expected("size = 1")
            .actual("size = 1")
            .run();
    }

    @Test
    void givenShorter_whenHasSizeOf_thenFalse() {
        newTestCase()
            .subject("")
            .expression(value -> value.hasSizeOf(1))
            .result(false)
            .name("hasSizeOf[1]")
            .expected("size = 1")
            .actual("size = 0")
            .run();
    }

    @Test
    void givenLonger_whenHasSizeOf_thenFalse() {
        newTestCase()
            .subject("aa")
            .expression(value -> value.hasSizeOf(1))
            .result(false)
            .name("hasSizeOf[1]")
            .expected("size = 1")
            .actual("size = 2")
            .run();
    }

    // ---- isLongerThan ----

    @Test
    void givenSameLength_whenIsLongerThan_thenFalse() {
        newTestCase()
            .subject("a")
            .expression(value -> value.isLongerThan(1))
            .result(false)
            .name("isLongerThan[1]")
            .expected("size > 1")
            .actual("size = 1")
            .run();
    }

    @Test
    void givenShorter_whenIsLongerThan_thenFalse() {
        newTestCase()
            .subject("")
            .expression(value -> value.isLongerThan(1))
            .result(false)
            .name("isLongerThan[1]")
            .expected("size > 1")
            .actual("size = 0")
            .run();
    }

    @Test
    void givenLonger_whenIsLongerThan_thenTrue() {
        newTestCase()
            .subject("aa")
            .expression(value -> value.isLongerThan(1))
            .result(true)
            .name("isLongerThan[1]")
            .expected("size > 1")
            .actual("size = 2")
            .run();
    }

    // ---- isLongerThanOrEqualTo ----

    @Test
    void givenSameLength_whenIsLongerThanOrEqualTo_thenTrue() {
        newTestCase()
            .subject("a")
            .expression(value -> value.isLongerThanOrEqualTo(1))
            .result(true)
            .name("isLongerThanOrEqualTo[1]")
            .expected("size >= 1")
            .actual("size = 1")
            .run();
    }

    @Test
    void givenShorter_whenIsLongerThanOrEqualTo_thenFalse() {
        newTestCase()
            .subject("")
            .expression(value -> value.isLongerThanOrEqualTo(1))
            .result(false)
            .name("isLongerThanOrEqualTo[1]")
            .expected("size >= 1")
            .actual("size = 0")
            .run();
    }

    @Test
    void givenLonger_whenIsLongerThanOrEqualTo_thenTrue() {
        newTestCase()
            .subject("aa")
            .expression(value -> value.isLongerThanOrEqualTo(1))
            .result(true)
            .name("isLongerThanOrEqualTo[1]")
            .expected("size >= 1")
            .actual("size = 2")
            .run();
    }

    // ---- isShorterThan ----

    @Test
    void givenSameLength_whenIsShorterThan_thenFalse() {
        newTestCase()
            .subject("a")
            .expression(value -> value.isShorterThan(1))
            .result(false)
            .name("isShorterThan[1]")
            .expected("size < 1")
            .actual("size = 1")
            .run();
    }

    @Test
    void givenShorter_whenIsShorterThan_thenTrue() {
        newTestCase()
            .subject("")
            .expression(value -> value.isShorterThan(1))
            .result(true)
            .name("isShorterThan[1]")
            .expected("size < 1")
            .actual("size = 0")
            .run();
    }

    @Test
    void givenLonger_whenIsShorterThan_thenFalse() {
        newTestCase()
            .subject("aa")
            .expression(value -> value.isShorterThan(1))
            .result(false)
            .name("isShorterThan[1]")
            .expected("size < 1")
            .actual("size = 2")
            .run();
    }

    // ---- isShorterThanOrEqualTo ----

    @Test
    void givenSameLength_whenIsShorterThanOrEqualTo_thenTrue() {
        newTestCase()
            .subject("a")
            .expression(value -> value.isShorterThanOrEqualTo(1))
            .result(true)
            .name("isShorterThanOrEqualTo[1]")
            .expected("size <= 1")
            .actual("size = 1")
            .run();
    }

    @Test
    void givenShorter_whenIsShorterThanOrEqualTo_thenTrue() {
        newTestCase()
            .subject("")
            .expression(value -> value.isShorterThanOrEqualTo(1))
            .result(true)
            .name("isShorterThanOrEqualTo[1]")
            .expected("size <= 1")
            .actual("size = 0")
            .run();
    }

    @Test
    void givenLonger_whenIsShorterThanOrEqualTo_thenFalse() {
        newTestCase()
            .subject("aa")
            .expression(value -> value.isShorterThanOrEqualTo(1))
            .result(false)
            .name("isShorterThanOrEqualTo[1]")
            .expected("size <= 1")
            .actual("size = 2")
            .run();
    }

    // ---- includes ----

    @Test
    void givenIncludedChar_whenIncludes_thenTrue() {
        newTestCase()
            .subject("ab")
            .expression(value -> value.includes('a'))
            .result(true)
            .name("includes[a]")
            .expected("includes[a]")
            .actual("includes[a]")
            .hint("'a' found at index 0")
            .run();
    }

    @Test
    void givenExcludedChar_whenIncludes_thenFalse() {
        newTestCase()
            .subject("b")
            .expression(value -> value.includes('a'))
            .result(false)
            .name("includes[a]")
            .expected("includes[a]")
            .actual("excludes[a]")
            .hint("Subject does not include 'a'")
            .run();
    }

    @Test
    void givenIncludedString_whenIncludes_thenTrue() {
        newTestCase()
            .subject("ab")
            .expression(value -> value.includes("a"))
            .result(true)
            .name("includes[a]")
            .expected("includes[a]")
            .actual("includes[a]")
            .hint("'a' found at index 0")
            .run();
    }

    @Test
    void givenExcludedString_whenIncludes_thenFalse() {
        newTestCase()
            .subject("b")
            .expression(value -> value.includes("a"))
            .result(false)
            .name("includes[a]")
            .expected("includes[a]")
            .actual("excludes[a]")
            .hint("Subject does not include 'a'")
            .run();
    }

    // ---- excludes ----

    @Test
    void givenIncludedChar_whenExcludes_thenFalse() {
        newTestCase()
            .subject("ab")
            .expression(value -> value.excludes('a'))
            .result(false)
            .name("excludes[a]")
            .expected("excludes[a]")
            .actual("includes[a]")
            .hint("'a' found at index 0")
            .run();
    }

    @Test
    void givenExcludedChar_whenExcludes_thenTrue() {
        newTestCase()
            .subject("b")
            .expression(value -> value.excludes('a'))
            .result(true)
            .name("excludes[a]")
            .expected("excludes[a]")
            .actual("excludes[a]")
            .hint("Subject does not include 'a'")
            .run();
    }

    @Test
    void givenIncludedString_whenExcludes_thenFalse() {
        newTestCase()
            .subject("ab")
            .expression(value -> value.excludes("a"))
            .result(false)
            .name("excludes[a]")
            .expected("excludes[a]")
            .actual("includes[a]")
            .hint("'a' found at index 0")
            .run();
    }

    @Test
    void givenExcludedString_whenExcludes_thenTrue() {
        newTestCase()
            .subject("b")
            .expression(value -> value.excludes("a"))
            .result(true)
            .name("excludes[a]")
            .expected("excludes[a]")
            .actual("excludes[a]")
            .hint("Subject does not include 'a'")
            .run();
    }

    // ---- includesExactly ----

    @Test
    void givenOneOccurrence_whenIncludesExactly_thenTrue() {
        newTestCase()
            .subject("ab")
            .expression(value -> value.includesExactly('a', 1))
            .result(true)
            .name("includesExactly[a, 1]")
            .expected("found 'a' 1 time")
            .actual("found 'a' 1 time")
            .run();
    }

    @Test
    void givenTwoOccurrences_whenIncludesExactly_thenFalse() {
        newTestCase()
            .subject("aab")
            .expression(value -> value.includesExactly('a', 1))
            .result(false)
            .name("includesExactly[a, 1]")
            .expected("found 'a' 1 time")
            .actual("found 'a' 2 times")
            .run();
    }

    @Test
    void givenNoOccurrences_whenIncludesExactly_thenFalse() {
        newTestCase()
            .subject("b")
            .expression(value -> value.includesExactly('a', 1))
            .result(false)
            .name("includesExactly[a, 1]")
            .expected("found 'a' 1 time")
            .actual("found 'a' 0 times")
            .run();
    }

    // ---- includesMoreThan ----

    @Test
    void givenOneOccurrence_whenIncludesMoreThan_thenFalse() {
        newTestCase()
            .subject("ab")
            .expression(value -> value.includesMoreThan('a', 1))
            .result(false)
            .name("includesMoreThan[a, 1]")
            .expected("found 'a' more than 1 time")
            .actual("found 'a' 1 time")
            .run();
    }

    @Test
    void givenTwoOccurrences_whenIncludesMoreThan_thenTrue() {
        newTestCase()
            .subject("aab")
            .expression(value -> value.includesMoreThan('a', 1))
            .result(true)
            .name("includesMoreThan[a, 1]")
            .expected("found 'a' more than 1 time")
            .actual("found 'a' 2 times")
            .run();
    }

    @Test
    void givenNoOccurrences_whenIncludesMoreThan_thenFalse() {
        newTestCase()
            .subject("b")
            .expression(value -> value.includesMoreThan('a', 1))
            .result(false)
            .name("includesMoreThan[a, 1]")
            .expected("found 'a' more than 1 time")
            .actual("found 'a' 0 times")
            .run();
    }

    // ---- includesMoreThanOrEqualTo ----

    @Test
    void givenOneOccurrence_whenIncludesMoreThanOrEqualTo_thenTrue() {
        newTestCase()
            .subject("ab")
            .expression(value -> value.includesMoreThanOrEqualTo('a', 1))
            .result(true)
            .name("includesMoreThanOrEqualTo[a, 1]")
            .expected("found 'a' more than or equal to 1 time")
            .actual("found 'a' 1 time")
            .run();
    }

    @Test
    void givenTwoOccurrences_whenIncludesMoreThanOrEqualTo_thenTrue() {
        newTestCase()
            .subject("aab")
            .expression(value -> value.includesMoreThanOrEqualTo('a', 1))
            .result(true)
            .name("includesMoreThanOrEqualTo[a, 1]")
            .expected("found 'a' more than or equal to 1 time")
            .actual("found 'a' 2 times")
            .run();
    }

    @Test
    void givenNoOccurrences_whenIncludesMoreThanOrEqualTo_thenFalse() {
        newTestCase()
            .subject("b")
            .expression(value -> value.includesMoreThanOrEqualTo('a', 1))
            .result(false)
            .name("includesMoreThanOrEqualTo[a, 1]")
            .expected("found 'a' more than or equal to 1 time")
            .actual("found 'a' 0 times")
            .run();
    }

    // ---- includesLessThan ----

    @Test
    void givenOneOccurrence_whenIncludesLessThan_thenFalse() {
        newTestCase()
            .subject("ab")
            .expression(value -> value.includesLessThan('a', 1))
            .result(false)
            .name("includesLessThan[a, 1]")
            .expected("found 'a' less than 1 time")
            .actual("found 'a' 1 time")
            .run();
    }

    @Test
    void givenTwoOccurrences_whenIncludesLessThan_thenFalse() {
        newTestCase()
            .subject("aab")
            .expression(value -> value.includesLessThan('a', 1))
            .result(false)
            .name("includesLessThan[a, 1]")
            .expected("found 'a' less than 1 time")
            .actual("found 'a' 2 times")
            .run();
    }

    @Test
    void givenNoOccurrences_whenIncludesLessThan_thenTrue() {
        newTestCase()
            .subject("b")
            .expression(value -> value.includesLessThan('a', 1))
            .result(true)
            .name("includesLessThan[a, 1]")
            .expected("found 'a' less than 1 time")
            .actual("found 'a' 0 times")
            .run();
    }

    // ---- includesLessThanOrEqualTo ----

    @Test
    void givenOneOccurrence_whenIncludesLessThanOrEqualTo_thenTrue() {
        newTestCase()
            .subject("ab")
            .expression(value -> value.includesLessThanOrEqualTo('a', 1))
            .result(true)
            .name("includesLessThanOrEqualTo[a, 1]")
            .expected("found 'a' less than or equal to 1 time")
            .actual("found 'a' 1 time")
            .run();
    }

    @Test
    void givenTwoOccurrences_whenIncludesLessThanOrEqualTo_thenFalse() {
        newTestCase()
            .subject("aab")
            .expression(value -> value.includesLessThanOrEqualTo('a', 1))
            .result(false)
            .name("includesLessThanOrEqualTo[a, 1]")
            .expected("found 'a' less than or equal to 1 time")
            .actual("found 'a' 2 times")
            .run();
    }

    @Test
    void givenNoOccurrences_whenIncludesLessThanOrEqualTo_thenTrue() {
        newTestCase()
            .subject("b")
            .expression(value -> value.includesLessThanOrEqualTo('a', 1))
            .result(true)
            .name("includesLessThanOrEqualTo[a, 1]")
            .expected("found 'a' less than or equal to 1 time")
            .actual("found 'a' 0 times")
            .run();
    }

    // ---- startsWith ----

    @Test
    void givenDifferentPrefix_whenStartsWith_thenFalse() {
        newTestCase()
            .subject("bbaa")
            .expression(value -> value.startsWith("aa"))
            .result(false)
            .name("startsWith[aa]")
            .expected("aa")
            .actual("bb")
            .run();
    }

    @Test
    void givenMatchingPrefix_whenStartsWith_thenTrue() {
        newTestCase()
            .subject("aabb")
            .expression(value -> value.startsWith("aa"))
            .result(true)
            .name("startsWith[aa]")
            .expected("aa")
            .actual("aa")
            .run();
    }

    // ---- doesNotStartWith ----

    @Test
    void givenDifferentPrefix_whenDoesNotStartWith_thenTrue() {
        newTestCase()
            .subject("bbaa")
            .expression(value -> value.doesNotStartWith("aa"))
            .result(true)
            .name("doesNotStartWith[aa]")
            .expected("not[aa]")
            .actual("bb")
            .run();
    }

    @Test
    void givenMatchingPrefix_whenDoesNotStartWith_thenFalse() {
        newTestCase()
            .subject("aabb")
            .expression(value -> value.doesNotStartWith("aa"))
            .result(false)
            .name("doesNotStartWith[aa]")
            .expected("not[aa]")
            .actual("aa")
            .run();
    }

    // ---- endsWith ----

    @Test
    void givenMatchingSuffix_whenEndsWith_thenTrue() {
        newTestCase()
            .subject("bbaa")
            .expression(value -> value.endsWith("aa"))
            .result(true)
            .name("endsWith[aa]")
            .expected("aa")
            .actual("aa")
            .run();
    }

    @Test
    void givenDifferentSuffix_whenEndsWith_thenFalse() {
        newTestCase()
            .subject("aabb")
            .expression(value -> value.endsWith("aa"))
            .result(false)
            .name("endsWith[aa]")
            .expected("aa")
            .actual("bb")
            .run();
    }

    // ---- doesNotEndWith ----

    @Test
    void givenMatchingSuffix_whenDoesNotEndWith_thenFalse() {
        newTestCase()
            .subject("bbaa")
            .expression(value -> value.doesNotEndWith("aa"))
            .result(false)
            .name("doesNotEndWith[aa]")
            .expected("not[aa]")
            .actual("aa")
            .run();
    }

    @Test
    void givenDifferentSuffix_whenDoesNotEndWith_thenTrue() {
        newTestCase()
            .subject("aabb")
            .expression(value -> value.doesNotEndWith("aa"))
            .result(true)
            .name("doesNotEndWith[aa]")
            .expected("not[aa]")
            .actual("bb")
            .run();
    }

    // ---- matches ----

    @Test
    void givenMatchingString_whenMatches_thenTrue() {
        newTestCase()
            .subject("aab")
            .expression(value -> value.matches("a*b"))
            .result(true)
            .name("matches[a*b]")
            .expected("matches[a*b]")
            .actual("aab")
            .run();
    }

    @Test
    void givenNonMatchingString_whenMatches_thenFalse() {
        newTestCase()
            .subject("ccc")
            .expression(value -> value.matches("a*b"))
            .result(false)
            .name("matches[a*b]")
            .expected("matches[a*b]")
            .actual("ccc")
            .hint("Subject does not match 'a*b' (the regex must match the entire string)")
            .run();
    }

    // ---- doesNotMatch ----

    @Test
    void givenMatchingString_whenDoesNotMatch_thenFalse() {
        newTestCase()
            .subject("aab")
            .expression(value -> value.doesNotMatch("a*b"))
            .result(false)
            .name("doesNotMatch[a*b]")
            .expected("not[matches[a*b]]")
            .actual("aab")
            .hint("Subject matches 'a*b'")
            .run();
    }

    @Test
    void givenNonMatchingString_whenDoesNotMatch_thenTrue() {
        newTestCase()
            .subject("ccc")
            .expression(value -> value.doesNotMatch("a*b"))
            .result(true)
            .name("doesNotMatch[a*b]")
            .expected("not[matches[a*b]]")
            .actual("ccc")
            .run();
    }

    // ---- isCaseInsensitiveEqualTo ----

    @Test
    void givenSameCase_whenIsCaseInsensitiveEqualTo_thenTrue() {
        newTestCase()
            .subject("foo")
            .expression(value -> value.isCaseInsensitiveEqualTo("foo"))
            .result(true)
            .name("isCaseInsensitiveEqualTo[foo]")
            .expected("foo")
            .actual("foo")
            .run();
    }

    @Test
    void givenDifferentCase_whenIsCaseInsensitiveEqualTo_thenTrue() {
        newTestCase()
            .subject("foo")
            .expression(value -> value.isCaseInsensitiveEqualTo("Foo"))
            .result(true)
            .name("isCaseInsensitiveEqualTo[Foo]")
            .expected("Foo")
            .actual("foo")
            .run();
    }

    @Test
    void givenDifferentValue_whenIsCaseInsensitiveEqualTo_thenFalse() {
        newTestCase()
            .subject("foo")
            .expression(value -> value.isCaseInsensitiveEqualTo("bar"))
            .result(false)
            .name("isCaseInsensitiveEqualTo[bar]")
            .expected("bar")
            .actual("foo")
            .hint("Subject is not equal to expected, ignoring case (first difference at index 0)")
            .run();
    }

    @Test
    void givenDifferentCaseAndMissingCharacter_whenIsCaseInsensitiveEqualTo_thenOnlyMissingCharacterShown() {

        final Rationale rationale = new StringValue("hello Worl")
            .isCaseInsensitiveEqualTo("Hello World")
            .evaluate()
            .evaluated()
            .get(0)
            .rationale();

        assertEquals(
            List.of(new Diff.Same("Hello Worl"), new Diff.Removed("d")),
            assertInstanceOf(Diff.class, rationale.expected()).segments()
        );
        assertEquals(
            List.of(new Diff.Same("hello Worl")),
            assertInstanceOf(Diff.class, rationale.actual()).segments()
        );
        assertEquals(
            "Subject is not equal to expected, ignoring case (first difference at index 10)",
            rationale.hint().map(Description::text).orElse(null)
        );
    }

    @Test
    void givenNullArgument_whenIsCaseInsensitiveEqualTo_thenFalse() {
        newTestCase()
            .subject("foo")
            .expression(value -> value.isCaseInsensitiveEqualTo(null))
            .result(false)
            .name("isCaseInsensitiveEqualTo[(null)]")
            .expected("(null)")
            .actual("foo")
            .hint("Subject is not equal to expected, ignoring case")
            .run();
    }

    // ---- isEqualTo ----

    @Test
    void givenDifferentString_whenIsEqualTo_thenDifferenceShown() {

        final Rationale rationale = new StringValue("Hello, wrld!")
            .isEqualTo("Hello, world!")
            .evaluate()
            .evaluated()
            .get(0)
            .rationale();

        assertInstanceOf(Diff.class, rationale.expected());
        assertInstanceOf(Diff.class, rationale.actual());

        newTestCase()
            .subject("Hello, wrld!")
            .expression(value -> value.isEqualTo("Hello, world!"))
            .result(false)
            .name("isEqualTo[Hello, world!]")
            .expected("Hello, world!")
            .actual("Hello, wrld!")
            .hint("Subject is not equal to expected (first difference at index 8)")
            .run();
    }

    @Test
    void givenNonString_whenIsEqualTo_thenValuesAreCompared() {
        newTestCase()
            .subject("1")
            .expression(value -> value.isEqualTo(1))
            .result(false)
            .name("isEqualTo[1]")
            .expected("1 (Integer)")
            .actual("1 (String)")
            .hint("Subject is not equal to expected (using equals)")
            .run();
    }

    // ---- hasAtIndex ----

    @Test
    void givenLetterNotAtIndex_whenHasAtIndexChar_thenFalse() {
        newTestCase()
            .subject("abc")
            .expression(value -> value.hasAtIndex('c', 0))
            .result(false)
            .name("hasAtIndex[c, 0]")
            .expected("c")
            .actual("a")
            .run();
    }

    @Test
    void givenLetterAtIndex_whenHasAtIndexChar_thenTrue() {
        newTestCase()
            .subject("cba")
            .expression(value -> value.hasAtIndex('c', 0))
            .result(true)
            .name("hasAtIndex[c, 0]")
            .expected("c")
            .actual("c")
            .run();
    }

    @Test
    void givenMissingLetter_whenHasAtIndexChar_thenFalse() {
        newTestCase()
            .subject("cba")
            .expression(value -> value.hasAtIndex('z', 0))
            .result(false)
            .name("hasAtIndex[z, 0]")
            .expected("z")
            .actual("c")
            .run();
    }

    @Test
    void givenLetterAtIndexAndLater_whenHasAtIndexChar_thenTrue() {
        newTestCase()
            .subject("cabc")
            .expression(value -> value.hasAtIndex('c', 0))
            .result(true)
            .name("hasAtIndex[c, 0]")
            .expected("c")
            .actual("c")
            .run();
    }

    @Test
    void givenIndexOutOfBounds_whenHasAtIndexChar_thenFalse() {
        newTestCase()
            .subject("cba")
            .expression(value -> value.hasAtIndex('c', 3))
            .result(false)
            .name("hasAtIndex[c, 3]")
            .expected("c")
            .actual("Index 3 is out of bounds")
            .run();
    }

    @Test
    void givenLetterNotAtIndex_whenHasAtIndexString_thenFalse() {
        newTestCase()
            .subject("abc")
            .expression(value -> value.hasAtIndex("c", 0))
            .result(false)
            .name("hasAtIndex[c, 0]")
            .expected("c")
            .actual("a")
            .run();
    }

    @Test
    void givenLetterAtIndex_whenHasAtIndexString_thenTrue() {
        newTestCase()
            .subject("cba")
            .expression(value -> value.hasAtIndex("c", 0))
            .result(true)
            .name("hasAtIndex[c, 0]")
            .expected("c")
            .actual("c")
            .run();
    }

    @Test
    void givenMissingLetter_whenHasAtIndexString_thenFalse() {
        newTestCase()
            .subject("cba")
            .expression(value -> value.hasAtIndex("z", 0))
            .result(false)
            .name("hasAtIndex[z, 0]")
            .expected("z")
            .actual("c")
            .run();
    }

    @Test
    void givenLetterAtIndexAndLater_whenHasAtIndexString_thenTrue() {
        newTestCase()
            .subject("cabc")
            .expression(value -> value.hasAtIndex("c", 0))
            .result(true)
            .name("hasAtIndex[c, 0]")
            .expected("c")
            .actual("c")
            .run();
    }

    @Test
    void givenIndexOutOfBounds_whenHasAtIndexString_thenFalse() {
        newTestCase()
            .subject("cba")
            .expression(value -> value.hasAtIndex("c", 3))
            .result(false)
            .name("hasAtIndex[c, 3]")
            .expected("c")
            .actual("Index 3 is out of bounds")
            .run();
    }

    @Test
    void givenMultiCharacterNeedleAfterFirstIndex_whenHasAtIndexString_thenTrue() {
        newTestCase()
            .subject("abc")
            .expression(value -> value.hasAtIndex("bc", 1))
            .result(true)
            .name("hasAtIndex[bc, 1]")
            .expected("bc")
            .actual("bc")
            .run();
    }

    @Test
    void givenMultiCharacterNeedleAtIndexPastNeedleLength_whenHasAtIndexString_thenTrue() {
        newTestCase()
            .subject("abcabc")
            .expression(value -> value.hasAtIndex("bc", 4))
            .result(true)
            .name("hasAtIndex[bc, 4]")
            .expected("bc")
            .actual("bc")
            .run();
    }

    @Test
    void givenNegativeIndex_whenHasAtIndexChar_thenFalse() {
        newTestCase()
            .subject("cba")
            .expression(value -> value.hasAtIndex('c', -1))
            .result(false)
            .name("hasAtIndex[c, -1]")
            .expected("c")
            .actual("Index -1 is out of bounds")
            .run();
    }

    @Test
    void givenNegativeIndex_whenHasAtIndexString_thenFalse() {
        newTestCase()
            .subject("cba")
            .expression(value -> value.hasAtIndex("c", -1))
            .result(false)
            .name("hasAtIndex[c, -1]")
            .expected("c")
            .actual("Index -1 is out of bounds")
            .run();
    }

    // ---- doesNotHaveAtIndex ----

    @Test
    void givenLetterNotAtIndex_whenDoesNotHaveAtIndexChar_thenTrue() {
        newTestCase()
            .subject("abc")
            .expression(value -> value.doesNotHaveAtIndex('c', 0))
            .result(true)
            .name("doesNotHaveAtIndex[c, 0]")
            .expected("not[c]")
            .actual("a")
            .run();
    }

    @Test
    void givenLetterAtIndex_whenDoesNotHaveAtIndexChar_thenFalse() {
        newTestCase()
            .subject("cba")
            .expression(value -> value.doesNotHaveAtIndex('c', 0))
            .result(false)
            .name("doesNotHaveAtIndex[c, 0]")
            .expected("not[c]")
            .actual("c")
            .run();
    }

    @Test
    void givenMissingLetter_whenDoesNotHaveAtIndexChar_thenTrue() {
        newTestCase()
            .subject("cba")
            .expression(value -> value.doesNotHaveAtIndex('z', 0))
            .result(true)
            .name("doesNotHaveAtIndex[z, 0]")
            .expected("not[z]")
            .actual("c")
            .run();
    }

    @Test
    void givenLetterAtIndexAndEarlier_whenDoesNotHaveAtIndexChar_thenFalse() {
        newTestCase()
            .subject("cbc")
            .expression(value -> value.doesNotHaveAtIndex('c', 2))
            .result(false)
            .name("doesNotHaveAtIndex[c, 2]")
            .expected("not[c]")
            .actual("c")
            .run();
    }

    @Test
    void givenIndexOutOfBounds_whenDoesNotHaveAtIndexChar_thenTrue() {
        newTestCase()
            .subject("cba")
            .expression(value -> value.doesNotHaveAtIndex('c', 3))
            .result(true)
            .name("doesNotHaveAtIndex[c, 3]")
            .expected("not[c]")
            .actual("Index 3 is out of bounds")
            .run();
    }

    @Test
    void givenLetterNotAtIndex_whenDoesNotHaveAtIndexString_thenTrue() {
        newTestCase()
            .subject("abc")
            .expression(value -> value.doesNotHaveAtIndex("c", 0))
            .result(true)
            .name("doesNotHaveAtIndex[c, 0]")
            .expected("not[c]")
            .actual("a")
            .run();
    }

    @Test
    void givenLetterAtIndex_whenDoesNotHaveAtIndexString_thenFalse() {
        newTestCase()
            .subject("cba")
            .expression(value -> value.doesNotHaveAtIndex("c", 0))
            .result(false)
            .name("doesNotHaveAtIndex[c, 0]")
            .expected("not[c]")
            .actual("c")
            .run();
    }

    @Test
    void givenMissingLetter_whenDoesNotHaveAtIndexString_thenTrue() {
        newTestCase()
            .subject("cba")
            .expression(value -> value.doesNotHaveAtIndex("z", 0))
            .result(true)
            .name("doesNotHaveAtIndex[z, 0]")
            .expected("not[z]")
            .actual("c")
            .run();
    }

    @Test
    void givenLetterAtIndexAndEarlier_whenDoesNotHaveAtIndexString_thenFalse() {
        newTestCase()
            .subject("cbc")
            .expression(value -> value.doesNotHaveAtIndex("c", 2))
            .result(false)
            .name("doesNotHaveAtIndex[c, 2]")
            .expected("not[c]")
            .actual("c")
            .run();
    }

    @Test
    void givenMultiCharacterNeedleAfterFirstIndex_whenDoesNotHaveAtIndexString_thenFalse() {
        newTestCase()
            .subject("abc")
            .expression(value -> value.doesNotHaveAtIndex("bc", 1))
            .result(false)
            .name("doesNotHaveAtIndex[bc, 1]")
            .expected("not[bc]")
            .actual("bc")
            .run();
    }

    // ---- hasAtLastIndex ----

    @Test
    void givenLetterNotAtIndex_whenHasAtLastIndexChar_thenFalse() {
        newTestCase()
            .subject("abc")
            .expression(value -> value.hasAtLastIndex('c', 0))
            .result(false)
            .name("lastIndexOfIs[c, 0]")
            .expected("0")
            .actual("2")
            .run();
    }

    @Test
    void givenLetterAtIndex_whenHasAtLastIndexChar_thenTrue() {
        newTestCase()
            .subject("cba")
            .expression(value -> value.hasAtLastIndex('c', 0))
            .result(true)
            .name("lastIndexOfIs[c, 0]")
            .expected("0")
            .actual("0")
            .run();
    }

    @Test
    void givenMissingLetter_whenHasAtLastIndexChar_thenFalse() {
        newTestCase()
            .subject("cba")
            .expression(value -> value.hasAtLastIndex('z', 0))
            .result(false)
            .name("lastIndexOfIs[z, 0]")
            .expected("0")
            .actual("not found")
            .run();
    }

    @Test
    void givenLetterAtIndexAndLater_whenHasAtLastIndexChar_thenFalse() {
        newTestCase()
            .subject("cabc")
            .expression(value -> value.hasAtLastIndex('c', 0))
            .result(false)
            .name("lastIndexOfIs[c, 0]")
            .expected("0")
            .actual("3")
            .run();
    }

    @Test
    void givenLetterNotAtIndex_whenHasAtLastIndexString_thenFalse() {
        newTestCase()
            .subject("abc")
            .expression(value -> value.hasAtLastIndex("c", 0))
            .result(false)
            .name("lastIndexOfIs[c, 0]")
            .expected("0")
            .actual("2")
            .run();
    }

    @Test
    void givenLetterAtIndex_whenHasAtLastIndexString_thenTrue() {
        newTestCase()
            .subject("cba")
            .expression(value -> value.hasAtLastIndex("c", 0))
            .result(true)
            .name("lastIndexOfIs[c, 0]")
            .expected("0")
            .actual("0")
            .run();
    }

    @Test
    void givenMissingLetter_whenHasAtLastIndexString_thenFalse() {
        newTestCase()
            .subject("cba")
            .expression(value -> value.hasAtLastIndex("z", 0))
            .result(false)
            .name("lastIndexOfIs[z, 0]")
            .expected("0")
            .actual("not found")
            .run();
    }

    @Test
    void givenLetterAtIndexAndLater_whenHasAtLastIndexString_thenFalse() {
        newTestCase()
            .subject("cabc")
            .expression(value -> value.hasAtLastIndex("c", 0))
            .result(false)
            .name("lastIndexOfIs[c, 0]")
            .expected("0")
            .actual("3")
            .run();
    }

    // ---- doesNotHaveAtLastIndex ----

    @Test
    void givenLetterNotAtIndex_whenDoesNotHaveAtLastIndexChar_thenTrue() {
        newTestCase()
            .subject("abc")
            .expression(value -> value.doesNotHaveAtLastIndex('c', 0))
            .result(true)
            .name("lastIndexOfIsNot[c, 0]")
            .expected("not[0]")
            .actual("2")
            .run();
    }

    @Test
    void givenLetterAtIndex_whenDoesNotHaveAtLastIndexChar_thenFalse() {
        newTestCase()
            .subject("cba")
            .expression(value -> value.doesNotHaveAtLastIndex('c', 0))
            .result(false)
            .name("lastIndexOfIsNot[c, 0]")
            .expected("not[0]")
            .actual("0")
            .run();
    }

    @Test
    void givenMissingLetter_whenDoesNotHaveAtLastIndexChar_thenTrue() {
        newTestCase()
            .subject("cba")
            .expression(value -> value.doesNotHaveAtLastIndex('z', 0))
            .result(true)
            .name("lastIndexOfIsNot[z, 0]")
            .expected("not[0]")
            .actual("not found")
            .run();
    }

    @Test
    void givenLetterAtIndexAndLater_whenDoesNotHaveAtLastIndexChar_thenTrue() {
        newTestCase()
            .subject("cabc")
            .expression(value -> value.doesNotHaveAtLastIndex('c', 0))
            .result(true)
            .name("lastIndexOfIsNot[c, 0]")
            .expected("not[0]")
            .actual("3")
            .run();
    }

    @Test
    void givenLetterNotAtIndex_whenDoesNotHaveAtLastIndexString_thenTrue() {
        newTestCase()
            .subject("abc")
            .expression(value -> value.doesNotHaveAtLastIndex("c", 0))
            .result(true)
            .name("lastIndexOfIsNot[c, 0]")
            .expected("not[0]")
            .actual("2")
            .run();
    }

    @Test
    void givenLetterAtIndex_whenDoesNotHaveAtLastIndexString_thenFalse() {
        newTestCase()
            .subject("cba")
            .expression(value -> value.doesNotHaveAtLastIndex("c", 0))
            .result(false)
            .name("lastIndexOfIsNot[c, 0]")
            .expected("not[0]")
            .actual("0")
            .run();
    }

    @Test
    void givenMissingLetter_whenDoesNotHaveAtLastIndexString_thenTrue() {
        newTestCase()
            .subject("cba")
            .expression(value -> value.doesNotHaveAtLastIndex("z", 0))
            .result(true)
            .name("lastIndexOfIsNot[z, 0]")
            .expected("not[0]")
            .actual("not found")
            .run();
    }

    @Test
    void givenLetterAtIndexAndLater_whenDoesNotHaveAtLastIndexString_thenTrue() {
        newTestCase()
            .subject("cabc")
            .expression(value -> value.doesNotHaveAtLastIndex("c", 0))
            .result(true)
            .name("lastIndexOfIsNot[c, 0]")
            .expected("not[0]")
            .actual("3")
            .run();
    }

    // ---- lastIndexOfIs ----

    @Test
    void givenLastOccurrenceAtIndex_whenLastIndexOfIsCharacter_thenTrue() {
        newTestCase()
            .subject("cabc")
            .expression(value -> value.lastIndexOfIs((Character) 'c', 3))
            .result(true)
            .name("lastIndexOfIs[c, 3]")
            .expected("3")
            .actual("3")
            .run();
    }

    @Test
    void givenMissingLetter_whenLastIndexOfIsCharacter_thenFalse() {
        newTestCase()
            .subject("cba")
            .expression(value -> value.lastIndexOfIs((Character) 'z', 0))
            .result(false)
            .name("lastIndexOfIs[z, 0]")
            .expected("0")
            .actual("not found")
            .run();
    }

    @Test
    void givenLastOccurrenceAtIndex_whenLastIndexOfIsCharSequence_thenTrue() {
        newTestCase()
            .subject("abcabc")
            .expression(value -> value.lastIndexOfIs((CharSequence) "bc", 4))
            .result(true)
            .name("lastIndexOfIs[bc, 4]")
            .expected("4")
            .actual("4")
            .run();
    }

    @Test
    void givenOnlyEarlierOccurrenceAtIndex_whenLastIndexOfIsCharSequence_thenFalse() {
        newTestCase()
            .subject("abcabc")
            .expression(value -> value.lastIndexOfIs((CharSequence) "bc", 1))
            .result(false)
            .name("lastIndexOfIs[bc, 1]")
            .expected("1")
            .actual("4")
            .run();
    }

    // ---- lastIndexOfIsNot ----

    @Test
    void givenLastOccurrenceElsewhere_whenLastIndexOfIsNotCharacter_thenTrue() {
        newTestCase()
            .subject("cabc")
            .expression(value -> value.lastIndexOfIsNot((Character) 'c', 0))
            .result(true)
            .name("lastIndexOfIsNot[c, 0]")
            .expected("not[0]")
            .actual("3")
            .run();
    }

    @Test
    void givenLastOccurrenceAtIndex_whenLastIndexOfIsNotCharacter_thenFalse() {
        newTestCase()
            .subject("cabc")
            .expression(value -> value.lastIndexOfIsNot((Character) 'c', 3))
            .result(false)
            .name("lastIndexOfIsNot[c, 3]")
            .expected("not[3]")
            .actual("3")
            .run();
    }

    @Test
    void givenLastOccurrenceElsewhere_whenLastIndexOfIsNotCharSequence_thenTrue() {
        newTestCase()
            .subject("abcabc")
            .expression(value -> value.lastIndexOfIsNot((CharSequence) "bc", 1))
            .result(true)
            .name("lastIndexOfIsNot[bc, 1]")
            .expected("not[1]")
            .actual("4")
            .run();
    }

    @Test
    void givenLastOccurrenceAtIndex_whenLastIndexOfIsNotCharSequence_thenFalse() {
        newTestCase()
            .subject("abcabc")
            .expression(value -> value.lastIndexOfIsNot((CharSequence) "bc", 4))
            .result(false)
            .name("lastIndexOfIsNot[bc, 4]")
            .expected("not[4]")
            .actual("4")
            .run();
    }

    // ---- null character ----

    @Test
    void givenNullChar_whenIncludes_thenFalse() {
        newTestCase()
            .subject("abc")
            .expression(value -> value.includes((Character) null))
            .result(false)
            .name("includes[(null)]")
            .expected("includes[(null)]")
            .actual("excludes[(null)]")
            .hint("Subject does not include '(null)'")
            .run();
    }

    @Test
    void givenNullChar_whenIncludesAllOf_thenFalse() {
        newTestCase()
            .subject("abc")
            .expression(value -> value.includesAllOf('a', null))
            .result(false)
            .name("includesAll")
            .expected("All desired elements found in subject")
            .actual("At least one desired element not found in subject")
            .hint("The following desired elements were not found: [(null)]")
            .run();
    }

    @Test
    void givenOnlyNullChar_whenIncludesAnyOf_thenFalse() {
        newTestCase()
            .subject("abc")
            .expression(value -> value.includesAnyOf((Character) null))
            .result(false)
            .name("includesAny")
            .expected("At least one desired element found in subject")
            .actual("No desired elements found in subject")
            .hint("No desired elements found in subject")
            .run();
    }

    // ---- null character sequence ----

    @Test
    void givenNullCharSequenceAndSubjectOfNullText_whenIncludes_thenFalse() {
        newTestCase()
            .subject("null")
            .expression(value -> value.includes((CharSequence) null))
            .result(false)
            .name("includes[(null)]")
            .expected("includes[(null)]")
            .actual("excludes[(null)]")
            .hint("Subject does not include '(null)'")
            .run();
    }

    @Test
    void givenNullCharSequenceAndSubjectOfNullText_whenLastIndexOfIs_thenMinusOne() {
        newTestCase()
            .subject("null")
            .expression(value -> value.lastIndexOfIs((CharSequence) null, -1))
            .result(true)
            .name("lastIndexOfIs[(null), -1]")
            .expected("-1")
            .actual("not found")
            .run();
    }

    @Test
    void givenNullCharSequence_whenIncludesExactlyZeroTimes_thenTrue() {
        newTestCase()
            .subject("abc")
            .expression(value -> value.includesExactly((CharSequence) null, 0))
            .result(true)
            .name("includesExactly[(null), 0]")
            .expected("found '(null)' 0 times")
            .actual("found '(null)' 0 times")
            .run();
    }

    @Test
    void givenNullCharSequence_whenStartsWith_thenFalse() {
        newTestCase()
            .subject("abc")
            .expression(value -> value.startsWith((CharSequence) null))
            .result(false)
            .name("startsWith[(null)]")
            .expected("(null)")
            .actual("a")
            .hint("Subject has at least one element, but the first element is not (null)")
            .run();
    }

    @Test
    void givenNullCharSequenceAndEmptySubject_whenStartsWith_thenFalse() {
        newTestCase()
            .subject("")
            .expression(value -> value.startsWith((CharSequence) null))
            .result(false)
            .name("startsWith[(null)]")
            .expected("(null)")
            .actual("Subject is empty")
            .hint("Subject is empty")
            .run();
    }

    @Test
    void givenNullCharSequence_whenEndsWith_thenFalse() {
        newTestCase()
            .subject("abc")
            .expression(value -> value.endsWith((CharSequence) null))
            .result(false)
            .name("endsWith[(null)]")
            .expected("(null)")
            .actual("c")
            .hint("Subject has at least one element, but the last element is not (null)")
            .run();
    }

    @Test
    void givenNullCharSequenceAndEmptySubject_whenEndsWith_thenFalse() {
        newTestCase()
            .subject("")
            .expression(value -> value.endsWith((CharSequence) null))
            .result(false)
            .name("endsWith[(null)]")
            .expected("(null)")
            .actual("Subject is empty")
            .hint("Subject is empty")
            .run();
    }

    @Test
    void givenNullCharSequence_whenHasAtIndex_thenFalse() {
        newTestCase()
            .subject("abc")
            .expression(value -> value.hasAtIndex((CharSequence) null, 0))
            .result(false)
            .name("hasAtIndex[(null), 0]")
            .expected("(null)")
            .actual("a")
            .hint("Index 0 is within bounds, but the desired element was not found there")
            .run();
    }

    // ---- non-string character sequence ----

    @Test
    void givenStringBuilder_whenIncludes_thenTrue() {
        newTestCase()
            .subject("abc")
            .expression(value -> value.includes(new StringBuilder("bc")))
            .result(true)
            .name("includes[bc]")
            .expected("includes[bc]")
            .actual("includes[bc]")
            .hint("'bc' found at index 1")
            .run();
    }

    @Test
    void givenStringBuilder_whenStartsWith_thenTrue() {
        newTestCase()
            .subject("abc")
            .expression(value -> value.startsWith(new StringBuilder("ab")))
            .result(true)
            .name("startsWith[ab]")
            .expected("ab")
            .actual("ab")
            .run();
    }

    @Test
    void givenStringBuilder_whenEndsWith_thenTrue() {
        newTestCase()
            .subject("abc")
            .expression(value -> value.endsWith(new StringBuilder("bc")))
            .result(true)
            .name("endsWith[bc]")
            .expected("bc")
            .actual("bc")
            .run();
    }

    @Test
    void givenStringBuilder_whenHasAtIndex_thenTrue() {
        newTestCase()
            .subject("abc")
            .expression(value -> value.hasAtIndex(new StringBuilder("b"), 1))
            .result(true)
            .name("hasAtIndex[b, 1]")
            .expected("b")
            .actual("b")
            .run();
    }

    @Test
    void givenStringBuilder_whenIncludesExactly_thenTrue() {
        newTestCase()
            .subject("abab")
            .expression(value -> value.includesExactly(new StringBuilder("ab"), 2))
            .result(true)
            .name("includesExactly[ab, 2]")
            .expected("found 'ab' 2 times")
            .actual("found 'ab' 2 times")
            .run();
    }

    // ---- empty character sequence ----

    @Test
    void givenEmptySubject_whenIncludesEmpty_thenTrue() {
        newTestCase()
            .subject("")
            .expression(value -> value.includes(""))
            .result(true)
            .name("includes[]")
            .expected("includes[]")
            .actual("includes[]")
            .run();
    }

    @Test
    void givenEmptySubject_whenStartsWithEmpty_thenTrue() {
        newTestCase()
            .subject("")
            .expression(value -> value.startsWith(""))
            .result(true)
            .name("startsWith[]")
            .expected("")
            .actual("")
            .run();
    }

    @Test
    void givenNonEmptySubject_whenStartsWithEmpty_thenTrue() {
        newTestCase()
            .subject("abc")
            .expression(value -> value.startsWith(""))
            .result(true)
            .name("startsWith[]")
            .expected("")
            .actual("")
            .run();
    }

    @Test
    void givenEmptySubject_whenEndsWithEmpty_thenTrue() {
        newTestCase()
            .subject("")
            .expression(value -> value.endsWith(""))
            .result(true)
            .name("endsWith[]")
            .expected("")
            .actual("")
            .run();
    }

    @Test
    void givenNonEmptySubject_whenEndsWithEmpty_thenTrue() {
        newTestCase()
            .subject("abc")
            .expression(value -> value.endsWith(""))
            .result(true)
            .name("endsWith[]")
            .expected("")
            .actual("")
            .run();
    }

    @Test
    void givenIndexEqualToLength_whenHasAtIndexEmpty_thenTrue() {
        newTestCase()
            .subject("abc")
            .expression(value -> value.hasAtIndex("", 3))
            .result(true)
            .name("hasAtIndex[, 3]")
            .expected("")
            .actual("")
            .run();
    }

    @Test
    void givenIndexPastLength_whenHasAtIndexEmpty_thenFalse() {
        newTestCase()
            .subject("abc")
            .expression(value -> value.hasAtIndex("", 4))
            .result(false)
            .name("hasAtIndex[, 4]")
            .expected("")
            .actual("Index 4 is out of bounds")
            .hint("Index 4 is out of bounds")
            .run();
    }

    @Test
    void givenIndexEqualToLength_whenHasAtIndexNonEmpty_thenFalse() {
        newTestCase()
            .subject("abc")
            .expression(value -> value.hasAtIndex("c", 3))
            .result(false)
            .name("hasAtIndex[c, 3]")
            .expected("c")
            .actual("Index 3 is out of bounds")
            .hint("Index 3 is out of bounds")
            .run();
    }

    @Test
    void givenDesiredLongerThanRemainder_whenHasAtIndex_thenFalse() {
        newTestCase()
            .subject("abc")
            .expression(value -> value.hasAtIndex("cd", 2))
            .result(false)
            .name("hasAtIndex[cd, 2]")
            .expected("cd")
            .actual("c")
            .run();
    }

    @Test
    void givenEmpty_whenLastIndexOfIs_thenLength() {
        newTestCase()
            .subject("abc")
            .expression(value -> value.lastIndexOfIs("", 3))
            .result(true)
            .name("lastIndexOfIs[, 3]")
            .expected("3")
            .actual("3")
            .run();
    }

    // ---- character sequence occurrences ----

    @Test
    void givenOverlappingOccurrences_whenIncludesExactly_thenCountedWithoutOverlap() {
        newTestCase()
            .subject("aaa")
            .expression(value -> value.includesExactly("aa", 1))
            .result(true)
            .name("includesExactly[aa, 1]")
            .expected("found 'aa' 1 time")
            .actual("found 'aa' 1 time")
            .run();
    }

    @Test
    void givenSeparateOccurrences_whenIncludesExactly_thenTrue() {
        newTestCase()
            .subject("abcab")
            .expression(value -> value.includesExactly("ab", 2))
            .result(true)
            .name("includesExactly[ab, 2]")
            .expected("found 'ab' 2 times")
            .actual("found 'ab' 2 times")
            .run();
    }

    @Test
    void givenNoOccurrences_whenIncludesExactlyCharSequence_thenFalse() {
        newTestCase()
            .subject("abc")
            .expression(value -> value.includesExactly("cd", 1))
            .result(false)
            .name("includesExactly[cd, 1]")
            .expected("found 'cd' 1 time")
            .actual("found 'cd' 0 times")
            .run();
    }

    @Test
    void givenEmpty_whenIncludesExactlyLengthPlusOne_thenTrue() {
        newTestCase()
            .subject("abc")
            .expression(value -> value.includesExactly("", 4))
            .result(true)
            .name("includesExactly[, 4]")
            .expected("found '' 4 times")
            .actual("found '' 4 times")
            .run();
    }

    @Test
    void givenEmptySubject_whenIncludesEmptyOnce_thenTrue() {
        newTestCase()
            .subject("")
            .expression(value -> value.includesOnce(""))
            .result(true)
            .name("includesExactly[, 1]")
            .expected("found '' 1 time")
            .actual("found '' 1 time")
            .run();
    }

    @Test
    void givenOneOccurrence_whenIncludesOnceCharSequence_thenTrue() {
        newTestCase()
            .subject("abc")
            .expression(value -> value.includesOnce("bc"))
            .result(true)
            .name("includesExactly[bc, 1]")
            .expected("found 'bc' 1 time")
            .actual("found 'bc' 1 time")
            .run();
    }

    @Test
    void givenTwoOccurrences_whenIncludesMoreThanCharSequence_thenTrue() {
        newTestCase()
            .subject("abab")
            .expression(value -> value.includesMoreThan("ab", 1))
            .result(true)
            .name("includesMoreThan[ab, 1]")
            .expected("found 'ab' more than 1 time")
            .actual("found 'ab' 2 times")
            .run();
    }

    @Test
    void givenOneOccurrence_whenIncludesMoreThanOrEqualToCharSequence_thenTrue() {
        newTestCase()
            .subject("ab")
            .expression(value -> value.includesMoreThanOrEqualTo("ab", 1))
            .result(true)
            .name("includesMoreThanOrEqualTo[ab, 1]")
            .expected("found 'ab' more than or equal to 1 time")
            .actual("found 'ab' 1 time")
            .run();
    }

    @Test
    void givenTwoOccurrences_whenIncludesLessThanCharSequence_thenFalse() {
        newTestCase()
            .subject("abab")
            .expression(value -> value.includesLessThan("ab", 2))
            .result(false)
            .name("includesLessThan[ab, 2]")
            .expected("found 'ab' less than 2 times")
            .actual("found 'ab' 2 times")
            .run();
    }

    @Test
    void givenTwoOccurrences_whenIncludesLessThanOrEqualToCharSequence_thenTrue() {
        newTestCase()
            .subject("abab")
            .expression(value -> value.includesLessThanOrEqualTo("ab", 2))
            .result(true)
            .name("includesLessThanOrEqualTo[ab, 2]")
            .expected("found 'ab' less than or equal to 2 times")
            .actual("found 'ab' 2 times")
            .run();
    }

    // ---- character endsWith ----

    @Test
    void givenMatchingLastChar_whenEndsWith_thenTrue() {
        newTestCase()
            .subject("abc")
            .expression(value -> value.endsWith('c'))
            .result(true)
            .name("endsWith[c]")
            .expected("c")
            .actual("c")
            .hint("The last element is c")
            .run();
    }

    @Test
    void givenEmptySubject_whenEndsWithChar_thenFalse() {
        newTestCase()
            .subject("")
            .expression(value -> value.endsWith('c'))
            .result(false)
            .name("endsWith[c]")
            .expected("c")
            .actual("Subject is empty")
            .hint("Subject is empty")
            .run();
    }

    @Test
    void givenNullChar_whenLastIndexOfIs_thenMinusOne() {
        newTestCase()
            .subject("abc")
            .expression(value -> value.lastIndexOfIs((Character) null, -1))
            .result(true)
            .name("lastIndexOfIs[(null), -1]")
            .expected("-1")
            .actual("not found")
            .run();
    }

    @Test
    void givenNullChar_whenIncludesExactlyZeroTimes_thenTrue() {
        newTestCase()
            .subject("abc")
            .expression(value -> value.includesExactly((Character) null, 0))
            .result(true)
            .name("includesExactly[(null), 0]")
            .expected("found '(null)' 0 times")
            .actual("found '(null)' 0 times")
            .run();
    }

    // ---- null subject ----

    @Test
    void givenNullSubject_whenStringChecks_thenFalseWithNullActual() {

        final List<Function<StringValue, StringValue>> checks = List.of(
            value -> value.isBlank(),
            value -> value.isNotBlank(),
            value -> value.includes("a"),
            value -> value.excludes("a"),
            value -> value.includesExactly("a", 1),
            value -> value.includesOnce("a"),
            value -> value.includesMoreThan("a", 0),
            value -> value.includesMoreThanOrEqualTo("a", 1),
            value -> value.includesLessThan("a", 1),
            value -> value.includesLessThanOrEqualTo("a", 1),
            value -> value.hasAtIndex("a", 0),
            value -> value.doesNotHaveAtIndex("a", 0),
            value -> value.lastIndexOfIs("a", 0),
            value -> value.lastIndexOfIsNot("a", 0),
            value -> value.startsWith("a"),
            value -> value.doesNotStartWith("a"),
            value -> value.endsWith("a"),
            value -> value.doesNotEndWith("a"),
            value -> value.matches("a"),
            value -> value.doesNotMatch("a"),
            value -> value.isCaseInsensitiveEqualTo("a"),
            value -> value.hasAtLastIndex("a", 0),
            value -> value.doesNotHaveAtLastIndex("a", 0),
            value -> value.allSatisfy(c -> true),
            value -> value.anySatisfies(c -> true),
            value -> value.noneSatisfies(c -> false)
        );

        for (final Function<StringValue, StringValue> check : checks) {

            final Evaluation evaluation = check.apply(new StringValue(null)).evaluate().evaluated().get(0);

            assertFalse(evaluation.isTrue(), evaluation.name().text());
            assertEquals("(null)", evaluation.rationale().actual().text(), evaluation.name().text());
            assertFalse(evaluation.rationale().hint().isPresent(), evaluation.name().text());
        }
    }

    // ---- satisfy ----

    @Test
    void givenAllCharactersSatisfy_whenAllSatisfy_thenTrue() {
        newTestCase()
            .subject("123")
            .expression(value -> value.allSatisfy(Character::isDigit))
            .result(true)
            .name("allSatisfy")
            .expected("All elements satisfy condition")
            .actual("All elements satisfy condition")
            .run();
    }

    @Test
    void givenOneCharacterDoesNotSatisfy_whenAllSatisfy_thenFalse() {
        newTestCase()
            .subject("1a3")
            .expression(value -> value.allSatisfy(Character::isDigit))
            .result(false)
            .name("allSatisfy")
            .expected("All elements satisfy condition")
            .actual("At least one element does not satisfy condition")
            .hint("The first element that does not satisfy condition: a")
            .run();
    }

    @Test
    void givenOneCharacterSatisfies_whenAnySatisfies_thenTrue() {
        newTestCase()
            .subject("abC")
            .expression(value -> value.anySatisfies(Character::isUpperCase))
            .result(true)
            .name("anySatisfies")
            .expected("At least one element satisfies condition")
            .actual("At least one element satisfies condition")
            .hint("The first element that satisfies condition: C")
            .run();
    }

    @Test
    void givenNoCharacterSatisfies_whenNoneSatisfies_thenTrue() {
        newTestCase()
            .subject("abc")
            .expression(value -> value.noneSatisfies(Character::isWhitespace))
            .result(true)
            .name("noneSatisfies")
            .expected("No elements satisfy condition")
            .actual("No elements satisfy condition")
            .run();
    }

    @Test
    void givenManyCharactersDoNotSatisfy_whenAllSatisfy_thenSearchStopsEarly() {

        final AtomicInteger tests = new AtomicInteger();

        newTestCase()
            .subject("a".repeat(100))
            .expression(value -> value.allSatisfy(c -> tests.incrementAndGet() < 0))
            .result(false)
            .name("allSatisfy")
            .expected("All elements satisfy condition")
            .actual("At least one element does not satisfy condition")
            .run();

        // The search stops at the first element that does not satisfy the
        // condition
        assertEquals(1, tests.get());
    }
}
