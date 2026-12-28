package io.github.libzeal.zeal.logic.config;

import io.github.libzeal.zeal.logic.format.EvaluationFormatter;
import io.github.libzeal.zeal.logic.format.text.DetailedTextEvaluationFormatter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ZealConfigurationTest {

    private static final EvaluationFormatter FORMATTER = (evaluation, output) -> "Mellon";

    @AfterEach
    void tearDown() {
        ZealConfiguration.update(configuration -> ZealConfiguration.defaults());
    }

    @Test
    void givenUpdate_whenCurrent_thenChanged() {

        ZealConfiguration.update(configuration -> configuration.withEvaluationFormatter(FORMATTER));

        assertSame(FORMATTER, ZealConfiguration.current().evaluationFormatter());
    }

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
    void givenChange_whenWithOutput_thenOnlyOutputIsChanged() {

        final ZealConfiguration defaults = ZealConfiguration.defaults().withEvaluationFormatter(FORMATTER);
        final ZealConfiguration changed = defaults.withOutput(output -> output.withColorOn());

        assertTrue(changed.output().isColorOn());
        assertSame(FORMATTER, changed.evaluationFormatter());
        assertEquals(defaults.evaluation(), changed.evaluation());
        assertFalse(defaults.output().isColorOn());
    }

    @Test
    void givenOutput_whenOtherSettingsChanged_thenOutputKept() {

        final ZealConfiguration colored = ZealConfiguration.defaults().withOutput(output -> output.withColorOn());

        assertTrue(colored.withEvaluation(evaluation -> evaluation.withTimingOn()).output().isColorOn());
        assertTrue(colored.withEvaluationFormatter(FORMATTER).output().isColorOn());
    }

    @Test
    void givenChangeThatReturnsNull_whenWithOutput_thenExceptionThrown() {

        final ZealConfiguration defaults = ZealConfiguration.defaults();

        assertThrows(NullPointerException.class, () -> defaults.withOutput(output -> null));
    }

    @Test
    void givenChangeThatReturnsNull_whenWithEvaluation_thenExceptionThrown() {

        final ZealConfiguration defaults = ZealConfiguration.defaults();

        assertThrows(NullPointerException.class, () -> defaults.withEvaluation(evaluation -> null));
    }
}
