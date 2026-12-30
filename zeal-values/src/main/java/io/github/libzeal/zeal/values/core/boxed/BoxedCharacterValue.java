package io.github.libzeal.zeal.values.core.boxed;

import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder;
import io.github.libzeal.zeal.values.ObjectValue;

import java.util.function.Predicate;
import org.jspecify.annotations.Nullable;

/**
 * A value used to evaluate {@link Character}s.
 *
 * @author Justin Albano
 */
public final class BoxedCharacterValue extends ObjectValue<Character, BoxedCharacterValue> {

    // These conditions have no arguments, so every value shares them
    private static final Condition<Character> IS_LOWER_CASE =
            characterCondition("isLowerCase", "lower case", Character::isLowerCase);
    private static final Condition<Character> IS_UPPER_CASE =
            characterCondition("isUpperCase", "upper case", Character::isUpperCase);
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

    /**
     * Creates a new Character value.
     *
     * @param subject
     *         The desired subject.
     */
    public BoxedCharacterValue(final @Nullable Character subject) {
        super(subject, "Character value");
    }

    /**
     * Checks if the subject is lower case.
     *
     * @return This value (fluent interface).
     *
     * @see Character#isLowerCase(char)
     */
    public BoxedCharacterValue isLowerCase() {
        return append(IS_LOWER_CASE);
    }

    /**
     * Checks if the subject is upper case.
     *
     * @return This value (fluent interface).
     *
     * @see Character#isUpperCase(char)
     */
    public BoxedCharacterValue isUpperCase() {
        return append(IS_UPPER_CASE);
    }

    /**
     * Checks if the subject is a letter.
     *
     * @return This value (fluent interface).
     *
     * @see Character#isLetter(char)
     */
    public BoxedCharacterValue isLetter() {
        return append(IS_LETTER);
    }

    /**
     * Checks if the subject is not a letter.
     *
     * @return This value (fluent interface).
     *
     * @see Character#isLetter(char)
     */
    public BoxedCharacterValue isNotLetter() {
        return append(IS_NOT_LETTER);
    }

    /**
     * Checks if the subject is a digit.
     *
     * @return This value (fluent interface).
     *
     * @see Character#isDigit(char)
     */
    public BoxedCharacterValue isDigit() {
        return append(IS_DIGIT);
    }

    /**
     * Checks if the subject is not a digit.
     *
     * @return This value (fluent interface).
     *
     * @see Character#isDigit(char)
     */
    public BoxedCharacterValue isNotDigit() {
        return append(IS_NOT_DIGIT);
    }

    /**
     * Checks if the subject is a letter or a digit.
     *
     * @return This value (fluent interface).
     *
     * @see Character#isLetterOrDigit(char)
     */
    public BoxedCharacterValue isLetterOrDigit() {
        return append(IS_LETTER_OR_DIGIT);
    }

    /**
     * Checks if the subject is not a letter or a digit.
     *
     * @return This value (fluent interface).
     *
     * @see Character#isLetterOrDigit(char)
     */
    public BoxedCharacterValue isNotLetterOrDigit() {
        return append(IS_NOT_LETTER_OR_DIGIT);
    }

    /**
     * Checks if the subject is a whitespace.
     *
     * @return This value (fluent interface).
     *
     * @see Character#isWhitespace(char)
     */
    public BoxedCharacterValue isWhitespace() {
        return append(IS_WHITESPACE);
    }

    /**
     * Checks if the subject is not a whitespace.
     *
     * @return This value (fluent interface).
     *
     * @see Character#isWhitespace(char)
     */
    public BoxedCharacterValue isNotWhitespace() {
        return append(IS_NOT_WHITESPACE);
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
