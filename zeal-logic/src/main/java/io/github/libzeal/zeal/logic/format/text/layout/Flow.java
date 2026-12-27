package io.github.libzeal.zeal.logic.format.text.layout;

import io.github.libzeal.zeal.logic.format.text.layout.Lines.EscapedLinedBuilder;
import io.github.libzeal.zeal.logic.util.Cuts;
import io.github.libzeal.zeal.logic.util.Truncation;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.LongFunction;

/**
 * Places the text of runs onto lines of a maximum width, filling each line
 * before starting the next (see {@link Run}). If the text needs more than the
 * maximum number of lines, the last line ends with an ellipsis, followed by the
 * closing runs, and a caption counts what was not shown.
 * <p>
 * A line breaks at the last place where it can break that still fits within the
 * width. Runs that cannot break and are too wide for a line by themselves are
 * split.
 * <p>
 * A <em>gap</em> is the spaces at a break, which are dropped, since the end of
 * the line stands in for them. There is no gap if the break has no spaces, or
 * if its run keeps them (see {@link Run#exact(String)}), in which case they
 * start the next line.
 * <p>
 * Every position of the text is either on a line, in a gap dropped between two
 * lines, or hidden after the last line:
 * <ul>
 *     <li>The gap after the last allowed line is hidden, like the text that
 *     follows it.</li>
 *     <li>A gap that ends the text is kept, since no line follows it: the part
 *     that fits stays on the line, and the rest starts the next line.</li>
 * </ul>
 *
 * @author Justin Albano
 */
final class Flow {

    private static final String ELLIPSIS = Truncation.ELLIPSIS;
    private static final long MOST_REACHED = Integer.MAX_VALUE / 2;

    private final RunText runs;
    private final String text;
    private final int width;
    private int[] starts;
    private int[] ends;
    private int lineCount = 0;
    private int remaining = 0;
    private boolean isCut = false;
    private boolean isOverrun = false;

    private Flow(final RunText runs, final int width, final int maximumLines) {

        this.runs = runs;
        this.text = runs.text();
        this.width = width;
        this.starts = new int[Math.clamp(maximumLines, 1, 8)];
        this.ends = new int[starts.length];

        flow(maximumLines);
    }

    /**
     * Places the text of runs onto lines.
     *
     * @param collect
     *         The function that collects the text of the runs, given the
     *         position past which no more text is needed.
     * @param closing
     *         The runs at the end of the runs that are shown even if the text
     *         is cut short.
     * @param width
     *         The maximum width of each line. A width less than 1 is treated as
     *         1.
     * @param maximumLines
     *         The maximum number of lines, not counting the caption. A maximum
     *         less than 1 is treated as 1.
     * @param caption
     *         Creates the caption from the count of what is hidden.
     *
     * @return The lines. Runs without text are placed onto a single, empty
     * line.
     */
    static Lines lines(
            final LongFunction<RunText> collect,
            final List<SingleRun> closing,
            final int width,
            final int maximumLines,
            final LongFunction<Lines> caption
    ) {

        final int lineWidth = Math.max(1, width);
        final int lines = Math.max(1, maximumLines);

        // A line holds at most a character more than its width, before the
        // gap after it, and is searched up to an ellipsis and a character past
        // its end, so the text up to a line past the last is enough, unless
        // the gaps or characters are very long
        long reach = Math.min(MOST_REACHED, (lines + 1L) * (lineWidth + 1L) + ELLIPSIS.length() + 2);

        while (true) {

            final RunText runs = collect.apply(reach);

            // Text that fits on a single line is shown as it is
            if (runs.isComplete() && runs.length() <= lineWidth) {

                final ArrangedLine line = new ArrangedLine(runs.text(), runs.spans(0, runs.length()));

                return withCaption(List.of(line), runs.hiddenFrom(runs.length()), caption);
            }

            final Flow flow = new Flow(runs, lineWidth, lines);

            if (!flow.isOverrun || reach == MOST_REACHED) {
                return flow.render(closing, caption);
            }

            reach = Math.min(MOST_REACHED, 2 * reach);
        }
    }

    private static Lines withCaption(
            final List<ArrangedLine> lines,
            final long hidden,
            final LongFunction<Lines> caption
    ) {

        // The lines were escaped when the runs were collected
        final EscapedLinedBuilder builder = Lines.builder(lines.size());

        for (final ArrangedLine line : lines) {
            builder.add(line);
        }

        final Lines shown = builder.build();

        return hidden > 0 ? shown.above(caption.apply(hidden)) : shown;
    }

    private static boolean isSeparator(final SingleRun run) {
        return run instanceof final FlowingRun flowing && flowing.count() == 0;
    }

    private static boolean dropsSpaces(final SingleRun run) {
        return switch (run) {
            case final FlowingRun flowing -> !flowing.keepsSpaces();
            case final WholeRun whole -> !whole.keepsSpaces();
            case final FixedRun ignored -> false;
        };
    }

    private void flow(final int maximumLines) {

        int start = 0;

        while (!isEnd(start) && lineCount < maximumLines) {

            // Every line holds at least one character, even if that character
            // is wider than the line
            final int limit = Math.max(start + 1, fitEnd(start));

            // The rest of the text fits on the line
            if (isEnd(limit)) {
                add(start, limit);
                start = limit;
                break;
            }

            final int lastBreak = lastBreak(start, limit, FlowingRun.class);

            // Runs that cannot break are split, still holding at least one
            // character
            final int position = lastBreak > start ? lastBreak : Math.max(start + 1, beforeOpening(split(start, limit), start));
            final int gapEnd = gapEnd(position);
            int end = gapStart(position, start);

            if (isEnd(gapEnd)) {

                // A character that is wider than the line ends past the limit,
                // in which case none of the gap after it fits
                final int furthestEnd = Math.max(end, limit);

                end = Math.clamp(gapEnd, end, furthestEnd);
                add(start, end);
                start = end;
            }
            else {
                add(start, end);
                start = lineCount < maximumLines ? gapEnd : end;
            }
        }

        remaining = start;
        isCut = !isEnd(start);
    }

    private void add(final int start, final int end) {

        if (lineCount == starts.length) {
            starts = Arrays.copyOf(starts, 2 * lineCount);
            ends = Arrays.copyOf(ends, 2 * lineCount);
        }

        starts[lineCount] = start;
        ends[lineCount] = end;
        lineCount++;
    }

    private Lines render(final List<SingleRun> closing, final LongFunction<Lines> caption) {

        final List<ArrangedLine> lines = new ArrayList<>(Math.max(1, lineCount));

        for (int i = 0; i < lineCount; i++) {
            lines.add(new ArrangedLine(text.substring(starts[i], ends[i]), runs.spans(starts[i], ends[i])));
        }

        if (!isCut) {
            return withCaption(lines, runs.hiddenFrom(remaining), caption);
        }

        // Text remains, so the maximum number of lines was reached, which is
        // at least one
        final int last = lineCount - 1;
        final int lineStart = starts[last];
        final Ending ending = Ending.of(closing);
        final int cutEnd = cutEnd(lineStart, ends[last], width - ending.width());
        final int shownEnd = beforeClosing(cutEnd, closing.size());

        lines.set(last, new ArrangedLine(
                text.substring(lineStart, shownEnd) + ending.text(),
                Span.join(runs.spans(lineStart, shownEnd), ending.spans(), shownEnd - lineStart)
        ));

        // Nothing of the last line is shown if not even a character fits
        // before the ending, in which case the gap before it is not shown
        // either. The closing runs are shown in the ending, so they are not
        // counted.
        final int countedFrom = shownEnd == lineStart && last > 0 ? ends[last - 1] : shownEnd;
        final long hidden = Math.max(0, runs.hiddenFrom(countedFrom) - ending.uncounted());

        return withCaption(lines, hidden, caption);
    }

    private boolean isEnd(final int position) {

        if (position < text.length()) {
            return false;
        }

        require(position);

        return true;
    }

    private void require(final long position) {

        // The text past the collected runs is not known, so a line that
        // depends on it is placed again once more of the runs are collected
        if (position >= text.length() && !runs.isComplete()) {
            isOverrun = true;
        }
    }

    private int fitEnd(final int start) {

        final long target = (long) start + width;

        if (target >= text.length()) {
            return text.length();
        }

        final int run = runs.runAt((int) target);

        if (!(runs.run(run) instanceof FixedRun)) {
            return (int) target;
        }

        // A decoration is never split, so the line ends before it, unless it
        // is the first thing on the line
        final int runStart = runs.start(run);

        return runStart > start ? runStart : runs.end(run);
    }

    private int lastBreak(final int start, final int limit, final Class<? extends SingleRun> kind) {

        require(limit + ELLIPSIS.length() + 1L);

        // Spaces kept at the start of a line are not a break, since breaking
        // there would leave a line of only spaces
        final int floor = TextBreaks.spacesEnd(text, start, Math.min(limit, text.length()));

        for (int run = runs.runAt(Math.min(limit, text.length() - 1)); run >= 0 && runs.end(run) > floor; run--) {

            if (kind.isInstance(runs.run(run))) {

                final int lastBreak = lastBreakOf(run, floor, limit);

                if (lastBreak > floor) {
                    return lastBreak;
                }
            }
        }

        return -1;
    }

    private int lastBreakOf(final int run, final int floor, final int limit) {

        if (runs.end(run) <= limit && isBreakAfter(run)) {
            return runs.end(run);
        }

        // A space at the start of the run is found by searching from just
        // before it, but a semicolon there belongs to the run before it
        final int runStart = runs.start(run);
        final int low = Math.max(floor, runStart - 1);
        final int high = Math.min(limit, runs.end(run) - 1);

        if (high <= low) {
            return -1;
        }

        final int lastBreak = TextBreaks.lastBreak(text, low, high);

        if (lastBreak == runStart && text.charAt(runStart) != ' ') {
            return high > runStart ? TextBreaks.lastBreak(text, runStart, high) : -1;
        }

        // A decoration that opens the run is kept with it, even if the run
        // starts with a space
        if (lastBreak == runStart && isOpening(runs.runAt(runStart - 1))) {
            return -1;
        }

        return lastBreak;
    }

    private boolean isBreakAfter(final int run) {

        // A line breaks after a semicolon that ends a run as it does after any
        // other, unless what follows is kept with the text before it
        final int end = runs.end(run);

        if (text.charAt(end - 1) != ';') {
            return false;
        }

        // Text remains after the line, so another run always follows
        return !isClosing(runs.runAt(end)) && Cuts.atOrBefore(text, end - 1, end) == end;
    }

    private boolean isOpening(final int run) {
        return runs.run(run) instanceof final FixedRun fixed && fixed.isOpening();
    }

    private boolean isClosing(final int run) {
        return runs.run(run) instanceof final FixedRun fixed && !fixed.isOpening();
    }

    private int gapStart(final int position, final int lineStart) {

        // The spaces before the break may belong to earlier runs. The line
        // still holds at least one character.
        int start = position;

        while (start - 1 > lineStart && text.charAt(start - 1) == ' ' && dropsSpaces(runs.run(runs.runAt(start - 1)))) {
            start--;
        }

        return start;
    }

    private int gapEnd(final int position) {

        // The spaces after the break may continue into later runs
        int end = position;
        int run = runs.runAt(position);

        while (run < runs.runCount() && dropsSpaces(runs.run(run))) {

            end = TextBreaks.spacesEnd(text, end, runs.end(run));

            if (end < runs.end(run)) {
                break;
            }

            run++;
        }

        require(end);

        return end;
    }

    private int split(final int start, final int limit) {

        // Runs that do not fit on a line by themselves break at the spaces of
        // their whole runs, if they have any
        final int lastBreak = lastBreak(start, limit, WholeRun.class);

        if (lastBreak > start) {
            return lastBreak;
        }

        final int run = runs.runAt(limit - 1);

        if (runs.run(run) instanceof FixedRun) {
            return keptWithClosing(run, start);
        }

        final int end = TextBreaks.lineEnd(text, Math.max(start, runs.start(run)), limit);

        require(end);

        // A character that is wider than the rest of the line starts the next
        // line, if anything comes before it on the line
        if (end > limit && runs.start(run) > start) {
            return runs.start(run);
        }

        return end >= runs.end(run) ? keptWithClosing(run, start) : end;
    }

    private int beforeOpening(final int position, final int lineStart) {

        // The decorations that open the text after the line start the next
        // line with it, unless the line holds nothing else but spaces
        final int floor = TextBreaks.spacesEnd(text, lineStart, position);
        int end = position;

        while (end > floor && isOpening(runs.runAt(end - 1))) {
            end = runs.start(runs.runAt(end - 1));
        }

        return end > floor ? end : position;
    }

    private int keptWithClosing(final int run, final int lineStart) {

        // A line split at the end of a run is moved back if a decoration that
        // closes the run follows, such as a closing quote, so that the
        // decoration is kept with the end of the text before it, rather than
        // starting the next line by itself
        final int position = runs.end(run);
        int next = run + 1;

        while (next < runs.runCount() && isClosing(next)) {
            next++;
        }

        if (next == runs.runCount()) {
            require(text.length());
        }

        int closed = run;

        while (closed > 0 && isClosing(closed)) {
            closed--;
        }

        if (next == run + 1 || runs.run(closed) instanceof FixedRun) {
            return position;
        }

        final int textStart = Math.max(lineStart, runs.start(closed));
        final int closingWidth = runs.end(next - 1) - runs.end(closed);
        final int target = Math.max(textStart, runs.end(closed) - closingWidth);
        final int keptEnd = TextBreaks.cutEnd(text, textStart, target);

        // Text that is too short to split is moved whole, unless the line
        // holds nothing else
        return keptEnd > lineStart ? keptEnd : position;
    }

    private int cutEnd(final int lineStart, final int lineEnd, final int width) {

        // A line cut short at a separator shows the separator whole, or the
        // last separator before it that fits
        final long target = (long) lineStart + width;

        for (int run = runs.runAt(lineEnd); run >= 0 && runs.end(run) > lineStart; run--) {
            if (isSeparator(runs.run(run)) && runs.end(run) <= target) {
                return runs.end(run);
            }
        }

        // Otherwise, the line is cut at the last character that fits. Text
        // remains after the line, so the last run ends past what fits, and
        // the search stops at it.
        int end = lineStart;

        for (int run = runs.runAt(lineStart); runs.start(run) < lineEnd; run++) {

            if (runs.end(run) <= target) {
                end = Math.min(runs.end(run), lineEnd);
                continue;
            }

            if (!(runs.run(run) instanceof FixedRun)) {
                final int cut = (int) Math.min(lineEnd, target);
                end = TextBreaks.cutEnd(text, Math.max(lineStart, runs.start(run)), cut);
            }

            break;
        }

        while (end > lineStart && text.charAt(end - 1) == ' ' && !(runs.run(runs.runAt(end - 1)) instanceof FixedRun)) {
            end--;
        }

        return end;
    }

    private int beforeClosing(final int position, final int closing) {

        // The closing runs are shown in the ending, so the text before them
        // ends the last line if they are reached
        if (closing == 0 || !runs.isComplete()) {
            return position;
        }

        return Math.min(position, runs.start(runs.runCount() - closing));
    }

    /**
     * The text that ends a line that is cut short: an ellipsis, followed by the
     * closing runs.
     *
     * @param text
     *         The text of the ending.
     * @param width
     *         The number of columns that the ending takes up.
     * @param uncounted
     *         The count of the closing runs that is not counted, since they are
     *         shown in the ending.
     */
    private record Ending(String text, int width, long uncounted, List<Span> spans) {

        private static Ending of(final List<SingleRun> closing) {

            final StringBuilder text = new StringBuilder(ELLIPSIS);
            final List<Span> spans = new ArrayList<>(0);
            long uncounted = 0;

            for (final SingleRun run : closing) {

                final int start = text.length();

                if (run instanceof final FixedRun fixed) {
                    text.append(fixed.text());
                    uncounted += fixed.isAlwaysCounted() ? 0 : fixed.count();
                }
                else {
                    text.append(Escaper.escape(run.text()));
                    uncounted += run.count();
                }

                if (!run.roles().isEmpty()) {
                    spans.add(new Span(start, text.length(), run.roles()));
                }
            }

            return new Ending(text.toString(), text.length(), uncounted, spans);
        }
    }
}
