package io.github.libzeal.zeal.values.core;

import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.evaluation.SecretEvaluationException;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder;
import io.github.libzeal.zeal.logic.unary.Statement;
import io.github.libzeal.zeal.logic.unary.StringEqualityBuilder;
import io.github.libzeal.zeal.values.sdk.*;
import io.github.libzeal.zeal.values.sequence.BaseOrderedSequenceValue;
import org.jspecify.annotations.Nullable;

import java.util.function.Predicate;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/**
 * A value used to evaluate {@link String}s.
 *
 * @author Justin Albano
 */
public final class StringValue extends BaseOrderedSequenceValue<String, Character, StringValue>
        implements ComparableLike<String, StringValue> {

    private static final StringOperations CHARACTER_OPERATIONS = new StringOperations();
    private static final StringOnStringOperations STRING_OPERATIONS = new StringOnStringOperations();

    // These conditions have no arguments, so every value shares them
    private static final Condition<String> IS_BLANK = ConditionBuilder.of(String::isBlank)
            .name(ConditionName.of("isBlank"))
            .expected("blank")
            .negatedExpected("not blank")
            .actual(context -> Statement.of(context.passed() ? "blank" : "not blank"))
            .build();
    private static final Condition<String> IS_NOT_BLANK = IS_BLANK.negated(ConditionName.of("isNotBlank"));
    private static final Condition<String> IS_EMPTY = SizeConditions.isEmpty(String::length);
    private static final Condition<String> IS_NOT_EMPTY = SizeConditions.isNotEmpty(String::length);

    /**
     * Creates a new expression.
     *
     * @param subject
     *         The subject of the expression.
     */
    public StringValue(final @Nullable String subject) {
        super(subject, "String value", CHARACTER_OPERATIONS);
    }

    @Override
    public StringValue isEmpty() {
        return append(IS_EMPTY);
    }

    @Override
    public StringValue isNotEmpty() {
        return append(IS_NOT_EMPTY);
    }

    @Override
    public StringValue isEqualTo(final @Nullable Object other) {
        return other instanceof String expected
                ? append(StringEqualityBuilder.equalTo(expected).nullable().build())
                : super.isEqualTo(other);
    }

    /**
     * Checks if the value is blank (empty or contains only whitespace).
     *
     * @return This value (fluent interface).
     */
    public StringValue isBlank() {
        return append(IS_BLANK);
    }

    /**
     * Checks if the value is not blank (empty or contains only whitespace).
     *
     * @return This value (fluent interface).
     */
    public StringValue isNotBlank() {
        return append(IS_NOT_BLANK);
    }

    /**
     * Checks if the subject has no line breaks ({@code \n} or {@code \r}). An
     * empty string passes, and a string that ends with a line break fails.
     *
     * @return This value (fluent interface).
     */
    public StringValue isSingleLine() {
        return append(StringConditions.isSingleLine());
    }

    /**
     * Checks if the subject has at least one line break ({@code \n} or
     * {@code \r}), including one at the end.
     *
     * @return This value (fluent interface).
     */
    public StringValue isNotSingleLine() {
        return append(StringConditions.isNotSingleLine());
    }

    /**
     * Checks if the subject starts or ends with whitespace, such as a space, a
     * tab, or a line break.
     *
     * @return This value (fluent interface).
     *
     * @see Character#isWhitespace(char)
     */
    public StringValue hasSurroundingWhitespace() {
        return append(StringConditions.hasSurroundingWhitespace());
    }

    /**
     * Checks if the subject does not start or end with whitespace, such as a
     * space, a tab, or a line break. An empty string passes.
     *
     * @return This value (fluent interface).
     *
     * @see Character#isWhitespace(char)
     */
    public StringValue doesNotHaveSurroundingWhitespace() {
        return append(StringConditions.doesNotHaveSurroundingWhitespace());
    }

    /**
     * Checks if the subject has at least one upper case letter and no lower
     * case letters. Characters that have no case, such as digits, are ignored.
     * Therefore, {@code "RING-1"} passes, but {@code ""} and {@code "123"}
     * fail.
     *
     * @return This value (fluent interface).
     */
    public StringValue isUpperCase() {
        return append(StringConditions.isUpperCase());
    }

    /**
     * Checks if the subject has no upper case letters or has at least one lower
     * case letter. Therefore, {@code ""} and {@code "123"} pass.
     *
     * @return This value (fluent interface).
     */
    public StringValue isNotUpperCase() {
        return append(StringConditions.isNotUpperCase());
    }

    /**
     * Checks if the subject has at least one lower case letter and no upper
     * case letters. Characters that have no case, such as digits, are ignored.
     * Therefore, {@code "ring-1"} passes, but {@code ""} and {@code "123"}
     * fail.
     *
     * @return This value (fluent interface).
     */
    public StringValue isLowerCase() {
        return append(StringConditions.isLowerCase());
    }

    /**
     * Checks if the subject has no lower case letters or has at least one upper
     * case letter. Therefore, {@code ""} and {@code "123"} pass.
     *
     * @return This value (fluent interface).
     */
    public StringValue isNotLowerCase() {
        return append(StringConditions.isNotLowerCase());
    }

    /**
     * Checks if the subject only has ASCII characters, which are the characters
     * from 0 through 127. An empty string passes.
     *
     * @return This value (fluent interface).
     */
    public StringValue isAscii() {
        return append(StringConditions.isAscii());
    }

    /**
     * Checks if the subject has at least one character that is not an ASCII
     * character, such as the first letter of {@code "Éowyn"}.
     *
     * @return This value (fluent interface).
     */
    public StringValue isNotAscii() {
        return append(StringConditions.isNotAscii());
    }

    /**
     * Checks if the subject only has hexadecimal digits: {@code 0} through
     * {@code 9}, {@code a} through {@code f}, and {@code A} through {@code F}.
     * An empty string and a string with a prefix, such as {@code "0x1F"}, both
     * fail.
     *
     * @return This value (fluent interface).
     */
    public StringValue isHexadecimal() {
        return append(Radix.HEXADECIMAL.isUnprefixed());
    }

    /**
     * Checks if the subject is empty or has at least one character that is not
     * a hexadecimal digit, such as the prefix in {@code "0x1F"}.
     *
     * @return This value (fluent interface).
     */
    public StringValue isNotHexadecimal() {
        return append(Radix.HEXADECIMAL.isNotUnprefixed());
    }

    /**
     * Checks if the subject only has octal digits: {@code 0} through {@code 7}.
     * An empty string fails.
     * <p>
     * For example, {@code "755"} passes, but {@code "789"} fails. The Java
     * prefix of an octal number, {@code 0}, is also an octal digit, so
     * {@code "0755"} passes both this condition and
     * {@link #isPrefixedOctal()}.
     *
     * @return This value (fluent interface).
     */
    public StringValue isOctal() {
        return append(Radix.OCTAL.isUnprefixed());
    }

    /**
     * Checks if the subject is empty or has at least one character that is not
     * an octal digit, such as the {@code 8} in {@code "789"}.
     *
     * @return This value (fluent interface).
     */
    public StringValue isNotOctal() {
        return append(Radix.OCTAL.isNotUnprefixed());
    }

    /**
     * Checks if the subject only has binary digits: {@code 0} and {@code 1}. An
     * empty string and a string with a prefix, such as {@code "0b101"}, both
     * fail.
     *
     * @return This value (fluent interface).
     */
    public StringValue isBinary() {
        return append(Radix.BINARY.isUnprefixed());
    }

    /**
     * Checks if the subject is empty or has at least one character that is not
     * a binary digit, such as the prefix {@code 0b} in {@code "0b101"}.
     *
     * @return This value (fluent interface).
     */
    public StringValue isNotBinary() {
        return append(Radix.BINARY.isNotUnprefixed());
    }

    /**
     * Checks if the subject starts with {@code 0x} or {@code 0X}, followed by
     * at least one hexadecimal digit and nothing else.
     * <p>
     * For example, {@code "0x1F"} passes, but {@code "1F"}, {@code "0x"}, and
     * {@code "0xG"} fail.
     * <p>
     * Signs, underscores, and suffixes are not digits, so {@code "-0x1F"},
     * {@code "0xFF_FF"}, and {@code "0x1FL"} all fail. For a condition that
     * allows the underscores and suffixes of Java, see
     * {@link #isHexadecimalLiteral()}.
     *
     * @return This value (fluent interface).
     */
    public StringValue isPrefixedHexadecimal() {
        return append(Radix.HEXADECIMAL.isPrefixed());
    }

    /**
     * Checks if the subject does not start with {@code 0x} or {@code 0X}, has
     * no digits after the prefix, or has at least one character after the
     * prefix that is not a hexadecimal digit. For example, {@code "1F"},
     * {@code "0x"}, and {@code "0xG"} all pass.
     *
     * @return This value (fluent interface).
     *
     * @see #isPrefixedHexadecimal()
     */
    public StringValue isNotPrefixedHexadecimal() {
        return append(Radix.HEXADECIMAL.isNotPrefixed());
    }

    /**
     * Checks if the subject starts with {@code 0}, followed by at least one
     * octal digit and nothing else.
     * <p>
     * For example, {@code "0755"} passes, but {@code "755"} and {@code "089"}
     * fail. {@code "0"} also fails, since there are no digits after the prefix.
     * The prefix {@code 0o}, which some other languages use, is not supported.
     * <p>
     * Signs, underscores, and suffixes are not digits, so {@code "-0755"},
     * {@code "07_55"}, and {@code "0755L"} all fail. For a condition that
     * allows the underscores and suffixes of Java, see
     * {@link #isOctalLiteral()}.
     *
     * @return This value (fluent interface).
     */
    public StringValue isPrefixedOctal() {
        return append(Radix.OCTAL.isPrefixed());
    }

    /**
     * Checks if the subject does not start with {@code 0}, has no digits after
     * the prefix, or has at least one character after the prefix that is not an
     * octal digit. For example, {@code "755"}, {@code "0"}, and {@code "089"}
     * all pass.
     *
     * @return This value (fluent interface).
     *
     * @see #isPrefixedOctal()
     */
    public StringValue isNotPrefixedOctal() {
        return append(Radix.OCTAL.isNotPrefixed());
    }

    /**
     * Checks if the subject starts with {@code 0b} or {@code 0B}, followed by
     * at least one binary digit and nothing else.
     * <p>
     * For example, {@code "0b101"} passes, but {@code "101"}, {@code "0b"}, and
     * {@code "0b2"} fail.
     * <p>
     * Signs, underscores, and suffixes are not digits, so {@code "-0b101"},
     * {@code "0b11_00"}, and {@code "0b101L"} all fail. For a condition that
     * allows the underscores and suffixes of Java, see
     * {@link #isBinaryLiteral()}. Since {@code b} is a hexadecimal digit,
     * {@code "0b101"} also passes {@link #isHexadecimal()}.
     *
     * @return This value (fluent interface).
     */
    public StringValue isPrefixedBinary() {
        return append(Radix.BINARY.isPrefixed());
    }

    /**
     * Checks if the subject does not start with {@code 0b} or {@code 0B}, has
     * no digits after the prefix, or has at least one character after the
     * prefix that is not a binary digit. For example, {@code "101"},
     * {@code "0b"}, and {@code "0b2"} all pass.
     *
     * @return This value (fluent interface).
     *
     * @see #isPrefixedBinary()
     */
    public StringValue isNotPrefixedBinary() {
        return append(Radix.BINARY.isNotPrefixed());
    }

    /**
     * Checks if the subject is a hexadecimal whole number that is written as
     * Java allows it in source code. For example, {@code "0x1F"},
     * {@code "0xFF_FF"}, and {@code "0x1FL"} all pass.
     * <p>
     * The prefix is {@code 0x} or {@code 0X}. Underscores can only be between
     * two digits, so {@code "0x_1F"} and {@code "0x1F_"} both fail.
     * <p>
     * The number must fit in the 32 bits of an {@code int}, or in the 64 bits
     * of a {@code long} if the subject ends with {@code L} or {@code l}. For
     * example, {@code "0x1FFFFFFFF"} fails, but {@code "0x1FFFFFFFFL"} passes.
     * <p>
     * A sign is not part of a literal, so {@code "-0x1F"} fails. Floating-point
     * numbers, such as {@code "0x1.8p3"}, also fail.
     *
     * @return This value (fluent interface).
     *
     * @see #isPrefixedHexadecimal()
     */
    public StringValue isHexadecimalLiteral() {
        return append(Radix.HEXADECIMAL.isLiteral());
    }

    /**
     * Checks if the subject is not a hexadecimal whole number that is written
     * as Java allows it in source code.
     *
     * @return This value (fluent interface).
     *
     * @see #isHexadecimalLiteral()
     */
    public StringValue isNotHexadecimalLiteral() {
        return append(Radix.HEXADECIMAL.isNotLiteral());
    }

    /**
     * Checks if the subject is an octal whole number that is written as Java
     * allows it in source code. For example, {@code "0755"}, {@code "07_55"},
     * and {@code "0755L"} all pass.
     * <p>
     * The prefix is {@code 0}. {@code "0"} fails, since Java defines it as a
     * decimal literal. Underscores can only be between two digits. Since the
     * prefix is also a digit, {@code "0_755"} passes, but {@code "0755_"}
     * fails.
     * <p>
     * The number must fit in the 32 bits of an {@code int}, or in the 64 bits
     * of a {@code long} if the subject ends with {@code L} or {@code l}. For
     * example, {@code "040000000000"} fails, but {@code "040000000000L"}
     * passes.
     * <p>
     * A sign is not part of a literal, so {@code "-0755"} fails.
     *
     * @return This value (fluent interface).
     *
     * @see #isPrefixedOctal()
     */
    public StringValue isOctalLiteral() {
        return append(Radix.OCTAL.isLiteral());
    }

    /**
     * Checks if the subject is not an octal whole number that is written as
     * Java allows it in source code.
     *
     * @return This value (fluent interface).
     *
     * @see #isOctalLiteral()
     */
    public StringValue isNotOctalLiteral() {
        return append(Radix.OCTAL.isNotLiteral());
    }

    /**
     * Checks if the subject is a binary whole number that is written as Java
     * allows it in source code. For example, {@code "0b101"},
     * {@code "0b11_00"}, and {@code "0b101L"} all pass.
     * <p>
     * The prefix is {@code 0b} or {@code 0B}. Underscores can only be between
     * two digits, so {@code "0b_101"} and {@code "0b101_"} both fail.
     * <p>
     * The number must fit in the 32 bits of an {@code int}, or in the 64 bits
     * of a {@code long} if the subject ends with {@code L} or {@code l}. For
     * example, a literal with 33 digits that starts with {@code 1} fails unless
     * it ends with {@code L}.
     * <p>
     * A sign is not part of a literal, so {@code "-0b101"} fails.
     *
     * @return This value (fluent interface).
     *
     * @see #isPrefixedBinary()
     */
    public StringValue isBinaryLiteral() {
        return append(Radix.BINARY.isLiteral());
    }

    /**
     * Checks if the subject is not a binary whole number that is written as
     * Java allows it in source code.
     *
     * @return This value (fluent interface).
     *
     * @see #isBinaryLiteral()
     */
    public StringValue isNotBinaryLiteral() {
        return append(Radix.BINARY.isNotLiteral());
    }

    /**
     * Checks if the subject only has digits, which can be from any language. An
     * empty string fails. Signs and decimal points are not digits, so
     * {@code "-1"} and {@code "1.5"} both fail.
     *
     * @return This value (fluent interface).
     *
     * @see Character#isDigit(int)
     */
    public StringValue includesOnlyDigits() {
        return append(StringConditions.includesOnlyDigits());
    }

    /**
     * Checks if the subject is empty or has at least one character that is not
     * a digit.
     *
     * @return This value (fluent interface).
     *
     * @see Character#isDigit(int)
     */
    public StringValue doesNotIncludeOnlyDigits() {
        return append(StringConditions.doesNotIncludeOnlyDigits());
    }

    /**
     * Checks if the subject only has letters, which can be from any language.
     * An empty string fails. Spaces are not letters, so {@code "Bag End"}
     * fails.
     *
     * @return This value (fluent interface).
     *
     * @see Character#isLetter(int)
     */
    public StringValue includesOnlyLetters() {
        return append(StringConditions.includesOnlyLetters());
    }

    /**
     * Checks if the subject is empty or has at least one character that is not
     * a letter.
     *
     * @return This value (fluent interface).
     *
     * @see Character#isLetter(int)
     */
    public StringValue doesNotIncludeOnlyLetters() {
        return append(StringConditions.doesNotIncludeOnlyLetters());
    }

    /**
     * Checks if the subject only has letters or digits, which can be from any
     * language. An empty string fails. Spaces are neither, so {@code "Bag End"}
     * fails.
     *
     * @return This value (fluent interface).
     *
     * @see Character#isLetterOrDigit(int)
     */
    public StringValue includesOnlyLettersOrDigits() {
        return append(StringConditions.includesOnlyLettersOrDigits());
    }

    /**
     * Checks if the subject is empty or has at least one character that is not
     * a letter or a digit.
     *
     * @return This value (fluent interface).
     *
     * @see Character#isLetterOrDigit(int)
     */
    public StringValue doesNotIncludeOnlyLettersOrDigits() {
        return append(StringConditions.doesNotIncludeOnlyLettersOrDigits());
    }

    /**
     * Checks if the value includes the supplied character sequence. An empty
     * character sequence ({@code ""}) is always considered included and a
     * {@code null} character sequence is always excluded (not included).
     *
     * @param desired
     *         The desired character sequence.
     *
     * @return This value (fluent interface).
     */
    public StringValue includes(final @Nullable CharSequence desired) {
        return append(
                OrderedSequenceConditions.includes(asString(desired), STRING_OPERATIONS)
        );
    }

    /**
     * Checks if the value excludes the supplied character sequence. An empty
     * character sequence ({@code ""}) is always considered included (never
     * excluded) and a {@code null} character sequence is always excluded.
     *
     * @param undesired
     *         The character sequence that should not be found in the value.
     *
     * @return This value (fluent interface).
     */
    public StringValue excludes(final @Nullable CharSequence undesired) {
        return append(
                OrderedSequenceConditions.excludes(asString(undesired), STRING_OPERATIONS)
        );
    }

    /**
     * Checks that the supplied character sequence is found the supplied number
     * of times. This condition abides by the following rules:
     * <ul>
     *     <li><strong>Overlap</strong>: The number of occurrence is countered
     *     without overlap. For example, if the value is {@code "aaa"} and the
     *     desired character sequence is {@code "aa"}, only one occurrence will
     *     be found.</li>
     *     <li><strong>Empty character sequence</strong>: A supplied empty
     *     character sequence always results in {@code value.length + 1}
     *     occurrences being counted. For example, given the value
     *     {@code "aaa"}, {@code includesExactly("", 4)} will pass. This matches
     *     the logic used by both {@link String#indexOf(String)} and
     *     {@link String#lastIndexOf(String)}.</li>
     *     <li><strong>{@code null} character sequence</strong>: A {@code null}
     *     character sequence is never found (have 0 occurrences) by definition.
     *     This differs from the logic in {@link String#contains(CharSequence)},
     *     which throws an exception. This method is designed not to throw an
     *     exception, so it results in 0 occurrences instead.</li>
     * </ul>
     * This condition counts without overlap. For example, if the value is
     * {@code "aaa"} and the desired character sequence is {@code "aa"}, only
     * one occurrence will be found.
     *
     * @param desired
     *         The desired character sequence.
     * @param times
     *         The desired number of occurrences.
     *
     * @return This value (fluent interface).
     */
    public StringValue includesExactly(final @Nullable CharSequence desired, final long times) {
        return append(
                SequenceConditions.includesExactly(asString(desired), times, STRING_OPERATIONS)
        );
    }

    /**
     * Checks if the value includes the supplied character sequence exactly
     * once. For more information about the inclusion and exclusion logic, see
     * {@link #includesExactly(CharSequence, long)}.
     *
     * @param desired
     *         The desired character sequence.
     *
     * @return This value (fluent interface).
     *
     * @see #includesExactly(CharSequence, long)
     */
    public StringValue includesOnce(final @Nullable CharSequence desired) {
        return includesExactly(desired, 1);
    }

    /**
     * Checks that the supplied text does not occur the supplied number of
     * times. It may occur more or fewer times, or not at all.
     *
     * @param desired
     *         The text to search for.
     * @param times
     *         The number of times it should not occur.
     *
     * @return This value (fluent interface).
     */
    public StringValue doesNotIncludeExactly(final @Nullable CharSequence desired, final long times) {
        return append(
                SequenceConditions.doesNotIncludeExactly(asString(desired), times, STRING_OPERATIONS)
        );
    }

    /**
     * Checks that the supplied text does not occur exactly once. It may occur
     * more than once, or not at all.
     *
     * @param desired
     *         The text to search for.
     *
     * @return This value (fluent interface).
     */
    public StringValue doesNotIncludeOnce(final @Nullable CharSequence desired) {
        return doesNotIncludeExactly(desired, 1);
    }

    /**
     * Checks if the value includes the supplied character sequence the supplied
     * number of times. For more information about the inclusion and exclusion
     * logic, see {@link #includesExactly(CharSequence, long)}.
     *
     * @param desired
     *         The desired character sequence.
     * @param times
     *         The desired number of occurrences.
     *
     * @return This value (fluent interface).
     *
     * @see #includesExactly(CharSequence, long)
     */
    public StringValue includesMoreThan(final @Nullable CharSequence desired, final long times) {
        return append(
                SequenceConditions.includesMoreThan(asString(desired), times, STRING_OPERATIONS)
        );
    }

    /**
     * Checks if the value includes the supplied character sequence more than or
     * equals to supplied number of times. For more information about the
     * inclusion and exclusion logic, see
     * {@link #includesExactly(CharSequence, long)}.
     *
     * @param desired
     *         The desired character sequence.
     * @param times
     *         The desired lower bound of occurrences.
     *
     * @return This value (fluent interface).
     *
     * @see #includesExactly(CharSequence, long)
     */
    public StringValue includesMoreThanOrEqualTo(final @Nullable CharSequence desired, final long times) {
        return append(
                SequenceConditions.includesMoreThanOrEqualTo(asString(desired), times, STRING_OPERATIONS)
        );
    }

    /**
     * Checks if the value includes the supplied character sequence less than
     * supplied number of times. For more information about the inclusion and
     * exclusion logic, see {@link #includesExactly(CharSequence, long)}.
     *
     * @param desired
     *         The desired character sequence.
     * @param times
     *         The desired upper bound of occurrences.
     *
     * @return This value (fluent interface).
     *
     * @see #includesExactly(CharSequence, long)
     */
    public StringValue includesLessThan(final @Nullable CharSequence desired, final long times) {
        return append(
                SequenceConditions.includesLessThan(asString(desired), times, STRING_OPERATIONS)
        );
    }

    /**
     * Checks if the value includes the supplied character sequence less than or
     * equal to supplied number of times. For more information about the
     * inclusion and exclusion logic, see
     * {@link #includesExactly(CharSequence, long)}.
     *
     * @param desired
     *         The desired character sequence.
     * @param times
     *         The desired upper bound of occurrences.
     *
     * @return This value (fluent interface).
     *
     * @see #includesExactly(CharSequence, long)
     */
    public StringValue includesLessThanOrEqualTo(final @Nullable CharSequence desired, final long times) {
        return append(
                SequenceConditions.includesLessThanOrEqualTo(asString(desired), times, STRING_OPERATIONS)
        );
    }

    /**
     * Checks if the value has the supplied character sequence at the supplied
     * index. This condition abides by the following rules:
     * <ul>
     *     <li><strong>Overlap</strong>: The index of the match marks the first
     *     occurrence of the match. For example, if the value is {@code "aaa"}
     *     and the desired sequence is {@code "aa"}, the (first) index would be
     *     {@code 0} and the last index would also be {@code 0}.</li>
     *     <li><strong>Empty character sequence</strong>: A supplied empty
     *     character sequence always results in the character being found at
     *     every index up to and including the length of the value. For example,
     *     given the value {@code "aaa"}, {@code hasAtIndex("", ...)} will pass
     *     for every index value in the range {@code [0, 4]}.</li>
     *     <li><strong>{@code null} character sequence</strong>: A {@code null}
     *     character sequence is never found and will fail for every index.</li>
     * </ul>
     *
     * @param desired
     *         The desired character sequence.
     * @param index
     *         The desired index.
     *
     * @return This value (fluent interface).
     */
    public StringValue hasAtIndex(final @Nullable CharSequence desired, final int index) {
        return append(
                OrderedSequenceConditions.hasAtIndex(asString(desired), index, STRING_OPERATIONS)
        );
    }

    /**
     * Checks if the value does not have an index of the supplied character
     * sequence matching the supplied index. For more information about the
     * indexing logic, see {@link #hasAtIndex(CharSequence, int)}.
     *
     * @param undesired
     *         The character sequence that should not have an index matching the
     *         supplied index.
     * @param index
     *         The undesired index.
     *
     * @return This value (fluent interface).
     *
     * @see #hasAtIndex(CharSequence, int)
     */
    public StringValue doesNotHaveAtIndex(final @Nullable CharSequence undesired, final int index) {
        return append(
                OrderedSequenceConditions.doesNotHaveAtIndex(asString(undesired), index, STRING_OPERATIONS)
        );
    }

    /**
     * Checks if the supplied character sequence first occurs at the supplied
     * index. The index of a character sequence that does not occur, or that is
     * {@code null}, is {@code -1}.
     *
     * @param desired
     *         The character sequence to find.
     * @param index
     *         The desired first index.
     *
     * @return This value (fluent interface).
     *
     * @see String#indexOf(String)
     */
    public StringValue firstIndexOfIs(final @Nullable CharSequence desired, final int index) {
        return append(
                OrderedSequenceConditions.firstIndexOfIs(asString(desired), index, STRING_OPERATIONS)
        );
    }

    /**
     * Checks if the supplied character sequence does not first occur at the
     * supplied index. The index of a character sequence that does not occur, or
     * that is {@code null}, is {@code -1}.
     *
     * @param undesired
     *         The character sequence to find.
     * @param index
     *         The undesired first index.
     *
     * @return This value (fluent interface).
     *
     * @see String#indexOf(String)
     */
    public StringValue firstIndexOfIsNot(final @Nullable CharSequence undesired, final int index) {
        return append(
                OrderedSequenceConditions.firstIndexOfIsNot(asString(undesired), index, STRING_OPERATIONS)
        );
    }

    /**
     * Checks if the subject has the supplied number of lines. Lines are counted
     * in the same way as {@link String#lines()}: an empty string has 0 lines,
     * and a line break at the end does not add another line.
     *
     * @param count
     *         The desired number of lines.
     *
     * @return This value (fluent interface).
     */
    public StringValue hasLineCountOf(final int count) {
        return append(StringConditions.hasLineCountOf(count));
    }

    /**
     * Checks if the subject does not have the supplied number of lines. Lines
     * are counted in the same way as {@link String#lines()}: an empty string
     * has 0 lines, and a line break at the end does not add another line.
     *
     * @param count
     *         The undesired number of lines.
     *
     * @return This value (fluent interface).
     */
    public StringValue doesNotHaveLineCountOf(final int count) {
        return append(StringConditions.doesNotHaveLineCountOf(count));
    }

    /**
     * Checks if the value has a last index of the supplied character sequence
     * matching the supplied index. For more information about the indexing
     * logic, see {@link #hasAtIndex(CharSequence, int)}.
     *
     * @param desired
     *         The character sequence that should have a last index matching the
     *         supplied index.
     * @param index
     *         The desired last index.
     *
     * @return This value (fluent interface).
     *
     * @see #hasAtIndex(CharSequence, int)
     */
    public StringValue lastIndexOfIs(final @Nullable CharSequence desired, final int index) {
        return append(
                OrderedSequenceConditions.lastIndexOfIs(asString(desired), index, STRING_OPERATIONS)
        );
    }

    /**
     * Checks if the value does not have a last index of the supplied character
     * sequence matching the supplied index. For more information about the
     * indexing logic, see {@link #hasAtIndex(CharSequence, int)}.
     *
     * @param undesired
     *         The character sequence that should not have a last index matching
     *         the supplied index.
     * @param index
     *         The undesired last index.
     *
     * @return This value (fluent interface).
     *
     * @see #hasAtIndex(CharSequence, int)
     */
    public StringValue lastIndexOfIsNot(final @Nullable CharSequence undesired, final int index) {
        return append(
                OrderedSequenceConditions.lastIndexOfIsNot(asString(undesired), index, STRING_OPERATIONS)
        );
    }

    /**
     * Checks if the value starts with the supplied character sequence.
     *
     * @param desired
     *         The desired character sequence.
     *
     * @return This value (fluent interface).
     */
    public StringValue startsWith(final @Nullable CharSequence desired) {
        return append(
                OrderedSequenceConditions.startsWith(asString(desired), STRING_OPERATIONS)
        );
    }

    /**
     * Checks if the value does not start with the supplied character sequence.
     *
     * @param undesired
     *         The undesired character sequence.
     *
     * @return This value (fluent interface).
     */
    public StringValue doesNotStartWith(final @Nullable CharSequence undesired) {
        return append(
                OrderedSequenceConditions.doesNotStartWith(asString(undesired), STRING_OPERATIONS)
        );
    }

    /**
     * Checks if the value ends with the supplied character sequence.
     *
     * @param desired
     *         The desired character sequence.
     *
     * @return This value (fluent interface).
     */
    public StringValue endsWith(final @Nullable CharSequence desired) {
        return append(
                OrderedSequenceConditions.endsWith(asString(desired), STRING_OPERATIONS)
        );
    }

    /**
     * Checks if the value does not end with the supplied character sequence.
     *
     * @param undesired
     *         The undesired character sequence.
     *
     * @return This value (fluent interface).
     */
    public StringValue doesNotEndWith(final @Nullable CharSequence undesired) {
        return append(
                OrderedSequenceConditions.doesNotEndWith(asString(undesired), STRING_OPERATIONS)
        );
    }

    private static @Nullable String asString(final @Nullable CharSequence sequence) {
        return sequence == null ? null : sequence.toString();
    }

    /**
     * Checks if the supplied regular expression matches the subject. If the
     * regular expression is {@code null}, the condition always fails.
     * <p>
     * If the regular expression is invalid, evaluating this value throws a
     * {@link PatternSyntaxException}, whose message includes the regular
     * expression. If this value is secret, a {@link SecretEvaluationException}
     * that does not include it is thrown instead.
     * <p>
     * If part of the regular expression is a secret, quote it, so that its
     * characters are not treated as part of the syntax. For example:
     * <pre>{@code
     * secret(value(input)).matches("user:" + Pattern.quote(password));
     * }</pre>
     *
     * @param regex
     *         The regular expression to match.
     *
     * @return This value (fluent interface).
     */
    public StringValue matches(final @Nullable String regex) {
        return append(StringConditions.matches(regex));
    }

    /**
     * Checks if the supplied pattern matches the entire subject. This version
     * is useful if the pattern has flags, such as
     * {@link Pattern#CASE_INSENSITIVE}, or if the same pattern is used more
     * than once, since a pattern is only compiled when it is created.
     *
     * @param pattern
     *         The pattern to match. The condition fails if the pattern is
     *         {@code null}.
     *
     * @return This value (fluent interface).
     */
    public StringValue matches(final @Nullable Pattern pattern) {
        return append(StringConditions.matches(pattern));
    }

    /**
     * Checks if the supplied regular expression does not match the subject. If
     * the regular expression is {@code null}, the condition always fails.
     * <p>
     * If the regular expression is invalid, evaluating this value throws a
     * {@link PatternSyntaxException}, whose message includes the regular
     * expression. If this value is secret, a {@link SecretEvaluationException}
     * that does not include it is thrown instead.
     *
     * @param regex
     *         The regular expression to not match.
     *
     * @return This value (fluent interface).
     */
    public StringValue doesNotMatch(final @Nullable String regex) {
        return append(StringConditions.doesNotMatch(regex));
    }

    /**
     * Checks if the supplied pattern does not match the entire subject.
     *
     * @param pattern
     *         The pattern to not match. The condition fails if the pattern is
     *         {@code null}.
     *
     * @return This value (fluent interface).
     */
    public StringValue doesNotMatch(final @Nullable Pattern pattern) {
        return append(StringConditions.doesNotMatch(pattern));
    }

    /**
     * Checks if any part of the subject matches the supplied regular
     * expression. For example, {@code "The One Ring"} includes a match of
     * {@code "R[a-z]+"}. Unlike this condition, {@link #matches(String)} must
     * match the entire subject.
     * <p>
     * If the regular expression is invalid, evaluating this value throws a
     * {@link PatternSyntaxException}, whose message includes the regular
     * expression. If this value is secret, a {@link SecretEvaluationException}
     * that does not include it is thrown instead.
     *
     * @param regex
     *         The regular expression to find. The condition fails if the
     *         regular expression is {@code null}.
     *
     * @return This value (fluent interface).
     */
    public StringValue includesMatchOf(final @Nullable String regex) {
        return append(StringConditions.includesMatchOf(regex));
    }

    /**
     * Checks if any part of the subject matches the supplied pattern. Unlike
     * this condition, {@link #matches(Pattern)} must match the entire subject.
     *
     * @param pattern
     *         The pattern to find. The condition fails if the pattern is
     *         {@code null}.
     *
     * @return This value (fluent interface).
     */
    public StringValue includesMatchOf(final @Nullable Pattern pattern) {
        return append(StringConditions.includesMatchOf(pattern));
    }

    /**
     * Checks if no part of the subject matches the supplied regular
     * expression.
     * <p>
     * If the regular expression is invalid, evaluating this value throws a
     * {@link PatternSyntaxException}, whose message includes the regular
     * expression. If this value is secret, a {@link SecretEvaluationException}
     * that does not include it is thrown instead.
     *
     * @param regex
     *         The regular expression that should not be found. The condition
     *         fails if the regular expression is {@code null}.
     *
     * @return This value (fluent interface).
     */
    public StringValue excludesMatchOf(final @Nullable String regex) {
        return append(StringConditions.excludesMatchOf(regex));
    }

    /**
     * Checks if no part of the subject matches the supplied pattern.
     *
     * @param pattern
     *         The pattern that should not be found. The condition fails if the
     *         pattern is {@code null}.
     *
     * @return This value (fluent interface).
     */
    public StringValue excludesMatchOf(final @Nullable Pattern pattern) {
        return append(StringConditions.excludesMatchOf(pattern));
    }

    /**
     * Checks if the supplied argument equals the subject, ignoring case.
     *
     * @param other
     *         The string to match.
     *
     * @return This value (fluent interface).
     */
    public StringValue isCaseInsensitiveEqualTo(final @Nullable String other) {
        return append(caseInsensitiveEqualTo(other));
    }

    /**
     * Checks if the supplied argument does not equal the subject, ignoring
     * case.
     *
     * @param other
     *         The string that should not match.
     *
     * @return This value (fluent interface).
     */
    public StringValue isNotCaseInsensitiveEqualTo(final @Nullable String other) {
        return append(
                caseInsensitiveEqualTo(other).negated(ConditionName.of("isNotCaseInsensitiveEqualTo", other))
        );
    }

    /**
     * Checks if the subject includes the supplied character sequence, ignoring
     * case. For example, {@code "The One Ring"} includes {@code "ring"}. Case
     * is ignored in the same way as {@link String#equalsIgnoreCase(String)}.
     *
     * @param desired
     *         The desired character sequence. The condition fails if this
     *         character sequence is {@code null}.
     *
     * @return This value (fluent interface).
     *
     * @see #includes(CharSequence)
     */
    public StringValue includesIgnoringCase(final @Nullable CharSequence desired) {
        return append(StringConditions.includesIgnoringCase(asString(desired)));
    }

    /**
     * Checks if the subject excludes the supplied character sequence, ignoring
     * case. Case is ignored in the same way as
     * {@link String#equalsIgnoreCase(String)}.
     *
     * @param undesired
     *         The undesired character sequence. The condition passes if this
     *         character sequence is {@code null}.
     *
     * @return This value (fluent interface).
     *
     * @see #excludes(CharSequence)
     */
    public StringValue excludesIgnoringCase(final @Nullable CharSequence undesired) {
        return append(StringConditions.excludesIgnoringCase(asString(undesired)));
    }

    /**
     * Checks if the subject starts with the supplied character sequence,
     * ignoring case. For example, {@code "Gandalf the Grey"} starts with
     * {@code "gandalf"}. Case is ignored in the same way as
     * {@link String#equalsIgnoreCase(String)}.
     *
     * @param desired
     *         The desired character sequence. The condition fails if this
     *         character sequence is {@code null}.
     *
     * @return This value (fluent interface).
     *
     * @see #startsWith(CharSequence)
     */
    public StringValue startsWithIgnoringCase(final @Nullable CharSequence desired) {
        return append(StringConditions.startsWithIgnoringCase(asString(desired)));
    }

    /**
     * Checks if the subject does not start with the supplied character
     * sequence, ignoring case. Case is ignored in the same way as
     * {@link String#equalsIgnoreCase(String)}.
     *
     * @param undesired
     *         The undesired character sequence. The condition passes if this
     *         character sequence is {@code null}.
     *
     * @return This value (fluent interface).
     *
     * @see #doesNotStartWith(CharSequence)
     */
    public StringValue doesNotStartWithIgnoringCase(final @Nullable CharSequence undesired) {
        return append(StringConditions.doesNotStartWithIgnoringCase(asString(undesired)));
    }

    /**
     * Checks if the subject ends with the supplied character sequence, ignoring
     * case. For example, {@code "The One Ring"} ends with {@code "ring"}. Case
     * is ignored in the same way as {@link String#equalsIgnoreCase(String)}.
     *
     * @param desired
     *         The desired character sequence. The condition fails if this
     *         character sequence is {@code null}.
     *
     * @return This value (fluent interface).
     *
     * @see #endsWith(CharSequence)
     */
    public StringValue endsWithIgnoringCase(final @Nullable CharSequence desired) {
        return append(StringConditions.endsWithIgnoringCase(asString(desired)));
    }

    /**
     * Checks if the subject does not end with the supplied character sequence,
     * ignoring case. Case is ignored in the same way as
     * {@link String#equalsIgnoreCase(String)}.
     *
     * @param undesired
     *         The undesired character sequence. The condition passes if this
     *         character sequence is {@code null}.
     *
     * @return This value (fluent interface).
     *
     * @see #doesNotEndWith(CharSequence)
     */
    public StringValue doesNotEndWithIgnoringCase(final @Nullable CharSequence undesired) {
        return append(StringConditions.doesNotEndWithIgnoringCase(asString(undesired)));
    }

    private static Condition<String> caseInsensitiveEqualTo(final @Nullable String other) {
        return StringEqualityBuilder.equalTo(other)
                .ignoringCase()
                .name(ConditionName.of("isCaseInsensitiveEqualTo", other))
                .build();
    }

    private static final class StringOperations implements OrderedSequenceOperations<Character, String> {

        @Override
        public Observed<Character> lastElement(final String haystack, final @Nullable Character desired) {

            if (haystack.isEmpty()) {
                return Observed.missing();
            }
            else {
                return Observed.found(haystack.charAt(haystack.length() - 1));
            }
        }

        @Override
        public Observed<Character> atIndex(final String haystack, final int index, final @Nullable Character desired) {

            if (index >= 0 && index < haystack.length()) {
                return Observed.found(haystack.charAt(index));
            }
            else {
                return Observed.missing();
            }
        }

        @Override
        public int indexOf(final String haystack, final @Nullable Character needle) {

            if (needle == null) {
                return -1;
            }
            else {
                return haystack.indexOf(needle);
            }
        }

        @Override
        public int lastIndexOf(final String haystack, final @Nullable Character needle) {

            if (needle == null) {
                return -1;
            }
            else {
                return haystack.lastIndexOf(needle);
            }
        }

        @Override
        public int occurrences(final String haystack, final @Nullable Character needle) {

            if (needle == null) {
                return 0;
            }

            int count = 0;

            for (int i = 0; i < haystack.length(); i++) {
                if (haystack.charAt(i) == needle) {
                    count++;
                }
            }

            return count;
        }

        @Override
        public int size(final String haystack) {
            return haystack.length();
        }

        @Override
        public boolean includes(final String haystack, final @Nullable Character needle) {
            return indexOf(haystack, needle) >= 0;
        }

        @Override
        public Observed<Character> findFirstSatisfying(final String haystack, final Predicate<? super Character> predicate) {

            for (int i = 0; i < haystack.length(); i++) {

                final char element = haystack.charAt(i);

                if (predicate.test(element)) {
                    return Observed.found(element);
                }
            }

            return Observed.missing();
        }
    }

    private static final class StringOnStringOperations implements OrderedSequenceOperations<String, String> {

        @Override
        public Observed<String> lastElement(final String haystack, final @Nullable String desired) {

            final int length = lengthOf(desired);

            if (haystack.isEmpty() && length > 0) {
                return Observed.missing();
            }
            else {
                return Observed.found(haystack.substring(Math.max(haystack.length() - length, 0)));
            }
        }

        @Override
        public Observed<String> atIndex(final String haystack, final int index, final @Nullable String desired) {

            final int length = lengthOf(desired);

            // An empty sequence can be found at the end of the haystack (where index equals the length)
            if (index < 0 || index > haystack.length() || (index == haystack.length() && length > 0)) {
                return Observed.missing();
            }
            else {
                return Observed.found(haystack.substring(index, Math.min(index + length, haystack.length())));
            }
        }

        @Override
        public int indexOf(final String haystack, final @Nullable String needle) {

            if (needle == null) {
                return -1;
            }
            else {
                return haystack.indexOf(needle);
            }
        }

        @Override
        public int lastIndexOf(final String haystack, final @Nullable String needle) {

            if (needle == null) {
                return -1;
            }
            else {
                return haystack.lastIndexOf(needle);
            }
        }

        @Override
        public int occurrences(final String haystack, final @Nullable String needle) {

            if (needle == null) {
                return 0;
            }
            else if (needle.isEmpty()) {
                return haystack.length() + 1;
            }

            int count = 0;
            int index = haystack.indexOf(needle);

            while (index >= 0) {
                count++;
                index = haystack.indexOf(needle, index + needle.length());
            }

            return count;
        }

        @Override
        public int size(final String haystack) {
            return haystack.length();
        }

        @Override
        public boolean includes(final String haystack, final @Nullable String needle) {
            return indexOf(haystack, needle) >= 0;
        }

        /**
         * {@inheritDoc}
         * <p>
         * The elements of the haystack are its characters (consistent with
         * size), each tested as a single-character string.
         */
        @Override
        public Observed<String> findFirstSatisfying(final String haystack, final Predicate<? super String> predicate) {

            for (int i = 0; i < haystack.length(); i++) {

                final String element = String.valueOf(haystack.charAt(i));

                if (predicate.test(element)) {
                    return Observed.found(element);
                }
            }

            return Observed.missing();
        }

        /**
         * Obtains the length of the supplied desired value. A {@code null}
         * desired value is compared against a single character so that it is
         * reported as not matching the element at the index (rather than as an
         * empty match or an out-of-bounds index).
         *
         * @param desired
         *         The desired value.
         *
         * @return The length of the desired value, or 1 if the desired value is
         * {@code null}.
         */
        private static int lengthOf(final @Nullable String desired) {
            return desired == null ? 1 : desired.length();
        }
    }
}
