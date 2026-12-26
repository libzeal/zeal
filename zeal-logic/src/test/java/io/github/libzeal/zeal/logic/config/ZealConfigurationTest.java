package io.github.libzeal.zeal.logic.config;

import io.github.libzeal.zeal.logic.format.EvaluationFormatter;
import io.github.libzeal.zeal.logic.format.text.DetailedTextEvaluationFormatter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ZealConfigurationTest {

    private static final EvaluationFormatter FORMATTER = evaluation -> "Mellon";

    @Test
    void whenDefaults_thenDetailedTextFormatterUsed() {
        assertInstanceOf(DetailedTextEvaluationFormatter.class, ZealConfiguration.defaults().evaluationFormatter());
    }

    @Test
    void givenFormatter_whenWithEvaluationFormatter_thenOnlyCopyIsChanged() {

        final ZealConfiguration defaults = ZealConfiguration.defaults();
        final ZealConfiguration changed = defaults.withEvaluationFormatter(FORMATTER);

        assertSame(FORMATTER, changed.evaluationFormatter());
        assertNotSame(FORMATTER, defaults.evaluationFormatter());
        assertSame(defaults, ZealConfiguration.defaults());
    }

    @Test
    void givenNullFormatter_whenWithEvaluationFormatter_thenExceptionThrown() {

        final ZealConfiguration defaults = ZealConfiguration.defaults();

        assertThrows(NullPointerException.class, () -> defaults.withEvaluationFormatter(null));
    }

    @Test
    void givenChange_whenWithEvaluation_thenOnlyEvaluationIsChanged() {

        final ZealConfiguration defaults = ZealConfiguration.defaults();
        final ZealConfiguration changed = defaults.withEvaluation(evaluation -> evaluation.withTimingOn());

        assertTrue(changed.evaluation().isTimingOn());
        assertSame(defaults.evaluationFormatter(), changed.evaluationFormatter());
        assertFalse(defaults.evaluation().isTimingOn());
    }

    @Test
    void givenChangeThatReturnsNull_whenWithEvaluation_thenExceptionThrown() {

        final ZealConfiguration defaults = ZealConfiguration.defaults();

        assertThrows(NullPointerException.class, () -> defaults.withEvaluation(evaluation -> null));
    }
}
