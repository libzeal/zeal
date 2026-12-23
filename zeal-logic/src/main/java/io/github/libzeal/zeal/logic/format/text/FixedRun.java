package io.github.libzeal.zeal.logic.format.text;

import static java.util.Objects.requireNonNull;

/**
 * Text that is shown exactly as given, never escaped or broken. It counts all
 * of its count if it is not shown, and nothing if it is, unless it is always
 * counted.
 *
 * @param text
 *         The text, which must not hold a character that is escaped.
 * @param count
 *         How much of the value the run stands for.
 * @param isAlwaysCounted
 *         True if the run counts all of its count even if it is shown; false if
 *         it counts only if it is not shown.
 *
 * @author Justin Albano
 */
record FixedRun(
        String text,
        int count,
        boolean isAlwaysCounted
) implements Run {

    FixedRun {

        requireNonNull(text);
        Counts.requireNotNegative(count);

        if (!Escaper.isEscaped(text)) {
            throw new IllegalArgumentException(
                    "Fixed text must not hold a character that is escaped: " + text);
        }
    }
}
