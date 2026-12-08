package io.github.libzeal.zeal.values.core.boxed;

import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.Names;
import io.github.libzeal.zeal.values.sdk.BaseValue;

import java.util.function.Predicate;
import org.jspecify.annotations.Nullable;

/**
 * A value used to evaluate {@link Character}s.
 *
 * @author Justin Albano
 */
public final class BoxedCharacterValue extends BaseValue<Character, BoxedCharacterValue> {

    private static final String IS_LOWER_CASE = "isLowerCase";
    private static final String IS_UPPER_CASE = "isUpperCase";
    private static final String IS_LETTER = "isLetter";
    private static final String IS_DIGIT = "isDigit";
    private static final String IS_LETTER_OR_DIGIT = "isLetterOrDigit";
    private static final String IS_WHITESPACE = "isWhitespace";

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
        return append(characterCondition(IS_LOWER_CASE, Character::isLowerCase));
    }

    /**
     * Checks if the subject is upper case.
     *
     * @return This value (fluent interface).
     *
     * @see Character#isUpperCase(char)
     */
    public BoxedCharacterValue isUpperCase() {
        return append(characterCondition(IS_UPPER_CASE, Character::isUpperCase));
    }

    /**
     * Checks if the subject is a letter.
     *
     * @return This value (fluent interface).
     *
     * @see Character#isLetter(char)
     */
    public BoxedCharacterValue isLetter() {
        return append(characterCondition(IS_LETTER, Character::isLetter));
    }

    /**
     * Checks if the subject is not a letter.
     *
     * @return This value (fluent interface).
     *
     * @see Character#isLetter(char)
     */
    public BoxedCharacterValue isNotLetter() {
        return append(characterCondition(IS_LETTER, Character::isLetter).negated(Names.of("isNotLetter")));
    }

    /**
     * Checks if the subject is a digit.
     *
     * @return This value (fluent interface).
     *
     * @see Character#isDigit(char)
     */
    public BoxedCharacterValue isDigit() {
        return append(characterCondition(IS_DIGIT, Character::isDigit));
    }

    /**
     * Checks if the subject is not a digit.
     *
     * @return This value (fluent interface).
     *
     * @see Character#isDigit(char)
     */
    public BoxedCharacterValue isNotDigit() {
        return append(characterCondition(IS_DIGIT, Character::isDigit).negated(Names.of("isNotDigit")));
    }

    /**
     * Checks if the subject is a letter or a digit.
     *
     * @return This value (fluent interface).
     *
     * @see Character#isLetterOrDigit(char)
     */
    public BoxedCharacterValue isLetterOrDigit() {
        return append(characterCondition(IS_LETTER_OR_DIGIT, Character::isLetterOrDigit));
    }

    /**
     * Checks if the subject is not a letter or a digit.
     *
     * @return This value (fluent interface).
     *
     * @see Character#isLetterOrDigit(char)
     */
    public BoxedCharacterValue isNotLetterOrDigit() {
        return append(characterCondition(IS_LETTER_OR_DIGIT, Character::isLetterOrDigit).negated(Names.of("isNotLetterOrDigit")));
    }

    /**
     * Checks if the subject is a whitespace.
     *
     * @return This value (fluent interface).
     *
     * @see Character#isWhitespace(char)
     */
    public BoxedCharacterValue isWhitespace() {
        return append(characterCondition(IS_WHITESPACE, Character::isWhitespace));
    }

    /**
     * Checks if the subject is not a whitespace.
     *
     * @return This value (fluent interface).
     *
     * @see Character#isWhitespace(char)
     */
    public BoxedCharacterValue isNotWhitespace() {
        return append(characterCondition(IS_WHITESPACE, Character::isWhitespace).negated(Names.of("isNotWhitespace")));
    }

    private Condition<Character> characterCondition(final String method, final Predicate<Character> test) {
        return expression(test)
                .name(Names.of(method))
                .expected(method)
                .build();
    }
}
