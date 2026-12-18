package io.github.libzeal.zeal.logic.format.text;

import static java.util.Objects.requireNonNull;

/**
 * A line of a formatted difference (see {@link DiffFormatter}). The type of the
 * line denotes its role, so that the caller can add the field labels (such as
 * {@code Expected}) in front of the lines.
 *
 * @author Justin Albano
 */
sealed interface DiffLine
        permits DiffLine.Expected, DiffLine.Actual, DiffLine.Guide, DiffLine.Caption {

    /**
     * Obtains the text of the line, without any field label.
     *
     * @return The text of the line.
     */
    String text();

    /**
     * A line of the expected string.
     *
     * @param text
     *         The text of the line.
     */
    record Expected(String text) implements DiffLine {

        public Expected {
            requireNonNull(text);
        }
    }

    /**
     * A line of the actual string.
     *
     * @param text
     *         The text of the line.
     */
    record Actual(String text) implements DiffLine {

        public Actual {
            requireNonNull(text);
        }
    }

    /**
     * A line that marks the changes in the line above it.
     *
     * @param text
     *         The text of the line.
     */
    record Guide(String text) implements DiffLine {

        public Guide {
            requireNonNull(text);
        }
    }

    /**
     * A line counting what is not shown, such as
     * {@code (+240 characters, +3 diffs)}.
     *
     * @param text
     *         The text of the line.
     */
    record Caption(String text) implements DiffLine {

        public Caption {
            requireNonNull(text);
        }
    }
}
