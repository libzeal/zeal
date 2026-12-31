package io.github.libzeal.zeal.report.formatter.json;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.SimpleRationale;
import io.github.libzeal.zeal.logic.evaluation.TerminalEvaluation;
import io.github.libzeal.zeal.report.tree.TreeLimits;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.stream.IntStream;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static io.github.libzeal.zeal.report.test.NamedExpressions.and;
import static io.github.libzeal.zeal.report.test.NamedExpressions.f;
import static io.github.libzeal.zeal.report.test.NamedExpressions.majority;
import static io.github.libzeal.zeal.report.test.NamedExpressions.t;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonTreeTest {

    private static final TreeLimits LIMITS = new TreeLimits(10, 100, 100, 10, 10);

    // Only the names, outcomes, and structure of the tree
    private static String write(final Evaluation evaluation, final TreeLimits limits) {

        final JsonWriter json = new JsonWriter();

        JsonTree.write(json, evaluation, limits);

        return json.toString()
                .replace('"', '\'')
                .replaceAll("'(expected|actual)':\\{[^{}]*},?", "")
                .replaceAll("'hint':'[^']*',?", "")
                .replace(",}", "}");
    }

    private static String write(final Expression expression, final TreeLimits limits) {
        return write(expression.evaluate(defaults()), limits);
    }

    @Test
    void givenEvaluatedAndSkippedChildren_whenWrite_thenNestedInParent() {
        assertEquals(
                "'evaluation':{'name':'AND','outcome':'failed','children':["
                        + "{'name':'a','outcome':'passed'},"
                        + "{'name':'b','outcome':'failed','cause':true},"
                        + "{'name':'c','outcome':'skipped','decidedBy':['b']}]}",
                write(and("AND", t("a"), f("b"), t("c")), LIMITS)
        );
    }

    @Test
    void givenDuration_whenWrite_thenNanosecondsWritten() {

        final Evaluation evaluation = new TerminalEvaluation(
                false, Phrase.of("a"), new SimpleRationale("expected", "actual"), Duration.ofNanos(5)
        );

        assertEquals(
                "'evaluation':{'name':'a','outcome':'failed','cause':true,'durationNanos':5}",
                write(evaluation, LIMITS)
        );
    }

    @Test
    void givenCollapsedChildren_whenWrite_thenCountedInParent() {
        assertEquals(
                "'evaluation':{'name':'AND','outcome':'failed','children':["
                        + "{'name':'b','outcome':'failed','cause':true}],'omitted':{'children':2}}",
                write(and("AND", t("a"), f("b"), t("c")), new TreeLimits(10, 0, 100, 10, 10))
        );
    }

    @Test
    void givenElidedLevels_whenWrite_thenCountedInNextChild() {
        assertEquals(
                "'evaluation':{'name':'AND','outcome':'failed','children':["
                        + "{'name':'b','outcome':'failed','cause':true,'omitted':{'levels':1}}]}",
                write(and("AND", and("INNER", f("b"))), new TreeLimits(10, 100, 100, 0, 10))
        );
    }

    @Test
    void givenDecidedByMoreThanTen_whenWrite_thenRestCounted() {

        final Expression[] children = IntStream.range(0, 21)
                .mapToObj(i -> f("e" + i))
                .toArray(Expression[]::new);
        final String json = write(majority("MAJORITY", children), LIMITS);

        assertTrue(json.contains("'e9'],'omitted':{'decidedBy':1}"), json);
    }
}
