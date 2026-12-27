package io.github.libzeal.zeal.logic.format.text.layout;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

import static java.util.Objects.requireNonNull;

/**
 * Text that is kept on a single line. If the line is too wide, the text is cut
 * and ends with an ellipsis, while its prefix and suffix are always shown in
 * full. For example:
 * <pre>{@code
 * Line.of("The Road goes ever on and on")
 *         .prefix("Bilbo: ")
 *         .suffix(" (song)")
 *         .render(30);
 * }</pre>
 * This creates:
 * <pre>{@code
 * Bilbo: The Road goes... (song)
 * }</pre>
 *
 * @author Justin Albano
 */
public final class Line implements Block {

    private final List<Run> text;
    private List<Run> prefix = List.of();
    private List<Run> suffix = List.of();
    private int minimumWidth = Block.MINIMUM_WIDTH;

    private Line(final List<Run> text) {
        this.text = text;
    }

    /**
     * Creates a line with the supplied text.
     *
     * @param text
     *         The text of the line, which should not be escaped already. The
     *         line escapes backslashes and invisible characters, such as line
     *         breaks and tabs, when it is rendered.
     *
     * @return This line (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied text is {@code null}.
     */
    public static Line of(final String text) {
        return of(Run.text(text));
    }

    // TODO Review generated documentation
    /**
     * Creates a line whose text is made of the supplied runs, so that parts of
     * it can have different roles. If the line is too wide, it is cut at its
     * end, regardless of how many runs it has. A line is never wrapped, so how
     * the runs are wrapped does not matter.
     *
     * @param text
     *         The runs.
     *
     * @return The line.
     *
     * @throws NullPointerException
     *         Any of the supplied runs are {@code null}.
     */
    public static Line of(final Run... text) {
        return new Line(List.of(text));
    }

    /**
     * Sets what is shown before the text, which is never cut.
     *
     * @param prefix
     *         The prefix, including any space between it and the text.
     *
     * @return This line (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied prefix is {@code null}.
     */
    public Line prefix(final String prefix) {
        return prefix(Run.text(prefix));
    }

    // TODO Review generated documentation
    /**
     * Sets what is shown before the text, which is never cut.
     *
     * @param prefix
     *         The runs of the prefix, including any space between it and the
     *         text.
     *
     * @return This line (fluent interface).
     *
     * @throws NullPointerException
     *         Any of the supplied runs are {@code null}.
     */
    public Line prefix(final Run... prefix) {

        this.prefix = List.of(prefix);

        return this;
    }

    /**
     * Sets what is shown after the text, which is never cut.
     *
     * @param suffix
     *         The suffix, including any space between it and the text.
     *
     * @return This line (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied suffix is {@code null}.
     */
    public Line suffix(final String suffix) {
        return suffix(Run.text(suffix));
    }

    // TODO Review generated documentation
    /**
     * Sets what is shown after the text, which is never cut.
     *
     * @param suffix
     *         The runs of the suffix, including any space between it and the
     *         text.
     *
     * @return This line (fluent interface).
     *
     * @throws NullPointerException
     *         Any of the supplied runs are {@code null}.
     */
    public Line suffix(final Run... suffix) {

        this.suffix = List.of(suffix);

        return this;
    }

    /**
     * Sets the width that the text can always use, even if the line becomes
     * wider than the space it was given. This keeps the text readable when
     * little space is left for it, such as when it is deeply indented.
     *
     * @param minimumWidth
     *         The minimum width of the text, excluding the prefix and suffix.
     *         Text is never cut to fewer than 4 characters (a single character
     *         and the ellipsis), and a minimum width greater than
     *         {@link Block#MAXIMUM_WIDTH} is treated as
     *         {@link Block#MAXIMUM_WIDTH}.
     *
     * @return This line (fluent interface).
     */
    public Line minimumWidth(final int minimumWidth) {

        this.minimumWidth = Math.clamp(minimumWidth, Block.MINIMUM_WIDTH, Block.MAXIMUM_WIDTH);

        return this;
    }

    // TODO Review generated documentation
    /**
     * Creates a block that shows this line if it fits whole, and the supplied
     * line if it does not. For example, details can be left out completely
     * rather than being cut:
     * <pre>{@code
     * Line.of("Frodo failed: expected Sam, actual Gollum")
     *         .orElse(Line.of("Frodo failed"))
     *         .render(20);
     * }</pre>
     *
     * @param shorter
     *         The line that is shown if this one does not fit. It is cut if it
     *         does not fit either.
     *
     * @return The block.
     *
     * @throws NullPointerException
     *         The supplied line is {@code null}.
     */
    public Block orElse(final Line shorter) {
        return new Preferred(this, requireNonNull(shorter));
    }

    @Override
    public Line mark(final Symbols symbols) {

        final Marker marker = Marker.of(symbols);

        if (!changes(marker, text) && !changes(marker, prefix) && !changes(marker, suffix)) {
            return this;
        }

        final Line marked = new Line(List.copyOf(marker.marked(text)));

        marked.prefix = List.copyOf(marker.marked(prefix));
        marked.suffix = List.copyOf(marker.marked(suffix));
        marked.minimumWidth = minimumWidth;

        return marked;
    }

    private static boolean changes(final Marker marker, final List<Run> runs) {

        for (int i = 0; i < runs.size(); i++) {
            if (marker.changes(runs.get(i))) {
                return true;
            }
        }

        return false;
    }

    @Override
    public Lines render(final int width) {

        final int available = Block.width(width);
        final List<SingleRun> before = single(prefix);
        final List<SingleRun> after = single(suffix);
        final LineText line = new LineText(before.size() + text.size() + after.size());
        int suffixLength = 0;

        for (int i = 0; i < before.size(); i++) {
            line.add(before.get(i));
        }

        for (int i = 0; i < after.size(); i++) {
            suffixLength += Escaper.escapedLength(after.get(i).text(), Integer.MAX_VALUE);
        }

        line.addShortened(single(text), Math.max(minimumWidth, available - line.length() - suffixLength));

        for (int i = 0; i < after.size(); i++) {
            line.add(after.get(i));
        }

        return Lines.of(line.build());
    }

    @SuppressWarnings("unchecked")
    private static List<SingleRun> single(final List<? extends Run> runs) {

        for (int i = 0; i < runs.size(); i++) {
            if (!(runs.get(i) instanceof SingleRun)) {
                return Marker.NONE.marked(runs);
            }
        }

        return (List<SingleRun>) runs;
    }

    private @Nullable Lines whole(final int available) {

        long length = 0;

        // Escaping never shortens text, so text that is too long is not escaped
        for (final Run run : text) {
            length += run.text().length();
        }

        if (length > available) {
            return null;
        }

        final Lines whole = render(Block.MAXIMUM_WIDTH);

        return whole.width() <= available ? whole : null;
    }

    private record Preferred(Line line, Line shorter) implements Block {

        @Override
        public Lines render(final int width) {

            final Lines whole = line.whole(Block.width(width));

            return whole == null ? shorter.render(width) : whole;
        }

        @Override
        public Block mark(final Symbols symbols) {
            return new Preferred(line.mark(symbols), shorter.mark(symbols));
        }
    }

    private static final class LineText {

        private final StringBuilder text = new StringBuilder(64);
        private final int runs;
        private List<Span> spans = List.of();

        private LineText(final int runs) {
            this.runs = runs;
        }

        int length() {
            return text.length();
        }

        void add(final Run run) {
            add(Escaper.escape(run.text()), run);
        }

        private void add(final String escaped, final Run run) {

            final int start = text.length();

            text.append(escaped);

            if (!run.roles().isEmpty() && !escaped.isEmpty()) {

                if (spans.isEmpty()) {
                    spans = new ArrayList<>(runs);
                }

                spans.add(new Span(start, text.length(), run.roles()));
            }
        }

        void addShortened(final List<SingleRun> runs, final int width) {

            final int start = text.length();
            final int available = Block.width(width);

            // Only as much of the text is escaped as can be shown
            for (final SingleRun run : runs) {
                if (text.length() - start <= available) {
                    add(Escaper.escapeStart(run.text(), available - (text.length() - start)), run);
                }
            }

            if (text.length() - start <= available) {
                return;
            }

            // The symbols that close the text are kept after the ellipsis
            final LineText closing = new LineText(1);

            closingSymbols(runs).forEach(closing::add);

            final String line = text.substring(start);
            final int kept = available - TextLayout.ELLIPSIS.length() - closing.length();
            final int end = start + TextBreaks.cut(line, Math.max(0, kept)).stripTrailing().length();

            text.setLength(end);
            spans = new ArrayList<>(spans);
            spans.removeIf(span -> span.start() >= end);
            spans.replaceAll(span -> new Span(span.start(), Math.min(span.end(), end), span.roles()));
            text.append(TextLayout.ELLIPSIS);

            final int closingStart = text.length();

            text.append(closing.text);
            spans.addAll(Span.moved(closing.spans, closingStart));
        }

        private static List<SingleRun> closingSymbols(final List<SingleRun> runs) {

            int first = runs.size();

            while (first > 0 && runs.get(first - 1) instanceof FixedRun) {
                first--;
            }

            return runs.subList(first, runs.size());
        }

        ArrangedLine build() {
            return new ArrangedLine(text.toString(), spans);
        }
    }
}
