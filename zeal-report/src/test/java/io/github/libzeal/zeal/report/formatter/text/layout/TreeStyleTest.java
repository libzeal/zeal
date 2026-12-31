package io.github.libzeal.zeal.report.formatter.text.layout;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation;
import io.github.libzeal.zeal.report.formatter.text.block.Block;
import io.github.libzeal.zeal.report.formatter.text.block.Line;
import io.github.libzeal.zeal.report.formatter.text.block.Lines;
import io.github.libzeal.zeal.report.formatter.text.block.Space;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static io.github.libzeal.zeal.report.test.NamedExpressions.f;
import static org.junit.jupiter.api.Assertions.assertEquals;

class TreeStyleTest {

    @Test
    void givenDefault_whenNoncontributor_thenSameAsEvaluation() {

        final Evaluation evaluation = f("ring").evaluate(defaults());
        final Block block = new NamesOnlyTreeStyle().noncontributor(Phrase.of("ring #2"), evaluation);

        assertEquals(Lines.of("ring #2"), block.render(Space.of(20)));
    }

    private static final class NamesOnlyTreeStyle implements TreeStyle {

        @Override
        public Block evaluation(final Description name, final Evaluation evaluation) {
            return Line.of(name.toString());
        }

        @Override
        public Block decidingEvaluation(final Description name, final Evaluation evaluation) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Block rootCause(final Description name, final Evaluation evaluation, final int number, final int total) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Block skipped(final Description name, final SkippableEvaluation.Skipped skipped) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Block collapsed(final List<SkippableEvaluation> evaluations) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Block elided(final List<Evaluation> evaluations) {
            throw new UnsupportedOperationException();
        }

        @Override
        public String indent(final int depth) {
            throw new UnsupportedOperationException();
        }
    }
}
