package io.github.libzeal.zeal.logic.describe;

/**
 * Decides whether two different characters are treated as the same when
 * computing the difference between two strings, such as the same letter in a
 * different case.
 * <p>
 * Identical characters always match, so they are never passed to a matcher. For
 * example, a matcher that treats both kinds of slash as the same is:
 * <pre>{@code
 * CharacterMatcher slashes = (expected, actual) ->
 *         (expected == '/' && actual == '\\') || (expected == '\\' && actual == '/');
 * }</pre>
 * Each character of the expected string is compared with a single character of
 * the actual string, so a matcher cannot match text of different lengths, such
 * as {@code ß} and {@code ss}.
 *
 * @author Justin Albano
 * @see Description.Diff#between(String, String, CharacterMatcher)
 */
@FunctionalInterface
public interface CharacterMatcher {

    /**
     * Matches only identical characters.
     */
    CharacterMatcher EXACT = (expected, actual) -> false;

    /**
     * Matches characters that are the same apart from their case, using the
     * same rules as {@link String#equalsIgnoreCase(String)}.
     */
    CharacterMatcher IGNORING_CASE = (expected, actual) ->
            Character.toString(expected).equalsIgnoreCase(Character.toString(actual));

    /**
     * Checks if the supplied characters are treated as the same. This method is
     * only called if the supplied expected and actual do not match. Therefore,
     * implementations can assume that this matcher is only used to check if
     * non-identical characters match.
     *
     * @param expected
     *         The character (code point) of the expected string.
     * @param actual
     *         The character (code point) of the actual string.
     *
     * @return True if the characters are treated as the same; false otherwise.
     */
    boolean matches(int expected, int actual);
}
