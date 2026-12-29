package io.github.libzeal.zeal.report.describe;

import org.jspecify.annotations.Nullable;

import java.time.Duration;

/**
 * A utility class used to format durations, such as seconds.
 *
 * @author Justin Albano
 */
public final class DurationFormatter {

    private static final Duration ONE_MINUTE = Duration.ofMinutes(1);
    private static final long NANOS_PER_MICRO = 1_000;
    private static final long NANOS_PER_MILLI = 1_000_000;
    private static final long NANOS_PER_SECOND = 1_000_000_000;

    private DurationFormatter() {
    }

    /**
     * Formats the supplied duration as a string.
     * <p>
     * Durations under one minute are rounded to three significant figures and
     * displayed in the largest unit that keeps the value at or above one:
     * nanoseconds ({@code ns}), microseconds ({@code us}), milliseconds
     * ({@code ms}), or seconds ({@code s}). Trailing zeros are removed. The
     * duration is rounded before the unit is selected, so a duration that
     * rounds up into the next unit is displayed in that unit. For example:
     * <ul>
     *     <li>{@code 123ns} is displayed as {@code 123ns}</li>
     *     <li>{@code 9,100ns} is displayed as {@code 9.1us}</li>
     *     <li>{@code 4,526,800ns} is displayed as {@code 4.53ms}</li>
     *     <li>{@code 999,600ns} is displayed as {@code 1ms}, not
     *     {@code 1000us}</li>
     *     <li>{@code 1,500ms} is displayed as {@code 1.5s}</li>
     * </ul>
     * <p>
     * Durations of one minute or more are displayed as whole hours, minutes,
     * and seconds, omitting any part that is zero and discarding fractions of
     * a second (e.g., {@code 1h 1m 1s}, {@code 1m}).
     * <p>
     * A zero duration is displayed as {@code 0ns}.
     *
     * @param duration
     *         The duration to format.
     *
     * @return The formatted duration, or an empty string if the supplied
     * duration is {@code null} or negative.
     */
    public static String format(final @Nullable Duration duration) {

        if (duration == null || duration.isNegative()) {
            return "";
        }

        if (duration.compareTo(ONE_MINUTE) < 0) {
            return formatSubMinute(duration);
        }

        return formatMinutesOrMore(duration);
    }

    private static String formatSubMinute(final Duration duration) {

        final long nanos = roundedToThreeSignificantFigures(duration.toNanos());

        if (nanos < NANOS_PER_MICRO) {
            return inUnit(nanos, 1, 0, "ns");
        }
        else if (nanos < NANOS_PER_MILLI) {
            return inUnit(nanos, NANOS_PER_MICRO, 3, "us");
        }
        else if (nanos < NANOS_PER_SECOND) {
            return inUnit(nanos, NANOS_PER_MILLI, 6, "ms");
        }
        else {
            return inUnit(nanos, NANOS_PER_SECOND, 9, "s");
        }
    }

    /**
     * Rounds half up, keeping three significant figures, such as 12,345 to
     * 12,300 and 99,950 to 100,000.
     *
     * @param nanos
     *         The nanoseconds to round.
     *
     * @return The rounded nanoseconds.
     */
    private static long roundedToThreeSignificantFigures(final long nanos) {

        long scale = 1;

        while (nanos / scale >= 1_000) {
            scale *= 10;
        }

        return scale == 1 ? nanos : (nanos + scale / 2) / scale * scale;
    }

    /**
     * Formats the supplied nanoseconds in a unit of the supplied size (the
     * supplied power of ten), without trailing zeros, such as 12,300
     * nanoseconds as 12.3us.
     *
     * @param nanos
     *         The nanoseconds to format.
     * @param nanosPerUnit
     *         The number of nanoseconds in the unit.
     * @param digits
     *         The power of ten of the number of nanoseconds in the unit, which
     *         is the most digits that the fraction can have.
     * @param unit
     *         The symbol of the unit.
     *
     * @return The formatted duration.
     */
    private static String inUnit(final long nanos, final long nanosPerUnit, final int digits, final String unit) {

        final long whole = nanos / nanosPerUnit;
        long fraction = nanos % nanosPerUnit;

        if (fraction == 0) {
            return whole + unit;
        }

        int fractionDigits = digits;

        while (fraction % 10 == 0) {
            fraction /= 10;
            fractionDigits--;
        }

        final String fractionText = Long.toString(fraction);

        return whole + "." + "0".repeat(fractionDigits - fractionText.length()) + fractionText + unit;
    }

    private static String formatMinutesOrMore(final Duration duration) {

        final StringBuilder builder = new StringBuilder();
        final long hoursPart = duration.toHours();
        final long minutesPart = duration.toMinutesPart();
        final long secondsPart = duration.toSecondsPart();

        if (hoursPart > 0) {
            builder.append(hoursPart)
                    .append("h ");
        }

        if (minutesPart > 0) {
            builder.append(minutesPart)
                    .append("m ");
        }

        if (secondsPart > 0) {
            builder.append(secondsPart)
                    .append("s ");
        }

        return builder.toString().trim();
    }
}
