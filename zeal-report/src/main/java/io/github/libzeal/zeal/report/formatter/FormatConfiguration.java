package io.github.libzeal.zeal.report.formatter;

import io.github.libzeal.zeal.report.formatter.text.TextFormatter;
import io.github.libzeal.zeal.report.ReportConfiguration;

/**
 * The settings that every {@link Formatter} receives, no matter which kind of
 * report it creates. A formatter is expected to follow the ones that apply to
 * its reports and to ignore the others. For example, a formatter that creates
 * JSON ignores color. Settings that only apply to one kind of report, such as a
 * maximum line width, belong to the formatter instead (see
 * {@link TextFormatter}).
 * <p>
 * A format configuration is immutable. Each {@code with} method returns a
 * changed copy, so ignoring its result has no effect.
 *
 * @author Justin Albano
 */
public sealed interface FormatConfiguration permits ImmutableFormatConfiguration {

    /**
     * Obtains the default settings, which do not use color.
     *
     * @return The default settings.
     */
    static FormatConfiguration defaults() {
        return ImmutableFormatConfiguration.DEFAULTS;
    }

    /**
     * Checks if reports are colored.
     *
     * @return True if reports are colored; false otherwise.
     */
    boolean isColorOn();

    /**
     * Creates a copy of these settings that colors reports (see
     * {@link ReportConfiguration#withColorOn()}).
     *
     * @return The changed copy.
     */
    FormatConfiguration withColorOn();

    /**
     * Creates a copy of these settings that does not color reports (color is
     * off by default).
     *
     * @return The changed copy.
     */
    FormatConfiguration withColorOff();
}
