package io.github.libzeal.zeal.report.tree;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.evaluation.CompoundEvaluation;
import io.github.libzeal.zeal.logic.evaluation.DirectCause;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Evaluated;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation;
import io.github.libzeal.zeal.logic.operator.ExactlyExpression;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Stream;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static io.github.libzeal.zeal.report.test.NamedExpressions.and;
import static io.github.libzeal.zeal.report.test.NamedExpressions.f;
import static io.github.libzeal.zeal.report.test.NamedExpressions.or;
import static io.github.libzeal.zeal.report.test.NamedExpressions.t;
import static org.junit.jupiter.api.Assertions.assertEquals;

class TreePlannerTest {

    private static final TreeLimits LIMITS = new TreeLimits(10, 10, 100, 10, 10);

    private static List<String> plan(final Expression expression, final TreeLimits limits) {
        return plan(expression.evaluate(defaults()), limits);
    }

    private static List<String> plan(final Evaluation evaluation, final TreeLimits limits) {
        return new TreePlanner().plan(evaluation, evaluation.cause().traces(), limits)
                .stream()
                .map(entry -> entry.depth() + " " + describe(entry))
                .toList();
    }

    private static String describe(final TreeEntry entry) {
        return switch (entry) {
            case TreeEntry.Completed completed ->
                    completed.name() + (completed.isContributor() ? "" : " (noncontributor)");
            case TreeEntry.Deciding deciding -> deciding.name() + " (deciding)";
            case TreeEntry.RootCause cause ->
                    cause.name() + " (root cause " + cause.number() + " of " + cause.total() + ")";
            case TreeEntry.Skipped skipped -> skipped.name() + " (skipped)";
            case TreeEntry.Collapsed collapsed -> "collapsed " + collapsed.evaluations().size();
            case TreeEntry.Elided elided -> "elided " + elided.evaluations().size();
        };
    }

    @Test
    void givenTerminal_whenPlan_thenOnlyEntry() {
        assertEquals(List.of("0 a"), plan(f("a"), LIMITS));
    }

    @Test
    void givenFailed_whenPlan_thenRootCauseMarked() {
        assertEquals(
                List.of("0 AND", "1 a (noncontributor)", "1 b (root cause 1 of 1)", "1 c (skipped)"),
                plan(and("AND", t("a"), f("b"), t("c")), LIMITS)
        );
    }

    @Test
    void givenPassed_whenPlan_thenDecidingEvaluationMarked() {
        assertEquals(
                List.of("0 OR", "1 a (noncontributor)", "1 b (deciding)"),
                plan(or("OR", f("a"), t("b")), LIMITS)
        );
    }

    @Test
    void givenSkippedGroup_whenPlan_thenItsChildrenShown() {
        assertEquals(
                List.of("0 AND", "1 a (root cause 1 of 1)", "1 NEXT (skipped)", "2 b (skipped)"),
                plan(and("AND", f("a"), and("NEXT", t("b"))), LIMITS)
        );
    }

    @Test
    void givenMaximumChildren_whenPlan_thenOthersCollapsedExceptRootCause() {
        assertEquals(
                List.of("0 AND", "1 collapsed 2", "1 c (root cause 1 of 1)", "1 collapsed 1"),
                plan(and("AND", t("a"), t("b"), f("c"), t("d")), new TreeLimits(10, 0, 100, 10, 10))
        );
    }

    @Test
    void givenMaximumEntries_whenPlan_thenRestCollapsed() {
        assertEquals(
                List.of("0 AND", "1 a (noncontributor)", "1 collapsed 1", "1 c (root cause 1 of 1)"),
                plan(and("AND", t("a"), t("b"), f("c")), new TreeLimits(10, 10, 2, 10, 10))
        );
    }

    @Test
    void givenMaximumRootCauses_whenPlan_thenOtherRootCausesCollapsed() {
        assertEquals(
                List.of("0 EXACTLY", "1 a (root cause 1 of 2)", "1 collapsed 1"),
                plan(ExactlyExpression.named("EXACTLY", 1, t("a"), t("b")), new TreeLimits(1, 10, 100, 10, 10))
        );
    }

    @Test
    void givenMaximumExpandedDepth_whenPlan_thenChildrenOfUnmarkedGroupCollapsed() {
        assertEquals(
                List.of("0 AND", "1 OR (noncontributor)", "2 collapsed 1", "1 b (root cause 1 of 1)"),
                plan(and("AND", or("OR", t("a")), f("b")), new TreeLimits(10, 10, 100, 10, 1))
        );
    }

    @Test
    void givenRootCauseBelowMaximumDepth_whenPlan_thenLevelsBetweenElided() {
        assertEquals(
                List.of("0 AND", "1 elided 1", "2 a (root cause 1 of 1)"),
                plan(and("AND", and("INNER", f("a"))), new TreeLimits(10, 10, 100, 0, 10))
        );
    }

    @Test
    void givenUnmarkedRootCauseBelowMaximumDepth_whenPlan_thenCollapsed() {
        assertEquals(
                List.of("0 EXACTLY", "1 a (root cause 1 of 2)", "1 collapsed 1"),
                plan(ExactlyExpression.named("EXACTLY", 1, t("a"), t("b")), new TreeLimits(1, 10, 100, 0, 10))
        );
    }

    @Test
    void givenNoRootCauseBelowMaximumDepth_whenPlan_thenAllChildrenCollapsed() {
        assertEquals(
                List.of("0 AND", "1 OR (noncontributor)", "2 collapsed 1", "1 b (root cause 1 of 1)"),
                plan(and("AND", or("OR", t("a")), f("b")), new TreeLimits(10, 10, 100, 1, 10))
        );
    }

    @Test
    void givenRootCauseAtMaximumDepth_whenPlan_thenItsChildrenCollapsed() {
        assertEquals(
                List.of("0 AND", "1 OR (root cause 1 of 1)", "2 collapsed 2"),
                plan(and("AND", or("OR", f("a"), f("b"))), new TreeLimits(10, 10, 100, 1, 10))
        );
    }

    @Test
    void givenSkippedGroupAtMaximumDepth_whenPlan_thenItsChildrenCollapsed() {
        assertEquals(
                List.of("0 AND", "1 a (root cause 1 of 1)", "1 NEXT (skipped)", "2 collapsed 1"),
                plan(and("AND", f("a"), and("NEXT", t("b"))), new TreeLimits(10, 10, 100, 1, 10))
        );
    }

    @Test
    void givenSkippedGroupAtMaximumExpandedDepth_whenPlan_thenItsChildrenCollapsed() {
        assertEquals(
                List.of("0 AND", "1 a (root cause 1 of 1)", "1 NEXT (skipped)", "2 collapsed 1"),
                plan(and("AND", f("a"), and("NEXT", t("b"))), new TreeLimits(10, 10, 100, 10, 1))
        );
    }

    private static Evaluation causedBy(final String name, final Evaluation... children) {
        return new CompoundEvaluation(
                false, ConditionName.of(name), children[0].rationale(), null, DirectCause.of(List.of(children)),
                Stream.of(children).<SkippableEvaluation>map(Evaluated::new).toList()
        );
    }

    @Test
    void givenSameRootCauseBelowMaximumDepthTwice_whenPlan_thenShownOnce() {

        final Evaluation shared = f("a").evaluate(defaults());

        assertEquals(
                List.of("0 AND", "1 elided 1", "2 a (root cause 1 of 2)"),
                plan(causedBy("AND", causedBy("OR", shared), causedBy("NOR", shared)), new TreeLimits(10, 10, 100, 0, 10))
        );
    }
}
