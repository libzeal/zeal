package io.github.libzeal.zeal.values.core;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.Diff;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.Rationale;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.Conditions;
import io.github.libzeal.zeal.values.BaseValueTest;
import io.github.libzeal.zeal.values.core.test.Case;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Stream;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static io.github.libzeal.zeal.values.core.test.Case.fails;
import static io.github.libzeal.zeal.values.core.test.Case.passes;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class StringValueTest extends BaseValueTest<String, StringValue> {

    private static final String NOT_AT_INDEX_0 =
            "Index 0 is within bounds, but the desired element was not found there";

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

    @Override
    protected String equalHint() {
        return "Subject is equal to expected";
    }

    @Override
    protected String notEqualHint() {
        return "Subject is not equal to expected (first difference at index 0)";
    }

    // -------------------------------------------------------------------------
    // isEmpty
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> isEmptyCases() {
        return Stream.of(
                fails("a", "size = 1"),
                passes("", "size = 0"),
                fails(" ", "size = 1")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isEmptyCases")
    void whenIsEmpty_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(StringValue::isEmpty)
                .name("isEmpty")
                .expected("size = 0")
                .run();
    }

    // -------------------------------------------------------------------------
    // isNotEmpty
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> isNotEmptyCases() {
        return Stream.of(
                passes("a", "size = 1"),
                fails("", "size = 0"),
                passes(" ", "size = 1")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isNotEmptyCases")
    void whenIsNotEmpty_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(StringValue::isNotEmpty)
                .name("isNotEmpty")
                .expected("size > 0")
                .run();
    }

    // -------------------------------------------------------------------------
    // isBlank
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> isBlankCases() {
        return Stream.of(
                fails("a", "not blank"),
                passes("", "blank"),
                passes(" ", "blank")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isBlankCases")
    void whenIsBlank_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(StringValue::isBlank)
                .name("isBlank")
                .expected("blank")
                .run();
    }

    // -------------------------------------------------------------------------
    // isNotBlank
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> isNotBlankCases() {
        return Stream.of(
                passes("a", "not blank"),
                fails("", "blank"),
                fails(" ", "blank")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isNotBlankCases")
    void whenIsNotBlank_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(StringValue::isNotBlank)
                .name("isNotBlank")
                .expected("not blank")
                .run();
    }

    // -------------------------------------------------------------------------
    // hasSizeOf
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> hasSizeOfCases() {
        return Stream.of(
                passes("a", "size = 1"),
                fails("", "size = 0"),
                fails("aa", "size = 2")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("hasSizeOfCases")
    void whenHasSizeOf_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.hasSizeOf(1))
                .name("hasSizeOf[1]")
                .expected("size = 1")
                .run();
    }

    // -------------------------------------------------------------------------
    // isLongerThan
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> isLongerThanCases() {
        return Stream.of(
                fails("a", "size = 1"),
                fails("", "size = 0"),
                passes("aa", "size = 2")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isLongerThanCases")
    void whenIsLongerThan_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isLongerThan(1))
                .name("isLongerThan[1]")
                .expected("size > 1")
                .run();
    }

    // -------------------------------------------------------------------------
    // isLongerThanOrEqualTo
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> isLongerThanOrEqualToCases() {
        return Stream.of(
                passes("a", "size = 1"),
                fails("", "size = 0"),
                passes("aa", "size = 2")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isLongerThanOrEqualToCases")
    void whenIsLongerThanOrEqualTo_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isLongerThanOrEqualTo(1))
                .name("isLongerThanOrEqualTo[1]")
                .expected("size >= 1")
                .run();
    }

    // -------------------------------------------------------------------------
    // isShorterThan
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> isShorterThanCases() {
        return Stream.of(
                fails("a", "size = 1"),
                passes("", "size = 0"),
                fails("aa", "size = 2")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isShorterThanCases")
    void whenIsShorterThan_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isShorterThan(1))
                .name("isShorterThan[1]")
                .expected("size < 1")
                .run();
    }

    // -------------------------------------------------------------------------
    // isShorterThanOrEqualTo
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> isShorterThanOrEqualToCases() {
        return Stream.of(
                passes("a", "size = 1"),
                passes("", "size = 0"),
                fails("aa", "size = 2")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isShorterThanOrEqualToCases")
    void whenIsShorterThanOrEqualTo_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isShorterThanOrEqualTo(1))
                .name("isShorterThanOrEqualTo[1]")
                .expected("size <= 1")
                .run();
    }

    // -------------------------------------------------------------------------
    // includes
    // -------------------------------------------------------------------------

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

    private static Stream<Arguments> includesStringCases() {
        return Stream.of(
                arguments("a", passes("ab", "includes[a]", "'a' found at index 0")),
                arguments("a", fails("b", "excludes[a]", "Subject does not include 'a'")),
                arguments("", passes("", "includes[]", "'' found at index 0"))
        );
    }

    @ParameterizedTest(name = "{0}, {1}")
    @MethodSource("includesStringCases")
    void givenString_whenIncludes_thenOutcomeIsCorrect(final String desired, final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.includes(desired))
                .name("includes[" + desired + "]")
                .expected("includes[" + desired + "]")
                .run();
    }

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

    // -------------------------------------------------------------------------
    // excludes
    // -------------------------------------------------------------------------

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

    // -------------------------------------------------------------------------
    // includesExactly
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> includesExactlyCharacterCases() {
        return Stream.of(
                passes("ab", "found 'a' 1 time"),
                fails("aab", "found 'a' 2 times"),
                fails("b", "found 'a' 0 times")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("includesExactlyCharacterCases")
    void givenCharacter_whenIncludesExactly_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.includesExactly('a', 1))
                .name("includesExactly[a, 1]")
                .expected("found 'a' 1 time")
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

    private static Stream<Arguments> includesExactlyStringCases() {
        return Stream.of(
                // Occurrences that overlap are only counted once
                arguments("aa", 1, passes("aaa", "found 'aa' 1 time")),
                arguments("ab", 2, passes("abcab", "found 'ab' 2 times")),
                arguments("cd", 1, fails("abc", "found 'cd' 0 times")),
                // Found before every character and at the end
                arguments("", 4, passes("abc", "found '' 4 times"))
        );
    }

    @ParameterizedTest(name = "{0}, {1}, {2}")
    @MethodSource("includesExactlyStringCases")
    void givenString_whenIncludesExactly_thenOutcomeIsCorrect(
            final String desired,
            final int times,
            final Case<String> testCase
    ) {

        newTestCase(testCase)
                .expression(value -> value.includesExactly(desired, times))
                .name("includesExactly[" + desired + ", " + times + "]")
                .expected("found '" + desired + "' " + times + (times == 1 ? " time" : " times"))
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

    // -------------------------------------------------------------------------
    // includesMoreThan
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> includesMoreThanCharacterCases() {
        return Stream.of(
                fails("ab", "found 'a' 1 time"),
                passes("aab", "found 'a' 2 times"),
                fails("b", "found 'a' 0 times")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("includesMoreThanCharacterCases")
    void givenCharacter_whenIncludesMoreThan_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.includesMoreThan('a', 1))
                .name("includesMoreThan[a, 1]")
                .expected("found 'a' more than 1 time")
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

    // -------------------------------------------------------------------------
    // includesMoreThanOrEqualTo
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> includesMoreThanOrEqualToCharacterCases() {
        return Stream.of(
                passes("ab", "found 'a' 1 time"),
                passes("aab", "found 'a' 2 times"),
                fails("b", "found 'a' 0 times")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("includesMoreThanOrEqualToCharacterCases")
    void givenCharacter_whenIncludesMoreThanOrEqualTo_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.includesMoreThanOrEqualTo('a', 1))
                .name("includesMoreThanOrEqualTo[a, 1]")
                .expected("found 'a' more than or equal to 1 time")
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

    // -------------------------------------------------------------------------
    // includesLessThan
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> includesLessThanCharacterCases() {
        return Stream.of(
                fails("ab", "found 'a' 1 time"),
                fails("aab", "found 'a' 2 times"),
                passes("b", "found 'a' 0 times")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("includesLessThanCharacterCases")
    void givenCharacter_whenIncludesLessThan_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.includesLessThan('a', 1))
                .name("includesLessThan[a, 1]")
                .expected("found 'a' less than 1 time")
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

    // -------------------------------------------------------------------------
    // includesLessThanOrEqualTo
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> includesLessThanOrEqualToCharacterCases() {
        return Stream.of(
                passes("ab", "found 'a' 1 time"),
                fails("aab", "found 'a' 2 times"),
                passes("b", "found 'a' 0 times")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("includesLessThanOrEqualToCharacterCases")
    void givenCharacter_whenIncludesLessThanOrEqualTo_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.includesLessThanOrEqualTo('a', 1))
                .name("includesLessThanOrEqualTo[a, 1]")
                .expected("found 'a' less than or equal to 1 time")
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

    // -------------------------------------------------------------------------
    // startsWith
    // -------------------------------------------------------------------------

    private static Stream<Arguments> startsWithStringCases() {
        return Stream.of(
                arguments(
                        "aa",
                        fails("bbaa", "bb", "Subject has at least one element, but the first element is not 'aa'")
                ),
                arguments("aa", passes("aabb", "aa", "The first element is 'aa'")),
                arguments("", passes("", "", "The first element is ''")),
                arguments("", passes("abc", "", "The first element is ''"))
        );
    }

    @ParameterizedTest(name = "{0}, {1}")
    @MethodSource("startsWithStringCases")
    void givenString_whenStartsWith_thenOutcomeIsCorrect(final String desired, final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.startsWith(desired))
                .name("startsWith[" + desired + "]")
                .expected(desired)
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
            .hint("Subject has at least one element, but the first element is not '(null)'")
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
    void givenStringBuilder_whenStartsWith_thenTrue() {
        newTestCase()
            .subject("abc")
            .expression(value -> value.startsWith(new StringBuilder("ab")))
            .result(true)
            .name("startsWith[ab]")
            .expected("ab")
            .actual("ab")
            .hint("The first element is 'ab'")
            .run();
    }

    // -------------------------------------------------------------------------
    // doesNotStartWith
    // -------------------------------------------------------------------------

    @Test
    void givenDifferentPrefix_whenDoesNotStartWith_thenTrue() {
        newTestCase()
            .subject("bbaa")
            .expression(value -> value.doesNotStartWith("aa"))
            .result(true)
            .name("doesNotStartWith[aa]")
            .expected("not[aa]")
            .actual("bb")
            .hint("Subject has at least one element, but the first element is not 'aa'")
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
            .hint("The first element is 'aa'")
            .run();
    }

    // -------------------------------------------------------------------------
    // endsWith
    // -------------------------------------------------------------------------

    private static Stream<Arguments> endsWithStringCases() {
        return Stream.of(
                arguments("aa", passes("bbaa", "aa", "The last element is 'aa'")),
                arguments(
                        "aa",
                        fails("aabb", "bb", "Subject has at least one element, but the last element is not 'aa'")
                ),
                arguments("", passes("", "", "The last element is ''")),
                arguments("", passes("abc", "", "The last element is ''"))
        );
    }

    @ParameterizedTest(name = "{0}, {1}")
    @MethodSource("endsWithStringCases")
    void givenString_whenEndsWith_thenOutcomeIsCorrect(final String desired, final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.endsWith(desired))
                .name("endsWith[" + desired + "]")
                .expected(desired)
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
            .hint("Subject has at least one element, but the last element is not '(null)'")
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
    void givenStringBuilder_whenEndsWith_thenTrue() {
        newTestCase()
            .subject("abc")
            .expression(value -> value.endsWith(new StringBuilder("bc")))
            .result(true)
            .name("endsWith[bc]")
            .expected("bc")
            .actual("bc")
            .hint("The last element is 'bc'")
            .run();
    }

    @Test
    void givenMatchingLastChar_whenEndsWith_thenTrue() {
        newTestCase()
            .subject("abc")
            .expression(value -> value.endsWith('c'))
            .result(true)
            .name("endsWith[c]")
            .expected("c")
            .actual("c")
            .hint("The last element is 'c'")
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

    // -------------------------------------------------------------------------
    // doesNotEndWith
    // -------------------------------------------------------------------------

    @Test
    void givenMatchingSuffix_whenDoesNotEndWith_thenFalse() {
        newTestCase()
            .subject("bbaa")
            .expression(value -> value.doesNotEndWith("aa"))
            .result(false)
            .name("doesNotEndWith[aa]")
            .expected("not[aa]")
            .actual("aa")
            .hint("The last element is 'aa'")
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
            .hint("Subject has at least one element, but the last element is not 'aa'")
            .run();
    }

    // -------------------------------------------------------------------------
    // matches
    // -------------------------------------------------------------------------

    @Test
    void givenMatchingString_whenMatches_thenTrue() {
        newTestCase()
            .subject("aab")
            .expression(value -> value.matches("a*b"))
            .result(true)
            .name("matches[a*b]")
            .expected("matches[a*b]")
            .actual("aab")
            .hint("Subject matches 'a*b'")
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

    @Test
    void givenNullRegex_whenMatches_thenFalse() {
        newTestCase()
            .subject("ab")
            .expression(value -> value.matches(null))
            .result(false)
            .name("matches[(null)]")
            .expected("(always fails)")
            .actual("ab")
            .hint("Cannot match using a (null) regular expression")
            .run();
    }

    // -------------------------------------------------------------------------
    // doesNotMatch
    // -------------------------------------------------------------------------

    @Test
    void givenNullRegex_whenDoesNotMatch_thenFalse() {
        newTestCase()
            .subject("ab")
            .expression(value -> value.doesNotMatch(null))
            .result(false)
            .name("doesNotMatch[(null)]")
            .expected("(always fails)")
            .actual("ab")
            .hint("Cannot match using a (null) regular expression")
            .run();
    }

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
            .hint("Subject does not match 'a*b' (the regex must match the entire string)")
            .run();
    }

    // -------------------------------------------------------------------------
    // isCaseInsensitiveEqualTo
    // -------------------------------------------------------------------------

    private static Stream<Arguments> isCaseInsensitiveEqualToCases() {
        return Stream.of(
                arguments("foo", passes("foo", "foo", "Subject is equal to expected, ignoring case")),
                arguments("Foo", passes("foo", "foo", "Subject is equal to expected, ignoring case")),
                arguments(
                        "bar",
                        fails(
                                "foo",
                                "foo",
                                "Subject is not equal to expected, ignoring case (first difference at index 0)"
                        )
                )
        );
    }

    @ParameterizedTest(name = "{0}, {1}")
    @MethodSource("isCaseInsensitiveEqualToCases")
    void whenIsCaseInsensitiveEqualTo_thenOutcomeIsCorrect(final String desired, final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isCaseInsensitiveEqualTo(desired))
                .name("isCaseInsensitiveEqualTo[" + desired + "]")
                .expected(desired)
                .run();
    }

    @Test
    void givenDifferentCaseAndMissingCharacter_whenIsCaseInsensitiveEqualTo_thenOnlyMissingCharacterShown() {

        final Rationale rationale = new StringValue("hello Worl")
            .isCaseInsensitiveEqualTo("Hello World")
            .evaluate(defaults())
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
            rationale.hint().map(Description::toString).orElse(null)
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

    // -------------------------------------------------------------------------
    // isEqualTo
    // -------------------------------------------------------------------------

    @Test
    void givenDifferentString_whenIsEqualTo_thenDifferenceShown() {

        final Rationale rationale = new StringValue("Hello, wrld!")
            .isEqualTo("Hello, world!")
            .evaluate(defaults())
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
            .expected("1")
            .actual("1")
            .hint("Subject is not equal to expected (using equals)")
            .run();
    }

    // -------------------------------------------------------------------------
    // hasAtIndex
    // -------------------------------------------------------------------------

    private static Stream<Arguments> hasAtIndexCharacterCases() {
        return Stream.of(
                arguments('c', 0, fails("abc", "a", NOT_AT_INDEX_0)),
                arguments('c', 0, passes("cba", "c", "Desired element found at index 0")),
                arguments('z', 0, fails("cba", "c", NOT_AT_INDEX_0)),
                arguments('c', 0, passes("cabc", "c", "Desired element found at index 0")),
                arguments('c', 3, fails("cba", "Index 3 is out of bounds", "Index 3 is out of bounds")),
                arguments('c', -1, fails("cba", "Index -1 is out of bounds", "Index -1 is out of bounds"))
        );
    }

    @ParameterizedTest(name = "{0}, {1}, {2}")
    @MethodSource("hasAtIndexCharacterCases")
    void givenCharacter_whenHasAtIndex_thenOutcomeIsCorrect(
            final char desired,
            final int index,
            final Case<String> testCase
    ) {

        newTestCase(testCase)
                .expression(value -> value.hasAtIndex(desired, index))
                .name("hasAtIndex[" + desired + ", " + index + "]")
                .expected(String.valueOf(desired))
                .run();
    }

    private static Stream<Arguments> hasAtIndexStringCases() {
        return Stream.of(
                arguments("c", 0, fails("abc", "a", NOT_AT_INDEX_0)),
                arguments("c", 0, passes("cba", "c", "Desired element found at index 0")),
                arguments("z", 0, fails("cba", "c", NOT_AT_INDEX_0)),
                arguments("c", 0, passes("cabc", "c", "Desired element found at index 0")),
                arguments("c", 3, fails("cba", "Index 3 is out of bounds", "Index 3 is out of bounds")),
                arguments("bc", 1, passes("abc", "bc", "Desired element found at index 1")),
                arguments("bc", 4, passes("abcabc", "bc", "Desired element found at index 4")),
                arguments("c", -1, fails("cba", "Index -1 is out of bounds", "Index -1 is out of bounds")),
                arguments("", 3, passes("abc", "", "Desired element found at index 3")),
                arguments("", 4, fails("abc", "Index 4 is out of bounds", "Index 4 is out of bounds")),
                arguments("c", 3, fails("abc", "Index 3 is out of bounds", "Index 3 is out of bounds")),
                arguments(
                        "cd",
                        2,
                        fails("abc", "c", "Index 2 is within bounds, but the desired element was not found there")
                )
        );
    }

    @ParameterizedTest(name = "{0}, {1}, {2}")
    @MethodSource("hasAtIndexStringCases")
    void givenString_whenHasAtIndex_thenOutcomeIsCorrect(
            final String desired,
            final int index,
            final Case<String> testCase
    ) {

        newTestCase(testCase)
                .expression(value -> value.hasAtIndex(desired, index))
                .name("hasAtIndex[" + desired + ", " + index + "]")
                .expected(desired)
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

    @Test
    void givenStringBuilder_whenHasAtIndex_thenTrue() {
        newTestCase()
            .subject("abc")
            .expression(value -> value.hasAtIndex(new StringBuilder("b"), 1))
            .result(true)
            .name("hasAtIndex[b, 1]")
            .expected("b")
            .actual("b")
            .hint("Desired element found at index 1")
            .run();
    }

    // -------------------------------------------------------------------------
    // doesNotHaveAtIndex
    // -------------------------------------------------------------------------

    private static Stream<Arguments> doesNotHaveAtIndexCharacterCases() {
        return Stream.of(
                arguments('c', 0, passes("abc", "a", NOT_AT_INDEX_0)),
                arguments('c', 0, fails("cba", "c", "Desired element found at index 0")),
                arguments('z', 0, passes("cba", "c", NOT_AT_INDEX_0)),
                arguments('c', 2, fails("cbc", "c", "Desired element found at index 2")),
                arguments('c', 3, passes("cba", "Index 3 is out of bounds", "Index 3 is out of bounds"))
        );
    }

    @ParameterizedTest(name = "{0}, {1}, {2}")
    @MethodSource("doesNotHaveAtIndexCharacterCases")
    void givenCharacter_whenDoesNotHaveAtIndex_thenOutcomeIsCorrect(
            final char desired,
            final int index,
            final Case<String> testCase
    ) {

        newTestCase(testCase)
                .expression(value -> value.doesNotHaveAtIndex(desired, index))
                .name("doesNotHaveAtIndex[" + desired + ", " + index + "]")
                .expected("not[" + desired + "]")
                .run();
    }

    private static Stream<Arguments> doesNotHaveAtIndexStringCases() {
        return Stream.of(
                arguments("c", 0, passes("abc", "a", NOT_AT_INDEX_0)),
                arguments("c", 0, fails("cba", "c", "Desired element found at index 0")),
                arguments("z", 0, passes("cba", "c", NOT_AT_INDEX_0)),
                arguments("c", 2, fails("cbc", "c", "Desired element found at index 2")),
                arguments("bc", 1, fails("abc", "bc", "Desired element found at index 1"))
        );
    }

    @ParameterizedTest(name = "{0}, {1}, {2}")
    @MethodSource("doesNotHaveAtIndexStringCases")
    void givenString_whenDoesNotHaveAtIndex_thenOutcomeIsCorrect(
            final String desired,
            final int index,
            final Case<String> testCase
    ) {

        newTestCase(testCase)
                .expression(value -> value.doesNotHaveAtIndex(desired, index))
                .name("doesNotHaveAtIndex[" + desired + ", " + index + "]")
                .expected("not[" + desired + "]")
                .run();
    }

    // -------------------------------------------------------------------------
    // lastIndexOfIs
    // -------------------------------------------------------------------------

    @Test
    void givenLastOccurrenceAtIndex_whenLastIndexOfIsCharacter_thenTrue() {
        newTestCase()
            .subject("cabc")
            .expression(value -> value.lastIndexOfIs((Character) 'c', 3))
            .result(true)
            .name("lastIndexOfIs[c, 3]")
            .expected("3")
            .actual("3")
            .hint("Desired element last found at index 3")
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
            .hint("Desired element not found in subject")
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
            .hint("Desired element last found at index 4")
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
            .hint("Desired element last found at index 4")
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
            .hint("Desired element not found in subject")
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
            .hint("Desired element last found at index 3")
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
            .hint("Desired element not found in subject")
            .run();
    }

    // -------------------------------------------------------------------------
    // lastIndexOfIsNot
    // -------------------------------------------------------------------------

    @Test
    void givenLastOccurrenceElsewhere_whenLastIndexOfIsNotCharacter_thenTrue() {
        newTestCase()
            .subject("cabc")
            .expression(value -> value.lastIndexOfIsNot((Character) 'c', 0))
            .result(true)
            .name("lastIndexOfIsNot[c, 0]")
            .expected("not[0]")
            .actual("3")
            .hint("Desired element last found at index 3")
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
            .hint("Desired element last found at index 3")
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
            .hint("Desired element last found at index 4")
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
            .hint("Desired element last found at index 4")
            .run();
    }

    // -------------------------------------------------------------------------
    // includesAllOf
    // -------------------------------------------------------------------------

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

    // -------------------------------------------------------------------------
    // includesAnyOf
    // -------------------------------------------------------------------------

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

    // -------------------------------------------------------------------------
    // includesOnce
    // -------------------------------------------------------------------------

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

    // -------------------------------------------------------------------------
    // is
    // -------------------------------------------------------------------------

    @Test
    void givenConditionOfSupertype_whenIs_thenConditionChecked() {

        final Condition<Object> notNull = Conditions.of("isNotNull", o -> o != null);
        final Condition<CharSequence> notEmpty = Conditions.of("isNotEmpty", s -> !s.isEmpty());

        assertTrue(new StringValue("Frodo").is(notNull).is(notEmpty).evaluate(defaults()).isTrue());
        assertTrue(new StringValue("").is(notNull).is(notEmpty).evaluate(defaults()).isFalse());
    }

    // -------------------------------------------------------------------------
    // Several checks
    // -------------------------------------------------------------------------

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
            value -> value.allSatisfy(c -> true),
            value -> value.anySatisfies(c -> true),
            value -> value.noneSatisfies(c -> false)
        );

        for (final Function<StringValue, StringValue> check : checks) {

            final Evaluation evaluation = check.apply(new StringValue(null)).evaluate(defaults()).evaluated().get(0);

            assertFalse(evaluation.isTrue(), evaluation.name().toString());
            assertEquals("(null)", evaluation.rationale().actual().toString(), evaluation.name().toString());
            assertFalse(evaluation.rationale().hint().isPresent(), evaluation.name().toString());
        }
    }

    // -------------------------------------------------------------------------
    // allSatisfy
    // -------------------------------------------------------------------------

    @Test
    void givenAllCharactersSatisfy_whenAllSatisfy_thenTrue() {
        newTestCase()
            .subject("123")
            .expression(value -> value.allSatisfy(Character::isDigit))
            .result(true)
            .name("allSatisfy")
            .expected("All elements satisfy condition")
            .actual("All elements satisfy condition")
            .hint("All elements satisfy condition")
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
    void givenManyCharactersDoNotSatisfy_whenAllSatisfy_thenSearchStopsEarly() {

        final AtomicInteger tests = new AtomicInteger();

        newTestCase()
            .subject("a".repeat(100))
            .expression(value -> value.allSatisfy(c -> tests.incrementAndGet() < 0))
            .result(false)
            .name("allSatisfy")
            .expected("All elements satisfy condition")
            .actual("At least one element does not satisfy condition")
            .hint("The first element that does not satisfy condition: a")
            .run();

        // The search stops at the first element that does not satisfy the
        // condition
        assertEquals(1, tests.get());
    }

    // -------------------------------------------------------------------------
    // anySatisfies
    // -------------------------------------------------------------------------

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

    // -------------------------------------------------------------------------
    // noneSatisfies
    // -------------------------------------------------------------------------

    @Test
    void givenNoCharacterSatisfies_whenNoneSatisfies_thenTrue() {
        newTestCase()
            .subject("abc")
            .expression(value -> value.noneSatisfies(Character::isWhitespace))
            .result(true)
            .name("noneSatisfies")
            .expected("No elements satisfy condition")
            .actual("No elements satisfy condition")
            .hint("No elements satisfy condition")
            .run();
    }

    // -------------------------------------------------------------------------
    // isLessThan
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> isLessThanCases() {
        return Stream.of(
                passes("Frodo", "Frodo"),
                fails("Merry", "Merry"),
                fails("Pippin", "Pippin"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isLessThanCases")
    void whenIsLessThan_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isLessThan("Merry"))
                .name("isLessThan[Merry]")
                .expected("< Merry")
                .run();
    }

    // -------------------------------------------------------------------------
    // isLessThanOrEqualTo
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> isLessThanOrEqualToCases() {
        return Stream.of(
                passes("Frodo", "Frodo"),
                passes("Merry", "Merry"),
                fails("Pippin", "Pippin"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isLessThanOrEqualToCases")
    void whenIsLessThanOrEqualTo_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isLessThanOrEqualTo("Merry"))
                .name("isLessThanOrEqualTo[Merry]")
                .expected("<= Merry")
                .run();
    }

    // -------------------------------------------------------------------------
    // isGreaterThan
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> isGreaterThanCases() {
        return Stream.of(
                fails("Frodo", "Frodo"),
                fails("Merry", "Merry"),
                passes("Pippin", "Pippin"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isGreaterThanCases")
    void whenIsGreaterThan_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isGreaterThan("Merry"))
                .name("isGreaterThan[Merry]")
                .expected("> Merry")
                .run();
    }

    // -------------------------------------------------------------------------
    // isGreaterThanOrEqualTo
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> isGreaterThanOrEqualToCases() {
        return Stream.of(
                fails("Frodo", "Frodo"),
                passes("Merry", "Merry"),
                passes("Pippin", "Pippin"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isGreaterThanOrEqualToCases")
    void whenIsGreaterThanOrEqualTo_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isGreaterThanOrEqualTo("Merry"))
                .name("isGreaterThanOrEqualTo[Merry]")
                .expected(">= Merry")
                .run();
    }

    // -------------------------------------------------------------------------
    // isBetween
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> isBetweenCases() {

        final String within = " is between the lower bound of Frodo and the upper bound of Pippin";

        return Stream.of(
                fails("Aragorn", "Aragorn", "Aragorn is less than the lower bound of Frodo"),
                passes("Frodo", "Frodo", "Frodo" + within),
                passes("Merry", "Merry", "Merry" + within),
                passes("Pippin", "Pippin", "Pippin" + within),
                fails("Sam", "Sam", "Sam is greater than the upper bound of Pippin"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isBetweenCases")
    void whenIsBetween_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isBetween("Frodo", "Pippin"))
                .name("isBetween[Frodo, Pippin]")
                .expected("Frodo to Pippin")
                .run();
    }

    // -------------------------------------------------------------------------
    // isNotBetween
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> isNotBetweenCases() {

        final String within = " is between the lower bound of Frodo and the upper bound of Pippin";

        return Stream.of(
                passes("Aragorn", "Aragorn", "Aragorn is less than the lower bound of Frodo"),
                fails("Frodo", "Frodo", "Frodo" + within),
                fails("Merry", "Merry", "Merry" + within),
                fails("Pippin", "Pippin", "Pippin" + within),
                passes("Sam", "Sam", "Sam is greater than the upper bound of Pippin"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isNotBetweenCases")
    void whenIsNotBetween_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isNotBetween("Frodo", "Pippin"))
                .name("isNotBetween[Frodo, Pippin]")
                .expected("not[Frodo to Pippin]")
                .run();
    }

    // -------------------------------------------------------------------------
    // isNotCaseInsensitiveEqualTo
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> isNotCaseInsensitiveEqualToCases() {
        return Stream.of(
                fails("FRODO", "FRODO", "Subject is equal to expected, ignoring case"),
                fails("Frodo", "Frodo", "Subject is equal to expected, ignoring case"),
                passes("Sam", "Sam", "Subject is not equal to expected, ignoring case (first difference at index 0)"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isNotCaseInsensitiveEqualToCases")
    void whenIsNotCaseInsensitiveEqualTo_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isNotCaseInsensitiveEqualTo("frodo"))
                .name("isNotCaseInsensitiveEqualTo[frodo]")
                .expected("anything except frodo, ignoring case")
                .run();
    }

    @Test
    void givenNullArgument_whenIsNotCaseInsensitiveEqualTo_thenTrue() {
        newTestCase()
                .subject("Frodo")
                .expression(value -> value.isNotCaseInsensitiveEqualTo(null))
                .result(true)
                .name("isNotCaseInsensitiveEqualTo[(null)]")
                .expected("not (null), ignoring case")
                .actual("Frodo")
                .hint("Subject is not equal to expected, ignoring case")
                .run();
    }

    // -------------------------------------------------------------------------
    // doesNotIncludeExactly
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> doesNotIncludeExactlyCases() {
        return Stream.of(
                fails("abab", "found 'ab' 2 times"),
                passes("ab", "found 'ab' 1 time"),
                passes("", "found 'ab' 0 times"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("doesNotIncludeExactlyCases")
    void whenDoesNotIncludeExactly_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.doesNotIncludeExactly("ab", 2))
                .name("doesNotIncludeExactly[ab, 2]")
                .expected("not[found 'ab' 2 times]")
                .run();
    }

    // -------------------------------------------------------------------------
    // doesNotIncludeOnce
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> doesNotIncludeOnceCases() {
        return Stream.of(
                passes("abab", "found 'ab' 2 times"),
                fails("ab", "found 'ab' 1 time"),
                passes("", "found 'ab' 0 times"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("doesNotIncludeOnceCases")
    void whenDoesNotIncludeOnce_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.doesNotIncludeOnce("ab"))
                .name("doesNotIncludeExactly[ab, 1]")
                .expected("not[found 'ab' 1 time]")
                .run();
    }
}
