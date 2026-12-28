package io.github.libzeal.zeal.report.text;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.Expressions;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Names;
import io.github.libzeal.zeal.logic.evaluation.*;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Evaluated;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Skipped;
import io.github.libzeal.zeal.logic.operator.Operators;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder;
import io.github.libzeal.zeal.logic.unary.Conditions;
import io.github.libzeal.zeal.logic.unary.Statement;
import io.github.libzeal.zeal.logic.unary.StringEqualityBuilder;
import io.github.libzeal.zeal.report.FailedAssertion;
import io.github.libzeal.zeal.report.ReportConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Duration;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Stream;

import static io.github.libzeal.zeal.report.test.FormatFixtures.parent;
import static io.github.libzeal.zeal.report.test.FormatFixtures.parentOf;
import static io.github.libzeal.zeal.report.test.NamedExpressions.*;
import static io.github.libzeal.zeal.report.test.Rationales.rationale;
import static org.junit.jupiter.api.Assertions.*;

class TextFormatterTest {

    private static final String EVALUATION_HEADING = "Evaluation:\n";
    private static final String ROOT_CAUSE_HEADING = "Root Cause:\n";
    private TextFormatter formatter;

    @BeforeEach
    void setUp() {
        formatter = new TextFormatter();
    }

    @Test
    void givenNullEvaluation_whenFormat_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> formatter.format(null, ReportConfiguration.defaults())
        );
        assertThrows(
                NullPointerException.class,
                () -> formatter.formatFailure(null, ReportConfiguration.defaults())
        );
    }

    // ------------------------------------------------------------------------
    // Failed assertions
    // ------------------------------------------------------------------------

    private static Evaluation failing() {
        return f("isRingBearer").evaluate(EvaluationConfiguration.defaults());
    }

    private static final String FAILING_REPORT = """
            isRingBearer failed: expected true, actual false

            Root Cause:
              Expression  : isRingBearer
              Expected    : true
              Actual      : false
              Cause trace : isRingBearer

            Evaluation:
            [F] isRingBearer""";

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "Only the Ring-bearer may enter",
            "First line\nSecond line\r\n",
            "C:\\Shire\\new\\table",
            "Name:\tFrodo  ",
            "A message that is far wider than the maximum line width"
    })
    void givenMessage_whenFormatFailure_thenShownExactlyAsWrittenAboveReport(final String message) {

        final FailedAssertion failure = FailedAssertion.of(failing(), message, List::of);
        final ReportConfiguration narrow = ReportConfiguration.defaults()
                .withText(text -> text.withMaximumLineWidth(50));

        assertEquals(
                message + "\n\n" + FAILING_REPORT + "\n\nStack trace:",
                formatter.formatFailure(failure, narrow).text()
        );
    }

    @Test
    void givenNoMessage_whenFormatFailure_thenReportStillBelowEmptyMessage() {

        final FailedAssertion failure = FailedAssertion.of(failing(), null, List::of);

        assertEquals(
                "\n\n" + FAILING_REPORT + "\n\nStack trace:",
                formatter.formatFailure(failure, ReportConfiguration.defaults()).text()
        );
    }

    @Test
    void givenVeryNarrowWidth_whenFormatFailure_thenStackTraceHeadingNotCut() {

        final FailedAssertion failure = FailedAssertion.of(failing(), "Mellon", List::of);
        final ReportConfiguration narrow = ReportConfiguration.defaults()
                .withText(text -> text.withMaximumLineWidth(1));

        final String report = formatter.formatFailure(failure, narrow).text();

        assertTrue(report.startsWith("Mellon\n\n"), report);
        assertTrue(report.endsWith("\n\nStack trace:"), report);
    }

    @Test
    void whenFormatFailure_thenStackTraceNotCaptured() {

        final FailedAssertion failure = FailedAssertion.of(failing(), null, () -> fail("Captured the stack trace"));

        assertDoesNotThrow(() -> formatter.formatFailure(failure, ReportConfiguration.defaults()));
    }

    @Test
    void givenDiffValues_whenFormatWithDefaults_thenChangesMarkedInlineAndCounted() {

        final String result = formatter.format(diffEvaluation(), ReportConfiguration.defaults()).text();

        assertTrue(result.contains(
                "  Expected    : \"the cat s[-a-]t\"\n"
                        + "  Actual      : \"the cat s{+i+}t\"\n"
                        + "  Changes     : ~1\n"
        ), result);
    }

    private static Evaluation diffEvaluation() {

        final Description.Diff.Pair diff = Description.Diff.between("the cat sat", "the cat sit");

        return new TerminalEvaluation(
                false,
                Names.of("e"),
                new SimpleRationale(diff.expected(), null, diff.actual(), null, null),
                Duration.ZERO
        );
    }

    @Test
    void givenDifferentStrings_whenFormat_thenChangesMarkedInline() {

        final Evaluation evaluation = StringEqualityBuilder.equalTo("Hello, world!")
                .build()
                .bind("Hello, wrld!")
                .evaluate(EvaluationConfiguration.defaults());
        final String output = formatter.format(evaluation, ReportConfiguration.defaults()).text();

        // The character that is missing from the actual value is marked in
        // both values
        assertTrue(output.contains("\"Hello, w[-o-]rld!\""), output);
        assertTrue(output.contains("\"Hello, w{++}rld!\""), output);
        assertTrue(output.contains("Changes     : -1"), output);
        assertTrue(output.contains("(first difference at index 8)"), output);
    }

    @Test
    void givenDeepestExpression_whenFormat_thenSucceeds() {

        Expression expression = Expressions.contradiction();

        while (expression.depth() < Expression.MAXIMUM_DEPTH) {
            expression = Operators.not(expression);
        }

        final Evaluation evaluation = expression.evaluate(EvaluationConfiguration.defaults());

        assertDoesNotThrow(() -> formatter.format(evaluation, ReportConfiguration.defaults())).text();
    }

    static Stream<Condition<String>> secretConditions() {

        final Condition<String> failing = secretCondition("failing", subject -> false);
        final Condition<String> passing = secretCondition("passing", subject -> true);

        return Stream.of(
                failing,
                passing,
                subject -> passing.bind(subject).negated(Names.of("negated")),
                Conditions.allOf(passing, Conditions.anyOf(failing, failing), passing),
                Conditions.allOf(failing, Conditions.anyOf(passing, failing))
        );
    }

    private static Condition<String> secretCondition(final String name, final Predicate<String> predicate) {
        return ConditionBuilder.of(predicate)
                .name(Names.of(name, "mellon"))
                .expected(Statement.of("is ").value("mellon"))
                .hint("Subject starts with m")
                .build();
    }

    @ParameterizedTest
    @MethodSource("secretConditions")
    void givenMaskedCondition_whenFormat_thenSubjectHidden(final Condition<String> condition) {

        final Evaluation evaluation = condition.masked().bind("mellon").evaluate(EvaluationConfiguration.defaults().withTimingOn());
        final String output = formatter.format(evaluation, ReportConfiguration.defaults()).text();

        assertFalse(output.contains("mellon"), output);
        assertTrue(output.contains("(secret)"), output);
    }

    @Test
    void givenOnePassingEvaluation_whenFormat_thenResultIsCorrect() {

        final String name = "foo";
        final Duration elapsedTime = Duration.ofMillis(10);
        final Rationale rationale = rationale("someExpected", "someActual", "someHint");
        final Evaluation evaluation = new TerminalEvaluation(true, Names.of(name), rationale, elapsedTime);

        final String expected = name + " passed\n\n" +
                EVALUATION_HEADING +
                "[T] " + name + " (" + elapsedTime.toMillis() + "ms)";

        final String result = formatter.format(evaluation, ReportConfiguration.defaults()).text();

        assertEquals(expected, result);
    }

    @Test
    void givenOneFailingEvaluation_whenFormat_thenResultIsCorrect() {

        final String name = "foo";
        final Duration elapsedTime = Duration.ofMillis(10);
        final Rationale rationale = rationale("someExpected", "someActual", "someHint");
        final Evaluation evaluation = new TerminalEvaluation(false, Names.of(name), rationale, elapsedTime);

        final String expected =
                name + " failed: expected someExpected, actual someActual\n\n" +
                ROOT_CAUSE_HEADING +
                        "  Expression  : " + name + "\n" +
                        "  Expected    : " + rationale.expected().text() + "\n" +
                        "  Actual      : " + rationale.actual().text() + "\n" +
                        "  Hint        : " + rationale.hint().map(Description::text).orElse("") + "\n" +
                        "  Cause trace : " + name + "\n" +
                        "\n" +
                        EVALUATION_HEADING +
                        "[F] " + name + " (" + elapsedTime.toMillis() + "ms)";

        final String result = formatter.format(evaluation, ReportConfiguration.defaults()).text();

        assertEquals(expected, result);
    }

    @Test
    void givenOneFailingNestedEvaluation_whenFormat_thenResultIsCorrect() {

        final Duration childElapsedTime = Duration.ofMillis(10);
        final Rationale childRationale = rationale("someExpectedChild", "someActualChild", "someHintChild");
        final Evaluation childEvaluation = new TerminalEvaluation(
                false, Names.of("child"), childRationale,
                childElapsedTime
        );

        final Duration parentElapsedTime = Duration.ofMillis(20);
        final Evaluation parentEvaluation = parent(parentElapsedTime, DirectCause.of(childEvaluation), childEvaluation);

        final String expected =
                "child failed: expected someExpectedChild, actual someActualChild\n\n" +
                ROOT_CAUSE_HEADING +
                        "  Expression  : " + childEvaluation.name().text() + "\n" +
                        "  Expected    : " + childRationale.expected().text() + "\n" +
                        "  Actual      : " + childRationale.actual().text() + "\n" +
                        "  Hint        : " + childRationale.hint().map(Description::text).orElse("") + "\n" +
                        "  Cause trace : " + parentEvaluation.name().text() + " -> " + childEvaluation.name().text() + "\n" +
                        "\n" +
                        EVALUATION_HEADING +
                        "[F] " + parentEvaluation.name().text() + " (" + parentElapsedTime.toMillis() + "ms)\n" +
                        "    [F] " + childEvaluation.name().text() + " (" + childElapsedTime.toMillis() + "ms)  <-- Root cause";

        final String result = formatter.format(parentEvaluation, ReportConfiguration.defaults()).text();

        assertEquals(expected, result);
    }

    @Test
    void givenOneFailingWithTrueNestedEvaluation_whenFormat_thenNegatedExpectedAndHintFormatted() {

        final Duration childElapsedTime = Duration.ofMillis(10);
        final Rationale childRationale = rationale(
                "someExpectedChild", null, "someActualChild", "someHintChild", "someNegatedHintChild"
        );
        final Evaluation childEvaluation = new TerminalEvaluation(
                true, Names.of("child"), childRationale,
                childElapsedTime
        );

        final Duration parentElapsedTime = Duration.ofMillis(20);
        final Evaluation parentEvaluation = parent(parentElapsedTime, DirectCause.of(childEvaluation), childEvaluation);

        final String expected =
                "child failed: expected not[someExpectedChild], actual someActualChild\n\n" +
                ROOT_CAUSE_HEADING +
                        "  Expression  : " + childEvaluation.name().text() + "\n" +
                        "  Expected    : " + childRationale.negatedExpected().text() + "\n" +
                        "  Actual      : " + childRationale.actual().text() + "\n" +
                        "  Hint        : " + childRationale.negatedHint().map(Description::text).orElse("") + "\n" +
                        "  Cause trace : " + parentEvaluation.name().text() + " -> " + childEvaluation.name().text() + "\n" +
                        "\n" +
                        EVALUATION_HEADING +
                        "[F] " + parentEvaluation.name().text() + " (" + parentElapsedTime.toMillis() + "ms)\n" +
                        "    [T] " + childEvaluation.name().text() + " (" + childElapsedTime.toMillis() + "ms)  <-- Root cause";

        final String result = formatter.format(parentEvaluation, ReportConfiguration.defaults()).text();

        assertEquals(expected, result);
    }

    @Test
    void givenFailingEvaluationWithMultipleRootCauses_whenFormat_thenEachRootCauseFormatted() {

        final Duration childElapsedTime = Duration.ofMillis(10);
        final Rationale firstRationale = new SimpleRationale("firstExpected", "firstActual");
        final Rationale secondRationale = rationale("secondExpected", "secondActual", "secondHint");
        final Evaluation first = new TerminalEvaluation(false, Names.of("first"), firstRationale, childElapsedTime);
        final Evaluation second = new TerminalEvaluation(false, Names.of("second"), secondRationale, childElapsedTime);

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

        final String result = formatter.format(parentEvaluation, ReportConfiguration.defaults()).text();

        assertEquals(expected, result);
    }

    @Test
    void givenFailingEvaluationWithSkippedChild_whenFormat_thenOnlyDeciderIsRootCause() {

        final Duration childElapsedTime = Duration.ofMillis(10);
        final Rationale rationale = new SimpleRationale("someExpected", "someActual");
        final Evaluation decider = new TerminalEvaluation(false, Names.of("decider"), rationale, childElapsedTime);
        final Skipped skipped = Skipped.of(t("next"), SkipCause.of(decider));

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

        final String result = formatter.format(parentEvaluation, ReportConfiguration.defaults()).text();

        assertEquals(expected, result);
    }

    @Test
    void givenFailingEvaluationWithSkippedCompoundChild_whenFormat_thenSkippedSubtreeIsShown() {

        final Rationale rationale = new SimpleRationale("someExpected", "someActual");
        final Evaluation decider = new TerminalEvaluation(false, Names.of("decider"), rationale, Duration.ofMillis(10));
        final Skipped skipped = Skipped.of(or("OR", t("t1"), not("NOT", t("t2"))), SkipCause.of(decider));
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

        final String result = formatter.format(parentEvaluation, ReportConfiguration.defaults()).text();

        assertEquals(expected, result);
    }
}
