package io.github.libzeal.zeal.values.core.test;

import io.github.libzeal.zeal.logic.describe.Description;
import org.jspecify.annotations.Nullable;

/**
 * Describes values as text, for use in the expected text of tests.
 */
public final class Described {

    private Described() {
    }

    public static String described(final @Nullable Object value) {
        return Description.of(value).toString();
    }
}
