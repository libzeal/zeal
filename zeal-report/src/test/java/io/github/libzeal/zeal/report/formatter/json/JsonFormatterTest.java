package io.github.libzeal.zeal.report.formatter.json;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import io.github.libzeal.zeal.logic.evaluation.DirectCause;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;
import io.github.libzeal.zeal.logic.evaluation.SimpleRationale;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Evaluated;
import io.github.libzeal.zeal.logic.evaluation.TerminalEvaluation;
import io.github.libzeal.zeal.logic.operator.ExactlyExpression;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.Conditions;
import io.github.libzeal.zeal.report.FailedAssertion;
import io.github.libzeal.zeal.report.formatter.FormatConfiguration;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.stream.IntStream;

import static io.github.libzeal.zeal.report.test.FormatFixtures.parentOf;
import static io.github.libzeal.zeal.report.test.NamedExpressions.*;
import static org.junit.jupiter.api.Assertions.*;

class JsonFormatterTest {

    private static final FormatConfiguration CONFIGURATION = FormatConfiguration.defaults();
    private static final JsonFormatter FORMATTER = new JsonFormatter();

    private static Evaluation evaluated(final Expression expression) {
        return expression.evaluate(EvaluationConfiguration.defaults());
    }

    private static String format(final JsonFormatter formatter, final Expression expression) {
        return formatter.format(evaluated(expression), CONFIGURATION).text();
    }

    // Only the names, outcomes, and structure of the tree
    private static String treeOf(final JsonFormatter formatter, final Expression expression) {

        final String json = format(formatter, expression);

        return json.substring(json.indexOf("\"evaluation\":") + 13, json.length() - 1)
                .replaceAll("\"(expected|actual)\":\\{[^{}]*},?", "")
                .replaceAll("\"hint\":\"[^\"]*\",?", "")
                .replace(",}", "}")
                .replace('"', '\'');
    }

    private static Expression[] passing(final int count) {
        return IntStream.range(0, count).mapToObj(i -> t("t")).toArray(Expression[]::new);
    }

    private static <T> Expression isEqualTo(final T subject, final Object desired) {
        return Conditions.<T>equalTo(desired).bind(subject);
    }

    // Fails because one more expression than expected passed, so each one of
    // them is a root cause
    private static Expression tooManyPassed(final Expression... passing) {
        return ExactlyExpression.named("Fellowship", passing.length - 1, passing);
    }

    // -------------------------------------------------------------------------
    // formatFailure
    // -------------------------------------------------------------------------

    @Test
    void givenFailure_whenFormatFailure_thenMessageCausesAndWholeTreeOnOneLine() {

        final FailedAssertion failure = FailedAssertion.of(evaluated(and("AND", t("a"), f("b"))), "No \"ring\"\n");
        final String json = FORMATTER.formatFailure(failure, CONFIGURATION).text();

        assertTrue(json.startsWith("{\"version\":1,\"message\":\"No \\\"ring\\\"\\n\",\"outcome\":\"failed\","
                + "\"causes\":[{\"path\":[\"AND\",\"b\"],\"outcome\":\"failed\",\"expected\":"), json);
        assertTrue(json.contains("\"evaluation\":{\"name\":\"AND\",\"outcome\":\"failed\",\"expected\":"), json);
        assertEquals(1, json.lines().count());
        assertFalse(json.contains("\"omitted\""));
    }

    @Test
    void givenNoMessage_whenFormatFailure_thenSameAsFormat() {

        final Evaluation evaluation = evaluated(f("a"));

        assertEquals(
                FORMATTER.format(evaluation, CONFIGURATION),
                FORMATTER.formatFailure(FailedAssertion.of(evaluation, null), CONFIGURATION)
        );
    }

    // -------------------------------------------------------------------------
    // format
    // -------------------------------------------------------------------------

    @Test
    void givenPassingEvaluation_whenFormat_thenPassedWithDecidingCause() {
        assertTrue(format(FORMATTER, or("OR", t("a"), f("b")))
                .startsWith("{\"version\":1,\"outcome\":\"passed\",\"causes\":[{\"path\":[\"OR\",\"a\"],\"outcome\":\"passed\","));
    }

    @Test
    void givenNestedAndSkipped_whenFormat_thenTreeIsNested() {
        assertEquals(
                "{'name':'AND','outcome':'failed','children':["
                        + "{'name':'OR','outcome':'passed','children':["
                        + "{'name':'a','outcome':'failed'},{'name':'b','outcome':'passed'}]},"
                        + "{'name':'c','outcome':'failed','cause':true},"
                        + "{'name':'NEXT','outcome':'skipped','decidedBy':['c'],'children':["
                        + "{'name':'d','outcome':'skipped'}]},"
                        + "{'name':'e','outcome':'skipped','decidedBy':['c']}]}",
                treeOf(FORMATTER, and("AND", or("OR", f("a"), t("b")), f("c"), or("NEXT", t("d")), t("e")))
        );
    }

    @Test
    void givenSameNames_whenFormat_thenNumberedTheSameEverywhere() {

        final String json = format(FORMATTER, and("AND", t("a"), f("a"), t("b")));

        assertTrue(json.contains("\"path\":[\"AND\",\"a #2\"]"), json);
        assertTrue(json.contains("{\"name\":\"a #2\",\"outcome\":\"failed\""), json);
        assertTrue(json.contains("\"decidedBy\":[\"a #2\"]"), json);
    }

    @Test
    void givenConditions_whenFormat_thenConditionsAndArgumentsInCausesAndTree() {

        final String json = format(FORMATTER, and("AND", isEqualTo(1, 1L), isEqualTo("Sam", "Sam")));
        final String failed = "\"condition\":\"isEqualTo\",\"arguments\":"
                + "[{\"kind\":\"value\",\"text\":\"1\",\"type\":\"java.lang.Long\"}],\"outcome\":\"failed\"";
        final String skipped = "\"condition\":\"isEqualTo\",\"arguments\":"
                + "[{\"kind\":\"value\",\"text\":\"Sam\",\"type\":\"java.lang.String\"}],\"outcome\":\"skipped\"";

        assertTrue(json.contains("\"path\":[\"AND\",\"isEqualTo[1]\"]," + failed), json);
        assertTrue(json.contains("\"name\":\"isEqualTo[1]\"," + failed), json);
        assertTrue(json.contains("\"name\":\"isEqualTo[Sam]\"," + skipped), json);
        assertTrue(json.contains("\"evaluation\":{\"name\":\"AND\",\"outcome\":\"failed\""), json);
    }

    @Test
    void givenConditionsWithSameName_whenFormat_thenOnlyNamesAreNumbered() {

        final String json = format(FORMATTER, and("AND", isEqualTo(2, 2), isEqualTo(3, 2)));

        assertTrue(json.contains("\"path\":[\"AND\",\"isEqualTo[2] #2\"],\"condition\":\"isEqualTo\""), json);
        assertTrue(json.contains("\"name\":\"isEqualTo[2] #2\",\"condition\":\"isEqualTo\""), json);
    }

    @Test
    void givenConditionWithoutArguments_whenFormat_thenArgumentsAreEmpty() {

        final Condition<String> isHobbit = Conditions.of("isHobbit", name -> false);

        assertTrue(format(FORMATTER, isHobbit.bind("Gollum"))
                .contains("\"name\":\"isHobbit\",\"condition\":\"isHobbit\",\"arguments\":[],\"outcome\":\"failed\""));
    }

    @Test
    void givenGroupOfConditions_whenFormat_thenGroupIsCondition() {

        final Condition<Integer> anyOf = Conditions.anyOf(Conditions.equalTo(1), Conditions.equalTo(2));

        assertTrue(format(FORMATTER, anyOf.bind(3))
                .contains("\"name\":\"anyOf\",\"condition\":\"anyOf\",\"arguments\":[],\"outcome\":\"failed\""));
    }

    @Test
    void givenMaskedName_whenFormat_thenArgumentsAreHidden() {

        final Evaluation evaluation = new TerminalEvaluation(
                false, ConditionName.of("isEqualTo", "mellon").masked(), new SimpleRationale("expected", "actual"), null
        );
        final String json = FORMATTER.format(evaluation, CONFIGURATION).text();

        assertTrue(json.contains("\"arguments\":[{\"kind\":\"secret\",\"text\":\"(secret)\"}]"), json);
        assertFalse(json.contains("mellon"), json);
    }

    @Test
    void givenDuration_whenFormat_thenWrittenInNanoseconds() {

        final Evaluation child = new TerminalEvaluation(
                false, ConditionName.of("a"), new SimpleRationale("expected", "actual"), Duration.ofMillis(1)
        );
        final Evaluation parent = parentOf(Duration.ofMillis(2), DirectCause.of(child), new Evaluated(child));

        assertTrue(FORMATTER.format(parent, CONFIGURATION).text()
                .contains("\"evaluation\":{\"name\":\"parent\",\"outcome\":\"failed\",\"durationNanos\":2000000,"));
        assertFalse(format(FORMATTER, f("a")).contains("durationNanos"));
    }

    @Test
    void givenColorOn_whenFormat_thenIgnored() {

        final Evaluation evaluation = evaluated(f("a"));

        assertEquals(
                FORMATTER.format(evaluation, CONFIGURATION),
                FORMATTER.format(evaluation, CONFIGURATION.withColorOn())
        );
    }

    @Test
    void givenMoreCausesThanMaximum_whenFormat_thenRestAreCounted() {

        final JsonFormatter formatter = new JsonFormatter().withCauses(causes -> causes.withMaximum(2));
        final Expression expression = tooManyPassed(t("a"), t("b"), t("c"), t("d"));

        assertTrue(format(formatter, expression).contains("],\"omitted\":{\"causes\":2},\"evaluation\":"));
        assertEquals(
                "{'name':'Fellowship','outcome':'failed','children':["
                        + "{'name':'a','outcome':'passed','cause':true},"
                        + "{'name':'b','outcome':'passed','cause':true}],'omitted':{'children':2}}",
                treeOf(formatter, expression)
        );
    }

    @Test
    void givenTooManyPassed_whenFormat_thenFailedWithPassedCauses() {

        final String json = format(FORMATTER, tooManyPassed(t("a"), t("b")));

        assertTrue(json.startsWith("{\"version\":1,\"outcome\":\"failed\",\"causes\":["
                + "{\"path\":[\"Fellowship\",\"a\"],\"outcome\":\"passed\","), json);
    }

    @Test
    void givenPassingEvaluation_whenFormat_thenDecidingEvaluationIsMarkedInTree() {
        assertEquals(
                "{'name':'OR','outcome':'passed','children':[{'name':'a','outcome':'failed'},"
                        + "{'name':'b','outcome':'passed','cause':true}]}",
                treeOf(FORMATTER, or("OR", f("a"), t("b")))
        );
    }

    @Test
    void givenRootIsCause_whenFormat_thenRootIsMarkedInTree() {
        assertEquals(
                "{'name':'OR','outcome':'failed','cause':true,'children':[{'name':'a','outcome':'failed'},"
                        + "{'name':'b','outcome':'failed'}]}",
                treeOf(FORMATTER, or("OR", f("a"), f("b")))
        );
    }

    @Test
    void givenManyDecidingEvaluations_whenFormat_thenRestAreCounted() {

        final Expression[] passing = passing(16);
        final String json = format(FORMATTER, ExactlyExpression.named("Fellowship", 14, passing));

        assertTrue(json.contains("\"decidedBy\":[\"t #1\",\"t #2\","), json);
        assertTrue(json.contains("\"t #10\"],\"omitted\":{\"decidedBy\":5}}"), json);
    }

    @Test
    void givenTreeLimits_whenFormat_thenRestAreCounted() {

        final Expression deep = and("A", t("a"), and("B", t("b"), and("C", t("c"), f("ring"), t("d"))));

        assertEquals(
                "{'name':'A','outcome':'failed','children':["
                        + "{'name':'B','outcome':'failed','children':["
                        + "{'name':'ring','outcome':'failed','cause':true,'omitted':{'levels':1}}]}],'omitted':{'children':1}}",
                treeOf(new JsonFormatter().withTree(t -> t.withMaximumDepth(1).withMaximumChildren(0)), deep)
        );
        assertEquals(
                "{'name':'AND','outcome':'failed','children':[{'name':'OR','outcome':'passed',"
                        + "'omitted':{'children':2}},{'name':'ring','outcome':'failed','cause':true}],"
                        + "'omitted':{'children':1}}",
                treeOf(
                        new JsonFormatter().withTree(t -> t.withMaximumEvaluations(4).withMaximumExpandedDepth(1)),
                        and("AND", or("OR", f("a"), t("b")), f("ring"), t("c"))
                )
        );
    }

    @Test
    void givenHiddenChildrenInSeveralPlaces_whenFormat_thenOneTotal() {
        assertEquals(
                "{'name':'AND','outcome':'failed','children':[{'name':'ring','outcome':'failed','cause':true}],"
                        + "'omitted':{'children':3}}",
                treeOf(
                        new JsonFormatter().withTree(t -> t.withMaximumChildren(0)),
                        and("AND", t("a"), t("b"), f("ring"), t("c"))
                )
        );
    }

    @Test
    void givenCauseBelowMaximumDepthWithSiblings_whenFormat_thenOnlyCauseHasLevels() {
        assertEquals(
                "{'name':'A','outcome':'failed','children':["
                        + "{'name':'ring','outcome':'failed','cause':true,'omitted':{'levels':2}}]}",
                treeOf(
                        new JsonFormatter().withTree(t -> t.withMaximumDepth(0)),
                        and("A", and("B", t("b"), and("C", f("ring"), t("c"))), t("a"))
                )
        );
    }

    @Test
    void givenHint_whenFormat_thenWrittenAsText() {

        final Evaluation evaluation = new TerminalEvaluation(
                false,
                ConditionName.of("a"),
                new SimpleRationale(Phrase.of("expected"), null, Phrase.of("actual"), Phrase.of("Speak, friend"), null),
                null
        );

        assertTrue(FORMATTER.format(evaluation, CONFIGURATION).text().contains("\"hint\":\"Speak, friend\""));
    }

    @Test
    void givenThousandsOfEvaluations_whenFormat_thenWithinDefaultMaximum() {

        final String many = treeOf(FORMATTER, and("AND", passing(5_000)));
        final String manyCauses = treeOf(FORMATTER, tooManyPassed(passing(5_000)));

        assertEquals(1_000, many.split("'name'", -1).length - 1);
        assertTrue(many.endsWith("],'omitted':{'children':4001}}"));
        assertEquals(101, manyCauses.split("'name'", -1).length - 1);
    }

    // The text in these reports has no braces or brackets
    private static int nestingOf(final String json) {

        int nesting = 0;
        int deepest = 0;

        for (final char c : json.toCharArray()) {
            if (c == '{' || c == '[') {
                nesting++;
                deepest = Math.max(deepest, nesting);
            }
            else if (c == '}' || c == ']') {
                nesting--;
            }
        }

        return deepest;
    }

    @Test
    void givenVeryDeepTree_whenFormat_thenNestedLessThanCommonLimitOfParsers() {

        Expression deep = f("ring");

        for (int i = 0; i < 90; i++) {
            deep = and("AND", deep);
        }

        final String json = format(FORMATTER, deep);

        assertTrue(json.contains("\"omitted\":{\"levels\":64}"), json);
        assertTrue(nestingOf(json) <= 64, () -> "Nesting: " + nestingOf(json));
    }

    @Test
    void givenNull_whenFormat_thenExceptionThrown() {

        final Evaluation evaluation = evaluated(f("a"));
        final FailedAssertion failure = FailedAssertion.of(evaluation, null);

        assertThrows(NullPointerException.class, () -> FORMATTER.format(null, CONFIGURATION));
        assertThrows(NullPointerException.class, () -> FORMATTER.format(evaluation, null));
        assertThrows(NullPointerException.class, () -> FORMATTER.formatFailure(null, CONFIGURATION));
        assertThrows(NullPointerException.class, () -> FORMATTER.formatFailure(failure, null));
        assertThrows(NullPointerException.class, () -> FORMATTER.withCauses(c -> null));
        assertThrows(NullPointerException.class, () -> FORMATTER.withTree(t -> null));
    }

    // -------------------------------------------------------------------------
    // defaults
    // -------------------------------------------------------------------------

    @Test
    void whenDefaults_thenDefaultLimits() {

        assertEquals(100, FORMATTER.causes().maximum());
        assertEquals(1_000, FORMATTER.tree().maximumEvaluations());
        assertEquals(Integer.MAX_VALUE, FORMATTER.tree().maximumChildren());
        assertEquals(25, FORMATTER.tree().maximumDepth());
        assertEquals(Integer.MAX_VALUE, FORMATTER.tree().maximumExpandedDepth());
    }

    // -------------------------------------------------------------------------
    // Settings
    // -------------------------------------------------------------------------

    @Test
    void givenInvalidLimits_whenWith_thenExceptionThrown() {
        assertThrows(IllegalArgumentException.class, () -> FORMATTER.withCauses(c -> c.withMaximum(0)));
        assertThrows(IllegalArgumentException.class, () -> FORMATTER.withTree(t -> t.withMaximumEvaluations(-1)));
        assertThrows(IllegalArgumentException.class, () -> FORMATTER.withTree(t -> t.withMaximumChildren(-1)));
        assertThrows(IllegalArgumentException.class, () -> FORMATTER.withTree(t -> t.withMaximumDepth(-1)));
        assertThrows(IllegalArgumentException.class, () -> FORMATTER.withTree(t -> t.withMaximumExpandedDepth(-1)));
    }
}
