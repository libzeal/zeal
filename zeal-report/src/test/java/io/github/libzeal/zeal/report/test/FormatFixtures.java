package io.github.libzeal.zeal.report.test;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import io.github.libzeal.zeal.logic.evaluation.*;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Evaluated;
import io.github.libzeal.zeal.logic.operator.AndExpression;
import io.github.libzeal.zeal.report.formatter.FormatConfiguration;
import io.github.libzeal.zeal.report.formatter.text.TextFormatter;
import io.github.libzeal.zeal.report.formatter.text.block.Block;
import io.github.libzeal.zeal.report.formatter.text.block.Divider;
import io.github.libzeal.zeal.report.formatter.text.block.Lines;
import io.github.libzeal.zeal.report.formatter.text.block.Space;
import io.github.libzeal.zeal.report.formatter.text.block.Table;
import io.github.libzeal.zeal.report.formatter.text.layout.DiffFormatter;
import io.github.libzeal.zeal.report.formatter.text.layout.DiffPart;
import io.github.libzeal.zeal.report.formatter.text.theme.Theme;

import org.jspecify.annotations.Nullable;

import java.time.Duration;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;

import static io.github.libzeal.zeal.report.test.NamedExpressions.t;
import static io.github.libzeal.zeal.report.test.Rationales.rationale;

public final class FormatFixtures {

    private FormatFixtures() {
    }

    public static Evaluation parent(final Duration elapsedTime, final DirectCause cause, final Evaluation... children) {
        return parentOf(
                elapsedTime, cause, Arrays.stream(children)
                        .map(Evaluated::new)
                        .toArray(SkippableEvaluation[]::new)
        );
    }

    public static Evaluation parentOf(
            final Duration elapsedTime, final DirectCause cause,
            final SkippableEvaluation... children
    ) {

        final Rationale rationale = rationale("someExpectedParent", "someActualParent", "someHintParent");
        final List<Expression> expressions = Arrays.stream(children)
                .map(child -> t(child.name().toString()))
                .toList();

        return CompoundEvaluation.of(
                AndExpression.named(Phrase.of("parent"), expressions), false, rationale, elapsedTime,
                cause, List.of(children)
        );
    }

    public static Evaluation failingParentWithRootCauses(final int count) {

        final Rationale rationale = new SimpleRationale("expected", "actual");
        final List<Evaluation> children = IntStream.rangeClosed(1, count)
                .mapToObj(i -> (Evaluation) new TerminalEvaluation(false, ConditionName.of("e" + i), rationale, Duration.ZERO))
                .toList();

        return parent(Duration.ZERO, DirectCause.of(children), children.toArray(Evaluation[]::new));
    }

    // A trace through evaluations with the supplied names, from the first name
    // down to a failing root cause with the last name and the supplied values.
    // Each evaluation has a single child, so the names are never numbered, and
    // each fails, so the trace is not negated
    public static Cause.Trace traceOf(
            final String expected,
            final String actual,
            final @Nullable String hint,
            final String... names
    ) {

        final Rationale rootCauseRationale = rationale(expected, actual, hint);
        final Rationale parentRationale = new SimpleRationale("someExpectedParent", "someActualParent");
        Evaluation evaluation = new TerminalEvaluation(false, ConditionName.of(names[names.length - 1]), rootCauseRationale, Duration.ZERO);

        for (int i = names.length - 2; i >= 0; i--) {
            evaluation = CompoundEvaluation.of(
                    AndExpression.named(ConditionName.of(names[i]), List.of(t(evaluation.name().toString()))),
                    false, parentRationale, Duration.ZERO,
                    DirectCause.of(evaluation), List.of(new Evaluated(evaluation))
            );
        }

        return evaluation.cause().traces().getFirst();
    }

    // Displays the parts of a diff as suggested by DiffFormatter#format
    public static Lines renderDiff(final List<DiffPart> parts) {

        final Table table = Table.dividedBy(Divider.onlyFirstLine(" : "));
        final Set<String> labeled = new HashSet<>();

        for (final DiffPart part : parts) {

            final String label = switch (part) {
                case DiffPart.Expected ignored -> "Expected";
                case DiffPart.Actual ignored -> "Actual";
                case DiffPart.Combined ignored -> "Difference";
                case DiffPart.Changes ignored -> "Changes";
            };

            table.row(labeled.add(label) ?
                    Table.Row.of(label, part.content()) :
                    Table.Row.unlabeled(part.content()));
        }

        return table.render(new Space(200, Theme.defaults().plainSymbols()));
    }

    // Displays a block with the default theme, in the same way as a report
    public static String displayed(final Block block, final FormatConfiguration configuration) {

        final Theme theme = Theme.defaults();

        return block
                .render(new Space(new TextFormatter().maximumLineWidth(), theme.symbolsFor(configuration)))
                .toText(theme.colorsFor(configuration));
    }

    // Removes the elapsed times, which vary between runs
    public static String withoutDurations(final String text) {
        return text.replaceAll(" \\(\\d[^)]*\\)", "");
    }
}
