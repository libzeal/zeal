package io.github.libzeal.zeal.values.core;

import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder;
import io.github.libzeal.zeal.values.BaseValue;
import org.jspecify.annotations.Nullable;

import java.util.function.Predicate;

/**
 * A value used to evaluate {@link Character}s.
 *
 * @author Justin Albano
 */
public final class CharacterValue extends BaseValue<Character, CharacterValue>
        implements ComparableLike<Character, CharacterValue> {

    private static final char LAST_ASCII_CHARACTER = 127;

    // These conditions have no arguments, so every value shares them
    private static final Condition<Character> IS_LOWER_CASE =
            characterCondition("isLowerCase", "lower case", Character::isLowerCase);
    private static final Condition<Character> IS_NOT_LOWER_CASE = IS_LOWER_CASE.negated(ConditionName.of("isNotLowerCase"));
    private static final Condition<Character> IS_UPPER_CASE =
            characterCondition("isUpperCase", "upper case", Character::isUpperCase);
    private static final Condition<Character> IS_NOT_UPPER_CASE = IS_UPPER_CASE.negated(ConditionName.of("isNotUpperCase"));
    private static final Condition<Character> IS_LETTER =
            characterCondition("isLetter", "a letter", Character::isLetter);
    private static final Condition<Character> IS_NOT_LETTER = IS_LETTER.negated(ConditionName.of("isNotLetter"));
    private static final Condition<Character> IS_DIGIT =
            characterCondition("isDigit", "a digit", Character::isDigit);
    private static final Condition<Character> IS_NOT_DIGIT = IS_DIGIT.negated(ConditionName.of("isNotDigit"));
    private static final Condition<Character> IS_LETTER_OR_DIGIT =
            characterCondition("isLetterOrDigit", "a letter or digit", Character::isLetterOrDigit);
    private static final Condition<Character> IS_NOT_LETTER_OR_DIGIT = IS_LETTER_OR_DIGIT.negated(ConditionName.of("isNotLetterOrDigit"));
    private static final Condition<Character> IS_WHITESPACE =
            characterCondition("isWhitespace", "whitespace", Character::isWhitespace);
    private static final Condition<Character> IS_NOT_WHITESPACE = IS_WHITESPACE.negated(ConditionName.of("isNotWhitespace"));
    private static final Condition<Character> IS_ASCII =
            characterCondition("isAscii", "an ASCII character", CharacterValue::isAscii);
    private static final Condition<Character> IS_NOT_ASCII = IS_ASCII.negated(ConditionName.of("isNotAscii"));
    private static final Condition<Character> IS_CONTROL =
            characterCondition("isControl", "a control character", Character::isISOControl);
    private static final Condition<Character> IS_NOT_CONTROL = IS_CONTROL.negated(ConditionName.of("isNotControl"));
    private static final Condition<Character> IS_PRINTABLE =
            characterCondition("isPrintable", "a printable character", CharacterValue::isPrintable);
    private static final Condition<Character> IS_NOT_PRINTABLE = IS_PRINTABLE.negated(ConditionName.of("isNotPrintable"));

    /**
     * Creates a new Character value.
     *
     * @param subject
     *         The desired subject.
     */
    public CharacterValue(final @Nullable Character subject) {
        super(subject, "Character value");
    }

    /**
     * Checks if the subject is lower case.
     *
     * @return This value (fluent interface).
     *
     * @see Character#isLowerCase(char)
     */
    public CharacterValue isLowerCase() {
        return append(IS_LOWER_CASE);
    }

    /**
     * Checks if the subject is not lower case. This condition passes if the
     * subject has no case, such as a digit.
     *
     * @return This value (fluent interface).
     *
     * @see Character#isLowerCase(char)
     */
    public CharacterValue isNotLowerCase() {
        return append(IS_NOT_LOWER_CASE);
    }

    /**
     * Checks if the subject is upper case.
     *
     * @return This value (fluent interface).
     *
     * @see Character#isUpperCase(char)
     */
    public CharacterValue isUpperCase() {
        return append(IS_UPPER_CASE);
    }

    /**
     * Checks if the subject is not upper case. This condition passes if the
     * subject has no case, such as a digit.
     *
     * @return This value (fluent interface).
     *
     * @see Character#isUpperCase(char)
     */
    public CharacterValue isNotUpperCase() {
        return append(IS_NOT_UPPER_CASE);
    }

    /**
     * Checks if the subject is a letter.
     *
     * @return This value (fluent interface).
     *
     * @see Character#isLetter(char)
     */
    public CharacterValue isLetter() {
        return append(IS_LETTER);
    }

    /**
     * Checks if the subject is not a letter.
     *
     * @return This value (fluent interface).
     *
     * @see Character#isLetter(char)
     */
    public CharacterValue isNotLetter() {
        return append(IS_NOT_LETTER);
    }

    /**
     * Checks if the subject is a digit.
     *
     * @return This value (fluent interface).
     *
     * @see Character#isDigit(char)
     */
    public CharacterValue isDigit() {
        return append(IS_DIGIT);
    }

    /**
     * Checks if the subject is not a digit.
     *
     * @return This value (fluent interface).
     *
     * @see Character#isDigit(char)
     */
    public CharacterValue isNotDigit() {
        return append(IS_NOT_DIGIT);
    }

    /**
     * Checks if the subject is a letter or a digit.
     *
     * @return This value (fluent interface).
     *
     * @see Character#isLetterOrDigit(char)
     */
    public CharacterValue isLetterOrDigit() {
        return append(IS_LETTER_OR_DIGIT);
    }

    /**
     * Checks if the subject is not a letter or a digit.
     *
     * @return This value (fluent interface).
     *
     * @see Character#isLetterOrDigit(char)
     */
    public CharacterValue isNotLetterOrDigit() {
        return append(IS_NOT_LETTER_OR_DIGIT);
    }

    /**
     * Checks if the subject is a whitespace.
     *
     * @return This value (fluent interface).
     *
     * @see Character#isWhitespace(char)
     */
    public CharacterValue isWhitespace() {
        return append(IS_WHITESPACE);
    }

    /**
     * Checks if the subject is not a whitespace.
     *
     * @return This value (fluent interface).
     *
     * @see Character#isWhitespace(char)
     */
    public CharacterValue isNotWhitespace() {
        return append(IS_NOT_WHITESPACE);
    }

    /**
     * Checks if the subject is an ASCII character, which is a character from 0
     * through 127.
     *
     * @return This value (fluent interface).
     */
    public CharacterValue isAscii() {
        return append(IS_ASCII);
    }

    /**
     * Checks if the subject is not an ASCII character, which is a character
     * from 0 through 127.
     *
     * @return This value (fluent interface).
     */
    public CharacterValue isNotAscii() {
        return append(IS_NOT_ASCII);
    }

    private static boolean isAscii(final char character) {
        return character <= LAST_ASCII_CHARACTER;
    }

    /**
     * Checks if the subject is a control character, such as a tab or a line
     * break.
     *
     * @return This value (fluent interface).
     *
     * @see Character#isISOControl(char)
     */
    public CharacterValue isControl() {
        return append(IS_CONTROL);
    }

    /**
     * Checks if the subject is not a control character, such as a tab or a line
     * break.
     *
     * @return This value (fluent interface).
     *
     * @see Character#isISOControl(char)
     */
    public CharacterValue isNotControl() {
        return append(IS_NOT_CONTROL);
    }

    /**
     * Checks if the subject is a printable character, which includes letters,
     * digits, punctuation, symbols, accents, and spaces.
     *
     * @return This value (fluent interface).
     */
    public CharacterValue isPrintable() {
        return append(IS_PRINTABLE);
    }

    /**
     * Checks if the subject is not a printable character. Control characters,
     * invisible formatting characters, line and paragraph separators, private
     * use characters, unassigned characters, and either half of a surrogate
     * pair (such as an emoji) are not printable.
     *
     * @return This value (fluent interface).
     */
    public CharacterValue isNotPrintable() {
        return append(IS_NOT_PRINTABLE);
    }

    private static boolean isPrintable(final char character) {
        return switch (Character.getType(character)) {
            case Character.CONTROL,
                 Character.FORMAT,
                 Character.SURROGATE,
                 Character.PRIVATE_USE,
                 Character.UNASSIGNED,
                 Character.LINE_SEPARATOR,
                 Character.PARAGRAPH_SEPARATOR -> false;
            default -> true;
        };
    }

    private static Condition<Character> characterCondition(
            final String method,
            final String description,
            final Predicate<Character> test
    ) {
        return ConditionBuilder.of(test)
                .name(ConditionName.of(method))
                .expected(description)
                .negatedExpected("not " + description)
                .build();
    }
}
