package io.github.libzeal.zeal.logic.format.text.layout;

import io.github.libzeal.zeal.logic.format.text.layout.Lines.EscapedLinedBuilder;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.IntFunction;
import java.util.function.Supplier;

import static java.util.Objects.requireNonNull;

/**
 * Rows of blocks whose columns line up. Each column is as wide as its widest
 * cell, except that the last cell of each row uses the rest of the width. For
 * example:
 * <pre>{@code
 * Table.dividedBy(Divider.onlyFirstLine(" : "))
 *         .row("Expected", Paragraph.of("Not all those who wander are lost"))
 *         .row("Hint", Paragraph.of("Compare the first word"))
 *         .render(30);
 * }</pre>
 * This creates:
 * <pre>{@code
 * Expected : Not all those who
 *            wander are lost
 * Hint     : Compare the first
 *            word
 * }</pre>
 *
 * @author Justin Albano
 */
public final class Table implements Block {

    private static final ArrangedLine EMPTY = new ArrangedLine("");

    private final Divider divider;
    private final List<Row> rows = new ArrayList<>();

    private Table(final Divider divider) {
        this.divider = requireNonNull(divider);
    }

    /**
     * Creates an empty table whose columns are separated by the supplied
     * divider. A row can use its own divider instead (see
     * {@link Row#dividedBy(Divider)}).
     *
     * @param divider
     *         The divider between the columns.
     *
     * @return The empty table.
     *
     * @throws NullPointerException
     *         The supplied divider is {@code null}.
     */
    public static Table dividedBy(final Divider divider) {
        return new Table(divider);
    }

    /**
     * Adds a row with a label and a value.
     *
     * @param label
     *         The label, which is kept on a single line.
     * @param value
     *         The value.
     *
     * @return This table (fluent interface).
     *
     * @throws NullPointerException
     *         Any of the supplied arguments are {@code null}.
     */
    public Table row(final String label, final Block value) {
        return row(Row.of(label, value));
    }

    /**
     * Adds a row.
     *
     * @param row
     *         The row to add.
     *
     * @return This table (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied row is {@code null}.
     */
    public Table row(final Row row) {

        rows.add(requireNonNull(row));

        return this;
    }

    /**
     * Adds a row if the supplied condition is true.
     *
     * @param condition
     *         Whether to add the row.
     * @param row
     *         Creates the row. This is only called if the condition is true.
     *
     * @return This table (fluent interface).
     *
     * @throws NullPointerException
     *         The condition is true and the created row is {@code null}.
     */
    public Table rowIf(final boolean condition, final Supplier<Row> row) {
        return condition ? row(row.get()) : this;
    }

    /**
     * Adds each of the supplied rows, in order.
     *
     * @param rows
     *         The rows to add.
     *
     * @return This table (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied collection is {@code null} or contains a
     *         {@code null} row.
     */
    public Table rows(final Collection<Row> rows) {

        rows.forEach(this::row);

        return this;
    }

    @Override
    public Lines render(final int requestedWidth) {

        final int width = Block.width(requestedWidth);

        // Every cell but the last in each row is rendered first, since the
        // widths of the columns depend on them
        final List<List<Lines>> leading = new ArrayList<>(rows.size());

        for (final Row row : rows) {
            leading.add(row.renderLeading(width));
        }


        final int[] columnWidths = columnWidths(leading);
        final int[] dividerWidths = dividerWidths();
        final List<Lines> rendered = new ArrayList<>(rows.size());

        for (int i = 0; i < rows.size(); i++) {
            rendered.add(render(rows.get(i), leading.get(i), columnWidths, dividerWidths, width));
        }

        return Lines.stack(rendered);
    }

    private int[] columnWidths(final List<List<Lines>> leading) {

        final int[] widths = new int[leadingColumns()];

        for (final List<Lines> cells : leading) {
            for (int column = 0; column < cells.size(); column++) {
                widths[column] = Math.max(widths[column], cells.get(column).width());
            }
        }

        return widths;
    }

    private int[] dividerWidths() {

        final int[] widths = new int[leadingColumns()];

        for (final Row row : rows) {
            for (int column = 0; column < row.cells.size() - 1; column++) {
                widths[column] = Math.max(widths[column], dividerOf(row).width());
            }
        }

        return widths;
    }

    private int leadingColumns() {
        int columns = 0;

        for (final Row row : rows) {
            columns = Math.max(columns, row.cells.size() - 1);
        }

        return columns;
    }

    private Divider dividerOf(final Row row) {
        return row.divider == null ? divider : row.divider;
    }

    private Lines render(
            final Row row,
            final List<Lines> leading,
            final int[] columnWidths,
            final int[] dividerWidths,
            final int width
    ) {

        int remainingWidth = width;

        for (int column = 0; column < leading.size(); column++) {
            remainingWidth -= columnWidths[column] + dividerWidths[column];
        }

        final Lines last = row.cells.getLast().render(Math.max(1, remainingWidth));
        int height = last.height();

        for (final Lines cell : leading) {
            height = Math.max(height, cell.height());
        }

        final Divider divider = dividerOf(row);
        final LineBuilder[] lines = new LineBuilder[height];

        for (int i = 0; i < height; i++) {
            lines[i] = new LineBuilder(Math.max(0, width));
        }

        // Each part starts in the same column on every line, just after the
        // widest line so far, and every cell is as high as the row, so that
        // the cells to its right line up even if it has no lines
        int start = 0;

        for (int column = 0; column < leading.size(); column++) {

            final List<ArrangedLine> cell = leading.get(column).arranged();

            start = append(lines, start, i -> i < cell.size() ? cell.get(i) : EMPTY, columnWidths[column]);
            start = append(lines, start, divider::line, dividerWidths[column]);
        }

        // Lines without anything to their right are not padded
        for (int i = 0; i < last.height(); i++) {
            lines[i].pad(start).append(last.arranged().get(i));
        }

        final EscapedLinedBuilder rendered = Lines.builder(height);

        for (final LineBuilder line : lines) {
            rendered.add(line.build());
        }

        return rendered.build();
    }

    private static int append(
            final LineBuilder[] lines,
            final int start,
            final IntFunction<ArrangedLine> part,
            final int width
    ) {

        int end = 0;

        for (int i = 0; i < lines.length; i++) {
            lines[i].pad(start).append(part.apply(i)).pad(start + width);
            end = Math.max(end, lines[i].text.length());
        }

        return end;
    }

    @Override
    public Table mark(final Symbols symbols) {

        final Table marked = new Table(divider);
        boolean isChanged = false;

        for (final Row row : rows) {

            final Row markedRow = row.mark(symbols);

            isChanged |= markedRow != row;
            marked.rows.add(markedRow);
        }

        return isChanged ? marked : this;
    }

    private static final class LineBuilder {

        private final StringBuilder text;
        private List<Span> spans = List.of();

        private LineBuilder(final int capacity) {
            this.text = new StringBuilder(capacity);
        }

        private LineBuilder pad(final int width) {

            text.repeat(' ', Math.max(0, width - text.length()));

            return this;
        }

        private LineBuilder append(final ArrangedLine part) {

            spans = Span.join(spans, part.spans(), text.length());
            text.append(part.text());

            return this;
        }

        private ArrangedLine build() {
            return new ArrangedLine(text.toString(), spans);
        }
    }

    /**
     * A row of a {@link Table}. A row is immutable, so it can be added to more
     * than one table.
     */
    public static final class Row {

        private final List<Block> cells;
        private final @Nullable Divider divider;

        private Row(final List<Block> cells, final @Nullable Divider divider) {
            this.cells = cells;
            this.divider = divider;
        }

        /**
         * Creates a row with a label and a value.
         *
         * @param label
         *         The label, which is kept on a single line.
         * @param value
         *         The value.
         *
         * @return The row.
         *
         * @throws NullPointerException
         *         Any of the supplied arguments are {@code null}.
         */
        public static Row of(final String label, final Block value) {
            return of(Line.of(label), value);
        }

        /**
         * Creates a row with the supplied cells.
         *
         * @param cells
         *         The cells, from left to right. Rows in the same table can
         *         have different numbers of cells: the last cell of each row
         *         uses the rest of the width.
         *
         * @return The row.
         *
         * @throws NullPointerException
         *         Any of the supplied cells are {@code null}.
         * @throws IllegalArgumentException
         *         No cells were supplied.
         */
        public static Row of(final Block... cells) {

            if (cells.length == 0) {
                throw new IllegalArgumentException(
                        "A table row requires at least one cell");
            }

            return new Row(List.of(cells), null);
        }

        /**
         * Creates a row with a value but no label or divider, so that the value
         * lines up beneath the value of a labeled row. For example, the second
         * row here is unlabeled:
         * <pre>{@code
         * Actual : Not all those who wonder are lost
         *                             ^
         * }</pre>
         *
         * @param value
         *         The value.
         *
         * @return The row.
         *
         * @throws NullPointerException
         *         The supplied value is {@code null}.
         */
        public static Row unlabeled(final Block value) {
            return of("", value).dividedBy(Divider.onlyFirstLine(""));
        }

        /**
         * Creates a copy of this row with the supplied divider between its
         * cells, replacing the divider of the table. If the dividers of a table
         * have different widths, the narrower ones are padded with spaces, so
         * that the columns still line up.
         *
         * @param divider
         *         The divider.
         *
         * @return A copy of this row with the supplied divider.
         *
         * @throws NullPointerException
         *         The supplied divider is {@code null}.
         */
        public Row dividedBy(final Divider divider) {
            return new Row(cells, requireNonNull(divider));
        }

        private Row mark(final Symbols symbols) {

            final List<Block> marked = new ArrayList<>(cells.size());

            for (final Block cell : cells) {
                marked.add(cell.mark(symbols));
            }

            return marked.equals(cells) ? this : new Row(marked, divider);
        }

        private List<Lines> renderLeading(final int width) {
            final List<Lines> leading = new ArrayList<>(cells.size() - 1);

            for (int i = 0; i < cells.size() - 1; i++) {
                leading.add(cells.get(i).render(width));
            }

            return leading;
        }
    }
}
