package io.github.libzeal.zeal.report.thirdparty;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.describe.Description.Diff;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.SimpleRationale;
import io.github.libzeal.zeal.logic.evaluation.TerminalEvaluation;
import io.github.libzeal.zeal.logic.operator.Operators;
import io.github.libzeal.zeal.logic.unary.StringEqualityBuilder;
import io.github.libzeal.zeal.report.FailedAssertion;
import io.github.libzeal.zeal.report.Report;
import io.github.libzeal.zeal.report.formatter.FormatConfiguration;
import io.github.libzeal.zeal.report.formatter.Formatter;
import io.github.libzeal.zeal.report.formatter.text.*;
import io.github.libzeal.zeal.report.formatter.text.block.*;
import io.github.libzeal.zeal.report.formatter.text.layout.DefaultTreeStyle;
import io.github.libzeal.zeal.report.formatter.text.layout.DescribedValue;
import io.github.libzeal.zeal.report.formatter.text.layout.DetailedLayout;
import io.github.libzeal.zeal.report.formatter.text.layout.DiffFormatter;
import io.github.libzeal.zeal.report.formatter.text.layout.DiffPart;
import io.github.libzeal.zeal.report.formatter.text.layout.Layout;
import io.github.libzeal.zeal.report.formatter.text.layout.Summary;
import io.github.libzeal.zeal.report.formatter.text.layout.Tree;
import io.github.libzeal.zeal.report.formatter.text.layout.TreeStyle;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Builds formatters the way a third party would, from outside the formatter
 * package and using only its public SDK, to check that the SDK is enough to
 * build them.
 */
class ThirdPartyFormatterTest {

    private static Evaluation failedDiff(final String expected, final String actual) {

        final Diff.Pair pair = Diff.between(expected, actual);

        return new TerminalEvaluation(
                false,
                ConditionName.of("isEqualTo"),
                new SimpleRationale(pair.expected(), null, pair.actual(), null, null),
                Duration.ofMillis(3)
        );
    }

    /**
     * Marks removed text with {@code [-...-]} and added text with
     * {@code {+...+}}, showing both strings in a single part.
     */
    private static final class InlineDiffFormatter implements DiffFormatter {

        @Override
        public List<DiffPart> format(
                final Diff expected,
                final Diff actual,
                final int maximumWidth,
                final int maximumLines
        ) {

            final StringBuilder text = new StringBuilder();

            for (final Diff.Segment segment : expected.segments()) {
                switch (segment) {
                    case Diff.Removed removed -> text.append("[-").append(removed.text()).append("-]");
                    case Diff.Updated updated -> text.append("[-").append(updated.text()).append("-]");
                    case Diff.Captured captured -> text.append(captured.text());
                    case Diff.Omitted ignored -> text.append("...");
                }
            }

            text.append(" => ");

            for (final Diff.Segment segment : actual.segments()) {
                switch (segment) {
                    case Diff.Added added -> text.append("{+").append(added.text()).append("+}");
                    case Diff.Updated updated -> text.append("{+").append(updated.text()).append("+}");
                    case Diff.Captured captured -> text.append(captured.text());
                    case Diff.Omitted ignored -> text.append("...");
                }
            }

            return List.of(new DiffPart.Combined(Paragraph.of(text.toString()).maximumLines(maximumLines)));
        }
    }

    @Test
    void givenThirdPartyDiffFormatter_whenFormat_thenItsPartsShown() {

        final DetailedLayout configuration = DetailedLayout.defaults()
                .withRootCauses(rootCauses -> rootCauses.withDiffFormatter(new InlineDiffFormatter()));

        final String text = new TextFormatter(configuration)
                .format(failedDiff("Not all those who wander", "Not all those who wonder"), FormatConfiguration.defaults()).text();

        assertTrue(text.contains("Difference  : Not all those who w[-a-]nder => Not all those who w{+o+}nder"), text);
    }

    @Test
    void givenThirdPartyTreeStyle_whenFormat_thenItsLinesShown() {

        final TreeStyle style = new DefaultTreeStyle() {

            @Override
            public Block rootCause(final Description name, final Evaluation evaluation, final int number, final int total) {
                return Line.of(name.toString()).prefix("[F] ").suffix("  <-- You shall not pass!");
            }
        };
        final DetailedLayout configuration = DetailedLayout.defaults().withTree(tree -> tree.withStyle(style));

        final Evaluation evaluation = Operators.and(
                StringEqualityBuilder.equalTo("Frodo").build().bind("Frodo"),
                StringEqualityBuilder.equalTo("Frodo").build().bind("Gollum")
        ).evaluate(defaults());

        final String text = new TextFormatter(configuration).format(evaluation, FormatConfiguration.defaults()).text();

        assertTrue(text.contains("[F] isEqualTo[Frodo] #2  <-- You shall not pass!"), text);
    }

    private static final class ComparisonLayout implements Layout {

        @Override
        public Block arrange(final Evaluation evaluation) {
            return Blocks.stacked()
                    .add(Summary.of(evaluation))
                    .add(Section.of(
                            Table.dividedBy(Divider.onlyFirstLine(" = "))
                                    .row("Expected", DescribedValue.of(Description.of("Frodo")))
                                    .row("Actual", DescribedValue.of(Description.of(List.of("Sam", "Gollum"))))
                    ).heading(Heading.of("Details")).spaceAbove(1))
                    .add(Section.of(Tree.of(evaluation, DetailedLayout.defaults().tree())).heading("Evaluation").spaceAbove(1));
        }

        @Override
        public Block arrangeFailure(final FailedAssertion failure) {
            return Blocks.stacked()
                    .add(Line.of(failure.message().orElse("You shall not pass!")))
                    .add(arrange(failure.evaluation()));
        }
    }

    @Test
    void givenThirdPartyLayout_whenFormatFailure_thenItDecidesWholeMessage() {

        final Formatter formatter = new TextFormatter(new ComparisonLayout());
        final FailedAssertion failure = FailedAssertion.of(failedDiff("Frodo", "Gollum"), null);

        assertEquals(
                "You shall not pass!\n" + formatter.format(failure.evaluation(), FormatConfiguration.defaults()).text(),
                formatter.formatFailure(failure, FormatConfiguration.defaults()).text()
        );
    }

    /**
     * A formatter that does not create text from blocks.
     */
    private static final class XmlFormatter implements Formatter {

        @Override
        public Report format(final Evaluation evaluation, final FormatConfiguration configuration) {
            return new Report("<evaluation passed='" + evaluation.isTrue() + "'/>");
        }

        @Override
        public Report formatFailure(final FailedAssertion failure, final FormatConfiguration configuration) {

            final StringBuilder xml = new StringBuilder("<failure>");

            failure.message().ifPresent(message -> xml.append("<message>").append(message).append("</message>"));
            xml.append(format(failure.evaluation(), configuration));

            return new Report(xml.append("</failure>").toString());
        }
    }

    @Test
    void givenThirdPartyFormatter_whenFormatFailure_thenComposedFromEveryPart() {

        final FailedAssertion failure = FailedAssertion.of(failedDiff("Frodo", "Gollum"), "Mellon");

        assertEquals(
                "<failure><message>Mellon</message><evaluation passed='false'/></failure>",
                new XmlFormatter().formatFailure(failure, FormatConfiguration.defaults()).text()
        );
    }

    @Test
    void givenThirdPartyLayout_whenFormat_thenComposedFromPublicBlocks() {

        final Formatter formatter = new TextFormatter(new ComparisonLayout());
        final String text = formatter.format(failedDiff("Frodo", "Gollum"), FormatConfiguration.defaults()).text();

        assertEquals(
                String.join("\n",
                        "isEqualTo failed: expected Frodo, actual Gollum",
                        "",
                        "Details:",
                        "Expected = Frodo",
                        "Actual   = [Sam, Gollum]",
                        "",
                        "Evaluation:",
                        "[F] isEqualTo (3ms)"
                ),
                text
        );
    }
}
