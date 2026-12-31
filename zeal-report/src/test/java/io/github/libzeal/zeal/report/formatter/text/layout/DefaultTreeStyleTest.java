package io.github.libzeal.zeal.report.formatter.text.layout;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.SimpleRationale;
import io.github.libzeal.zeal.logic.evaluation.SkipCause;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Evaluated;
import io.github.libzeal.zeal.logic.evaluation.TerminalEvaluation;
import io.github.libzeal.zeal.report.formatter.text.block.Block;
import io.github.libzeal.zeal.report.formatter.text.block.Space;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.Duration;
import java.util.List;
import java.util.stream.Stream;

import static io.github.libzeal.zeal.report.test.NamedExpressions.t;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class DefaultTreeStyleTest {

    private static final TreeStyle STYLE = new DefaultTreeStyle();
    private static final Description NAME = Phrase.of("ring");
    private static final Evaluation PASSED = evaluation(true);
    private static final Evaluation FAILED = evaluation(false);

    private static Evaluation evaluation(final boolean result) {
        return new TerminalEvaluation(result, NAME, new SimpleRationale("expected", "actual"), null);
    }

    private static String text(final Block block) {
        return block.render(Space.of(100)).toString();
    }

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    private static Stream<Arguments> negatives() {
        return Stream.of(arguments(-1, 1, 1), arguments(1, -1, 1), arguments(1, 1, -1));
    }

    @ParameterizedTest
    @MethodSource("negatives")
    void givenNegative_whenConstruct_thenExceptionThrown(final int indent, final int depth, final int width) {
        assertThrows(IllegalArgumentException.class, () -> new DefaultTreeStyle(indent, depth, width));
    }

    // -------------------------------------------------------------------------
    // evaluation
    // -------------------------------------------------------------------------

    @Test
    void givenPassed_whenEvaluation_thenMarkedTrue() {
        assertEquals("[T] ring", text(STYLE.evaluation(NAME, PASSED)));
    }

    @Test
    void givenFailed_whenEvaluation_thenMarkedFalse() {
        assertEquals("[F] ring", text(STYLE.evaluation(NAME, FAILED)));
    }

    @Test
    void givenDuration_whenEvaluation_thenShownAfterName() {

        final Evaluation timed = new TerminalEvaluation(
                true, NAME, new SimpleRationale("expected", "actual"), Duration.ofMillis(10)
        );

        assertEquals("[T] ring (10ms)", text(STYLE.evaluation(NAME, timed)));
    }

    // -------------------------------------------------------------------------
    // noncontributor
    // -------------------------------------------------------------------------

    @Test
    void whenNoncontributor_thenSameTextAsEvaluation() {
        assertEquals("[T] ring", text(STYLE.noncontributor(NAME, PASSED)));
    }

    // -------------------------------------------------------------------------
    // decidingEvaluation
    // -------------------------------------------------------------------------

    @Test
    void whenDecidingEvaluation_thenMarked() {
        assertEquals("[T] ring  <-- Decided by", text(STYLE.decidingEvaluation(NAME, PASSED)));
    }

    // -------------------------------------------------------------------------
    // rootCause
    // -------------------------------------------------------------------------

    @Test
    void givenOnlyOne_whenRootCause_thenNotNumbered() {
        assertEquals("[F] ring  <-- Root cause", text(STYLE.rootCause(NAME, FAILED, 1, 1)));
    }

    @Test
    void givenSeveral_whenRootCause_thenNumbered() {
        assertEquals("[F] ring  <-- Root cause 2", text(STYLE.rootCause(NAME, FAILED, 2, 3)));
    }

    // -------------------------------------------------------------------------
    // skipped
    // -------------------------------------------------------------------------

    @Test
    void whenSkipped_thenMarkedSkipped() {

        final SkippableEvaluation.Skipped skipped = SkippableEvaluation.Skipped.of(t("ring"), SkipCause.of(FAILED));

        assertEquals("[-] ring (skipped)", text(STYLE.skipped(NAME, skipped)));
    }

    // -------------------------------------------------------------------------
    // collapsed
    // -------------------------------------------------------------------------

    @Test
    void whenCollapsed_thenCountedByOutcome() {
        assertEquals(
                "    (+2 more: 2 failed)",
                text(STYLE.collapsed(List.of(new Evaluated(FAILED), new Evaluated(FAILED))))
        );
    }

    // -------------------------------------------------------------------------
    // elided
    // -------------------------------------------------------------------------

    @Test
    void givenOneLevel_whenElided_thenSingular() {
        assertEquals("    (+1 level)", text(STYLE.elided(List.of(FAILED))));
    }

    @Test
    void givenSeveralLevels_whenElided_thenPlural() {
        assertEquals("    (+2 levels)", text(STYLE.elided(List.of(FAILED, FAILED))));
    }

    // -------------------------------------------------------------------------
    // indent
    // -------------------------------------------------------------------------

    @Test
    void givenDepth_whenIndent_thenFourSpacesPerLevel() {
        assertEquals(" ".repeat(8), STYLE.indent(2));
    }

    @Test
    void givenDepthBeyondMaximum_whenIndent_thenExtraLevelsCounted() {
        assertEquals("  +2 ", new DefaultTreeStyle(2, 1, 10).indent(3));
    }
}
