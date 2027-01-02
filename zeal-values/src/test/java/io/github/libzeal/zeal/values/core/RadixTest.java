package io.github.libzeal.zeal.values.core;

import io.github.libzeal.zeal.logic.unary.Condition;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class RadixTest {

    private static final String ARABIC_ONE = "\u0661";
    private static final String FULL_WIDTH_ONE = "\uFF11";

    // -------------------------------------------------------------------------
    // isUnprefixed
    // -------------------------------------------------------------------------

    @ParameterizedTest
    @EnumSource(Radix.class)
    void givenDigitsOfOtherScripts_whenIsUnprefixed_thenFail(final Radix radix) {
        assertEquals(
                List.of("1"),
                passing(radix.isUnprefixed(), "1", ARABIC_ONE, FULL_WIDTH_ONE)
        );
    }

    @Test
    void givenEveryAsciiCharacter_whenIsUnprefixed_thenOnlyDigitsPass() {

        final String[] characters = Stream.iterate(0, character -> character < 128, character -> character + 1)
                .map(Character::toString)
                .toArray(String[]::new);

        assertEquals("0123456789ABCDEFabcdef", String.join("", passing(Radix.HEXADECIMAL.isUnprefixed(), characters)));
        assertEquals("01234567", String.join("", passing(Radix.OCTAL.isUnprefixed(), characters)));
        assertEquals("01", String.join("", passing(Radix.BINARY.isUnprefixed(), characters)));
    }

    // -------------------------------------------------------------------------
    // isPrefixed
    // -------------------------------------------------------------------------

    private static Stream<Arguments> prefixes() {
        return Stream.of(
                arguments(Radix.HEXADECIMAL, "0x"),
                arguments(Radix.OCTAL, "0"),
                arguments(Radix.BINARY, "0b")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("prefixes")
    void givenDigitsOfOtherScripts_whenIsPrefixed_thenFail(final Radix radix, final String prefix) {
        assertEquals(
                List.of(prefix + "1"),
                passing(radix.isPrefixed(), prefix + "1", prefix + ARABIC_ONE, prefix + FULL_WIDTH_ONE)
        );
    }

    // -------------------------------------------------------------------------
    // isLiteral
    // -------------------------------------------------------------------------

    private static Stream<Arguments> largestLiterals() {
        return Stream.of(
                arguments(Radix.HEXADECIMAL, "0x", Integer.toHexString(-1), Long.toHexString(-1)),
                arguments(Radix.OCTAL, "0", Integer.toOctalString(-1), Long.toOctalString(-1)),
                arguments(Radix.BINARY, "0b", Integer.toBinaryString(-1), Long.toBinaryString(-1))
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("largestLiterals")
    void givenLargestNumbers_whenIsLiteral_thenOnlyLargerNumbersFail(
            final Radix radix,
            final String prefix,
            final String largestInt,
            final String largestLong
    ) {

        final String zeros = prefix + "000_000";

        assertEquals(
                List.of(
                        prefix + largestInt,
                        zeros + largestInt,
                        prefix + largestInt + "0L",
                        prefix + largestLong + "L",
                        zeros + largestLong + "L"
                ),
                passing(
                        radix.isLiteral(),
                        prefix + largestInt,
                        zeros + largestInt,
                        prefix + largestInt + "0",
                        prefix + largestInt + "0L",
                        prefix + largestLong,
                        prefix + largestLong + "L",
                        zeros + largestLong + "L",
                        prefix + largestLong + "0L"
                )
        );
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private static List<String> passing(final Condition<String> condition, final String... subjects) {
        return Stream.of(subjects)
                .filter(subject -> condition.bind(subject).evaluate(defaults()).isTrue())
                .toList();
    }
}
