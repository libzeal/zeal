package io.github.libzeal.zeal.report.describe;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.Duration;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class DurationFormatterTest {

    private static Stream<Arguments> durations() {
        return Stream.of(
                arguments(Duration.ofHours(1), "1h"),
                arguments(
                        Duration.ofHours(1)
                                .plus(Duration.ofMinutes(1))
                                .plus(Duration.ofSeconds(1))
                                .plus(Duration.ofMillis(1))
                                .plus(Duration.ofNanos(1001)),
                        "1h 1m 1s"
                ),
                arguments(Duration.ofMinutes(1), "1m"),
                arguments(
                        Duration.ofMinutes(1)
                                .plus(Duration.ofSeconds(1))
                                .plus(Duration.ofMillis(1))
                                .plus(Duration.ofNanos(1001)),
                        "1m 1s"
                ),
                arguments(Duration.ofSeconds(1), "1s"),
                arguments(Duration.ofSeconds(1).plus(Duration.ofMillis(1)).plus(Duration.ofNanos(1001)), "1s"),
                arguments(Duration.ofMillis(1), "1ms"),
                arguments(Duration.ofMillis(1).plus(Duration.ofNanos(1001)), "1ms"),
                arguments(Duration.ofNanos(1000), "1us"),
                arguments(Duration.ofNanos(1001), "1us"),
                arguments(Duration.ofNanos(1), "1ns"),
                arguments(Duration.ZERO, "0ns"),
                arguments(Duration.ofNanos(123), "123ns"),
                arguments(Duration.ofNanos(12_345), "12.3us"),
                arguments(Duration.ofNanos(9_100), "9.1us"),
                arguments(Duration.ofNanos(4_526_800), "4.53ms"),
                arguments(Duration.ofMillis(1_500), "1.5s"),
                arguments(Duration.ofNanos(9_996), "10us"),
                arguments(Duration.ofNanos(999_600), "1ms"),
                arguments(Duration.ofNanos(999), "999ns"),
                arguments(Duration.ofNanos(-168), "")
        );
    }

    @ParameterizedTest(name = "{0}: {1}")
    @MethodSource("durations")
    void givenDuration_whenFormat_thenTextIsCorrect(final Duration duration, final String text) {
        assertEquals(text, DurationFormatter.format(duration));
    }

    @Test
    void givenNullDuration_whenFormat_thenEmptyStringReturned() {
        assertEquals("", DurationFormatter.format(null));
    }
}
