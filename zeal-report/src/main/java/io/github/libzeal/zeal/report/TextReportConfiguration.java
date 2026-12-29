package io.github.libzeal.zeal.report;

import io.github.libzeal.zeal.report.text.TextFormatter;
import io.github.libzeal.zeal.report.text.block.Block;

/**
 * The settings for reports that are text, such as the ones created by a
 * {@link TextFormatter}. Other formatters that create text are expected to
 * follow the settings that apply to them.
 * <p>
 * A text report configuration is immutable. Each {@code with} method returns a
 * changed copy, so ignoring its result has no effect.
 *
 * @author Justin Albano
 */
public sealed interface TextReportConfiguration permits ImmutableTextReportConfiguration {

    /**
     * Obtains the default settings, which do not use color.
     *
     * @return The default settings.
     */
    static TextReportConfiguration defaults() {
        return ImmutableTextReportConfiguration.DEFAULTS;
    }

    /**
     * Checks if reports are colored.
     *
     * @return True if reports are colored; false otherwise.
     */
    boolean isColorOn();

    /**
     * Creates a copy of these settings that colors reports, using ANSI color
     * codes. Support for color (such as in a console or terminal) is not
     * checked, so color is off by default. In a file or a log viewer that does
     * not support them, the color codes are shown as text.
     *
     * @return The changed copy.
     */
    TextReportConfiguration withColorOn();

    /**
     * Creates a copy of these settings that does not color reports (color is
     * off by default).
     *
     * @return The changed copy.
     */
    TextReportConfiguration withColorOff();

    /**
     * Obtains the maximum line width (see {@link #withMaximumLineWidth(int)}).
     *
     * @return The maximum line width.
     */
    int maximumLineWidth();

    /**
     * Creates a copy of these settings with the supplied maximum line width.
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
    TextReportConfiguration withMaximumLineWidth(int maximumLineWidth);
}
