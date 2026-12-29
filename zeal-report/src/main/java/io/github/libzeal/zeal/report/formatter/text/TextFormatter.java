package io.github.libzeal.zeal.report.formatter.text;

import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.report.FailedAssertion;
import io.github.libzeal.zeal.report.formatter.FormatConfiguration;
import io.github.libzeal.zeal.report.formatter.Formatter;
import io.github.libzeal.zeal.report.formatter.text.block.Block;
import io.github.libzeal.zeal.report.formatter.text.block.Lines;
import io.github.libzeal.zeal.report.formatter.text.block.Space;
import io.github.libzeal.zeal.report.formatter.text.layout.DetailedLayout;
import io.github.libzeal.zeal.report.formatter.text.layout.Layout;
import io.github.libzeal.zeal.report.formatter.text.theme.Colors;
import io.github.libzeal.zeal.report.formatter.text.theme.Role;
import io.github.libzeal.zeal.report.formatter.text.theme.Symbols;
import io.github.libzeal.zeal.report.formatter.text.theme.Theme;
import io.github.libzeal.zeal.report.Report;
import io.github.libzeal.zeal.report.ReportConfiguration;

import static io.github.libzeal.zeal.report.tree.Limits.requireAtLeast;
import static java.util.Objects.requireNonNull;

/**
 * A formatter that creates text, such as the report of a failed assertion in a
 * console or a log file. A report is created in three stages:
 * <table>
 *     <caption>The stages of creating a report</caption>
 *     <tr>
 *         <th>#</th>
 *         <th>Stage</th>
 *         <th>Done by</th>
 *         <th>Result</th>
 *     </tr>
 *     <tr>
 *         <td>1</td>
 *         <td>Layout</td>
 *         <td>{@link Layout}</td>
 *         <td>A {@link Block}, which contains what the report shows. The
 *         parts of its text have roles, such as {@link Role#FAILED}.</td>
 *     </tr>
 *     <tr>
 *         <td>2</td>
 *         <td>Render</td>
 *         <td>{@link Block#render(Space)}</td>
 *         <td>{@link Lines}, which are fitted to the maximum line width and
 *         include the {@link Symbols} of the theme.</td>
 *     </tr>
 *     <tr>
 *         <td>3</td>
 *         <td>Color</td>
 *         <td>{@link Lines#toText(Colors)}</td>
 *         <td>The text of the report, which includes the {@link Colors} of the
 *         theme if color is on.</td>
 *     </tr>
 * </table>
 * For example, this formatter shows more of the evaluation tree and changes the
 * color of failures:
 * <pre>{@code
 * final class MordorTheme implements Theme {
 *
 *     @Override
 *     public Colors colors() {
 *         return Palette.defaults().with(Role.FAILED, Style.color("33"));
 *     }
 * }
 *
 * final Layout layout = DetailedLayout.defaults()
 *         .withTree(t -> t.withMaximumChildren(20));
 *
 * final Formatter formatter = new TextFormatter(layout, new MordorTheme())
 *         .withMaximumLineWidth(100);
 * }</pre>
 * This formatter is immutable. Each {@code with} method returns a changed copy,
 * so ignoring its result has no effect.
 *
 * @param layout
 *         The layout, which decides what a report contains and how it is
 *         arranged.
 * @param theme
 *         The theme, which decides how a report looks with and without color.
 *         The theme does not turn color on (see
 *         {@link ReportConfiguration#withColorOn()}).
 * @param maximumLineWidth
 *         The maximum line width (see {@link #withMaximumLineWidth(int)}).
 *
 * @author Justin Albano
 */
public record TextFormatter(
        Layout layout, Theme theme, int maximumLineWidth
) implements Formatter {

    private static final int DEFAULT_MAXIMUM_LINE_WIDTH = 120;

    /**
     * Creates a formatter that uses the default layout and theme.
     */
    public TextFormatter() {
        this(DetailedLayout.defaults(), Theme.defaults());
    }

    /**
     * Creates a formatter that uses the supplied layout and the default theme.
     *
     * @param layout
     *         The layout.
     *
     * @throws NullPointerException
     *         The supplied layout is {@code null}.
     */
    public TextFormatter(final Layout layout) {
        this(layout, Theme.defaults());
    }

    /**
     * Creates a formatter that uses the supplied theme and the default layout.
     *
     * @param theme
     *         The theme.
     *
     * @throws NullPointerException
     *         The supplied theme is {@code null}.
     */
    public TextFormatter(final Theme theme) {
        this(DetailedLayout.defaults(), theme);
    }

    /**
     * Creates a formatter that uses the supplied layout and theme, and the
     * default maximum line width of 120.
     *
     * @param layout
     *         The layout.
     * @param theme
     *         The theme.
     *
     * @throws NullPointerException
     *         Either of the supplied arguments is {@code null}.
     */
    public TextFormatter(final Layout layout, final Theme theme) {
        this(layout, theme, DEFAULT_MAXIMUM_LINE_WIDTH);
    }

    /**
     * Creates a formatter that uses the supplied layout, theme, and maximum
     * line width.
     *
     * @param layout
     *         The layout.
     * @param theme
     *         The theme.
     * @param maximumLineWidth
     *         The maximum line width (see {@link #withMaximumLineWidth(int)}).
     *
     * @throws NullPointerException
     *         The supplied layout or theme is {@code null}.
     * @throws IllegalArgumentException
     *         The supplied width is less than 1.
     */
    public TextFormatter {

        requireNonNull(layout);
        requireNonNull(theme);
        requireAtLeast(1, maximumLineWidth, "maximum line width");
    }

    /**
     * Creates a copy of this formatter with the supplied layout.
     *
     * @param layout
     *         The layout.
     *
     * @return The changed copy.
     *
     * @throws NullPointerException
     *         The supplied layout is {@code null}.
     */
    public TextFormatter withLayout(final Layout layout) {
        return new TextFormatter(layout, theme, maximumLineWidth);
    }

    /**
     * Creates a copy of this formatter with the supplied theme.
     *
     * @param theme
     *         The theme.
     *
     * @return The changed copy.
     *
     * @throws NullPointerException
     *         The supplied theme is {@code null}.
     */
    public TextFormatter withTheme(final Theme theme) {
        return new TextFormatter(layout, theme, maximumLineWidth);
    }

    /**
     * Creates a copy of this formatter with the supplied maximum line width.
     * Text, such as names and values, is wrapped or cut to fit within the
     * width. The fixed parts of a line, such as labels, markers, counts, and
     * indentation, are never cut, so a line can be wider than a width that is
     * too narrow for them.
     *
     * @param maximumLineWidth
     *         The maximum line width. A width greater than
     *         {@link Block#MAXIMUM_WIDTH} is treated as
     *         {@link Block#MAXIMUM_WIDTH}.
     *
     * @return The changed copy.
     *
     * @throws IllegalArgumentException
     *         The supplied width is less than 1.
     */
    public TextFormatter withMaximumLineWidth(final int maximumLineWidth) {
        return new TextFormatter(layout, theme, maximumLineWidth);
    }

    @Override
    public Report format(final Evaluation evaluation, final FormatConfiguration configuration) {

        requireNonNull(evaluation);
        requireNonNull(configuration);

        final Block block = layout.arrange(evaluation);

        return createReport(block, configuration);
    }

    @Override
    public Report formatFailure(final FailedAssertion failure, final FormatConfiguration configuration) {

        requireNonNull(failure);
        requireNonNull(configuration);

        final Block block = layout.arrangeFailure(failure);

        return createReport(block, configuration);
    }

    /**
     * Renders and colors the supplied block. This method constitutes the second
     * and third stages of the rendering pipeline; the supplied block
     * constitutes the first.
     * <p>
     * This method is separated from the layout stage of the pipeline because
     * the blocks created during the layout stage of the
     * {@link #format(Evaluation, FormatConfiguration)} and
     * {@link #formatFailure(FailedAssertion, FormatConfiguration)} methods
     * differ, but their rendering do not. Therefore, the
     * {@link #format(Evaluation, FormatConfiguration)} and
     * {@link #formatFailure(FailedAssertion, FormatConfiguration)} methods
     * create their respective blocks and then pass them to this method to
     * perform the render and color stages.
     *
     * @param block
     *         The block to render and color.
     * @param configuration
     *         The configuration used during the last two stages of the
     *         formatting.
     *
     * @return The formatted report.
     */
    private Report createReport(final Block block, final FormatConfiguration configuration) {

        final Lines lines = render(block, configuration);
        final String coloredText = color(lines, configuration);

        return new Report(coloredText);
    }

    /**
     * Performs the rendering stage of the pipeline.
     *
     * @param block
     *         The block to render.
     * @param configuration
     *         The configuration to use when rendering.
     *
     * @return The rendered lines.
     */
    private Lines render(final Block block, final FormatConfiguration configuration) {

        final Symbols symbols = theme.symbolsFor(configuration);
        final Space space = new Space(maximumLineWidth, symbols);

        return block.render(space);
    }

    /**
     * Performs the coloring stage of the pipeline.
     *
     * @param lines
     *         The lines to color.
     * @param configuration
     *         The configuration used during coloring.
     *
     * @return The colored text.
     */
    private String color(final Lines lines, final FormatConfiguration configuration) {

        final Colors colors = theme.colorsFor(configuration);

        return lines.toText(colors);
    }
}
