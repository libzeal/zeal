package io.github.libzeal.zeal.logic.evaluation;

import static java.util.Objects.requireNonNull;

// TODO Review generated documentation
/**
 * A description of a value in a rationale, such as the expected or actual
 * value of an evaluation. A description records what was captured about the
 * value, independently of how it is formatted, so that each evaluation
 * formatter can decide how much of it to show (and how to show what was left
 * out).
 * <p>
 * Every description has a plain-text form, which formatters can use when they
 * do not handle a specific kind of description.
 *
 * @author Justin Albano
 */
public sealed interface Description permits Description.Text {

    /**
     * Creates a textual description containing the supplied text in full.
     *
     * @param text
     *         The text of the description.
     *
     * @return A textual description containing the supplied text, with nothing
     * omitted.
     *
     * @throws NullPointerException
     *         The supplied text is {@code null}.
     */
    static Text of(final String text) {
        return new Text(text, 0);
    }

    /**
     * Obtains the plain-text form of the description.
     *
     * @return The plain-text form of the description.
     */
    String text();

    // TODO Review generated documentation
    /**
     * A textual description of a value, such as the string representation of
     * an object. If the value was abnormally large when it was captured, the
     * text is cut short, ending with an ellipsis, and the number of characters
     * left out is recorded, so that formatters can report it.
     *
     * @param text
     *         The captured text.
     * @param omitted
     *         The number of characters left out of the text when it was
     *         captured ({@code 0} if the text is complete).
     */
    record Text(String text, int omitted) implements Description {

        /**
         * Creates a textual description.
         *
         * @param text
         *         The captured text.
         * @param omitted
         *         The number of characters left out of the text when it was
         *         captured ({@code 0} if the text is complete).
         *
         * @throws NullPointerException
         *         The supplied text is {@code null}.
         * @throws IllegalArgumentException
         *         The supplied number of omitted characters is negative.
         */
        public Text {

            requireNonNull(text);

            if (omitted < 0) {
                throw new IllegalArgumentException("Omitted characters must not be negative: " + omitted);
            }
        }

        /**
         * Checks if any characters were left out of the text when it was
         * captured.
         *
         * @return True if characters were left out; false otherwise.
         */
        public boolean isTruncated() {
            return omitted > 0;
        }
    }
}
