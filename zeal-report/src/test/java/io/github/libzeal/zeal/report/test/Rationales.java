package io.github.libzeal.zeal.report.test;

import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import io.github.libzeal.zeal.logic.describe.Description.Text;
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
                Text.of(expected),
                negatedExpected == null ? null : Text.of(negatedExpected),
                Text.of(actual),
                hint == null ? null : Phrase.of(hint),
                negatedHint == null ? null : Phrase.of(negatedHint)
        );
    }
}
