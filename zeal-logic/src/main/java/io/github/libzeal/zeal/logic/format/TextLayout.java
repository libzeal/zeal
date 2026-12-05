package io.github.libzeal.zeal.logic.format;

import org.jspecify.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

// Fits text within a width, by escaping, shortening, and wrapping it
final class TextLayout {

    static final String ELLIPSIS = "...";
    private static final String FIELD_SEPARATOR = ", ";

    private TextLayout() {
    }

    record Wrapped(List<String> lines, int hiddenCharacters) {

        Wrapped {
            lines = List.copyOf(lines);
        }

        boolean isTruncated() {
            return hiddenCharacters > 0;
        }
    }

    static String escape(final String text) {
        return text.replace("\r", "\\r")
                .replace("\n", "\\n")
                .replace("\t", "\\t");
    }

    // ---- Single lines -------------------------------------------------------

    // Names and lines are cut at the end, so that the ellipsis always marks
    // where text was left out. Brackets are not closed, since a name is made
    // of values that may already be shortened, and closing its brackets could
    // make a shortened name look whole.
    static String fit(final String text, final int width) {

        final String escaped = escape(text);

        if (escaped.length() <= width) {
            return escaped;
        }

        return cut(escaped, width - ELLIPSIS.length()) + ELLIPSIS;
    }

    // Values are cut after their last whole field, with open brackets closed
    static String fitValue(final String text, final int width) {
        return shorten(escape(text), width);
    }

    static String shorten(final String text, final int max) {

        if (text.length() <= max) {
            return text;
        }

        final String atBoundary = shortenAtBoundary(text, max);

        return atBoundary != null ? atBoundary : shortenAnywhere(text, max);
    }

    // Cuts after the last whole field (ending before a ", "), such as
    // Order[id=2, status=OPEN, ...], so that no field is cut in half
    private static @Nullable String shortenAtBoundary(final String text, final int max) {

        int boundary = text.lastIndexOf(FIELD_SEPARATOR, max);

        while (boundary > 0) {

            final String prefix = text.substring(0, boundary);
            final String shortened = prefix + FIELD_SEPARATOR + ELLIPSIS + closersOf(prefix);

            if (shortened.length() <= max) {
                return shortened;
            }

            boundary = text.lastIndexOf(FIELD_SEPARATOR, boundary - 1);
        }

        return null;
    }

    private static String shortenAnywhere(final String text, final int max) {

        for (int end = max - ELLIPSIS.length(); end > 0; end--) {

            final String prefix = cut(text, end);
            final String shortened = prefix + ELLIPSIS + closersOf(prefix);

            if (shortened.length() <= max) {
                return shortened;
            }
        }

        return ELLIPSIS;
    }

    private static String closersOf(final String prefix) {

        final Deque<Character> closers = new ArrayDeque<>();

        for (int i = 0; i < prefix.length(); i++) {
            switch (prefix.charAt(i)) {
                case '[' -> closers.push(']');
                case '(' -> closers.push(')');
                case '{' -> closers.push('}');
                case ']', ')', '}' -> {
                    if (!closers.isEmpty() && closers.peek() == prefix.charAt(i)) {
                        closers.pop();
                    }
                }
                default -> {
                }
            }
        }

        final StringBuilder builder = new StringBuilder();

        while (!closers.isEmpty()) {
            builder.append(closers.pop());
        }

        return builder.toString();
    }

    // Avoids splitting a surrogate pair or an escape sequence (such as \n).
    // At least one character is always kept, so that wrapping always makes
    // progress.
    static String cut(final String text, final int end) {

        int safeEnd = end;

        if (safeEnd > 1 && (Character.isHighSurrogate(text.charAt(safeEnd - 1)) || text.charAt(safeEnd - 1) == '\\')) {
            safeEnd--;
        }

        return text.substring(0, safeEnd);
    }

    // ---- Multiple lines -----------------------------------------------------

    static Wrapped wrap(final String text, final int width, final int maxLines) {

        final String escaped = escape(text);
        final List<String> lines = new ArrayList<>();
        int start = 0;

        while (start < escaped.length() && lines.size() < maxLines) {

            final int end = lineEnd(escaped, start, width);

            lines.add(escaped.substring(start, end));
            start = skipBreakingSpace(escaped, end);
        }

        if (lines.isEmpty()) {
            lines.add("");
        }

        int hidden = escaped.length() - start;

        if (hidden > 0) {

            // The last shown line ends with an ellipsis, which must also fit
            // within the width
            final String last = lines.getLast();
            final String shortened = cut(last, Math.min(last.length(), width - ELLIPSIS.length()));

            hidden += last.length() - shortened.length();
            lines.set(lines.size() - 1, shortened + ELLIPSIS);
        }

        return new Wrapped(lines, hidden);
    }

    // Breaks at the last space or semicolon that fits, so that words are not
    // split, falling back to breaking at the width
    private static int lineEnd(final String text, final int start, final int width) {

        final int limit = start + width;

        if (text.length() <= limit) {
            return text.length();
        }

        final int space = text.lastIndexOf(' ', limit);
        final int semicolon = text.lastIndexOf(';', limit - 1);
        final int end = Math.max(
                space > start ? space : -1,
                semicolon >= start ? semicolon + 1 : -1
        );

        return end > start ? end : start + cut(text.substring(start, limit), width).length();
    }

    private static int skipBreakingSpace(final String text, final int end) {
        return end < text.length() && text.charAt(end) == ' ' ? end + 1 : end;
    }

    // ---- Cause traces -------------------------------------------------------

    static String fitTrace(final List<String> names, final String separator, final int width, final int ends) {

        final List<String> escaped = names.stream().map(TextLayout::escape).toList();
        final List<String> kept = escaped.size() > 2 * ends ? withoutMiddle(escaped, ends) : escaped;
        final String joined = String.join(separator, kept);

        if (joined.length() <= width) {
            return joined;
        }

        return fit(String.join(separator, shareWidth(kept, separator, width)), width);
    }

    // Keeps the start of the trace (where the evaluation began) and the end
    // (the root cause), counting the names left out between them
    private static List<String> withoutMiddle(final List<String> names, final int ends) {

        final List<String> kept = new ArrayList<>(names.subList(0, ends));

        kept.add(ELLIPSIS + " " + caption(names.size() - 2 * ends));
        kept.addAll(names.subList(names.size() - ends, names.size()));

        return kept;
    }

    // Shortens the long names to share the width, rather than shortening the
    // end of the trace, which would cut off the root cause. Names shorter than
    // an equal share are kept whole, leaving more width for the others.
    private static List<String> shareWidth(final List<String> names, final String separator, final int width) {

        final int available = width - separator.length() * (names.size() - 1);
        final int share = available / names.size();
        final int shortWidth = names.stream().mapToInt(String::length).filter(length -> length <= share).sum();
        final long longCount = names.stream().filter(name -> name.length() > share).count();
        final int longWidth = Math.max(
                FormatLimits.MIN_TRACE_NAME_WIDTH,
                (int) ((available - shortWidth) / Math.max(1, longCount))
        );

        return names.stream()
                .map(name -> fit(name, longWidth))
                .toList();
    }

    // ---- Captions -----------------------------------------------------------

    // Counts what was left out, such as (+6), (+40 more), or (+240 characters)
    static String caption(final int count) {
        return "(+" + count + ")";
    }

    static String caption(final int count, final String label) {
        return "(+" + count + " " + label + ")";
    }

    static String caption(final int count, final String singular, final String plural) {
        return caption(count, count == 1 ? singular : plural);
    }
}
