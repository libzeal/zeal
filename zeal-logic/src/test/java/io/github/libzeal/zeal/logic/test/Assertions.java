package io.github.libzeal.zeal.logic.test;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.Rationale;
import io.github.libzeal.zeal.logic.evaluation.TerminalEvaluation;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class Assertions {

    public static void assertRationaleEquals(final Rationale rationale, final String expected, final String actual) {
        assertEquals(expected, rationale.expected().toString());
        assertEquals(actual, rationale.actual().toString());
        assertFalse(rationale.hint().isPresent());
    }

    public static void assertRationaleEquals(
            final Rationale rationale, final String expected, final String actual,
            final String hint
    ) {

        final Optional<Description> actualHint = rationale.hint();

        assertEquals(expected, rationale.expected().toString());
        assertEquals(actual, rationale.actual().toString());
        assertTrue(actualHint.isPresent());
        assertEquals(hint, actualHint.get().toString());
    }

    public static void assertDepthFirstTraversalIsTerminal(final Evaluation evaluation) {
        assertTrue(
                evaluation instanceof TerminalEvaluation,
                "Expected evaluation to be terminal. Was: " + evaluation.getClass()
        );
    }
}
