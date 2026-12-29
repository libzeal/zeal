package io.github.libzeal.zeal.report.formatter.text.layout;

import io.github.libzeal.zeal.report.formatter.text.block.Block;

import static java.util.Objects.requireNonNull;

/**
 * A part of a formatted diff (see {@link DiffFormatter}). Each part denotes
 * what it shows, but not how it is labeled or where it is placed, so that
 * whoever displays the diff can label and arrange the parts.
 * <p>
 * There are four types of parts:
 * <ul>
 *     <li>{@link Expected}: shows the expected string</li>
 *     <li>{@link Actual}: shows the actual string</li>
 *     <li>{@link Combined}: shows both strings at once</li>
 *     <li>{@link Changes}: summarizes the changes</li>
 * </ul>
 * A diff is made of one or more parts, in the order in which they are
 * displayed. For example, the {@link SplitDiffFormatter} returns an
 * {@code Expected}, an {@code Actual}, and a {@code Changes} part:
 * <pre>
 * Expected:  "Not all those who w[-a-]nder are lost."
 * Actual:    "Not all those who w{+o+}nder are lost."
 * Changes:   ~1
 * </pre>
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
 *     case DiffPart.Changes ignored -> "Changes";
 * };
 * }</pre>
 *
 * @author Justin Albano
 * @see DiffFormatter
 */
public sealed interface DiffPart {

    /**
     * Obtains the content of this part. The content includes anything that
     * explains the text, such as a caption that counts what was left out (if
     * any). The content does not include a label, which is added by whoever
     * displays the part.
     *
     * @return The content of this part.
     */
    Block content();

    /**
     * A part that shows the expected string, or a line of it if a formatter
     * splits the string across several parts. For example, with git bracket
     * markers:
     * <pre>
     * "Not all those who w[-a-]nder are lost."
     * </pre>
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
     * A part that shows the actual string, or a line of it if a formatter
     * splits the string across several parts. For example, with git bracket
     * markers:
     * <pre>
     * "Not all those who w{+o+}nder are lost."
     * </pre>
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
     * The formatter included with Zeal does not return combined parts, but a
     * custom formatter can.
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

    /**
     * A part that summarizes the changes between the strings, such as the
     * number of changed characters. For example, the
     * {@link SplitDiffFormatter} counts the changed, added, and removed
     * characters:
     * <pre>{@code
     * ~4, +1
     * }</pre>
     *
     * @param content
     *         The content of this part.
     */
    record Changes(Block content) implements DiffPart {

        /**
         * Creates a part that summarizes the changes.
         *
         * @param content
         *         The content of this part.
         *
         * @throws NullPointerException
         *         The supplied content is {@code null}.
         */
        public Changes {
            requireNonNull(content);
        }
    }
}
