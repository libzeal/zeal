package io.github.libzeal.zeal.logic.format.text.layout;

import io.github.libzeal.zeal.logic.util.Truncation;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;

import static java.util.Objects.requireNonNull;

/**
 * Text that is wrapped onto as many lines as it needs, breaking between words
 * where possible. If the number of lines is limited and the text does not fit,
 * the last line ends with an ellipsis and is followed by a caption counting the
 * characters that were left out:
 * <pre>{@code
 * All we have to decide is what to
 * do with the time that is give...
 * (+6 characters)
 * }</pre>
 * A paragraph is made of {@link Run runs}, each of which says how its text is
 * wrapped and how much of the value it stands for. A paragraph of ordinary text
 * is made with {@link #of(String)}, and one of other runs, such as the items of
 * a list, with {@link #of(Run...)} or {@link #builder()}.
 *
 * @author Justin Albano
 */
public final class Paragraph implements Block {

    private static final String CHARACTER = "character";
    private static final String CHARACTERS = "characters";
    private static final int MOST_RUNS_EXPECTED = 128;

    private final Part[] parts;
    private final List<Run> closing;
    private final String unit;
    private final String units;
    private final int runsExpected;
    private int maximumLines = Integer.MAX_VALUE;
    private Set<Role> roles = Roles.of();
    private Marker marker = Marker.NONE;

    private Paragraph(final Part[] parts, final List<Run> closing, final String unit, final String units) {

        this.parts = parts;
        this.closing = closing;
        this.unit = unit;
        this.units = units;

        int runs = 0;

        for (final Part part : parts) {
            runs = Math.min(MOST_RUNS_EXPECTED, runs + part.size());
        }

        this.runsExpected = runs;
    }

    /**
     * Creates a paragraph of ordinary text. The number of lines is not limited
     * unless {@link #maximumLines(int)} is set.
     *
     * @param text
     *         The text of the paragraph, which should not be escaped already.
     *         The paragraph escapes backslashes and invisible characters, such
     *         as line breaks and tabs, when it is rendered.
     *
     * @return The paragraph.
     *
     * @throws NullPointerException
     *         The supplied text is {@code null}.
     * @see Run#text(String)
     */
    public static Paragraph of(final String text) {
        return of(Run.text(text));
    }

    /**
     * Creates a paragraph of text in which every space matters, so the spaces
     * at a break start the next line. The number of lines is not limited unless
     * {@link #maximumLines(int)} is set.
     *
     * @param text
     *         The text of the paragraph, which should not be escaped already.
     *         The paragraph escapes backslashes and invisible characters, such
     *         as line breaks and tabs, when it is rendered.
     *
     * @return The paragraph.
     *
     * @throws NullPointerException
     *         The supplied text is {@code null}.
     * @see Run#exact(String)
     */
    public static Paragraph ofExactly(final String text) {
        return of(Run.exact(text));
    }

    /**
     * Creates a paragraph of the supplied runs, which counts characters in its
     * caption. The number of lines is not limited unless
     * {@link #maximumLines(int)} is set.
     *
     * @param runs
     *         The runs, in the order that they are shown.
     *
     * @return The paragraph.
     *
     * @throws NullPointerException
     *         The supplied runs, or any of them, are {@code null}.
     */
    public static Paragraph of(final Run... runs) {
        return of(List.of(runs));
    }

    /**
     * Creates a paragraph of the supplied runs, which counts characters in its
     * caption. The number of lines is not limited unless
     * {@link #maximumLines(int)} is set.
     *
     * @param runs
     *         The runs, in the order that they are shown.
     *
     * @return The paragraph.
     *
     * @throws NullPointerException
     *         The supplied runs, or any of them, are {@code null}.
     */
    public static Paragraph of(final List<Run> runs) {
        return new Paragraph(new Part[]{new Runs(runs)}, List.of(), CHARACTER, CHARACTERS);
    }

    /**
     * Creates a builder of a paragraph, for paragraphs whose runs are made as
     * they are needed, such as the items of a long list, or that end with runs
     * that are always shown, such as a closing bracket.
     *
     * @return The builder.
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Limits the number of lines that the text can use.
     *
     * @param maximumLines
     *         The maximum number of lines, not counting the caption that is
     *         added if some of the text was left out.
     *
     * @return This paragraph.
     *
     * @throws IllegalArgumentException
     *         The supplied maximum is less than 1.
     */
    public Paragraph maximumLines(final int maximumLines) {

        if (maximumLines < 1) {
            throw new IllegalArgumentException(
                    "A paragraph requires at least one line, but the maximum was "
                            + maximumLines);
        }

        this.maximumLines = maximumLines;

        return this;
    }

    @Override
    public Lines render(final int width) {

        final int available = Block.width(width);
        final List<SingleRun> endings = endings();

        return Flow.lines(reach -> collect(reach, available, endings), endings, available, maximumLines, this::caption);
    }

    private Lines caption(final long hidden) {
        return Line.of(Run.text(Truncation.caption(hidden, unit, units)).as(Role.CAPTION))
                .mark(marker.symbols())
                .render(Block.MAXIMUM_WIDTH);
    }

    // TODO Review generated documentation
    /**
     * Sets the roles of the whole paragraph, which each of its runs has in
     * addition to its own. Any symbols are added once around the paragraph.
     *
     * @param roles
     *         The roles.
     *
     * @return This paragraph (fluent interface).
     *
     * @throws NullPointerException
     *         Any of the supplied roles are {@code null}.
     */
    public Paragraph as(final Role... roles) {

        this.roles = Roles.of(roles);

        return this;
    }

    @Override
    public Paragraph mark(final Symbols symbols) {

        final Marker added = Marker.of(symbols);

        if (!added.hasSymbols(roles) && !changes(added)) {
            return this;
        }

        final Paragraph marked = new Paragraph(parts, closing, unit, units);

        marked.maximumLines = maximumLines;
        marked.roles = roles;
        marked.marker = added;

        return marked;
    }

    private boolean changes(final Marker added) {

        if (added.hasSymbols(Roles.of(Role.CAPTION))) {
            return true;
        }

        for (final Part part : parts) {
            if (part.changes(added)) {
                return true;
            }
        }

        for (int i = 0; i < closing.size(); i++) {
            if (added.changes(closing.get(i))) {
                return true;
            }
        }

        return false;
    }

    private List<SingleRun> endings() {

        final List<SingleRun> endings = marker.within(roles).marked(closing);

        marker.close(roles, endings::add);

        return endings;
    }

    private RunText collect(final long reach, final int width, final List<SingleRun> endings) {

        // The runs past the reach are counted, but not made
        final RunText.Builder text = RunText.builder(reach, runsExpected);
        final Marker within = marker.within(roles);
        final Consumer<SingleRun> add = run -> text.add(shortened(run, width));

        marker.open(roles, add);

        for (final Part part : parts) {

            final int size = part.size();
            int index = 0;

            while (index < size && !text.isFull()) {
                within.mark(part.run(index++), add);
            }

            if (index < size) {
                text.skip(part.countFrom(index));
            }
        }

        // The closing runs are read after the others, like any other runs
        for (final SingleRun run : endings) {
            if (text.isFull()) {
                text.skip(run.count());
            }
            else {
                text.add(run);
            }
        }

        return text.build();
    }

    private static SingleRun shortened(final SingleRun run, final int width) {
        return run instanceof final FlowingRun flowing && flowing.isShortened() ?
                flowing.shortenedTo(width) :
                run;
    }

    /**
     * A builder of a {@link Paragraph}.
     */
    public static final class Builder {

        private final List<Part> parts = new ArrayList<>();
        private final List<Run> runs = new ArrayList<>();
        private final List<Run> closing = new ArrayList<>();
        private String unit = CHARACTER;
        private String units = CHARACTERS;

        private Builder() {
        }

        /**
         * Adds a run after the runs added so far.
         *
         * @param run
         *         The run.
         *
         * @return This builder.
         *
         * @throws NullPointerException
         *         The supplied run is {@code null}.
         */
        public Builder add(final Run run) {

            if (!closing.isEmpty()) {
                throw new IllegalStateException("Runs cannot be added after a closing run");
            }

            runs.add(requireNonNull(run));

            return this;
        }

        /**
         * Adds a run for each of the supplied items, with the supplied
         * separator between them, after the runs added so far. The run of an
         * item is made only when the paragraph reaches it, so the items of a
         * long list that are never shown are never made. Since an item that is
         * not reached is not made, it counts as one, whatever run it would be
         * made into:
         * <pre>{@code
         * Paragraph.builder()
         *         .add(Run.opening("["))
         *         .addAll(
         *                 List.of("Frodo", "Sam", "Merry", "Pippin"),
         *                 Run::item,
         *                 Run.separator(", ")
         *          )
         *         .closing(Run.closing("]"))
         *         .counting("more")
         *         .build()
         *         .maximumLines(1)
         *         .render(12);
         * }</pre>
         * <pre>{@code
         * [Frodo, ...]
         * (+3 more)
         * }</pre>
         *
         * @param items
         *         The items.
         * @param run
         *         The function that makes the run of an item.
         * @param separator
         *         The run between each item and the next, such as
         *         {@link Run#separator(String)}.
         * @param <T>
         *         The type of the items.
         *
         * @return This builder.
         *
         * @throws NullPointerException
         *         Any of the supplied arguments are {@code null}.
         */
        public <T> Builder addAll(
                final List<T> items,
                final Function<? super T, Run> run,
                final Run separator
        ) {

            if (!closing.isEmpty()) {
                throw new IllegalStateException("Runs cannot be added after a closing run");
            }

            addRuns();
            parts.add(new Items<>(items, run, separator));

            return this;
        }

        /**
         * Adds a run that closes the paragraph, such as a closing bracket,
         * after the runs added so far. Closing runs are shown even if the
         * paragraph is cut short, after the ellipsis, as in
         * {@code [Frodo, ...]}. No other runs can be added after a closing
         * run.
         *
         * @param run
         *         The run.
         *
         * @return This builder.
         *
         * @throws NullPointerException
         *         The supplied run is {@code null}.
         */
        public Builder closing(final Run run) {

            closing.add(requireNonNull(run));

            return this;
        }

        /**
         * Sets the unit of what the caption counts, for a unit that is the same
         * for any count, such as {@code more} in {@code (+1 more)} and
         * {@code (+3 more)}.
         * <p>
         * For a unit with a separate plural form (such as {@code "hobbit"} and
         * {@code "hobbits"}), use {@link #counting(String, String)}. By
         * default, the caption counts characters, such as
         * {@code (+240 characters)}.
         *
         * @param unit
         *         The unit, which is shown after the count.
         *
         * @return This builder.
         *
         * @throws NullPointerException
         *         The supplied unit is {@code null}.
         */
        public Builder counting(final String unit) {
            return counting(unit, unit);
        }

        /**
         * Sets the unit of what the caption counts, such as {@code hobbit} and
         * {@code hobbits} in {@code (+1 hobbit)} and {@code (+3 hobbits)},
         * respectively. By default, the caption counts characters, such as
         * {@code (+240 characters)}.
         *
         * @param singular
         *         The unit shown after a count of one.
         * @param plural
         *         The unit shown after any other count.
         *
         * @return This builder.
         *
         * @throws NullPointerException
         *         Any of the supplied units are {@code null}.
         */
        public Builder counting(final String singular, final String plural) {

            this.unit = requireNonNull(singular);
            this.units = requireNonNull(plural);

            return this;
        }

        /**
         * Builds the paragraph. The number of lines is not limited unless
         * {@link Paragraph#maximumLines(int)} is set.
         *
         * @return The paragraph.
         */
        public Paragraph build() {

            addRuns();

            return new Paragraph(parts.toArray(new Part[0]), List.copyOf(closing), unit, units);
        }

        private void addRuns() {
            if (!runs.isEmpty()) {
                parts.add(new Runs(runs));
                runs.clear();
            }
        }
    }

    /**
     * Runs added together, such as by {@link Builder#add(Run)} or
     * {@link Builder#addAll(List, Function, Run)}, which are read by index.
     */
    private sealed interface Part permits Runs, Items {

        int size();

        Run run(int index);

        /**
         * Sums the counts of the runs from the supplied index on, where a run
         * that has not been made counts as one.
         *
         * @param index
         *         The index of the first run counted.
         *
         * @return The sum of the counts.
         */
        long countFrom(int index);

        boolean changes(Marker marker);
    }

    private record Runs(Object[] runs) implements Part {

        private Runs(final List<Run> runs) {

            // The runs are copied without checking their type, which is
            // slower, since the list already holds only runs
            this(runs.toArray());

            for (final Object run : this.runs) {
                requireNonNull(run);
            }
        }

        @Override
        public int size() {
            return runs.length;
        }

        @Override
        public Run run(final int index) {
            return (Run) runs[index];
        }

        @Override
        public boolean changes(final Marker marker) {

            for (final Object run : runs) {
                if (marker.changes((Run) run)) {
                    return true;
                }
            }

            return false;
        }

        @Override
        public long countFrom(final int index) {

            long count = 0;

            for (int i = index; i < runs.length; i++) {
                count += run(i).count();
            }

            return count;
        }
    }

    private record Items<T>(
            List<T> items,
            Function<? super T, Run> run,
            Run separator
    ) implements Part {

        private Items(final List<T> items, final Function<? super T, Run> run, final Run separator) {
            this.items = requireNonNull(items);
            this.run = requireNonNull(run);
            this.separator = requireNonNull(separator);
        }

        @Override
        public int size() {

            // Even indices are items and odd indices are the separators
            // between them
            return Math.max(0, 2 * items.size() - 1);
        }

        @Override
        public Run run(final int index) {
            return index % 2 == 1 ? separator : requireNonNull(run.apply(items.get(index / 2)));
        }

        @Override
        public boolean changes(final Marker marker) {
            // The runs of the items are not known until they are read
            return true;
        }

        @Override
        public long countFrom(final int index) {
            return items.size() - (index + 1) / 2;
        }
    }
}
