package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.evaluation.Cause;
import io.github.libzeal.zeal.logic.format.text.TextConfiguration.RootCausesConfiguration;

import java.util.ArrayList;
import java.util.List;

/**
 * A section representing the root causes of an evaluation. This section is
 * composed of the listed root causes and the total number of root causes, since
 * only up to a maximum number of root causes are listed. The root causes that
 * are not listed are counted in a caption.
 *
 * @author Justin Albano
 */
final class RootCauses implements Section {

    private static final String SINGLE_INDENT = "  ";

    private final List<RootCause> listed;
    private final int total;
    private final RootCausesConfiguration configuration;

    private RootCauses(
            final List<RootCause> listed,
            final int total,
            final RootCausesConfiguration configuration
    ) {
        this.listed = List.copyOf(listed);
        this.total = total;
        this.configuration = configuration;
    }

    /**
     * Creates a section of root causes based on the supplied traces, with one
     * root cause for each trace. Root causes are truncated after the configured
     * maximum (the {@link #total()} denote the total, untruncated run of root
     * causes).
     *
     * @param traces
     *         The traces whose root causes are desired.
     * @param configuration
     *         The configuration of the root causes section.
     *
     * @return The root causes section corresponding to the supplied traces.
     *
     * @throws NullPointerException
     *         The supplied list of traces is {@code null} or contains a
     *         {@code null} trace.
     */
    static RootCauses of(final List<Cause.Trace> traces, final RootCausesConfiguration configuration) {

        final List<RootCause> listed = traces.stream()
                .limit(configuration.maximumListed())
                .map(RootCause::of)
                .toList();

        return new RootCauses(listed, traces.size(), configuration);
    }

    /**
     * Obtains the root causes that are listed.
     *
     * @return The root causes that are listed.
     */
    List<RootCause> listed() {
        return listed;
    }

    /**
     * Obtains the total number of root causes. This number may be higher than
     * the listed root causes in {@link #listed()} if root causes were
     * truncated. listed.
     *
     * @return The total number of root causes.
     */
    int total() {
        return total;
    }

    /**
     * {@inheritDoc}
     * <p>
     * A single root cause is shown under a "Root Cause:" heading without a
     * number. Multiple root causes are shown under a "Root Causes (N):"
     * heading, numbered, followed by a caption counting any root causes that
     * are not listed.
     */
    @Override
    public List<String> lines() {

        final List<String> lines = new ArrayList<>();

        if (total == 1) {
            // A single root cause is not numbered
            lines.add("Root Cause:");
            lines.addAll(listed.getFirst().lines(configuration, SINGLE_INDENT, SINGLE_INDENT));
        }
        else {
            lines.addAll(numbered());
        }

        return lines;
    }

    private List<String> numbered() {

        // The numbers are padded to the width of the largest listed number so
        // that the fields of every root cause line up
        final int numberWidth = String.valueOf(listed.size()).length() + ". ".length();
        final String indent = " ".repeat(numberWidth);
        final String numberFormat = "%-" + numberWidth + "s";
        final List<String> lines = new ArrayList<>();

        lines.add("Root Causes (" + total + "):");

        for (int i = 0; i < listed.size(); i++) {

            final String number = String.format(numberFormat, (i + 1) + ".");

            lines.addAll(listed.get(i).lines(configuration, number, indent));
        }

        if (total > listed.size()) {

            final String caption = TextLayout.caption(
                    total - listed.size(),
                    "more root cause",
                    "more root causes"
            );

            lines.add(caption);
        }

        return lines;
    }
}
