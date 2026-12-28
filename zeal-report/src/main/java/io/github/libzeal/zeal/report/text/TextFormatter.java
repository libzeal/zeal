package io.github.libzeal.zeal.report.text;

import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.report.FailedAssertion;
import io.github.libzeal.zeal.report.Formatter;
import io.github.libzeal.zeal.report.Report;
import io.github.libzeal.zeal.report.ReportConfiguration;
import io.github.libzeal.zeal.report.TextReportConfiguration;
import io.github.libzeal.zeal.report.text.block.Block;
import io.github.libzeal.zeal.report.text.block.Lines;
import io.github.libzeal.zeal.report.text.block.Space;
import io.github.libzeal.zeal.report.text.layout.DetailedLayout;
import io.github.libzeal.zeal.report.text.layout.Layout;
import io.github.libzeal.zeal.report.text.theme.Theme;

import static java.util.Objects.requireNonNull;

/**
 * A formatter that creates text, such as the report of a failed assertion in a
 * console or a log file.
 *
 * @param layout
 *         The layout, which decides what a report contains and how it is
 *         arranged.
 * @param theme
 *         The theme, which decides how a report looks with and without color.
 *         The theme does not turn color on (see
 *         {@link TextReportConfiguration#withColorOn()}).
 *
 * @author Justin Albano
 */
public record TextFormatter(Layout layout, Theme theme) implements Formatter {

    /**
     * Creates a formatter that uses the default layout and theme.
     */
    public TextFormatter() {
        this(DetailedLayout.defaults(), Theme.defaults());
    }

    public TextFormatter(final Layout layout) {
        this(layout, Theme.defaults());
    }

    public TextFormatter(final Theme theme) {
        this(DetailedLayout.defaults(), theme);
    }

    /**
     * Creates a formatter that uses the supplied layout and theme.
     *
     * @param layout
     *         The layout.
     * @param theme
     *         The theme.
     *
     * @throws NullPointerException
     *         Either of the supplied arguments is {@code null}.
     */
    public TextFormatter {
        requireNonNull(layout);
        requireNonNull(theme);
    }

    @Override
    public Report format(final Evaluation evaluation, final ReportConfiguration configuration) {

        requireNonNull(evaluation);
        requireNonNull(configuration);

        return display(layout.arrange(evaluation), configuration.text());
    }

    @Override
    public Report formatFailure(final FailedAssertion failure, final ReportConfiguration configuration) {

        requireNonNull(failure);
        requireNonNull(configuration);

        return display(layout.arrangeFailure(failure), configuration.text());
    }

    private Report display(final Block block, final TextReportConfiguration configuration) {

        final Space space = new Space(configuration.maximumLineWidth(), theme.symbolsFor(configuration));
        final Lines lines = block.render(space);

        return Report.of(lines.toText(theme.colorsFor(configuration)));
    }
}
