package io.github.libzeal.zeal.logic.format.text.layout;

import io.github.libzeal.zeal.logic.config.OutputConfiguration;
import io.github.libzeal.zeal.logic.evaluation.Cause;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.format.text.DetailedTextEvaluationFormatter;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.github.libzeal.zeal.logic.config.ZealConfiguration.defaults;
import static io.github.libzeal.zeal.logic.test.NamedExpressions.*;
import static org.junit.jupiter.api.Assertions.*;

class BlocksTest {

    @Test
    void givenBlocks_whenRender_thenStackedInOrderWithFullWidth() {

        final Block width = new Block() {

            @Override
            public Lines render(final int available) {
                return Lines.of(String.valueOf(available));
            }

            @Override
            public Block mark(final Symbols symbols) {
                return this;
            }
        };

        assertEquals(
                Lines.of("a", "40", "b", "c"),
                Blocks.stacked()
                        .add(Line.of("a"))
                        .add(width)
                        .addAll(List.of(Line.of("b"), Line.of("c")))
                        .render(40)
        );
    }

    @Test
    void givenCondition_whenAddIf_thenBlockOnlyCreatedIfTrue() {
        assertEquals(
                Lines.of("a"),
                Blocks.stacked()
                        .addIf(true, () -> Line.of("a"))
                        .addIf(false, () -> fail("The block should not be created"))
                        .render(40)
        );
    }

    @Test
    void givenNoBlocks_whenRender_thenEmpty() {
        assertEquals(Lines.empty(), Blocks.stacked().render(40));
    }

    @Test
    void givenFailedEvaluation_whenRebuiltFromBlocks_thenSameAsDetailedFormatter() {

        final Evaluation evaluation = and("AND", t("first"), f("second")).evaluate(defaults());
        final Cause.Trace trace = evaluation.cause().traces().getFirst();
        final String detailed = new DetailedTextEvaluationFormatter().format(evaluation, OutputConfiguration.defaults());

        final Table rootCause = Table.dividedBy(Divider.onlyFirstLine(" : "))
                .row("Expression", Paragraph.of(trace.rootCause().name().text()))
                .row("Expected", Paragraph.of(trace.expected().text()))
                .row("Actual", Paragraph.of(trace.actual().text()))
                .rowIf(trace.hint().isPresent(), () -> Table.Row.of("Hint", Paragraph.of(trace.hint().orElseThrow().text())))
                .row("Cause trace", Paragraph.of(trace.toString()));

        final String rebuilt = Section.of(Blocks.indented(2, rootCause))
                .heading("Root Cause:")
                .spaceAbove(1)
                .spaceBelow(1)
                .render(120)
                .toString();

        assertTrue(detailed.contains("\n" + rebuilt + "\n"), detailed);
    }
}
