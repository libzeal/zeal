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
import java.util.regex.Pattern;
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
            .expression(value -> value.matches((String) null))
            .result(false)
            .name("matches[(null)]")
            .expected("(always fails)")
            .actual("ab")
            .hint("Cannot match using a (null) regular expression")
            .run();
    }

    private static Stream<Case<String>> matchesPatternCases() {
        return Stream.of(
                passes("RING", "RING", "Subject matches 'r.*g'"),
                fails("RINGS", "RINGS", "Subject does not match 'r.*g' (the regex must match the entire string)"),
                fails("", "", "Subject does not match 'r.*g' (the regex must match the entire string)"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("matchesPatternCases")
    void whenMatchesPattern_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.matches(Pattern.compile("r.*g", Pattern.CASE_INSENSITIVE)))
                .name("matches[r.*g]")
                .expected("matches[r.*g]")
                .run();
    }

    @Test
    void givenNullPattern_whenMatches_thenFalse() {
        newTestCase()
                .subject("ring")
                .expression(value -> value.matches((Pattern) null))
                .result(false)
                .name("matches[(null)]")
                .expected("(always fails)")
                .actual("ring")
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
            .expression(value -> value.doesNotMatch((String) null))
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

    private static Stream<Case<String>> doesNotMatchPatternCases() {
        return Stream.of(
                fails("RING", "RING", "Subject matches 'r.*g'"),
                passes("RINGS", "RINGS", "Subject does not match 'r.*g' (the regex must match the entire string)"),
                passes("", "", "Subject does not match 'r.*g' (the regex must match the entire string)"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("doesNotMatchPatternCases")
    void whenDoesNotMatchPattern_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.doesNotMatch(Pattern.compile("r.*g", Pattern.CASE_INSENSITIVE)))
                .name("doesNotMatch[r.*g]")
                .expected("not[matches[r.*g]]")
                .run();
    }

    @Test
    void givenNullPattern_whenDoesNotMatch_thenFalse() {
        newTestCase()
                .subject("ring")
                .expression(value -> value.doesNotMatch((Pattern) null))
                .result(false)
                .name("doesNotMatch[(null)]")
                .expected("(always fails)")
                .actual("ring")
                .hint("Cannot match using a (null) regular expression")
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

    // -------------------------------------------------------------------------
    // isUpperCase
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> isUpperCaseCases() {
        return Stream.of(
                passes("RING", "RING", "Every letter that has a case is upper case"),
                passes("RING-1", "RING-1", "Every letter that has a case is upper case"),
                passes("ÉOWYN", "ÉOWYN", "Every letter that has a case is upper case"),
                fails("RiNG", "RiNG", "'i' at index 1 is not upper case"),
                fails("", "", "Subject has no upper case letters"),
                fails("123", "123", "Subject has no upper case letters"),
                fails("Rǅ", "Rǅ", "'ǅ' at index 1 is not upper case"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isUpperCaseCases")
    void whenIsUpperCase_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isUpperCase())
                .name("isUpperCase")
                .expected("upper case")
                .run();
    }

    // -------------------------------------------------------------------------
    // isNotUpperCase
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> isNotUpperCaseCases() {
        return Stream.of(
                fails("RING", "RING", "Every letter that has a case is upper case"),
                fails("RING-1", "RING-1", "Every letter that has a case is upper case"),
                fails("ÉOWYN", "ÉOWYN", "Every letter that has a case is upper case"),
                passes("RiNG", "RiNG", "'i' at index 1 is not upper case"),
                passes("", "", "Subject has no upper case letters"),
                passes("123", "123", "Subject has no upper case letters"),
                passes("Rǅ", "Rǅ", "'ǅ' at index 1 is not upper case"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isNotUpperCaseCases")
    void whenIsNotUpperCase_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isNotUpperCase())
                .name("isNotUpperCase")
                .expected("not upper case")
                .run();
    }

    // -------------------------------------------------------------------------
    // isLowerCase
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> isLowerCaseCases() {
        return Stream.of(
                passes("ring", "ring", "Every letter that has a case is lower case"),
                passes("ring-1", "ring-1", "Every letter that has a case is lower case"),
                fails("riNg", "riNg", "'N' at index 2 is not lower case"),
                fails("", "", "Subject has no lower case letters"),
                fails("123", "123", "Subject has no lower case letters"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isLowerCaseCases")
    void whenIsLowerCase_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isLowerCase())
                .name("isLowerCase")
                .expected("lower case")
                .run();
    }

    // -------------------------------------------------------------------------
    // isNotLowerCase
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> isNotLowerCaseCases() {
        return Stream.of(
                fails("ring", "ring", "Every letter that has a case is lower case"),
                fails("ring-1", "ring-1", "Every letter that has a case is lower case"),
                passes("riNg", "riNg", "'N' at index 2 is not lower case"),
                passes("", "", "Subject has no lower case letters"),
                passes("123", "123", "Subject has no lower case letters"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isNotLowerCaseCases")
    void whenIsNotLowerCase_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isNotLowerCase())
                .name("isNotLowerCase")
                .expected("not lower case")
                .run();
    }

    // -------------------------------------------------------------------------
    // isAscii
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> isAsciiCases() {
        return Stream.of(
                passes("ring 1!", "ring 1!", "Every character is an ASCII character"),
                passes("", "", "Every character is an ASCII character"),
                fails("Éowyn", "Éowyn", "'É' at index 0 is not an ASCII character"),
                fails("a💍", "a💍", "'💍' at index 1 is not an ASCII character"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isAsciiCases")
    void whenIsAscii_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isAscii())
                .name("isAscii")
                .expected("ASCII")
                .run();
    }

    // -------------------------------------------------------------------------
    // isNotAscii
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> isNotAsciiCases() {
        return Stream.of(
                fails("ring 1!", "ring 1!", "Every character is an ASCII character"),
                fails("", "", "Every character is an ASCII character"),
                passes("Éowyn", "Éowyn", "'É' at index 0 is not an ASCII character"),
                passes("a💍", "a💍", "'💍' at index 1 is not an ASCII character"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isNotAsciiCases")
    void whenIsNotAscii_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isNotAscii())
                .name("isNotAscii")
                .expected("not ASCII")
                .run();
    }

    // -------------------------------------------------------------------------
    // isHexadecimal
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> isHexadecimalCases() {
        return Stream.of(
                passes("00fFaA9", "00fFaA9", "Every character is a hexadecimal digit"),
                fails("0x1F", "0x1F", "'x' at index 1 is not a hexadecimal digit"),
                fails("", "", "Subject is empty"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isHexadecimalCases")
    void whenIsHexadecimal_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isHexadecimal())
                .name("isHexadecimal")
                .expected("hexadecimal")
                .run();
    }

    // -------------------------------------------------------------------------
    // isNotHexadecimal
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> isNotHexadecimalCases() {
        return Stream.of(
                fails("00fFaA9", "00fFaA9", "Every character is a hexadecimal digit"),
                passes("0x1F", "0x1F", "'x' at index 1 is not a hexadecimal digit"),
                passes("", "", "Subject is empty"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isNotHexadecimalCases")
    void whenIsNotHexadecimal_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isNotHexadecimal())
                .name("isNotHexadecimal")
                .expected("not hexadecimal")
                .run();
    }

    // -------------------------------------------------------------------------
    // isOctal
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> isOctalCases() {
        return Stream.of(
                passes("0755", "0755", "Every character is an octal digit"),
                passes("07", "07", "Every character is an octal digit"),
                passes("0", "0", "Every character is an octal digit"),
                fails("0o7", "0o7", "'o' at index 1 is not an octal digit"),
                fails("78", "78", "'8' at index 1 is not an octal digit"),
                fails("-7", "-7", "'-' at index 0 is not an octal digit"),
                fails("7_7", "7_7", "'_' at index 1 is not an octal digit"),
                fails("", "", "Subject is empty"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isOctalCases")
    void whenIsOctal_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isOctal())
                .name("isOctal")
                .expected("octal")
                .run();
    }

    // -------------------------------------------------------------------------
    // isNotOctal
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> isNotOctalCases() {
        return Stream.of(
                fails("0755", "0755", "Every character is an octal digit"),
                fails("07", "07", "Every character is an octal digit"),
                fails("0", "0", "Every character is an octal digit"),
                passes("0o7", "0o7", "'o' at index 1 is not an octal digit"),
                passes("78", "78", "'8' at index 1 is not an octal digit"),
                passes("-7", "-7", "'-' at index 0 is not an octal digit"),
                passes("7_7", "7_7", "'_' at index 1 is not an octal digit"),
                passes("", "", "Subject is empty"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isNotOctalCases")
    void whenIsNotOctal_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isNotOctal())
                .name("isNotOctal")
                .expected("not octal")
                .run();
    }

    // -------------------------------------------------------------------------
    // isBinary
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> isBinaryCases() {
        return Stream.of(
                passes("101", "101", "Every character is a binary digit"),
                passes("0", "0", "Every character is a binary digit"),
                fails("0b1", "0b1", "'b' at index 1 is not a binary digit"),
                fails("102", "102", "'2' at index 2 is not a binary digit"),
                fails("-1", "-1", "'-' at index 0 is not a binary digit"),
                fails("1_1", "1_1", "'_' at index 1 is not a binary digit"),
                fails("", "", "Subject is empty"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isBinaryCases")
    void whenIsBinary_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isBinary())
                .name("isBinary")
                .expected("binary")
                .run();
    }

    // -------------------------------------------------------------------------
    // isNotBinary
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> isNotBinaryCases() {
        return Stream.of(
                fails("101", "101", "Every character is a binary digit"),
                fails("0", "0", "Every character is a binary digit"),
                passes("0b1", "0b1", "'b' at index 1 is not a binary digit"),
                passes("102", "102", "'2' at index 2 is not a binary digit"),
                passes("-1", "-1", "'-' at index 0 is not a binary digit"),
                passes("1_1", "1_1", "'_' at index 1 is not a binary digit"),
                passes("", "", "Subject is empty"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isNotBinaryCases")
    void whenIsNotBinary_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isNotBinary())
                .name("isNotBinary")
                .expected("not binary")
                .run();
    }

    // -------------------------------------------------------------------------
    // isPrefixedHexadecimal
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> isPrefixedHexadecimalCases() {
        return Stream.of(
                passes("0x1F", "0x1F", "Every character after the prefix is a hexadecimal digit"),
                passes("0X1f", "0X1f", "Every character after the prefix is a hexadecimal digit"),
                passes("0x0", "0x0", "Every character after the prefix is a hexadecimal digit"),
                fails("1F", "1F", "Subject does not start with the prefix 0x"),
                fails("-0x1F", "-0x1F", "Subject does not start with the prefix 0x"),
                fails("0x", "0x", "Subject has no digits after the prefix 0x"),
                fails("0xG", "0xG", "'G' at index 2 is not a hexadecimal digit"),
                fails("0xF_F", "0xF_F", "'_' at index 3 is not a hexadecimal digit"),
                fails("0x1FL", "0x1FL", "'L' at index 4 is not a hexadecimal digit"),
                fails("", "", "Subject is empty"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isPrefixedHexadecimalCases")
    void whenIsPrefixedHexadecimal_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isPrefixedHexadecimal())
                .name("isPrefixedHexadecimal")
                .expected("hexadecimal with the prefix 0x")
                .run();
    }

    // -------------------------------------------------------------------------
    // isNotPrefixedHexadecimal
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> isNotPrefixedHexadecimalCases() {
        return Stream.of(
                fails("0x1F", "0x1F", "Every character after the prefix is a hexadecimal digit"),
                fails("0X1f", "0X1f", "Every character after the prefix is a hexadecimal digit"),
                fails("0x0", "0x0", "Every character after the prefix is a hexadecimal digit"),
                passes("1F", "1F", "Subject does not start with the prefix 0x"),
                passes("-0x1F", "-0x1F", "Subject does not start with the prefix 0x"),
                passes("0x", "0x", "Subject has no digits after the prefix 0x"),
                passes("0xG", "0xG", "'G' at index 2 is not a hexadecimal digit"),
                passes("0xF_F", "0xF_F", "'_' at index 3 is not a hexadecimal digit"),
                passes("0x1FL", "0x1FL", "'L' at index 4 is not a hexadecimal digit"),
                passes("", "", "Subject is empty"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isNotPrefixedHexadecimalCases")
    void whenIsNotPrefixedHexadecimal_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isNotPrefixedHexadecimal())
                .name("isNotPrefixedHexadecimal")
                .expected("not hexadecimal with the prefix 0x")
                .run();
    }

    // -------------------------------------------------------------------------
    // isPrefixedOctal
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> isPrefixedOctalCases() {
        return Stream.of(
                passes("0755", "0755", "Every character after the prefix is an octal digit"),
                passes("00", "00", "Every character after the prefix is an octal digit"),
                fails("755", "755", "Subject does not start with the prefix 0"),
                fails("-07", "-07", "Subject does not start with the prefix 0"),
                fails("0", "0", "Subject has no digits after the prefix 0"),
                fails("0o7", "0o7", "'o' at index 1 is not an octal digit"),
                fails("089", "089", "'8' at index 1 is not an octal digit"),
                fails("07_7", "07_7", "'_' at index 2 is not an octal digit"),
                fails("07L", "07L", "'L' at index 2 is not an octal digit"),
                fails("", "", "Subject is empty"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isPrefixedOctalCases")
    void whenIsPrefixedOctal_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isPrefixedOctal())
                .name("isPrefixedOctal")
                .expected("octal with the prefix 0")
                .run();
    }

    // -------------------------------------------------------------------------
    // isNotPrefixedOctal
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> isNotPrefixedOctalCases() {
        return Stream.of(
                fails("0755", "0755", "Every character after the prefix is an octal digit"),
                fails("00", "00", "Every character after the prefix is an octal digit"),
                passes("755", "755", "Subject does not start with the prefix 0"),
                passes("-07", "-07", "Subject does not start with the prefix 0"),
                passes("0", "0", "Subject has no digits after the prefix 0"),
                passes("0o7", "0o7", "'o' at index 1 is not an octal digit"),
                passes("089", "089", "'8' at index 1 is not an octal digit"),
                passes("07_7", "07_7", "'_' at index 2 is not an octal digit"),
                passes("07L", "07L", "'L' at index 2 is not an octal digit"),
                passes("", "", "Subject is empty"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isNotPrefixedOctalCases")
    void whenIsNotPrefixedOctal_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isNotPrefixedOctal())
                .name("isNotPrefixedOctal")
                .expected("not octal with the prefix 0")
                .run();
    }

    // -------------------------------------------------------------------------
    // isPrefixedBinary
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> isPrefixedBinaryCases() {
        return Stream.of(
                passes("0b101", "0b101", "Every character after the prefix is a binary digit"),
                passes("0B1", "0B1", "Every character after the prefix is a binary digit"),
                fails("101", "101", "Subject does not start with the prefix 0b"),
                fails("-0b1", "-0b1", "Subject does not start with the prefix 0b"),
                fails("0b", "0b", "Subject has no digits after the prefix 0b"),
                fails("0b2", "0b2", "'2' at index 2 is not a binary digit"),
                fails("0b1_1", "0b1_1", "'_' at index 3 is not a binary digit"),
                fails("0b1L", "0b1L", "'L' at index 3 is not a binary digit"),
                fails("", "", "Subject is empty"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isPrefixedBinaryCases")
    void whenIsPrefixedBinary_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isPrefixedBinary())
                .name("isPrefixedBinary")
                .expected("binary with the prefix 0b")
                .run();
    }

    // -------------------------------------------------------------------------
    // isNotPrefixedBinary
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> isNotPrefixedBinaryCases() {
        return Stream.of(
                fails("0b101", "0b101", "Every character after the prefix is a binary digit"),
                fails("0B1", "0B1", "Every character after the prefix is a binary digit"),
                passes("101", "101", "Subject does not start with the prefix 0b"),
                passes("-0b1", "-0b1", "Subject does not start with the prefix 0b"),
                passes("0b", "0b", "Subject has no digits after the prefix 0b"),
                passes("0b2", "0b2", "'2' at index 2 is not a binary digit"),
                passes("0b1_1", "0b1_1", "'_' at index 3 is not a binary digit"),
                passes("0b1L", "0b1L", "'L' at index 3 is not a binary digit"),
                passes("", "", "Subject is empty"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isNotPrefixedBinaryCases")
    void whenIsNotPrefixedBinary_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isNotPrefixedBinary())
                .name("isNotPrefixedBinary")
                .expected("not binary with the prefix 0b")
                .run();
    }

    // -------------------------------------------------------------------------
    // isHexadecimalLiteral
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> isHexadecimalLiteralCases() {
        return Stream.of(
                passes("0x1F", "0x1F", "Subject is a hexadecimal literal that fits in an int"),
                passes("0X1f", "0X1f", "Subject is a hexadecimal literal that fits in an int"),
                passes("0xFF__FF", "0xFF__FF", "Subject is a hexadecimal literal that fits in an int"),
                passes("0xFFFFFFFF", "0xFFFFFFFF", "Subject is a hexadecimal literal that fits in an int"),
                passes("0x1FL", "0x1FL", "Subject is a hexadecimal literal that fits in a long"),
                passes("0x1FFFFFFFFl", "0x1FFFFFFFFl", "Subject is a hexadecimal literal that fits in a long"),
                fails("1F", "1F", "Subject does not start with the prefix 0x"),
                fails("-0x1F", "-0x1F", "Subject does not start with the prefix 0x"),
                fails("0x", "0x", "Subject has no digits after the prefix 0x"),
                fails("0xL", "0xL", "Subject has no digits after the prefix 0x"),
                fails("0xG", "0xG", "'G' at index 2 is not a hexadecimal digit"),
                fails("0x1.8p3", "0x1.8p3", "'.' at index 3 is not a hexadecimal digit"),
                fails("0x_F", "0x_F", "'_' at index 2 is not between two digits"),
                fails("0x1F_", "0x1F_", "'_' at index 4 is not between two digits"),
                fails("0x1F_L", "0x1F_L", "'_' at index 4 is not between two digits"),
                fails(
                        "0x1FFFFFFFF",
                        "0x1FFFFFFFF",
                        "Subject does not fit in an int (add an L to the end to make it a long)"
                ),
                fails("0x1FFFFFFFFFFFFFFFF", "0x1FFFFFFFFFFFFFFFF", "Subject does not fit in a long"),
                fails("0x1FFFFFFFFFFFFFFFFL", "0x1FFFFFFFFFFFFFFFFL", "Subject does not fit in a long"),
                fails("", "", "Subject is empty"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isHexadecimalLiteralCases")
    void whenIsHexadecimalLiteral_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isHexadecimalLiteral())
                .name("isHexadecimalLiteral")
                .expected("a hexadecimal literal")
                .run();
    }

    // -------------------------------------------------------------------------
    // isNotHexadecimalLiteral
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> isNotHexadecimalLiteralCases() {
        return Stream.of(
                fails("0x1F", "0x1F", "Subject is a hexadecimal literal that fits in an int"),
                fails("0X1f", "0X1f", "Subject is a hexadecimal literal that fits in an int"),
                fails("0xFF__FF", "0xFF__FF", "Subject is a hexadecimal literal that fits in an int"),
                fails("0xFFFFFFFF", "0xFFFFFFFF", "Subject is a hexadecimal literal that fits in an int"),
                fails("0x1FL", "0x1FL", "Subject is a hexadecimal literal that fits in a long"),
                fails("0x1FFFFFFFFl", "0x1FFFFFFFFl", "Subject is a hexadecimal literal that fits in a long"),
                passes("1F", "1F", "Subject does not start with the prefix 0x"),
                passes("-0x1F", "-0x1F", "Subject does not start with the prefix 0x"),
                passes("0x", "0x", "Subject has no digits after the prefix 0x"),
                passes("0xL", "0xL", "Subject has no digits after the prefix 0x"),
                passes("0xG", "0xG", "'G' at index 2 is not a hexadecimal digit"),
                passes("0x1.8p3", "0x1.8p3", "'.' at index 3 is not a hexadecimal digit"),
                passes("0x_F", "0x_F", "'_' at index 2 is not between two digits"),
                passes("0x1F_", "0x1F_", "'_' at index 4 is not between two digits"),
                passes("0x1F_L", "0x1F_L", "'_' at index 4 is not between two digits"),
                passes(
                        "0x1FFFFFFFF",
                        "0x1FFFFFFFF",
                        "Subject does not fit in an int (add an L to the end to make it a long)"
                ),
                passes("0x1FFFFFFFFFFFFFFFF", "0x1FFFFFFFFFFFFFFFF", "Subject does not fit in a long"),
                passes("0x1FFFFFFFFFFFFFFFFL", "0x1FFFFFFFFFFFFFFFFL", "Subject does not fit in a long"),
                passes("", "", "Subject is empty"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isNotHexadecimalLiteralCases")
    void whenIsNotHexadecimalLiteral_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isNotHexadecimalLiteral())
                .name("isNotHexadecimalLiteral")
                .expected("not a hexadecimal literal")
                .run();
    }

    // -------------------------------------------------------------------------
    // isOctalLiteral
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> isOctalLiteralCases() {
        return Stream.of(
                passes("0755", "0755", "Subject is an octal literal that fits in an int"),
                passes("07_55", "07_55", "Subject is an octal literal that fits in an int"),
                passes("0_755", "0_755", "Subject is an octal literal that fits in an int"),
                passes("037777777777", "037777777777", "Subject is an octal literal that fits in an int"),
                passes("0755L", "0755L", "Subject is an octal literal that fits in a long"),
                passes("040000000000L", "040000000000L", "Subject is an octal literal that fits in a long"),
                fails("755", "755", "Subject does not start with the prefix 0"),
                fails("0", "0", "Subject has no digits after the prefix 0"),
                fails("0L", "0L", "Subject has no digits after the prefix 0"),
                fails("0o7", "0o7", "'o' at index 1 is not an octal digit"),
                fails("0_", "0_", "'_' at index 1 is not between two digits"),
                fails("07_", "07_", "'_' at index 2 is not between two digits"),
                fails(
                        "040000000000",
                        "040000000000",
                        "Subject does not fit in an int (add an L to the end to make it a long)"
                ),
                fails("02000000000000000000000L", "02000000000000000000000L", "Subject does not fit in a long"),
                fails("", "", "Subject is empty"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isOctalLiteralCases")
    void whenIsOctalLiteral_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isOctalLiteral())
                .name("isOctalLiteral")
                .expected("an octal literal")
                .run();
    }

    // -------------------------------------------------------------------------
    // isNotOctalLiteral
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> isNotOctalLiteralCases() {
        return Stream.of(
                fails("0755", "0755", "Subject is an octal literal that fits in an int"),
                fails("07_55", "07_55", "Subject is an octal literal that fits in an int"),
                fails("0_755", "0_755", "Subject is an octal literal that fits in an int"),
                fails("037777777777", "037777777777", "Subject is an octal literal that fits in an int"),
                fails("0755L", "0755L", "Subject is an octal literal that fits in a long"),
                fails("040000000000L", "040000000000L", "Subject is an octal literal that fits in a long"),
                passes("755", "755", "Subject does not start with the prefix 0"),
                passes("0", "0", "Subject has no digits after the prefix 0"),
                passes("0L", "0L", "Subject has no digits after the prefix 0"),
                passes("0o7", "0o7", "'o' at index 1 is not an octal digit"),
                passes("0_", "0_", "'_' at index 1 is not between two digits"),
                passes("07_", "07_", "'_' at index 2 is not between two digits"),
                passes(
                        "040000000000",
                        "040000000000",
                        "Subject does not fit in an int (add an L to the end to make it a long)"
                ),
                passes("02000000000000000000000L", "02000000000000000000000L", "Subject does not fit in a long"),
                passes("", "", "Subject is empty"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isNotOctalLiteralCases")
    void whenIsNotOctalLiteral_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isNotOctalLiteral())
                .name("isNotOctalLiteral")
                .expected("not an octal literal")
                .run();
    }

    // -------------------------------------------------------------------------
    // isBinaryLiteral
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> isBinaryLiteralCases() {
        return Stream.of(
                passes("0b101", "0b101", "Subject is a binary literal that fits in an int"),
                passes("0B1", "0B1", "Subject is a binary literal that fits in an int"),
                passes("0b11_00", "0b11_00", "Subject is a binary literal that fits in an int"),
                passes("0b1L", "0b1L", "Subject is a binary literal that fits in a long"),
                fails("101", "101", "Subject does not start with the prefix 0b"),
                fails("0b", "0b", "Subject has no digits after the prefix 0b"),
                fails("0b2", "0b2", "'2' at index 2 is not a binary digit"),
                fails("0b_1", "0b_1", "'_' at index 2 is not between two digits"),
                fails("0b1_", "0b1_", "'_' at index 3 is not between two digits"),
                fails("", "", "Subject is empty"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isBinaryLiteralCases")
    void whenIsBinaryLiteral_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isBinaryLiteral())
                .name("isBinaryLiteral")
                .expected("a binary literal")
                .run();
    }

    // -------------------------------------------------------------------------
    // isNotBinaryLiteral
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> isNotBinaryLiteralCases() {
        return Stream.of(
                fails("0b101", "0b101", "Subject is a binary literal that fits in an int"),
                fails("0B1", "0B1", "Subject is a binary literal that fits in an int"),
                fails("0b11_00", "0b11_00", "Subject is a binary literal that fits in an int"),
                fails("0b1L", "0b1L", "Subject is a binary literal that fits in a long"),
                passes("101", "101", "Subject does not start with the prefix 0b"),
                passes("0b", "0b", "Subject has no digits after the prefix 0b"),
                passes("0b2", "0b2", "'2' at index 2 is not a binary digit"),
                passes("0b_1", "0b_1", "'_' at index 2 is not between two digits"),
                passes("0b1_", "0b1_", "'_' at index 3 is not between two digits"),
                passes("", "", "Subject is empty"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isNotBinaryLiteralCases")
    void whenIsNotBinaryLiteral_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isNotBinaryLiteral())
                .name("isNotBinaryLiteral")
                .expected("not a binary literal")
                .run();
    }

    // -------------------------------------------------------------------------
    // includesOnlyDigits
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> includesOnlyDigitsCases() {
        return Stream.of(
                passes("1937", "1937", "Every character is a digit"),
                fails("19.37", "19.37", "'.' at index 2 is not a digit"),
                fails("-1", "-1", "'-' at index 0 is not a digit"),
                fails("", "", "Subject is empty"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("includesOnlyDigitsCases")
    void whenIncludesOnlyDigits_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.includesOnlyDigits())
                .name("includesOnlyDigits")
                .expected("only digits")
                .run();
    }

    // -------------------------------------------------------------------------
    // doesNotIncludeOnlyDigits
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> doesNotIncludeOnlyDigitsCases() {
        return Stream.of(
                fails("1937", "1937", "Every character is a digit"),
                passes("19.37", "19.37", "'.' at index 2 is not a digit"),
                passes("-1", "-1", "'-' at index 0 is not a digit"),
                passes("", "", "Subject is empty"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("doesNotIncludeOnlyDigitsCases")
    void whenDoesNotIncludeOnlyDigits_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.doesNotIncludeOnlyDigits())
                .name("doesNotIncludeOnlyDigits")
                .expected("not only digits")
                .run();
    }

    // -------------------------------------------------------------------------
    // includesOnlyLetters
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> includesOnlyLettersCases() {
        return Stream.of(
                passes("Éowyn", "Éowyn", "Every character is a letter"),
                passes("𐐀", "𐐀", "Every character is a letter"),
                fails("Bag End", "Bag End", "' ' at index 3 is not a letter"),
                fails("", "", "Subject is empty"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("includesOnlyLettersCases")
    void whenIncludesOnlyLetters_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.includesOnlyLetters())
                .name("includesOnlyLetters")
                .expected("only letters")
                .run();
    }

    // -------------------------------------------------------------------------
    // doesNotIncludeOnlyLetters
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> doesNotIncludeOnlyLettersCases() {
        return Stream.of(
                fails("Éowyn", "Éowyn", "Every character is a letter"),
                fails("𐐀", "𐐀", "Every character is a letter"),
                passes("Bag End", "Bag End", "' ' at index 3 is not a letter"),
                passes("", "", "Subject is empty"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("doesNotIncludeOnlyLettersCases")
    void whenDoesNotIncludeOnlyLetters_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.doesNotIncludeOnlyLetters())
                .name("doesNotIncludeOnlyLetters")
                .expected("not only letters")
                .run();
    }

    // -------------------------------------------------------------------------
    // includesOnlyLettersOrDigits
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> includesOnlyLettersOrDigitsCases() {
        return Stream.of(
                passes("ring1", "ring1", "Every character is a letter or digit"),
                fails("ring-1", "ring-1", "'-' at index 4 is not a letter or digit"),
                fails("", "", "Subject is empty"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("includesOnlyLettersOrDigitsCases")
    void whenIncludesOnlyLettersOrDigits_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.includesOnlyLettersOrDigits())
                .name("includesOnlyLettersOrDigits")
                .expected("only letters or digits")
                .run();
    }

    // -------------------------------------------------------------------------
    // doesNotIncludeOnlyLettersOrDigits
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> doesNotIncludeOnlyLettersOrDigitsCases() {
        return Stream.of(
                fails("ring1", "ring1", "Every character is a letter or digit"),
                passes("ring-1", "ring-1", "'-' at index 4 is not a letter or digit"),
                passes("", "", "Subject is empty"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("doesNotIncludeOnlyLettersOrDigitsCases")
    void whenDoesNotIncludeOnlyLettersOrDigits_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.doesNotIncludeOnlyLettersOrDigits())
                .name("doesNotIncludeOnlyLettersOrDigits")
                .expected("not only letters or digits")
                .run();
    }

    // -------------------------------------------------------------------------
    // isSingleLine
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> isSingleLineCases() {
        return Stream.of(
                passes("One ring", "One ring", "Subject has no line breaks"),
                passes("", "", "Subject has no line breaks"),
                fails("One\nring", "One\nring", "Line break found at index 3"),
                fails("One\r\nring", "One\r\nring", "Line break found at index 3"),
                fails("ring\n", "ring\n", "Line break found at index 4"),
                fails("\r", "\r", "Line break found at index 0"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isSingleLineCases")
    void whenIsSingleLine_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isSingleLine())
                .name("isSingleLine")
                .expected("no line breaks")
                .run();
    }

    // -------------------------------------------------------------------------
    // isNotSingleLine
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> isNotSingleLineCases() {
        return Stream.of(
                fails("One ring", "One ring", "Subject has no line breaks"),
                fails("", "", "Subject has no line breaks"),
                passes("One\nring", "One\nring", "Line break found at index 3"),
                passes("One\r\nring", "One\r\nring", "Line break found at index 3"),
                passes("ring\n", "ring\n", "Line break found at index 4"),
                passes("\r", "\r", "Line break found at index 0"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("isNotSingleLineCases")
    void whenIsNotSingleLine_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.isNotSingleLine())
                .name("isNotSingleLine")
                .expected("at least one line break")
                .run();
    }

    // -------------------------------------------------------------------------
    // hasSurroundingWhitespace
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> hasSurroundingWhitespaceCases() {
        return Stream.of(
                passes(" ring", " ring", "Subject starts with whitespace"),
                passes("ring\n", "ring\n", "Subject ends with whitespace"),
                passes("\tring ", "\tring ", "Subject starts and ends with whitespace"),
                passes(" ", " ", "Subject starts and ends with whitespace"),
                fails("one ring", "one ring", "Subject does not start or end with whitespace"),
                fails("", "", "Subject does not start or end with whitespace"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("hasSurroundingWhitespaceCases")
    void whenHasSurroundingWhitespace_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.hasSurroundingWhitespace())
                .name("hasSurroundingWhitespace")
                .expected("surrounding whitespace")
                .run();
    }

    // -------------------------------------------------------------------------
    // doesNotHaveSurroundingWhitespace
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> doesNotHaveSurroundingWhitespaceCases() {
        return Stream.of(
                fails(" ring", " ring", "Subject starts with whitespace"),
                fails("ring\n", "ring\n", "Subject ends with whitespace"),
                fails("\tring ", "\tring ", "Subject starts and ends with whitespace"),
                fails(" ", " ", "Subject starts and ends with whitespace"),
                passes("one ring", "one ring", "Subject does not start or end with whitespace"),
                passes("", "", "Subject does not start or end with whitespace"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("doesNotHaveSurroundingWhitespaceCases")
    void whenDoesNotHaveSurroundingWhitespace_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.doesNotHaveSurroundingWhitespace())
                .name("doesNotHaveSurroundingWhitespace")
                .expected("no surrounding whitespace")
                .run();
    }

    // -------------------------------------------------------------------------
    // hasLineCountOf
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> hasLineCountOfCases() {
        return Stream.of(
                passes("a\nb", "line count = 2"),
                passes("a\r\nb\n", "line count = 2"),
                passes("\n\n", "line count = 2"),
                fails("a", "line count = 1"),
                fails("", "line count = 0"),
                fails("a\n", "line count = 1"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("hasLineCountOfCases")
    void whenHasLineCountOf_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.hasLineCountOf(2))
                .name("hasLineCountOf[2]")
                .expected("line count = 2")
                .run();
    }

    // -------------------------------------------------------------------------
    // doesNotHaveLineCountOf
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> doesNotHaveLineCountOfCases() {
        return Stream.of(
                fails("a\nb", "line count = 2"),
                fails("a\r\nb\n", "line count = 2"),
                fails("\n\n", "line count = 2"),
                passes("a", "line count = 1"),
                passes("", "line count = 0"),
                passes("a\n", "line count = 1"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("doesNotHaveLineCountOfCases")
    void whenDoesNotHaveLineCountOf_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.doesNotHaveLineCountOf(2))
                .name("doesNotHaveLineCountOf[2]")
                .expected("line count != 2")
                .run();
    }

    // -------------------------------------------------------------------------
    // includesMatchOf
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> includesMatchOfPatternCases() {
        return Stream.of(
                passes("one RiNGs", "one RiNGs", "'RiNG' at index 4 matches 'r.*g'"),
                fails("sword", "sword", "Nothing in subject matches 'r.*g'"),
                fails("", "", "Nothing in subject matches 'r.*g'"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("includesMatchOfPatternCases")
    void whenIncludesMatchOfPattern_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.includesMatchOf(Pattern.compile("r.*g", Pattern.CASE_INSENSITIVE)))
                .name("includesMatchOf[r.*g]")
                .expected("includesMatchOf[r.*g]")
                .run();
    }

    private static Stream<Case<String>> includesMatchOfCases() {
        return Stream.of(
                passes("one rings", "one rings", "'ring' at index 4 matches 'r.*g'"),
                fails("sword", "sword", "Nothing in subject matches 'r.*g'"),
                fails("", "", "Nothing in subject matches 'r.*g'"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("includesMatchOfCases")
    void whenIncludesMatchOf_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.includesMatchOf("r.*g"))
                .name("includesMatchOf[r.*g]")
                .expected("includesMatchOf[r.*g]")
                .run();
    }

    @Test
    void givenNullString_whenIncludesMatchOf_thenFalse() {
        newTestCase()
                .subject("ring")
                .expression(value -> value.includesMatchOf((String) null))
                .result(false)
                .name("includesMatchOf[(null)]")
                .expected("(always fails)")
                .actual("ring")
                .hint("Cannot match using a (null) regular expression")
                .run();
    }

    @Test
    void givenNullPattern_whenIncludesMatchOf_thenFalse() {
        newTestCase()
                .subject("ring")
                .expression(value -> value.includesMatchOf((Pattern) null))
                .result(false)
                .name("includesMatchOf[(null)]")
                .expected("(always fails)")
                .actual("ring")
                .hint("Cannot match using a (null) regular expression")
                .run();
    }

    // -------------------------------------------------------------------------
    // excludesMatchOf
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> excludesMatchOfPatternCases() {
        return Stream.of(
                fails("one RiNGs", "one RiNGs", "'RiNG' at index 4 matches 'r.*g'"),
                passes("sword", "sword", "Nothing in subject matches 'r.*g'"),
                passes("", "", "Nothing in subject matches 'r.*g'"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("excludesMatchOfPatternCases")
    void whenExcludesMatchOfPattern_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.excludesMatchOf(Pattern.compile("r.*g", Pattern.CASE_INSENSITIVE)))
                .name("excludesMatchOf[r.*g]")
                .expected("excludesMatchOf[r.*g]")
                .run();
    }

    private static Stream<Case<String>> excludesMatchOfCases() {
        return Stream.of(
                fails("one rings", "one rings", "'ring' at index 4 matches 'r.*g'"),
                passes("sword", "sword", "Nothing in subject matches 'r.*g'"),
                passes("", "", "Nothing in subject matches 'r.*g'"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("excludesMatchOfCases")
    void whenExcludesMatchOf_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.excludesMatchOf("r.*g"))
                .name("excludesMatchOf[r.*g]")
                .expected("excludesMatchOf[r.*g]")
                .run();
    }

    @Test
    void givenNullString_whenExcludesMatchOf_thenFalse() {
        newTestCase()
                .subject("ring")
                .expression(value -> value.excludesMatchOf((String) null))
                .result(false)
                .name("excludesMatchOf[(null)]")
                .expected("(always fails)")
                .actual("ring")
                .hint("Cannot match using a (null) regular expression")
                .run();
    }

    @Test
    void givenNullPattern_whenExcludesMatchOf_thenFalse() {
        newTestCase()
                .subject("ring")
                .expression(value -> value.excludesMatchOf((Pattern) null))
                .result(false)
                .name("excludesMatchOf[(null)]")
                .expected("(always fails)")
                .actual("ring")
                .hint("Cannot match using a (null) regular expression")
                .run();
    }

    // -------------------------------------------------------------------------
    // includesIgnoringCase
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> includesIgnoringCaseCases() {
        return Stream.of(
                passes("One RiNg", "One RiNg", "'ring' found at index 4, ignoring case"),
                passes("ring", "ring", "'ring' found at index 0, ignoring case"),
                fails("One sword", "One sword", "Subject does not include 'ring', ignoring case"),
                fails("rin", "rin", "Subject does not include 'ring', ignoring case"),
                fails("", "", "Subject does not include 'ring', ignoring case"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("includesIgnoringCaseCases")
    void whenIncludesIgnoringCase_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.includesIgnoringCase("ring"))
                .name("includesIgnoringCase[ring]")
                .expected("includesIgnoringCase[ring]")
                .run();
    }

    @Test
    void givenEmptyAndNullArgument_whenIncludesIgnoringCase_thenOnlyEmptyFound() {
        assertTrue(new StringValue("ring").includesIgnoringCase("").evaluate(defaults()).isTrue());
        assertTrue(new StringValue("").includesIgnoringCase("").evaluate(defaults()).isTrue());
        assertFalse(new StringValue("ring").includesIgnoringCase(null).evaluate(defaults()).isTrue());
    }

    // -------------------------------------------------------------------------
    // excludesIgnoringCase
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> excludesIgnoringCaseCases() {
        return Stream.of(
                fails("One RiNg", "One RiNg", "'ring' found at index 4, ignoring case"),
                fails("ring", "ring", "'ring' found at index 0, ignoring case"),
                passes("One sword", "One sword", "Subject does not include 'ring', ignoring case"),
                passes("rin", "rin", "Subject does not include 'ring', ignoring case"),
                passes("", "", "Subject does not include 'ring', ignoring case"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("excludesIgnoringCaseCases")
    void whenExcludesIgnoringCase_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.excludesIgnoringCase("ring"))
                .name("excludesIgnoringCase[ring]")
                .expected("excludesIgnoringCase[ring]")
                .run();
    }

    @Test
    void givenEmptyAndNullArgument_whenExcludesIgnoringCase_thenOnlyEmptyFound() {
        assertFalse(new StringValue("ring").excludesIgnoringCase("").evaluate(defaults()).isTrue());
        assertFalse(new StringValue("").excludesIgnoringCase("").evaluate(defaults()).isTrue());
        assertTrue(new StringValue("ring").excludesIgnoringCase(null).evaluate(defaults()).isTrue());
    }

    // -------------------------------------------------------------------------
    // startsWithIgnoringCase
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> startsWithIgnoringCaseCases() {
        return Stream.of(
                passes("RINGS", "RINGS", "Subject starts with 'ring', ignoring case"),
                passes("rInG", "rInG", "Subject starts with 'ring', ignoring case"),
                fails("One RING", "One RING", "Subject does not start with 'ring', ignoring case"),
                fails("ing", "ing", "Subject does not start with 'ring', ignoring case"),
                fails("", "", "Subject does not start with 'ring', ignoring case"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("startsWithIgnoringCaseCases")
    void whenStartsWithIgnoringCase_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.startsWithIgnoringCase("ring"))
                .name("startsWithIgnoringCase[ring]")
                .expected("starts with 'ring', ignoring case")
                .run();
    }

    @Test
    void givenEmptyAndNullArgument_whenStartsWithIgnoringCase_thenOnlyEmptyFound() {
        assertTrue(new StringValue("ring").startsWithIgnoringCase("").evaluate(defaults()).isTrue());
        assertTrue(new StringValue("").startsWithIgnoringCase("").evaluate(defaults()).isTrue());
        assertFalse(new StringValue("ring").startsWithIgnoringCase(null).evaluate(defaults()).isTrue());
    }

    // -------------------------------------------------------------------------
    // doesNotStartWithIgnoringCase
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> doesNotStartWithIgnoringCaseCases() {
        return Stream.of(
                fails("RINGS", "RINGS", "Subject starts with 'ring', ignoring case"),
                fails("rInG", "rInG", "Subject starts with 'ring', ignoring case"),
                passes("One RING", "One RING", "Subject does not start with 'ring', ignoring case"),
                passes("ing", "ing", "Subject does not start with 'ring', ignoring case"),
                passes("", "", "Subject does not start with 'ring', ignoring case"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("doesNotStartWithIgnoringCaseCases")
    void whenDoesNotStartWithIgnoringCase_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.doesNotStartWithIgnoringCase("ring"))
                .name("doesNotStartWithIgnoringCase[ring]")
                .expected("does not start with 'ring', ignoring case")
                .run();
    }

    @Test
    void givenEmptyAndNullArgument_whenDoesNotStartWithIgnoringCase_thenOnlyEmptyFound() {
        assertFalse(new StringValue("ring").doesNotStartWithIgnoringCase("").evaluate(defaults()).isTrue());
        assertFalse(new StringValue("").doesNotStartWithIgnoringCase("").evaluate(defaults()).isTrue());
        assertTrue(new StringValue("ring").doesNotStartWithIgnoringCase(null).evaluate(defaults()).isTrue());
    }

    // -------------------------------------------------------------------------
    // endsWithIgnoringCase
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> endsWithIgnoringCaseCases() {
        return Stream.of(
                passes("One RING", "One RING", "Subject ends with 'ring', ignoring case"),
                passes("rInG", "rInG", "Subject ends with 'ring', ignoring case"),
                fails("RINGS", "RINGS", "Subject does not end with 'ring', ignoring case"),
                fails("ing", "ing", "Subject does not end with 'ring', ignoring case"),
                fails("", "", "Subject does not end with 'ring', ignoring case"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("endsWithIgnoringCaseCases")
    void whenEndsWithIgnoringCase_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.endsWithIgnoringCase("ring"))
                .name("endsWithIgnoringCase[ring]")
                .expected("ends with 'ring', ignoring case")
                .run();
    }

    @Test
    void givenEmptyAndNullArgument_whenEndsWithIgnoringCase_thenOnlyEmptyFound() {
        assertTrue(new StringValue("ring").endsWithIgnoringCase("").evaluate(defaults()).isTrue());
        assertTrue(new StringValue("").endsWithIgnoringCase("").evaluate(defaults()).isTrue());
        assertFalse(new StringValue("ring").endsWithIgnoringCase(null).evaluate(defaults()).isTrue());
    }

    // -------------------------------------------------------------------------
    // doesNotEndWithIgnoringCase
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> doesNotEndWithIgnoringCaseCases() {
        return Stream.of(
                fails("One RING", "One RING", "Subject ends with 'ring', ignoring case"),
                fails("rInG", "rInG", "Subject ends with 'ring', ignoring case"),
                passes("RINGS", "RINGS", "Subject does not end with 'ring', ignoring case"),
                passes("ing", "ing", "Subject does not end with 'ring', ignoring case"),
                passes("", "", "Subject does not end with 'ring', ignoring case"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("doesNotEndWithIgnoringCaseCases")
    void whenDoesNotEndWithIgnoringCase_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.doesNotEndWithIgnoringCase("ring"))
                .name("doesNotEndWithIgnoringCase[ring]")
                .expected("does not end with 'ring', ignoring case")
                .run();
    }

    @Test
    void givenEmptyAndNullArgument_whenDoesNotEndWithIgnoringCase_thenOnlyEmptyFound() {
        assertFalse(new StringValue("ring").doesNotEndWithIgnoringCase("").evaluate(defaults()).isTrue());
        assertFalse(new StringValue("").doesNotEndWithIgnoringCase("").evaluate(defaults()).isTrue());
        assertTrue(new StringValue("ring").doesNotEndWithIgnoringCase(null).evaluate(defaults()).isTrue());
    }

    // -------------------------------------------------------------------------
    // firstIndexOfIs
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> firstIndexOfIsCases() {
        return Stream.of(
                passes("a ring ring", "2", "Desired element first found at index 2"),
                fails("ring ring", "0", "Desired element first found at index 0"),
                fails("sword", "not found", "Desired element not found in subject"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("firstIndexOfIsCases")
    void whenFirstIndexOfIs_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.firstIndexOfIs("ring", 2))
                .name("firstIndexOfIs[ring, 2]")
                .expected("2")
                .run();
    }

    @Test
    void givenNullArgument_whenFirstIndexOfIs_thenNeverFound() {
        assertTrue(new StringValue("ring").firstIndexOfIs((String) null, -1).evaluate(defaults()).isTrue());
    }

    // -------------------------------------------------------------------------
    // firstIndexOfIsNot
    // -------------------------------------------------------------------------

    private static Stream<Case<String>> firstIndexOfIsNotCases() {
        return Stream.of(
                fails("a ring ring", "2", "Desired element first found at index 2"),
                passes("ring ring", "0", "Desired element first found at index 0"),
                passes("sword", "not found", "Desired element not found in subject"),
                fails(null, "(null)")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("firstIndexOfIsNotCases")
    void whenFirstIndexOfIsNot_thenOutcomeIsCorrect(final Case<String> testCase) {
        newTestCase(testCase)
                .expression(value -> value.firstIndexOfIsNot("ring", 2))
                .name("firstIndexOfIsNot[ring, 2]")
                .expected("not[2]")
                .run();
    }

    @Test
    void givenNullArgument_whenFirstIndexOfIsNot_thenNeverFound() {
        assertTrue(new StringValue("ring").firstIndexOfIsNot((String) null, 0).evaluate(defaults()).isTrue());
    }
}
