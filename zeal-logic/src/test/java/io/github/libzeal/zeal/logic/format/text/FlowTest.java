package io.github.libzeal.zeal.logic.format.text;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FlowTest {

    @Test
    void givenContentThatFits_whenLines_thenSingleLine() {
        assertEquals(List.of("Not all"), lines("Not all", 10, 5));
    }

    @Test
    void givenContentWiderThanLine_whenLines_thenBrokenAtLastBreakThatFits() {
        assertEquals(List.of("Not all", "those who", "wander"), lines("Not all those who wander", 9, 5));
    }

    @Test
    void givenGapAtBreak_whenLines_thenWholeGapDropped() {
        assertEquals(List.of("Not", "all"), lines("Not   all", 5, 5));
    }

    @Test
    void givenContentTooWideForLine_whenLines_thenSplit() {
        assertEquals(List.of("Ring", "bear", "er"), lines("Ringbearer", 4, 5));
    }

    @Test
    void givenGapAtStartOfLine_whenLines_thenLineNotBrokenThere() {
        assertEquals(List.of(" Sam"), lines(" Sam", 4, 5));
    }

    @Test
    void givenGapAtEndThatDoesNotFit_whenLines_thenNextLineStartsWithRest() {
        assertEquals(List.of("Sam ", " "), lines("Sam  ", 4, 5));
    }

    @Test
    void givenMoreLinesThanMaximum_whenLines_thenRemainingStartsAtGapBeforeIt() {

        final Flow.Result result = Flow.lines(new Words("Frodo Sam Merry"), 5, 2);

        assertEquals(List.of("Frodo", "Sam"), lines("Frodo Sam Merry", result));
        assertEquals(9, result.remaining());
    }

    @Test
    void givenWidthOfEachLine_whenLines_thenEachLineFitsItsWidth() {

        final String text = "Not all those who wander";

        assertEquals(
                List.of("Not all", "those", "who", "wander"),
                lines(text, Flow.lines(new Words(text), line -> line == 0 ? 9 : 6, 5))
        );
    }

    @Test
    void givenNoWidth_whenLines_thenEveryLineShowsSomething() {
        assertEquals(List.of("a", "b"), lines("ab", 0, 5));
    }

    @Test
    void givenSplitThatPlacesNothing_whenLines_thenLineHoldsOnePosition() {

        final Words source = new Words("Sam") {
            @Override
            public int split(final int start, final int limit) {
                return start;
            }
        };

        assertEquals(List.of("S", "a", "m"), lines("Sam", Flow.lines(source, 1, 5)));
    }

    @Test
    void givenContentWiderThanEveryLine_whenLines_thenEachLineHoldsOnePosition() {

        // Nothing fits within the width, such as a character that is wider than
        // the line and cannot be split
        final Words source = new Words("Sam ") {
            @Override
            public int fitEnd(final int start, final int width) {
                return start;
            }
        };

        assertEquals(List.of("S", "a", "m", " "), lines("Sam ", Flow.lines(source, 1, 5)));
    }

    private static List<String> lines(final String text, final int width, final int maximumLines) {
        return lines(text, Flow.lines(new Words(text), width, maximumLines));
    }

    private static List<String> lines(final String text, final Flow.Result result) {

        final List<String> lines = new ArrayList<>();

        for (int i = 0; i < result.count(); i++) {
            lines.add(text.substring(result.start(i), result.end(i)));
        }

        return lines;
    }

    // Characters that break at runs of spaces and are split at the width
    private static class Words implements Flow.Source {

        private final String text;

        private Words(final String text) {
            this.text = text;
        }

        @Override
        public boolean isEnd(final int position) {
            return position >= text.length();
        }

        @Override
        public int fitEnd(final int start, final int width) {
            return Math.min(text.length(), start + width);
        }

        @Override
        public int lastBreak(final int start, final int limit) {
            return TextBreaks.lastBreak(text, start, limit);
        }

        @Override
        public int gapEnd(final int position) {
            return TextBreaks.spacesEnd(text, position, text.length());
        }

        @Override
        public int split(final int start, final int limit) {
            return limit;
        }
    }
}
