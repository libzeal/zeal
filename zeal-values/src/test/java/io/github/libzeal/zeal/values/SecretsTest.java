package io.github.libzeal.zeal.values;

import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.evaluation.CompoundEvaluation;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.SecretEvaluationException;
import io.github.libzeal.zeal.logic.operator.Operators;
import io.github.libzeal.zeal.logic.unary.UnaryExpression;
import io.github.libzeal.zeal.report.formatter.FormatConfiguration;
import io.github.libzeal.zeal.report.formatter.text.TextFormatter;
import io.github.libzeal.zeal.values.core.StringValue;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.regex.PatternSyntaxException;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static io.github.libzeal.zeal.values.Secrets.secret;
import static io.github.libzeal.zeal.values.Values.value;
import static org.junit.jupiter.api.Assertions.*;

class SecretsTest {

    private static final String PASSWORD = "mellon";

    private static String format(final Evaluation evaluation) {
        return new TextFormatter().format(evaluation, FormatConfiguration.defaults()).text();
    }

    // ------------------------------------------------------------------------
    // Marking
    // ------------------------------------------------------------------------

    @Test
    void givenValue_whenSecret_thenSameValueObtained() {

        final StringValue value = value(PASSWORD);

        assertFalse(value.isSecret());
        assertSame(value, secret(value));
        assertTrue(value.isSecret());
        assertEquals(PASSWORD, value.subject());
    }

    @Test
    void givenNullValue_whenSecret_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> secret((StringValue) null));
    }

    @Test
    void givenSecret_whenSecret_thenStillSecret() {
        assertTrue(secret(secret(value(PASSWORD)).isNotBlank()).isSecret());
    }

    @Test
    void givenValueWithChecks_whenSecret_thenExceptionThrown() {

        final StringValue value = value(PASSWORD).isNotBlank();

        final PossibleSecretLeakException exception =
                assertThrows(PossibleSecretLeakException.class, () -> secret(value));

        assertTrue(exception.getMessage().contains("secret(value(password)).isNotBlank()"));
        assertFalse(exception.getMessage().contains(PASSWORD));
        assertFalse(value.isSecret());
    }

    // ------------------------------------------------------------------------
    // Evaluation
    // ------------------------------------------------------------------------

    @Test
    void givenFailedCheck_whenFormat_thenOnlyWordingShown() {

        final String report = format(secret(value(PASSWORD)).isNotNull().isEqualTo("friend").startsWith("m").evaluate(defaults()));

        assertTrue(report.contains("[F] String value: (secret)"), report);
        assertTrue(report.contains("isEqualTo[(secret)]"), report);
        assertTrue(report.contains("startsWith[(secret)] (skipped)"), report);
        assertFalse(report.contains(PASSWORD), report);
        assertFalse(report.contains("friend"), report);
        assertFalse(report.matches("(?s).*\\(\\d+[a-z]+\\).*"), report);
    }

    @Test
    void givenNull_whenFormat_thenNullShown() {
        assertTrue(format(secret(value((String) null)).isNotBlank().evaluate(defaults())).contains("String value: (null)"));
    }

    @Test
    void givenLabel_whenFormat_thenLabelShown() {

        final CompoundEvaluation evaluation =
                secret(value(PASSWORD)).satisfies("is strong", p -> p.length() < 20).evaluate(defaults());

        assertEquals("satisfies[is strong]", evaluation.evaluated().getFirst().name().toString());
    }

    @Test
    void givenSecret_whenEvaluateInGroup_thenOnlyOtherValuesTimed() {

        final CompoundEvaluation evaluation = Operators.and(
                value("Frodo").isNotBlank(),
                secret(value(PASSWORD)).isNotBlank()
        ).evaluate(defaults().withTimingOn());

        assertEquals(Optional.empty(), evaluation.duration());
        assertTrue(evaluation.evaluated().get(0).duration().isPresent());
        assertEquals(Optional.empty(), evaluation.evaluated().get(1).duration());
        assertTrue(format(evaluation).contains("Frodo"));
    }

    @Test
    void givenSecret_whenNegated_thenHidden() {

        final UnaryExpression<String> negated = secret(value(PASSWORD)).isNotBlank().negated(ConditionName.of("isBlank"));

        assertFalse(format(negated.evaluate(defaults())).contains(PASSWORD));
        assertFalse(negated.toString().contains(PASSWORD));
    }

    // ------------------------------------------------------------------------
    // Exceptions
    // ------------------------------------------------------------------------

    @Test
    void givenInvalidRegex_whenEvaluate_thenRegexOnlyShownIfNotSecret() {

        final String regex = "[" + PASSWORD;
        final StringValue ordinary = value(PASSWORD).matches(regex);
        final StringValue secret = secret(value(PASSWORD)).matches(regex);

        assertTrue(assertThrows(PatternSyntaxException.class, () -> ordinary.evaluate(defaults())).getMessage().contains(regex));
        assertEquals(
                "Evaluating 'matches[(secret)]' failed with java.util.regex.PatternSyntaxException "
                        + "(its message is hidden because the value is secret)",
                assertThrows(SecretEvaluationException.class, () -> secret.evaluate(defaults())).getMessage()
        );
    }

    @Test
    void givenInvalidTolerance_whenSumIs_thenToleranceOnlyShownIfNotSecret() {

        final double[] keys = {7.25};

        assertEquals(
                "Tolerance must be zero or greater, but was -7.25",
                assertThrows(IllegalArgumentException.class, () -> value(keys).sumIs(7.25, -7.25)).getMessage()
        );
        assertEquals(
                "Evaluating 'sumIs[(secret), (secret)]' failed with java.lang.IllegalArgumentException "
                        + "(its message is hidden because the value is secret)",
                assertThrows(SecretEvaluationException.class, () -> secret(value(keys)).sumIs(7.25, -7.25)).getMessage()
        );
    }

    // ------------------------------------------------------------------------
    // Wrapped values
    // ------------------------------------------------------------------------

    @Test
    void givenWrappedValue_whenCompare_thenFailsWithHint() {

        final List<StringValue> values = List.of(
                value(PASSWORD).isEqualTo(value(PASSWORD)),
                value(PASSWORD).isNotEqualTo(value("friend")),
                value(PASSWORD).isExactly(value(PASSWORD)),
                value(PASSWORD).isNotExactly(value("friend")),
                secret(value(PASSWORD)).isNotEqualTo(secret(value("friend")))
        );

        for (final StringValue value : values) {

            final Evaluation evaluation = value.evaluate(defaults()).evaluated().getFirst();

            assertTrue(evaluation.isFalse());
            assertEquals(
                    "Cannot compare to a wrapped value. Pass the value itself, such as "
                            + "value(name).isEqualTo(\"Frodo\"), instead of value(name).isEqualTo(value(\"Frodo\")). "
                            + "If either one is secret, mark the value being checked, such as "
                            + "secret(value(password)).isNotEqualTo(username).",
                    evaluation.rationale().hint().orElseThrow().toString()
            );
        }
    }
}
