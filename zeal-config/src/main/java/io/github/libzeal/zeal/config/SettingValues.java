package io.github.libzeal.zeal.config;

/**
 * Turns the text of a setting into a value. An invalid text is rejected using
 * an {@link IllegalArgumentException} that explains what was expected, so these
 * methods can be called directly by a {@link SettingHandler}.
 *
 * @author Justin Albano
 */
public final class SettingValues {

    private SettingValues() {
    }

    /**
     * Obtains the value of a setting that is either on or off. Only
     * {@code true} and {@code false} are allowed, in lowercase.
     *
     * @param value
     *         The text of the setting.
     *
     * @return True if the text is {@code true}; false if it is {@code false}.
     *
     * @throws IllegalArgumentException
     *         The text is neither {@code true} nor {@code false}.
     */
    public static boolean parseBoolean(final String value) {
        return switch (value) {
            case "true" -> true;
            case "false" -> false;
            default ->
                    throw new IllegalArgumentException("Expected true or false, but was '" + value + "'");
        };
    }

    /**
     * Obtains the value of a setting that is a whole number of at least 1.
     *
     * @param value
     *         The text of the setting.
     *
     * @return The number.
     *
     * @throws IllegalArgumentException
     *         The text is not a whole number, or the number is less than 1 or
     *         too large for an {@code int}.
     */
    public static int parsePositiveNumber(final String value) {

        final int number;

        try {
            number = Integer.parseInt(value);
        }
        catch (final NumberFormatException e) {
            throw new IllegalArgumentException(expectedPositiveNumber(value), e);
        }

        if (number < 1) {
            throw new IllegalArgumentException(expectedPositiveNumber(value));
        }

        return number;
    }

    private static String expectedPositiveNumber(final String value) {
        return "Expected a whole number that is at least 1, but was '" + value + "'";
    }
}
