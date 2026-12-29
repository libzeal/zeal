package io.github.libzeal.zeal.report.text.block;

import io.github.libzeal.zeal.logic.evaluation.Cause;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.report.ReportConfiguration;
import io.github.libzeal.zeal.report.text.TextFormatter;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static io.github.libzeal.zeal.report.test.NamedExpressions.*;
import static org.junit.jupiter.api.Assertions.*;

class BlocksTest {

    @Test
    void givenBlocks_whenRender_thenStackedInOrderWithFullWidth() {

        final Block width = space -> Lines.of(String.valueOf(space.width()));

        assertEquals(
                Lines.of("a", "40", "b", "c"),
                Blocks.stacked()
                        .add(Line.of("a"))
                        .add(width)
                        .addAll(List.of(Line.of("b"), Line.of("c")))
                        .render(Space.of(40))
        );
    }

    @Test
    void givenCondition_whenAddIf_thenBlockOnlyCreatedIfTrue() {
        assertEquals(
                Lines.of("a"),
                Blocks.stacked()
                        .addIf(true, () -> Line.of("a"))
                        .addIf(false, () -> fail("The block should not be created"))
                        .render(Space.of(40))
        );
    }

    @Test
    void givenNoBlocks_whenRender_thenEmpty() {
        assertEquals(Lines.empty(), Blocks.stacked().render(Space.of(40)));
    }

    @Test
    void givenFailedEvaluation_whenRebuiltFromBlocks_thenSameAsDetailedFormatter() {

        final Evaluation evaluation = and("AND", t("first"), f("second")).evaluate(defaults());
        final Cause.Trace trace = evaluation.cause().traces().getFirst();
        final String detailed = new TextFormatter().format(evaluation, ReportConfiguration.defaults()).text();

        final Table rootCause = Table.dividedBy(Divider.onlyFirstLine(" : "))
                .row("Expression", Paragraph.of(trace.rootCause().name().toString()))
                .row("Expected", Paragraph.of(trace.expected().toString()))
                .row("Actual", Paragraph.of(trace.actual().toString()))
                .rowIf(trace.hint().isPresent(), () -> Table.Row.of("Hint", Paragraph.of(trace.hint().orElseThrow().toString())))
                .row("Cause trace", Paragraph.of(trace.toString()));

        final String rebuilt = Section.of(Blocks.indented(2, rootCause))
                .heading("Root Cause:")
                .spaceAbove(1)
                .spaceBelow(1)
                .render(Space.of(120))
                .toString();

        assertTrue(detailed.contains("\n" + rebuilt + "\n"), detailed);
    }
}
