package io.github.libzeal.zeal.report.formatter.text.block;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FlowTest {

    @Test
    void givenContentThatFits_whenLines_thenSingleLine() {
        assertEquals(List.of("Not all"), lines(10, 5, Run.text("Not all")));
    }

    @Test
    void givenContentWiderThanLine_whenLines_thenBrokenAtLastBreakThatFits() {
        assertEquals(List.of("Not all", "those who", "wander"), lines(9, 5, Run.text("Not all those who wander")));
    }

    @Test
    void givenGapAtBreak_whenLines_thenWholeGapDropped() {
        assertEquals(List.of("Not", "all"), lines(5, 5, Run.text("Not   all")));
    }

    @Test
    void givenContentTooWideForLine_whenLines_thenSplit() {
        assertEquals(List.of("Ring", "bear", "er"), lines(4, 5, Run.text("Ringbearer")));
    }

    @Test
    void givenGapAtStartOfLine_whenLines_thenLineNotBrokenThere() {
        assertEquals(List.of(" Sam", "Gamg", "ee"), lines(4, 5, Run.text(" Sam Gamgee")));
    }

    @Test
    void givenGapAtEndThatDoesNotFit_whenLines_thenNextLineStartsWithRest() {
        assertEquals(List.of("Sam ", " "), lines(4, 5, Run.text("Sam  ")));
    }

    @Test
    void givenMoreLinesThanMaximum_whenLines_thenGapBeforeHiddenTextCounted() {
        assertEquals(List.of("Frodo", "Sa...", "(+7 characters)"), lines(5, 2, Run.text("Frodo Sam Merry")));
    }

    @Test
    void givenNoWidth_whenLines_thenEveryLineShowsSomething() {
        assertEquals(List.of("a", "b"), lines(0, 5, Run.text("ab")));
    }

    @Test
    void givenNoRuns_whenLines_thenSingleEmptyLine() {
        assertEquals(List.of(""), lines(5, 5));
    }

    @Test
    void givenOrdinaryText_whenLines_thenRunsCollectedOnce() {

        final List<Long> reaches = new ArrayList<>();
        final Run[] runs = {Run.text("Not all those who wander are lost ".repeat(100))};

        Flow.lines(
                reach -> {
                    reaches.add(reach);
                    return collect(reach, runs);
                }, List.of(), 20, 3, hidden -> Lines.of("(+" + hidden + " characters)")
        );

        assertEquals(1, reaches.size());
    }

    @Test
    void givenGapLongerThanWhatIsCollected_whenLines_thenMoreCollected() {

        final List<Long> reaches = new ArrayList<>();
        final Run[] runs = {Run.text("Frodo" + " ".repeat(100) + "Sam")};
        final Lines lines = Flow.lines(
                reach -> {
                    reaches.add(reach);
                    return collect(reach, runs);
                }, List.of(), 5, 2, hidden -> Lines.of("(+" + hidden + " characters)")
        );

        assertEquals(Lines.of("Frodo", "Sam"), lines);
        assertTrue(reaches.size() > 1, "Collected " + reaches.size() + " times");
    }

    @Test
    void givenTextNeverCollectedInFull_whenLines_thenCollectingStops() {

        final Lines lines = Flow.lines(
                reach -> {
                    final RunText.Builder text = RunText.builder(reach, 1);
                    text.add((SingleRun) Run.text("Frodo"));
                    text.skip(3);
                    return text.build();
                }, List.of(), 5, 2, hidden -> Lines.of("(+" + hidden + " characters)")
        );

        assertEquals(Lines.of("Frodo", "(+3 characters)"), lines);
    }

    @Test
    void givenRunsPastReach_whenLines_thenCountedWithoutBeingShown() {
        assertEquals(
                List.of("Frodo...", "(+33 characters)"),
                lines(8, 1, Run.text("Frodo Baggins"), Run.text(" of the Shire"), Run.text(" and"), Run.text(" Bag End"))
        );
    }

    private static List<String> lines(final int width, final int maximumLines, final Run... runs) {
        return Flow.lines(reach -> collect(reach, runs), List.of(), width, maximumLines, hidden -> Lines.of("(+" + hidden + " characters)"))
                .asList();
    }

    private static RunText collect(final long reach, final Run... runs) {

        final RunText.Builder text = RunText.builder(reach, runs.length);
        int index = 0;

        while (index < runs.length && !text.isFull()) {
            text.add((SingleRun) runs[index++]);
        }

        for (; index < runs.length; index++) {
            text.skip(runs[index].count());
        }

        return text.build();
    }
}
