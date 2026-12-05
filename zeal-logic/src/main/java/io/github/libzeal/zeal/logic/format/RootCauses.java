package io.github.libzeal.zeal.logic.format;

import io.github.libzeal.zeal.logic.evaluation.Cause;

import java.util.ArrayList;
import java.util.List;

record RootCauses(List<RootCause> listed, int total) implements Section {

    private static final String SINGLE_INDENT = "  ";

    RootCauses {
        listed = List.copyOf(listed);
    }

    static RootCauses of(final List<Cause.Trace> traces, final DisplayNames names) {

        final List<RootCause> listed = traces.stream()
                .limit(FormatLimits.MAX_LISTED_ROOT_CAUSES)
                .map(trace -> RootCause.of(trace, names))
                .toList();

        return new RootCauses(listed, traces.size());
    }

    @Override
    public List<String> lines() {

        final List<String> lines = new ArrayList<>();

        if (total == 1) {
            lines.add("Root Cause:");
            lines.addAll(listed.getFirst().lines(SINGLE_INDENT, SINGLE_INDENT));
        }
        else {
            addNumbered(lines);
        }

        return lines;
    }

    private void addNumbered(final List<String> lines) {

        // The numbers are padded to the width of the largest listed number so
        // that the fields of every root cause line up
        final int numberWidth = String.valueOf(listed.size()).length() + ". ".length();
        final String indent = " ".repeat(numberWidth);
        final String numberFormat = "%-" + numberWidth + "s";

        lines.add("Root Causes (" + total + "):");

        for (int i = 0; i < listed.size(); i++) {

            final String number = String.format(numberFormat, (i + 1) + ".");

            lines.addAll(listed.get(i).lines(number, indent));
        }

        if (total > listed.size()) {

            final String caption = TextLayout.caption(
                    total - listed.size(),
                    "more root cause",
                    "more root causes"
            );

            lines.add(caption);
        }
    }
}
