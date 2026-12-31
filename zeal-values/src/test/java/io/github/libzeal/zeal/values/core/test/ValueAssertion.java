package io.github.libzeal.zeal.values.core.test;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Assertions;

public class ValueAssertion<T> {

    private final Evaluation eval;

    public ValueAssertion(Evaluation eval) {
        this.eval = eval;
    }

    public void assertStateIs(boolean expected) {
        Assertions.assertEquals(expected, eval.isTrue(), "Result is incorrect (" + eval.name().toString() + ")");
    }

    public void assertNameIs(String name) {
        Assertions.assertEquals(name, eval.name().toString(), "Name is incorrect");
    }

    public void assertExpectedIs(String expected) {
        Assertions.assertEquals(expected, eval.rationale().expected().toString(), "Expected value is incorrect (" + eval.name().toString() + ")");
    }

    public void assertCompoundExpectedValue(final String expected) {
        assertExpectedIs(expected);
    }

    public void assertActualIs(String actual) {
        Assertions.assertEquals(actual, eval.rationale().actual().toString(), "Actual value is incorrect (" + eval.name().toString() + ")");
    }

    public void assertCompoundActualValueIs(final int trueCount, final int falseCount, final int skippedCount) {
        final String skipped = skippedCount > 0 ? ", " + skippedCount + " skipped" : "";

        assertActualIs(trueCount + " passed, " + falseCount + " failed" + skipped);
    }

    public void assertHintIs(final @Nullable String hint) {
        Assertions.assertEquals(hint, eval.rationale().hint().map(Description::toString).orElse(null), "Hint is incorrect (" + eval.name().toString() + ")");
    }
}
