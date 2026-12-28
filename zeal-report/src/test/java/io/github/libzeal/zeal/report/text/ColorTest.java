package io.github.libzeal.zeal.report.text;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Names;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;
import io.github.libzeal.zeal.logic.evaluation.SimpleRationale;
import io.github.libzeal.zeal.logic.evaluation.TerminalEvaluation;
import io.github.libzeal.zeal.report.TextReportConfiguration;
import io.github.libzeal.zeal.report.ReportConfiguration;
import io.github.libzeal.zeal.report.text.block.Line;
import io.github.libzeal.zeal.report.text.block.Role;
import io.github.libzeal.zeal.report.text.block.Run;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;

import static io.github.libzeal.zeal.report.test.NamedExpressions.and;
import static io.github.libzeal.zeal.report.test.NamedExpressions.f;
import static io.github.libzeal.zeal.report.test.NamedExpressions.or;
import static io.github.libzeal.zeal.report.test.NamedExpressions.t;
import static io.github.libzeal.zeal.report.text.FormatFixtures.displayed;
import static io.github.libzeal.zeal.report.text.FormatFixtures.failingParentWithRootCauses;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ColorTest {

    private static final DetailedTextEvaluationFormatter FORMATTER = new DetailedTextEvaluationFormatter();
    private static final ReportConfiguration COLOR = ReportConfiguration.defaults().withText(text -> text.withColorOn());

    // Shows color codes as readable tags, such as <red>[F]</>
    private static String tagged(final String text) {
        return text
                .replace("\u001B[0m", "</>")
                .replace("\u001B[1m", "<bold>")
                .replace("\u001B[1;31m", "<bold red>")
                .replace("\u001B[1;32m", "<bold green>")
                .replace("\u001B[31m", "<red>")
                .replace("\u001B[32m", "<green>")
                .replace("\u001B[38;5;244m", "<gray>")
                .replace("\u001B[38;5;131m", "<soft red>")
                .replace("\u001B[38;5;65m", "<soft green>")
                .replace("\u001B[38;5;217;48;5;52m", "<removed>")
                .replace("\u001B[38;5;157;48;5;22m", "<added>");
    }

    private static String report(final Expression expression) {
        return report(expression.evaluate(EvaluationConfiguration.defaults()));
    }

    private static String report(final Evaluation evaluation) {
        return tagged(FORMATTER.format(evaluation, COLOR));
    }

    private static String treeOf(final Expression expression) {

        final String report = report(expression);

        return report.substring(report.indexOf("<bold>Evaluation</>\n") + "<bold>Evaluation</>\n".length());
    }

    // ------------------------------------------------------------------------
    // Reports
    // ------------------------------------------------------------------------

    @Test
    void givenFailure_whenFormat_thenCauseStandsOut() {
        assertEquals(
                """
                <bold>f</> <bold red>failed</>: expected true, actual false

                <bold>Root Cause</>
                  <gray>Expression</> <gray> : </><bold>f</>
                  <gray>Expected</>   <gray> : </>true
                  <gray>Actual</>     <gray> : </>false
                  <gray>Cause trace : </>all -> <bold>f</>

                <bold>Evaluation</>
                <red>[F]</> all
                    <soft green>[T]</> <gray>t</>
                    <bold red>[F]</> <bold>f</>  <bold red><-- Root cause</>
                    <gray>[-]</> <gray>s</> <gray>(skipped)</>""",
                report(and("all", t("t"), f("f"), t("s")))
        );
    }

    @Test
    void givenPass_whenFormat_thenDecidingEvaluationStandsOut() {
        assertEquals(
                """
                <bold>any</> <bold green>passed</>

                <bold>Evaluation</>
                <green>[T]</> any
                    <soft red>[F]</> <gray>f</>
                    <bold green>[T]</> <bold>t</>  <bold green><-- Decided by</>
                    <gray>[-]</> <gray>s</> <gray>(skipped)</>""",
                report(or("any", f("f"), t("t"), t("s")))
        );
    }

    @Test
    void givenDiff_whenFormat_thenColorsReplaceMarkers() {

        final Description.Diff.Pair diff = Description.Diff.between("the cat sat", "the cat sit");
        final Evaluation evaluation = new TerminalEvaluation(
                false,
                Names.of("e"),
                new SimpleRationale(diff.expected(), null, diff.actual(), null, null),
                Duration.ZERO
        );

        final String report = report(evaluation);

        assertTrue(report.contains(": </>\"the cat s<removed>a</>t\"\n"), report);
        assertTrue(report.contains(": </>\"the cat s<added>i</>t\"\n"), report);
        assertFalse(report.contains("[-a-]"), report);
    }

    @Test
    void givenRootCausesLeftOut_whenFormat_thenCaptionIsGray() {

        final String report = report(failingParentWithRootCauses(102));

        assertTrue(report.contains("<gray>(+"), report);
        assertTrue(report.contains(" more root causes)</>\n"), report);
    }

    @Test
    void givenColorOff_whenFormat_thenNoCodes() {

        final Evaluation evaluation = and("all", t("t"), f("f")).evaluate(EvaluationConfiguration.defaults());

        assertFalse(FORMATTER.format(evaluation, ReportConfiguration.defaults()).contains("\u001B"));
    }

    // ------------------------------------------------------------------------
    // Evaluations that did not contribute to the result
    // ------------------------------------------------------------------------

    @Test
    void givenChildBelowEvaluationThatDidNotContribute_whenFormat_thenGrayAsWell() {
        assertEquals(
                """
                <red>[F]</> all
                    <soft green>[T]</> <gray>any</>
                        <soft green>[T]</> <gray>t</>
                    <bold red>[F]</> <bold>f</>  <bold red><-- Root cause</>""",
                treeOf(and("all", or("any", t("t")), f("f")))
        );
    }

    @Test
    void givenAllChildrenContributed_whenFormat_thenNoneAreGray() {

        final String tree = treeOf(and("all", t("a"), t("b")));

        assertFalse(tree.contains("<gray>"), tree);
        assertFalse(tree.contains("<soft"), tree);
    }

    // ------------------------------------------------------------------------
    // Themes
    // ------------------------------------------------------------------------

    private static String colored(final Role... roles) {
        return tagged(displayed(Line.of(Run.text("Frodo").as(roles)), TextReportConfiguration.defaults().withColorOn()));
    }

    @Test
    void givenMultipleRoles_whenColor_thenCombined() {
        assertEquals("<bold red>Frodo</>", colored(Role.FAILED, Role.DECISIVE));
        assertEquals("<soft red>Frodo</>", colored(Role.FAILED, Role.NONCONTRIBUTOR));
        assertEquals("<green>Frodo</>", colored(Role.PASSED));
        assertEquals("<gray>Frodo</>", colored(Role.CAPTION));
    }

    @Test
    void givenMultipleColors_whenColor_thenLastRoleUsed() {
        assertEquals("<added>Frodo</>", colored(Role.ADDED, Role.FAILED));
    }

    @Test
    void givenNoStyle_whenColor_thenNoCodes() {
        assertEquals("Frodo", colored());
        assertEquals("Frodo", colored(Role.SYMBOL));
    }

    @Test
    void givenChanges_whenPlain_thenMarkersShown() {

        final Line line = Line.of(
                Run.text("Frodo").as(Role.REMOVED),
                Run.group(List.of(Run.text("Sam")), Role.ADDED)
        );

        assertEquals("[-Frodo-]{+Sam+}", displayed(line, TextReportConfiguration.defaults()));
    }
}
