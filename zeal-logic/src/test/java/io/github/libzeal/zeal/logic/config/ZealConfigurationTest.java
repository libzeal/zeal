package io.github.libzeal.zeal.logic.config;

import io.github.libzeal.zeal.logic.format.EvaluationFormatter;
import io.github.libzeal.zeal.logic.format.text.DetailedTextEvaluationFormatter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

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
}
