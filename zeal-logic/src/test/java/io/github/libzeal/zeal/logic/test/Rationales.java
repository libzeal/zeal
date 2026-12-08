package io.github.libzeal.zeal.logic.test;

import io.github.libzeal.zeal.logic.evaluation.Description;
import io.github.libzeal.zeal.logic.evaluation.SimpleRationale;
import org.jspecify.annotations.Nullable;

public final class Rationales {

    private Rationales() {
    }

    public static SimpleRationale rationale(
            final String expected,
            final String actual,
            final @Nullable String hint
    ) {
        return rationale(expected, null, actual, hint, null);
    }

    public static SimpleRationale rationale(
            final String expected,
            final @Nullable String negatedExpected,
            final String actual,
            final @Nullable String hint,
            final @Nullable String negatedHint
    ) {
        return new SimpleRationale(
                Description.of(expected),
                negatedExpected == null ? null : Description.of(negatedExpected),
                Description.of(actual),
                hint,
                negatedHint
        );
    }
}
