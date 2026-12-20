package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.util.Truncation;

/**
 * A horizontal line above or below the title of a {@link Heading}. A rule can
 * be an exact text, as wide as the title, or as wide as the space available:
 * <pre>{@code
 * Rule.of("~~*~~")      ->  ~~*~~
 * Rule.matching("-")    ->  -----------
 * Rule.full("=")        ->  ==============================
 * }</pre>
 * A rule never makes a heading wider than the space available: a rule that is
 * too wide is cut.
 *
 * @author Justin Albano
 */
@FunctionalInterface
public interface Rule {
    
    /**
     * Renders this rule as a single line. A custom rule can be written as a
     * lambda. For example, this rule is half as wide as the title:
     * <pre>{@code
     * final Rule half = (titleWidth, width) -> "-".repeat(titleWidth / 2);
     * }</pre>
     *
     * @param titleWidth
     *         The width of the title, after it is shortened to fit.
     * @param width
     *         The width available to the heading, which is at least 1.
     *
     * @return The text of the rule. The heading cuts the rule if it is too
     * wide.
     */
    String render(int titleWidth, int width);

    /**
     * Creates a rule with exactly the supplied text.
     *
     * @param text
     *         The text of the entire rule (e.g., "-----").
     *
     * @return The rule.
     *
     * @throws NullPointerException
     *         The supplied text is {@code null}.
     * @throws IllegalArgumentException
     *         The supplied text is empty.
     */
    static Rule of(final String text) {

        final String rule = requireText(text);

        return (titleWidth, width) -> rule;
    }

    /**
     * Creates a rule that repeats the supplied pattern an exact number of
     * times. For example, {@code Rule.repeat("=-", 3)} is {@code =-=-=-}.
     *
     * @param pattern
     *         The pattern to repeat (e.g., "-" or "=-").
     * @param count
     *         The number of times to repeat the pattern.
     *
     * @return The rule.
     *
     * @throws NullPointerException
     *         The supplied pattern is {@code null}.
     * @throws IllegalArgumentException
     *         The supplied pattern is empty or the supplied count is less than
     *         1.
     */
    static Rule repeat(final String pattern, final int count) {

        if (count < 1) {
            throw new IllegalArgumentException(
                    "A rule must be repeated at least once, but the count was "
                            + count);
        }

        return of(pattern.repeat(count));
    }

    /**
     * Creates a rule that repeats the supplied pattern until it is as wide as
     * the title. If the title is shortened to fit, so is the rule.
     *
     * @param pattern
     *         The pattern to repeat (e.g., "-" or "=-").
     *
     * @return The rule.
     *
     * @throws NullPointerException
     *         The supplied pattern is {@code null}.
     * @throws IllegalArgumentException
     *         The supplied pattern is empty.
     */
    static Rule matching(final String pattern) {

        final String repeated = requireText(pattern);

        return (titleWidth, width) -> repeatTo(repeated, titleWidth);
    }

    /**
     * Creates a rule that repeats the supplied pattern until it uses all of the
     * width available.
     *
     * @param pattern
     *         The pattern to repeat (e.g., "=" or "=-").
     *
     * @return The rule.
     *
     * @throws NullPointerException
     *         The supplied pattern is {@code null}.
     * @throws IllegalArgumentException
     *         The supplied pattern is empty.
     */
    static Rule full(final String pattern) {

        final String repeated = requireText(pattern);

        return (titleWidth, width) -> repeatTo(repeated, width);
    }

    private static String requireText(final String text) {

        if (text.isEmpty()) {
            throw new IllegalArgumentException(
                    "A rule requires at least one character");
        }

        return TextLayout.escape(text);
    }

    private static String repeatTo(final String pattern, final int width) {

        if (width == 0) {
            return "";
        }

        final int count = width / pattern.length() + 1;

        return Truncation.cut(pattern.repeat(count), width);
    }
}
