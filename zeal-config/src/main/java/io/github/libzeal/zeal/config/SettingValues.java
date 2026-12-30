package io.github.libzeal.zeal.config;

public final class SettingValues {

    private SettingValues() {
    }

    public static boolean parseBoolean(final String value) {
        return switch (value) {
            case "true" -> true;
            case "false" -> false;
            default -> throw new IllegalArgumentException("Expected true or false, but was '" + value + "'");
        };
    }

    public static int parsePositiveNumber(final String value) {

        final String error = "Expected a whole number that is at least 1, but was '" + value + "'";

        try {
            final int number = Integer.parseInt(value);

            if (number < 1) {
                throw new IllegalArgumentException(error);
            }

            return number;
        }
        catch (final NumberFormatException e) {
            throw new IllegalArgumentException(error, e);
        }
    }
}
