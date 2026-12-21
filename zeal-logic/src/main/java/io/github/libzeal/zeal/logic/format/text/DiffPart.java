package io.github.libzeal.zeal.logic.format.text;

import static java.util.Objects.requireNonNull;

/**
 * A part of a formatted diff (see {@link DiffFormatter}). Each part denotes
 * which of the two strings it shows, but not how it is labeled or where it is
 * placed, so that whoever displays the diff can label and arrange the parts.
 * <p>
 * There are three types of parts:
 * <ul>
 *     <li>{@link Expected}: shows the expected string</li>
 *     <li>{@link Actual}: shows the actual string</li>
 *     <li>{@link Combined}: shows both strings at once</li>
 * </ul>
 * A diff is made of one or more parts, in the order in which they are
 * displayed. For example, a formatter that marks changes with guidelines
 * returns an {@code Expected} and an {@code Actual} part for each line of the
 * diff. If the strings fit on a single line, the parts are:
 * <pre>{@code
 * Expected:  "Not all those who wander are lost."
 *                                ^
 * Actual:    "Not all those who wonder are lost."
 *                                ^
 * }</pre>
 * If the strings need two lines, a pair of parts is returned for each line, so
 * that the matching text of both strings stays together:
 * <pre>{@code
 * Expected:  "Not all those who wander
 *                                ^
 * Actual:    "Not all those who wonder
 *                                ^
 * Expected:  are lost."
 * Actual:    are lost."
 * }</pre>
 * A formatter that shows both strings on a single line instead returns a
 * single {@code Combined} part:
 * <pre>{@code
 * Combined:  "Not all those who w[a->o]nder are lost."
 * }</pre>
 * Since this interface is sealed, code that displays the parts can switch over
 * the types of parts, and the compiler checks that every type is handled.
 * For example, a part can be labeled by its type:
 * <pre>{@code
 * final String label = switch (part) {
 *     case DiffPart.Expected ignored -> "Expected";
 *     case DiffPart.Actual ignored -> "Actual";
 *     case DiffPart.Combined ignored -> "Difference";
 * };
 * }</pre>
 *
 * @author Justin Albano
 * @see DiffFormatter
 */
public sealed interface DiffPart {

    /**
     * Obtains the content of this part. The content includes anything that
     * explains the text, such as a guideline beneath it, and the caption that
     * counts what was left out (if any) at the end of the last part. The
     * content does not include a label, which is added by whoever displays the
     * part.
     *
     * @return The content of this part.
     */
    Block content();

    /**
     * A part that shows the expected string, or a line of it if the string is
     * too wide for a single line. For example, with guidelines:
     * <pre>{@code
     * "Not all those who wander are lost."
     *                     ^
     * }</pre>
     *
     * @param content
     *         The content of this part.
     */
    record Expected(Block content) implements DiffPart {

        /**
         * Creates a part that shows the expected string.
         *
         * @param content
         *         The content of this part.
         *
         * @throws NullPointerException
         *         The supplied content is {@code null}.
         */
        public Expected {
            requireNonNull(content);
        }
    }

    /**
     * A part that shows the actual string, or a line of it if the string is too
     * wide for a single line. For example, with guidelines:
     * <pre>{@code
     * "Not all those who wonder are lost."
     *                     ^
     * }</pre>
     * If the last part of a diff is an actual part, it also contains the
     * caption that counts what was left out (if any), such as
     * {@code (+14 characters, +1 diff)}.
     *
     * @param content
     *         The content of this part.
     */
    record Actual(Block content) implements DiffPart {

        /**
         * Creates a part that shows the actual string.
         *
         * @param content
         *         The content of this part.
         *
         * @throws NullPointerException
         *         The supplied content is {@code null}.
         */
        public Actual {
            requireNonNull(content);
        }
    }

    /**
     * A part that shows both strings at once, rather than each string
     * separately. For example, this shows the changed characters of both
     * strings next to each other:
     * <pre>{@code
     * "Not all those who w[a->o]nder are lost."
     * }</pre>
     * Neither of the formatters included with Zeal returns combined parts, but
     * a custom formatter can.
     *
     * @param content
     *         The content of this part.
     */
    record Combined(Block content) implements DiffPart {

        /**
         * Creates a part that shows both strings at once.
         *
         * @param content
         *         The content of this part.
         *
         * @throws NullPointerException
         *         The supplied content is {@code null}.
         */
        public Combined {
            requireNonNull(content);
        }
    }
}
