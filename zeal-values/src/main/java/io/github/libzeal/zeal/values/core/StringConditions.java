package io.github.libzeal.zeal.values.core;

import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder.Context;
import io.github.libzeal.zeal.logic.unary.Conditions;
import io.github.libzeal.zeal.logic.unary.Statement;
import org.jspecify.annotations.Nullable;

import java.util.HexFormat;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.IntPredicate;
import java.util.function.Predicate;
import java.util.regex.Pattern;

import static java.util.Objects.requireNonNull;

/**
 * Creates the conditions of a {@link StringValue} that are specific to text,
 * such as checking its letters, its lines, or whether it matches a regular
 * expression.
 *
 * @author Justin Albano
 */
final class StringConditions {

    private static final String NULL_REGEX = "Cannot match using a (null) regular expression";
    private static final String EMPTY = "Subject is empty";
    private static final int LAST_ASCII_CHARACTER = 127;

    // These conditions have no arguments, so every value shares them
    private static final Condition<String> IS_UPPER_CASE =
            letterCase("isUpperCase", "upper case", Character::isUpperCase, Character::isLowerCase);
    private static final Condition<String> IS_NOT_UPPER_CASE = IS_UPPER_CASE.negated(ConditionName.of("isNotUpperCase"));
    private static final Condition<String> IS_LOWER_CASE =
            letterCase("isLowerCase", "lower case", Character::isLowerCase, Character::isUpperCase);
    private static final Condition<String> IS_NOT_LOWER_CASE = IS_LOWER_CASE.negated(ConditionName.of("isNotLowerCase"));
    private static final Condition<String> IS_ASCII =
            everyCharacter("isAscii", "ASCII", "an ASCII character", character -> character <= LAST_ASCII_CHARACTER);
    private static final Condition<String> IS_NOT_ASCII = IS_ASCII.negated(ConditionName.of("isNotAscii"));
    private static final Condition<String> IS_HEXADECIMAL =
            notEmptyAndEveryCharacter("isHexadecimal", "hexadecimal", "a hexadecimal digit", HexFormat::isHexDigit);
    private static final Condition<String> IS_NOT_HEXADECIMAL = IS_HEXADECIMAL.negated(ConditionName.of("isNotHexadecimal"));
    private static final Condition<String> INCLUDES_ONLY_DIGITS =
            notEmptyAndEveryCharacter("includesOnlyDigits", "only digits", "a digit", Character::isDigit);
    private static final Condition<String> DOES_NOT_INCLUDE_ONLY_DIGITS =
            INCLUDES_ONLY_DIGITS.negated(ConditionName.of("doesNotIncludeOnlyDigits"));
    private static final Condition<String> INCLUDES_ONLY_LETTERS =
            notEmptyAndEveryCharacter("includesOnlyLetters", "only letters", "a letter", Character::isLetter);
    private static final Condition<String> DOES_NOT_INCLUDE_ONLY_LETTERS =
            INCLUDES_ONLY_LETTERS.negated(ConditionName.of("doesNotIncludeOnlyLetters"));
    private static final Condition<String> INCLUDES_ONLY_LETTERS_OR_DIGITS = notEmptyAndEveryCharacter(
            "includesOnlyLettersOrDigits",
            "only letters or digits",
            "a letter or digit",
            Character::isLetterOrDigit
    );
    private static final Condition<String> DOES_NOT_INCLUDE_ONLY_LETTERS_OR_DIGITS =
            INCLUDES_ONLY_LETTERS_OR_DIGITS.negated(ConditionName.of("doesNotIncludeOnlyLettersOrDigits"));
    private static final Condition<String> IS_SINGLE_LINE = ConditionBuilder.observing(StringConditions::indexOfLineBreak)
            .passesIf(index -> index == -1)
            .name(ConditionName.of("isSingleLine"))
            .expected("no line breaks")
            .negatedExpected("at least one line break")
            .actualValue(Context::subject)
            .hint(context -> Statement.of("Line break found at index ").value(context.observed()))
            .explanation("Subject has no line breaks")
            .build();
    private static final Condition<String> IS_NOT_SINGLE_LINE = IS_SINGLE_LINE.negated(ConditionName.of("isNotSingleLine"));
    private static final Condition<String> HAS_SURROUNDING_WHITESPACE = ConditionBuilder.observing(Surrounding::of)
            .passesIf(surrounding -> surrounding != Surrounding.NONE)
            .name(ConditionName.of("hasSurroundingWhitespace"))
            .expected("surrounding whitespace")
            .negatedExpected("no surrounding whitespace")
            .actualValue(Context::subject)
            .hint(context -> Statement.of(context.observed().description()))
            .explanation(context -> Statement.of(context.observed().description()))
            .build();
    private static final Condition<String> DOES_NOT_HAVE_SURROUNDING_WHITESPACE =
            HAS_SURROUNDING_WHITESPACE.negated(ConditionName.of("doesNotHaveSurroundingWhitespace"));

    private StringConditions() {
    }

    // -------------------------------------------------------------------------
    // Characters
    // -------------------------------------------------------------------------

    static Condition<String> isUpperCase() {
        return IS_UPPER_CASE;
    }

    static Condition<String> isNotUpperCase() {
        return IS_NOT_UPPER_CASE;
    }

    static Condition<String> isLowerCase() {
        return IS_LOWER_CASE;
    }

    static Condition<String> isNotLowerCase() {
        return IS_NOT_LOWER_CASE;
    }

    static Condition<String> isAscii() {
        return IS_ASCII;
    }

    static Condition<String> isNotAscii() {
        return IS_NOT_ASCII;
    }

    static Condition<String> isHexadecimal() {
        return IS_HEXADECIMAL;
    }

    static Condition<String> isNotHexadecimal() {
        return IS_NOT_HEXADECIMAL;
    }

    static Condition<String> includesOnlyDigits() {
        return INCLUDES_ONLY_DIGITS;
    }

    static Condition<String> doesNotIncludeOnlyDigits() {
        return DOES_NOT_INCLUDE_ONLY_DIGITS;
    }

    static Condition<String> includesOnlyLetters() {
        return INCLUDES_ONLY_LETTERS;
    }

    static Condition<String> doesNotIncludeOnlyLetters() {
        return DOES_NOT_INCLUDE_ONLY_LETTERS;
    }

    static Condition<String> includesOnlyLettersOrDigits() {
        return INCLUDES_ONLY_LETTERS_OR_DIGITS;
    }

    static Condition<String> doesNotIncludeOnlyLettersOrDigits() {
        return DOES_NOT_INCLUDE_ONLY_LETTERS_OR_DIGITS;
    }

    private record Found(int index, String character) {

        private static Optional<Found> first(final String subject, final IntPredicate test) {

            int index = 0;

            while (index < subject.length()) {

                // A character outside the basic plane, such as an emoji, is made
                // of two chars, so it is tested as a single code point
                final int character = subject.codePointAt(index);

                if (test.test(character)) {
                    return Optional.of(new Found(index, Character.toString(character)));
                }

                index += Character.charCount(character);
            }

            return Optional.empty();
        }

        private Statement isNot(final String description) {
            return Statement.of("'").value(character).literal("' at index ").value(index).literal(" is not " + description);
        }
    }

    private static Condition<String> letterCase(
            final String method,
            final String description,
            final IntPredicate isDesired,
            final IntPredicate isOpposite
    ) {
        return ConditionBuilder.observing((String s) -> LetterCase.of(s, isDesired, isOpposite))
                .passesIf(LetterCase::isOnlyDesired)
                .name(ConditionName.of(method))
                .expected(description)
                .negatedExpected("not " + description)
                .actualValue(Context::subject)
                .hint(context -> context.observed()
                        .opposite()
                        .map(found -> found.isNot(description))
                        .orElseGet(() -> Statement.of("Subject has no " + description + " letters")))
                .explanation("Every letter that has a case is " + description)
                .build();
    }

    private record LetterCase(
            Optional<Found> desired, Optional<Found> opposite
    ) {

        private static LetterCase of(
                final String subject,
                final IntPredicate isDesired,
                final IntPredicate isOpposite
        ) {
            return new LetterCase(
                    Found.first(subject, isDesired),
                    Found.first(subject, character -> isOpposite.test(character) || Character.isTitleCase(character))
            );
        }

        private boolean isOnlyDesired() {
            return desired.isPresent() && opposite.isEmpty();
        }
    }

    private static Condition<String> everyCharacter(
            final String method,
            final String description,
            final String character,
            final IntPredicate test
    ) {
        return characters(method, description, character, subject -> firstOther(subject, character, test));
    }

    private static Condition<String> notEmptyAndEveryCharacter(
            final String method,
            final String description,
            final String character,
            final IntPredicate test
    ) {
        return characters(
                method,
                description,
                character,
                subject -> subject.isEmpty() ? Optional.of(Statement.of(EMPTY)) : firstOther(subject, character, test)
        );
    }

    private static Optional<Statement> firstOther(
            final String subject,
            final String character,
            final IntPredicate test
    ) {
        return Found.first(subject, test.negate()).map(found -> found.isNot(character));
    }

    private static Condition<String> characters(
            final String method,
            final String description,
            final String character,
            final Function<String, Optional<Statement>> findProblem
    ) {
        return ConditionBuilder.observing(findProblem)
                .passesIf(Optional::isEmpty)
                .name(ConditionName.of(method))
                .expected(description)
                .negatedExpected("not " + description)
                .actualValue(Context::subject)
                .hint(context -> context.observed().orElseGet(Statement::empty))
                .explanation("Every character is " + character)
                .build();
    }

    // -------------------------------------------------------------------------
    // Layout
    // -------------------------------------------------------------------------

    static Condition<String> isSingleLine() {
        return IS_SINGLE_LINE;
    }

    static Condition<String> isNotSingleLine() {
        return IS_NOT_SINGLE_LINE;
    }

    static Condition<String> hasSurroundingWhitespace() {
        return HAS_SURROUNDING_WHITESPACE;
    }

    static Condition<String> doesNotHaveSurroundingWhitespace() {
        return DOES_NOT_HAVE_SURROUNDING_WHITESPACE;
    }

    static Condition<String> hasLineCountOf(final int count) {

        final String lineCount = "line count ";

        return ConditionBuilder.observing((String s) -> s.lines().count())
                .passesIf(observed -> observed == count)
                .name(ConditionName.of("hasLineCountOf", count))
                .expected(Statement.of(lineCount + "= ").value(count))
                .negatedExpected(Statement.of(lineCount + "!= ").value(count))
                .actual(context -> Statement.of(lineCount + "= ").value(context.observed()))
                .build();
    }

    static Condition<String> doesNotHaveLineCountOf(final int count) {
        return hasLineCountOf(count).negated(ConditionName.of("doesNotHaveLineCountOf", count));
    }

    private static int indexOfLineBreak(final String subject) {

        for (int i = 0; i < subject.length(); i++) {

            final char character = subject.charAt(i);

            if (character == '\n' || character == '\r') {
                return i;
            }
        }

        return -1;
    }

    private enum Surrounding {

        NONE("Subject does not start or end with whitespace"),
        START("Subject starts with whitespace"),
        END("Subject ends with whitespace"),
        BOTH("Subject starts and ends with whitespace");

        private final String description;

        Surrounding(final String description) {
            this.description = description;
        }

        private static Surrounding of(final String subject) {

            if (subject.isEmpty()) {
                return NONE;
            }

            final boolean isAtStart = Character.isWhitespace(subject.charAt(0));
            final boolean isAtEnd = Character.isWhitespace(subject.charAt(subject.length() - 1));

            if (isAtStart) {
                return isAtEnd ? BOTH : START;
            }

            return isAtEnd ? END : NONE;
        }

        private String description() {
            return description;
        }
    }

    // -------------------------------------------------------------------------
    // Regular expressions
    // -------------------------------------------------------------------------

    static Condition<String> matches(final @Nullable String regex) {
        return matches(regex, subject -> subject.matches(requireNonNull(regex)));
    }

    static Condition<String> matches(final @Nullable Pattern pattern) {
        return matches(pattern, subject -> requireNonNull(pattern).matcher(subject).matches());
    }

    private static Condition<String> matches(final @Nullable Object regex, final Predicate<String> test) {

        final ConditionName name = ConditionName.of("matches", regex);

        if (regex == null) {
            return Conditions.fail(name, NULL_REGEX);
        }

        return ConditionBuilder.of(test)
                .name(name)
                .expected(Statement.of("matches[").value(regex).literal("]"))
                .hint(Statement.of("Subject does not match '")
                        .value(regex)
                        .literal("' (the regex must match the entire string)"))
                .explanation(Statement.of("Subject matches '").value(regex).literal("'"))
                .build();
    }

    static Condition<String> doesNotMatch(final @Nullable String regex) {
        return negated(ConditionName.of("doesNotMatch", regex), regex, matches(regex));
    }

    static Condition<String> doesNotMatch(final @Nullable Pattern pattern) {
        return negated(ConditionName.of("doesNotMatch", pattern), pattern, matches(pattern));
    }

    private static Condition<String> negated(
            final ConditionName name,
            final @Nullable Object regex,
            final Condition<String> condition
    ) {
        // Nothing can be matched using a null expression, so the negation also
        // fails
        return regex == null ? Conditions.fail(name, NULL_REGEX) : condition.negated(name);
    }

    static Condition<String> includesMatchOf(final @Nullable String regex) {
        // The expression is compiled by the check, as it is when matching the
        // entire subject
        return includesMatchOf(regex, subject -> Match.first(Pattern.compile(requireNonNull(regex)), subject));
    }

    static Condition<String> includesMatchOf(final @Nullable Pattern pattern) {
        return includesMatchOf(pattern, subject -> Match.first(requireNonNull(pattern), subject));
    }

    private static Condition<String> includesMatchOf(
            final @Nullable Object regex,
            final Function<String, Optional<Match>> find
    ) {

        final ConditionName name = ConditionName.of("includesMatchOf", regex);

        if (regex == null) {
            return Conditions.fail(name, NULL_REGEX);
        }

        return ConditionBuilder.observing(find)
                .passesIf(Optional::isPresent)
                .name(name)
                .expected(Statement.of(name))
                .negatedExpected(Statement.of(ConditionName.of("excludesMatchOf", regex)))
                .actualValue(Context::subject)
                .hint(Statement.of("Nothing in subject matches '").value(regex).literal("'"))
                .explanation(context -> context.observed()
                        .map(match -> match.describe(regex))
                        .orElseGet(Statement::empty))
                .build();
    }

    static Condition<String> excludesMatchOf(final @Nullable String regex) {
        return negated(ConditionName.of("excludesMatchOf", regex), regex, includesMatchOf(regex));
    }

    static Condition<String> excludesMatchOf(final @Nullable Pattern pattern) {
        return negated(ConditionName.of("excludesMatchOf", pattern), pattern, includesMatchOf(pattern));
    }

    private record Match(int index, String text) {

        private static Optional<Match> first(final Pattern pattern, final String subject) {
            return pattern.matcher(subject)
                    .results()
                    .findFirst()
                    .map(result -> new Match(result.start(), result.group()));
        }

        private Statement describe(final Object regex) {
            return Statement.of("'")
                    .value(text)
                    .literal("' at index ")
                    .value(index)
                    .literal(" matches '")
                    .value(regex)
                    .literal("'");
        }
    }

    // -------------------------------------------------------------------------
    // Ignoring case
    // -------------------------------------------------------------------------

    static Condition<String> includesIgnoringCase(final @Nullable String desired) {

        final ConditionName name = ConditionName.of("includesIgnoringCase", desired);

        return ConditionBuilder.observing((String s) -> indexOfIgnoringCase(s, desired))
                .passesIf(index -> index > -1)
                .name(name)
                .expected(Statement.of(name))
                .negatedExpected(Statement.of(ConditionName.of("excludesIgnoringCase", desired)))
                .actualValue(Context::subject)
                .hint(Statement.of("Subject does not include '").value(desired).literal("', ignoring case"))
                .explanation(context -> Statement.of("'")
                        .value(desired)
                        .literal("' found at index ")
                        .value(context.observed())
                        .literal(", ignoring case"))
                .build();
    }

    static Condition<String> excludesIgnoringCase(final @Nullable String undesired) {
        return includesIgnoringCase(undesired).negated(ConditionName.of("excludesIgnoringCase", undesired));
    }

    private static int indexOfIgnoringCase(final String subject, final @Nullable String desired) {

        if (desired == null) {
            return -1;
        }

        for (int i = 0; i <= subject.length() - desired.length(); i++) {
            if (isAt(subject, i, desired)) {
                return i;
            }
        }

        return -1;
    }

    private static boolean isAt(final String subject, final int index, final String desired) {
        return subject.regionMatches(true, index, desired, 0, desired.length());
    }

    static Condition<String> startsWithIgnoringCase(final @Nullable String desired) {
        return boundary(
                "startsWithIgnoringCase",
                "start",
                desired,
                subject -> desired != null && isAt(subject, 0, desired)
        );
    }

    static Condition<String> doesNotStartWithIgnoringCase(final @Nullable String undesired) {
        return startsWithIgnoringCase(undesired)
                .negated(ConditionName.of("doesNotStartWithIgnoringCase", undesired));
    }

    static Condition<String> endsWithIgnoringCase(final @Nullable String desired) {
        return boundary(
                "endsWithIgnoringCase",
                "end",
                desired,
                subject -> desired != null && isAt(subject, subject.length() - desired.length(), desired)
        );
    }

    static Condition<String> doesNotEndWithIgnoringCase(final @Nullable String undesired) {
        return endsWithIgnoringCase(undesired)
                .negated(ConditionName.of("doesNotEndWithIgnoringCase", undesired));
    }

    private static Condition<String> boundary(
            final String method,
            final String verb,
            final @Nullable String desired,
            final Predicate<String> test
    ) {

        final Statement with = Statement.of(" with '").value(desired).literal("', ignoring case");

        return ConditionBuilder.of(test)
                .name(ConditionName.of(method, desired))
                .expected(Statement.of(verb + "s").append(with))
                .negatedExpected(Statement.of("does not " + verb).append(with))
                .hint(Statement.of("Subject does not " + verb).append(with))
                .explanation(Statement.of("Subject " + verb + "s").append(with))
                .build();
    }
}
