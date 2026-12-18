package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.evaluation.*;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Evaluated;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Skipped;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;

import static io.github.libzeal.zeal.logic.format.text.FormatFixtures.parent;
import static io.github.libzeal.zeal.logic.format.text.FormatFixtures.parentOf;
import static io.github.libzeal.zeal.logic.test.NamedExpressions.*;
import static org.junit.jupiter.api.Assertions.*;
import static io.github.libzeal.zeal.logic.test.Rationales.rationale;

class DetailedTextEvaluationFormatterTest {

    private static final String EVALUATION_HEADING = "Evaluation:\n";
    private static final String ROOT_CAUSE_HEADING = "Root Cause:\n";
    private DetailedTextEvaluationFormatter formatter;

    @BeforeEach
    void setUp() {
        formatter = new DetailedTextEvaluationFormatter();
    }

    @Test
    void givenNullEvaluation_whenFormat_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> formatter.format(null)
        );
    }

    @Test
    void givenDiffValues_whenFormatWithDefaults_thenGuideLinesShown() {

        final String result = formatter.format(diffEvaluation());

        assertTrue(result.contains(
                "  Expected    : \"the cat sat\"\n"
                        + "                          ^\n"
                        + "  Actual      : \"the cat sit\"\n"
                        + "                          ^\n"
        ), result);
    }

    @Test
    void givenBracketDiffFormatter_whenFormat_thenBracketsShown() {

        final TextConfiguration defaults = TextConfiguration.defaults();
        final TextConfiguration configuration = new TextConfiguration(
                defaults.maximumLineWidth(),
                defaults.rootCauses(),
                defaults.tree(),
                new BracketDiffFormatter()
        );

        final String result = new DetailedTextEvaluationFormatter(configuration).format(diffEvaluation());

        assertTrue(result.contains(
                "  Expected    : \"the cat s[a]t\"\n"
                        + "  Actual      : \"the cat s[i]t\"\n"
        ), result);
    }

    private static Evaluation diffEvaluation() {

        final Description.Diff.Pair diff = Description.Diff.between("the cat sat", "the cat sit");

        return new TerminalEvaluation(
                false,
                "e",
                new SimpleRationale(diff.expected(), null, diff.actual(), null, null),
                Duration.ZERO
        );
    }

    @Test
    void givenOnePassingEvaluation_whenFormat_thenResultIsCorrect() {

        final String name = "foo";
        final Duration elapsedTime = Duration.ofMillis(10);
        final Rationale rationale = rationale("someExpected", "someActual", "someHint");
        final Evaluation evaluation = new TerminalEvaluation(true, name, rationale, elapsedTime);

        final String expected = name + " passed\n\n" +
                EVALUATION_HEADING +
                "[T] " + name + " (" + elapsedTime.toMillis() + "ms)";

        final String result = formatter.format(evaluation);

        assertEquals(expected, result);
    }

    @Test
    void givenOneFailingEvaluation_whenFormat_thenResultIsCorrect() {

        final String name = "foo";
        final Duration elapsedTime = Duration.ofMillis(10);
        final Rationale rationale = rationale("someExpected", "someActual", "someHint");
        final Evaluation evaluation = new TerminalEvaluation(false, name, rationale, elapsedTime);

        final String expected =
                name + " failed: expected someExpected, actual someActual\n\n" +
                ROOT_CAUSE_HEADING +
                        "  Expression  : " + name + "\n" +
                        "  Expected    : " + rationale.expected().text() + "\n" +
                        "  Actual      : " + rationale.actual().text() + "\n" +
                        "  Hint        : " + rationale.hint().orElse("") + "\n" +
                        "  Cause trace : " + name + "\n" +
                        "\n" +
                        EVALUATION_HEADING +
                        "[F] " + name + " (" + elapsedTime.toMillis() + "ms)";

        final String result = formatter.format(evaluation);

        assertEquals(expected, result);
    }

    @Test
    void givenOneFailingNestedEvaluation_whenFormat_thenResultIsCorrect() {

        final Duration childElapsedTime = Duration.ofMillis(10);
        final Rationale childRationale = rationale("someExpectedChild", "someActualChild", "someHintChild");
        final Evaluation childEvaluation = new TerminalEvaluation(
                false, "child", childRationale,
                childElapsedTime
        );

        final Duration parentElapsedTime = Duration.ofMillis(20);
        final Evaluation parentEvaluation = parent(parentElapsedTime, DirectCause.of(childEvaluation), childEvaluation);

        final String expected =
                "child failed: expected someExpectedChild, actual someActualChild\n\n" +
                ROOT_CAUSE_HEADING +
                        "  Expression  : " + childEvaluation.name() + "\n" +
                        "  Expected    : " + childRationale.expected().text() + "\n" +
                        "  Actual      : " + childRationale.actual().text() + "\n" +
                        "  Hint        : " + childRationale.hint().orElse("") + "\n" +
                        "  Cause trace : " + parentEvaluation.name() + " -> " + childEvaluation.name() + "\n" +
                        "\n" +
                        EVALUATION_HEADING +
                        "[F] " + parentEvaluation.name() + " (" + parentElapsedTime.toMillis() + "ms)\n" +
                        "    [F] " + childEvaluation.name() + " (" + childElapsedTime.toMillis() + "ms)  <-- Root cause";

        final String result = formatter.format(parentEvaluation);

        assertEquals(expected, result);
    }

    @Test
    void givenOneFailingWithTrueNestedEvaluation_whenFormat_thenNegatedExpectedAndHintFormatted() {

        final Duration childElapsedTime = Duration.ofMillis(10);
        final Rationale childRationale = rationale(
                "someExpectedChild", null, "someActualChild", "someHintChild", "someNegatedHintChild"
        );
        final Evaluation childEvaluation = new TerminalEvaluation(
                true, "child", childRationale,
                childElapsedTime
        );

        final Duration parentElapsedTime = Duration.ofMillis(20);
        final Evaluation parentEvaluation = parent(parentElapsedTime, DirectCause.of(childEvaluation), childEvaluation);

        final String expected =
                "child failed: expected not[someExpectedChild], actual someActualChild\n\n" +
                ROOT_CAUSE_HEADING +
                        "  Expression  : " + childEvaluation.name() + "\n" +
                        "  Expected    : " + childRationale.negatedExpected().text() + "\n" +
                        "  Actual      : " + childRationale.actual().text() + "\n" +
                        "  Hint        : " + childRationale.negatedHint().orElse("") + "\n" +
                        "  Cause trace : " + parentEvaluation.name() + " -> " + childEvaluation.name() + "\n" +
                        "\n" +
                        EVALUATION_HEADING +
                        "[F] " + parentEvaluation.name() + " (" + parentElapsedTime.toMillis() + "ms)\n" +
                        "    [T] " + childEvaluation.name() + " (" + childElapsedTime.toMillis() + "ms)  <-- Root cause";

        final String result = formatter.format(parentEvaluation);

        assertEquals(expected, result);
    }

    @Test
    void givenFailingEvaluationWithMultipleRootCauses_whenFormat_thenEachRootCauseFormatted() {

        final Duration childElapsedTime = Duration.ofMillis(10);
        final Rationale firstRationale = new SimpleRationale("firstExpected", "firstActual");
        final Rationale secondRationale = rationale("secondExpected", "secondActual", "secondHint");
        final Evaluation first = new TerminalEvaluation(false, "first", firstRationale, childElapsedTime);
        final Evaluation second = new TerminalEvaluation(false, "second", secondRationale, childElapsedTime);

        final Duration parentElapsedTime = Duration.ofMillis(20);
        final Evaluation parentEvaluation = parent(
                parentElapsedTime, DirectCause.of(List.of(first, second)), first,
                second
        );

        final String expected =
                "2 root causes; first: first failed: expected firstExpected, actual firstActual\n\n" +
                "Root Causes (2):\n" +
                        "1. Expression  : first\n" +
                        "   Expected    : firstExpected\n" +
                        "   Actual      : firstActual\n" +
                        "   Cause trace : parent -> first\n" +
                        "2. Expression  : second\n" +
                        "   Expected    : secondExpected\n" +
                        "   Actual      : secondActual\n" +
                        "   Hint        : secondHint\n" +
                        "   Cause trace : parent -> second\n" +
                        "\n" +
                        EVALUATION_HEADING +
                        "[F] parent (20ms)\n" +
                        "    [F] first (10ms)  <-- Root cause 1\n" +
                        "    [F] second (10ms)  <-- Root cause 2";

        final String result = formatter.format(parentEvaluation);

        assertEquals(expected, result);
    }

    @Test
    void givenFailingEvaluationWithSkippedChild_whenFormat_thenOnlyDeciderIsRootCause() {

        final Duration childElapsedTime = Duration.ofMillis(10);
        final Rationale rationale = new SimpleRationale("someExpected", "someActual");
        final Evaluation decider = new TerminalEvaluation(false, "decider", rationale, childElapsedTime);
        final Skipped skipped = new Skipped(t("next"), DirectCause.of(decider));

        final Duration parentElapsedTime = Duration.ofMillis(20);
        final Evaluation parentEvaluation = parentOf(
                parentElapsedTime, DirectCause.of(decider), new Evaluated(decider),
                skipped
        );

        final String expected =
                "decider failed: expected someExpected, actual someActual\n\n" +
                ROOT_CAUSE_HEADING +
                        "  Expression  : decider\n" +
                        "  Expected    : someExpected\n" +
                        "  Actual      : someActual\n" +
                        "  Cause trace : parent -> decider\n" +
                        "\n" +
                        EVALUATION_HEADING +
                        "[F] parent (20ms)\n" +
                        "    [F] decider (10ms)  <-- Root cause\n" +
                        "    [-] next (skipped)";

        final String result = formatter.format(parentEvaluation);

        assertEquals(expected, result);
    }

    @Test
    void givenFailingEvaluationWithSkippedCompoundChild_whenFormat_thenSkippedSubtreeIsShown() {

        final Rationale rationale = new SimpleRationale("someExpected", "someActual");
        final Evaluation decider = new TerminalEvaluation(false, "decider", rationale, Duration.ofMillis(10));
        final Skipped skipped = new Skipped(or("OR", t("t1"), not("NOT", t("t2"))), DirectCause.of(decider));
        final Evaluation parentEvaluation = parentOf(
                Duration.ofMillis(20), DirectCause.of(decider),
                new Evaluated(decider), skipped
        );

        final String expected =
                "decider failed: expected someExpected, actual someActual\n\n" +
                ROOT_CAUSE_HEADING +
                        "  Expression  : decider\n" +
                        "  Expected    : someExpected\n" +
                        "  Actual      : someActual\n" +
                        "  Cause trace : parent -> decider\n" +
                        "\n" +
                        EVALUATION_HEADING +
                        "[F] parent (20ms)\n" +
                        "    [F] decider (10ms)  <-- Root cause\n" +
                        "    [-] OR (skipped)\n" +
                        "        [-] t1 (skipped)\n" +
                        "        [-] NOT (skipped)\n" +
                        "            [-] t2 (skipped)";

        final String result = formatter.format(parentEvaluation);

        assertEquals(expected, result);
    }
}
