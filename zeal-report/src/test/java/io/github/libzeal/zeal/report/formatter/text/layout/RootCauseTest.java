package io.github.libzeal.zeal.report.formatter.text.layout;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.describe.Description.Diff;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.Rationale;
import io.github.libzeal.zeal.logic.evaluation.SimpleRationale;
import io.github.libzeal.zeal.logic.evaluation.TerminalEvaluation;
import io.github.libzeal.zeal.report.formatter.text.block.Line;
import io.github.libzeal.zeal.report.formatter.text.block.Lines;
import io.github.libzeal.zeal.report.formatter.text.block.Space;
import io.github.libzeal.zeal.report.formatter.text.layout.DetailedLayout.RootCausesConfiguration;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static io.github.libzeal.zeal.report.test.FormatFixtures.traceOf;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RootCauseTest {

    private static final RootCausesConfiguration CONFIGURATION = DetailedLayout.defaults().rootCauses();
    private static final RootCause ROOT_CAUSE =
            RootCause.of(traceOf("OPEN", "CLOSED", "Speak, friend", "Moria", "door"));

    // -------------------------------------------------------------------------
    // of
    // -------------------------------------------------------------------------

    @Test
    void givenTrace_whenOf_thenNamedAfterLastEvaluation() {
        assertEquals("door", ROOT_CAUSE.expression().toString());
    }

    @Test
    void givenTrace_whenOf_thenValuesAndHintOfLastEvaluation() {
        assertEquals("OPEN", ROOT_CAUSE.expected().toString());
        assertEquals("CLOSED", ROOT_CAUSE.actual().toString());
        assertEquals("Speak, friend", ROOT_CAUSE.hint().orElseThrow().toString());
    }

    @Test
    void givenNoHint_whenOf_thenNoHint() {
        assertEquals(Optional.empty(), RootCause.of(traceOf("OPEN", "CLOSED", null, "door")).hint());
    }

    @Test
    void givenValuesThatLookTheSame_whenOf_thenTypesAdded() {

        final Rationale rationale = new SimpleRationale(Description.of(1), null, Description.of(1L), null, null);
        final Evaluation evaluation = new TerminalEvaluation(false, ConditionName.of("ring"), rationale, null);
        final RootCause rootCause = RootCause.of(evaluation.cause().traces().getFirst());

        assertEquals("1 (Integer)", rootCause.expected().toString());
        assertEquals("1 (Long)", rootCause.actual().toString());
    }

    // -------------------------------------------------------------------------
    // block
    // -------------------------------------------------------------------------

    @Test
    void givenHint_whenBlock_thenEachPartLabeled() {
        assertEquals(
                Lines.of(
                        "Expression  : door",
                        "Expected    : OPEN",
                        "Actual      : CLOSED",
                        "Hint        : Speak, friend",
                        "Cause trace : Moria -> door"
                ),
                ROOT_CAUSE.block(CONFIGURATION).render(Space.of(80))
        );
    }

    @Test
    void givenOneName_whenBlock_thenTraceIsOnlyThatName() {
        assertEquals(
                Lines.of(
                        "Expression  : door",
                        "Expected    : OPEN",
                        "Actual      : CLOSED",
                        "Cause trace : door"
                ),
                RootCause.of(traceOf("OPEN", "CLOSED", null, "door")).block(CONFIGURATION).render(Space.of(80))
        );
    }

    @Test
    void givenLongTrace_whenBlock_thenNamesInMiddleCounted() {

        final RootCause rootCause = RootCause.of(traceOf("OPEN", "CLOSED", null, "a", "b", "c", "d", "e", "f"));
        final String text = rootCause.block(CONFIGURATION.withTraceNames(4, 2)).render(Space.of(80)).toString();

        assertTrue(text.endsWith("Cause trace : a -> b -> ... (+2) -> e -> f"), text);
    }

    @Test
    void givenDiff_whenBlock_thenFormattedByDiffFormatter() {

        final Diff.Pair diff = Diff.between("the cat sat", "the cat sit");
        final Rationale rationale = new SimpleRationale(diff.expected(), null, diff.actual(), null, null);
        final Evaluation evaluation = new TerminalEvaluation(false, ConditionName.of("ring"), rationale, null);
        final RootCausesConfiguration configuration = CONFIGURATION.withDiffFormatter(
                (expected, actual, width, lines) -> List.of(
                        new DiffPart.Combined(Line.of("first")), new DiffPart.Combined(Line.of("second"))
                )
        );

        assertEquals(
                Lines.of(
                        "Expression  : ring",
                        "Difference  : first",
                        "              second",
                        "Cause trace : ring"
                ),
                RootCause.of(evaluation.cause().traces().getFirst()).block(configuration).render(Space.of(80))
        );
    }

    @Test
    void givenOnlyExpectedIsDiff_whenBlock_thenValuesShown() {

        final Diff diff = Diff.between("the cat sat", "the cat sit").expected();

        assertValuesShown("the cat sat", "the cat ran", diff, Description.of("the cat ran"));
    }

    @Test
    void givenDiffWithoutChanges_whenBlock_thenValuesShown() {

        final Diff.Pair diff = Diff.between("the cat sat", "the cat sat");

        assertValuesShown("the cat sat", "the cat sat", diff.expected(), diff.actual());
    }

    private static void assertValuesShown(
            final String expectedText,
            final String actualText,
            final Description expected,
            final Description actual
    ) {

        final Rationale rationale = new SimpleRationale(expected, null, actual, null, null);
        final Evaluation evaluation = new TerminalEvaluation(false, ConditionName.of("cat"), rationale, null);

        assertEquals(
                Lines.of(
                        "Expression  : cat",
                        "Expected    : " + expectedText,
                        "Actual      : " + actualText,
                        "Cause trace : cat"
                ),
                RootCause.of(evaluation.cause().traces().getFirst()).block(CONFIGURATION).render(Space.of(80))
        );
    }

    @Test
    void givenDiffWithOnlyInsertion_whenBlock_thenDifferenceShown() {

        final Diff.Pair diff = Diff.between("The cat sat on the mat", "The cat xsat on the mat");
        final Rationale rationale = new SimpleRationale(diff.expected(), null, diff.actual(), null, null);
        final Evaluation evaluation = new TerminalEvaluation(false, ConditionName.of("cat"), rationale, null);
        final String text = RootCause.of(evaluation.cause().traces().getFirst())
                .block(CONFIGURATION)
                .render(Space.of(80))
                .toString();

        assertTrue(text.contains("Changes"), text);
    }
}
