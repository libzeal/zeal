package io.github.libzeal.zeal.logic.format.text.layout;

import io.github.libzeal.zeal.logic.util.Escaper;
import io.github.libzeal.zeal.logic.util.TextBreaks;
import io.github.libzeal.zeal.logic.util.Truncation;
import org.jspecify.annotations.Nullable;

import java.util.List;

import static java.util.Objects.requireNonNull;

// TODO - Updated documentation: The example is rendered within a Space
/**
 * Text that is kept on a single line. If the line is too wide, the text is cut
 * and ends with an ellipsis, while its prefix and suffix are always shown in
 * full. For example:
 * <pre>{@code
 * Line.of("The Road goes ever on and on")
 *         .prefix("Bilbo: ")
 *         .suffix(" (song)")
 *         .render(Space.of(30));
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
     *         .render(Space.of(20));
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

        requireNonNull(shorter);

        return space -> {

            final Lines whole = whole(space);

            return whole == null ? shorter.render(space) : whole;
        };
    }

    @Override
    public Lines render(final Space space) {

        final int available = Block.width(space.width());
        final Marker marker = Marker.of(space.symbols());
        final List<SingleRun> before = marker.marked(prefix);
        final List<SingleRun> after = marker.marked(suffix);
        final ArrangedLine.Builder line = new ArrangedLine.Builder(64);
        int suffixLength = 0;

        for (int i = 0; i < before.size(); i++) {
            add(line, before.get(i));
        }

        for (int i = 0; i < after.size(); i++) {
            suffixLength += Escaper.escapedLength(after.get(i).text(), Integer.MAX_VALUE);
        }

        addShortened(line, marker.marked(text), Math.max(minimumWidth, available - line.width() - suffixLength));

        for (int i = 0; i < after.size(); i++) {
            add(line, after.get(i));
        }

        return Lines.of(line.build());
    }

    private static void add(final ArrangedLine.Builder line, final SingleRun run) {
        line.add(Escaper.escape(run.text()), run.roles());
    }

    private @Nullable Lines whole(final Space space) {

        final int available = Block.width(space.width());
        long length = 0;

        // Escaping never shortens text, so text that is too long is not escaped
        for (final Run run : text) {
            length += run.text().length();
        }

        if (length > available) {
            return null;
        }

        final Lines whole = render(space.withWidth(Block.MAXIMUM_WIDTH));

        return whole.width() <= available ? whole : null;
    }

    private static void addShortened(final ArrangedLine.Builder line, final List<SingleRun> runs, final int width) {

        final int start = line.width();
        final int end = start + Block.width(width);

        // Only as much of the text is escaped as can be shown
        for (final SingleRun run : runs) {
            if (line.width() <= end) {
                line.add(Escaper.escapeStart(run.text(), end - line.width()), run.roles());
            }
        }

        if (line.width() <= end) {
            return;
        }

        // The symbols that close the text are kept after the ellipsis
        final ArrangedLine.Builder closing = new ArrangedLine.Builder(0);

        for (final SingleRun symbol : closingSymbols(runs)) {
            add(closing, symbol);
        }

        final int furthest = Math.max(start, end - Truncation.ELLIPSIS.length() - closing.width());

        final String kept = TextBreaks.cut(line.textFrom(start), furthest - start).stripTrailing();

        line.cutTo(start + kept.length())
                .add(Truncation.ELLIPSIS, Roles.of())
                .add(closing.build());
    }

    private static List<SingleRun> closingSymbols(final List<SingleRun> runs) {

        int first = runs.size();

        while (first > 0 && runs.get(first - 1) instanceof FixedRun) {
            first--;
        }

        return runs.subList(first, runs.size());
    }
}
