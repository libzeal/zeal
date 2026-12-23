package io.github.libzeal.zeal.logic.format.text;

import static java.util.Objects.requireNonNull;

/**
 * Text that flows onto as many lines as it needs, breaking at its spaces (or
 * after a semicolon). Its text will be escaped when rendered.
 *
 * @param text
 *         The text.
 * @param keepsSpaces
 *         True if the spaces at a break start the next line; false if they are
 *         dropped.
 * @param count
 *         How much of the value the run stands for.
 *
 * @author Justin Albano
 */
record FlowingRun(
        String text,
        boolean keepsSpaces,
        int count
) implements Run {

    FlowingRun {
        requireNonNull(text);
        Counts.requireNotNegative(count);
    }
}
