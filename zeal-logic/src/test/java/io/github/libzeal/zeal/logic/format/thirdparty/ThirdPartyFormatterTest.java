package io.github.libzeal.zeal.logic.format.thirdparty;

import io.github.libzeal.zeal.logic.config.OutputConfiguration;
import io.github.libzeal.zeal.logic.describe.Names;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.Diff;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.SimpleRationale;
import io.github.libzeal.zeal.logic.evaluation.TerminalEvaluation;
import io.github.libzeal.zeal.logic.format.EvaluationFormatter;
import io.github.libzeal.zeal.logic.format.text.*;
import io.github.libzeal.zeal.logic.format.text.layout.*;
import io.github.libzeal.zeal.logic.format.text.layout.Space;
import io.github.libzeal.zeal.logic.operator.Operators;
import io.github.libzeal.zeal.logic.unary.StringEqualityBuilder;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;

import static io.github.libzeal.zeal.logic.config.ZealConfiguration.defaults;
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
                Names.of("isEqualTo"),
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
                    default -> text.append(segment.text());
                }
            }

            text.append(" => ");

            for (final Diff.Segment segment : actual.segments()) {
                switch (segment) {
                    case Diff.Added added -> text.append("{+").append(added.text()).append("+}");
                    case Diff.Updated updated -> text.append("{+").append(updated.text()).append("+}");
                    default -> text.append(segment.text());
                }
            }

            return List.of(new DiffPart.Combined(Paragraph.of(text.toString()).maximumLines(maximumLines)));
        }
    }

    @Test
    void givenThirdPartyDiffFormatter_whenFormat_thenItsPartsShown() {

        final TextConfiguration configuration = TextConfiguration.defaults()
                .withRootCauses(rootCauses -> rootCauses.withDiffFormatter(new InlineDiffFormatter()));

        final String text = new DetailedTextEvaluationFormatter(configuration)
                .format(failedDiff("Not all those who wander", "Not all those who wonder"), OutputConfiguration.defaults());

        assertTrue(text.contains("Difference  : Not all those who w[-a-]nder => Not all those who w{+o+}nder"), text);
    }

    @Test
    void givenThirdPartyTreeStyle_whenFormat_thenItsLinesShown() {

        final TreeStyle style = new DefaultTreeStyle() {

            @Override
            public Block rootCause(final Description name, final Evaluation evaluation, final int number, final int total) {
                return Line.of(name.text()).prefix("[F] ").suffix("  <-- You shall not pass!");
            }
        };
        final TextConfiguration configuration = TextConfiguration.defaults().withTree(tree -> tree.withStyle(style));

        final Evaluation evaluation = Operators.and(
                StringEqualityBuilder.equalTo("Frodo").build().bind("Frodo"),
                StringEqualityBuilder.equalTo("Frodo").build().bind("Gollum")
        ).evaluate(defaults());

        final String text = new DetailedTextEvaluationFormatter(configuration).format(evaluation, OutputConfiguration.defaults());

        assertTrue(text.contains("[F] isEqualTo[Frodo] #2  <-- You shall not pass!"), text);
    }

    @Test
    void givenThirdPartyEvaluationFormatter_whenFormat_thenComposedFromPublicBlocks() {

        final TextConfiguration configuration = TextConfiguration.defaults();
        final EvaluationFormatter formatter = (evaluation, output) -> Blocks.stacked()
                .add(Summary.of(evaluation))
                .add(Section.of(
                        Table.dividedBy(Divider.onlyFirstLine(" = "))
                                .row("Expected", DescribedValue.of(Description.of("Frodo")))
                                .row("Actual", DescribedValue.of(Description.of(List.of("Sam", "Gollum"))))
                ).heading(Heading.of("Details")).spaceAbove(1))
                .add(Section.of(Tree.of(evaluation, configuration.tree())).heading("Evaluation:").spaceAbove(1))
                .render(Space.of(60))
                .toString();

        final String text = formatter.format(failedDiff("Frodo", "Gollum"), OutputConfiguration.defaults());

        assertEquals(
                String.join("\n",
                        "isEqualTo failed: expected Frodo, actual Gollum",
                        "",
                        "Details",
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
