package io.github.libzeal.zeal.values.core;

import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder.Context;
import io.github.libzeal.zeal.logic.unary.Statement;

import java.util.HexFormat;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Function;

import static java.util.Objects.requireNonNull;

enum Radix {

    HEXADECIMAL("Hexadecimal", "a", "0x", 4),
    OCTAL("Octal", "an", "0", 3),
    BINARY("Binary", "a", "0b", 1);

    private static final char UNDERSCORE = '_';

    private final String prefix;
    private final int bitsPerDigit;
    private final String digit;

    // These conditions have no arguments, so every value shares them
    private final Condition<String> isUnprefixed;
    private final Condition<String> isNotUnprefixed;
    private final Condition<String> isPrefixed;
    private final Condition<String> isNotPrefixed;
    private final Condition<String> isLiteral;
    private final Condition<String> isNotLiteral;

    Radix(final String name, final String article, final String prefix, final int bitsPerDigit) {

        final String adjective = name.toLowerCase(Locale.ROOT);
        final String literal = article + " " + adjective + " literal";

        this.prefix = prefix;
        this.bitsPerDigit = bitsPerDigit;
        this.digit = article + " " + adjective + " digit";
        this.isUnprefixed = StringConditions.notEmptyAndEveryCharacter("is" + name, adjective, digit, this::isDigit);
        this.isNotUnprefixed = isUnprefixed.negated(ConditionName.of("isNot" + name));
        this.isPrefixed = condition(
                "isPrefixed" + name,
                adjective + " with the prefix " + prefix,
                subject -> Statement.of("Every character after the prefix is " + digit),
                this::findProblemOfPrefixed
        );
        this.isNotPrefixed = isPrefixed.negated(ConditionName.of("isNotPrefixed" + name));
        this.isLiteral = condition(
                "is" + name + "Literal",
                literal,
                subject -> Statement.of("Subject is " + literal + " that fits in " + (isLong(subject) ? "a long" : "an int")),
                this::findProblemOfLiteral
        );
        this.isNotLiteral = isLiteral.negated(ConditionName.of("isNot" + name + "Literal"));
    }

    private static Condition<String> condition(
            final String method,
            final String expected,
            final Function<String, Statement> explanation,
            final Function<String, Optional<Statement>> findProblem
    ) {
        return ConditionBuilder.observing(findProblem)
                .passesIf(Optional::isEmpty)
                .name(ConditionName.of(method))
                .expected(expected)
                .negatedExpected("not " + expected)
                .actualValue(Context::subject)
                .hint(context -> context.observed().orElseGet(Statement::empty))
                .explanation(context -> explanation.apply(requireNonNull(context.subject())))
                .build();
    }

    private static boolean isLong(final String subject) {
        return subject.endsWith("L") || subject.endsWith("l");
    }

    Condition<String> isUnprefixed() {
        return isUnprefixed;
    }

    Condition<String> isNotUnprefixed() {
        return isNotUnprefixed;
    }

    Condition<String> isPrefixed() {
        return isPrefixed;
    }

    Condition<String> isNotPrefixed() {
        return isNotPrefixed;
    }

    Condition<String> isLiteral() {
        return isLiteral;
    }

    Condition<String> isNotLiteral() {
        return isNotLiteral;
    }

    private boolean isDigit(final int character) {
        // Digits from other languages are not accepted
        return HexFormat.isHexDigit(character) && HexFormat.fromHexDigit(character) < 1 << bitsPerDigit;
    }

    private Optional<Statement> findProblemOfPrefixed(final String subject) {
        return findProblemOfPrefix(subject, subject.length())
                .or(() -> StringConditions.firstOther(subject, prefix.length(), digit, this::isDigit));
    }

    private Optional<Statement> findProblemOfPrefix(final String subject, final int end) {

        if (subject.isEmpty()) {
            return Optional.of(StringConditions.emptySubject());
        }
        else if (!subject.regionMatches(true, 0, prefix, 0, prefix.length())) {
            return Optional.of(Statement.of("Subject does not start with the prefix " + prefix));
        }
        else if (end == prefix.length()) {
            return Optional.of(Statement.of("Subject has no digits after the prefix " + prefix));
        }

        return Optional.empty();
    }

    private Optional<Statement> findProblemOfLiteral(final String subject) {

        final boolean isLong = isLong(subject);
        final int end = isLong ? subject.length() - 1 : subject.length();
        final String digits = subject.substring(0, end);

        return findProblemOfPrefix(subject, end)
                .or(() -> StringConditions.firstOther(
                        digits,
                        prefix.length(),
                        digit,
                        character -> character == UNDERSCORE || isDigit(character)
                ))
                .or(() -> findMisplacedUnderscore(digits))
                .or(() -> findProblemOfSize(digits, isLong));
    }

    private Optional<Statement> findMisplacedUnderscore(final String digits) {

        // The octal prefix is a digit, so it can be followed by an underscore
        final boolean isPrefixDigit = prefix.length() == 1;
        final int first = prefix.length();
        final int last = digits.length() - 1;

        if (!isPrefixDigit && digits.charAt(first) == UNDERSCORE) {
            return Optional.of(misplacedUnderscore(first));
        }
        else if (digits.charAt(last) == UNDERSCORE) {
            return Optional.of(misplacedUnderscore(last));
        }

        return Optional.empty();
    }

    private static Statement misplacedUnderscore(final int index) {
        return Statement.of("'_' at index ").value(index).literal(" is not between two digits");
    }

    private Optional<Statement> findProblemOfSize(final String digits, final boolean isLong) {

        final long bits = bitsOf(digits);

        if (bits > Long.SIZE) {
            return Optional.of(Statement.of("Subject does not fit in a long"));
        }
        else if (bits > Integer.SIZE && !isLong) {
            return Optional.of(Statement.of("Subject does not fit in an int (add an L to the end to make it a long)"));
        }

        return Optional.empty();
    }

    private long bitsOf(final String digits) {

        long bits = 0;

        for (int i = prefix.length(); i < digits.length(); i++) {

            final char character = digits.charAt(i);

            if (character == UNDERSCORE) {
                continue;
            }

            // Leading zeros use no bits
            bits += bits == 0 ?
                    Integer.SIZE - Integer.numberOfLeadingZeros(HexFormat.fromHexDigit(character)) :
                    bitsPerDigit;
        }

        return bits;
    }
}
