package io.github.libzeal.zeal.report.formatter.text.block;

import io.github.libzeal.zeal.report.formatter.text.block.SingleRun.FixedRun;
import io.github.libzeal.zeal.report.formatter.text.block.SingleRun.FlowingRun;
import io.github.libzeal.zeal.report.formatter.text.theme.Role;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RunTextTest {

    private static FlowingRun run(final String text, final Role... roles) {
        return new FlowingRun(text, false, text.length(), false, Roles.of(roles));
    }

    private static RunText of(final SingleRun... runs) {

        // Starts with room for only one run, so it grows when more are added
        final RunText.Builder builder = RunText.builder(1_000, 1);

        for (final SingleRun run : runs) {
            builder.add(run);
        }

        return builder.build();
    }

    // -------------------------------------------------------------------------
    // Builder
    // -------------------------------------------------------------------------

    @Test
    void givenRuns_whenBuild_thenTextJoined() {

        final RunText text = of(run("Frodo "), run("Baggins"), run("!"));

        assertEquals("Frodo Baggins!", text.text());
        assertEquals(14, text.length());
        assertEquals(3, text.runCount());
        assertTrue(text.isComplete());
    }

    @Test
    void givenTextToEscape_whenAdd_thenEscaped() {
        assertEquals("Frodo\\nSam\\t", of(run("Frodo\n"), run("Sam\t")).text());
    }

    @Test
    void givenTextLongerThanReach_whenAdd_thenOnlyStartKept() {

        final RunText.Builder builder = RunText.builder(3, 1);

        assertFalse(builder.isFull());

        builder.add(run("Frodo Baggins"));

        assertTrue(builder.isFull());
        assertEquals("Frodo", builder.build().text());
        assertFalse(builder.build().isComplete());
    }

    @Test
    void givenSkippedCount_whenSkip_thenHiddenAndIncomplete() {

        final RunText.Builder builder = RunText.builder(1_000, 1);

        builder.add(run("Frodo"));
        builder.skip(7);

        assertEquals(7, builder.build().hiddenFrom(5));
        assertFalse(builder.build().isComplete());
    }

    // -------------------------------------------------------------------------
    // run, start, and end
    // -------------------------------------------------------------------------

    @Test
    void givenRuns_whenRun_thenRunAtIndex() {
        assertEquals(run("Sam"), of(run("Frodo"), run("Sam")).run(1));
    }

    @Test
    void givenRuns_whenStart_thenAfterPreviousRun() {
        assertEquals(5, of(run("Frodo"), run("Sam")).start(1));
    }

    @Test
    void givenRunBeforeLast_whenEnd_thenStartOfNext() {
        assertEquals(5, of(run("Frodo"), run("Sam")).end(0));
    }

    @Test
    void givenLastRun_whenEnd_thenEndOfText() {
        assertEquals(8, of(run("Frodo"), run("Sam")).end(1));
    }

    // -------------------------------------------------------------------------
    // runAt
    // -------------------------------------------------------------------------

    @Test
    void givenEachPosition_whenRunAt_thenRunWithThatCharacter() {

        final RunText text = of(run("ab"), run("cd"), run("ef"));

        assertEquals(
                List.of(0, 0, 1, 1, 2, 2),
                IntStream.range(0, 6).mapToObj(text::runAt).toList()
        );
    }

    // -------------------------------------------------------------------------
    // hiddenFrom
    // -------------------------------------------------------------------------

    @Test
    void givenPositionInsideRun_whenHiddenFrom_thenRestOfRunAndLaterRunsCounted() {
        assertEquals(2 + 3, of(run("Frodo"), run("Sam")).hiddenFrom(3));
    }

    @Test
    void givenEndOfText_whenHiddenFrom_thenNothingHidden() {
        assertEquals(0, of(run("Frodo"), run("Sam")).hiddenFrom(8));
    }

    @Test
    void givenRunThatIsAlwaysCounted_whenHiddenFrom_thenCountedEvenIfShown() {
        assertEquals(4, of(run("Frodo"), new FixedRun("...", 4, true, false, Roles.of())).hiddenFrom(8));
    }

    @Test
    void givenRunThatIsNotAlwaysCounted_whenHiddenFrom_thenNotCountedIfShown() {
        assertEquals(0, of(run("Frodo"), new FixedRun("...", 4, false, false, Roles.of())).hiddenFrom(8));
    }

    // -------------------------------------------------------------------------
    // spans
    // -------------------------------------------------------------------------

    @Test
    void givenNoRoles_whenSpans_thenNone() {
        assertEquals(List.of(), of(run("Frodo")).spans(0, 5));
    }

    @Test
    void givenEmptyLine_whenSpans_thenNone() {
        assertEquals(List.of(), of(run("Frodo", Role.LABEL)).spans(2, 2));
    }

    @Test
    void givenRunsWithRoles_whenSpans_thenCutToLineAndRelativeToItsStart() {
        assertEquals(
                List.of(new Span(0, 3, Set.of(Role.LABEL)), new Span(4, 6, Set.of(Role.CAPTION))),
                of(run("Frodo", Role.LABEL), run(" "), run("Sam", Role.CAPTION)).spans(2, 8)
        );
    }
}
