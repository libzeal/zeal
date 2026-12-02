package io.github.libzeal.zeal.logic.format;

import io.github.libzeal.zeal.logic.evaluation.Cause;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import org.jspecify.annotations.Nullable;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import static java.util.Objects.requireNonNull;

record Tree(List<Tree.Entry> entries) implements Section {

    static final String ROOT_CAUSE = "Root cause";
    static final String DECIDED_BY = "Decided by";
    private static final String INDENT = "    ";
    private static final String MARKER_ARROW = "  <-- ";
    private static final String SKIPPED_PREFIX = "[-] ";
    private static final String SKIPPED_SUFFIX = " (skipped)";

    Tree {
        entries = List.copyOf(entries);
    }

    sealed interface Entry permits Node, SkippedNode, Hidden {
        int depth();
    }

    record Node(int depth, boolean isTrue, String name, Duration duration, @Nullable String marker) implements Entry {

        Node {
            requireNonNull(name);
            requireNonNull(duration);
        }
    }

    record SkippedNode(int depth, String name) implements Entry {

        SkippedNode {
            requireNonNull(name);
        }
    }

    // A run of consecutive siblings that are not shown
    record Hidden(int depth, int passed, int failed, int skipped) implements Entry {

        static Hidden none(final int depth) {
            return new Hidden(depth, 0, 0, 0);
        }

        int count() {
            return passed + failed + skipped;
        }

        Hidden withPassed() {
            return new Hidden(depth, passed + 1, failed, skipped);
        }

        Hidden withFailed() {
            return new Hidden(depth, passed, failed + 1, skipped);
        }

        Hidden withSkipped() {
            return new Hidden(depth, passed, failed, skipped + 1);
        }
    }

    static Tree of(final Evaluation root, final List<Cause.Trace> traces, final DisplayNames names) {
        return new Tree(TreePlanner.plan(root, traces, names));
    }

    @Override
    public List<String> lines() {

        final List<String> lines = new ArrayList<>();

        lines.add("Evaluation:");

        for (final Entry entry : entries) {

            final String indent = indentOf(entry.depth());

            lines.add(indent + switch (entry) {
                case Node node -> nodeLine(node, indent.length());
                case SkippedNode skipped -> skippedLine(skipped, indent.length());
                case Hidden hidden -> hiddenLine(hidden);
            });
        }

        return lines;
    }

    // Indentation stops growing at a fixed depth, so that deep trees stay
    // within the line width. Deeper entries are tagged with how many levels
    // they are below that depth (e.g., +2).
    private static String indentOf(final int depth) {

        if (depth <= FormatLimits.MAX_INDENT_DEPTH) {
            return INDENT.repeat(depth);
        }

        return INDENT.repeat(FormatLimits.MAX_INDENT_DEPTH) + "+" + (depth - FormatLimits.MAX_INDENT_DEPTH) + " ";
    }

    private static String nodeLine(final Node node, final int indentWidth) {

        final String status = node.isTrue() ? "[T] " : "[F] ";
        final String suffix = " (" + DurationFormatter.format(node.duration()) + ")" +
                (node.marker() == null ? "" : MARKER_ARROW + node.marker());

        return status + fitName(node.name(), indentWidth + status.length() + suffix.length()) + suffix;
    }

    private static String skippedLine(final SkippedNode skipped, final int indentWidth) {

        final int usedWidth = indentWidth + SKIPPED_PREFIX.length() + SKIPPED_SUFFIX.length();

        return SKIPPED_PREFIX + fitName(skipped.name(), usedWidth) + SKIPPED_SUFFIX;
    }

    // The name is the only part of a line that is shortened, so that the
    // result, timing, and marker are always shown
    private static String fitName(final String name, final int usedWidth) {
        return TextLayout.fit(name, Math.max(FormatLimits.MIN_TREE_NAME_WIDTH, FormatLimits.MAX_LINE_WIDTH - usedWidth));
    }

    private static String hiddenLine(final Hidden hidden) {

        final List<String> results = new ArrayList<>();

        if (hidden.passed() > 0) {
            results.add(hidden.passed() + " passed");
        }

        if (hidden.failed() > 0) {
            results.add(hidden.failed() + " failed");
        }

        if (hidden.skipped() > 0) {
            results.add(hidden.skipped() + " skipped");
        }

        return TextLayout.caption(TextLayout.count(hidden.count()) + " more: " + String.join(", ", results));
    }
}
